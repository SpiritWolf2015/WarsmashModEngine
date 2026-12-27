# Proposal

## Milestone

Milestone: 2026-12-27-ability-completion-milestone

本 change 是里程碑 `tasks.md` 派生清单的 **P1 骨架清零组**，按里程碑 design 的 D2 派生契约与 D3 分组 manifest 立项：
code 集合与文件集合在 `design.md` 声明，验收链沿用里程碑 D4，归档前把里程碑派生清单的 P1 条目标记为完成并填本地提交 hash。
里程碑保持活动状态，本 change 不另立台账、不另定验收口径。

## Why

里程碑 D1 的三分台账以 414 个资产 code 为唯一口径：`112 Java 硬编码 + 205 字段近似接线 + 97 限时状态骨架 = 414`。
97 个骨架全部来自 `precisionAlignedBatch4.json`（55 个）与 `precisionAlignedBatch5.json`（42 个），
形状只有 `createTimedBuff(getAbilityDuration)` + `addBuff`，即给单位挂一个限时状态、不施加任何由确认语义驱动的效果；
其中 36 个是物品能力骨架（是 97 的子集，不是额外一组）。
按 `docs/porting/comparison/01-技能完成度与openwar3对照.md` 的对照，这 97 个骨架里有 26 个在 openwar3 有对应 handler，
说明「注册覆盖已满」与「业务逻辑已实现」不是一回事。

P1 先于 P2/P3/P4 完成，是因为骨架集合由这两个文件的 id 定义，也是 D1 台账分母的解释来源；
若骨架未清零就开工近似接线组，三分计数的口径会随批次漂移。

## What Changes

- 以 97 个骨架 id（含 36 个物品骨架）为唯一输入，逐条核对 1.27a `Units\AbilityMetaData.csv` 的
  `useSpecific` 语义行与 `AbilityData.csv` / `UI\WorldEditStrings.txt` 的取值，按确认语义把它们从
  「限时状态骨架」升级为由数据字段驱动的行为，或如实登记为剩余边界。
- 只在 P1 独占的文件集合内改动：`precisionAlignedBatch4.json`、`precisionAlignedBatch5.json` 与
  `PrecisionAlignedBatch4ConfigurationTest` / `PrecisionAlignedBatch5ConfigurationTest` 两个批次单测。
- 沿用既有 abilitybuilder 模板与 action / callback / condition 词汇，不改 `CAbilityData` 分派链路、
  不改生产 Java、不新增第三方框架或依赖。
- 按里程碑 D4 统一验收链完成本机门禁、本地提交、Debian 13 VM 全量同步、真红/真绿、整链与 native 冒烟，
  并在验收记录报告三分计数前后、36 个物品骨架计数、语义来源行与 FX 绑定 id 数变化。
- 归档前回写里程碑派生清单 P1 条目并填本地提交 hash（明确未推送），同步 `docs/explanation/ability-registration.md`。

## Capabilities

### New Capabilities

- `ability-skeleton-clearance`: 97 个限时状态骨架的语义确认口径、独占文件集合与清零验收契约。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载行为契约，避免与活动 delta 的 capability 相交。 -->

## Impact

- 触及 simulation / 锁步确定性：改动限于 `abilityBehaviors` 声明式配置与解析契约单测，由既有
  `CAbilityData.loadAbilityBuilderFiles()` 与 `CSimulation` 现有链路解释执行；不引入未播种 RNG、
  墙钟时间或线程调度，20 Hz 固定步长、`simulation.getSeededRandom()` 与渲染线程状态所有权不变。
- 支持的 War3 资产版本：字段语义与数值依据 1.27a 的 `AbilityMetaData.csv` / `AbilityData.csv` /
  `WorldEditStrings.txt`（UTF-8），不假设 1.33+ 模型格式或 Lua；ini 路径继续只用正斜杠。
- 许可与来源边界：按 `docs/references/UPSTREAM.md` 矩阵 T2，只把 openwar3 的行为描述、字段命名与
  数据纪律当研究资料（MIT 与本项目 AGPL-3.0 的只读组合），不搬运其 TS 源码、不引入依赖。
- 冻结边界：不新增 `tools/checks/check_*.py`，不改 16 项门禁 / 8 评审维度 / CI 步骤 / AOT 元数据 /
  依赖版本线 / 可热更 Java 25 语法子集 / 2000 与 200 有效行红线；不启用 `abilities_main`；
  共享行（`CODEBUDDY.md`、根 `build.gradle`、`settings.gradle`、`.github/workflows/ci.yml`、
  `tools/check_all.py`）不动，越界发现只写入验收记录；资产 SLK、临时 ini 与 native 冒烟日志不入库；
  远端同步仍归程序员手动。
