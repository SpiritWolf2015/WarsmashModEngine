---
title: 网络架构
last_updated: 2026-12-06
status: complete
---

# 网络架构

## 三层分布

| 层 | 模块 | 内容 |
|---|---|---|
| 传输与协议 | `shared` | Netty EventLoop（`NioDatagramChannel` / `NioSocketChannel`）、`shared/proto/` 的 Protobuf 定义、codec 与有序层 handler、`net.warsmash.uberserver` 大厅消息类型 |
| 服务器 | `server` | 大厅、账号、会话管理（`GamingNetworkServerMain`） |
| 客户端 | `core/.../networking/uberserver` | 客户端侧大厅协议实现 |

## 两套服务器

1. **旧式局域网服务器** — `com.etheller.warsmash.networking.WarsmashServer`，源码在 `shared` 模块，`server:run` 任务启动的就是它。
2. **uberserver 大厅服务器** — `com.etheller.warsmash.networking.uberserver.GamingNetworkServerMain`，在 `server` 模块，负责大厅、账号与会话。

不要混淆二者：前者管对局，后者管大厅。

## 对局同步

多人游戏同步走 `WarsmashServer` 的回合 / 心跳机制。客户端 ini 的 `[GamingNetwork] Server` 指向大厅服务器地址（如 `warsmash.net`）。v0.0.3 起大厅 TCP 与对局 UDP 都由 Netty EventLoop 驱动，消息用 Protobuf 定义并经过 length-prefixed framing 与 codec pipeline；可靠有序重传、心跳与回合 barrier 仍是锁步业务层语义，见 [线程模型](thread-model.md) 与 [网络消息协议](../reference/network-protocol.md)。协议版本握手不匹配会拒绝连接，客户端与服务器必须同版本部署。

服务器不运行模拟，只收集指令并控制回合推进；客户端按固定 20Hz 步长独立模拟。完整机制见 [帧同步实现](lockstep-simulation.md)，消息格式见 [网络消息协议](../reference/network-protocol.md)。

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
