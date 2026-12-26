# Proposal

## Why

按 D5 的族顺序，本 change 承载「被动 / 光环 / orb」族。以 1.27a `AbilityData.slk` 的 420 个基 code 与
`warsmash.py audit-abilities` 的 221 个 todo 为输入，交叉 openwar3 的 `AURA_BUFFS`(14)、`ORB_ABILITIES`(24)、
`KNOWN_ABILITIES` 中 `target: passive`(98)，本族共 66 个 todo：光环 1（`Aapl`）、orb 22、被动 43。

只读核对发现该族基建在本项目**已存在**：`auras.json` 的 `AURA_STATS` 模板覆盖 openwar3 14 个光环中的 13 个，
`generalPassives.json` 用 `PASSIVE` + `addAttackPreDamageListener` / `createEvasionListener` /
`createDamageTakenModificationListener` 已完整实现 `AHbh` / `AOcr` / `ANdb` / `AEev` / `AIsr` 等被动，
`NonStackingStatBuff`、`CBuffAuraBase` / `CAbilityAuraBase`、`CAbilityColdArrows` 与 `CUnit` 的
`getPreDamageListenersForPriority` 接线齐备。因此本族策略是「优先用现有 abilitybuilder 数据驱动配置接线，
必要时补具名 Java 类」，而不是重造被动/光环系统。

## What Changes

- 新建 `abilityBehaviors` 配置，按 `AbilityMetaData.slk` 确认的字段语义为物品法球等攻击附带 code 接上 `PASSIVE` 行为，
  数值由 `getAbilityDataAsFloat` 从 SLK 字段读取。
- 补定向回归单测，断言新增配置可被 `AbilityBuilderParserUtil` 解析且 id 集合正确。
- 每批跑 `warsmash.py audit-abilities` 记录 todo 下降，并按 VM 全量同步 + 真红/真绿 + 整链 + native 冒烟验收。
- 同步 `docs/explanation/ability-registration.md` 的族进度。

## Capabilities

### New Capabilities

- `passive-aura-orb-family`: 被动 / 光环 / orb 族的数据驱动接线契约、字段语义口径与分批验收要求。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载行为契约。 -->

## Impact

- 触及 simulation / 锁步确定性：新增的是 `abilityBehaviors` 声明式配置，由既有 abilitybuilder 解析与
  `CUnitAttackPreDamageListener` 链路执行；不引入未播种 RNG 之外的随机源、墙钟时间或线程调度，
  20 Hz 固定步长与渲染线程状态所有权不变。随机判定沿用模板的 `randomBoundedFloat`（仿真种子随机）。
- 支持的 War3 资产版本：字段语义依据 1.27a 的 `AbilityMetaData.slk`（`Idam` = DataA 伤害量、`repeat=4`），
  不假设 1.33+ 模型格式或 Lua；ini 路径继续只用正斜杠。
- 边界：不启用 `abilities_main`，不改 16 项门禁 / 8 维度 / CI / AOT 元数据 / 依赖版本线；
  资产 SLK、临时 ini 与 native 冒烟日志不入库。本 change 只交付本族第一批配置，其余 todo 由本族后续批次推进。
