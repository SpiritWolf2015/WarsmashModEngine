---
title: 架构总览
last_updated: 2026-12-04
status: stub
---

# 架构总览

> 占位文档。以下内容为写作提纲。

## 要覆盖的要点

- 启动链路：`DesktopLauncher` → `warsmash.ini` → `WarsmashConstants` → `WarsmashGdxMultiScreenGame` → `WarsmashGdxMenuScreen` → `WarsmashGdxMapScreen`
- `.toc` 文件走 `WarsmashGdxFDFTestRenderScreen`
- `WarsmashGdxMapScreen` 如何粘合 `War3MapViewer`、`GameUI`、`Jass2`、LibGDX 渲染循环
- 各层关系：数据源 → 解析 → 渲染 → 模拟 → UI → 网络
- 一张整体架构图（放 `../media/architecture/`）

## 写作注意

- 只讲"是什么、怎么连"；具体子系统设计链接到各自文档

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [配置 DataSources](../how-to/configure-data-sources.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [虚拟文件系统](virtual-filesystem.md)
