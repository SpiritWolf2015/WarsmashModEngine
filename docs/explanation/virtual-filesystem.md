---
title: 虚拟文件系统
last_updated: 2026-12-04
status: stub
---

# 虚拟文件系统

> 占位文档。以下内容为写作提纲。

## 要覆盖的要点

- `core/src/com/etheller/warsmash/datasources` 下的 `DataSource` / `DataSourceDescriptor`
- 实现：`MpqDataSource`、`CascDataSource`、`FolderDataSource`、`SubdirDataSource`、`CompoundDataSource`
- 按优先级叠加、从新到旧查找的语义
- ini `[DataSources]` 如何装配这棵树
- CASC 前缀（`w3mod`）映射到子目录
- 为什么必须包含 `resources` 文件夹

## 写作注意

- 讲设计动机与权衡；配置步骤见 [配置 DataSources](../how-to/configure-data-sources.md)

## See also

- Tutorial → [准备游戏资产与 ini](../getting-started/setup-assets.md)
- How-to → [配置 DataSources](../how-to/configure-data-sources.md)
- Reference → [ini 字段大全](../reference/ini-reference.md)
- Explanation → [架构总览](architecture.md)
