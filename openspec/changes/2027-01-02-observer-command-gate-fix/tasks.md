# Tasks

## 1. 实现

- [x] 1.1 观战标记贯通与空命令门。
- [x] 1.2 CSimulation 观战传播与 AI COMPUTER 门控。
- [x] 1.3 契约单测。

## 2. 集成验收

- [x] 2.1 本机门禁、本地提交（明确**未推送**）。
- [x] 2.2 VM 同步、定向真红真绿与完整验收链。
- [x] 2.3 VM GUI 实测观战身份与移动不再被覆盖。

## 3. 验收记录

- 本机门禁：`python tools/check_all.py` 16 项全通过；`openspec validate --all --strict` 144 项通过。
- VM：`./gradlew build` 与 `CMeleeAICommandPortContractTest` 定向单测通过。
- VM GUI 实测（干净代码，`/tmp/final_clean_gui.log`）：
  - `server/CommandLog.log` 顺序实证 `gameLobbySetPlayerSlotType(0, OBSERVER)`、
    `gameLobbySetPlayerSlotType(1, OBSERVER)`、
    `gameLobbySetPlayerSlotType(0, COMPUTER_INSANE)`、
    `gameLobbySetPlayerSlotType(1, COMPUTER_INSANE)`、
    `gameLobbyStartGame(aitest)`。
  - `WarsmashGdxMapScreen - Loaded`、`Melee AI thread queued: player=0 difficulty=INSANE` 与
    `player=1 difficulty=INSANE` 均出现，`JassException` / `NullPointerException` / `orderIdString` 计数为 0。
  - 截图 `.tmp_gui/final_clean_after.png` 与 `.tmp_gui/final_clean_later.png` 显示左右下方单位/命令面板为空，
    房主未占人族玩家槽，观战身份与空命令门生效；AI 农民在金矿与主基地间持续移动并出现 `+10` 资源飘字。
- 变更行覆盖率门禁：`COVERAGE: changed lines TOTAL 361/512 (70.51%), minimum 80.00%`，未达 80%，如实记录未通过。
- 诊断留痕不入库：VM 临时注入的 `AI_DIAG` 日志已 `git checkout` 还原。
