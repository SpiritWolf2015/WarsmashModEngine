---
title: 线程模型
last_updated: 2026-12-06
status: complete
---

# 线程模型

项目采用**单线程状态 + Netty EventLoop I/O + `postRunnable` 回投**的 Actor 式模型：所有游戏状态只在渲染线程访问，EventLoop 线程只做 I/O、Protobuf 编解码与回调分发，实际状态变更通过 `Gdx.app.postRunnable()` 回投到渲染线程。v0.0.3 起自研的 `new Thread` / `select()` 循环被 `NioEventLoopGroup` 取代，但 `postRunnable` 的分布与迁移前一致（42 处 / 6 个文件）。

## 一、运行时线程清单

| 线程 | 创建位置 | 职责 | 模式 |
|---|---|---|---|
| LWJGL 主循环 | `LwjglApplication.java:133` | 渲染、游戏循环、UI、模拟、JASS、消费 runnable 队列 | 平台线程，全程 |
| UDP 对局（客户端） | `GameClientBootstrap` / `NioEventLoopGroup` | `NioDatagramChannel` 上跑有序层 handler、Protobuf 解码与回调分发 | EventLoop 线程，联网期间 |
| UDP 对局（服务端） | `GameServerBootstrap` / `NioEventLoopGroup` | 有序层交付、envelope 分发、回合 barrier 推进 | EventLoop 线程，server 进程 |
| TCP 大厅网络 | `LobbyClientPipeline` / `LobbyServerPipeline` | `LengthFieldBasedFrameDecoder` + Protobuf codec + listener 回调 | EventLoop 线程，登录期间 |
| AWT EDT | 编辑器独立程序 | Swing UI | 独立进程 |

测试 main 中的线程不计入运行时。

## 二、交互流程图

### 2.1 线程全景

```mermaid
flowchart LR
    subgraph RenderThread["渲染线程 (LWJGL 主循环)"]
        R["游戏循环 / 模拟 / JASS / UI"]
        Q["runnables 队列"]
    end

    subgraph NetThreads["Netty EventLoop 线程"]
        U["UDP 对局 (客户端): 有序层 + codec"]
        L["TCP 大厅: framing + codec"]
    end

    subgraph ServerProcess["server 进程"]
        S["UDP EventLoop: 有序层 + barrier"]
    end

    H["uberserver 大厅服务器"]

    U -->|"postRunnable"| Q
    L -->|"postRunnable"| Q
    Q -->|"executeRunnables"| R
    R -->|"writer.send 直接调用"| U
    U <-->|"UDP 对局协议"| S
    L <-->|"TCP 大厅协议"| H
```

### 2.2 `postRunnable` 回投机制

```mermaid
sequenceDiagram
    participant N as 网络线程
    participant Q as runnables 队列
    participant R as 渲染线程

    N->>Q: postRunnable(runnable)<br/>synchronized 入队
    N->>R: requestRendering()
    Note over R: 下一帧 mainLoop
    R->>Q: executeRunnables()<br/>synchronized 搬迁到 executedRunnables
    Q-->>R: runnable 列表
    R->>R: 逐个 run()
```

### 2.3 对局指令下发全流程

```mermaid
sequenceDiagram
    participant UI as 渲染线程 (UI)
    participant W as WarsmashClientWriter
    participant S as WarsmashServer (UDP线程)
    participant NW as 客户端 UDP 网络线程
    participant RT as 渲染线程 (模拟)

    UI->>W: 本地订单 → writer.send()
    W->>S: UDP 订单消息 (ClientToServerProtocol)
    S->>S: 包装成 Runnable 放入 turnActions
    S->>S: 等待所有客户端 finishedTurn (barrier)
    S->>NW: 广播订单 (ServerToClientProtocol)
    NW->>RT: postRunnable(issue*Order)
    RT->>RT: 按回合号立即执行或入队
```

### 2.4 回合完成上报

```mermaid
sequenceDiagram
    participant V as War3MapViewer (渲染线程)
    participant C as WarsmashClient
    participant S as WarsmashServer
    participant O as 其他客户端

    V->>V: simulation.update() → gameTurnTick++
    V->>C: turnCompleted(tick)
    C->>S: FINISHED_TURN(tick + MAGIC_DELAY_OFFSET)
    S->>S: 记录 clientToTurnFinished[address]
    alt 所有客户端已完成
        S->>O: 执行 turnActions 广播
        S->>C: FINISHED_TURN(currentTurnTick)
        S->>S: currentTurnTick++
    else 有客户端未完成
        S->>S: 等待 (barrier)
    end
```

### 2.5 TCP 大厅事件分发

```mermaid
sequenceDiagram
    participant NT as 大厅 EventLoop
    participant P as LobbyClientPipeline
    participant L as MenuUI listener
    participant Q as runnables 队列
    participant R as 渲染线程

    loop 每次入站消息
        NT->>P: LengthFieldBasedFrameDecoder → LobbyFrameDecoder
        P-->>NT: LobbyServerToClientEnvelope
        NT->>L: LobbyClientHandler 分发回调
        L->>Q: Gdx.app.postRunnable()
        Q-->>R: 下一帧 executeRunnables()
        R->>R: 更新 UI / 菜单状态
    end
```

### 2.6 客户端订单三态调度

```mermaid
flowchart TD
    A["收到服务器订单 (网络线程)"] --> B["current = latestCompletedTurn + 1"]
    B --> C{"current 与 latestLocallyRequestedTurn 比较"}
    C -->|"current > requested"| D["加入 queuedMessages<br/>等待对应回合"]
    C -->|"current = requested"| E["postRunnable<br/>渲染线程立即执行"]
    C -->|"current < requested"| F["打印 Turn tick system mismatch"]
    D --> G["turnCompleted 推进回合"]
    G --> H{"队头 messageTurnTick == requested?"}
    H -->|"是"| I["执行并出队"]
    H -->|"否"| J["停止, 等待下一回合"]
```

### 2.7 出站 codec pipeline

```mermaid
flowchart LR
    subgraph Caller["调用线程 (渲染线程)"]
        W["构造不可变 Protobuf envelope"]
    end

    subgraph Net["EventLoop 线程"]
        F["GameFrameEncoder: length 前缀 + 字节"]
        G["channel.writeAndFlush"]
    end

    W -->|"writeAndFlush(envelope)"| F
    F --> G
```

### 2.8 数据竞争风险点

```mermaid
sequenceDiagram
    participant NT as UDP 网络线程
    participant E as indexToExecutor (HashMap)
    participant RT as 渲染线程

    NT->>E: getExecutor(): 读/写 HashMap
    NT->>RT: postRunnable(订单执行)
    RT->>E: 读 indexToExecutor
    Note over E,RT: 跨线程无同步访问<br/>理论竞争风险
```

## 三、核心机制：`postRunnable` 回投

实现位于 `LwjglApplication.java`：

- `postRunnable()`（`:395-400`）把 Runnable 放入 `runnables` 队列，`synchronized` 保护，并 `requestRendering()`
- 渲染线程在 `executeRunnables()`（`:298-313`）中把队列搬到 `executedRunnables` 并逐个执行

这是典型的事件循环 / Actor 模型。使用规模：

- `WarsmashClient` 的 9 个 `ServerToClientListener` 回调**全部**用 postRunnable
- `MenuUI` 的大厅回调（`disconnected`、`loginOk`、`loginFailed` 等数十个）**全部**用 postRunnable

因此 writer 构造 Protobuf envelope 后由 EventLoop 写出，不再有跨线程共享的 `ByteBuffer` 写缓冲。这与锁步机制直接衔接：回合完成上报在渲染线程发出，订单下发通过 EventLoop 回投，见 [帧同步实现](lockstep-simulation.md)。

## 四、各子系统细节

### UDP 对局

- 客户端与服务端都由 `NioDatagramChannel` + `NioEventLoopGroup` 驱动，不再 `new Thread` 或自写 `select()` 循环
- `OrderedGameDatagramHandler` 负责序号、缺口重传请求与按序交付；`GameDatagramDecoder` 解析 length-prefixed envelope；`WarsmashClientParser` / `WarsmashServerParser` 分发到 listener
- 服务端回合 barrier 仍在同一 EventLoop 线程推进，可靠有序 UDP 层语义见 [帧同步实现](lockstep-simulation.md#传输层可靠有序-udp)

### TCP 大厅

- 客户端 `LobbyClientPipeline` 与服务端 `LobbyServerPipeline` 装配 `LengthFieldBasedFrameDecoder`、`LobbyFrameDecoder`、分发 handler 与 `GameFrameEncoder`
- `channelInactive` 触发 `disconnected()`，大厅 listener 回调在 EventLoop 线程，因此 `MenuUI` 一律 postRunnable
- 不再有 `SelectableChannelOpener` / `KeyAttachment` / 手写 `writeBufferLock`

### 出站编码

出站由 codec pipeline 完成：对局走 `OrderedGameDatagramHandler` 加序号头并封装 `DatagramPacket`，大厅走 `GameFrameEncoder` 写 4 字节 length 前缀 + Protobuf 字节。writer 只在调用线程构造不可变的 envelope 对象。

### 大厅服务器

`InRAMUserManager.java:63` 用 `synchronized(users)` 保护用户 map。

## 五、同步原语清单

| 原语 | 位置 | 用途 |
|---|---|---|
| `synchronized(runnables)` | `LwjglApplication:299,396` | postRunnable 队列 |
| `synchronized(lifecycleListeners)` | `LwjglApplication:184,195` 等 | 生命周期回调 |
| `synchronized(users)` | `InRAMUserManager:63` | 大厅用户表 |
| `synchronized` | CASC `Storage` / `VirtualFileSystem` | 资源加载 |
| `AtomicInteger` | `CCollisionProjectile` / `CPsuedoProjectile` | 局部计数，非跨线程同步 |

## 六、数据竞争评估

大部分状态被设计成单线程访问：

- `latestCompletedTurn`、`latestLocallyRequestedTurn`、`queuedMessages`、`indexToExecutor` 都通过 postRunnable 在渲染线程读写
- writer 单线程使用
- 服务端状态在单个 EventLoop 线程

**潜在隐患**：`WarsmashClient.getExecutor(playerIndex)` 在 `issue*` 回调**开头**执行，即在 EventLoop 线程访问 `indexToExecutor` HashMap 和 `serverSlotToMapSlot`；而其他访问发生在 postRunnable 的渲染线程执行体中。虽然只有一个 EventLoop 线程降低了实际冲突概率，但这是跨线程无同步访问可变 HashMap，理论上存在竞争风险，见 2.8 节图示。

## 七、设计评价

**优点**：单线程状态模型简单，避免大量锁；与锁步确定性天然契合；postRunnable 是成熟 UI 线程模式。

**缺点**：EventLoop 线程仍承担解码与回调分发，渲染线程队列可能积压；`getExecutor` 的跨线程 HashMap 访问是隐患；协议版本与消息契约需额外维护 `.proto` 与基线。

Netty 是异步非阻塞 EventLoop，迁移后"每连接阻塞线程"消失，[JDK 25 迁移与虚拟线程评估](../development/jdk25-migration.md) 中唯一适合虚拟线程的 UDP 接收线程也不复存在，虚拟线程无适用场景。渲染主循环仍绝对不能动。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [运行联机服务器](../how-to/run-server.md)
- Reference → [网络消息协议](../reference/network-protocol.md)
- Explanation → [帧同步实现](lockstep-simulation.md)
