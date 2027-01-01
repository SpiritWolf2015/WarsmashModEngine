# Proposal

## Why

总 change `2027-01-01-openwar3-ability-dispatch-module` 派生清单第 5 项
是 openwar3 `SpellApi` 的复合机制原语组
（`requestSummon` / `unitsInArea` / `spellDamage`）。本项目对应
`createTimedLifeBuff` + `createUnit` 召唤链与
`iterateUnitsInRangeOfLocationMatchingCondition` + `damageTarget`。
1.27a 复核 `ANin`（Inferno）/ `AUin`（Dreadlord - Inferno）
共享条目 `['ANin','AUin']`：`Uin1(A,伤害)` `DataA1=50`、
`Uin2(B,持续时间)`、`Uin3(C,碰撞延迟)`，
`Area1=250`、`Rng1=900`、`UnitID1=ninf`、`BuffID1=BNin`。
既有条目只做 `createTimedLifeBuff` + `createUnit` + `addBuff`
（召唤陨石单位），`dataField A` 未用于落地范围伤害；
两个 code 同字母同义，可在共享条目内按字母接线。
`ANdo`（Pit Lord - Doom）的 `Ndo1(A,每秒伤害)=40`
需持续伤害 tick 形状与既有单测「无硬编码时长」口径放宽，
按数据纪律登记边界。

Milestone: 2027-01-01-openwar3-ability-dispatch-module（总 change，
进行中；本 change 沿用其派生契约与里程碑
2026-12-27-ability-completion-milestone 的 D1 台账口径、D4 验收链）。

## What Changes

- 在独占的 `complexSummons.json` 内给 `['ANin','AUin']` 的
  `onEndCasting` 追加
  `iterateUnitsInRangeOfLocationMatchingCondition(
  location=getTargetedLocation, range=getAbilityArea,
  condition=isUnitValidTarget(getMatchingUnit))`，
  其 `iterationActions` 为
  `damageTarget(source=getCastingUnit, target=getEnumUnit,
  damageType=MAGIC, damage=getAbilityDataAsFloat A)`，
  接两个 code 的 `Uin1(A,伤害)`；既有召唤三动作不变。
- 同步 `ComplexSummonsConfigurationTest` 的形状与
  `dataField A` 断言，同步两份中文文档，沿用 D4 验收链，
  完成后回写派生清单。
- `ANdo Ndo1` 与其余需新 Java 接缝的语义行按数据纪律登记边界。
- 不改生产 Java / 门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，
  不启用 `abilities_main`，不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `dispatch-composite-and-summon-primitives`: 召唤链 +
  范围伤害原语在 Inferno 同族共享条目的确定性接线判据与派生验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化。 -->

## Impact

- 仅改 `abilityBehaviors` 声明式配置与契约单测、文档，
  复用既有形状；不改 20 Hz 固定步长、播种随机源与渲染线程状态所有权。
- 语义来源为 1.27a 资产，不假设 1.33+ 模型格式或 Lua。
- openwar3 为 MIT 只读参考（`AGENTS.md:144`），不搬运 TS 源码、
  不引入依赖，其 docs 结论标 `[待核]`。
- 冻结边界与远端同步口径沿用总 change。
