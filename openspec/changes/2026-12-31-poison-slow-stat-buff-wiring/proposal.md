# Proposal

## Why

`2026-12-31-hardened-skin-range-classification` 让 `Assk` 从缺口清单消失。
按「配置已用 `dataField`」口径复算，剩余 290 行 / 117 个 code 中
`unitAttackModifiers.json` 的 `['Apoi','Apo2','Aven','Aspo']` 共享条目仍有
`Poi2(B,攻击速度因素)` / `Poi3(C,移动速度因素)` / `Poi4(D,叠加类型)`
与 `Spo2(B,移动速度因素)` / `Spo3(C,攻击速度因素)` / `Spo4(D,叠加类型)`
共 8 条确认语义行；同字母 B / C 对 `Aspo` 与其余三 code 顺序相反，
不能在共享条目内按字母接线。
在 VM 上以 1.27a `Units\AbilityData.slk` 复核
`Apoi` / `Apo2` / `Aven` 的 `DataB1=0` / `DataC1=0`，
`Aspo` 的 `DataB1=0.5` / `DataC1=0.25`；
`2026-12-31-speed-stat-buff-wiring` 已给出 `createNonStackingStatBuff` /
`addNonStackingStatBuff` / `removeNonStackingStatBuff` / `negativeFloat` /
`getAbilityDataAsFloat` 的成对挂载先例，`ABActionCreateTimedTickingBuff`
也支持 `onAddActions` / `onRemoveActions`。
按「共享条目逐 code 分发」口径拆出 `Aspo`，再用既有形状接两组因素列，
`Poi4` / `Spo4` 的「叠加类型」无对应既有形状，按数据纪律登记边界。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 在独占的 `unitAttackModifiers.json` 内把 `['Apoi','Apo2','Aven','Aspo']`
  拆成 `['Apoi','Apo2','Aven']` 与 `['Aspo']` 两个同文件 `PASSIVE` 条目
  （id 不重复、不跨文件注册），两者都沿用原有
  `createAttackPostDamageListener` + `createTimedTickingBuff` 毒伤害结构。
- 给两个条目的 `createTimedTickingBuff` 补 `onAddActions` / `onRemoveActions`：
  `['Apoi','Apo2','Aven']` 用 `ATKSPD` + `negativeFloat(getAbilityDataAsFloat B)`
  接 `Poi2`、`MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat C)` 接 `Poi3`；
  `['Aspo']` 用 `MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat B)` 接 `Spo2`、
  `ATKSPD` + `negativeFloat(getAbilityDataAsFloat C)` 接 `Spo3`。
  每个 stat buff 经 `addNonStackingStatBuff(getBuffedUnit, ...)` 挂载、
  `storeValueLocally` 保存，并由 `removeNonStackingStatBuff` 配
  `getStoredNonStackingStatBuffByKey` 成对移除；数值一律经数据回调读取。
- 同步 `UnitAttackModifierConfigurationTest` 的条目数 / id 集合与形状断言，
  并沿用里程碑 D4 验收链（纯配置变化沿用既有产物）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  `unitAttackModifiers.json` 语义行缺口清单；`Poi4` / `Spo4`
  与其余无既有形状的语义字段按数据纪律登记为剩余边界。
- 本 change 不改生产 Java、不改门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，
  不启用 `abilities_main`，不改骨架计数口径，不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `poison-slow-stat-buff-wiring`: 毒/减速法球共享条目按 code 分发后用既有
  非叠加属性 buff 形状表达因素列的确定性接线判据、独占文件集合与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载本批接线契约。 -->

## Impact

- 触及 simulation / 锁步确定性：仅改 `abilityBehaviors` 声明式配置与解析契约单测，
  复用既有动作 / 回调 / buff 词汇；stat buff 只经 buff 生命周期挂载与移除，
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
