---
title: 准备游戏资产与 ini
last_updated: 2026-12-04
status: stub
---

# 准备游戏资产与 ini

**目标**：解释为什么必须自行准备正版 War3 资产，以及如何把 `[DataSources]` 与 `[Emulator]` 配好。这是本项目最常见的入门障碍。

> 占位文档。以下内容为写作提纲。

## 要覆盖的要点

- 仓库不含游戏资源；必须购买正版 War3
- `[DataSources]` 是虚拟文件系统：按优先级叠加，从新到旧查找文件
- 每个配置都必须包含仓库根目录 `resources` 文件夹（补丁无关的必需自定义资产）
- 路径必须用正斜杠 `/`
- CASC 前缀机制（`w3mod`、`_hd.w3mod`、`_locales\enus.w3mod`）
- 示例配置：`core/assets/warsmash.ini`（1.22）、`core/assets/warsmashRF.ini`（1.32 Reforged）
- 最小可用配置示例（逐行注释）

## 写作注意

- 分版本给完整可复制的 ini 片段，不让读者自行拼装
- 详细的字段语义放到 [ini 字段大全](../reference/ini-reference.md)，本文只讲"怎么配通"

## See also

- Tutorial → [选择 War3 版本](choosing-a-version.md)
- How-to → [配置数据源](../how-to/configure-data-sources.md)
- Reference → [ini 字段大全](../reference/ini-reference.md)
- Explanation → [虚拟文件系统](../explanation/virtual-filesystem.md)
