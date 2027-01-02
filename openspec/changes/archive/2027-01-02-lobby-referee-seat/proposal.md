# Proposal

## Why

此前 GUI 验收中房间只显示两个玩家槽位（先设为 OBSERVER 再改回
COMPUTER_INSANE），房主虽带 `observer` 开局标记，房间里却没有可见的裁判位
玩家席位。根因是 `HostedGame.observerSessions` 裁判席会话从未广播给客户端，
`TeamSetupPane` 也只为地图玩家槽位创建 `PlayerSlotPane`。

## What Changes

- 协议新增 `LobbyGameLobbySetObserver`（envelope 字段 26，slot + user_name），
  同步 `tools/checks/proto_baseline.json` 与 `docs/reference/network-protocol.md`。
- `HostedGame` 在裁判席会话加入、离开与 `resendLobby` 时广播裁判席席位；
  没有裁判席时不发额外消息以兼容既有大厅流程。
- 监听链 `GamingNetworkServerToClientListener` / Adapter / Notifier /
  `GamingNetworkServerToClientWriter` / `LobbyClientHandler` / `MenuUIAnon1103` /
  `MenuUIObserverSeatRunnable` / `BattleNetUI` 贯通到渲染线程。
- `TeamSetupPane.setObserverSeat` 在玩家槽位下方创建独立裁判位行，
  `PlayerSlotPane.setObserverSeatText` 显示「裁判位：<用户名>」并禁用操作菜单。
- 扩展 `ObserverSlotUiContractTest` 与 `RecordingClientConnectionContext` 测试桩。

## Capabilities

### New Capabilities

- `lobby-referee-seat`: 大厅中独立可见的裁判 / 观战席位与双电脑对战并存契约。

### Modified Capabilities

- `lobby-observer-protocol-completion`: 裁判席广播协议与席位行。

## Impact

- 裁判位会话仍位于 `observerSessions` bench，不占玩家槽、不进 `sessionTokenToSlot`、
  不下命令；玩家槽可全部设为电脑，20 Hz 锁步与 AI 共用命令门不变。
