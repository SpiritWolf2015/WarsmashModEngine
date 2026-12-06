---
title: 自研网络栈与 Netty 的对比
last_updated: 2026-12-06
status: complete
---

# 自研网络栈与 Netty 的对比

> v0.0.3 起项目已从自研通道迁移到 Netty + Protobuf。本文记录迁移前后的构成、取舍与保留的锁步语义，事实均来自源码核对；早期"为什么自研"只是基于源码特征的推断，不是作者原话。

## 迁移后的网络栈构成

`shared` 模块以 `api` 暴露 Netty（`netty-codec-base` / `netty-transport`，4.2 线最新 Final）与 `protobuf-java`（最新稳定版），`core` / `server` 直接复用：

| 层 | 实现 | 位置 |
|---|---|---|
| 对局 UDP | `NioDatagramChannel` + `NioEventLoopGroup`，一个 Channel 一个 EventLoop 线程 | `GameClientBootstrap` / `GameServerBootstrap` |
| 大厅 TCP | `NioServerSocketChannel` / `NioSocketChannel` + `LengthFieldBasedFrameDecoder` | `LobbyServerBootstrap` / `LobbyClientBootstrap` |
| 编解码 | Protobuf envelope + length-prefixed framing、`GameFrameEncoder` / `LobbyFrameDecoder` | `com.etheller.warsmash.networking.codec` |
| 可靠有序 | 自研有序层 handler：序号、缺口重传请求、缓存按序交付 | `OrderedGameDatagramHandler` / `OrderedPeerState` |
| 消息定义 | `.proto` 单一来源，protoc 生成源码带生成器头、排除在 Java 门禁之外 | `shared/proto/` |
| 协议分发 | 具名顶层 handler 按 `oneof` 分支回调 listener | `WarsmashClientParser` / `WarsmashServerParser` / `LobbyClientHandler` / `LobbyServerHandler` |

核心机制仍是 20Hz 确定性锁步：服务器不跑模拟，只做回合 barrier；可靠有序 UDP 保证指令顺序。详见 [帧同步实现](lockstep-simulation.md) 与 [线程模型](thread-model.md)。

## 与迁移前自研栈的区别

| 维度 | 迁移前 | 迁移后 |
|---|---|---|
| 传输抽象 | 直接使用 JDK `DatagramChannel`/`Selector`，零封装 | `Channel` 统一抽象（`NioDatagramChannel`/`NioSocketChannel`） |
| 线程模型 | 自己 `new Thread` / 自己写 `select()` 循环 | `EventLoopGroup` + 单 Channel 单线程顺序执行 |
| 编解码 | 手写 `ByteBuffer`，固定 1024 字节缓冲，BIG_ENDIAN | `ChannelPipeline` + Protobuf codec + length 前缀 |
| 协议定义 | 4 个 Protocol 常量类 + 文档表格 | `.proto` 单一来源 + `check_proto.py` 基线门禁 |
| 可靠性 | `OrderedUdpCommuncation`（序号 + 重传请求） | 同名语义迁入 `OrderedGameDatagramHandler`，仍由业务层负责 |
| 连接管理 | `SocketAddress` + `sessionToken` 手工映射 | Channel 生命周期 + `channelInactive` 触发 `disconnected()` |
| 依赖 | `shared` 无外部依赖 | Netty(Apache-2.0)、Protobuf(BSD-3-Clause)，与 AGPL-3.0 兼容 |

最关键的**不变项**：`GameTurnManager`、`WarsmashClient` 的回合三态调度、`WarsmashServer` 的 barrier、`MAGIC_DELAY_OFFSET=4`、3 秒心跳、`framesSkipped()` 联系机制、序号重传语义都照写——这些是锁步业务逻辑，不是传输框架职责。Netty 只替换最底层的 Channel 封装与编解码骨架。

## 迁移的取舍

### 收益

- **消息契约可执行**：字段编号、类型与语义由 `.proto` 定义，`check_proto.py` 的基线比对能阻断复用编号或改义字段；前后兼容由测试覆盖。
- **统一线程边界**：EventLoop 只做 I/O 与解码，状态变更仍通过 `Gdx.app.postRunnable()` 回投渲染线程，`postRunnable` 分布与迁移前一致（42 处 / 6 个文件）。
- **连接生命周期与粘包拆包**：由 Netty pipeline 处理，不再手工维护 `SelectableChannelOpener` 与 buffer position/limit 保存恢复。
- **依赖最小化**：只引入 `netty-codec-base` 与 `netty-transport` 两个直接依赖（传递 5 个模块），不使用 `netty-all` 聚合。

### 代价与保留风险

- **协议 BREAKING**：字节格式与旧版本不互通，`protocol_version` 握手不匹配会拒绝连接，客户端与服务器必须同版本部署。
- **依赖与许可**：AGPL 项目新增 Apache-2.0 / BSD-3-Clause 依赖需随发布产物保留许可声明，见 [开源许可与 Fork 限制](../development/licensing.md)。
- **可靠性仍需自研**：Netty 的 UDP 只提供 `DatagramPacket`，序号、重传请求与按序交付仍是本项目 handler 的职责。
- **仍有未覆盖能力**：TLS、公网认证加固、可观测性、状态哈希与 desync 自检测尚未实现，见 [帧同步实现](lockstep-simulation.md#确定性前提) 与 [帧同步的活性与卡死风险](lockstep-liveness.md)。
- **生成源码**：protoc 产物不入库、带生成器头，按仓库约定排除在 Java 热更形态与规模门禁之外。

## 什么时候需要进一步改造

如果项目要走向公网大规模部署——需要 TLS、多房间高并发、连接数上限、断线重连、流量整形、可观测性——可以基于现有 pipeline 继续加 handler；Phase 1 的 FRAMEINFO checksum 与回合号也直接承载在 v0.0.3 的 Protobuf 消息之上，见 [参考 RTS 项目的帧同步实现](reference-rts-sync.md)。

## 代码索引

| 主题 | 位置 |
|---|---|
| 对局 bootstrap / pipeline | `shared/src/com/etheller/warsmash/networking/transport/` |
| 编解码与有序层 | `shared/src/com/etheller/warsmash/networking/codec/` |
| 消息定义 | `shared/proto/` |
| 对局协议业务层 | `shared/src/com/etheller/warsmash/networking/` |
| 大厅协议 | `shared/src/net/warsmash/uberserver/`、`server/src/com/etheller/warsmash/networking/uberserver/` |

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [运行联机服务器](../how-to/run-server.md)
- Reference → [网络消息协议](../reference/network-protocol.md)
- Explanation → [帧同步实现](lockstep-simulation.md)
