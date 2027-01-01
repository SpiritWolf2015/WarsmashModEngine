# Proposal

## Why

总 change `2027-01-01-openwar3-ability-dispatch-module` 派生清单第 4 项
是 openwar3 `SpellApi` 的状态 / 控制原语组
（`applyBuff` / stun / `unitsInArea` 范围查询）。本项目对应
`createTimedBuff` 的 `onExpireActions`、`addStunBuff`、
`iterateUnitsInRangeOfLocationMatchingCondition` 与
`getStoredLocationByKey` 等既有形状。
1.27a 复核 `Asta`（Stasis Trap）：`Sta1(A,激活延迟)=10` /
`Sta2(B,侦察范围)=250` / `Sta3(C,爆炸范围)=400` /
`Sta4(D,眩晕持续时间)=6`，`Dur1=150` / `HeroDur1=2.5`、
`Rng1=500`、`UnitID1=otot`、`BuffID1=Bsta`。
`summonedWards.json` 的 4-id 共享条目
`['Aeye','Ahwd','Asta','ANto']` 只做
`createTimedLifeBuff` + `createUnit` + `addBuff`，
A~D 四列都未接；按已确立的「共享条目逐 code 分发」口径
拆出 `Asta` 后，可用既有形状把激活延迟、爆炸范围与
眩晕持续时间接成可复算声明式配置。
`Sta2(B,侦察范围)` 需视野修饰形状，按数据纪律登记边界。

Milestone: 2027-01-01-openwar3-ability-dispatch-module（总 change，
进行中；本 change 沿用其派生契约与里程碑
2026-12-27-ability-completion-milestone 的 D1 台账口径、D4 验收链）。

## What Changes

- 在独占的 `summonedWards.json` 内把
  `['Aeye','Ahwd','Asta','ANto']` 拆成 `['Aeye','Ahwd','ANto']`
  与 `['Asta']`（共 3 个条目），前者动作不变。
- `['Asta']` 用 `storeValueLocally(trapLoc)` 保存目标位置，
  以 `createTimedBuff(buffId=getFirstBuffId,
  duration=getAbilityDataAsFloat A, onExpireActions=[...])` +
  `addBuff(getCastingUnit, getLastCreatedBuff)` 接 `Sta1`；
  `onExpireActions` 保留既有 `createTimedLifeBuff` /
  `createUnit` / `addBuff`，并追加
  `iterateUnitsInRangeOfLocationMatchingCondition(
  location=getStoredLocationByKey(trapLoc),
  range=getAbilityDataAsFloat C, ...)`，其 `iterationActions`
  为 `addStunBuff(target=getEnumUnit, buffId=getFirstBuffId,
  duration=getAbilityDataAsFloat D)` 接 `Sta3` / `Sta4`。
- 同步 `SummonedWardsConfigurationTest` 的条目数 / id 集合与形状断言，
  同步两份中文文档，沿用 D4 验收链，完成后回写派生清单。
- 不改生产 Java / 门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，
  不启用 `abilities_main`，不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `dispatch-state-and-control-primitives`: 激活延迟、范围眩晕
  与逐 code 分发的确定性接线判据与派生验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化。 -->

## Impact

- 仅改 `abilityBehaviors` 声明式配置与契约单测、文档，
  复用既有形状；不改 20 Hz 固定步长、播种随机源与渲染线程状态所有权。
- 语义来源为 1.27a 资产，不假设 1.33+ 模型格式或 Lua。
- openwar3 为 MIT 只读参考（`AGENTS.md:144`），不搬运 TS 源码、
  不引入依赖，其 docs 结论标 `[待核]`。
- 冻结边界与远端同步口径沿用总 change。
