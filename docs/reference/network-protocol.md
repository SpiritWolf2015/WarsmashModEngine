---
title: 网络消息协议
last_updated: 2026-12-06
status: complete
---

# 网络消息协议

帧同步应用层与 uberserver 大厅使用的 Protobuf 消息协议。v0.0.3 起，消息由 `.proto` 单一来源定义，替代原先手写 `ByteBuffer` 编解码；**BREAKING**：字节格式与旧版本不互通，客户端与服务器必须同版本部署。实现位于 `shared/src/com/etheller/warsmash/networking/`，定义位于 `shared/proto/`。

## 传输封装

```
TCP 大厅（NioSocketChannel）
└─ LengthFieldBasedFrameDecoder（4 字节 length 前缀，BIG_ENDIAN）
   └─ Protobuf envelope 消息

UDP 数据报（NioDatagramChannel）
└─ 有序层（序号 + 重传请求，锁步业务语义保留）
   └─ 载荷：一个或多个 length-prefixed envelope 消息
```

- `length` 是本消息剩余字节数（不含自身）；一个数据报或一次 TCP 读可承载多条消息，坏包（长度大于剩余字节、未知 envelope 分支）被跳过并记录诊断，不终止通道。
- 每个方向用一个 envelope 的 `oneof payload` 承载具体消息，**字段编号沿用旧协议常量值**；`protocol_version = 20`（对局）/ `40`（大厅）用于握手，不匹配时明确拒绝连接。当前协议版本为 1。
- 字节序与字段编码由 Protobuf 与 `LengthFieldBasedFrameDecoder` 决定，不再手工维护 BIG_ENDIAN `ByteBuffer` 布局。
- 序号层与重传机制见 [帧同步实现](../explanation/lockstep-simulation.md#传输层可靠有序-udp)。

## 客户端 → 服务器

定义见 `shared/proto/game_protocol.proto` 的 `ClientToServerEnvelope`。这些消息都带 `session_token`（int64）。

| 编号 | 字段名 | 消息 | 字段 | 语义 |
|---|---|---|---|---|
| 1 | `issue_target_order` | `ClientIssueTargetOrder` | session_token, unit_handle_id, ability_handle_id, order_id, target_handle_id, queue | 对目标下达订单 |
| 2 | `issue_point_order` | `ClientIssuePointOrder` | session_token, unit_handle_id, ability_handle_id, order_id, x, y, queue | 对地面坐标下达订单 |
| 3 | `issue_drop_item_order` | `ClientIssueDropItemOrder` | session_token, unit_handle_id, ability_handle_id, order_id, target_handle_id, x, y, queue | 丢弃物品到坐标 |
| 9 | `issue_drop_item_on_target_order` | `ClientIssueDropItemOnTargetOrder` | session_token, unit_handle_id, ability_handle_id, order_id, target_handle_id, target_hero_handle_id, queue | 丢弃物品到目标 |
| 4 | `issue_immediate_order` | `ClientIssueImmediateOrder` | session_token, unit_handle_id, ability_handle_id, order_id, queue | 立即订单 |
| 5 | `unit_cancel_training` | `ClientUnitCancelTraining` | session_token, unit_handle_id, cancel_index | 取消训练队列项 |
| 6 | `finished_turn` | `ClientFinishedTurn` | session_token, game_turn_tick | 回合完成上报 |
| 7 | `join_game` | `ClientJoinGame` | session_token | 加入对局 |
| 8 | `frames_skipped` | `ClientFramesSkipped` | session_token, skipped_count | 跳帧上报 |
| 10 | `issue_gui_player_event` | `ClientIssueGuiPlayerEvent` | session_token, event_id | GUI 玩家事件 |

## 服务器 → 客户端

定义见 `shared/proto/game_protocol.proto` 的 `ServerToClientEnvelope`。这些消息**不带 `session_token`**，订单类消息带 `player_index`（服务器由 token 映射得到）。

| 编号 | 字段名 | 消息 | 字段 | 语义 |
|---|---|---|---|---|
| 1 | `issue_target_order` | `ServerIssueTargetOrder` | player_index, unit_handle_id, ability_handle_id, order_id, target_handle_id, queue | 广播对目标订单 |
| 2 | `issue_point_order` | `ServerIssuePointOrder` | player_index, unit_handle_id, ability_handle_id, order_id, x, y, queue | 广播坐标订单 |
| 3 | `issue_drop_item_order` | `ServerIssueDropItemOrder` | player_index, unit_handle_id, ability_handle_id, order_id, target_handle_id, x, y, queue | 广播丢弃物品 |
| 10 | `issue_drop_item_on_target_order` | `ServerIssueDropItemOnTargetOrder` | player_index, unit_handle_id, ability_handle_id, order_id, target_handle_id, target_hero_handle_id, queue | 广播对目标丢弃 |
| 4 | `issue_immediate_order` | `ServerIssueImmediateOrder` | player_index, unit_handle_id, ability_handle_id, order_id, queue | 广播立即订单 |
| 5 | `unit_cancel_training` | `ServerUnitCancelTraining` | player_index, unit_handle_id, cancel_index | 广播取消训练 |
| 11 | `issue_gui_player_event` | `ServerIssueGuiPlayerEvent` | player_index, event_id | 广播 GUI 玩家事件 |
| 6 | `finished_turn` | `ServerFinishedTurn` | game_turn_tick | 回合推进 |
| 7 | `accept_join` | `ServerAcceptJoin` | player_index | 接受加入 |
| 8 | `start_game` | `ServerStartGame` | （无） | 开始对局 |
| 9 | `heartbeat` | `ServerHeartbeat` | （无） | 心跳 |

注意两个方向的类型编号**不完全一致**：客户端的 `issue_gui_player_event` 是 `10`，服务器侧是 `11`；`frames_skipped`(8) 只存在于客户端→服务器，`heartbeat`(9) 只存在于服务器→客户端。编号 12–19 已 `reserved`，20 为 `protocol_version`。

## 大厅客户端 → 服务器

定义见 `shared/proto/lobby_protocol.proto` 的 `LobbyClientToServerEnvelope`，公共枚举与 `GamesListItem` 在 `lobby_common.proto`。

| 编号 | 字段名 | 消息 | 字段 | 语义 |
|---|---|---|---|---|
| 1 | `handshake` | `LobbyHandshake` | game_id, version | 握手 |
| 2 | `create_account` | `LobbyCreateAccount` | username, password_hash | 创建账号 |
| 3 | `login` | `LobbyLogin` | username, password_hash | 登录 |
| 4 | `join_channel` | `LobbyJoinChannel` | session_token, channel_name | 加入频道 |
| 5 | `chat_message` | `LobbyChatMessage` | session_token, text | 聊天消息 |
| 6 | `emote_message` | `LobbyEmoteMessage` | session_token, text | 表情消息 |
| 7 | `query_games_list` | `LobbyQueryGamesList` | session_token | 查询游戏列表 |
| 8 | `query_game_info` | `LobbyQueryGameInfo` | session_token, game_name | 查询游戏信息 |
| 9 | `join_game` | `LobbyJoinGame` | session_token, game_name | 加入游戏 |
| 10 | `create_game` | `LobbyCreateGame` | session_token, game_name, map_name, total_slots, game_speed, visibility, map_checksum | 建房 |
| 11 | `leave_game` | `LobbyLeaveGame` | session_token | 离开游戏 |
| 12 | `upload_map_data` | `LobbyUploadMapData` | session_token, sequence_number, data | 上传地图分片 |
| 13 | `upload_map_data_done` | `LobbyUploadMapDataDone` | session_token, sequence_number | 上传完成 |
| 14 | `request_map` | `LobbyRequestMap` | session_token | 请求地图 |
| 15 | `game_lobby_set_player_slot` | `LobbyGameLobbySetPlayerSlot` | session_token, slot, player_type | 设置槽位类型 |
| 16 | `game_lobby_set_player_race` | `LobbyClientGameLobbySetPlayerRace` | session_token, slot, race_item_index | 设置种族 |
| 21 | `game_lobby_start_game` | `LobbyGameLobbyStartGame` | session_token | 开始游戏 |

## 大厅服务器 → 客户端

定义见 `shared/proto/lobby_protocol.proto` 的 `LobbyServerToClientEnvelope`。

| 编号 | 字段名 | 消息 | 字段 | 语义 |
|---|---|---|---|---|
| 1 | `handshake_accepted` | `LobbyHandshakeAccepted` | （无） | 握手通过 |
| 2 | `handshake_denied` | `LobbyHandshakeDenied` | reason | 握手拒绝 |
| 3 | `account_creation_ok` | `LobbyAccountCreationOk` | （无） | 账号创建成功 |
| 4 | `account_creation_failed` | `LobbyAccountCreationFailed` | reason | 账号创建失败 |
| 5 | `login_ok` | `LobbyLoginOk` | session_token, welcome_message | 登录成功 |
| 6 | `login_failed` | `LobbyLoginFailed` | reason | 登录失败 |
| 7 | `joined_channel` | `LobbyJoinedChannel` | channel_name | 已加入频道 |
| 8 | `bad_session` | `LobbyBadSession` | （无） | 会话无效 |
| 9 | `channel_message` | `LobbyChannelMessage` | user_name, message | 频道消息 |
| 10 | `channel_emote` | `LobbyChannelEmote` | user_name, message | 频道表情 |
| 11 | `begin_games_list` | `LobbyBeginGamesList` | （无） | 列表开始 |
| 12 | `games_list_item` | `LobbyGamesListItem` | item | 列表项 |
| 13 | `end_games_list` | `LobbyEndGamesList` | （无） | 列表结束 |
| 14 | `joined_game` | `LobbyJoinedGame` | game_name, map_name, map_checksum | 已加入游戏 |
| 15 | `join_game_failed` | `LobbyJoinGameFailed` | reason | 加入失败 |
| 16 | `game_creation_ok` | `LobbyGameCreationOk` | （无） | 建房成功 |
| 17 | `game_creation_failed` | `LobbyGameCreationFailed` | reason | 建房失败 |
| 18 | `channel_server_message` | `LobbyChannelServerMessage` | user_name, message_type | 频道系统消息 |
| 19 | `begin_send_map` | `LobbyBeginSendMap` | （无） | 地图下发开始 |
| 20 | `send_map_data` | `LobbySendMapData` | sequence_number, data | 地图分片 |
| 21 | `end_send_map` | `LobbyEndSendMap` | sequence_number | 地图下发结束 |
| 22 | `server_error_message` | `LobbyServerErrorMessage` | message_type | 服务器错误 |
| 23 | `game_lobby_set_player` | `LobbyGameLobbySetPlayer` | slot, user_name | 槽位玩家 |
| 24 | `game_lobby_set_player_type` | `LobbyGameLobbySetPlayerType` | slot, player_type | 槽位类型 |
| 25 | `game_lobby_set_player_race` | `LobbyGameLobbySetPlayerRace` | slot, race_item_index | 槽位种族 |
| 26 | `game_lobby_set_observer` | `LobbyGameLobbySetObserver` | slot, user_name | 裁判位席位 |
| 30 | `game_lobby_start_game` | `LobbyGameLobbyStartGameNotice` | host_ip_address, host_udp_port, your_server_player_slot, observer | 进入对局 |

## 字段语义

| 字段 | 含义 |
|---|---|
| `session_token` | 会话令牌，服务器用 `sessionTokenToPermittedSlot` 映射到玩家槽位 |
| `player_index` | 服务器槽位号；客户端再通过 `serverSlotToMapSlot` 映射到地图玩家索引 |
| `unit_handle_id` | 单位 handle id，由 `HandleIdAllocator` 分配，各客户端必须一致 |
| `ability_handle_id` | 技能 handle id |
| `order_id` | 订单类型编号 |
| `target_handle_id` | 目标对象 handle id |
| `x` / `y` | 世界坐标（float） |
| `queue` | 是否追加到订单队列（bool，旧协议的 1 字节标志） |
| `game_turn_tick` | 回合号；客户端上报时服务器会加 `MAGIC_DELAY_OFFSET`（4） |
| `skipped_count` | 跳过的帧数 |
| `event_id` | GUI 玩家事件编号 |
| `password_hash` | 密码哈希的 UTF-16 字节序列（bytes） |
| `map_checksum` | 地图校验和 |

## 前后兼容

- 新增字段必须使用未使用的字段编号，旧端会忽略未知字段；已发布字段编号→类型/语义登记在 `tools/checks/proto_baseline.json`，`check_proto.py` 对复用、改义或删除（未 `reserved`）的字段报错。
- 不再使用的编号写入 envelope 的 `reserved`，禁止复用。
- `protocol_version` 握手不匹配时拒绝连接并给出明确提示，避免新旧端静默错乱。

## 编解码实现

| 角色 | 实现 |
|---|---|
| 对局/大厅消息定义 | `shared/proto/game_protocol.proto`、`shared/proto/lobby_protocol.proto`、`shared/proto/lobby_common.proto` |
| 生成源码 | `protoc` 生成到 `shared/build/generated/sources/proto/main/java`，带生成器头、不入库、排除在 Java 源码门禁之外 |
| 编解码 | Netty pipeline 中的 length-prefixed framing 与 Protobuf codec（具名顶层类） |
| 回调接口 | `ClientToServerListener` / `ServerToClientListener` 与大厅 listener |

## 相关

- 回合对齐与调度见 [帧同步实现](../explanation/lockstep-simulation.md)
- 线程与回投见 [线程模型](../explanation/thread-model.md)
- 服务器启动方式见 [运行联机服务器](../how-to/run-server.md)

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [运行联机服务器](../how-to/run-server.md)
- Reference → [模块职责](modules.md)
- Explanation → [帧同步实现](../explanation/lockstep-simulation.md)
