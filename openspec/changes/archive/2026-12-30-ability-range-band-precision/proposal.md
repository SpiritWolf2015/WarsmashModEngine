# Proposal

## Why

已归档里程碑 `2026-12-27-ability-completion-milestone` 与精度续作
`2026-12-27-ability-precision-continuation` 把「语义行字段 vs 配置已用 `dataField`」
缺口中无既有形状者登记为形状缺口；续作 `tasks.md` 第二批据此判定
`hostileDotAuras.json` 的 `Eim3 魔法缓冲要求` 与 `Tdg2`~`Tdg5` 距离分级伤害
「需要按距离分发的条件形状」。本次在 Debian 13 VM 上用 1.27a 正版资产
`Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
只读复核后发现该判定不成立：`AbilityBuilderGsonBuilder` 已注册 `if`、`f<=`、
`f>=`、`getDistanceBetweenLocations`、`getUnitLocation`、`getUnitCurrentMana`
等既有形状，7 条缺口无需新增生产 Java 即可表达。继续把它们挂成「形状缺口」
会让完整技能功能实现的进度尺停在注册覆盖上，因此需要一个派生 change
按里程碑 D2 契约把这一批确定性接线落地。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 在独占的 `hostileDotAuras.json` 内给 `ANpi` / `Apig` 的 `subtractMp` 加
  `Eim3`（魔法缓冲要求，DataC）门槛：用 `if` + `f>=` + `getUnitCurrentMana` +
  `getAbilityDataAsFloat C` 判定后再扣每秒魔法消耗 `Eim2`（DataB）。
- 给 `Atdg` 的周期伤害接上 `Tdg2`（中等伤害范围，DataB）、
  `Tdg3`（中等的每秒伤害值，DataC）、`Tdg4`（小伤害范围，DataD）、
  `Tdg5`（较小的每秒伤害值，DataE）：用 `if` + `f<=` +
  `getDistanceBetweenLocations` + `getUnitLocation` 按距离分级选伤害值，
  其余距离沿用 `Tdg1`（每秒伤害，DataA）。
- 同步 `HostileDotAuraConfigurationTest` 的解析契约断言，并沿用里程碑 D4
  验收链（本机门禁、本地提交、VM 全量同步、真红真绿、整链、地图加载冒烟）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与本文件缺口清单；
  `Aapl` 的 `Apl3 灾祸守卫持续时间` 无对应既有形状，按数据纪律登记为剩余边界。
- 本 change 不改生产 Java、不改门禁 / CI / AOT 元数据 / 依赖版本线，
  不启用 `abilities_main`，不做画面表现新机制的 Java 接线。

## Capabilities

### New Capabilities

- `ability-range-band-precision`: 用既有 abilitybuilder 形状表达距离分级与魔法缓冲门槛的
  确定性接线判据、独占文件集合与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载本批接线契约。 -->

## Impact

- 触及 simulation / 锁步确定性：仅改 `abilityBehaviors` 声明式配置与解析契约单测，
  复用既有 `if` / `f<=` / `f>=` / 距离 / 魔法回调 / `damageTarget` / `subtractMp`
  词汇，不改 `CAbilityData` 分派链路、20 Hz 固定步长、
  `simulation.getSeededRandom()` 与渲染线程状态所有权；不引入未播种 RNG、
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
