# Proposal

## Why

`2027-01-02-openwar3-lan-observer-melee-ai-module` 归档后，
观战位已可用，但协议层与槽位枚举仍有两处未补齐：

- `net.warsmash.uberserver.lobby.LobbySlotType` 只有
  `USER, COMPUTER`，没有 `OBSERVER`；`LobbyStateImpl.setUserSlotSetting`
  只对 `USER` 槽放行，槽位枚举层无法表达观战席位。
- `LobbyGameLobbyStartGameNotice` 只有 `host_ip_address` /
  `host_udp_port` / `your_server_player_slot` 三字段，
  观战者身份靠 `your_server_player_slot = -1` 哨兵值隐式表达；
  `HostedGame.onStartGame` 给观战者发 `-1`，
  `MenuUIAnon1103` 再判 `yourServerPlayerSlot == -1`。
  openwar3 `src/net/protocol.ts:159-161` 用显式的
  `observers?: Array<{ peer, name }>` 表达观战者。
  哨兵值既不规范也与 `UberserverConstantsTest` 的
  稳定顺序契约冲突。

## What Changes

- `LobbySlotType` 追加 `OBSERVER`（末位、不重编号），
  `LobbyStateImpl.setUserSlotSetting` 允许 `OBSERVER` 槽位设
  `UserSlotSetting.OBSERVER` / `OPEN`。
- proto `LobbyGameLobbyStartGameNotice` 追加
  `bool observer = 4;`；`tools/checks/proto_baseline.json`
  按 `--update-baseline` 口径同步已发布字段。
- 贯通 `GamingNetworkServerToClientListener` /
  Adapter / Notifier / `GamingNetworkServerToClientWriter` /
  `LobbyClientHandler` 的 `observer` 参数，
  `HostedGame.onStartGame` 给观战者发 `observer=true` 与
  `observerBase = userSessionSlotsGameData.length`，
  给玩家发 `false`；`MenuUIAnon1103` 改用显式布尔判观战者。
- 同步 `ObserverSlotTypeContractTest` /
  `ObserverStartGameContractTest` / `RecordingLobbyListener` /
  `LobbyEndToEndTest` 与既有 `UberserverConstantsTest`，
  新增 proto 契约断言。
- 按里程碑 D4 验收链验收并归档同步主规格。

## Capabilities

### New Capabilities

- `lobby-observer-protocol-completion`: 观战槽位枚举与
  大厅协议显式观战标记的可复算契约。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化。 -->

## Impact

- proto 只追加字段编号、不改既有编号；envelope oneof 不变，
  `check_protocol.py` 的四个消息表不受影响。
- 观战者仍不占玩家槽、不进 `sessionTokenToSlot`、不下命令；
  20 Hz 回合协议与锁步确定性不变。
- 不新增 `tools/checks/check_*.py`、不改门禁 / CI /
  AOT 元数据 / 依赖版本线 / 共享行；
  远端同步仍归程序员手动。
