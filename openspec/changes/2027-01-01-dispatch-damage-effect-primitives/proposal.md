# Proposal

## Why

总 change `2027-01-01-openwar3-ability-dispatch-module` 派生清单第 3 项
是 openwar3 `SpellApi` 的效果原语组（`spellDamage` 与等级数值助手
`d(lvl,i,def)`）。本项目对应 `damageTarget` / `fMin` /
`isUnitHero` / `getAbilityDataAsFloat` / `periodicExecute` 等既有形状。
1.27a 复核 `Amfl`（Mana Flare）：`mfl1(A,单位-每点魔法值伤害)`
`DataA1=3`（既有配置已用）、`mfl2(B,英雄-每点魔法值伤害)=1`、
`mfl3(C,单位-最大伤害)=90`、`mfl4(D,英雄-最大伤害)=50`、
`mfl5(E,伤害魔法施放时间间隔)=12`、`mfl6(F,施法者仅限溅射)=1`，
`Dur1=30` / `HeroDur1=30`、`Area1=750`、`Rng1=200`、
`BuffID1=Bmfl,Bmfa`。
既有条目是 `createTimedTickingBuff` + `periodicExecute` +
`iterateUnitsInRangeOfUnitMatchingCondition` +
`damageTarget(getAbilityDataAsFloat A)` 的范围伤害，
`delaySeconds` 仍是 `getAbilityCastTime`，C / D / E 未读。
本批用既有形状把 `mfl5` 的周期间隔与 `mfl3` / `mfl4` 的
英雄 / 单位最大伤害上限接成可复算声明式配置，
`mfl2` 与 `mfl6` 按数据纪律登记边界。

Milestone: 2027-01-01-openwar3-ability-dispatch-module（总 change，
进行中；本 change 沿用其派生契约与里程碑
2026-12-27-ability-completion-milestone 的 D1 台账口径、D4 验收链）。

## What Changes

- 在独占的 `channelAbilities.json` 内把 `Amfl` 的
  `periodicExecute.delaySeconds` 由 `getAbilityCastTime` 换成
  `getAbilityDataAsFloat E` 接 `mfl5`。
- 把 `iterationActions` 的单个 `damageTarget` 改为
  `if(isUnitHero(getEnumUnit))` 分支：英雄分支用
  `fMin(getAbilityDataAsFloat A, getAbilityDataAsFloat D)` 接 `mfl4`，
  单位分支用 `fMin(getAbilityDataAsFloat A, getAbilityDataAsFloat C)`
  接 `mfl3`；两个分支的伤害源 / 目标 / 类型不变。
- 同步 `ChannelAbilitiesConfigurationTest` 的 `damage` 断言口径
  （允许 `getAbilityDataAsFloat` 与 `fMin`）与形状断言，
  同步两份中文文档，沿用 D4 验收链，完成后回写派生清单。
- 不改生产 Java / 门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，
  不启用 `abilities_main`，不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `dispatch-damage-effect-primitives`: 效果原语在 Mana Flare
  周期间隔与最大伤害上限列的确定性接线判据与派生验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化。 -->

## Impact

- 仅改 `abilityBehaviors` 声明式配置与契约单测、文档，
  复用既有形状；不改 20 Hz 固定步长、播种随机源与渲染线程状态所有权。
- 语义来源为 1.27a 资产，不假设 1.33+ 模型格式或 Lua。
- openwar3 为 MIT 只读参考（`AGENTS.md:144`），不搬运 TS 源码、
  不引入依赖，其 docs 结论标 `[待核]`。
- 冻结边界与远端同步口径沿用总 change。
