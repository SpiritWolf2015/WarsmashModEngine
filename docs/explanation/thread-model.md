---
title: 线程模型
last_updated: 2026-12-04
status: complete
---

# 线程模型

项目采用**单线程状态 + 网络线程 I/O + `postRunnable` 回投**的 Actor 式模型：所有游戏状态只在渲染线程访问，网络线程只做 I/O 和回调分发，实际状态变更通过 `Gdx.app.postRunnable()` 回投到渲染线程。

## 一、运行时线程清单

| 线程 | 创建位置 | 职责 | 模式 |
|---|---|---|---|
| LWJGL 主循环 | `LwjglApplication.java:133` | 渲染、游戏循环、UI、模拟、JASS、消费 runnable 队列 | 平台线程，全程 |
| UDP 对局接收（客户端） | `WarsmashClient.java:48` | 阻塞 `receive()` → 解析 → 回调 | 平台线程，联网期间 |
| UDP 对局接收（服务端） | `WarsmashServer.java:47` | `Selector` 单线程事件循环 | 平台线程，server 进程 |
| TCP 大厅网络 | `GamingNetworkConnectionImpl.java:55` | `select(100)` 轮询 → listener 回调 | 平台线程，登录期间 |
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

    subgraph NetThreads["网络线程"]
        U["UDP 对局接收 (客户端)"]
        L["TCP 大厅轮询"]
    end

    subgraph ServerProcess["server 进程"]
        S["UDP 单线程事件循环"]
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
    participant NT as 大厅网络线程
    participant Sel as SelectableChannelOpener
    participant L as MenuUI listener
    participant Q as runnables 队列
    participant R as 渲染线程

    loop 每 100ms
        NT->>Sel: select(100)
        Sel-->>NT: selected keys
        NT->>L: KeyAttachment.selected() → listener 回调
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

### 2.7 TCP 写缓冲的跨线程共享

```mermaid
flowchart LR
    subgraph Caller["调用线程 (渲染线程)"]
        W["写入 writeBuffer"]
    end

    subgraph Net["网络线程"]
        F["selected(): flip + channel.write"]
    end

    B[("writeBuffer")]

    W -->|"synchronized writeBufferLock"| B
    B -->|"synchronized writeBufferLock"| F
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

因此 `WarsmashClientWriter` 的共享 `ByteBuffer` 实际上只在渲染线程使用，不需要额外同步。这与锁步机制直接衔接：回合完成上报在渲染线程发出，订单下发通过网络线程回投，见 [帧同步实现](lockstep-simulation.md)。

## 四、各子系统细节

### UDP 对局

- 客户端 `UdpClient` 阻塞 `DatagramChannel.receive()`
- 服务端 `UdpServer` 用 `Selector` 非阻塞单线程处理所有客户端，回合 barrier 也在这个线程推进
- 可靠有序 UDP 层见 [帧同步实现](lockstep-simulation.md#传输层可靠有序-udp)

### TCP 大厅

- `GamingNetworkConnectionImpl` 的线程执行 `selectableChannelOpener.select(100)`
- `SelectableChannelOpener.select()`（`:109-130`）用 `selector.select(timeout)` 阻塞并同步触发 `KeyAttachment.selected()`
- listener 回调在网络线程，因此 `MenuUI` 一律 postRunnable

### TCP 写缓冲

`TCPClientKeyAttachment.java:85` 用 `synchronized(writeBufferLock)` 保护写缓冲——写入来自调用线程，flush 在网络线程的 `selected()` 中，这是真正的跨线程共享点。

### 大厅服务器

`InRAMUserManager.java:63` 用 `synchronized(users)` 保护用户 map。

## 五、同步原语清单

| 原语 | 位置 | 用途 |
|---|---|---|
| `synchronized(runnables)` | `LwjglApplication:299,396` | postRunnable 队列 |
| `synchronized(lifecycleListeners)` | `LwjglApplication:184,195` 等 | 生命周期回调 |
| `synchronized(writeBufferLock)` | `TCPClientKeyAttachment:85,137` | TCP 写缓冲 |
| `synchronized(users)` | `InRAMUserManager:63` | 大厅用户表 |
| `synchronized` | CASC `Storage` / `VirtualFileSystem` | 资源加载 |
| `AtomicInteger` | `CCollisionProjectile` / `CPsuedoProjectile` | 局部计数，非跨线程同步 |

## 六、数据竞争评估

大部分状态被设计成单线程访问：

- `latestCompletedTurn`、`latestLocallyRequestedTurn`、`queuedMessages`、`indexToExecutor` 都通过 postRunnable 在渲染线程读写
- writer 单线程使用
- 服务端状态在单个 UDP 线程

**潜在隐患**：`WarsmashClient.getExecutor(playerIndex)`（`:37-45`）在 `issue*` 回调**开头**执行，即在网络线程访问 `indexToExecutor` HashMap 和 `serverSlotToMapSlot`；而其他访问发生在 postRunnable 的渲染线程执行体中。虽然只有一个 UDP 线程降低了实际冲突概率，但这是跨线程无同步访问可变 HashMap，理论上存在竞争风险，见 2.8 节图示。

## 七、设计评价

**优点**：单线程状态模型简单，避免大量锁；与锁步确定性天然契合；postRunnable 是成熟 UI 线程模式。

**缺点**：每个连接一个平台线程，扩展性有限；网络线程承担解析与回调分发，渲染线程队列可能积压；少量同步点缺乏明确文档；`getExecutor` 的跨线程 HashMap 访问是隐患。

这也解释了 [JDK 25 迁移与虚拟线程评估](../development/jdk25-migration.md) 的结论：唯一适合替换为虚拟线程的是 UDP 客户端那个阻塞接收线程，其余线程要么是单线程事件循环（无收益），要么绝对不能动（渲染主循环）。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [运行联机服务器](../how-to/run-server.md)
- Reference → [网络消息协议](../reference/network-protocol.md)
- Explanation → [帧同步实现](lockstep-simulation.md)
