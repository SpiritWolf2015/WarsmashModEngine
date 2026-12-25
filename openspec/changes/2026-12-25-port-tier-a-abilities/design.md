# Design

## Context

来源项目 `W3AndroidEngine`（git `3c4371aa`，v0.6.163）的 `CAbilityData.java` 有 199 个生效硬编码注册，全部用 lambda 传给嵌套 `AbilityConstructor`；本项目 H2 禁止 lambda、H1 要求一文件一主体，且 `AbilityConstructor` 已拆成同包顶层接口（签名一致）。

A 级 4 个的选点依据：无 lambda/switch/存档依赖，且 import 层面缺失依赖最少。逐个核对后又发现 W3AndroidEngine 与本项目存在 API 差异，需在实现里改写：

| W3AndroidEngine API | 本项目替代 |
|---|---|
| `War3ID.fromFieldValue(...)` | `War3ID.fromString(...)` |
| `game.getUnitData().getRaceName(typeId)` | `CUnitRace.parseRace(race).equals(unitType.getRace())` |
| `unit.damage(game, source, CDamageFlags, ...)` | `unit.damage(game, source, false, true, ...)` |
| `CTimer.wholeSteps(duration)` | `(int) (duration / WarsmashConstants.SIMULATION_STEP_TIME)` |
| `CTimedCircleFogModifier(..., detectLevels)` | 五参构造，省略反隐等级 |
| `game.countFood` / `game.unitSummoned` / `CBuffTimed.onTickHeldByPause` / `isPositive` | 本项目无，省略 |

## Goals / Non-Goals

**Goals:**

- 以本项目规范移植 4 个技能并接线，每个有独立基础指令 id，不改核心类。
- 扩展单测并在 VM 上编译、跑单测与整链验证；保持 20 Hz 锁步确定性与全部冻结门禁不变。

**Non-Goals:**

- 不补 B/C 级所需的基础设施（`CAreaTargetVisibility`、`CBuffSpellArt`、`CHarmfulAreas` 等），不改 `CSimulation` / `CUnit`。
- 不实现反隐等级、召唤事件、食物计数与暂停补偿，不声称原版行为已对齐。
- 不启用 `abilities_main`、不改门禁数量、CI、AOT 元数据或依赖版本线。

## Decisions

### D1 具名工厂 + 拆嵌套/匿名类

每个技能一个顶层具名 `AbilityConstructor` 工厂；`CBuffRoots` 从私有静态嵌套类拆为独立文件，`CAbilityTransmute` 的匿名 `CAbilityProjectileListener` 拆为 `CTransmuteProjectileListener`。`CBuffDarkConversion` 直接作为独立文件移植。全部注册用 `new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryXxx())`。

### D2 最小适配，不改核心类

上表的 API 差异都在移植类内部吸收；缺失的 W3AndroidEngine 独有语义（召唤事件、反隐等级、暂停补偿）在 `proposal` 与本文件里如实记录为近似边界，留给后续批次按需补核心 API。

### D3 单测沿用多代号内存装配

`abilityData(String... ids)` 已由前几批建立。新增 `portedTierAAbilitiesResolveToTheirClasses()` 断言 4 个 code 到具体子类与 `OrderIds` 常量，`namedTierAConstructorsReturnTheirSpells()` 直接构造 4 个工厂；注册缺失或工厂错配都会真红，自定义 `A000` 未注册对照保持不变。

### D4 验证口径

沿用前几批的 VM 同步口径（`git archive` → 按 `git ls-files` 归一化 CRLF→LF → 最小 git 基线 → `update-ref`），在 VM 上跑 `:core:test --tests ...`、`warsmash.py test --lite`、`./gradlew build` 与 `warsmash.py verify --skip-build`，本机只做静态门禁与提交。

## Risks / Trade-offs

- [近似移植与原版机制不一致] → 明确边界，不做运行时冒烟；后续批次可按需补核心 API。
- [W3AndroidEngine 源码缩进混合空格/TAB，复制后触发格式门禁] → 全部按 TAB 缩进重写，提交前跑 `check_java_format.py --base origin/main`。
- [API 差异导致编译失败] → 先做一次 VM `:core:compileJava` 编译探测（实测发现 `getRaceName` 缺失并改用 `CUnitRace`），再继续制品与单测。
- [`CAbilityData.java` 改动触发增量格式 ratchet 全文件检查] → 该文件前几批已收敛，新增行遵守 TAB 缩进 / 120 行宽 / 注释紧贴。

## Migration Plan

无数据或配置迁移。顺序：能力类与依赖（1.x）→ 注册行与单测（2.x）→ 本机门禁与本地提交 → VM 同步、编译、单测、整链验收（3.x）→ 报告本地提交 hash 并明确**未推送**。回退策略：能力类、工厂、注册行、单测、制品分层提交，可分别 revert。

## Architecture Principles Compliance

- **SRP**：每个能力类只负责一种技能，buff/listener/工厂各司其职，触及。
- **OCP**：以新增类与注册项扩展，不改 `getAbilityType()` / `createAbility()` 与核心类流程，触及。
- **LSP**：移植类保持 `CAbilitySpell` / `CAbilityTargetSpellBase` / `CBuffTimed` 契约，触及。
- **DIP**：`CAbilityData` 依赖 `ObjectData` / `CAbilityTypeDefinition` 抽象，未触及（不改依赖方向）。
- **ISP**：不新增或拆分既有接口，未触及。
- **LoD**：移植类只与相邻 `CSimulation` / `CUnit` API 交互，触及。
- **CARP**：以组合（buff、listener、工厂）实现复用，不引入新框架，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。
