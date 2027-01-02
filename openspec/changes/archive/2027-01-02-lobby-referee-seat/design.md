# Design

## Context

既有 `HostedGame.observerSessions` 与 `LobbyGameLobbyStartGameNotice.observer`
已让房主以观战身份进入对局，但房间列表中缺少独立的裁判位席位行。

## Decisions

### D1 协议与基线

`LobbyServerToClientEnvelope` 释放保留号 26 给
`LobbyGameLobbySetObserver(slot, user_name)`；同步 proto 基线
（+3 published fields）与 `docs/reference/network-protocol.md`。

### D2 服务端广播门

`broadcastObserverSeat()` 只在 `observerSessions` 非空（或裁判席刚刚离开）时
发消息，避免改变无裁判位房间既有的消息序列与单测预期。

### D3 客户端 UI

`TeamSetupPane.setObserverSeat` 使用 `PlayerSlotPane` 在玩家槽位下方新增独立行，
锚点接在最后一个玩家槽位下方；`PlayerSlotPane.setObserverSeatText` 显示中文
「裁判位：<用户名>」并禁用菜单与按钮。

### D4 验收链

16 项门禁、proto 基线、openspec 校验、VM 定向单测 / 服务端单测 / `build`、
GUI 实测房间三行（双发狂电脑 + 裁判位 aihost）与开局双 AI + 观战门。
