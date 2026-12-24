# Proposal

## Why

上一批 `fix-archmage-water-elemental-registration` 只恢复了 `AHwe` 一行。盘点 `CAbilityData.registerCodes()` 的三条注册路径后发现：硬编码生效 73 个、`core/assets/abilityBehaviors/*.json` 94 个去重 id、`resources/Scripts/Abilities/**` 的 11 个 JASS 注册默认未启用；`CAbilityData.java` 里仍有 10 行被注释的注册，其中 9 个是人族英雄技能。逐一核对发现这 9 个里 8 个的 Java 实现类都已存在（`CAbilityHolyLight` / `CAbilityDivineShield` / `CAbilityResurrect` / `CAbilityBlizzard` / `CAbilityMassTeleport` / `CAbilityThunderBolt` / `CAbilityThunderClap` / `CAbilityAvatar`），只差用符合 H2 的具名 `AbilityConstructor` 接回注册表；第 9 个 `AHab`（辉煌光环）已由 `auras.json` 以 `AURA_STATS` 模板覆盖，`Acoi` 也已在 JSON 中，二者不需重复登记。

本变更作为「按批次补」的批次 1，把这 8 个技能接回硬编码注册表，扩展回归单测并在 Debian 13 VM 上编译、运行单测验证。

## What Changes

- 新增 7 个具名顶层工厂类（`CAbilityDataFactoryHolyLight` / `DivineShield` / `Resurrect` / `Blizzard` / `MassTeleport` / `ThunderClap` / `Avatar`），`AHtb` 复用既有 `CAbilityDataFactory_CAbilityThunderBolt`（与 `ANfb` 同一 Java 实现）。
- 在 `CAbilityData.registerCodes()` 恢复 `AHhb` / `AHds` / `AHre` / `AHbz` / `AHmt` / `AHtb` / `AHtc` / `AHav` 共 8 行注册，统一用 `CAbilityTypeDefinitionSpellBase` + 具名工厂，不引入 lambda；`AHab` 留一行中文注释说明由 JSON 覆盖。
- 把 `CAbilityDataHeroSkillRegistrationTest` 泛化为多代号内存装配，新增 8 个注册代号到具体能力类的断言与 7 个新工厂的直接构造断言；未注册对照改用自定义 `A000`，避免随后续批次恢复注册而失效。
- 同步更新上一批 change 制品与 `docs/development/build-and-test.md` 中「`AHbz` 仍被注释」的措辞，保持规格与代码一致。
- 不改 `CAbilityHero` / `CSimulation` 语义、不启用 `abilities_main` JASS 脚本链、不改 16 项门禁 / 8 维度 / CI / AOT 元数据 / 依赖版本线；不引入新框架或新依赖。

## Capabilities

### New Capabilities

- `human-hero-ability-registrations`: 人族英雄技能代号经 `CAbilityData.registerCodes()` 解析为由具名 `AbilityConstructor` 构造的具体能力类的可观测契约，含复用既有工厂与「不重复登记已由 JSON 覆盖的代号」的边界。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载行为契约。 -->

## Impact

- 触及 simulation / 锁步确定性：只新增注册项与工厂类，不往既有 simulation 类新增方法体、不改 20 Hz 固定步长、随机数仍用 `simulation.getSeededRandom()`、游戏状态仍只在渲染线程访问，确定性不受影响。
- 支持的 War3 资产版本：8 个代号均为 1.22–1.32.10 共有的人族英雄技能；验收覆盖 1.27a（BLP/MPQ，`MaxPlayers=16`），不假设 1.33+ 模型格式或 Lua，ini 路径继续只用正斜杠。
- 代码范围：`core/src/.../simulation/data/CAbilityData.java` 与同包 7 个新工厂、`core/test/.../data/CAbilityDataHeroSkillRegistrationTest.java`、两个 change 制品与 `docs/development/build-and-test.md`。
- 规范约束：可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行红线、中文注释与英文运行输出、`check_java_format.py --base origin/main` 增量 ratchet、`python tools/check_all.py`、`openspec validate --strict` 与 `./gradlew build`；新增 `.java` 一律一文件一主体。
