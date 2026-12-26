# Proposal

## Why

按 D5 的族顺序，「召唤 / 变形 / 物品」族已归档，audit 的 todo 由 149 降至 92。下一个 change 承载
「引导 / 波次 / 区域」族。以 `warsmash.py audit-abilities --asset-codes` 的 92 个 todo、
1.27a `Units\AbilityMetaData.csv` 的 `useSpecific` 语义列、`Units\AbilityData.csv` 的 `Area1` / `Cast1`
数值列与 openwar3 `SPELL_HANDLERS` 的 channel / wave / `launchWave` / `fireSalvo` / `tickDrains`
关键词为输入，本族共 33 个 todo：区域子族 26（`Area1` 非空）、引导/波次子族 11（handler 含
引导或波次调用）、`Cast1>0` 的引导 3（`Amfl` / `Apos` / `Arpb`），含重叠。

只读核对发现该族基建在本项目**已存在**：`hostileDotAuras.json` 的 `createTimedTickingBuff` +
`periodicExecute` 周期结算，`itemAbilityActives.json` 与 `humanHeroActives.json` 的
`iterateUnitsInRangeOfLocationMatchingCondition` 范围迭代，`complexSummons.json` 的
`beginChanneling` / `finishChanneling`，以及 `createTimer` / `for` 等结构动作。因此本族策略仍是
「优先用现有 abilitybuilder 数据驱动配置接线，必要时补具名 Java 类」，而不是重造区域或引导系统。

## What Changes

- 按 `AbilityMetaData.csv` 的 `useSpecific` / `data` / `displayName` 与 `UI\WorldEditStrings.txt`
  确认的字段语义，为区域 / 波次 / 引导子族接上由 `getAbilityArea` / `getAbilityDataAsFloat` /
  `getAbilityDuration` / `getAbilityCastTime` 驱动的声明式配置。
- 补定向回归单测，断言新增配置可被 `AbilityBuilderParserUtil` 解析且 id 集合、模板类型与字段来源正确。
- 每批跑 `warsmash.py audit-abilities` 记录 todo 下降，并按 VM 全量同步 + 真红/真绿 + 整链 +
  native 冒烟验收；同步 `docs/explanation/ability-registration.md` 的族进度。

## Capabilities

### New Capabilities

- `channel-wave-area-family`: 引导 / 波次 / 区域族的数据驱动接线契约、字段语义口径与分批验收要求。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载行为契约。 -->

## Impact

- 触及 simulation / 锁步确定性：新增的是 `abilityBehaviors` 声明式配置，由既有 abilitybuilder 解析与
  `CSimulation` 现有周期 / 范围结算链路执行；不引入未播种 RNG、墙钟时间或线程调度，
  20 Hz 固定步长与渲染线程状态所有权不变。
- 支持的 War3 资产版本：字段语义依据 1.27a 的 `AbilityMetaData.csv` / `AbilityData.csv` 与
  `UI\WorldEditStrings.txt`（UTF-8），不假设 1.33+ 模型格式或 Lua；ini 路径继续只用正斜杠。
- 边界：不启用 `abilities_main`，不改 16 项门禁 / 8 维度 / CI / AOT 元数据 / 依赖版本线；
  资产 SLK、临时 ini 与 native 冒烟日志不入库。本 change 按子族分批，第一批只交付区域/波次子族。
