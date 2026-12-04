---
title: 版本支持矩阵
last_updated: 2026-12-04
status: stub
---

# 版本支持矩阵

> 占位文档。以下内容为写作提纲。

## 矩阵

| 补丁 | 数据源 | `MaxPlayers` | 说明 |
|---|---|---|---|
| 1.22–1.28 | MPQ + `resources` | `16` | 稳定支持 |
| 1.29 | MPQ + `resources`（移除 `War3Patch.mpq`） | `28` | 稳定支持 |
| 1.30 | 手动解包文件夹 + `resources` | `28` | 长期未测试 |
| 1.31 | 手动解包文件夹 + `resources` | `28` | 长期未测试 |
| 1.32.10+ | CASC + `Prefixes` + `resources` | `28` | DDS / FLAC；音效表未完整支持 |
| 1.33+ | — | — | 不支持（新模型格式） |

## 要覆盖的要点

- CASC 解析器仅支持 1.32.10+
- 1.32+ 的变化：DDS 替代 BLP、FLAC 转 WAV（有损）、单位语音可能不加载
- `_hd.w3mod` 与 `_locales\enus.w3mod` 前缀
- 1.33+ 地图可能能打开但模型无法解析

## 写作注意

- 事实清单，不含选择建议（见 [选择 War3 版本](../getting-started/choosing-a-version.md)）

## See also

- Tutorial → [选择 War3 版本](../getting-started/choosing-a-version.md)
- How-to → [排查资产缺失](../how-to/troubleshoot-assets.md)
- Reference → [ini 字段大全](ini-reference.md)
- Explanation → [虚拟文件系统](../explanation/virtual-filesystem.md)
