---
title: 帧同步（Lockstep）实现
last_updated: 2026-12-16
status: complete
---

# 帧同步（Lockstep）实现

本文描述 Warsmash 的多人同步机制：服务器**不运行游戏模拟**，只收集玩家指令并控制节拍；每个客户端独立运行确定性模拟，按相同顺序执行指令。消息字段见 [网络消息协议](../reference/network-protocol.md)，通道分层与 pipeline 见 [网络架构](networking.md)，线程与 `postRunnable` 回投见 [线程模型](thread-model.md)。文中 `文件:行号` 锚对应当前仓库源码。

## 核心参数

| 参数 | 值 | 位置 |
|---|---|---|
| 模拟步长 | `1/20f`（50ms，即 20 tick/s） | `WarsmashConstants.SIMULATION_STEP_TIME`（`core/src/com/etheller/warsmash/util/WarsmashConstants.java:17`） |
| 回合起点偏移 | `4` | `WarsmashServer.MAGIC_DELAY_OFFSET`（`shared/src/com/etheller/warsmash/networking/WarsmashServer.java:26`） |
| 本地回合计数起点 | `0` | `CSimulation.gameTurnTick`（`CSimulation.java:111`） |
| 有序头长度 | `8` | `OrderedGameDatagramHandler.HEADER_BYTES`（`codec/OrderedGameDatagramHandler.java:24`） |
| 对局协议版本 | `1` | `GameProtocolVersion.CURRENT`（`codec/GameProtocolVersion.java:5`） |

`gameTurnTick` 在 `CSimulation.update()` 中递增（`CSimulation.java:544`）。v0.0.3 的 Netty / Protobuf 重构移除了旧的 `OrderedUdpCommuncation`，因此原先 `MAX_STORED_SENT_DATA_SIZE = 10000` 的已发送包缓存上限不再是当前实现的参数，差异见 [传输层：可靠有序 UDP](#传输层可靠有序-udp)。

## 角色与职责

| 组件 | 模块 | 职责 |
|---|---|---|
| `WarsmashServer` | `shared` | 收集指令、控制回合推进、**不运行模拟** |
| `WarsmashClient` | `core` | 接收指令、调度到正确回合、上报完成 |
| `GameTurnManager` | `shared` | 抽象"回合是否可推进"的接口 |
| `War3MapViewer` | `core` | 用固定步长驱动模拟，与 `GameTurnManager` 握手 |
| `WarsmashClientWriter` / `WarsmashServerWriter` | `shared` | 把业务动作构造成 Protobuf envelope 并 `send()` |
| `OrderedGameDatagramHandler` / `OrderedPeerState` | `shared` 的 `codec/` | UDP 上的序号、缺口重传请求与按序交付 |
| `GameClientBootstrap` / `GameServerBootstrap` 与两侧 pipeline | `shared` 的 `transport/` | 绑定 `NioDatagramChannel` 并串起有序层、解码与业务分发 |

`GameTurnManager` 只有三个方法（`GameTurnManager.java:9-13`）：

```java
int getLatestCompletedTurn();
void turnCompleted(int gameTurnTick);
void framesSkipped(float skippedCount);
```

以及两个常量实现（`GameTurnManager.java:15-17`）：

- `LOCAL` — `GameTurnManagerAnon701`，`getLatestCompletedTurn()` 返回 `Integer.MAX_VALUE`（永不等待），`turnCompleted()` 空实现
- `PAUSED` — `GameTurnManagerAnon702`，返回 `Integer.MIN_VALUE`（永不推进），`turnCompleted()` 打印错误

这两个具名顶层类是「符合 JVM 热更规则」拆大类的产物，不再是接口里的匿名内部类。

## 一个回合的完整生命周期

```
客户端 A/B 各自产生本地指令
   │
   ├─ CPlayerUnitOrderListener → WarsmashClientSendingOrderListener
   │    └─ writer 构造 ClientToServerEnvelope 并 send() 到服务器
   │
服务器 WarsmashServerParser 校验 protocol_version，分发 issue*Order
   │    └─ 包装成 Runnable 放入 turnActions 队列
   │
客户端模拟推进一个 tick → turnCompleted(tick)
   │    └─ writer.finishedTurn(tick) / send()，发 FINISHED_TURN(tick)
   │
服务器 finishedTurn：gameTurnTick = clientTick + MAGIC_DELAY_OFFSET(4)
   │    记录到 clientToTurnFinished[address]
   │
   ├─ 所有客户端都完成？ ──否──→ 等待（最慢客户端决定节奏）
   │                    │
   │                   是
   │                    ▼
   │    执行并清空 turnActions（广播本回合所有指令）
   │    startTurn()：广播 FINISHED_TURN(currentTurnTick)，currentTurnTick++
   │
客户端 WarsmashClientParser 校验 protocol_version
   ├─ FINISHED_TURN → postRunnable 置 latestCompletedTurn = tick
   └─ 订单 → currentServerTurnInProgress = latestCompletedTurn + 1，三态调度或入队
   游戏循环 getLatestCompletedTurn() >= simulation.getGameTurnTick() 才允许 simulation.update()
```

注意 `+4` 的换算是**服务器侧**做的：`WarsmashClientWriter.finishedTurn()` 写入的是客户端的 `gameTurnTick`（`WarsmashClientWriter.java:84-87`），`WarsmashServer.finishedTurn()` 才加上 `MAGIC_DELAY_OFFSET`（`WarsmashServer.java:185`）。

## 服务端：barrier 式节拍控制

`WarsmashServer` 的关键状态（`WarsmashServer.java:27-36`）：

```java
private final Set<SocketAddress> socketAddressesKnown = new HashSet<>();
private final Map<Long, Integer> sessionTokenToPermittedSlot;
private final Map<SocketAddress, Integer> clientToTurnFinished = new HashMap<>();
private final List<Runnable> turnActions = new ArrayList<>();
private int currentTurnTick = MAGIC_DELAY_OFFSET;  // 从 4 开始
```

- `startGame()`：置 `gameStarted`，广播 `START_GAME` 并调用 `startTurn()`（`WarsmashServer.java:65-70`）
- `startTurn()`：广播 `FINISHED_TURN(currentTurnTick)`，然后 `currentTurnTick++`（`WarsmashServer.java:72-77`）
- 所有 `issue*Order` 回调都不立即广播，而是把广播动作包装成 `Runnable` 加入 `turnActions`（`WarsmashServer.java:105-181`，例如 `:113`）
- `finishedTurn()`（`WarsmashServer.java:184-208`）：
  1. `gameTurnTick = clientGameTurnTick + MAGIC_DELAY_OFFSET`，未开局则抛 `IllegalStateException`
  2. 写入 `clientToTurnFinished[sourceAddress]`
  3. 遍历 `socketAddressesKnown`，若任一客户端为空或 `< gameTurnTick`，则 `allDone = false`
  4. 全部完成 → 顺序执行 `turnActions` → 清空 → `startTurn()`

**关键点**：服务器不运行模拟、不校验指令合法性、不计算游戏状态。它只保证"同一回合的指令集合被广播给所有人，且所有人都完成后才进入下一回合"；会话令牌与协议版本的校验分别落在 `getPlayerIndex()` 与 parser 上。

`MAGIC_DELAY_OFFSET = 4` 提供 4 个 tick（200ms）的预延迟，让指令在网络上传输，避免指令到达时对应回合已经开始。

### 心跳与掉线感知

`framesSkipped()`（`WarsmashServer.java:211-223`）本身"不关心"跳帧数，只校验 `sessionToken` 在表内；若距上次心跳超过 3000ms，则广播一次 `HEARTBEAT`。这既让客户端知道服务器还活着，也让传输层借心跳包的序号触发丢包重传。服务器没有踢人 / 超时机制，barrier 因此可能被永久卡住，见 [帧同步的活性与卡死风险](lockstep-liveness.md)。

## 客户端：回合对齐与订单调度

`WarsmashClient` 同时实现 `ServerToClientListener` 与 `GameTurnManager`（`WarsmashClient.java:25`），维护两个回合号（`:31-32`）：

| 字段 | 含义 | 更新来源 |
|---|---|---|
| `latestCompletedTurn` | 服务器已确认的最新回合 | 收到 `FINISHED_TURN` |
| `latestLocallyRequestedTurn` | 本地已上报的最新回合 | `turnCompleted()` |

另有 `Channel`、`WarsmashClientWriter`、`Queue<QueuedMessage> queuedMessages`、`IntIntMap serverSlotToMapSlot` 与 `indexToExecutor`（`:28-35,30`）。

### 收到服务器下发的订单

所有 `issue*` 回调遵循同一模板：`getExecutor(playerIndex)` 取到执行器后 `Gdx.app.postRunnable(...)` 投递到渲染线程，由具名顶层 Runnable 做三态调度（以 `issueTargetOrder` 为例，`WarsmashClient.java:66-71` 与 `WarsmashClientAnon1507.java:38-50`）：

```java
int currentServerTurnInProgress = latestCompletedTurn + 1;
if (currentServerTurnInProgress > latestLocallyRequestedTurn) {
    // 指令属于未来回合 → 入队，等 turnCompleted 推进到该回合再执行
    queuedMessages.add(new QueuedMessage(currentServerTurnInProgress) { ... });
}
else if (currentServerTurnInProgress == latestLocallyRequestedTurn) {
    // 正好是当前回合 → 立即执行
    executor.issueTargetOrder(...);
}
else {
    // 落后于本地请求 → "Turn tick system mismatch"
}
```

`QueuedMessage` 现在是独立文件（`core/src/com/etheller/warsmash/networking/QueuedMessage.java:19-31`），抽象基类实现 `Runnable`，唯一字段 `messageTurnTick`；各种订单的入队 / 执行动作用在 `WarsmashClientAnon1301` 等具名类中。

### 本地回合完成

`turnCompleted(tick)`（`WarsmashClient.java:123-138`）：

1. `writer.finishedTurn(tick)` 与 `writer.send()`（一个 `ClientToServerEnvelope`）
2. `latestLocallyRequestedTurn = tick`
3. `while` 队列头 `messageTurnTick == latestLocallyRequestedTurn` 才 `poll().run()`；仍有剩余则打印 `stopped with <队列头> != <本地请求>` 并停住

这个"按 turn 号守卫队列"把渲染节奏与消息执行解耦：队列头不属于当前回合时既不执行、也不推进模拟。

`finishedTurn(tick)`（`WarsmashClient.java:115-120`）只通过 `WarsmashClientAnon901`（`:29`）置 `latestCompletedTurn`，同样切回渲染线程。

### 心跳与跳帧上报

`framesSkipped()`（`WarsmashClient.java:146-149`）把累积跳帧数强转 `int` 后 `writer.framesSkipped()` / `send()` 上报。`heartbeat()`（`:152-159`）在应用层是空操作，中文注释明确说明：服务器发包这一行为本身就会让 UDP 中间层按心跳序号重新请求丢失的包，应用层可忽略。两者都是**包级补偿**，不是应用层追帧。

## 游戏循环：如何等待服务器

`War3MapViewer` 的更新循环（`War3MapViewer.java:1169-1180`）：

```java
while (updateTime >= SIMULATION_STEP_TIME) {
    if (gameTurnManager.getLatestCompletedTurn() >= simulation.getGameTurnTick()) {
        updateTime -= SIMULATION_STEP_TIME;
        simulation.update();                              // gameTurnTick++
        gameTurnManager.turnCompleted(simulation.getGameTurnTick());
    }
    else {
        if (updateTime > SIMULATION_STEP_TIME * 3) {
            gameTurnManager.framesSkipped(updateTime / SIMULATION_STEP_TIME);
            updateTime = 0;                               // 落后太多，丢弃累积时间
        }
        break;                                            // 阻塞，等待服务器
    }
}
```

要点：

- **没有客户端预测**：`getLatestCompletedTurn()` 未追上 `gameTurnTick` 时直接 `break`，模拟不推进。
- **没有回滚**：因为从不提前推进，也就不存在预测失败后的状态回滚。
- `updateTime` 累积真实帧时间；落后超过 3 个步长时上报 `framesSkipped` 并清零，避免无限堆积导致"死亡螺旋"。
- 每完成一次 `simulation.update()` 就立刻 `turnCompleted()` 上报，形成闭环。

## 本地模式如何模拟同样的延迟

单机游戏不能"等待服务器"，但仍需保持与联机一致的行为。装配点在 `MenuUIUpdatePart1.java:62`：用 `CPlayerUnitOrderListenerDelaying` 包裹真正的 `CPlayerUnitOrderExecutor`，再 `setGameTurnManager(new MenuUIGameTurnManager(...))`。`MenuUI` 的 `turnManager` 初值是 `GameTurnManager.PAUSED`（`MenuUI.java:396-399`）。

`MenuUIGameTurnManager`（`core/src/com/etheller/warsmash/viewer5/handlers/w3x/ui/MenuUIGameTurnManager.java:116-139`）：

- `getLatestCompletedTurn()` 返回 `Integer.MAX_VALUE`（不阻塞）
- `turnCompleted()` 调用 `delayingListener.publishDelayedActions()`
- `framesSkipped()` 空实现

`CPlayerUnitOrderListenerDelaying` 把每个订单包装成 `Runnable` 缓存，`publishDelayedActions()` 在回合完成时统一执行并清空。这样单机下指令也是"下一回合生效"，与联机体验一致。不要把这条单机即时放行路径当作联机 turn 语义。

联网模式则在 `MenuUI` 中装配 `WarsmashClient` + `WarsmashClientSendingOrderListener`，订单直接写进网络 writer。

## 传输层：可靠有序 UDP

当前实现是 `OrderedGameDatagramHandler`（`shared/src/com/etheller/warsmash/networking/codec/OrderedGameDatagramHandler.java`），位于两侧 pipeline 的最前端（`networking.md` 的「对局通道的组装」）：

- 每个出站包写 `8` 字节有序头：`writeInt(MAGIC_MESSAGE)`（`'M'`）+ `writeInt(seqNo)`，其后是 `GameFrameCodecUtil.encode()` 的 4 字节 length 前缀 + Protobuf envelope；发送序号与已发送帧按对端缓存在 `OrderedPeerState`（`:39-64`，`codec/OrderedPeerState.java:9-14`）。
- `OrderedPeerState` 四个字段：`nextSequenceNumber`、`expectedSequenceNumber`、`sentFrames`、`pendingFrames`；按 `SocketAddress` 分对端维护（`OrderedGameDatagramHandler.java:28-37`）。
- 入站 `channelRead()`（`:67-123`）：
  - `magic == 'R'`（重传请求）→ 从 `sentFrames` 取对应序号的原包重发
  - `magic != 'M'` → 记录诊断并丢弃
  - `seqNo == expectedSequenceNumber` → 交给上层，并循环取出 `pendingFrames` 中连续序号的包依次交付
  - `seqNo > expectedSequenceNumber` → 暂存到 `pendingFrames`，并 `requestReplay(expectedSequenceNumber)`
  - `seqNo < expectedSequenceNumber` → 重复包，丢弃
- `requestReplay()` 只请求**当前期望的一个序号**（`:131-137`），收到按序包后若仍有缺口会再次触发；`sentFrames` 没有淘汰上限，也没有缓存缺失时的 `cantReplay()` 回调。

这层保证应用看到的指令流是有序、不丢的，锁步逻辑因此只需关心回合号。协议版本校验在 `WarsmashClientParser` / `WarsmashServerParser`，字段编号见 [网络消息协议](../reference/network-protocol.md)。

**与旧实现的差异**：v0.0.3 之前由 `shared/src/net/warsmash/networking/udp/OrderedUdpCommuncation.java` 承担同样语义（`'M'` / `'R'` 魔数、`putInt(MESSAGE) + putInt(seqNo)` 8 字节有序头、`requestReplay` / 重放、`MAX_STORED_SENT_DATA_SIZE = 10000` 的缓存淘汰与 `cantReplay()`），writer 则是手写 `ByteBuffer`(BIG_ENDIAN) + `ClientToServerProtocol` 二进制。这些文件与符号在当前源码已不存在，取而代之的是 Protobuf envelope + Netty pipeline；`CURRENT = 1`、`HEADER_BYTES = 8`、`OrderedPeerState` 是重构后才有的符号。

## 设计权衡

| 选择 | 收益 | 代价 |
|---|---|---|
| 服务器不跑模拟 | 服务器轻量，无状态一致性问题 | 无法做权威校验、反作弊 |
| barrier 推进 | 实现简单，天然确定性 | 节奏被最慢客户端拖慢，且无超时 / 踢人 |
| 无预测/无回滚 | 逻辑简单，无状态分歧 | 网络延迟直接表现为输入延迟 |
| 4 tick 预延迟 | 给指令传输留窗口 | 基础延迟增加 200ms |
| UDP + 序号重传 | 避免 TCP 队头阻塞 | 需自己维护序号与缓存 |
| 按 turn 号守卫队列 | 渲染节奏与消息执行解耦 | 队列头不匹配时整体停住 |
| Protobuf + 版本握手 | 字段演进可管控、拒绝新旧端静默错乱 | 字节格式 BREAKING，客户端与服务器必须同版本 |
| 指令而非状态同步 | 带宽占用低 | 模拟必须严格确定性，否则会 desync |

## 确定性前提

该方案的正确性依赖各客户端对相同指令序列产生相同状态。代码中与确定性相关的设施包括：

- 固定 `SIMULATION_STEP_TIME` 步长驱动
- `HandleIdAllocator` 管理 handle id（指令中以 `unit_handle_id` / `ability_handle_id` / `target_handle_id` 引用对象）
- 订单通过 `CPlayerUnitOrderExecutor` 统一应用，随机数走 `simulation.getSeededRandom()`

一旦模拟中出现非确定性（例如依赖本地随机源、浮点差异、未同步的定时器），就可能出现 desync。当前源码**没有逐帧状态哈希 / desync 检测、游戏状态快照、应用层断线追帧或 P2P**：容易混淆的三处是 `map_checksum`（大厅建房与地图下载的地图校验和，不是模拟状态哈希）、`LobbyStateView.getSnapshot()`（大厅状态视图，不是游戏状态快照）与心跳序号触发的重传（包级补偿，不是应用层追帧）。风险与平台矩阵见 [确定性与跨平台一致性](determinism-and-platforms.md)，barrier 卡死风险见 [帧同步的活性与卡死风险](lockstep-liveness.md)。

## 代码索引

| 主题 | 文件 |
|---|---|
| 服务器节拍 | `shared/src/com/etheller/warsmash/networking/WarsmashServer.java` |
| 客户端调度 | `core/src/com/etheller/warsmash/networking/WarsmashClient.java` |
| 队列元素 / 订单三态 Runnable | `core/src/com/etheller/warsmash/networking/QueuedMessage.java`、`WarsmashClientAnon1301` / `Anon1501` 系列 |
| 回合接口 | `shared/src/com/etheller/warsmash/networking/GameTurnManager.java`（`Anon701` = LOCAL / `Anon702` = PAUSED） |
| 出站 writer | `shared/src/com/etheller/warsmash/networking/WarsmashClientWriter.java`、`WarsmashServerWriter.java` |
| 协议分发与版本校验 | `WarsmashClientParser.java`、`WarsmashServerParser.java` |
| 有序层 / 帧编解码 | `shared/src/com/etheller/warsmash/networking/codec/OrderedGameDatagramHandler.java`、`OrderedPeerState.java`、`GameFrameCodecUtil.java`、`GameProtocolVersion.java` |
| 通道绑定与 pipeline | `shared/src/com/etheller/warsmash/networking/transport/GameClientBootstrap.java`、`GameServerBootstrap.java`、两侧 `*Pipeline.java` |
| 消息定义 | `shared/proto/game_protocol.proto` |
| 游戏循环握手 | `core/src/com/etheller/warsmash/viewer5/handlers/w3x/War3MapViewer.java:1169` |
| 本地延迟订单 | `core/src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/players/CPlayerUnitOrderListenerDelaying.java` |
| 单机 turn 放行 | `core/src/com/etheller/warsmash/viewer5/handlers/w3x/ui/MenuUIGameTurnManager.java` |
| 联网订单发送 | `core/src/com/etheller/warsmash/networking/WarsmashClientSendingOrderListener.java` |
| 单机/联网装配 | `core/src/com/etheller/warsmash/viewer5/handlers/w3x/ui/MenuUIUpdatePart1.java:62` |

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [运行联机服务器](../how-to/run-server.md)
- Reference → [网络消息协议](../reference/network-protocol.md)
- Explanation → [网络架构](networking.md)
