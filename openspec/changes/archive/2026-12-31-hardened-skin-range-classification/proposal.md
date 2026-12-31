# Proposal

## Why

`2026-12-31-hardened-skin-damage-shape` 补了减少伤害动作并接上 `Ssk2` / `Ssk3`。
按「配置已用 `dataField`」口径复算，剩余 292 行 / 118 个 code 中
`precisionAlignedBatch4.json` 的 `Assk`（Hardened Skin）仍有
`Ssk4(D,包括远程伤害)` / `Ssk5(E,包括近战伤害)` 两条确认语义行，
前三批都把「远程 / 近战目标分类条件」登记为边界。
在 VM 上以 1.27a `Units\AbilityData.slk` 复核 `Assk` 行为
`DataD1=1` / `DataE1=1`（两类伤害都包括）。
`ABDamageTakenModificationListener.onDamage` 已把
`ABLocalStoreKeys.DAMAGEISRANGED+castId` 放进 localStore，
`AbilityBuilderGsonBuilder` 已注册 `isTriggeringDamageRanged` /
`getAbilityDataAsBoolean` / `bool` / `and` / `or` / `not` 形状，
因此本批**不需要新增 Java 类型**：用既有布尔分类组合即可把两条语义行
接成可复算的门控，且数值一律经数据回调读取。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 把 `precisionAlignedBatch4.json` 的 `Assk` 命中条件由单一
  `f<(randomBoundedFloat(100), getAbilityDataAsFloat A)` 改为
  `and` 组合：几率条件不变，另一侧为 `or` 组合
  `and(bool(isTriggeringDamageRanged), bool(getAbilityDataAsBoolean D))`
  （`Ssk4 包括远程伤害`）与
  `and(not(bool(isTriggeringDamageRanged)), bool(getAbilityDataAsBoolean E))`
  （`Ssk5 包括近战伤害`）；命中动作
  `reduceDamageTaken(amount=DataC, minimum=DataB)` 与显式空
  `elseActions` 保持不变。
- 同步 `PrecisionAlignedBatch4ConfigurationTest` 的布尔分类形状断言，
  并沿用里程碑 D4 验收链（纯配置变化沿用既有产物）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  `precisionAlignedBatch4.json` 语义行缺口清单；其余无既有形状的
  语义字段按数据纪律登记为剩余边界。
- 本 change 不改生产 Java、不改门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，
  不启用 `abilities_main`，不改骨架计数口径，不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `hardened-skin-range-classification`: 用既有布尔分类形状表达
  `Ssk4` / `Ssk5` 的确定性接线判据、独占文件集合与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载本批接线契约。 -->

## Impact

- 触及 simulation / 锁步确定性：仅改 `abilityBehaviors` 声明式配置与解析契约单测，
  复用既有条件 / 回调 / 动作词汇；`randomBoundedFloat` 经
  `simulation.getSeededRandom()` 取数，布尔回调只读 localStore 与等级数据，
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
