# Proposal

## Why

按资产侧清单推进：在 Debian 13 VM 上用项目自带的 `mpq` 读取器从 1.27a 的 `war3.mpq` / `War3Patch.mpq` / `War3x.mpq` 提取 `Units\AbilityData.slk`、`Units\UnitAbilities.slk` 与 `Units\AbilityMetaData.slk`，按 ini 的优先级合并后得到 801 个能力 alias、420 个不同 `code`、`UnitAbilities.slk` 的 `heroAbilList` 涉及 102 个 code；对照注册表三条路径的 174 个 key，其中 171 个命中 SLK 的 code，仍有 **48 个对战英雄技能 code 无任何注册**，249 个 SLK code 总体缺失。

按「有 Java 实现或可复用工厂」筛选，首批选 4 个召唤系技能：`AEsv`（Warden - Spirit of Vengeance）、`ANlm`（Firelord - Summon Lava Spawn）、`ANvc`（Firelord - Volcano）、`AOwd`（Shadow Hunter - Serpent Ward）。客观依据是它们的 SLK 行同时带 `UnitID1`（召唤单位，如 `espv` / `nlv1` / `Volc` / `osp1`）与数量型 `DataA1`（1 / 1 / 3 / 1），与 `CAbilitySummonWaterElemental.populateData()` 读取的 `UnitID` / `DataA` / buff / `Area` 字段布局一致；`OrderIds` 里也有 `spiritofvengeance` / `lavamonster` / `volcano` / `ward` 常量，可用最小子类覆盖 `getBaseOrderId()` 避免 4 个技能共用 `waterelemental` 指令。

本变更作为「按批次补」的批次 2，把这 4 个 code 接回硬编码注册表，扩展回归单测并在 VM 上编译、运行单测验证。

## What Changes

- 新增 4 个 `CAbilitySummonWaterElemental` 最小子类（各一文件，只覆盖 `getBaseOrderId()`）与 4 个具名 `AbilityConstructor` 工厂。
- 在 `CAbilityData.registerCodes()` 的兽族 / 暗夜 / 中立段补 `AOwd` / `AEsv` / `ANlm` / `ANvc` 共 4 行注册，统一用 `CAbilityTypeDefinitionSpellBase` + 具名工厂，不引入 lambda。
- 扩展 `CAbilityDataHeroSkillRegistrationTest`：断言 4 个 code 解析到对应子类与 `OrderIds` 常量，并直接构造 4 个新工厂断言返回类型。
- 不改 `CAbilityHero` / `CSimulation` 语义、不启用 `abilities_main` JASS 脚本链、不改 16 项门禁 / 8 维度 / CI / AOT 元数据 / 依赖版本线；不引入新框架或新依赖；不把资产 SLK 或临时提取程序写入仓库。

## Capabilities

### New Capabilities

- `summon-family-hero-ability-registrations`: 召唤系英雄技能代号经资产 SLK 字段选型、以最小子类复用既有召唤实现并登记到 `codeToAbilityTypeDefinition` 的可观测契约，含「基础指令不串用」与「只选字段布局一致者」的边界。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载行为契约。 -->

## Impact

- 触及 simulation / 锁步确定性：只新增注册项、最小子类与工厂，不往既有 simulation 类新增方法体、不改 20 Hz 固定步长、随机数仍用 `simulation.getSeededRandom()`、游戏状态仍只在渲染线程访问，确定性不受影响。
- 支持的 War3 资产版本：选型依据为 1.27a（BLP/MPQ，`MaxPlayers=16`）的 `AbilityData.slk`，4 个代号均为 1.22–1.32.10 共有的英雄技能；不假设 1.33+ 模型格式或 Lua，ini 路径继续只用正斜杠。
- 边界：这是「语义近似接线」——数值由 SLK 字段驱动，但召唤物的行为、定时生命与特效是否与原版一致需要运行时实测，本变更不做 native 冒烟或截图验收，不声称对战已实测可玩。
- 代码范围：`core/src/.../skills/` 下 4 个新子类、`core/src/.../simulation/data/CAbilityData.java` 与同包 4 个新工厂、`core/test/.../data/CAbilityDataHeroSkillRegistrationTest.java`、本 change 四件套。
- 规范约束：可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行红线、中文注释与英文运行输出、`check_java_format.py --base origin/main` 增量 ratchet、`python tools/check_all.py`、`openspec validate --strict` 与 `./gradlew build`；新增 `.java` 一律一文件一主体。
