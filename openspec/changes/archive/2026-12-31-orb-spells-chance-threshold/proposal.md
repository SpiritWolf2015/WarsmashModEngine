# Proposal

## Why

`2026-12-31-cloud-fog-chance-threshold` 拆分了 `ANrc` / `Aclf` 并接上 `Nsi2`。
按更准确的「配置已用 `dataField`」口径复算，剩余 301 行 / 119 个 code 中
`unitAttackModifiers.json` 的 `AIsb`（Orb of Spells）仍有
`Iob2(B,击中单位的几率(%))` / `Iob3(C,击中英雄的几率(%))` /
`Iob4(D,击中召唤物的几率 (%))` 三条确认语义行，
且 `['AIpb','AIsb','Afak']` 是多 id 共享条目：同一 `Data` 字母对
`AIpb`（`Idic(A,伤害奖励率)` / `Iob5(E,允许攻击索引)`）、
`AIsb`（`Idam(A,伤害奖励)` / `Iob2`~`Iob4` / `Iob5`）与
`Afak`（`fak1`~`fak5`）含义不同，不能在共享条目内按字母接线。
按上一批的「共享条目逐 code 分发」口径先拆出 `AIsb`，再用既有
`f<` + `randomBoundedFloat(100)` + `getAbilityDataAsFloat B` 接 `Iob2`；
`Iob3` / `Iob4` 需要英雄 / 召唤物目标分类条件，现有条件形状不支持，
按数据纪律登记为剩余边界。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 在独占的 `unitAttackModifiers.json` 内把 `['AIpb','AIsb','Afak']` 拆成
  `['AIpb','Afak']` 与 `['AIsb']` 两个同文件 `PASSIVE` 条目（id 不重复、
  不跨文件注册），前者动作不变。
- 给 `AIsb` 的 `createAttackPreDamageListener.actions` 加既有 `if` + `f<`
  条件：仅当 `randomBoundedFloat(rawFloat 100)` 小于
  `getAbilityDataAsFloat B`（`Iob2 击中单位的几率(%)`）时才执行
  `addBonusDamageDealt(getAbilityDataAsFloat A)`（`Idam 伤害奖励`）。
  数值一律经数据回调读取，随机数仍走 `simulation.getSeededRandom()`。
- 同步 `UnitAttackModifierConfigurationTest` 的条目数 / id 集合断言，并沿用里程碑 D4
  验收链（本机门禁、本地提交、VM 全量同步、真红真绿、整链、地图加载冒烟）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  `unitAttackModifiers.json` 语义行缺口清单；`Iob3` / `Iob4` / `Iob5`
  与 `AIpb` / `Afak` 的既有缺口按数据纪律登记为剩余边界。
- 本 change 不改生产 Java、不改门禁 / CI / AOT 元数据 / 依赖版本线，
  不启用 `abilities_main`，不改骨架计数口径，不做画面表现新机制的 Java 接线。

## Capabilities

### New Capabilities

- `orb-spells-chance-threshold`: 共享条目按 code 分发后用既有播种随机形状表达
  `Iob2` 的确定性接线判据、独占文件集合与统一验收链。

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
