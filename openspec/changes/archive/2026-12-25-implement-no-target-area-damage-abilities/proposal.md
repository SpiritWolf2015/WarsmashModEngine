# Proposal

## Why

先按要求核对 `abilities_main` 启用链：`WarsmashGdxMapScreen.show()` 调 `Jass2.loadCommon(..., WarsmashConstants.JASS_FILE_LIST)` 后 `commonEnv.main()`；`abilitiesDefaults.j` 定义 `abilities_main`，但默认清单只有 `Scripts\common.j` / `Blizzard.j` / `war3map.j`，`CommonEnvironment.main()` 的 `getFunctionDefinitionByName("abilities_main")` 因此为 null，走 `InitializationDiagnostics.reportMissingThread("abilities_main")` 一次有界 WARN。链上其它部件齐备（`ForFiles` / `LoadScriptFile` / `GetEnumFilePath` / `RegisterAbilityStructType` 四个 native 均注册，`ForFiles` 的 listfile 前缀匹配在 Windows/Linux 分隔符下都成立，`scope ... initializer register` 由 `ExecuteFunc("init")` 触发）。启用只需在 ini `[Emulator] JassFileList` 追加 `Scripts\abilitiesDefaults.j`，但 `registerJassType` 会在 JASS 线程执行期把同名 code id 覆盖成 `CAbilityTypeJassDefinition`，替换前几批接回的 9 个 Java 实现与 `AHab` / `AHad` 的 JSON 实现，且该 JASS 实现路径从未运行时验证。因此本变更**不启用**脚本链，继续走 Java 硬编码路线。

按资产侧 1.27a `AbilityData.slk` / `UnitAbilities.slk` 的 `heroAbilList` 缺口，前两批已处理 12 个 code，仍有约 41 个无注册。本批从「无目标范围伤害」族新建通用实现并接线 3 个：`AUfn`（Lich - Frost Nova）、`ANbf`（Brewmaster - Breath of Fire）、`AEfk`（Warden - Fan of Knives）。它们的 SLK 行都以 `DataA1` 为伤害量、`Area1` 为作用范围（50/200、50/150、90/400），且 `OrderIds` 有 `frostnova` / `breathoffire` / `fanofknives` 常量。

## What Changes

- 新建 `CAbilityNoTargetAreaDamageBase`（读 `DataA` / `Area` 字段、枚举范围内敌方单位造成法术伤害）与 `CAreaDamageSpellEnum` 两个独立文件，作为该族的新实现，不套用 `CAbilityThunderClap` 的减速/攻速降低语义。
- 为 3 个 code 各建最小子类（只覆盖 `getBaseOrderId()`）与具名 `AbilityConstructor` 工厂，在 `registerCodes()` 的暗夜 / 不死 / 中立段补 3 行注册。
- 扩展 `CAbilityDataHeroSkillRegistrationTest` 断言 3 个 code 到具体子类与 `OrderIds` 常量，并直接构造 3 个新工厂断言返回类型。
- 不改 `CAbilityHero` / `CSimulation` 语义、不启用 `abilities_main`、不改 16 项门禁 / 8 维度 / CI / AOT 元数据 / 依赖版本线；不引入新框架或新依赖；资产 SLK 与临时提取程序不入库。

## Capabilities

### New Capabilities

- `no-target-area-damage-abilities`: 无目标范围伤害类英雄技能以新建通用 Java 实现接线到 `codeToAbilityTypeDefinition` 的可观测契约，含 `abilities_main` 启用链核对结论与「不启用」的边界。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载行为契约。 -->

## Impact

- 触及 simulation / 锁步确定性：新增的 AoE 伤害走 `CSimulation` 的 `enumUnitsInRange` 与 `CUnit.damage`，不引入未播种 RNG、墙钟时间或线程调度，不改 20 Hz 固定步长，游戏状态仍只在渲染线程访问。
- 支持的 War3 资产版本：选型依据为 1.27a（BLP/MPQ，`MaxPlayers=16`）的 `AbilityData.slk`，3 个代号均为 1.22–1.32.10 共有的英雄技能；不假设 1.33+ 模型格式或 Lua，ini 路径继续只用正斜杠。
- 边界：这是「按字段布局新建的通用 AoE 伤害实现」，数值由 SLK 驱动，但 Frost Nova 的减速、Breath of Fire 的锥形方向、Fan of Knives 的飞刀表现未实现；不做 native 冒烟或截图验收，不声称原版行为已对齐。
- 代码范围：`core/src/.../skills/` 下 2 个通用类与 3 个子类、`core/src/.../simulation/data/CAbilityData.java` 与同包 3 个工厂、`core/test/.../data/CAbilityDataHeroSkillRegistrationTest.java`、本 change 四件套。
- 规范约束：可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行红线、中文注释与英文运行输出、`check_java_format.py --base origin/main` 增量 ratchet、`python tools/check_all.py`、`openspec validate --strict` 与 `./gradlew build`；新增 `.java` 一律一文件一主体。
