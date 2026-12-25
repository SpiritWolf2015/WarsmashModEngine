# Design

## Context

### `abilities_main` 启用链核对（只读）

| 环节 | 现状 |
|---|---|
| `WarsmashGdxMapScreen.show()` | `Jass2.loadCommon(..., WarsmashConstants.JASS_FILE_LIST)` → `commonEnv.main()` |
| `WarsmashConstants.JASS_FILE_LIST` | 默认 `Scripts\common.j` / `Blizzard.j` / `war3map.j`；ini `[Emulator] JassFileList` 可覆盖 |
| `abilitiesDefaults.j` | 定义 `abilities_main`：`LoadScriptFile("Scripts\\abilitiesUtils.j", null)` + `ForFiles("Scripts\\Abilities\\", AbilitiesFileEnum)`；不在默认清单中 |
| `CommonEnvironment.main()` | `getFunctionDefinitionByName("abilities_main")` 为 null → `reportMissingThread("abilities_main")` 一次 WARN，`main` 线程仍排队 |
| native | `LoadScriptFile` / `ForFiles` / `GetEnumFilePath` / `RegisterAbilityStructType` 均在 `CommonEnvironment` 注册 |
| `ForFiles` | 遍历 `dataSource.getListfile()`，前缀 `scripts\abilities\` 或 `scripts/abilities/` 均可匹配；`FolderDataSource` 的 listfile 用平台分隔符，Windows/Linux 都成立，回调经 `CommonTriggerExecutionScope.enumFileScope` 带文件路径 |
| `AbilitiesFileEnum` | `LoadScriptFile(GetEnumFilePath(), "main")` → `Jass2.doPreloadScript` 解析脚本并排队 `main`；`ExecuteFunc("init")` 触发 `scope ... initializer register` |
| `RegisterAbilityStructType` | `registerJassType(codeId, new CAbilityTypeJassDefinition(globalScope, structType))`，`CAbilityData` 的 `codeToAbilityTypeDefinition.put()` **覆盖同名 key** |

结论：链本身完整，唯一缺口是 `abilitiesDefaults.j` 未进 `JASS_FILE_LIST`；`abilitiesUtils.j` 无 `main` 函数，`doPreloadScript` 的指令指针比较会跳过线程创建，不会因此报错。但启用后 11 个 JASS 脚本的 code id 会在 JASS 线程执行期覆盖前几批接回的 9 个硬编码实现与 `AHab` / `AHad` 的 JSON 实现（`CAbilityTypeJassDefinition.createAbility()` 走 JASS struct 的 `create` 构造 `CAbilityJass`），该路径从未运行时验证。按既定「先保持 Java 硬编码路线」的选择，本变更只核对、不启用。

### 缺口与选点

资产盘点沿用前两批：1.27a 的 `AbilityData.slk` 合并 801 alias / 420 code，`heroAbilList` 涉及 102 个 code，前两批接线 12 个后仍有约 41 个无注册。按 SLK 的 `DataA1`（伤害量）与 `Area1`（范围）字段布局，选出 3 个无目标范围伤害技能：

| code | comments（SLK） | DataA1 | Area1 | OrderIds |
|---|---|---|---|---|
| `AUfn` | Lich - Frost Nova | 50 | 200 | `frostnova` |
| `ANbf` | Brewmaster - Breath of Fire | 50 | 150 | `breathoffire` |
| `AEfk` | Warden - Fan of Knives | 90 | 400 | `fanofknives` |

## Goals / Non-Goals

**Goals:**

- 核对 `abilities_main` 启用链并给出「不启用」的证据化结论。
- 为该族新建通用 Java 实现（而非套用别技能的类），接线 3 个 code，每个有独立基础指令 id。
- 扩展单测并在 VM 上编译、跑单测与整链验证；保持 20 Hz 锁步确定性与全部冻结门禁不变。

**Non-Goals:**

- 不启用 `abilities_main`、不改 `WarsmashConstants.JASS_FILE_LIST` 或 ini 的 `JassFileList`。
- 不实现 Frost Nova 的减速、Breath of Fire 的锥形方向、Fan of Knives 的飞刀表现，不声称原版行为已对齐。
- 不处理其余约 38 个缺口（链式、点目标持续区域、变身、被动等需要各自的实现），不做 native 冒烟或截图验收。
- 不改 `CAbilityData` 既有流程、门禁数量、CI、AOT 元数据或依赖版本线。

## Decisions

### D1 只核对不启用 JASS 脚本链

见 Context 的核对表。启用是单点 ini 改动，但会替换已验证的 Java 实现并引入未验证的 JASS 能力路径，收益不确定而回归风险明确；留待单独批次与运行时验证。

### D2 新建通用 AoE 基类与枚举器，而非继承 `CAbilityThunderClap`

`CAbilityThunderClap` 的 `CAbilityThunderClapEnum` 会给范围内敌人加 `CBuffSlow`（攻速/移速降低）并造成 `UNIVERSAL` 伤害，字段读 `DataC` / `DataD` / `BuffID`；这与本批 3 个技能的语义不符（例如 Frost Nova 的减速来自 buff、Breath of Fire 是锥形）。因此新建 `CAbilityNoTargetAreaDamageBase extends CAbilityNoTargetSpellBase`，只覆盖 `populateData()` 读 `DataA` / `Area`，`doEffect()` 通过新的 `CAreaDamageSpellEnum` 枚举范围内敌方单位造成法术伤害并创建施法特效；枚举判定复用 `isUnitAlly` / `canBeTargetedBy` 与 `CUnit.damage`，不引入减速、定时生命或锥形逻辑。3 个具体类只覆盖 `getBaseOrderId()`，符合一文件一主体与 CARP。

### D3 单测沿用多代号内存装配

`abilityData(String... ids)` 已由批次 1 建立。新增 `areaDamageRegistrationsResolveToTheirAbilities()` 断言 3 个 code 到具体子类与对应 `OrderIds` 常量，`namedAreaDamageConstructorsReturnTheirSpells()` 直接构造 3 个新工厂断言返回类型；注册缺失或工厂错配都会真红，自定义 `A000` 未注册对照保持不变。

### D4 验证口径

沿用前三批的 VM 同步口径（`git archive` → 按 `git ls-files` 归一化 CRLF→LF → 最小 git 基线 → `update-ref`），在 VM 上跑 `:core:test --tests ...`、`warsmash.py test --lite`、`./gradlew build` 与 `warsmash.py verify --skip-build`，本机只做静态门禁与提交。

## Risks / Trade-offs

- [通用 AoE 伤害与原版机制不一致] → `Goals` 明确不实现减速/锥形/飞刀，`proposal` 与 change 记录边界；后续批次如需精确行为再加专用枚举器或目标类型。
- [新增基类/枚举器触发 H1/H2/H3/H4 或格式门禁] → 无 lambda / switch / 匿名类，一文件一主体，提交前跑 `check_java_hotswap_shape.py`、`check_java_size.py` 与 `check_java_format.py --base origin/main`。
- [`CAbilityData.java` 改动触发增量格式 ratchet 全文件检查] → 该文件前几批已收敛，新增行遵守 TAB 缩进 / 120 行宽 / 注释紧贴，门禁实测为准。
- [资产 SLK 或临时程序污染仓库] → 提取与解析都在 VM 的 `/tmp`，仓库内不留相关文件。

## Migration Plan

无数据或配置迁移。顺序：启用链核对（1.x）→ 通用实现与子类 / 工厂（2.x）→ 注册行与单测（2.x）→ 本机门禁与本地提交 → VM 同步、编译、单测、整链验收（3.x）→ 报告本地提交 hash 并明确**未推送**。回退策略：通用实现、子类、工厂、注册行、单测、制品分层提交，可分别 revert。

## Architecture Principles Compliance

- **SRP**：基类只负责字段填充与范围枚举，枚举器只负责单单位判定与伤害，子类只覆盖指令 id，工厂只构造，注册只登记，触及。
- **OCP**：以新增基类 / 子类 / 工厂 / 注册项扩展，不改 `getAbilityType()` / `createAbility()` 与既有能力类流程，触及。
- **LSP**：子类保持 `CAbilitySpell` / `CAbilityNoTargetSpellBase` 契约，枚举器实现 `CUnitEnumFunction`，触及。
- **DIP**：`CAbilityData` 依赖 `ObjectData` / `CAbilityTypeDefinition` 抽象，伤害枚举依赖 `CSimulation` 与 `CUnit` 接口，未触及（不改依赖方向）。
- **ISP**：不新增或拆分既有接口，未触及。
- **LoD**：枚举器只与相邻单位与施法者交互，不深入碰撞实现内部，触及。
- **CARP**：以组合（枚举器 + 基类）与最小继承实现复用，不引入新框架，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。
