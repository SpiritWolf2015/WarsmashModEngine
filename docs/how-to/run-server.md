---
title: 运行联机服务器
last_updated: 2026-12-04
status: stub
---

# 运行联机服务器

**目标**：启动 WarsmashServer 和大厅服务器，进行联机对局。

> 占位文档。以下内容为写作提纲。

## 要覆盖的要点

- `./gradlew server:run` — 旧式局域网服务器（主类 `com.etheller.warsmash.networking.WarsmashServer`，源码在 `shared` 模块）
- uberserver 大厅服务器（`server` 模块的 `GamingNetworkServerMain`）
- 多人同步机制：回合 / 心跳
- 端口与防火墙注意事项（待补全）
- 客户端侧大厅代码在 `core/.../networking/uberserver`

## 写作注意

- 明确区分"旧式局域网服务器"与"uberserver 大厅服务器"两套

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建发布版镜像](build-release.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [网络架构](../explanation/networking.md)
