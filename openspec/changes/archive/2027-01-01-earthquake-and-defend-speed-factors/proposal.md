# Proposal

## Why

`2027-01-01-unholy-frenzy-dot-and-cloud-fog-adjustments` 把 `Auhf` 收敛后，
剩余 259 行 / 109 个 code 中有两组「速度因素 / 单位降速」语义行
可用既有形状表达，且 1.27a 资产已给出确认数值：

- `areaWaveAbilities.json` 的 `AOeq`（Farseer - Earthquake）：
  `Oeq1(A,效果延迟)` / `Oeq2(B,每秒对建筑的伤害)` /
  `Oeq3(C,单位降速(%))` / `Oeq4(D,最终区域)`；
  `DataA1=0.5` / `DataB1=50` / `DataC1=0.75` / `DataD1=250`，
  `Area1=250`、`Dur1=25` / `HeroDur1=20`、
  `BuffID1=BOeq,BOea`、`EfctID1=XOeq`。
  既有条目是 `createTimedTickingBuff` + `periodicExecute` +
  `iterateUnitsInRangeOfLocationMatchingCondition` 的每秒范围伤害，
  `delaySeconds` 仍是硬编码 `rawFloat 1`、范围伤害没有减速。
- `reactions.json` 的 `AIdd`（Defend (Item)）：
  `Def3(C,移动速度因素)` / `Def4(D,攻击速度因素)`，
  `DataC1=0` / `DataD1=0`；既有条目是 `PASSIVE` +
  三个伤害修改 / 偏转监听器，没有属性 buff 组。

`2027-01-01-soul-burn-stat-buff-wiring` 给出把
`periodicExecute.delaySeconds` 由字面量换成
`getAbilityDataAsFloat B` 的先例；
`2027-01-01-slow-factor-shared-entries` 给出
`createTimedBuff` 内成对挂载 `MVSPDPCT` / `ATKSPD`
非叠加属性 buff 的先例；
`generalPassives.json` 的 `AUts` 给出 `PASSIVE` 条目在
`onAddAbility` / `onRemoveAbility` 直接成对挂载 / 移除
stat buff 的先例；`getAbilityDataAsFloat` /
`negativeFloat` / `getAllowStackingKey` /
`getStoredNonStackingStatBuffByKey` / `storeValueLocally` 均已注册。
因此本批不新增 Java 形状：给 `AOeq` 接 `Oeq1` / `Oeq3`、
给 `AIdd` 接 `Def3` / `Def4`，共四条速度因素行；
`Oeq4(D,最终区域)` 因缺少对应「距离」列、需波机制接缝，
与 `liq4` / `Ucs2` 及 `Ncr5` / `Ncr6`（仅限信息面板）
一起按数据纪律登记为边界。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 在独占的 `areaWaveAbilities.json` 内给 `AOeq` 的
  `periodicExecute.delaySeconds` 换成 `getAbilityDataAsFloat A`
  接 `Oeq1`；在 `iterationActions` 的 `damageTarget` 之后追加
  `createTimedBuff(getFirstBuffId, getAbilityDuration)` +
  `addBuff(target=getEnumUnit, buff=getLastCreatedBuff)`，
  其 `onAddActions` / `onRemoveActions` 用
  `MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat C)` 接 `Oeq3`，
  数值一律经数据回调读取、stat buff 成对挂载与移除。
- 在独占的 `reactions.json` 内给 `AIdd` 的 `onAddAbility` 追加
  两组 `createNonStackingStatBuff` +
  `addNonStackingStatBuff(getCastingUnit, ...)` +
  `storeValueLocally`，在 `onRemoveAbility` 追加两个
  `removeNonStackingStatBuff(getCastingUnit,
  getStoredNonStackingStatBuffByKey(...))`：
  `MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat C)` 接 `Def3`、
  `ATKSPD` + `negativeFloat(getAbilityDataAsFloat D)` 接 `Def4`；
  既有伤害修改 / 偏转监听器与移除动作不变。
- 同步 `AreaWaveAbilitiesConfigurationTest` 的形状断言，
  新增 `ReactionsConfigurationTest` 覆盖 `reactions.json` 的
  解析契约、id 集合与 stat buff 成对移除，
  沿用里程碑 D4 验收链（纯配置变化沿用既有产物）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  两个文件的语义行缺口清单；`Oeq4` / `liq4` / `Ucs2` /
  `Ncr5` / `Ncr6` 与其余无既有形状的语义字段按数据纪律登记边界。
- 本 change 不改生产 Java、不改门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，
  不启用 `abilities_main`，不改骨架计数口径，不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `earthquake-and-defend-speed-factors`: 地震效果延迟与单位降速、
  防御移动 / 攻击速度因素列经既有周期执行与非叠加属性 buff 形状的
  确定性接线判据、独占文件集合与统一验收链。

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
