# Design

## Context

资产清单来自 Debian 13 VM 上 `/root/Public/war3-1.27a/` 的四个 MPQ；用仓库自带的 `core/src/mpq/` 读取器（`MpqDataSource` + `MPQArchive`）在 VM 临时目录提取，未把 SLK 或临时 Java 程序写入仓库。按 `warsmash-linux.ini` 的 `[DataSources]` 顺序合并 `war3.mpq` → `War3Patch.mpq` → `War3x.mpq`：

| 盘点项 | 数量 |
|---|---|
| `AbilityData.slk` 合并 alias | 801 |
| 不同 `code` | 420 |
| `UnitAbilities.slk` 的 `heroAbilList` 涉及 code | 102 |
| 注册表三条路径并集（硬编码 81 / JSON 94 / JASS 11） | 174 |
| 其中命中 SLK code | 171 |
| SLK code 无任何注册 | 249 |
| `heroAbilList` 中无任何注册 | 48 |

`CAbilityData.getAbilityType()` 用 `GameObject.readSLKTag("code")` 取基础能力代码再查 `codeToAbilityTypeDefinition`，因此缺口清单以 `code` 而非 alias 为准。48 个里绝大多数没有专用 Java 实现，不能凭技能名乱接。

## Goals / Non-Goals

**Goals:**

- 以资产 SLK 的客观字段为依据，从 48 个英雄技能缺口中选出可安全复用既有召唤实现的 4 个，接回硬编码注册表。
- 每个新代号有独立的基础指令 id，不串用 `waterelemental`。
- 扩展回归单测并在 VM 上编译、跑单测与整链验证；保持 20 Hz 锁步确定性与全部冻结门禁不变。

**Non-Goals:**

- 不把 48 个缺口一次性补齐，不按技能名猜测复用（例如 Rain of Fire / Frost Nova / Mirror Image 等字段布局或机制与现有 Java 类不一致，需单独批次实现新类）。
- 不启用 `abilities_main` JASS 脚本链、不改 JSON 配置、不改 `CAbilityData` 既有流程、门禁数量、CI、AOT 元数据或依赖版本线。
- 不做 native 冒烟或截图验收，不声称这 4 个技能在对战中的召唤行为已与原版一致。

## Decisions

### D1 以 SLK 字段布局作为「可复用工厂」的判据

`CAbilitySummonWaterElemental.populateData()`（`skills/human/archmage/CAbilitySummonWaterElemental.java:27`）读 `UnitID<level>` 作召唤单位、`DataA<level>` 作数量、`getBuffId()` 作定时生命 buff、`Area<level>` 作落点距离。筛选 48 个缺口的 SLK 行，只有同时具备 `UnitID1` 与数量型 `DataA1` 的召唤系技能与之匹配：

| code | comments（SLK） | UnitID1 | DataA1 | OrderIds |
|---|---|---|---|---|
| `AEsv` | Warden - Spirit of Vengeance | `espv` | 1 | `spiritofvengeance` |
| `ANlm` | Firelord - Summon Lava Spawn | `nlv1` | 1 | `lavamonster` |
| `ANvc` | Firelord - Volcano | `Volc` | 3 | `volcano` |
| `AOwd` | Shadow Hunter - Serpent Ward | `osp1` | 1 | `ward` |

排除 `ANef`（`UnitID1` 为空、`DataA1` 是单位列表）、`AUin` / `AUls` / `ANdo`（`DataA1` 语义不是召唤数量）、`ANcr` / `ANrg`（变形而非召唤）等，避免接线后数值语义错位。

### D2 最小子类覆盖 `getBaseOrderId()`，而非直接复用 `CAbilityDataFactorySummonWaterElemental`

直接复用该工厂会让 4 个技能的 `getBaseOrderId()` 都返回 `OrderIds.waterelemental`，命令卡与施法指令串用。既有 `CAbilitySummonOwlScout extends CAbilitySummonWaterElemental` 只覆盖 `getBaseOrderId()` 返回 `OrderIds.scout`，证明这是项目既有做法。因此每个代号一个最小子类（一文件一主体）+ 一个具名工厂，复用 `populateData()` / `doEffect()` 的召唤逻辑，只改指令 id（CARP / SRP）。

### D3 单测沿用多代号内存装配

`abilityData(String... ids)` 已由批次 1 建立，新增两组断言：`summonFamilyRegistrationsResolveToTheirAbilities()` 用 `createAbility()` 断言 4 个具体子类与对应 `OrderIds` 常量，`namedSummonConstructorsReturnTheirSpells()` 直接构造 4 个新工厂断言返回类型。注册缺失或工厂错配都会真红；自定义 `A000` 的未注册对照保持不变。

### D4 验证口径

沿用前两批的 VM 同步口径（`git archive` → 按 `git ls-files` 归一化 CRLF→LF → 最小 git 基线 → `update-ref`），在 VM 上跑 `:core:test --tests ...`、`warsmash.py test --lite`、`./gradlew build` 与 `warsmash.py verify --skip-build`，本机只做静态门禁与提交。

## Risks / Trade-offs

- [语义近似接线导致对战效果与原版不一致] → 只选字段布局一致的召唤系技能，`Goals` 明确不做运行时冒烟，不虚构通过结论；后续批次如需精确行为应新建专用 `CAbility*` 实现。
- [新子类 / 工厂类名触发 `FMT_NAMING` 或一文件一主体违规] → PascalCase 命名、一文件一主体，提交前跑 `check_java_format.py --base origin/main` 与 `check_java_hotswap_shape.py`。
- [`CAbilityData.java` 改动触发增量格式 ratchet 全文件检查] → 该文件前两批已收敛，新增行遵守 TAB 缩进 / 120 行宽 / 注释紧贴，门禁实测为准。
- [资产 SLK 提取程序污染仓库] → 提取与解析都在 VM 的 `/tmp`，仓库内不留 SLK、脚本或临时 Java 文件。

## Migration Plan

无数据或配置迁移。顺序：子类与工厂（1.x）→ 注册行与单测（2.x）→ 本机门禁与本地提交 → VM 同步、编译、单测、整链验收（3.x）→ 报告本地提交 hash 并明确**未推送**。回退策略：子类、工厂、注册行、单测、制品分层提交，可分别 revert。

## VM 验收记录（2026-12-24）

按 D4 的同步口径把本机 HEAD `ca4f3b29` 同步到 Debian 13 XFCE VM，归一化 5209 / 5220 个含 CRLF 的文本文件后建最小 git 基线 `641aee9`，`git update-ref refs/remotes/origin/main HEAD`。

- `:core:test --tests ...CAbilityDataHeroSkillRegistrationTest`：`BUILD SUCCESSFUL`，JUnit `tests=8 failures=0 errors=0 skipped=0`。
- 真红核对：VM 副本临时移除 `AOwd` 注册行 → `tests=8 failures=1`（`summonFamilyRegistrationsResolveToTheirAbilities`）；还原后 `BUILD SUCCESSFUL`。按 Goals 的边界，未做 native 冒烟或截图，不声称这 4 个技能的召唤行为已与原版一致。
- 六模块 `python3 tools/warsmash.py test --lite`：1167 tests / 0 failures / 0 errors / 0 skipped（`core` 756，比上一批 +2）。
- `./gradlew build`：51 tasks，`BUILD SUCCESSFUL`。
- `python3 tools/warsmash.py verify --skip-build`：`16 checks, 0 issues`、`openspec validate --all --strict` 82 passed / 0 failed、总行覆盖 30214/118639 (25.47%)、分支 8545/47763 (17.89%)、`OK: coverage gate passed`、变更行门禁 `SKIP: changed-line gate has no instrumented changed lines`。`check_java_format` 在 VM 上因 `origin/main = HEAD` 报 SKIP；本机侧对 17 个变更手写 Java 文件为 0 errors。
- 剩余缺口：`heroAbilList` 中仍有 44 个 code 无任何注册，SLK 全部 code 中仍有 245 个缺失；它们大多需要新建专用 Java 实现，留待后续批次按字段布局逐批评估。

## Architecture Principles Compliance

- **SRP**：每个子类只覆盖指令 id，每个工厂只构造一种能力，注册表只登记，测试只断言，触及。
- **OCP**：以新增子类 / 工厂 / 注册项扩展，不改 `getAbilityType()` / `createAbility()` 与 `CAbilitySummonWaterElemental` 既有流程，触及。
- **LSP**：子类继承 `CAbilitySummonWaterElemental` 且只覆盖 `getBaseOrderId()`，保持 `CAbilitySpell` 契约，触及。
- **DIP**：`CAbilityData` 依赖 `ObjectData` / `CAbilityTypeDefinition` 抽象，未触及（不改依赖方向）。
- **ISP**：不新增或拆分接口，未触及。
- **LoD**：测试只与 `CAbilityData` 公开方法及返回类型交互，触及。
- **CARP**：继承既有召唤实现复用其填充与施法逻辑，不引入新框架，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。
