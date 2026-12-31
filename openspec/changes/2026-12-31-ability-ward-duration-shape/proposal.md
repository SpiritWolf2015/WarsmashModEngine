# Proposal

## Why

已归档里程碑 `2026-12-27-ability-completion-milestone` 与
`2026-12-30-ability-range-band-precision` 把 `hostileDotAuras.json` 的语义行缺口
由 8 条收敛到 1 条：`Aapl` 的 `Apl3 灾祸守卫持续时间`。
本轮在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`Units\AbilityMetaData.slk` 中 `Aapl` 专属 `Apl1`（光环持续时间，DataA）、
`Apl2`（每秒伤害，DataB）、`Apl3`（灾祸守卫持续时间，DataC）与 `Aplu`（灾祸守卫单位类型，UnitID），
`Units\AbilityData.slk` 的 `Aura - Plague (Abomination)` 行为
`Data11=120` / `Data12=1` / `Data13=10`。
`createUnit` / `getAbilityUnitId` / `createTimedLifeBuff` / `getAbilityDataAsFloat` /
`addBuff` 等动作与回调均已注册，唯独 `AURA` 模板没有任何「能力加到单位时执行一次」的
动作槽，`addToAuraActions` 是每个进入光环的单位各跑一次，不能用来生成守卫。
因此需要补一个最小 Java 形状：AURA 模板的 `onAddActions` 槽，
再用既有形状把 `Apl3` 接成守卫单位的限时生命，闭合最后一条缺口。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 在 `AbilityBuilderParserTemplateFields` / `AbilityBuilderParser` /
  `CAbilityTypeAbilityTemplateBuilder` / `CAbilityAbilityBuilderAuraTemplate`
  增加 AURA 模板的 `onAddActions` 声明、构造传递与 `onAdd()` 中执行，
  不改 `AbilityBuilderTemplateType` 枚举、不改 `CAbilityData` 按 `code` 查表语义。
- 在 `hostileDotAuras.json` 的 `Aapl` 条目用既有
  `createTimedLifeBuff(getAbilityDataAsFloat C)` + `createUnit(getAbilityUnitId)` +
  `addBuff(getLastCreatedUnit)` 形状接上 `Apl3`，数值一律经数据回调读取。
- 同步解析契约单测与新增 AURA 模板 `onAddActions` 执行契约单测，
  沿用里程碑 D4 验收链（本机门禁、本地提交、VM 全量同步、真红真绿、整链、地图加载冒烟）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  `hostileDotAuras.json` 语义行缺口清单；Java 变化需重编译并跑覆盖率 / 变更行门禁。
- 本 change 不改门禁 / CI / AOT 元数据 / 依赖版本线，不启用 `abilities_main`，
  不做画面表现新机制的 Java 接线。

## Capabilities

### New Capabilities

- `ability-ward-duration-shape`: AURA 模板的一次性 `onAddActions` 形状契约、
  `Apl3` 守卫限时生命的确定性接线判据、独占文件集合与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载本批形状契约。 -->

## Impact

- 触及 simulation / 锁步确定性：新增形状只在 AURA 模板 `onAdd()` 内按既有
  `ABAction` 顺序执行，不改 20 Hz 固定步长、`simulation.getSeededRandom()`
  与渲染线程状态所有权；接线只用既有声明式动作 / 回调 / 数据回调，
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
