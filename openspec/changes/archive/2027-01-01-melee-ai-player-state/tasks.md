# Tasks

## 1. 前置只读复核

- [x] 1.1 按总 change 派生契约新建四件套（proposal 引用 Milestone，
  design 含 T4 对照，tasks 沿用 D4 验收链，spec delta 写 `## Purpose`）。
- [x] 1.2 只读复核 `JassAIEnvironment` / `WarsmashGdxMapScreen`
  启动链、`CSimulation.getSeededRandom()` 与 20 Hz `update()`、
  `JassAIEnvironmentStartupTest` 与台账基线
  245 行 / 107 个 code。

## 2. 实现

- [x] 2.1 新增 `CMeleeAIPlayer` 控制器与 tick 周期门决策计数。
- [x] 2.2 在 `JassAIEnvironment.startAI(...)` 按槽位登记控制器
  并提供只读诊断 getter。
- [x] 2.3 新增 `CMeleeAIPlayerStartupContractTest` 覆盖电脑槽位、
  档位 / 端口 / 决策、去重、确定性与「不抽取播种随机流」。
- [x] 2.4 同步两份中文文档（编号只增不重排）。

## 3. 集成验收

- [x] 3.1 本机跑 `check_java_format.py --base origin/main` /
  `check_openspec.py` / `check_all.py` /
  `openspec validate <change> --strict` / `validate --all --strict`，
  做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 VM 全量同步、定向单测真红真绿、
  `test --lite` / `build` / `verify --skip-build`、地图冒烟，
  报告实测输出（重负载一律在 VM）。
- [x] 3.3 补齐验收记录，归档并同步主规格，
  回写总 change 派生清单，做本地提交并报告 hash（未推送）。

## 4. 验收记录

### 首批（2027-01-01，本机与 VM 实测）

- 本地提交 `eb068c43`（四件套、Java 控制器、启动链接线、
  契约单测与文档），提交时**未推送**；
  VM 全量同步后最小 git 基线（VM 本地提交），VM 工作区干净。
- 前置复核：`openwar3/docs/melee-ai.md:548`、
  `openwar3/src/ai/aiPlayer.ts:246`、`:64` 的不作弊口径，
  `JassAIEnvironment` / `WarsmashGdxMapScreen` 启动链、
  `CSimulation.getSeededRandom()`（`:679`）与 20 Hz `update()`（`:509`）。
- 实现：`CMeleeAIPlayer` 顶层类型组合
  `CMeleeAIDifficultyProfile` / `CMeleeAIRacePort` /
  `CMeleeAIDecision`，`onTick(int, Random)` 按周期门累计
  决策计数、接受播种随机流但不抽取；
  `JassAIEnvironment.startAI(...)` 在既有 `startedPlayers`
  去重成功后按槽位登记控制器，提供 `getMeleeAIPlayers()`
  只读诊断；JASS `InitAI` 线程排队与日志不变。
  `CMeleeAIPlayerStartupContractTest` 覆盖电脑槽位登记、
  难度 / 端口 / 决策读数、去重、确定性序列与
  「播种随机流未被推进」断言（`new Random(42).nextInt()` 比对）。
  `[取舍]` 槽位种族由资产装配、本批按 human 端口兜底；
  Java 控制器与 JASS AI 线程共存、不下命令，
  完整 `Command` 门接入与 `CSimulation.update()` 驱动
  登记为后续边界；不引入独立随机流、墙钟或线程调度。
- 真红真绿：VM 定向 `CMeleeAIPlayerStartupContractTest` +
  `JassAIEnvironmentStartupTest` `--rerun-tasks` 为
  `BUILD SUCCESSFUL in 1m 17s`；真红把 `CMeleeAIPlayer.java`
  的 `new CRace(1)` 注入为 `new CRace(2)` →
  `BUILD FAILED in 4m 9s`（`:core:test` failing tests），
  还原后 `--rerun-tasks` `BUILD SUCCESSFUL in 24s`。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 7 个变更手写 Java 文件无诊断、
  `check_java_hotswap_shape.py` 4586 文件通过、
  `openspec validate <change> --strict` valid、
  `validate --all --strict` 132 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 154 passed / 0 failed；
  `test --lite` / `build` / `verify --skip-build` 三步退出码均 0，
  新文件 `COVERAGE: changed lines ... CMeleeAIPlayer.java 18/18 (100.00%)`、
  `COVERAGE: changed lines TOTAL 200/203 (98.52%), minimum 80.00%`
  与 `OK: changed-line gate passed`。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变
  （骨架计数 90 不变），`audit-abilities` 仍为
  `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定 52 / 302 不变；
  语义行缺口清单仍为 245 行 / 107 个 code（本批不改配置）。
- 地图加载冒烟：沿用 GraalVM CE 25、
  `native-run-lib/libjawt.so` 临时替换（跑完还原）、`DISPLAY=:0` /
  `XAUTHORITY`、安全文件名地图与绝对路径 ini 口径，
  `play --mode hotspot --window --nolog --ini <临时 ini>
  --loadfile Legends.w3m --wait 180 --steps 8` 命中
  `WarsmashGdxMapScreen - Loaded`，且本次
  `OK: playtest log assertions passed`（`PLAY_EXIT=0`），
  未出现既有 `orderIdString` 异常；截图因无 X11 自动化工具
  未捕获脚本化输入，日志与截图不入库，只报实测、
  不虚构通过结论。
- 剩余边界：联机槽位与共用可用性门由派生清单第 5 项承接；
  完整 `Command` 门接入、`CSimulation.update()` 驱动、
  Blizzard `.ai` 脚本策略与 Computer+ tuning 数值
  按总 change 判据登记为后续边界。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，
  未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 派生清单一项为 `2027-01-01-melee-ai-lan-slots`。
