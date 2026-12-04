---
title: 帧同步（Lockstep）实现
last_updated: 2026-12-04
status: complete
---

# 帧同步（Lockstep）实现

本文描述 Warsmash 的多人同步机制：服务器**不运行游戏模拟**，只收集玩家指令并控制节拍；每个客户端独立运行确定性模拟，按相同顺序执行指令。消息协议见 [网络消息协议](../reference/network-protocol.md)。

## 核心参数

| 参数 | 值 | 位置 |
|---|---|---|
| 模拟步长 | `1/20f`（50ms，即 20 tick/s） | `WarsmashConstants.SIMULATION_STEP_TIME` |
| 回合起点偏移 | `4` | `WarsmashServer.MAGIC_DELAY_OFFSET` |
| 本地回合计数起点 | `0` | `CSimulation.gameTurnTick` |
| 已发送包缓存上限 | `10000` | `OrderedUdpCommuncation.MAX_STORED_SENT_DATA_SIZE` |

`gameTurnTick` 在 `CSimulation.update()` 中递增（`CSimulation.java:543`）。

## 角色与职责

| 组件 | 模块 | 职责 |
|---|---|---|
| `WarsmashServer` | `shared` | 收集指令、控制回合推进、**不运行模拟** |
| `WarsmashClient` | `core` | 接收指令、调度到正确回合、上报完成 |
| `GameTurnManager` | `shared` | 抽象"回合是否可推进"的接口 |
| `War3MapViewer` | `core` | 用固定步长驱动模拟，与 `GameTurnManager` 握手 |
| `OrderedUdpCommuncation` | `shared` | UDP 上的可靠有序传输（序号 + 重传） |

`GameTurnManager` 只有三个方法：

```java
int getLatestCompletedTurn();
void turnCompleted(int gameTurnTick);
void framesSkipped(float skippedCount);
```

以及两个常量实现：

- `LOCAL` — `getLatestCompletedTurn()` 返回 `Integer.MAX_VALUE`（永不等待）
- `PAUSED` — 返回 `Integer.MIN_VALUE`（永不推进），`turnCompleted()` 打印错误

## 一个回合的完整生命周期

```
客户端 A/B 各自产生本地指令
   │
   ├─ CPlayerUnitOrderListener → WarsmashClientSendingOrderListener
   │    └─ writer 发到服务器（ClientToServerProtocol）
   │
服务器收到指令 → 包装成 Runnable 放入 turnActions 队列
   │
客户端模拟推进一个 tick → turnCompleted(tick)
   │    └─ 发 FINISHED_TURN(tick + 4) 给服务器
   │
服务器 finishedTurn：gameTurnTick = clientTick + 4
   │    记录到 clientToTurnFinished[address]
   │
   ├─ 所有客户端都完成？ ──否──→ 等待（最慢客户端决定节奏）
   │                    │
   │                   是
   │                    ▼
   │    执行并清空 turnActions（广播本回合所有指令）
   │    startTurn()：广播 FINISHED_TURN(currentTurnTick)，currentTurnTick++
   │
客户端收到 FINISHED_TURN → latestCompletedTurn = tick
   收到下发的订单 → 按回合号立即执行或入队
   收到度最高的回合指令后，游戏循环才允许 simulation.update()
```

## 服务端：barrier 式节拍控制

`WarsmashServer` 的关键状态（`WarsmashServer.java:20-29`）：

```java
private final Map<SocketAddress, Integer> clientToTurnFinished = new HashMap<>();
private final List<Runnable> turnActions = new ArrayList<>();
private int currentTurnTick = MAGIC_DELAY_OFFSET;  // 从 4 开始
```

- `startGame()`：广播 `START_GAME` 并调用 `startTurn()`（`WarsmashServer.java:50-55`）
- `startTurn()`：广播 `FINISHED_TURN(currentTurnTick)`，然后 `currentTurnTick++`（`WarsmashServer.java:57-62`）
- 所有 `issue*Order` 回调都不立即广播，而是把广播动作包装成 `Runnable` 加入 `turnActions`（例如 `WarsmashServer.java:98-105`）
- `finishedTurn()`（`WarsmashServer.java:216-240`）：
  1. `gameTurnTick = clientTick + MAGIC_DELAY_OFFSET`
  2. 写入 `clientToTurnFinished`
  3. 遍历 `socketAddressesKnown`，若任一客户端为空或 `< gameTurnTick`，则 `allDone = false`
  4. 全部完成 → 顺序执行 `turnActions` → 清空 → `startTurn()`

**关键点**：服务器不运行模拟、不校验指令合法性、不计算游戏状态。它只保证"同一回合的指令集合被广播给所有人，且所有人都完成后才进入下一回合"。

`MAGIC_DELAY_OFFSET = 4` 提供 4 个 tick（200ms）的预延迟，让指令在网络上传输，避免指令到达时对应回合已经开始。

### 心跳与掉线感知

`framesSkipped()`（`WarsmashServer.java:242-255`）本身"不关心"跳帧数，但用它维持联系：若距上次心跳超过 3000ms，则广播一次 `HEARTBEAT`。这既让客户端知道服务器还活着，也让传输层借心跳包的序号触发丢包重传。

## 客户端：回合对齐与订单调度

`WarsmashClient` 同时实现 `ServerToClientListener` 与 `GameTurnManager`（`WarsmashClient.java:19`），维护两个回合号：

| 字段 | 含义 | 更新来源 |
|---|---|---|
| `latestCompletedTurn` | 服务器已确认的最新回合 | 收到 `FINISHED_TURN` |
| `latestLocallyRequestedTurn` | 本地已上报的最新回合 | `turnCompleted()` |

### 收到服务器下发的订单

所有 `issue*` 回调遵循同一模板（以 `issueTargetOrder` 为例，`WarsmashClient.java:57-82`）：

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
    // 落后于本地请求 → 打印 "Turn tick system mismatch"
}
```

这些回调通过 `Gdx.app.postRunnable()` 切回渲染线程执行，避免网络线程直接改动模拟状态。

### 本地回合完成

`turnCompleted(tick)`（`WarsmashClient.java:264-279`）：

1. 发 `FINISHED_TURN(tick)`
2. `latestLocallyRequestedTurn = tick`
3. 从 `queuedMessages` 队头取出所有 `messageTurnTick == latestLocallyRequestedTurn` 的消息并执行

`finishedTurn(tick)`（`WarsmashClient.java:251-261`）只更新 `latestCompletedTurn`，同样切回渲染线程。

### 心跳

`heartbeat()` 在应用层是空操作（`WarsmashClient.java:298-305`）。注释明确说明：服务器发包这一行为本身就会让 UDP 中间层按心跳序号重新请求丢失的包。

## 游戏循环：如何等待服务器

`War3MapViewer` 的更新循环（`War3MapViewer.java:1182-1195`）：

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

单机游戏不能"等待服务器"，但仍需保持与联机一致的行为。做法在 `MenuUI.java:1890-1920`：

- 使用 `CPlayerUnitOrderListenerDelaying` 包裹真正的 `CPlayerUnitOrderExecutor`
- 所有订单先存入 `actions` 列表，不立即执行
- `GameTurnManager` 用匿名实现：`getLatestCompletedTurn()` 返回 `Integer.MAX_VALUE`（不阻塞），`turnCompleted()` 调用 `delayingListener.publishDelayedActions()`

`CPlayerUnitOrderListenerDelaying`（`CPlayerUnitOrderListenerDelaying.java:6-75`）把每个订单包装成 `Runnable` 缓存，`publishDelayedActions()` 在回合完成时统一执行并清空。这样单机下指令也是"下一回合生效"，与联机体验一致。

联网模式则在 `MenuUI` 中装配 `WarsmashClient` + `WarsmashClientSendingOrderListener`，订单直接写进网络 writer。

## 传输层：可靠有序 UDP

`OrderedUdpCommuncation`（`shared/src/net/warsmash/networking/udp/OrderedUdpCommuncation.java`）：

- 每个发送包写入 4 字节序号 `seqNo`（`ORDERED_UDP_MESSAGE = 'M'`）
- 发送端缓存已发送包，最多 `MAX_STORED_SENT_DATA_SIZE = 10000` 个
- 接收端（`parse()`，第 56-99 行）：
  - `seqNo > nextReceiveSeqNo` → 检测到丢包，对每个缺失序号发 `ORDERED_UDP_REPLAY_REQUEST`（`'R'`），并把乱序包暂存
  - `seqNo < nextReceiveSeqNo` → 重复包，忽略
  - `seqNo == nextReceiveSeqNo` → 按序交付上层，并循环取出后续已缓存的连续包
- 收到重传请求时从缓存取包重发；缓存已被淘汰则回调 `cantReplay()`

这层保证应用看到的指令流是有序、不丢的，锁步逻辑因此只需关心回合号。

## 设计权衡

| 选择 | 收益 | 代价 |
|---|---|---|
| 服务器不跑模拟 | 服务器轻量，无状态一致性问题 | 无法做权威校验、反作弊 |
| barrier 推进 | 实现简单，天然确定性 | 节奏被最慢客户端拖慢 |
| 无预测/无回滚 | 逻辑简单，无状态分歧 | 网络延迟直接表现为输入延迟 |
| 4 tick 预延迟 | 给指令传输留窗口 | 基础延迟增加 200ms |
| UDP + 序号重传 | 避免 TCP 队头阻塞 | 需自己维护序号与缓存 |
| 指令而非状态同步 | 带宽占用低 | 模拟必须严格确定性，否则会 desync |

## 确定性前提

该方案的正确性依赖各客户端对相同指令序列产生相同状态。代码中与确定性相关的设施包括：

- 固定 `SIMULATION_STEP_TIME` 步长驱动
- `HandleIdAllocator` 管理 handle id（指令中以 `unitHandleId` / `abilityHandleId` / `targetHandleId` 引用对象）
- 订单通过 `CPlayerUnitOrderExecutor` 统一应用

一旦模拟中出现非确定性（例如依赖本地随机源、浮点差异、未同步的定时器），就可能出现 desync。目前代码中没有看到校验和（checksum）或状态哈希比对机制。

## 代码索引

| 主题 | 文件 |
|---|---|
| 服务器节拍 | `shared/src/com/etheller/warsmash/networking/WarsmashServer.java` |
| 客户端调度 | `core/src/com/etheller/warsmash/networking/WarsmashClient.java` |
| 回合接口 | `shared/src/com/etheller/warsmash/networking/GameTurnManager.java` |
| 游戏循环握手 | `core/src/com/etheller/warsmash/viewer5/handlers/w3x/War3MapViewer.java:1182` |
| 本地延迟订单 | `core/src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/players/CPlayerUnitOrderListenerDelaying.java` |
| 联网订单发送 | `core/src/com/etheller/warsmash/networking/WarsmashClientSendingOrderListener.java` |
| 单机/联网装配 | `core/src/com/etheller/warsmash/viewer5/handlers/w3x/ui/MenuUI.java:1860` |
| 可靠 UDP | `shared/src/net/warsmash/networking/udp/OrderedUdpCommuncation.java` |

## See also

- How-to → [运行联机服务器](../how-to/run-server.md)
- Reference → [网络消息协议](../reference/network-protocol.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [网络架构](networking.md)
