# Tasks

## 1. 前置只读复核

- [x] 1.1 按总 change 派生契约新建四件套（proposal 引用 Milestone，
  design 含 T4 对照，tasks 沿用 D4 验收链，spec delta 写 `## Purpose`）。
- [x] 1.2 只读复核 `openwar3/src/ai/casting.ts`、
  `src/ai/plus/targeting.ts` / `profile.ts` 的决策分层形态、
  `CMeleeAIDifficultyProfile` 周期 tick 与台账基线
  245 行 / 107 个 code。

## 2. 实现

- [x] 2.1 新增 `CMeleeAIDecision` 三 pass 周期门与瞄准层级。
- [x] 2.2 新增 `CMeleeAIDecisionContractTest` 覆盖周期门、
  层级映射、AoE 门槛与确定性。
- [x] 2.3 同步两份中文文档（编号只增不重排）。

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

- 本地提交 `a307d0e8`（四件套、Java 决策分层、契约单测与文档），
  提交时**未推送**；VM 全量同步后最小 git 基线（VM 本地提交），
  VM 工作区干净。
- 前置复核：`openwar3/src/ai/casting.ts:44`（`CAST_PERIOD=0.5`）、
  `:75`（`NEAR_DEATH=0.5` 与 AoE 门槛）、
  `src/ai/plus/targeting.ts` 与 `profile.ts` 的瞄准层级形态，
  本项目 `CMeleeAIDifficultyProfile` 的 10/20/40 tick 周期。
- 实现：`CMeleeAIDecision` 只读顶层类型，持有
  `CMeleeAIDifficultyProfile`，用整数模运算给出
  build / army / cast 三 pass 的 20 Hz tick 周期门，
  按难度返回 naive / sound / expert 瞄准层级与
  AoE 保守门槛；`CMeleeAIDecisionContractTest` 覆盖
  三 pass 门、层级映射、门槛与确定性。
  `[取舍]` 本批只做周期门与层级读数、不下命令、
  不改 `CSimulation.update()`；随机数仍用
  `simulation.getSeededRandom()`，不复制 openwar3 的
  独立 Park–Miller 流，层级与门槛标 `[待核]`。
- 真红真绿：VM 定向 `--rerun-tasks` 为
  `BUILD SUCCESSFUL in 4m 35s`（含 VM 重编译）；真红把
  `CMeleeAIDecision.java` 的 `AREA_SPELL_MIN_TARGETS = 2`
  注入为 `3` → `BUILD FAILED in 3m 35s`（`:core:test`
  failing tests），还原后 `--rerun-tasks`
  `BUILD SUCCESSFUL in 2m 14s`。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 4 个变更手写 Java 文件无诊断、
  `check_java_hotswap_shape.py` 通过、
  `openspec validate <change> --strict` valid、
  `validate --all --strict` 131 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 152 passed / 0 failed；
  `test --lite` / `build` / `verify --skip-build` 三步退出码均 0，
  新文件 `COVERAGE: changed lines ... CMeleeAIDecision.java 15/15 (100.00%)`、
  `COVERAGE: changed lines TOTAL 179/182 (98.35%), minimum 80.00%`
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
  `WarsmashGdxMapScreen - Loaded`，但仍复现既有
  `orderIdString` 空值引发 `JassException` / `NullPointerException`，
  `play` 报 unexpected log marker（退出码 2）；
  属既有 VM / 地图问题，只报实测、不虚构通过结论。
  截图因 X11 工具不可用未捕获，临时 ini、日志与截图均不入库。
- 剩余边界：20 Hz 步进接线与联机槽位由派生清单后续子 change 承接；
  完整 melee AI 玩法等价性、Blizzard `.ai` 脚本策略与
  Computer+ tuning 数值按总 change 判据登记为后续边界。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，
  未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 派生清单一项为 `2027-01-01-melee-ai-player-state`。
