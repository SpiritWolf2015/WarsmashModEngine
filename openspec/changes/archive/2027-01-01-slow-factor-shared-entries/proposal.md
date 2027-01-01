# Proposal

## Why

`2027-01-01-parasite-killunit-behavior` 让 `ANpa` 从缺口清单消失。
按「配置已用 `dataField`」口径复算，剩余 270 行 / 111 个 code 中
有两组「移动/攻击速度减少」语义行都落在共享条目里、
且同字母对不同 code 不同义，按已确立的「共享条目逐 code 分发」
口径拆开后可用既有非叠加属性 buff 形状接线：

- `areaWaveAbilities.json` 的 `['ACbf','ACtc']` 条目：
  `ACtc`（Thunder Clap (Creep)）有 `Ctc2(B,对目标的额外伤害)` /
  `Ctc3(C,移动速度减少)` / `Ctc4(D,攻击速度减少)`；
  共享条目只以 `getAbilityDataAsFloat A` 做范围伤害，B/C/D 未接。
  在 VM 上以 1.27a `Units\AbilityData.slk` 复核
  `DataA1=70` / `DataB1=0` / `DataC1=0.25` / `DataD1=0.25`，
  `Area1=250`，`Dur1=4` / `HeroDur1=2`。
- `dataDrivenPassives.json` 的 `['Acor','Aliq']` 条目：
  `Aliq`（Liquid Fire）有 `liq2(B,移动速度减少)` /
  `liq3(C,攻击速度减少)` / `liq4(D,修理允许)`；
  共享条目只以 `getAbilityDataAsFloat A` 做攻击附带毒伤害，B/C 未接。
  复核 `DataA1=8` / `DataB1=0` / `DataC1=0.8` / `DataD1=0`，
  `Dur1=3` / `HeroDur1=3`；`Acor` 只有 `Cor1(A,每秒伤害)`，
  其 `DataB1` / `DataC1` 为 `-`，不能在共享条目内按字母接线。

`2026-12-31-speed-stat-buff-wiring` 与
`2026-12-31-poison-slow-stat-buff-wiring` 给出
`createNonStackingStatBuff` / `addNonStackingStatBuff` /
`removeNonStackingStatBuff` / `negativeFloat` /
`getAbilityDataAsFloat` / `storeValueLocally` /
`getStoredNonStackingStatBuffByKey` 的成对挂载先例；
`ABActionCreateTimedBuff` / `ABActionCreateTimedTickingBuff`
支持 `onAddActions` / `onRemoveActions`；
`f+` 浮点加法回调已注册，可把 `Ctc2` 加到既有
`damageTarget(getAbilityDataAsFloat A)` 上，不写成字面量。
因此本批不新增 Java 形状，把两个共享条目各拆成两个同文件条目，
用既有形状接五条语义行；`liq4 修理允许`、
`ACbf` 的其余字段与其余无既有形状的语义字段按数据纪律登记边界。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 在独占的 `areaWaveAbilities.json` 内把 `['ACbf','ACtc']` 拆成
  `['ACbf']` 与 `['ACtc']` 两个同文件 `NORMAL_POINTTARGET` 条目：
  `['ACbf']` 保留既有 `iterateUnitsInRangeOfLocationMatchingCondition`
  范围伤害结构；`['ACtc']` 沿用该结构并把
  `damageTarget.damage` 改为 `f+(getAbilityDataAsFloat A,
  getAbilityDataAsFloat B)` 接 `Ctc2`，再给每个 `getEnumUnit`
  挂 `createTimedBuff(getFirstBuffId, getAbilityDuration)`，
  其 `onAddActions` / `onRemoveActions` 用
  `MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat C)` 接 `Ctc3`、
  `ATKSPD` + `negativeFloat(getAbilityDataAsFloat D)` 接 `Ctc4`，
  数值一律经数据回调读取、stat buff 成对挂载与移除。
- 在独占的 `dataDrivenPassives.json` 内把 `['Acor','Aliq']` 拆成
  `['Acor']` 与 `['Aliq']` 两个同文件 `PASSIVE` 条目：
  `['Acor']` 结构与 `onRemoveAbility` 不变；
  `['Aliq']` 的 `createTimedTickingBuff` 补
  `onAddActions` / `onRemoveActions`，用
  `MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat B)` 接 `liq2`、
  `ATKSPD` + `negativeFloat(getAbilityDataAsFloat C)` 接 `liq3`。
- 同步 `AreaWaveAbilitiesConfigurationTest` /
  `DataDrivenPassivesConfigurationTest` 的条目数、id 集合、
  形状与 `f+` 操作数断言，沿用里程碑 D4 验收链
  （纯配置变化沿用既有产物）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  两个文件的语义行缺口清单；`liq4` 与其余无既有形状的语义字段
  按数据纪律登记为剩余边界。
- 本 change 不改生产 Java、不改门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，
  不启用 `abilities_main`，不改骨架计数口径，不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `slow-factor-shared-entries`: 两组共享条目按 code 分发后用既有
  非叠加属性 buff 与浮点加法形状表达速度因素列的确定性接线判据、
  独占文件集合与统一验收链。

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
