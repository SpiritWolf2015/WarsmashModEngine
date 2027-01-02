# Proposal

## Why

总 change 派生清单第 2 项。派生清单第 1 项已让 `OBSERVER` 槽位类型
在协议与 UI 可用；但 `HostedGame.setPlayerSlotType` 会把该槽会话
直接丢弃（`userSessionSlots[slot] = null`），房主移到裁判位后
收不到开局消息；`onStartGame()` 也只给 `userSessionSlots` 中非 null
的会话发消息，且 `WarsmashServer.startGame()` 只在所有 permitted
玩家 join 后触发，全是电脑的房间无人 join 就永不开始。
openwar3 `src/net/lobbySetup.ts:450` 的 `moveToObservers` 把玩家
移到 Observers bench，`src/rules/hosted.ts:60` 的 `observerBase`
给观战者一个玩家槽之后的身份。

## What Changes

- `HostedGame` 增 `observerSessions` bench：`OBSERVER` 槽位变更时
  把会话移入 bench、`removeUser` 时移出，槽位广播覆盖 bench。
- `onStartGame` 给 bench 观战者发 `gameLobbyStartGame(bytes, port, -1)`；
  `sessionTokenToSlot` 为空（玩家槽全是电脑）时直接 `startGame()`。
- `MenuUIAnon1103` 对 `-1` 观战标记传 `null` 主机地址与 `0` 本地
  玩家索引，使观战者不连回合服务器、由本地 `MenuUIGameTurnManager`
  按 20 Hz 推进地图。
- 新增 `ObserverStartGameContractTest` 钉住 bench / 开局消息 /
  本地推进形状；按 D4 验收链归档同步主规格。

## Capabilities

### New Capabilities

- `lan-observer-host-and-two-insane`: 房主上观战 bench 后两槽
  `COMPUTER_INSANE` 与开局消息的可复算契约。

### Modified Capabilities

<!-- 无。 -->

## Impact

- 不改 20 Hz 回合协议、不改 proto 字段编号；观战者不占玩家槽、
  不进 `sessionTokenToSlot`、不下命令。
- 不改门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行。
