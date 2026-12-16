---
title: 网络架构
last_updated: 2026-12-16
status: complete
---

# 网络架构

本文描述联机的分层组织：对局走 `shared` 的 Netty UDP 通道，大厅走 `net.warsmash.uberserver` 独立库的 TCP 通道，两者在 `core` 的菜单与地图界面装配。回合推进语义见 [帧同步（Lockstep）实现](lockstep-simulation.md)，消息字段见 [网络消息协议](../reference/network-protocol.md)，线程与回投见 [线程模型](thread-model.md)。文中 `文件:行号` 锚对应当前仓库源码。

## 三层分布

| 层 | 模块 | 内容 |
|---|---|---|
| 传输与协议 | `shared` | `transport/` 的 Netty `NioDatagramChannel` / `NioSocketChannel` bootstrap 与 pipeline、`codec/` 的有序层和 framing、`shared/proto/` 的 Protobuf 定义、`net.warsmash.uberserver` 大厅消息类型 |
| 服务器 | `server` | 大厅、账号、会话管理（`GamingNetworkServerMain`）；另见 [两套服务器](#两套服务器) |
| 客户端 | `core/.../networking/uberserver` | 大厅客户端 `GamingNetworkConnectionImpl` 与 `LobbyClientBootstrap`；`core/.../networking` 的 `WarsmashClient` 负责对局侧 |

v0.0.3 起对局 UDP 与大厅 TCP 都由 Netty EventLoop 驱动，消息由 `.proto` 单一来源定义并经过 length-prefixed framing 与 codec pipeline，取代原先手写 `ByteBuffer` 编解码；字节格式与旧版本不互通，客户端与服务器必须同版本部署（`../reference/network-protocol.md:9`）。

## 对局通道的组装

对局链路的两端都从 `transport/` 的 bootstrap 起手，pipeline 顺序固定为「有序层 → 帧解码 → 业务分发」：

| 端 | 入口 | pipeline（`initChannel`） |
|---|---|---|
| 客户端 | `GameClientBootstrap.bind(listener)`：`NioEventLoopGroup(1)` + `NioDatagramChannel` + `bind(0)` 自动分配端口（`transport/GameClientBootstrap.java:15-21`） | `OrderedGameDatagramHandler` → `GameDatagramDecoder(ServerEnvelopeParser)` → `WarsmashClientParser(listener)`（`transport/GameClientPipeline.java:21-25`） |
| 服务器 | `GameServerBootstrap.bind(port, listener)`：同样 `NioEventLoopGroup(1)` + `NioDatagramChannel`，绑定指定端口（`transport/GameServerBootstrap.java:15-21`） | `OrderedGameDatagramHandler` → `GameDatagramDecoder(ClientEnvelopeParser)` → `WarsmashServerParser(listener)`（`transport/GameServerPipeline.java:21-25`） |

`WarsmashClient` 的构造直接调用 `GameClientBootstrap.bind(this)` 拿到 `Channel`（`core/src/com/etheller/warsmash/networking/WarsmashClient.java:37-44`），`WarsmashServer` 同理（`WarsmashServer.java:38-42`）。两侧的 `startThread()` 因此都是空实现——绑定完成时 EventLoop 已经启动，不再需要额外的接收线程。

**出站**由 writer 承担：`WarsmashClientWriter` / `WarsmashServerWriter` 把一次业务动作构造成一个 envelope 存进 `pendingEnvelope`，`send()` 时包装成 `GameOutboundMessage` 交给通道（`WarsmashClientWriter.java:33-35,99-104`；`WarsmashServerWriter.java:32-34,113-127`）。服务器的无参 `send()` 对 `allKnownAddressesToSend` 逐个地址写出，等价于广播；`send(SocketAddress)` 用于 `acceptJoin` 这类单播回复。

### 帧格式与协议版本

一个 UDP 数据报的载荷是 `8` 字节有序头 + 一条或多条 length-prefixed envelope：

- `OrderedGameDatagramHandler.HEADER_BYTES = 8`，即 `writeInt(MAGIC_MESSAGE)`（`'M'`）+ `writeInt(seqNo)`；`'R'` 为重传请求魔数（`codec/OrderedGameDatagramHandler.java:22-24,50-57`）。
- 其后是 `GameFrameCodecUtil.encode()` 产出的 4 字节长度前缀 + Protobuf envelope 字节（`codec/GameFrameCodecUtil.java:21-27`）；`decodeFrames()` 支持一个数据报内批量解码，坏长度或未知 payload 只丢弃该帧并记录诊断（`codec/GameFrameCodecUtil.java:29-50`）。
- `GameProtocolVersion.CURRENT = 1`（`codec/GameProtocolVersion.java:5`）；两个 writer 的 `set()` 都写入 `protocol_version`，两个 parser 在 `channelRead0()` 开头校验，不匹配则丢弃并记录 `protocol version mismatch`（`WarsmashClientParser.java:38-41`；`WarsmashServerParser.java:41-44`）。

有序层的序号、缺口与重传属于锁步的传输保证，见 [传输层：可靠有序 UDP](lockstep-simulation.md#传输层可靠有序-udp)；字段编号与 envelope 分支见 [网络消息协议](../reference/network-protocol.md)。

## 两套服务器

1. **旧式局域网服务器** — `com.etheller.warsmash.networking.WarsmashServer`，源码在 `shared` 模块，`server:run` 任务启动的就是它；`main()` 里预置两个 `sessionToken` 槽位，读入 `start` 后调用 `startGame()`（`WarsmashServer.java:225-247`）。
2. **uberserver 大厅服务器** — `com.etheller.warsmash.networking.uberserver.GamingNetworkServerMain`，在 `server` 模块，负责大厅、账号与会话。

不要混淆二者：前者管对局回合与指令广播，后者管大厅、建房与登录。大厅协议还负责下发 `host_ip_address` / `host_udp_port` / `your_server_player_slot`，客户端据此进入对局（`../reference/network-protocol.md:120`）。

## 授权与席位映射

`WarsmashServer` 构造时接收 `Map<Long, Integer> sessionTokenToPermittedSlot`（`WarsmashServer.java:29,38-42`），把大厅分配的会话令牌映射到服务器槽位：

- `getPlayerIndex(sourceAddress, sessionToken)`：查表成功则把来源地址登记进 `socketAddressesKnown` 并返回槽位，失败则记录英文诊断并返回 `-1`（`WarsmashServer.java:79-87`）。所有 `issue*Order` 与 `joinGame` 都先过这一步。
- `joinGame()`：校验通过 → 单播 `acceptJoin(playerIndex)` → `joinCount++`，人数达到 `sessionTokenToPermittedSlot.size()` 时 `startGame()`（`WarsmashServer.java:90-103`）。
- 客户端 `acceptJoin()` 记住自己的服务器槽位（`WarsmashClient.java:60-64`）；服务器下发订单时带 `player_index`，客户端再用 `IntIntMap serverSlotToMapSlot` 换成地图玩家索引去取 `CPlayerUnitOrderExecutor`（`WarsmashClient.java:35,46-54`）。

服务器不运行模拟、也不校验指令是否合法，只保证「同一回合的指令集合广播给所有人」，且 `protocol_version` 与 `session_token` 不匹配时拒绝处理。

## 对局同步

多人游戏同步走 `WarsmashServer` 的回合 / 心跳机制。客户端 ini 的 `[GamingNetwork] Server` 指向大厅服务器地址（如 `warsmash.net`）；进入对局后 `WarsmashClient` 用大厅下发的地址与端口构造 writer（`WarsmashClient.java:37-44`）。可靠有序重传、心跳与回合 barrier 仍是锁步业务层语义，见 [帧同步（Lockstep）实现](lockstep-simulation.md)、[线程模型](thread-model.md) 与 [网络消息协议](../reference/network-protocol.md)。

## 大厅独立库

`net.warsmash.uberserver.*` 是与对局链路分开的一层：TCP 通道、登录、建房、频道与地图分片下载都在这里，和 turn 传输不共用 pipeline。

- `GamingNetworkConnectionImpl.start()` 调用 `LobbyClientBootstrap.connect(gateway, notifier)`，用 `NioSocketChannel` 连到 `GamingNetwork.PORT`，并创建 `GamingNetworkClientToServerWriter`（`core/src/com/etheller/warsmash/networking/uberserver/GamingNetworkConnectionImpl.java:39-42`；`LobbyClientBootstrap.java:19-25`）。
- `stop()` 关闭通道并清空 writer；断开通知由 `GamingNetworkConnectionImplAnon201` 订阅，避免对已关闭通道再次 `close()`。
- 界面侧 `BattleNetUI` 使用 `GamingNetworkConnection` 接口，菜单屏幕在装配时传入 `GamingNetworkConnectionImpl(server)`（`WarsmashGdxMenuScreen.java:203`）。

## 依赖

- `shared` 依赖 log4j2、Netty（`netty-codec-base` / `netty-transport`）与 `protobuf-java`，并生成 Protobuf 源码
- `server` 依赖 `shared`，并引入 Gson（`jars/gson-2.10.jar`）与 commons-codec
- `core` 依赖 `shared`

模块依赖全景见 [模块职责](../reference/modules.md)。

## 用户存档格式与迁移

`InRAMUserManager` 把用户列表持久化到工作目录的 `users.db`，现为 Gson 的 JSON 数组（`UserImpl[]`），`transient` 的变更监听器不入库。这是为了消除 XStream 的运行时反射遍历字段与动态代理，避免封闭世界 AOT 构建期的 `CannotResolveClassException` 类风险。

旧版 `users.db` 是 XStream XML（以 `<list>` 开头）。服务器启动时若检测到该格式会抛出英文诊断并拒绝启动，不会静默丢弃用户数据：要么删除旧文件让用户重新注册，要么先用旧版服务器（或 XStream）读出用户列表，再按 `UserImpl` / `UserStats` / `UserRanking` 的字段名转成 JSON 数组写回 `users.db`。转换后首次 `notifyUsersUpdated()` 会用 Gson 覆盖写回，格式即固定为 JSON。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [运行联机服务器](../how-to/run-server.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [架构总览](architecture.md)
