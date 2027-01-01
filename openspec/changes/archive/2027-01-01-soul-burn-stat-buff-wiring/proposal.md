# Proposal

## Why

`2026-12-31-poison-slow-stat-buff-wiring` 用既有 stat buff 形状闭合了八条因素列。
按「配置已用 `dataField`」口径复算，剩余 282 行 / 117 个 code 中
`heroAbilityCompletion.json` 的 `ANso`（Firelord - Soul Burn）条目只剩
`Nso2(B,攻击持续时间)` / `Nso3(C,攻击减少)` /
`Nso4(D,移动速度减少 (%))` / `Nso5(E,攻击速度减少 (%))` 四条确认语义行；
`Nso1(A,攻击数量)` 已由 `createTimedTickingBuff` 的 `periodicExecute` 毒伤害结构使用。
在 VM 上以 1.27a `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 复核：
`Nso2`~`Nso5` 的 `data` 列依次为 2/3/4/5，`DataB1=1` / `DataC1=0.5` /
`DataD1=0` / `DataE1=0`，且 `DataB2`~`DataB4` 同为 1；现有
`periodicExecute.delaySeconds` 恰为硬编码 `rawFloat 1`，可由
`getAbilityDataAsFloat B` 精确替换，不发明数值。
`2026-12-31-speed-stat-buff-wiring` 与
`2026-12-31-poison-slow-stat-buff-wiring` 已给出
`createNonStackingStatBuff` / `addNonStackingStatBuff` /
`removeNonStackingStatBuff` / `getStoredNonStackingStatBuffByKey` /
`negativeFloat` / `getAbilityDataAsFloat` 的成对挂载先例，
`ABActionCreateTimedTickingBuff` 支持 `onAddActions` / `onRemoveActions`，
`ALLATKPCT` 由既有 Inner Fire 条目给出攻击百分比 buff 先例。
因此本批不新增 Java 形状，用既有形状把 Soul Burn 的四条语义行接成
可复算的声明式配置；其余 4 个 code 的「叠加类型」与清单里无既有形状的
语义字段按数据纪律登记为边界。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 在独占的 `heroAbilityCompletion.json` 内把 `ANso` 条目
  `periodicExecute.delaySeconds` 的 `rawFloat 1` 改为
  `getAbilityDataAsFloat B`，使 `Nso2` 的攻击间隔由等级数据提供。
- 给该条目的 `createTimedTickingBuff` 补 `onAddActions` / `onRemoveActions`：
  `ALLATKPCT` + `negativeFloat(getAbilityDataAsFloat C)` 接 `Nso3`、
  `MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat D)` 接 `Nso4`、
  `ATKSPD` + `negativeFloat(getAbilityDataAsFloat E)` 接 `Nso5`。
  每个 stat buff 经 `addNonStackingStatBuff(getBuffedUnit, ...)` 挂载、
  `storeValueLocally` 保存，并由 `removeNonStackingStatBuff` 配
  `getStoredNonStackingStatBuffByKey` 成对移除；数值一律经数据回调读取。
- 同步 `HeroAbilityCompletionConfigurationTest` 的间隔来源断言与形状断言，
  并沿用里程碑 D4 验收链（纯配置变化沿用既有产物）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  `heroAbilityCompletion.json` 语义行缺口清单；`Nso` 之外无既有形状的
  语义字段按数据纪律登记为剩余边界。
- 本 change 不改生产 Java、不改门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，
  不启用 `abilities_main`，不改骨架计数口径，不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `soul-burn-stat-buff-wiring`: Soul Burn 用既有周期性执行与非叠加属性 buff
  形状表达攻击间隔与三类属性削减列的确定性接线判据、独占文件集合与统一验收链。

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
