# Proposal

## Why

`2026-12-31-replenish-threshold-precision` 接上了同族 Replenish 的 `Rpb3` / `Rpb4`。
按更准确的「配置已用 `dataField`」口径复算，剩余 305 行 / 120 个 code 中
`precisionAlignedSkeletonClearance.json` 的 `AIcf`（ItemCloakOfFlames）仍留
`Icfm(B,每秒消耗魔法)` 与 `Icfx(C,额外魔法要求)` 两条确认语义行：
`Icfx 额外魔法要求` 是典型的魔法阈值判定，而
`if` / `f>=` / `getUnitCurrentMana` / `getAbilityDataAsFloat` /
`createTimedTickingBuff` / `periodicExecute` / `subtractMp` 均已注册。
此前 P1 把该 id 从骨架文件迁出后只接了一次性范围伤害，
与 `Icfd(A,每个持续时间的伤害)` / `Icfm(B,每秒消耗魔法)` 的周期语义不符。
继续把它们挂成缺口会让完整技能功能实现的进度尺停在注册覆盖上，
因此需要按里程碑 D2 派生契约把这一族阈值 + 周期精度接线落地。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 在独占的 `precisionAlignedSkeletonClearance.json` 内把 `AIcf` 的
  `onEndCasting` 由一次性 `iterateUnitsInRange...` + `damageTarget(A)`
  改为既有 `createTimedTickingBuff` + `periodicExecute(delaySeconds=rawFloat 1)`：
  内层 `if` + `f>=` 以 `getUnitCurrentMana(getBuffCastingUnit)` 与
  `getAbilityDataAsFloat C`（`Icfx 额外魔法要求`）比较，命中才执行
  范围 `damageTarget(getAbilityDataAsFloat A)` 与
  `subtractMp(getBuffCastingUnit, getAbilityDataAsFloat B)`（`Icfm 每秒消耗魔法`），
  末尾 `addBuff(getCastingUnit, getLastCreatedBuff)`。数值一律经数据回调读取。
- 同步 `PrecisionAlignedSkeletonClearanceConfigurationTest` 的解析契约断言，
  并沿用里程碑 D4 验收链（本机门禁、本地提交、VM 全量同步、真红真绿、整链、地图加载冒烟）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  `precisionAlignedSkeletonClearance.json` 语义行缺口清单；不改骨架计数口径、
  不把已迁出的 id 移回骨架文件。
- 本 change 不改生产 Java、不改门禁 / CI / AOT 元数据 / 依赖版本线，
  不启用 `abilities_main`，不做画面表现新机制的 Java 接线。

## Capabilities

### New Capabilities

- `cloak-flames-threshold-precision`: 用既有魔法阈值与周期动作形状表达
  `Icfx` / `Icfm` 的确定性接线判据、独占文件集合与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载本批接线契约。 -->

## Impact

- 触及 simulation / 锁步确定性：仅改 `abilityBehaviors` 声明式配置与解析契约单测，
  复用既有条件 / 回调 / 动作 / 模板词汇，不改 `CAbilityData` 分派链路、
  20 Hz 固定步长、`simulation.getSeededRandom()` 与渲染线程状态所有权；
  周期仍由 `periodicExecute` 在仿真时钟上驱动，不引入未播种 RNG、
  墙钟时间或线程调度。
- 支持的 War3 资产版本：语义来源为 1.27a `Units\AbilityMetaData.slk` /
  `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`，不假设 1.33+ 模型格式或 Lua。
- 许可与来源边界：openwar3 为 MIT 只读参考（`AGENTS.md:144` 的
  "Warsmash: study, don't lift"），本项目 AGPL-3.0 下不搬运 TS 源码、
  不引入新依赖；其 docs 结论标 `[待核]`。
- 冻结边界：不新增 `tools/checks/check_*.py`、不改 `check_all.py` 自动发现与
  16 项门禁数量 / 8 评审维度 / CI 步骤 / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线；资产 SLK、临时 ini 与运行日志不入库；
  远端同步仍归程序员手动。
