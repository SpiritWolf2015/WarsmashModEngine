# Proposal

## Why

总 change `2027-01-01-openwar3-ability-dispatch-module` 派生清单第 2 项
是 openwar3 `SpellApi` 的辅助数值 / 效果原语组（`d(lvl,i,def)`
等级数值读取助手与 `spellDamage` 效果施加）。本项目对应
`getAbilityDataAsFloat` / `getAbilityDataAsBoolean` /
`multiplyDamageTakenMultiplier` / `createDamageTakenModificationListener`
等既有形状。1.27a 复核：`Amim`（Magic Immunity）的
`mim1(A,魔法伤害因素)` 为 `DataA1=0`，`Aeth`（Ghost (Visible)）的
`Eth1(A,变形免疫)` 为 `bool` `DataA1=1`；两者都在
`generalPassives.json` 且已用 `createStateModBuff` 接了状态组，
但 `dataField A` 尚未用于伤害 / 变形免疫门控。
本批用既有形状把这两列接成可复算声明式配置，
不改生产 Java、不改门禁与 CI。

Milestone: 2027-01-01-openwar3-ability-dispatch-module（总 change，
进行中；本 change 沿用其派生契约与里程碑
2026-12-27-ability-completion-milestone 的 D1 台账口径、D4 验收链）。

## What Changes

- 给 `Amim` 的 `onAddAbility` / `onRemoveAbility` 补
  `createDamageTakenModificationListener` +
  `multiplyDamageTakenMultiplier(getAbilityDataAsFloat A)` 的
  魔法 / 法术伤害倍率门控与成对移除（`mim1`）。
- 把 `Aeth` 的 `MORPH_IMMUNE` 挂载条件由
  `bool(getAbilityDataAsBoolean B)` 改为
  `and(bool(getAbilityDataAsBoolean A), bool(getAbilityDataAsBoolean B))`
  接 `Eth1`，保留 `Eth2` 既有口径。
- 同步两份中文文档，沿用 D4 验收链，完成后回写总 change 派生清单。
- 不改生产 Java / 门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，
  不启用 `abilities_main`，不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `dispatch-numeric-and-effect-primitives`: 等级数值读取与效果原语
  在魔法免疫 / 变形免疫列的确定性接线判据与派生验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化。 -->

## Impact

- 仅改 `abilityBehaviors` 声明式配置与文档，复用既有形状；
  不改 20 Hz 固定步长、播种随机源与渲染线程状态所有权。
- 语义来源为 1.27a 资产，不假设 1.33+ 模型格式或 Lua。
- openwar3 为 MIT 只读参考（`AGENTS.md:144`），不搬运 TS 源码、
  不引入依赖，其 docs 结论标 `[待核]`。
- 冻结边界与远端同步口径沿用总 change。
