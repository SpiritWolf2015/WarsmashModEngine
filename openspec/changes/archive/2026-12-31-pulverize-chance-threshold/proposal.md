# Proposal

## Why

`2026-12-31-cloak-flames-threshold-precision` 接上了 `AIcf` 的 `Icfx` / `Icfm`。
按更准确的「配置已用 `dataField`」口径复算，剩余 303 行 / 119 个 code 中
`dataDrivenPassives.json` 的 `Awar`（Pulverize）是单 id `PASSIVE` 条目，
`War1(A,践踏几率 (%))` 有确认语义行，而 `generalPassives.json` 的
`AHbh` / `AOcr` / `ANdb` 组已给出「`f<` + `randomBoundedFloat(100)` +
`getAbilityDataAsFloat A`」的几率阈值先例：`ABCallbackRandomBoundedFloat`
经 `game.getSeededRandom()` 取数，天然符合 20 Hz 锁步确定性。
当前 `Awar` 的 `addBonusDamageDealt(B)` 无条件触发，几率列未接线。
继续把它挂成缺口会让完整技能功能实现的进度尺停在注册覆盖上，
因此需要按里程碑 D2 派生契约把这一批确定性阈值接线落地。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 在独占的 `dataDrivenPassives.json` 内给 `Awar` 的
  `createAttackPreDamageListener.actions` 加既有 `if` + `f<` 条件：
  仅当 `randomBoundedFloat(rawFloat 100)` 小于
  `getAbilityDataAsFloat A`（`War1 践踏几率 (%)`）时才执行
  `addBonusDamageDealt(getAbilityDataAsFloat B)`（`War2 施加伤害`）。
  数值一律经数据回调读取，随机数仍走 `simulation.getSeededRandom()`。
- 同步 `DataDrivenPassivesConfigurationTest` 的解析契约断言，并沿用里程碑 D4
  验收链（本机门禁、本地提交、VM 全量同步、真红真绿、整链、地图加载冒烟）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  `dataDrivenPassives.json` 语义行缺口清单；`War3(C,全体伤害范围)` 与
  `War4(D,部分伤害范围)` 缺少「部分伤害值」列，按数据纪律登记为剩余边界，
  不发明数值、不做共享条目拆分。
- 本 change 不改生产 Java、不改门禁 / CI / AOT 元数据 / 依赖版本线，
  不启用 `abilities_main`，不做画面表现新机制的 Java 接线。

## Capabilities

### New Capabilities

- `pulverize-chance-threshold`: 用既有播种随机阈值形状表达 `War1` 的
  确定性接线判据、独占文件集合与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载本批接线契约。 -->

## Impact

- 触及 simulation / 锁步确定性：仅改 `abilityBehaviors` 声明式配置与解析契约单测，
  复用既有条件 / 回调 / 动作词汇；`randomBoundedFloat` 经
  `simulation.getSeededRandom()` 取数，不改 `CAbilityData` 分派链路、
  20 Hz 固定步长与渲染线程状态所有权，不引入未播种 RNG、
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
