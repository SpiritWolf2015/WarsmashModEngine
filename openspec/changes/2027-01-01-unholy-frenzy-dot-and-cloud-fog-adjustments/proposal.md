# Proposal

## Why

`2027-01-01-breath-of-frost-wave-and-repair-boundaries` 把 `ACbf` 收敛到
`Ucs2` 一行。按「配置已用 `dataField`」口径复算，剩余
262 行 / 110 个 code 中 `channelAbilities.json` 有三条同族、
可用既有形状表达的语义行：

- `Auhf`（Unholy Frenzy）：`Uhf1(A,攻击速度奖励(%))` 已由
  `2026-12-31-speed-stat-buff-wiring` 接成 `ATKSPD` stat buff，
  只剩 `Uhf2(B,每秒伤害)`。在 VM 上以 1.27a
  `Units\AbilityData.slk` 复核 `DataB1=4`、`Dur1=45` /
  `HeroDur1=45`、`BuffID1=BUhf`、`targs1=air,ground,organic`。
- `Aclf`（Cloud of Fog）：`Nsi1(A,攻击防止)` / `Nsi2(B,失误几率(%))`
  已有组合形状，只剩 `Nsi3(C,移动速度调整)` / `Nsi4(D,攻击速度调整)`；
  复核 `DataC1=0` / `DataD1=0`，`Dur1=30` / `HeroDur1=30`，
  `BuffID1=Bclf`。

`ABActionCreateTimedTickingBuff` 支持 `onTickActions` /
`onAddActions` / `onRemoveActions`，`periodicExecute` +
`damageTarget(getAbilityDataAsFloat ...)` 已由
`2027-01-01-soul-burn-stat-buff-wiring` 与
`2027-01-01-breath-of-frost-wave-and-repair-boundaries` 给出每秒伤害先例；
`createNonStackingStatBuff` / `addNonStackingStatBuff` /
`removeNonStackingStatBuff` / `negativeFloat` /
`getStoredNonStackingStatBuffByKey` / `storeValueLocally` 已由
`2026-12-31-speed-stat-buff-wiring` 与
`2026-12-31-poison-slow-stat-buff-wiring` 给出成对挂载先例。
因此本批不新增 Java 形状：把 `Auhf` 的 `createTimedBuff`
换成同槽兼容的 `createTimedTickingBuff` 并加 `onTickActions` 接 `Uhf2`，
给 `Aclf` 的既有 `createTimedBuff` 补两组 stat buff 接 `Nsi3` / `Nsi4`。
`liq4` 与 `Ucs2` 的形状缺口、其余无既有形状的语义字段按数据纪律登记边界。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 在独占的 `channelAbilities.json` 内把 `Auhf` 条目的
  `createTimedBuff(getFirstBuffId, getAbilityDuration)` 换成
  `createTimedTickingBuff`（`buffId` / `duration` / `onAddActions` /
  `onRemoveActions` 槽不变），补 `onTickActions`：
  `periodicExecute(delaySeconds=rawFloat 1, unique=rawString unholyFrenzyDot)`，
  `periodicActions` 为 `damageTarget(source=getBuffCastingUnit,
  target=getBuffedUnit, damageType=MAGIC, damage=getAbilityDataAsFloat B)`。
- 给 `Aclf` 条目的 `createTimedBuff` 的 `onAddActions` /
  `onRemoveActions` 补两组非叠加属性 buff：
  `MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat C)` 接 `Nsi3`、
  `ATKSPD` + `negativeFloat(getAbilityDataAsFloat D)` 接 `Nsi4`；
  既有失误几率监听器与成对移除动作不变。
- 同步 `ChannelAbilitiesConfigurationTest` 的形状与数据字段断言，
  沿用里程碑 D4 验收链（纯配置变化沿用既有产物）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  `channelAbilities.json` 语义行缺口清单；`liq4` / `Ucs2` 与
  其余无既有形状的语义字段按数据纪律登记为剩余边界。
- 本 change 不改生产 Java、不改门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，
  不启用 `abilities_main`，不改骨架计数口径，不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `unholy-frenzy-dot-and-cloud-fog-adjustments`: 狂热每秒伤害与云雾速度调整
  列经既有 ticking buff 与非叠加属性 buff 形状的确定性接线判据、
  独占文件集合与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载本批接线契约。 -->

## Impact

- 触及 simulation / 锁步确定性：仅改 `abilityBehaviors` 声明式配置与解析契约单测，
  复用既有动作 / 回调 / buff 词汇；stat buff 只经 buff 生命周期挂载与移除，
  不改 `CAbilityData` 分派链路、20 Hz 固定步长与渲染线程状态所有权，
  不引入未播种 RNG、墙钟时间或线程调度。
- 支持的 War3 资产版本：语义来源为 1.27a `Units\AbilityMetaData.slk` /
  `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`，不假设 1.33+ 模型格式或 Lua。
- 许可与来源边界：openwar3 为 MIT 只读参考（`AGENTS.md:144` 的
  "Warsmash: study, don't lift"），本项目 AGPL-3.0 下不搬运 TS 源码、
  不引入新依赖；其 docs 结论标 `[待核]`。
- 冻结边界：不新增 `tools/checks/check_*.py`、不改 `check_all.py` 自动发现与
  16 项门禁数量 / 8 评审维度 / CI 步骤 / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线；资产 SLK、临时 ini 与运行日志不入库；
  远端同步仍归程序员手动。
