# Proposal

## Why

`2026-12-31-orb-spells-chance-threshold` 拆分了 `AIpb`/`AIsb`/`Afak` 并接上 `Iob2`。
按更准确的「配置已用 `dataField`」口径复算，剩余 300 行 / 119 个 code 中
`precisionAlignedBatch4.json` 的 9 id 共享骨架条目里的 `Assk` 有
`Ssk1(A,减少伤害几率 (%))` / `Ssk2(B,最小伤害)` / `Ssk3(C,忽略伤害)` /
`Ssk4(D,包括远程伤害)` / `Ssk5(E,包括近战伤害)` 五条确认语义行。
`cloud-fog` 与 `orb-spells` 两批都把「`Assk` 所在的骨架文件与其余共享条目」
登记为后续边界；按已确立的「共享条目逐 code 分发」口径先拆出 `Assk`，
再用既有 `if` + `f<` + `randomBoundedFloat(100)` + `getAbilityDataAsFloat A`
接 `Ssk1`，把 20 Hz 锁步确定性下的几率判定落到已注册形状上。
`Ssk2` / `Ssk3` 缺「最小伤害 / 忽略伤害数量」的既有形状，
`Ssk4` / `Ssk5` 需远程 / 近战目标分类条件，按数据纪律登记为剩余边界。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 在独占的 `precisionAlignedBatch4.json` 内把 9 id 共享 `NORMAL_UNITTARGET` 条目
  拆成 `['Assk']` 与其余 8 个 id 两个同文件条目（id 不重复、不跨文件注册），
  其余 8 个 id 的既有动作不变。
- 给 `Assk` 用既有 `createDamageTakenModificationListener` /
  `addDamageTakenModificationListener` / `if` / `f<` /
  `randomBoundedFloat(rawFloat 100)` / `getAbilityDataAsFloat A` /
  `setDamageTakenMultiplier` 形状接 `Ssk1 减少伤害几率 (%)`：
  命中才把本次伤害倍率置为形状常量 0（忽略伤害），`elseActions` 显式为空表。
  数值一律经数据回调读取（0 为既有形状常量，不读作资产数值），
  随机数仍走 `simulation.getSeededRandom()`。
- 同步 `PrecisionAlignedBatch4ConfigurationTest` 的条目数 / id 集合与形状断言，
  并沿用里程碑 D4 验收链（本机门禁、本地提交、VM 全量同步、真红真绿、
  整链、地图加载冒烟）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  `precisionAlignedBatch4.json` 语义行缺口清单；`Ssk2`~`Ssk5`
  与同条目其余 8 个 id 的既有缺口按数据纪律登记为剩余边界。
- 本 change 不改生产 Java、不改门禁 / CI / AOT 元数据 / 依赖版本线，
  不启用 `abilities_main`，不改骨架计数口径，不做画面表现新机制的 Java 接线。

## Capabilities

### New Capabilities

- `damage-reduction-chance-threshold`: 共享骨架条目按 code 分发后用既有播种随机
  形状表达 `Ssk1` 的确定性接线判据、独占文件集合与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载本批接线契约。 -->

## Impact

- 触及 simulation / 锁步确定性：仅改 `abilityBehaviors` 声明式配置与解析契约单测，
  复用既有条件 / 回调 / 动作 / 监听器词汇；`randomBoundedFloat` 经
  `simulation.getSeededRandom()` 取数，不改 `CAbilityData` 分派链路、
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
