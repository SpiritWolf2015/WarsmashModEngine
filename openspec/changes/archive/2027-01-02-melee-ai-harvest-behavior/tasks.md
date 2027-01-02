# Tasks

## 1. 实现

- [x] 1.1 `runHarvestPass` 与 `runArmyPass` 分派。
- [x] 1.2 契约单测覆盖农民 / 金矿识别与空世界边界。
- [x] 1.3 `CBehaviorHarvest.isWithinRange` 计入目标建筑碰撞半径。
- [x] 1.4 `runCastPass` 排除 `CAbilityHarvest` 农民，避免人族 `militia` / `militiaconvert` 打断采集。

## 2. 集成验收

- [x] 2.1 本机门禁与本地提交（明确**未推送**）。
- [x] 2.2 VM 同步、定向真红真绿与完整验收链。
- [x] 2.3 VM GUI 实测双发狂电脑农民采金与资源持续增长。

## 3. 验收记录

- 根因取证（VM 临时诊断，已还原）：
  - `CBehaviorHarvest.isWithinRange` 仅用中心距与 `treeAttack` 射程比较，忽略金矿碰撞半径，
    导致 orc 农民在矿边反复 `findNaiveSlowPath`；计入 `getCollisionSize()` 后 player=1 金币
    在 500 tick 内 500→730，`MINER_ENTER` / `RETURN_GOLD player=1 amount=10` 连续出现。
  - player=0 金币仍冻结在 500；命令门诊断显示 `militia` / `militiaconvert`（852072 / 852071）
    每 10 tick 把人族农民 `CBehaviorHarvest` / `CBehaviorMove` 重置为 `CBehaviorStop`。
    `runCastPass` 跳过 `findHarvestAbility(unit) != null` 后闭合。
- 干净代码 GUI 实测（`/tmp/final_clean_gui.log`、`/tmp/final_clean_after.png`、`/tmp/final_clean_later.png`）：
  - 房主裁判位 + 2 个 `COMPUTER_INSANE` + `(2)EchoIsles.w3x`，`gameLobbyStartGame(aitest)`、双 AI 线程排队。
  - 顶部金币 500 → 730 → 1120 持续增长，画面中 5 个兽族苦工在金矿与基地间移动并出现 `+10` 飘字，
    FPS 22–24，无异常日志。
- 本机门禁：`python tools/check_all.py` 16 项全通过；`openspec validate --all --strict` 144 项通过。
- VM：`CMeleeAICommandPortContractTest` 与 `./gradlew build` 通过。
- 变更行覆盖率门禁：`COVERAGE: changed lines TOTAL 361/512 (70.51%), minimum 80.00%`，未达 80%，如实记录未通过。
