# Proposal

## Why

`2026-12-31-unit-classification-condition-shape` 补了目标分类条件。
按「配置已用 `dataField`」口径复算，剩余 294 行 / 118 个 code 中
`precisionAlignedBatch4.json` 的 `Assk`（Hardened Skin）仍有
`Ssk2(B,最小伤害)` / `Ssk3(C,忽略伤害)` 两条确认语义行。
在 VM 上以 1.27a `Units\AbilityData.slk` 复核 `Assk` 行为
`DataA1=100`（减少伤害几率 (%)）、`DataB1=3`（最小伤害）、
`DataC1=12`（忽略伤害）、`DataD1=1` / `DataE1=1`（包括远程 / 近战伤害）。
`ABDamageTakenModificationListener` 把
`CUnitAttackDamageTakenModificationListenerDamageModResult` 放进 localStore，
既有内部动作只有 `setDamageTakenMultiplier` / `multiplyDamageTakenMultiplier`，
无法表达「伤害减去 C 且不低于 B」；第一批的 `setDamageTakenMultiplier(0)`
只是「完全忽略」的近似口径。按里程碑 D6 的数据纪律，只补一个最小
内部动作类型并注册，即可用既有 `getAbilityDataAsFloat` 与组合条件
把两条语义行接成可复算的形状，同时修正 `Ssk1` 门控的动作口径。
`Ssk4` / `Ssk5` 可用既有 `isTriggeringDamageRanged` + `bool` 近似表达，
但按数据纪律仍登记为边界，本批不接。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 新增一个手写 Java 内部动作 `ABActionDamageTakenModificationReduceDamage`
  （独立文件、单顶层类型、无 lambda / 方法引用 / switch / 结构生成型语法），
  从 localStore 取 `DAMAGEMODRESULT`，按
  `max(minimum, computeFinalDamage() - amount)` 计算目标伤害，
  用既有 `addBonusDamage` 把差值补回 `bonusDamage`，不破坏 base / multiplier 链；
  在 `AbilityBuilderGsonBuilder.registerActions` 注册 `reduceDamageTaken`
  并补对应具体 import。
- 把 `precisionAlignedBatch4.json` 的 `Assk` 命中动作从
  `setDamageTakenMultiplier(rawFloat 0)` 改为
  `reduceDamageTaken(amount=getAbilityDataAsFloat C, minimum=getAbilityDataAsFloat B)`，
  数值一律经数据回调读取；`Ssk1` 的 `f<` 播种随机门控保持不变。
- 新增 `ReduceDamageTakenContractTest` 契约单测覆盖新增动作的减少 / 下限分支，
  同步 `PrecisionAlignedBatch4ConfigurationTest` 形状断言；
  沿用里程碑 D4 验收链（Java 变化需重编译并报告覆盖率 / 变更行门禁）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  `precisionAlignedBatch4.json` 语义行缺口清单；`Ssk4` / `Ssk5`
  与其余无既有形状的语义字段按数据纪律登记为剩余边界。
- 不改门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，不启用 `abilities_main`，
  不改骨架计数口径，不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `hardened-skin-damage-shape`: 最小伤害 / 忽略伤害内部动作的注册契约、
  `Ssk2` / `Ssk3` 的确定性接线判据、独占文件集合与统一验收链。

### Modified Capabilities

- `damage-reduction-chance-threshold`: `Ssk1` 门控的命中动作由「伤害倍率置 0」
  修正为「按 `Ssk3` 减少伤害且不低于 `Ssk2`」，并据此更新场景口径。

## Impact

- 触及 simulation / 锁步确定性：新增 1 个 `ABAction` 顶层类型与 1 行注册，
  仅改 `abilityBehaviors` 声明式配置与解析契约单测；动作只读写
  `DamageModResult`，不改 `CAbilityData` 分派链路、20 Hz 固定步长与
  渲染线程状态所有权，不引入未播种 RNG、墙钟时间或线程调度。
- Java 源码仍严格符合可热更 Java 25 语法子集与 H1/H2/H3/H4、
  2000/200 有效行红线；新增文件按中文注释与 TAB 缩进基线排版。
- 支持的 War3 资产版本：语义来源为 1.27a `Units\AbilityMetaData.slk` /
  `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`，不假设 1.33+ 模型格式或 Lua。
- 许可与来源边界：openwar3 为 MIT 只读参考（`AGENTS.md:144` 的
  "Warsmash: study, don't lift"），本项目 AGPL-3.0 下不搬运 TS 源码、
  不引入新依赖；其 docs 结论标 `[待核]`。
- 冻结边界：不新增 `tools/checks/check_*.py`、不改 `check_all.py` 自动发现与
  16 项门禁数量 / 8 评审维度 / CI 步骤 / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线；资产 SLK、临时 ini 与运行日志不入库；
  远端同步仍归程序员手动。
