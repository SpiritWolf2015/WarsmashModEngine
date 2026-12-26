# Proposal

## Why

按 D5 的族顺序，「被动 / 光环 / orb」族已归档，下一个 change 承载「召唤 / 变形 / 物品」族。以
`warsmash.py audit-abilities --asset-codes` 的 149 个 todo 与 1.27a `Units\AbilityMetaData.csv` 的
`useSpecific` 语义列为输入，交叉 openwar3 的 `KNOWN_ABILITIES` 与 `SPELL_HANDLERS`，本族共 55 个 todo：
召唤子族 18（元数据有 `UnitID` 语义列）、变形子族 4（`Emeu` / `morphFlags` / Hex / Polymorph）、
物品子族 39（`AI*` 开头的物品能力，含与召唤重叠的 `AIbl` / `AIsh` / `AIpm` / `AImo`）。

只读核对发现该族基建在本项目**已存在**：`RaiseDead.json` 的 `NORMAL_AUTOTARGET` +
`createUnit` / `createTimedLifeBuff` / `for` 数据驱动召唤模板（覆盖 `Arai` `AIrd` `AUcb` `Avng`），
`Transformations.json` 的 `NORMAL_NOTARGET` + `alternateUnitId` 变形模板（覆盖 9 个 code），
`itemSimple.json` 的物品能力配置，以及硬编码注册里的具名召唤工厂。因此本族策略仍是
「优先用现有 abilitybuilder 数据驱动配置接线，必要时补具名 Java 类」，而不是重造召唤/变形系统。

## What Changes

- 按 `AbilityMetaData.csv` 的 `useSpecific` / `data` / `displayName` 与 `WorldEditStrings.txt`
  确认的字段语义，为召唤子族 code 接上由 `getAbilityUnitId` / `getAbilityDataAsInteger` /
  `getAbilityDuration` 驱动的 `NORMAL_POINTTARGET` 配置。
- 补定向回归单测，断言新增配置可被 `AbilityBuilderParserUtil` 解析且 id 集合、模板类型与字段来源正确。
- 每批跑 `warsmash.py audit-abilities` 记录 todo 下降，并按 VM 全量同步 + 真红/真绿 + 整链 +
  native 冒烟验收；同步 `docs/explanation/ability-registration.md` 的族进度。

## Capabilities

### New Capabilities

- `summon-transform-item-family`: 召唤 / 变形 / 物品族的数据驱动接线契约、字段语义口径与分批验收要求。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载行为契约。 -->

## Impact

- 触及 simulation / 锁步确定性：新增的是 `abilityBehaviors` 声明式配置，由既有 abilitybuilder 解析与
  `CSimulation.createUnitSimple` / `CBuffTimedLife` 链路执行；不引入未播种 RNG、墙钟时间或线程调度，
  20 Hz 固定步长与渲染线程状态所有权不变。
- 支持的 War3 资产版本：字段语义依据 1.27a 的 `AbilityMetaData.csv` / `AbilityData.csv` 与
  `UI\WorldEditStrings.txt`（UTF-8），不假设 1.33+ 模型格式或 Lua；ini 路径继续只用正斜杠。
- 边界：不启用 `abilities_main`，不改 16 项门禁 / 8 维度 / CI / AOT 元数据 / 依赖版本线；
  资产 SLK、临时 ini 与 native 冒烟日志不入库。本 change 按子族分批，第一批只交付守卫/召唤子族。
