---
title: 配置 DataSources
last_updated: 2026-12-04
status: stub
---

# 配置 DataSources

**目标**：把不同版本的 War3 资产叠加成虚拟文件系统。

> 占位文档。以下内容为写作提纲。

## 要覆盖的要点

- `[DataSources]` 的叠加顺序：从新到旧查找文件
- 数据源类型：`MpqDataSource`、`CascDataSource`、`FolderDataSource`、`SubdirDataSource`、`CompoundDataSource`
- 必须始终包含根目录 `resources` 文件夹
- CASC `Prefixes` 机制与 `w3mod` 子目录
- 每种补丁版本的配置片段（链接到 [版本支持矩阵](../reference/supported-versions.md)）
- 路径必须用正斜杠 `/`
- 验证方法：启动后能否加载地图

## 写作注意

- 以"任务步骤"呈现，不展开虚拟文件系统原理（见 [虚拟文件系统](../explanation/virtual-filesystem.md)）

## See also

- Tutorial → [准备游戏资产与 ini](../getting-started/setup-assets.md)
- How-to → [排查资产缺失](troubleshoot-assets.md)
- Reference → [ini 字段大全](../reference/ini-reference.md)
- Explanation → [虚拟文件系统](../explanation/virtual-filesystem.md)
