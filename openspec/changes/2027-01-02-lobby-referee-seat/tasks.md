# Tasks

## 1. 实现

- [x] 1.1 新增 `LobbyGameLobbySetObserver` 协议、基线字段与协议文档。
- [x] 1.2 `HostedGame` 裁判席广播与无裁判位时静默门。
- [x] 1.3 监听链 / writer / handler / `MenuUIObserverSeatRunnable` / `BattleNetUI` 贯通。
- [x] 1.4 `TeamSetupPane.setObserverSeat` 与 `PlayerSlotPane.setObserverSeatText` 独立席位行。
- [x] 1.5 扩展 `ObserverSlotUiContractTest` 与 `RecordingClientConnectionContext` 测试桩。

## 2. 集成验收

- [x] 2.1 本机门禁与本地提交（明确**未推送**）。
- [x] 2.2 VM 同步、定向单测、服务端单测、全量构建与覆盖率门禁。
- [x] 2.3 VM GUI 实测房间裁判位席位与双发狂电脑开局。

## 3. 验收记录

- VM GUI 实测（`/tmp/referee_gui.log`、`.tmp_gui/referee_room.png`、`.tmp_gui/referee_game.png`）：
  - 房间三行：`电脑（令人发狂的）` 人族、`电脑（令人发狂的）` 兽族、`裁判位：aihost`，地图 `(2)Echo Isles`。
  - `CommandLog.log` 顺序：`gameLobbySetPlayerSlotType(0, OBSERVER)` →
    `(0, COMPUTER_INSANE)` → `(1, COMPUTER_INSANE)` → `gameLobbyStartGame(aitest)`。
  - 客户端日志连续收到 `gameLobbySetObserver 2 aihost`；开局
    `WarsmashGdxMapScreen - Loaded`、`Melee AI thread queued: player=0/1 difficulty=INSANE`，
    无 `JassException` / `NullPointerException`，观战界面左右面板为空。
- 本机门禁：`python tools/check_all.py` 16 项全通过；`openspec validate --all --strict` 通过。
- VM：`ObserverSlotUiContractTest`、`ObserverStartGameContractTest`、`server:test`、`./gradlew build` 通过。
- 变更行覆盖率门禁：`COVERAGE: changed lines TOTAL 383/583 (65.69%), minimum 80.00%`，未达 80%，如实记录未通过。
