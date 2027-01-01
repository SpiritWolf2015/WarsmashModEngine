# Proposal

## Why

`2027-01-01-slow-factor-shared-entries` 把两个共享条目按 code 分发后，
剩余 265 行 / 110 个 code 中用户点名的两处边界是
`dataDrivenPassives.json` 的 `Aliq liq4(D,修理允许)` 与
`areaWaveAbilities.json` 的 `ACbf`
`Ucs2(B,最大伤害)` / `Ucs3(C,距离)` / `Ucs4(D,最终区域)` /
`Nbf5(E,每秒伤害)`。
在 VM 上以 1.27a `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` /
`UI\WorldEditStrings.txt` 复核：
`ACbf`（Breath of Frost (Creep)）`DataA1=50`（伤害，既有配置已用）/
`DataB1=99999`（最大伤害）/ `DataC1=800`（距离）/
`DataD1=150`（最终区域）/ `DataE1=7`（每秒伤害），
`Area1=150`、`Rng1=700`、`Dur1=5` / `HeroDur1=5`、
`BuffID1=BCbf`，`targs1=ground,air`；
`Aliq`（Liquid Fire）的 `liq4`（`data=4`，修理允许，`bool`）
`DataD1=0`，`targs1=structure,enemy,neutral`。

`ACbf` 的「距离 / 最终区域 / 每秒伤害」三列可用既有组合形状表达：
`createLocationFromOffset(origin, dist, angle)` +
`iterateUnitsInRangeOfLocationMatchingCondition` 给出两段范围判定，
`createTimedTickingBuff` + `periodicExecute` + `damageTarget` 给出
每秒伤害，`getAbilityDataAsFloat` / `getAbilityArea` /
`getAngleBetweenLocations` / `getUnitLocation` 全部已注册。
`Ucs2(B,最大伤害)` 按标签是技能总伤害上限，但既有
`getTotalDamageDealt` 读的是 `ABAttackPreDamageListener` 的
`TOTALDAMAGEDEALT+castId` 单次攻击伤害结果，不是技能级累计，
按数据纪律不能拿它冒充总伤害上限。
`liq4` 的「不允许修理」是让**被燃烧建筑**成为不可修理目标；
既有 `disableWorkerAbilities` / `enableWorkerAbilities` 只作用于
单位自身的采集 / 建造 / 修理能力（变形语义），
`CAbilityRepair.innerCheckCanTarget` 经
`target.canBeTargetedBy(...)` 判定，尚无从 abilitybuilder
登记「禁止被修理」的动作或状态接缝，
`addTargetAllowed` / `removeTargetAllowed` 改的是 level data 的
全局目标允许列表。因此本批不冒充这两条完整行为，
把 `ACbf` 三条可表达行接成可复算配置、另把 `Ucs2` 与 `liq4`
精确登记为形状缺口（含所需接缝），并按里程碑 D4 验收链实测。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 在独占的 `areaWaveAbilities.json` 内给 `['ACbf']` 条目的
  `onEndCasting` 补第二段
  `iterateUnitsInRangeOfLocationMatchingCondition`：
  `location` 用 `createLocationFromOffset(origin=getTargetedLocation,
  dist=getAbilityDataAsFloat C, angle=getAngleBetweenLocations(
  origin=getUnitLocation(getCastingUnit), target=getTargetedLocation))`
  接 `Ucs3`，`range` 用 `getAbilityDataAsFloat D` 接 `Ucs4`；
  两段 iterate 的 `iterationActions` 都追加
  `createTimedTickingBuff(getFirstBuffId, getAbilityDuration)` +
  `addBuff(target=getEnumUnit, buff=getLastCreatedBuff)`，
  其 `onTickActions` 用 `periodicExecute` +
  `damageTarget(getAbilityDataAsFloat E)` 接 `Nbf5`。
- 同步 `AreaWaveAbilitiesConfigurationTest` 的 `range` 断言口径
  （允许 `getAbilityArea` 与 `getAbilityDataAsFloat`）、条目结构与
  形状断言，沿用里程碑 D4 验收链（纯配置变化沿用既有产物）。
- 在 design / spec / 验收记录中把 `Ucs2(B,最大伤害)` 与
  `liq4(D,修理允许)` 精确登记为剩余边界，并写明各自所需接缝：
  技能级累计伤害上限形状；`CAbilityRepair` 目标检查可读取的
  「禁止被修理」状态与对应 abilitybuilder 动作 / 状态形状。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  `areaWaveAbilities.json` / `dataDrivenPassives.json` 的语义行缺口清单。
- 本 change 不改生产 Java、不改门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，
  不启用 `abilities_main`，不改骨架计数口径，不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `breath-of-frost-wave-and-repair-boundaries`: 冰霜吐息用既有位置偏移 /
  范围迭代 / ticking buff 形状表达距离、最终区域与每秒伤害列的
  确定性接线判据，以及两条需新 Java 接缝的边界口径与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载本批接线契约。 -->

## Impact

- 触及 simulation / 锁步确定性：仅改 `abilityBehaviors` 声明式配置与解析契约单测，
  复用既有动作 / 回调 / buff 词汇；tick buff 只经 buff 生命周期挂载与移除，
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
