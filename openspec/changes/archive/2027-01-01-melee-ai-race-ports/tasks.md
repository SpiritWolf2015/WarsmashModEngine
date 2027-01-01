# Tasks

## 1. 前置只读复核

- [x] 1.1 按总 change 派生契约新建四件套（proposal 引用 Milestone，
  design 含 T4 对照，tasks 沿用 D4 验收链，spec delta 写 `## Purpose`）。
- [x] 1.2 只读复核 `openwar3/src/ai/plus/races.ts` 的四族端口
  与 `PlusStrategy` 字段形态、`CRace` / `CRaceManager` 底座、
  20 Hz 换算口径与台账基线 245 行 / 107 个 code。

## 2. 实现

- [x] 2.1 新增 `CMeleeAIRacePort` 四族只读端口顶层类型。
- [x] 2.2 新增 `CMeleeAIRacePortContractTest` 覆盖四族端口、
  权重 / tier / 扩张时钟换算、未知 ordinal 兜底与确定性。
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

- 本地提交 `38d6fa72`（四件套、Java 端口、契约单测与文档），
  提交时**未推送**；VM 全量同步后最小 git 基线（VM 本地提交），
  VM 工作区干净。
- 前置复核：`openwar3/src/ai/plus/races.ts:41`、`:175`、`:794`
  的四族端口与 `PlusStrategy` 字段形态、`CRace` / `CRaceManager`
  底座、20 Hz 换算口径。
- 实现：`CMeleeAIRacePort` 只读顶层类型，
  `forRace(CRace)` 按 `ordinal()` 用 `if-else` 返回四族端口
  （`rifles` / `raiders` / `fiends` / `lore`），
  扩张时钟按 20 Hz 换算，未知 ordinal 兜底 human 端口。
  `CMeleeAIRacePortContractTest` 覆盖四族分支、权重 / tier /
  扩张时钟、兜底与确定性。
  `[取舍]` 权重与时钟除 `:794` 可核验示例与 AMAI 形态叙述外
  按本项目 tuning 得出、标 `[待核]`；端口只读、不下命令、
  不改采集或结算，不引入独立随机流、墙钟或线程调度。
- 真红真绿：VM 定向 `--rerun-tasks` 为
  `BUILD SUCCESSFUL in 3m 1s`（含 VM 重编译）；真红把
  `CMeleeAIRacePort.java` human 分支的 `26` 注入为 `27` →
  `BUILD FAILED in 44s`（`:core:test` failing tests），
  还原后 `--rerun-tasks` `BUILD SUCCESSFUL in 53s`。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 2 个新增手写 Java 文件无诊断、
  `check_java_hotswap_shape.py` 通过、
  `openspec validate <change> --strict` valid、
  `validate --all --strict` 130 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 150 passed / 0 failed；
  `test --lite` / `build` / `verify --skip-build` 三步退出码均 0，
  新文件 `COVERAGE: changed lines ... CMeleeAIRacePort.java 24/24 (100.00%)`、
  `COVERAGE: changed lines TOTAL 164/167 (98.20%), minimum 80.00%`
  与 `OK: changed-line gate passed`。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变
  （骨架计数 90 不变），`audit-abilities` 仍为
  `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定 52 / 302 不变；
  语义行缺口清单仍为 245 行 / 107 个 code（本批不改配置）。
- 地图加载冒烟：沿用 GraalVM CE 25、
  `native-run-lib/libjawt.so` 临时替换（跑完还原）、`DISPLAY=:0` /
  `XAUTHORITY`、安全文件名地图与绝对路径 ini 口径，
  首次 `play ... --out /tmp/race-smoke` 报
  `ERROR: timed out waiting for map load`（退出码 2）；
  同配置原样复跑 `--out /tmp/race-smoke2` 命中
  `WarsmashGdxMapScreen - Loaded` 并复现既有
  `orderIdString` 空值引发 `JassException` / `NullPointerException`，
  `play` 报 unexpected log marker（退出码 2）。两次实测一并记录：
  首次超时属 VM / GraalVM native 偶发，复跑证明能力配置已正常加载，
  不虚构通过结论。截图因 X11 工具不可用未捕获，
  临时 ini、日志与截图均不入库。
- 剩余边界：决策分层、20 Hz 步进接线与联机槽位由派生清单
  后续子 change 承接；完整 melee AI 玩法等价性、
  Blizzard `.ai` 脚本策略与 Computer+ tuning 数值按总 change
  判据登记为后续边界。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，
  未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 派生清单一项为 `2027-01-01-melee-ai-decision-layers`。
