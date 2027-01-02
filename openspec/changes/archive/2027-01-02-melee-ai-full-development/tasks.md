# Tasks

## 1. 实现

- [x] 1.1 `CMeleeAIBuildOrder` 四族 fourcc 与开局梯队。
- [x] 1.2 `CMeleeAIWorkerManager` 5 金 + 至少 2 木分配与建造/维修工人保护。
- [x] 1.3 `CMeleeAIBuildPlanner` 选点、建造、人族维修、英雄预算与训练。
- [x] 1.4 `CMeleeAIPlayer` 接入发展 pass，3 单位进攻阈值。
- [x] 1.5 `COrderNoTarget` 补 `targetReceiver.reset()`。
- [x] 1.6 `CMeleeAIBuildOrderContractTest` 契约单测。

## 2. 集成验收

- [x] 2.1 本机门禁与本地提交（明确**未推送**）。
- [x] 2.2 VM 同步、定向真红真绿与完整验收链。
- [x] 2.3 VM GUI 实测房主裁判位 + 双发狂 + EI 的完整发展与交战。

## 3. 验收记录

- 根因取证（VM 临时诊断，已全部还原）：
  - `War3ID` 引用比较导致主基地识别失败，10 农民被派往地图中央矿；
  - `COrderNoTarget.begin` 漏调 `targetReceiver.reset()`，共享接收器残留错误键拦死训练；
  - `CMeleeAIBuildPlanner` 重复下单耗尽金币、士兵抢走英雄预算、建筑工人轮换抽走伐木工；
  - 人族 `CBehaviorHumanBuild` 需 `CBehaviorHumanRepair` 完工，维修 pass 抢原建造工人导致
    `RepairHPmaxed` 与工地永久停滞。
- VM GUI 实测（`/tmp/full_ai7.log`、`/tmp/full_ai7_later.png`）：
  - 房主裁判位 + 2 个 `COMPUTER_INSANE` + `(2)EchoIsles.w3x`，`gameLobbyStartGame(aitest)`。
  - tick 4400–5000 状态：人族 `Hpal=1, halt=1, hbar=1, hhou=3, hfoo=8, hpea=8`（food 29/30）；
    兽族 `Obla=1, oalt=1, obar=1, otrb=2(+1*), ogru=3, opeo=8`（food 25/30）。
  - 资源持续增长（金币与木材双向增长），画面中圣骑士、8 步兵与兽族步兵/剑圣在基地交战，
    `+10` 采金飘字可见；FPS 21–23，无 `JassException` / `NullPointerException` / `orderIdString`。
- 本机门禁：`python tools/check_all.py` 16 项全通过；`openspec validate --all --strict` 145 项通过。
- VM：`CMeleeAIBuildOrderContractTest` + `CMeleeAICommandPortContractTest`、`./gradlew build`、
  `python3 tools/warsmash.py test --lite` 均通过。
- 变更行覆盖率门禁：`COVERAGE: changed lines TOTAL 362/501 (72.26%), minimum 80.00%`，未达 80%，如实记录未通过。
