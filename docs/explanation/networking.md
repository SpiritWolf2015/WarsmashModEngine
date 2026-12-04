---
title: 网络架构
last_updated: 2026-12-04
status: complete
---

# 网络架构

## 三层分布

| 层 | 模块 | 内容 |
|---|---|---|
| 底层通道 | `shared` | UDP/TCP/NIO 通道、`net.warsmash.uberserver` 大厅消息类型 |
| 服务器 | `server` | 大厅、账号、会话管理（`GamingNetworkServerMain`） |
| 客户端 | `core/.../networking/uberserver` | 客户端侧大厅协议实现 |

## 两套服务器

1. **旧式局域网服务器** — `com.etheller.warsmash.networking.WarsmashServer`，源码在 `shared` 模块，`server:run` 任务启动的就是它。
2. **uberserver 大厅服务器** — `com.etheller.warsmash.networking.uberserver.GamingNetworkServerMain`，在 `server` 模块，负责大厅、账号与会话。

不要混淆二者：前者管对局，后者管大厅。

## 对局同步

多人游戏同步走 `WarsmashServer` 的回合 / 心跳机制。客户端 ini 的 `[GamingNetwork] Server` 指向大厅服务器地址（如 `warsmash.net`）。

服务器不运行模拟，只收集指令并控制回合推进；客户端按固定 20Hz 步长独立模拟。完整机制见 [帧同步实现](lockstep-simulation.md)，消息格式见 [网络消息协议](../reference/network-protocol.md)。

## 依赖

- `shared` 无外部依赖
- `server` 依赖 `shared`，并引入 XStream 与 commons-codec
- `core` 依赖 `shared`

模块依赖全景见 [模块职责](../reference/modules.md)。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [运行联机服务器](../how-to/run-server.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [架构总览](architecture.md)
