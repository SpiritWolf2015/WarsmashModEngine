---
title: 网络消息协议
last_updated: 2026-12-04
status: complete
---

# 网络消息协议

帧同步应用层使用的二进制协议。实现位于 `shared/src/com/etheller/warsmash/networking/`。

## 传输封装

```
UDP 数据报
└─ OrderedUdpCommuncation 层
   ├─ int32  'M' (ORDERED_UDP_MESSAGE) 或 'R' (ORDERED_UDP_REPLAY_REQUEST)
   ├─ int32  seqNo
   └─ 载荷：一个或多个应用层消息
       ├─ int32  length   （本消息剩余字节数，不含自身）
       ├─ int32  protocol （消息类型）
       └─ 参数...
```

- **字节序**：BIG_ENDIAN（`ByteBuffer.allocate(1024).order(ByteOrder.BIG_ENDIAN)`）
- 一个 UDP 数据报可承载多条消息，parser 用 `while (buffer.hasRemaining())` 循环解析（`WarsmashClientParser.java:23`）
- `length` 大于剩余字节时视为坏包并跳过
- 序号层与重传机制见 [帧同步实现](../explanation/lockstep-simulation.md#传输层可靠有序-udp)

## 客户端 → 服务器

消息类型常量在 `ClientToServerProtocol.java`。这些消息都带 `long sessionToken`（8 字节）。

| 值 | 常量 | 字段（类型之后） | 长度 |
|---|---|---|---|
| 1 | `ISSUE_TARGET_ORDER` | `sessionToken, unitHandleId, abilityHandleId, orderId, targetHandleId, queue` | 4+8+4+4+4+4+1 |
| 2 | `ISSUE_POINT_ORDER` | `sessionToken, unitHandleId, abilityHandleId, orderId, x(float), y(float), queue` | 4+8+4+4+4+4+4+1 |
| 3 | `ISSUE_DROP_ITEM_ORDER` | `sessionToken, unitHandleId, abilityHandleId, orderId, targetHandleId, x, y, queue` | 4+8+4+4+4+4+4+4+1 |
| 9 | `ISSUE_DROP_ITEM_ON_TARGET_ORDER` | `sessionToken, unitHandleId, abilityHandleId, orderId, targetHandleId, targetHeroHandleId, queue` | 4+8+4+4+4+4+4+1 |
| 4 | `ISSUE_IMMEDIATE_ORDER` | `sessionToken, unitHandleId, abilityHandleId, orderId, queue` | 4+8+4+4+4+1 |
| 5 | `UNIT_CANCEL_TRAINING` | `sessionToken, unitHandleId, cancelIndex` | 4+8+4+4 |
| 6 | `FINISHED_TURN` | `sessionToken, gameTurnTick` | 4+8+4 |
| 7 | `JOIN_GAME` | `sessionToken` | 4+8 |
| 8 | `FRAMES_SKIPPED` | `sessionToken, skippedCount` | 4+8+4 |
| 10 | `ISSUE_GUI_PLAYER_EVENT` | `sessionToken, eventId` | 4+8+4 |

`queue` 为 1 字节：`1` 入队，`0` 立即。

## 服务器 → 客户端

消息类型常量在 `ServerToClientProtocol.java`。这些消息**不带 sessionToken**，订单类消息带 `playerIndex`（服务器由 sessionToken 映射得到）。

| 值 | 常量 | 字段（类型之后） | 长度 |
|---|---|---|---|
| 1 | `ISSUE_TARGET_ORDER` | `playerIndex, unitHandleId, abilityHandleId, orderId, targetHandleId, queue` | 4+4+4+4+4+4+1 |
| 2 | `ISSUE_POINT_ORDER` | `playerIndex, unitHandleId, abilityHandleId, orderId, x, y, queue` | 4+4+4+4+4+4+4+1 |
| 3 | `ISSUE_DROP_ITEM_ORDER` | `playerIndex, unitHandleId, abilityHandleId, orderId, targetHandleId, x, y, queue` | 4+4+4+4+4+4+4+4+1 |
| 10 | `ISSUE_DROP_ITEM_ON_TARGET_ORDER` | `playerIndex, unitHandleId, abilityHandleId, orderId, targetHandleId, targetHeroHandleId, queue` | 4+4+4+4+4+4+4+1 |
| 4 | `ISSUE_IMMEDIATE_ORDER` | `playerIndex, unitHandleId, abilityHandleId, orderId, queue` | 4+4+4+4+4+1 |
| 5 | `UNIT_CANCEL_TRAINING` | `playerIndex, unitHandleId, cancelIndex` | 4+4+4 |
| 11 | `ISSUE_GUI_PLAYER_EVENT` | `playerIndex, eventId` | 4+4+4 |
| 6 | `FINISHED_TURN` | `gameTurnTick` | 4+4 |
| 7 | `ACCEPT_JOIN` | `playerIndex` | 4+4 |
| 8 | `START_GAME` | （无） | 4 |
| 9 | `HEARTBEAT` | （无） | 4 |

注意两个方向的类型编号**不完全一致**：客户端的 `ISSUE_GUI_PLAYER_EVENT` 是 `10`，服务器侧是 `11`；`FRAMES_SKIPPED`(8) 只存在于客户端→服务器，`HEARTBEAT`(9) 只存在于服务器→客户端。

## 字段语义

| 字段 | 含义 |
|---|---|
| `sessionToken` | 会话令牌，服务器用 `sessionTokenToPermittedSlot` 映射到玩家槽位 |
| `playerIndex` | 服务器槽位号；客户端再通过 `serverSlotToMapSlot` 映射到地图玩家索引 |
| `unitHandleId` | 单位 handle id，由 `HandleIdAllocator` 分配，各客户端必须一致 |
| `abilityHandleId` | 技能 handle id |
| `orderId` | 订单类型编号 |
| `targetHandleId` | 目标对象 handle id |
| `x` / `y` | 世界坐标（float） |
| `queue` | 是否追加到订单队列 |
| `gameTurnTick` | 回合号；客户端上报时服务器会加 `MAGIC_DELAY_OFFSET`（4） |
| `skippedCount` | 跳过的帧数 |
| `eventId` | GUI 玩家事件编号 |

## 编解码实现

| 角色 | 文件 |
|---|---|
| 客户端编码 | `WarsmashClientWriter.java` |
| 服务器编码 | `WarsmashServerWriter.java` |
| 客户端解码 | `WarsmashClientParser.java` |
| 服务器解码 | `WarsmashServerParser.java` |
| 类型常量 | `ClientToServerProtocol.java` / `ServerToClientProtocol.java` |
| 回调接口 | `ClientToServerListener.java` / `ServerToClientListener.java` |

writer 使用可复用的 `sendBuffer`，`send()` 时 `flip()` 后交给 `OrderedUdpClient.send()` / `OrderedUdpServer.send()`。`WarsmashServerWriter.send()` 会遍历所有已知地址广播，并在每次发送后恢复 position/limit 以便复用同一 buffer。

## 相关

- 回合对齐与调度见 [帧同步实现](../explanation/lockstep-simulation.md)
- 服务器启动方式见 [运行联机服务器](../how-to/run-server.md)

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [运行联机服务器](../how-to/run-server.md)
- Reference → [模块职责](modules.md)
- Explanation → [帧同步实现](../explanation/lockstep-simulation.md)
