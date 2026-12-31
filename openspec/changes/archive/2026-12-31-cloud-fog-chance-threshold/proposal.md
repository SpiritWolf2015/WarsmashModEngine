# Proposal

## Why

`2026-12-31-pulverize-chance-threshold` 接上了 `Awar` 的 `War1 践踏几率 (%)`。
按更准确的「配置已用 `dataField`」口径复算，剩余 302 行 / 119 个 code 中
还有三处几率语义行：`channelAbilities.json` 的 `Aclf Nsi2(B,失误几率 (%))`、
`precisionAlignedBatch4.json` 的 `Assk Ssk1(A,减少伤害几率 (%))` 与
`unitAttackModifiers.json` 的 `AIsb Iob2/3/4`。后两者落在骨架文件 / 多 id 共享条目，
按数据纪律不宜按 code 猜列；而 `channelAbilities.json` 的 `ANrc` / `Aclf` 是
普通（非骨架）配置的双 id 共享条目，且两个 code 的同一 `Data` 字母含义不同：
`ANrc` 的 `Nrc1(A,创造单位技能)` / `Nrc2(B,创建单位数量)`，
`Aclf` 的 `Nsi1(A,攻击防止)` / `Nsi2(B,失误几率 (%))` /
`Nsi3(C,移动速度调整)` / `Nsi4(D,攻击速度调整)`。
因此需要先做「共享条目逐 code 分发」，再用既有播种随机形状接 `Nsi2`，
这也正面推进了已归档里程碑列出的剩余边界。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 在独占的 `channelAbilities.json` 内把双 id 条目 `['ANrc','Aclf']` 拆成
  `ANrc` 与 `Aclf` 两个独立条目（id 不重复、不跨文件注册），
  `ANrc` 保持原有动作不变。
- 给 `Aclf` 的 `createTimedBuff` 加既有 `onAddActions` / `onRemoveActions`：
  `createAttackPreDamageListener` 内用 `if` + `f<` 比较
  `randomBoundedFloat(rawFloat 100)` 与 `getAbilityDataAsFloat B`
  （`Nsi2 失误几率 (%)`），命中才 `preDamageListenerSetMiss`；
  经 `addAttackPreDamageListener` / `removeAttackPreDamageListener` 挂到 `getBuffedUnit`。
  数值一律经数据回调读取，随机数仍走 `simulation.getSeededRandom()`。
- 同步 `ChannelAbilitiesConfigurationTest` 的条目数 / id 集合断言，并沿用里程碑 D4
  验收链（本机门禁、本地提交、VM 全量同步、真红真绿、整链、地图加载冒烟）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  `channelAbilities.json` 语义行缺口清单；`Nsi1` / `Nsi3` / `Nsi4` 与
  `Nrc1` / `Nrc2` 无对应既有形状，按数据纪律登记为剩余边界。
- 本 change 不改生产 Java、不改门禁 / CI / AOT 元数据 / 依赖版本线，
  不启用 `abilities_main`，不改骨架计数口径，不做画面表现新机制的 Java 接线。

## Capabilities

### New Capabilities

- `cloud-fog-chance-threshold`: 共享条目按 code 分发后用既有播种随机形状表达
  `Nsi2` 的确定性接线判据、独占文件集合与统一验收链。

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
