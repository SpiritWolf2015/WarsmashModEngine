# Proposal

## Why

`2026-12-31-channel-threshold-precision` 用既有 `if` / `f>=` /
`getUnitCurrentHp` / `getUnitCurrentMana` 形状接上了 `Arpb` 的
`Rpb3 最小生命要求` 与 `Rpb4 最小魔法要求`。按更准确的「配置已用 `dataField`」
口径复算，`Rpb3` / `Rpb4` 的 `useSpecific` 行还覆盖同族的
`Arpl`（Replenish (Life)）与 `Arpm`（Replenish (Mana)），分别留下
`Rpb3(C,最小生命要求)` 与 `Rpb4(D,最小魔法要求)` 两条缺口；
`undeadUnitActives.json` 中两者都是单 id `NORMAL_NOTARGET` 条目，
已有 `heal(getAbilityDataAsFloat A)` / `addMp(getAbilityDataAsFloat B)` 与
数量上限 `i<` 门槛，阈值形状无需新增生产 Java。继续把它们挂成缺口
会让完整技能功能实现的进度尺停在注册覆盖上，因此需要按里程碑 D2 派生契约
把这一族的第二批确定性接线落地。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 在独占的 `undeadUnitActives.json` 内给 `Arpl` 的 `heal(A)` 加既有
  `if` + `f>=` 门槛：`getUnitCurrentHp(getEnumUnit)` 不低于
  `getAbilityDataAsFloat C`（`Rpb3 最小生命要求`）；给 `Arpm` 的 `addMp(B)`
  加同类门槛：`getUnitCurrentMana(getEnumUnit)` 不低于
  `getAbilityDataAsFloat D`（`Rpb4 最小魔法要求`）。数值一律经数据回调读取。
- 新增 `UndeadUnitActivesConfigurationTest` 解析契约单测并沿用里程碑 D4
  验收链（本机门禁、本地提交、VM 全量同步、真红真绿、整链、地图加载冒烟）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  `undeadUnitActives.json` 语义行缺口清单；`Rpb5` 已由
  `specialFields.bufferManaRequired` 的 `getAbilityDataAsInteger E` 使用，
  `Rpb6 最多可影响到的单位` 由既有 `i<` / `getAbilityCastTimeAsInteger` 门槛表达，
  不重复接线也不登记为缺口。
- 本 change 不改生产 Java、不改门禁 / CI / AOT 元数据 / 依赖版本线，
  不启用 `abilities_main`，不做画面表现新机制的 Java 接线。

## Capabilities

### New Capabilities

- `replenish-threshold-precision`: 同族 Replenish 能力用既有阈值条件形状表达
  `Rpb3` / `Rpb4` 的确定性接线判据、独占文件集合与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载本批接线契约。 -->

## Impact

- 触及 simulation / 锁步确定性：仅改 `abilityBehaviors` 声明式配置与解析契约单测，
  复用既有条件 / 回调 / 动作词汇，不改 `CAbilityData` 分派链路、20 Hz 固定步长、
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
