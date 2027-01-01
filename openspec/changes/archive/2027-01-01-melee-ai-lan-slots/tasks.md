# Tasks

## 1. 前置只读复核

- [x] 1.1 按总 change 派生契约新建四件套（proposal 引用 Milestone，
  design 含 T4 对照，tasks 沿用 D4 验收链，spec delta 写 `## Purpose`）。
- [x] 1.2 只读复核 `openwar3/docs/melee-ai.md:398`、`:243`、`:548`
  的槽位发牌与不作弊口径、`CMapControl` / `CPlayerSlotState` /
  `CBasePlayer` / `War3MapConfig` 底座与台账基线
  245 行 / 107 个 code。

## 2. 实现

- [x] 2.1 新增 `CMeleeAILanSlot` 联机槽位只读契约与 `isEligible()`。
- [x] 2.2 新增 `CMeleeAILanSlotContractTest` 覆盖三档 × 槽位矩阵、
  NORMAL 兜底、确定性与 USER / 非 PLAYING 槽位不可用。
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

- 本地提交 `fce12e9e`（四件套、Java 槽位契约、契约单测与文档），
  提交时**未推送**；VM 全量同步后最小 git 基线（VM 本地提交），
  VM 工作区干净。
- 前置复核：`openwar3/docs/melee-ai.md:398` 的地图发牌形态、
  `:243` 的三档常量、`:548` 的不作弊共用门口径，
  本项目 `CMapControl` / `CPlayerSlotState` / `CBasePlayer` /
  `War3MapConfig` 与 `JassAIEnvironment.startComputerPlayers()` 判定。
- 实现：`CMeleeAILanSlot` 只读顶层类型，
  `fromConfig(War3MapConfig, int)` 读取槽位状态、
  难度 null 时按 NORMAL 兜底，`isEligible()` 给出
  `COMPUTER && PLAYING` 的共用可用性门判据；
  `CMeleeAILanSlotContractTest` 覆盖三档 × 槽位矩阵、
  兜底、确定性、USER 与非 PLAYING 槽位不可用。
  `[取舍]` 只读判据、不下命令、不改 `shared` / `server` 协议；
  完整 `Command` 门接入与 `CSimulation.update()` 驱动
  按总 change 判据登记为后续边界。
- 真红真绿：VM 定向 `--rerun-tasks` 为
  `BUILD SUCCESSFUL in 1m 57s`（含 VM 重编译）；真红把
  `CMeleeAILanSlot.java` 的 `isEligible()` 判定
  `CPlayerSlotState.PLAYING` 注入为 `LEFT` →
  `BUILD FAILED in 38s`（`:core:test` failing tests），
  还原后 `--rerun-tasks` `BUILD SUCCESSFUL in 2m 41s`。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 9 个变更手写 Java 文件无诊断、
  `check_java_hotswap_shape.py` 通过、
  `openspec validate <change> --strict` valid、
  `validate --all --strict` 133 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 156 passed / 0 failed；
  `test --lite` / `build` / `verify --skip-build` 三步退出码均 0，
  新文件 `COVERAGE: changed lines ... CMeleeAILanSlot.java 14/14 (100.00%)`、
  `COVERAGE: changed lines TOTAL 214/217 (98.62%), minimum 80.00%`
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
- 剩余边界：完整 `Command` 门接入、`CSimulation.update()` 驱动、
  Blizzard `.ai` 脚本策略与 Computer+ tuning 数值
  按总 change 判据登记为后续边界，
  不声称与 openwar3 或原版玩法逐帧一致。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，
  未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 派生清单 5 项全部完成后归档总 change。
