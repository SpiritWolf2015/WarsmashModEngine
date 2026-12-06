---
title: 运行联机服务器
last_updated: 2026-12-06
status: complete
---

# 运行联机服务器

**目标**：启动服务器进行联机对局。项目中有两套不同的服务器，先分清它们。

## 两套服务器

| 名称 | 主类 | 所在模块 | 用途 |
|---|---|---|---|
| 对局服务器 | `com.etheller.warsmash.networking.WarsmashServer` | `shared` | 游戏对局同步（回合 / 心跳），UDP 6115 |
| uberserver 大厅服务器 | `com.etheller.warsmash.networking.uberserver.GamingNetworkServerMain` | `server` | 大厅、账号、会话管理，TCP 6119 |

客户端侧大厅代码在 `core/.../networking/uberserver`，对局客户端在 `core/.../networking/WarsmashClient.java`。

v0.0.3 起两套服务器与客户端都走 Netty EventLoop（`NioDatagramChannel` / `NioServerSocketChannel` / `NioSocketChannel`）与 Protobuf 消息，**协议版本不匹配会拒绝连接**，因此客户端与服务器必须同版本部署。

## 启动对局服务器

```bash
./gradlew server:run            # Linux / macOS
gradlew.bat server:run          # Windows
```

注意：`server:run` 的 `mainClass` 在 `server/build.gradle` 中设置为 `com.etheller.warsmash.networking.WarsmashServer`（类源码位于 `shared` 模块）。启动后绑定 UDP 6115，标准输入输入 `start` 可调用 `startGame()`。

## 大厅服务器

大厅服务器主类是 `GamingNetworkServerMain`，在 IDE 中直接运行，或用 `server` 模块的 `dist` 任务打包后运行：

```bash
./gradlew server:dist
```

`server` 模块的 `applicationName` 为 `warsmashgn`。大厅/账号服务器的会话与用户管理实现在该模块中；启动后绑定 TCP 6119 并等待连接关闭事件。

## 客户端配置

ini 的 `[GamingNetwork]` 段指定大厅服务器地址：

```ini
[GamingNetwork]
Server=warsmash.net
```

改成你的服务器地址即可。

## 同步机制

多人游戏同步走 `WarsmashServer` 的回合 / 心跳机制（20 Hz barrier、`MAGIC_DELAY_OFFSET=4`、3 秒心跳、可靠有序重传），这些锁步业务语义在 Netty 迁移后保留在业务层与有序层 handler 中。消息定义见 `shared/proto/`，编解码由 Netty pipeline 完成。详见 [帧同步实现](../explanation/lockstep-simulation.md)、[网络架构](../explanation/networking.md) 与 [网络消息协议](../reference/network-protocol.md)。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建发布版镜像](build-release.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [网络架构](../explanation/networking.md)
- Reference → [网络消息协议](../reference/network-protocol.md)
