---
title: 运行联机服务器
last_updated: 2026-12-04
status: complete
---

# 运行联机服务器

**目标**：启动服务器进行联机对局。项目中有两套不同的服务器，先分清它们。

## 两套服务器

| 名称 | 主类 | 所在模块 | 用途 |
|---|---|---|---|
| 旧式局域网服务器 | `com.etheller.warsmash.networking.WarsmashServer` | `shared` | 游戏对局同步（回合 / 心跳） |
| uberserver 大厅服务器 | `com.etheller.warsmash.networking.uberserver.GamingNetworkServerMain` | `server` | 大厅、账号、会话管理 |

客户端侧大厅代码在 `core/.../networking/uberserver`。

## 启动旧式服务器

```bash
./gradlew server:run            # Linux / macOS
gradlew.bat server:run          # Windows
```

注意：`server:run` 的 `mainClass` 在 `server/build.gradle` 中设置为 `com.etheller.warsmash.networking.WarsmashServer`（类源码位于 `shared` 模块）。

## 大厅服务器

`server` 模块的 `applicationName` 为 `warsmashgn`，可用该模块的 `dist` 任务打包：

```bash
./gradlew server:dist
```

大厅/账号服务器的会话与用户管理实现在该模块中。

## 客户端配置

ini 的 `[GamingNetwork]` 段指定大厅服务器地址：

```ini
[GamingNetwork]
Server=warsmash.net
```

改成你的服务器地址即可。

## 同步机制

多人游戏同步走 `WarsmashServer` 的回合 / 心跳机制。底层 UDP/TCP/NIO 通道与大厅消息类型由 `shared` 模块提供。详见 [帧同步实现](../explanation/lockstep-simulation.md) 与 [网络架构](../explanation/networking.md)。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建发布版镜像](build-release.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [网络架构](../explanation/networking.md)
- Reference → [网络消息协议](../reference/network-protocol.md)
