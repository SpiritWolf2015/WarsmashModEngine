# Proposal

## Why

按 D5 的族顺序，「引导 / 波次 / 区域」族已归档，audit 的 todo 由 92 降至 59。下一个 change 承载
「建筑 / 单位能力」族。以 `warsmash.py audit-abilities --asset-codes` 的 59 个 todo、
1.27a `Units\AbilityMetaData.csv` 的 `useSpecific` 语义列与 `Units\AbilityData.csv` 的
`item` / `hero` / `Data*` 数值列为输入，本族共 56 个 todo：建筑/单位通用能力 29 个
（无 `useSpecific` 语义行，含 6 个 `*bu` 建造类与售卖/训练/运输/单位状态开关），
单位状态法术 27 个（有确认语义行、且非英雄技能）。另 3 个英雄技能
（`AUfa` / `AUfu` / `ANso`）留 D5 的「英雄技能补完」族。

只读核对发现该族基建在本项目**已存在**：`PASSIVE` 无动作占位注册（第十批与物品族既有口径）、
`PASSIVE_STATS` 数值模板、`createTimedBuff` / `createTimedTickingBuff` + `periodicExecute`、
`iterateUnitsInRangeOfLocationMatchingCondition`、`heal` / `damageTarget` 等。因此本族策略仍是
「优先用现有 abilitybuilder 数据驱动配置接线，必要时补具名 Java 类」，而不是重造单位能力系统。

## What Changes

- 按 `AbilityMetaData.csv` 的 `useSpecific` / `data` / `displayName` 与 `UI\WorldEditStrings.txt`
  确认的字段语义，为有语义行的单位状态法术接上由 `getAbilityDataAsFloat` / `getAbilityDuration` /
  `getAbilityArea` 驱动的声明式配置；无语义行的建筑/单位通用能力做无动作 `PASSIVE` 占位注册。
- 补定向回归单测，断言新增配置可被 `AbilityBuilderParserUtil` 解析且 id 集合、模板类型、
  占位边界与字段来源正确。
- 每批跑 `warsmash.py audit-abilities` 记录 todo 下降，并按 VM 全量同步 + 真红/真绿 + 整链 +
  native 冒烟验收；同步 `docs/explanation/ability-registration.md` 的族进度。

## Capabilities

### New Capabilities

- `building-unit-abilities-family`: 建筑 / 单位能力族的数据驱动接线契约、占位注册口径与分批验收要求。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载行为契约。 -->

## Impact

- 触及 simulation / 锁步确定性：新增的是 `abilityBehaviors` 声明式配置，由既有 abilitybuilder 解析与
  `CSimulation` 现有周期 / 范围结算链路执行；不引入未播种 RNG、墙钟时间或线程调度，
  20 Hz 固定步长与渲染线程状态所有权不变。
- 支持的 War3 资产版本：字段语义依据 1.27a 的 `AbilityMetaData.csv` / `AbilityData.csv` 与
  `UI\WorldEditStrings.txt`（UTF-8），不假设 1.33+ 模型格式或 Lua；ini 路径继续只用正斜杠。
- 边界：不启用 `abilities_main`，不改 16 项门禁 / 8 维度 / CI / AOT 元数据 / 依赖版本线；
  资产 SLK、临时 ini 与 native 冒烟日志不入库。本 change 按子族分批，第一批只交付
  建筑/单位通用能力子族。
