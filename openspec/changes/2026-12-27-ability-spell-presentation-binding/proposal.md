# Proposal

## Milestone

Milestone: 2026-12-27-ability-completion-milestone

本 change 是里程碑 `tasks.md` 派生清单的 **P5 画面表现绑定串行收尾组**，按里程碑 design
的 D2 派生契约与 D3 分组 manifest 立项，前置为 P2 / P3 / P4 全部完成。因横跨同批配置与单测，
本组**不与任何行为组并行**、可改全部 `abilityBehaviors` 配置与解析契约单测。
code 集合与文件集合在 `design.md` 声明，验收链沿用里程碑 D4，
归档前把里程碑派生清单的 P5 条目标记为完成并填本地提交 hash。
里程碑保持活动状态，本 change 不另立台账、不另定验收口径。

## Why

里程碑 D5 与 spec 明确把「画面表现绑定」与「渲染底座可用性」分开计数：
本项目 `viewer5`（2228 个 Java 文件 / 210413 行、182 个特效类）、`CEffectType`、`UberSplat`、
`LightningEffectModel`、`BuffBarIcon`、`AbilityDataUI` 与 `CSimulation.spawnSpellEffectOnPoint()` /
`createLightning()` 等底座齐备，但 302 个配置 id 中只有 **45** 个带任意 FX / 表现类动作，
`createLightningEffect` 只覆盖 1 个 id，`createTemporarySpellEffectOnUnit` 覆盖 26 个条目，
投射物动作 1–2 个 id，而 `createTimedBuff` 覆盖 136 个（含 97 个骨架）。
对照 openwar3 `docs/spell-fx.md` 的五套机制（effect models、buff art、lightning、ubersplats、sound），
本项目缺的是**能力到 art 数据行的绑定体系**：buff 行 `Targetart` / `Effectart` / `Specialart`
三种语义、`Buffart` / `Bufftip` / `Buffubertip` 驱动的信息面板 Status 行、
`LightningEffect` 与 `UberSplatData.slk` 的分发都没有逐能力落地。
「有渲染器」不能被误读为「表现已接线」，因此需要一个独立可计数的收尾组。

## What Changes

- 以「配置 id 的 FX 绑定数」为唯一可核验进度尺，把 45 个 FX 绑定 id 提升到覆盖所有已落地 code；
  不能完成时如实登记剩余边界，不虚构通过结论、不设数值阈值。
- 补五套表现机制的绑定：effect models、buff art 三语义、lightning、ubersplats、sound，
  并补齐 `Targetart` / `Effectart` / `Specialart` 与 `Buffart` / `Bufftip` / `Buffubertip`、
  `LightningEffect` 与 `UberSplatData.slk` 的**读取与分发**。
- 只在 P5 允许的范围内改动：全部 `abilityBehaviors` 配置、对应解析契约单测，
  以及为读取 / 分发 art 数据行所必需的生产 Java 与各文件版权头；不改共享行、
  不新增第三方框架或依赖、不改 `CAbilityData` 的按 `code` 查表分派语义。
- 沿用既有 abilitybuilder 模板与 action / callback / condition 词汇；新增 Java 严格符合
  可热更 Java 25 语法子集、H1/H2/H3/H4 与 2000 / 200 有效行红线，中文注释与英文运行输出。
- 按里程碑 D4 统一验收链完成本机门禁、本地提交、Debian 13 VM 全量同步、真红/真绿、整链与
  native 冒烟（Java 变化必须重编译 native binary），并在验收记录报告三分计数前后、
  FX 绑定 id 数变化、各 art 字段的读取与分发范围及 16 项门禁 / openspec / 覆盖率实测。
- 归档前回写里程碑派生清单 P5 条目并填本地提交 hash（明确未推送），同步
  `docs/explanation/ability-registration.md` 与推导层知识库篇目。

## Capabilities

### New Capabilities

- `ability-spell-presentation-binding`: 五套画面表现机制的绑定计数口径、art 数据行读取与分发契约及串行收尾验收要求。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载行为契约，避免与活动 delta 的 capability 相交。 -->

## Impact

- 触及 simulation / 锁步确定性：表现绑定落在既有 `abilityBehaviors` 声明式配置与既有渲染 / UI 链路，
  若需新增 Java 读取与分发，只做方法体内等价改写；不引入未播种 RNG、墙钟时间或线程调度，
  20 Hz 固定步长、`simulation.getSeededRandom()` 与渲染线程状态所有权不变，
  游戏状态仍只在渲染线程访问，网络线程仍通过 `Gdx.app.postRunnable()` 回交。
- 支持的 War3 资产版本：art 字段与语义依据 1.27a 的 `AbilityMetaData.csv` / `AbilityData.csv` /
  `UberSplatData.slk` 与 `UI\WorldEditStrings.txt`（UTF-8），不假设 1.33+ 模型格式或 Lua；
  ini 路径继续只用正斜杠。
- 许可与来源边界：按 `docs/references/UPSTREAM.md` 矩阵 T2，只把 openwar3 的行为描述、字段命名与
  数据纪律当研究资料（MIT 与本项目 AGPL-3.0 的只读组合），不搬运其 TS 源码、不引入依赖；
  新增 Java 仍走 AGPL-3.0 与每文件版权头规则。
- 冻结边界：不新增 `tools/checks/check_*.py`，不改 16 项门禁 / 8 评审维度 / CI 步骤 / AOT 元数据 /
  依赖版本线 / 可热更 Java 25 语法子集 / 2000 与 200 有效行红线；不启用 `abilities_main`；
  共享行（`CODEBUDDY.md`、根 `build.gradle`、`settings.gradle`、`.github/workflows/ci.yml`、
  `tools/check_all.py`）不动，越界发现只写入验收记录；资产 SLK、临时 ini 与 native 冒烟日志不入库；
  远端同步仍归程序员手动。
