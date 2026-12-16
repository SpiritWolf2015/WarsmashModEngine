---
title: 帧同步的活性与卡死风险
last_updated: 2026-12-06
status: complete
---

# 帧同步的活性与卡死风险

项目的帧同步是**悲观锁式（全员 barrier）**，而且比 War3 更"简陋"——只有等待，没有超时、没有踢人、也没有跳过卡住玩家的输入。v0.0.3 的 Netty + Protobuf 迁移只替换了传输与编解码层：指令现在由 `ClientToServerEnvelope` / `ServerToClientEnvelope` 承载并经有序层 handler 交付，但 `WarsmashServer` 的 barrier、心跳与 `framesSkipped()` 联系机制原样保留，因此本文的活性结论不变。

## 一、核心证据：barrier 等待所有客户端

`WarsmashServer.java` 的 `finishedTurn()`（由 `WarsmashServerParser` 分发 `finished_turn` envelope 后调用）：

```java
this.clientToTurnFinished.put(sourceAddress, gameTurnTick);
boolean allDone = true;
for (final SocketAddress clientAddress : this.socketAddressesKnown) {
    final Integer turnFinishedValue = this.clientToTurnFinished.get(clientAddress);
    if ((turnFinishedValue == null) || (turnFinishedValue < gameTurnTick)) {
        allDone = false;
    }
}
if (allDone) {
    for (final Runnable turnAction : this.turnActions) { turnAction.run(); }
    this.turnActions.clear();
    startTurn();
}
```

这是教科书式的**悲观锁 / 全员 barrier**：

- 每个客户端上报 `FINISHED_TURN` 后，服务器检查 `socketAddressesKnown` 中的**每一个**地址
- 任何一个客户端 `null`（从未上报）或回合号落后 → `allDone = false`，不推进
- 只有全部到齐才广播本回合指令并 `startTurn()`

因此"一人卡住导致所有玩家卡住"**完全成立**。

## 二、没有逃生机制

逐项核查结果：

| 机制 | 是否存在 | 证据 |
|---|---|---|
| 超时判定 | **无** | 全文件无 `timeout` / `timedOut` |
| 踢出玩家 | **无** | 无 `kick` / `dropPlayer` / `removePlayer` |
| 从等待集合移除掉线者 | **无** | `socketAddressesKnown` 只在 `:67` 的 `getPlayerIndex()` 中 `add`，**从未 remove** |
| 乐观锁跳过卡住者输入 | **无** | `turnActions` 只在 `allDone` 时统一执行，没有"超时则跳过该玩家指令"的分支 |

`clientToTurnFinished` 同样只 `put` 不 `remove`。这意味着一个客户端一旦卡住或掉线，它永远留在 `socketAddressesKnown` 里且回合号永远不更新——**服务器会永久停在 barrier 上**，连 War3 那种"等到超时后手动踢人"的流程都没有。

## 三、心跳不解决问题

`framesSkipped`（`WarsmashServer.java:211-223`）的注释是 `// 暂时不关心`，仅用于 3 秒间隔发一次心跳维持联系；客户端 `heartbeat()`（`WarsmashClient.java:152-159`）在应用层是空操作，中文注释说明由 UDP 有序层借心跳序号重新请求丢包。心跳 envelope 由 `WarsmashServerWriter.heartbeat()` 构造，经有序层 handler 发送。

心跳只让有序层 handler 重传丢包（见 [帧同步实现](lockstep-simulation.md#传输层可靠有序-udp) 与 [网络消息协议](../reference/network-protocol.md)），**不参与回合推进判定**，也没有"心跳超时 → 判定掉线 → 移出等待集合"的逻辑。

## 四、与 War3 的对比

| 维度 | War3 | 本项目 |
|---|---|---|
| 同步策略 | 悲观锁（等所有玩家） | 悲观锁（等所有客户端） |
| 一人卡住 | 全员卡住 | 全员卡住 |
| 超时机制 | 有，可配置 timeout | **无** |
| 踢人 UI | 有，主机可在 UI 踢出 | **无** |
| 乐观跳过输入 | 否 | 否 |

判断方向是对的：**它就是悲观锁式**；差别在于 War3 有超时 + 踢人的逃生阀，而本项目缺少这两层保护，卡住就是永久卡住。这也与此前记录的"断线重连未实现"相互印证，见 [功能完成度](feature-completeness.md)。

## 五、如果要补上逃生机制

需要改的地方很集中：

1. 在 `finishedTurn()` 里记录每个客户端最后一次上报的**时间戳**
2. 用定时任务或 `startTurn()` 前的检查，把超过阈值的地址从 `socketAddressesKnown` / `clientToTurnFinished` 移除
3. 把该玩家已收集但未广播的 `turnActions` 丢弃（或标记为掉线）
4. 可选：在 UI 增加"踢出玩家"按钮，复用同样的移除逻辑

这些改动都在 `WarsmashServer` 内，不触及模拟内核，但仍要处理"掉线玩家重新加入"的状态一致性——这又回到断线重连未实现的问题。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [运行联机服务器](../how-to/run-server.md)
- Reference → [网络消息协议](../reference/network-protocol.md)
- Explanation → [帧同步实现](lockstep-simulation.md)
