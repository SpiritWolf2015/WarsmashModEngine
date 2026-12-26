# Proposal

## Why

按 D5 的族顺序，「建筑 / 单位能力」族已归档，audit 的 todo 由 59 降至 3，仅剩 3 个 `hero=1` 的英雄技能：
`AUfa` / `AUfu`（Lich - Frost Armor / Autocast）与 `ANso`（Firelord - Soul Burn）。这 3 个 code 是
D5「英雄技能补完」族的全部输入，且字段语义已由 1.27a `Units\AbilityMetaData.csv` 的 `useSpecific`
行确认：`Ufa1` 装甲持续时间(A)、`Ufa2` 装甲奖励(B)、`Nso1`～`Nso5` 攻击数量/持续时间/攻击减少/
移速减少/攻速减少。前五族的 abilitybuilder 基建（限时 buff、防御奖励、周期结算）已存在，
因此本族仍按「数据驱动配置优先」收尾，不改 Java 注册代码。

## What Changes

- 按确认的 `Ufa1` / `Ufa2` / `Nso1`～`Nso5` 语义为 3 个英雄技能接上由 `getAbilityDataAsFloat` /
  `getAbilityDuration` 驱动的声明式配置。
- 补定向回归单测，断言新增配置可被 `AbilityBuilderParserUtil` 解析且 id 集合、模板类型与字段来源正确。
- 跑 `warsmash.py audit-abilities` 记录 todo 清零，并按 VM 全量同步 + 真红/真绿 + 整链 +
  native 冒烟验收；同步 `docs/explanation/ability-registration.md` 的族进度。

## Capabilities

### New Capabilities

- `hero-ability-completion-family`: 英雄技能补完族的数据驱动接线契约、字段语义口径与验收要求。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载行为契约。 -->

## Impact

- 触及 simulation / 锁步确定性：新增的是 `abilityBehaviors` 声明式配置，由既有 abilitybuilder 解析与
  `CSimulation` 现有 buff / 防御结算链路执行；不引入未播种 RNG、墙钟时间或线程调度，
  20 Hz 固定步长与渲染线程状态所有权不变。
- 支持的 War3 资产版本：字段语义依据 1.27a 的 `AbilityMetaData.csv` / `AbilityData.csv` 与
  `UI\WorldEditStrings.txt`（UTF-8），不假设 1.33+ 模型格式或 Lua；ini 路径继续只用正斜杠。
- 边界：不启用 `abilities_main`，不改 16 项门禁 / 8 维度 / CI / AOT 元数据 / 依赖版本线；
  资产 SLK、临时 ini 与 native 冒烟日志不入库。本 change 只交付一批 3 个 code。
