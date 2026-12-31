# Proposal

## Why

`2026-12-31-speed-stat-buff-wiring` 用既有非叠加属性 buff 形状接了三条速度字段。
按「配置已用 `dataField`」口径复算，剩余 296 行 / 118 个 code 中
`unitAttackModifiers.json` 的 `AIsb`（Orb of Spells）仍有
`Iob3(C,击中英雄的几率(%))` / `Iob4(D,击中召唤物的几率 (%))` 两条确认语义行，
`orb-spells` 与 `damage-reduction` 两批都把「英雄 / 召唤物目标分类条件」
登记为剩余边界：现有 `registerConditions` 只有 `isUnitBuilding` / `isUnitEnemy`
等分类条件，没有英雄与召唤物判定。按里程碑 D6 的数据纪律，
只补最小的两个 `ABCondition` 顶层类型与注册行（不搬参考项目源码），
即可用既有 `and` / `not` / `f<` / `randomBoundedFloat` /
`getStoredFloatByKey` / `getAbilityDataAsFloat` 组合表达两条几率列，
把边界转成可复算的接线。`Iob5(E,允许攻击索引)` 无对应既有形状，继续登记边界。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 新增两个手写 Java 条件类型 `ABConditionIsUnitHero` / `ABConditionIsUnitSummoned`
  （各自独立文件、单顶层类型、无 lambda / 方法引用 / switch / 结构生成型语法），
  分别以 `CUnit.isHero()` 与
  `CUnit.getClassifications().contains(CUnitClassification.SUMMONED)` 判定；
  在 `AbilityBuilderGsonBuilder.registerConditions` 注册
  `isUnitHero` / `isUnitSummoned` 两个 subtype 并补对应 import。
- 给 `unitAttackModifiers.json` 的 `AIsb` 用既有 `storeValueLocally` +
  `randomBoundedFloat(rawFloat 100)` 只取一次播种随机数，
  再用三个 `if` + `and` / `not` / `f<` 组合按目标分类比较
  `getAbilityDataAsFloat B` / `C` / `D`，命中才
  `addBonusDamageDealt(getAbilityDataAsFloat A)`；`elseActions` 显式为空表。
  数值一律经数据回调读取，随机数仍走 `simulation.getSeededRandom()`。
- 新增 `UnitClassificationConditionContractTest` 契约单测覆盖新增条件类型
  与注册形状，同步 `UnitAttackModifierConfigurationTest` 形状断言；
  沿用里程碑 D4 验收链（Java 变化需重编译并报告覆盖率 / 变更行门禁）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  `unitAttackModifiers.json` 语义行缺口清单；`Iob5` 与其余无既有形状的
  语义字段按数据纪律登记为剩余边界。
- 不改门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，不启用 `abilities_main`，
  不改骨架计数口径，不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `unit-classification-condition-shape`: 最小目标分类条件形状的注册契约、
  `Iob3` / `Iob4` 的确定性接线判据、独占文件集合与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载本批形状契约。 -->

## Impact

- 触及 simulation / 锁步确定性：新增 2 个 `ABCondition` 顶层类型与 2 行注册，
  仅改 `abilityBehaviors` 声明式配置与解析契约单测；
  `randomBoundedFloat` 经 `simulation.getSeededRandom()` 取数，
  条件只读单位属性、不改游戏状态，20 Hz 固定步长与渲染线程状态所有权不变，
  不引入未播种 RNG、墙钟时间或线程调度。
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
