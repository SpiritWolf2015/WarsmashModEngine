# Proposal

## Why

`2026-12-31-damage-reduction-chance-threshold` 拆分了骨架共享条目并接上 `Ssk1`。
按更准确的「配置已用 `dataField`」口径复算，剩余 299 行 / 119 个 code 中
`channelAbilities.json` 的 `['ANsu','Aams','Apsh','Auhf']` 共享引导条目里
`Apsh` 有 `Hbn1(A,移动速度减少(%))` / `Hbn2(B,攻击速度减少(%))`、
`Auhf` 有 `Uhf1(A,攻击速度奖励(%))` / `Uhf2(B,每秒伤害)` 确认语义行。
`2026-12-31-channel-threshold-precision` 明确把 `Aams` / `Apsh` / `Auhf`
所在共享条目的拆分留给后续；按已确立的「共享条目逐 code 分发」口径
拆出 `Apsh` 与 `Auhf`，再用既有 `createNonStackingStatBuff` /
`addNonStackingStatBuff` / `removeNonStackingStatBuff` /
`getNonStackingStatBuffTypeFromString` / `negativeFloat` /
`getAbilityDataAsFloat` 形状接三条速度字段，数值一律经数据回调读取。
`Uhf2 每秒伤害` 与 `Aams` / `ANsu` 的既有缺口按数据纪律登记为剩余边界。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 在独占的 `channelAbilities.json` 内把 `['ANsu','Aams','Apsh','Auhf']` 拆成
  `['ANsu','Aams']`、`['Apsh']`、`['Auhf']` 三个同文件 `NORMAL_NOTARGET` 条目
  （id 不重复、不跨文件注册），前者动作不变。
- 给 `Apsh` / `Auhf` 用既有 `createTimedBuff` 的 `onAddActions` /
  `onRemoveActions` 挂 `createNonStackingStatBuff` + `addNonStackingStatBuff`
  成对动作：`Apsh` 接 `Hbn1`（`MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat A)`）
  与 `Hbn2`（`ATKSPD` + `negativeFloat(getAbilityDataAsFloat B)`），
  `Auhf` 接 `Uhf1`（`ATKSPD` + `getAbilityDataAsFloat A`）；
  用既有 `storeValueLocally` + `getStoredNonStackingStatBuffByKey` +
  `removeNonStackingStatBuff` 成对移除。数值一律经数据回调读取。
- 同步 `ChannelAbilitiesConfigurationTest` 的条目数 / id 集合与形状断言，
  并沿用里程碑 D4 验收链（本机门禁、本地提交、VM 全量同步、真红真绿、
  整链、地图加载冒烟）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  `channelAbilities.json` 语义行缺口清单；`Uhf2` 与 `Aams` / `ANsu` /
  其余共享条目的既有缺口按数据纪律登记为剩余边界。
- 本 change 不改生产 Java、不改门禁 / CI / AOT 元数据 / 依赖版本线，
  不启用 `abilities_main`，不改骨架计数口径，不做画面表现新机制的 Java 接线。

## Capabilities

### New Capabilities

- `speed-stat-buff-wiring`: 共享引导条目按 code 分发后用既有非叠加属性 buff
  形状表达速度字段的确定性接线判据、独占文件集合与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载本批接线契约。 -->

## Impact

- 触及 simulation / 锁步确定性：仅改 `abilityBehaviors` 声明式配置与解析契约单测，
  复用既有条件 / 回调 / 动作 / buff 词汇；不改 `CAbilityData` 分派链路、
  20 Hz 固定步长与渲染线程状态所有权，不引入未播种 RNG、
  墙钟时间或线程调度。
- 支持的 War3 资产版本：语义来源为 1.27a `Units\AbilityMetaData.slk` /
  `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`，不假设 1.33+ 模型格式或 Lua。
- 许可与来源边界：openwar3 为 MIT 只读参考（`AGENTS.md:144` 的
  "Warsmash: study, don't lift"），本项目 AGPL-3.0 下不搬运 TS 源码、
  不引入新依赖；其 docs 结论标 `[待核]`。
- 冻结边界：不新增 `tools/checks/check_*.py`、不改 `check_all.py` 自动发现与
  16 项门禁数量 / 8 评审维度 / CI 步骤 / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线；资产 SLK、临时 ini 与运行日志不入库；
  远端同步仍归程序员手动。
