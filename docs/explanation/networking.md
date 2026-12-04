---
title: 网络架构
last_updated: 2026-12-04
status: stub
---

# 网络架构

> 占位文档。以下内容为写作提纲。

## 要覆盖的要点

- `shared` 模块：UDP/TCP/NIO 通道、`net.warsmash.uberserver` 大厅消息类型
- `server` 模块：大厅服务器、会话管理、用户管理
- `core/.../networking/uberserver`：客户端侧网络代码
- 多人同步：回合 / 心跳机制
- 两套服务器：旧式 `WarsmashServer`（`shared`）与 uberserver（`server`）

## 写作注意

- 操作见 [运行联机服务器](../how-to/run-server.md)

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [运行联机服务器](../how-to/run-server.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [架构总览](architecture.md)
