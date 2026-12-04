---
title: 自研网络栈与 Netty 的对比
last_updated: 2026-12-04
status: complete
---

# 自研网络栈与 Netty 的对比

> 说明：项目中**没有**关于"为什么不用 Netty"的设计文档或 ADR。下文的"为什么自研"是基于源码特征与项目性质的**推断**，不是作者原话；其余事实均来自源码核对。

## 项目网络栈实际构成

已确认所有 `build.gradle` **无任何 Netty 依赖**。网络能力全部在 `shared` 模块自研：

| 层 | 实现 | 规模 |
|---|---|---|
| UDP 传输 | `UdpClient`（阻塞 `DatagramChannel` + 专用线程）/ `UdpServer`（非阻塞 + `Selector`） | 51 / 93 行 |
| 可靠有序 | `OrderedUdpCommuncation`（序号 + 重传请求） | 108 行 |
| 对局协议 | `WarsmashClient/ServerWriter` + `Parser` + 4 个 Protocol 常量类 | 约 800 行 |
| TCP 大厅 | `SelectableChannelOpener` + `ChannelOpener`/`KeyAttachment`/`TCPParser` | 核心约 170 行 |
| 大厅协议 | `uberserver` 包（复刻 War3 网关协议，字段固定） | 数十个类 |

核心机制是 20Hz 确定性锁步：服务器不跑模拟，只做回合 barrier；可靠 UDP 保证指令顺序。详见 [帧同步实现](lockstep-simulation.md)。

## 与 Netty 的核心区别

| 维度 | 本项目 | Netty |
|---|---|---|
| 传输抽象 | 直接使用 JDK `DatagramChannel`/`Selector`，零封装 | `Channel` 统一抽象（`NioDatagramChannel`/`NioSocketChannel`） |
| 线程模型 | 自己 `new Thread` / 自己写 `select()` 循环 | `EventLoopGroup` + 单 Channel 单线程顺序执行 |
| 编解码 | 手写 `ByteBuffer`，固定 1024 字节缓冲，BIG_ENDIAN | `ChannelPipeline` + `ByteToMessageDecoder` / `MessageToByteEncoder` |
| 可靠性 | 自己实现序号、缺失重传、心跳探测 | TCP 自带；UDP 仍需自己实现（Netty 只提供 `DatagramPacket`） |
| 连接管理 | 用 `SocketAddress` + `sessionToken` 手工映射 | Channel 生命周期、断连检测开箱即用 |
| 生态能力 | 无 TLS、无背压、无 HTTP/2、无指标 | 全部具备 |

最关键的**不变项**：即使换成 Netty，`GameTurnManager`、`WarsmashClient` 的回合三态调度、`WarsmashServer` 的 barrier、`OrderedUdpCommuncation` 的重传语义**都得照写**——这些是锁步业务逻辑，不是传输框架职责。Netty 只能替换掉最底层的几十行 Channel 封装。

## 自研的优缺点

### 优点

- **依赖为零**：`shared` 模块无任何外部依赖，可被 `core` / `server` 直接复用，不受第三方库版本与许可证影响（项目本身是 AGPL，且大量代码转写自开源项目，对依赖敏感）。
- **行为完全可控**：`MAGIC_DELAY_OFFSET=4`、3 秒心跳、落后超 3 步丢弃累积时间——这些锁步时序要求需要精确控制收发时机，自建循环没有框架调度黑盒。
- **协议极简且固定**：uberserver 是复刻 War3 网关的固定字段协议，手写 ByteBuffer 比配置一整套 encoder/decoder pipeline 更直接。
- **代码量其实不大**：整个自定义网络栈核心约几百行，替换成 Netty 未必减少总代码量，反而增加概念负担。
- **符合项目整体风格**：从 `DataTable`、虚拟文件系统、ANTLR 解析器到渲染引擎，项目一贯偏好自包含实现。

### 缺点

- **重复造轮子**：`SelectableChannelOpener` 本质就是 Netty `EventLoop` 的简化版，成熟度和边界处理差很多。
- **阻塞式客户端线程**：`UdpClient` 用 `configureBlocking(true)` + 专用线程，每个客户端一个线程，扩展性差。
- **无背压、无流量控制**：固定 1024 字节缓冲；`WarsmashServerWriter.send()` 广播时需手工保存/恢复 buffer 的 position/limit。
- **错误处理粗糙**：`cantReplay()` 直接抛 `IllegalStateException`，socket 异常只 `printStackTrace`。
- **无 TLS、无认证加固**：仅靠 `sessionToken` 明文校验（`WarsmashServer.main()` 中甚至硬编码了 `1337001L` 这类 token）。
- **无校验和 / 状态哈希**：锁步 desync 后无法自检测，见 [帧同步实现](lockstep-simulation.md#确定性前提)。

## 为什么自研（推断）

1. **需求与 Netty 的强项错配**。Netty 的核心价值在 TCP 连接管理、粘包拆包、Pipeline 编排；本项目的核心需求是"回合对齐 + 可靠有序 UDP + 确定性指令序列"，这部分 Netty 不提供，必须自己写。
2. **规模不值得**。20 tick/s、每 tick 只有指令消息、同时在线人数极少（`MaxPlayers` 为 16/28），自研几百行就够，引入重量级框架收益有限。
3. **历史路径依赖**。`shared` 包使用 `net.warsmash.*` 独立命名空间，风格与作者早期 ReteraModelStudio 体系一致，很可能是较早项目逐步演化而来，没有重构动力。
4. **传输层与业务逻辑耦合紧**。心跳、跳帧上报、回合推进相互牵连（服务器 `framesSkipped()` 借心跳维持联系），放在同一套自研代码里比拆成框架 Handler 更易调试。
5. **避免许可证与依赖链风险**。AGPL 项目引入新依赖需考虑兼容性；项目已有 `jars/` 本地依赖的先例，说明作者对新增依赖谨慎。

## 什么时候该改用 Netty

如果项目要走向公网大规模部署——需要 TLS、多房间高并发、连接数上限、断线重连、流量整形、可观测性——Netty 的优势会压倒自研成本。但对当前"局域网/小房间复刻 War3 对局"的定位，自研是**务实而非技术最优**的选择：它精确满足需求，代价是放弃了成熟框架在异常处理和运维能力上的保障。

## 代码索引

| 主题 | 文件 |
|---|---|
| UDP 客户端 | `shared/src/net/warsmash/networking/udp/UdpClient.java` |
| UDP 服务端 | `shared/src/net/warsmash/networking/udp/UdpServer.java` |
| 可靠有序层 | `shared/src/net/warsmash/networking/udp/OrderedUdpCommuncation.java` |
| NIO 通道封装 | `shared/src/net/warsmash/nio/channels/SelectableChannelOpener.java` |
| 对局协议 | `shared/src/com/etheller/warsmash/networking/` |
| 大厅协议 | `shared/src/net/warsmash/uberserver/` |

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [运行联机服务器](../how-to/run-server.md)
- Reference → [网络消息协议](../reference/network-protocol.md)
- Explanation → [帧同步实现](lockstep-simulation.md)
