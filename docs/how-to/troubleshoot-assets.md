---
title: 排查资产缺失
last_updated: 2026-12-04
status: stub
---

# 排查资产缺失

**目标**：解决"黑屏 / 找不到资源 / 模型不显示"类问题。

> 占位文档。以下内容为写作提纲。

## 要覆盖的要点

- 检查 `warsmash.ini` 的 `[DataSources]` 是否包含 `resources` 文件夹
- 检查路径是否为正斜杠 `/`
- 检查 `MaxPlayers` 是否与版本匹配
- 1.32+ 的 DDS / FLAC 相关差异（纹理过暗、音效发闷）
- 1.33+ 模型格式不支持
- CASC 前缀是否正确（`w3mod`、`_hd.w3mod`）
- 查看 `Logs/` 时间戳日志（或用 `-nolog` 直接看控制台）

## 写作注意

- 按"症状 → 原因 → 修复"组织，便于检索
- 具体的版本差异见 [版本支持矩阵](../reference/supported-versions.md)

## See also

- Tutorial → [选择 War3 版本](../getting-started/choosing-a-version.md)
- How-to → [配置 DataSources](configure-data-sources.md)
- Reference → [版本支持矩阵](../reference/supported-versions.md)
- Explanation → [虚拟文件系统](../explanation/virtual-filesystem.md)
