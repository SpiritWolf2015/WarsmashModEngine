# Proposal

## Why

只读分析 `E:\learn\projects\java\github\W3AndroidEngine`（v0.6.163）后确认，本项目 `heroAbilList` 的 41 个缺口里有 21 个在该 fork 已有专用 Java 实现。按可移植性分成 A/B/C 三级，本变更是 A 级：4 个只需拆嵌套/匿名类、适配本项目 API 即可接线的技能——`AEer`（Keeper - Entangling Roots）、`ANdc`（Mal'Ganis - Dark Conversion）、`ANtm`（Alchemist - Transmute）、`AOfs`（Farseer - Far Sight）。

W3AndroidEngine 保留 lambda 与嵌套类型，本项目 H1/H2 禁止，因此不能直接复制：注册需具名 `AbilityConstructor` 工厂，私有嵌套 `CBuffRoots` 与匿名 `CAbilityProjectileListener` 需拆成独立顶层类，`CUnit.damage` 等签名差异需改写。

## What Changes

- 新增 4 个能力类、2 个 CBuff 类（`CBuffRoots`、`CBuffDarkConversion`）、1 个 `CTransmuteProjectileListener` 与 4 个具名工厂；在 `registerCodes()` 补 `AEer` / `ANdc` / `ANtm` / `AOfs` 共 4 行注册。
- 适配本项目 API：`War3ID.fromString` 代替 `fromFieldValue`，`CUnitRace.parseRace` + `CUnitType.getRace()` 代替 `getRaceName`，`damage(..., false, true, ...)` 代替 `CDamageFlags` 形式，`WarsmashConstants.SIMULATION_STEP_TIME` 代替 `CTimer.wholeSteps`；省略 W3AndroidEngine 独有的 `countFood` / `unitSummoned` / `onTickHeldByPause` / `isPositive` / 反隐等级与存档序列化。
- 扩展 `CAbilityDataHeroSkillRegistrationTest` 断言 4 个 code 到具体子类与 `OrderIds` 常量，并直接构造 4 个工厂。
- 不改 `CSimulation` / `CUnit` 等核心类、不启用 `abilities_main`、不改 16 项门禁 / 8 维度 / CI / AOT 元数据 / 依赖版本线；资产 SLK 与临时程序不入库。

## Capabilities

### New Capabilities

- `ported-tier-a-abilities`: 从其它 fork 移植的 A 级英雄技能以本项目规范（具名工厂、一文件一主体、无 lambda/switch）接线到 `codeToAbilityTypeDefinition` 的可观测契约，含「近似移植」的边界。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载行为契约。 -->

## Impact

- 触及 simulation / 锁步确定性：移植类走 `CSimulation` 既有 API，不引入未播种 RNG、墙钟时间或线程调度，不改 20 Hz 固定步长，游戏状态仍只在渲染线程访问。
- 支持的 War3 资产版本：选型依据为 1.27a 的 `AbilityData.slk`，4 个代号均为 1.22–1.32.10 共有；不假设 1.33+ 模型格式或 Lua，ini 路径继续只用正斜杠。
- 边界：这是近似移植——Dark Conversion 不触发召唤事件/食物计数，Far Sight 不实现反隐等级，暂停时 buff 计时不补偿；不做 native 冒烟或截图验收，不声称原版行为已对齐。
- 规范约束：可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行红线、中文注释与英文运行输出、`check_java_format.py --base origin/main` 增量 ratchet、`python tools/check_all.py`、`openspec validate --strict` 与 `./gradlew build`；新增 `.java` 一律一文件一主体。
