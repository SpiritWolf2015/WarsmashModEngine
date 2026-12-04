---
title: 版本支持矩阵
last_updated: 2026-12-04
status: complete
---

# 版本支持矩阵

事实清单。选择建议见 [选择 War3 版本](../getting-started/choosing-a-version.md)。

## 矩阵

| 补丁 | 数据源 | `MaxPlayers` | 支持状态 |
|---|---|---|---|
| 1.22–1.28 | MPQ + `resources` | `16` | 稳定支持 |
| 1.29 | MPQ + `resources`（移除 `War3Patch.mpq`） | `28` | 稳定支持 |
| 1.30 | 手动解包文件夹（`.mpq`）+ `resources` | `28` | 长期未测试 |
| 1.31 | 手动解包文件夹（`.w3mod`）+ `resources` | `28` | 长期未测试 |
| 1.32.10+ | CASC + `Prefixes` + `resources` | `28` | 可运行，有已知限制 |
| 1.33+ | — | — | 不支持 |

## 关键约束

- **CASC 解析器仅支持 1.32.10+**。1.30/1.31 只能通过手动解包文件夹，并依赖 Warsmash 对这两档特有地砖文件夹名的探测。
- **1.33+ 模型格式不兼容**。这些版本保存的地图或许能用 1.32.10 资产打开，但 3D 模型无法解析。

## 1.32+ 的已知限制

| 领域 | 变化 |
|---|---|
| 纹理 | DDS 替代 BLP；BLP 所需的 sRGB 修正不再需要，历史上误用会导致纹理过暗（据报已修复） |
| 画质 | 经典画质下 DDS 压缩伪影比 BLP 明显，例如英雄辉光呈方块状 |
| 音频 | FLAC 替代 WAV，运行时转 WAV 有损，声音可能发闷 |
| 音效数据 | 新表格格式/文件位置未完整支持，单位语音可能不加载 |
| 高清模型 | 需加载 `_hd.w3mod` 与 `_locales\enus.w3mod` 前缀 |

## `MaxPlayers` 的含义

该常量包含中立玩家，因此"12 人"补丁对应 `16`，"24 人"补丁对应 `28`。

## See also

- Tutorial → [选择 War3 版本](../getting-started/choosing-a-version.md)
- How-to → [排查资产缺失](../how-to/troubleshoot-assets.md)
- Reference → [ini 字段大全](ini-reference.md)
- Explanation → [虚拟文件系统](../explanation/virtual-filesystem.md)
