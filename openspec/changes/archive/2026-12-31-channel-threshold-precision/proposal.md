# Proposal

## Why

已归档里程碑 `2026-12-27-ability-completion-milestone` 及其派生 change 把
`hostileDotAuras.json` 的语义行缺口清零；本轮按更准确的「配置已用 `dataField`」
口径（`dataField` / `percentageBooleanField` / `flatBooleanField` /
`targetMeleeField` / `targetRangeField` 均计入已用列）复算，剩余 309 行 / 122 个 code。
其中 `channelAbilities.json` 的 `Arpb`（Replenish (Life & Mana)）是单 id 条目，
`Rpb3 最小生命要求`（DataC）与 `Rpb4 最小魔法要求`（DataD）有确认语义行，
且 `if` / `f>=` / `getUnitCurrentHp` / `getUnitCurrentMana` / `getAbilityDataAsFloat`
均已注册；此前批次把这类阈值判据登记为「形状缺口」并不成立。
继续挂成缺口会让完整技能功能实现的进度尺停在注册覆盖上，因此需要按里程碑 D2
派生契约把这一批确定性接线落地。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 在独占的 `channelAbilities.json` 内给 `Arpb` 的 `iterationActions` 用既有
  `if` + `f>=` 形状分别以 `getUnitCurrentHp(getEnumUnit)` 与
  `getAbilityDataAsFloat C` 门控 `heal(getAbilityDataAsFloat A)`、
  以 `getUnitCurrentMana(getEnumUnit)` 与 `getAbilityDataAsFloat D` 门控
  `addMp(getAbilityDataAsFloat B)`，数值一律经数据回调读取。
- 同步 `ChannelAbilitiesConfigurationTest` 的解析契约断言，并沿用里程碑 D4
  验收链（本机门禁、本地提交、VM 全量同步、真红真绿、整链、地图加载冒烟）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  `channelAbilities.json` 语义行缺口清单；`Rpb5 施法者所控制的最多单位数量`
  无对应既有形状，按数据纪律登记为剩余边界。
- 本 change 不改生产 Java、不改门禁 / CI / AOT 元数据 / 依赖版本线，
  不启用 `abilities_main`，不做画面表现新机制的 Java 接线。

## Capabilities

### New Capabilities

- `channel-threshold-precision`: 用既有阈值条件形状表达 `Rpb3` / `Rpb4` 的
  确定性接线判据、独占文件集合与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载本批接线契约。 -->

## Impact

- 触及 simulation / 锁步确定性：仅改 `abilityBehaviors` 声明式配置与解析契约单测，
  复用既有条件 / 回调 / 动作词汇，不改 `CAbilityData` 分派链路、20 Hz 固定步长、
  `simulation.getSeededRandom()` 与渲染线程状态所有权；不引入未播种 RNG、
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
