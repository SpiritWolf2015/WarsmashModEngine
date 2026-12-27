# Proposal

## Milestone

Milestone: 2026-12-27-ability-completion-milestone

本 change 是里程碑 `tasks.md` 派生清单的 **P4 引导 / 区域 / 单位主动精度组**，按里程碑 design
的 D2 派生契约与 D3 分组 manifest 立项，前置为 P1 `ability-skeleton-clearance`。code 集合与文件集合在
`design.md` 声明，验收链沿用里程碑 D4，归档前把里程碑派生清单的 P4 条目标记为完成并填本地提交 hash。
里程碑保持活动状态，本 change 不另立台账、不另定验收口径。

## Why

里程碑 D1 的三分台账以 414 个资产 code 为唯一口径：`112 Java 硬编码 + 205 字段近似接线 + 97 限时状态骨架 = 414`。
205 个近似接线分布在 29 个 `abilityBehaviors` 文件，每个 code 只属于一个文件、无重复归属；
P4 取得其中 14 个文件、**65 个 code**，覆盖引导、波次 / 区域、四族单位主动与反应 / 单位状态组。
按 `docs/porting/openwar3/details/01-技能语义注册表与分派.md`，openwar3 的
`KNOWN_ABILITIES` 给出 324 个 code 的 `target`（unit / point / none / passive）与 `autocast`，
谁能被击中由 `targs1` 在 `src/sim/targeting.ts` 统一判定，handler 不手写 `if (t.flying) continue`；
`SpellApi.launchWave` 把波前抵达单位时再调 handler 的复合机制收口。
本组的 `channelAbilities.json` / `areaWaveAbilities.json` / `reactions.json` / `unitStateAbilities.json`
等仍是局部数值近似，缺的是逐 code 由 `useSpecific` 确认语义驱动的完整行为。

P4 与 P2/P3 的文件集合互不相交，可在 P1 完成后并行或依次开工；画面表现绑定因横跨同批文件，
留到 P5 串行收尾。

## What Changes

- 以 65 个近似接线 code 为唯一输入，逐条核对 1.27a `Units\AbilityMetaData.csv` 的 `useSpecific`
  语义行与 `AbilityData.csv` / `UI\WorldEditStrings.txt` 的取值，把引导 / 区域 / 单位主动组的
  字段近似接线升级为数据驱动的完整行为，或如实登记为剩余精度边界。
- 只在 P4 独占的 14 个配置文件与 4 个对应解析契约单测内改动，不改生产 Java、
  不改 `CAbilityData` 分派链路、不新增第三方框架或依赖。
- 沿用既有 abilitybuilder 模板与 action / callback / condition 词汇；目标类型读能力自身数据、
  命中判据沿用既有统一判定，不发明数值、不引入独立随机源 / 墙钟时间 / 线程调度，不重复注册 id。
- 按里程碑 D4 统一验收链完成本机门禁、本地提交、Debian 13 VM 全量同步、真红/真绿、整链与 native 冒烟，
  并在验收记录报告三分计数前后、本批 code 的语义来源行与 FX 绑定 id 数变化。
- 归档前回写里程碑派生清单 P4 条目并填本地提交 hash（明确未推送），同步 `docs/explanation/ability-registration.md`。

## Capabilities

### New Capabilities

- `ability-channel-unit-precision`: 引导 / 区域 / 单位主动组 65 个近似接线的精度契约与不相交文件集合。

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
