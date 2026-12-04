---
title: 选择 War3 版本
last_updated: 2026-12-04
status: complete
---

# 选择 War3 版本

**目标**：在 1.22–1.32.10 之间做出选择，理解每档的取舍。

## 快速决策

| 你的目标 | 推荐版本 | 理由 |
|---|---|---|
| 稳定、少踩坑 | 1.27 或 1.29 | 经过长期验证，MPQ 结构简单 |
| 想看 Reforged 高清画质 | 1.32.10 + `_hd.w3mod` | 唯一支持高清模型的配置 |
| 手上只有 1.30/1.31 | 可用但谨慎 | 长期未测试，可能有意外问题 |
| 只有 1.33+ | 不支持 | 模型格式已变更，Warsmash 不解析 |

## 版本差异

### 1.22–1.28

- 数据源：MPQ 文件 + `resources` 文件夹
- `MaxPlayers=16`（"12 人"补丁，常量包含中立玩家）
- 最稳定，INI 配置最简单

### 1.29

- 数据源：MPQ + `resources`，但 `War3Patch.mpq` 已移除
- `MaxPlayers=28`（"24 人"补丁）
- 仍是 Hive 开发者偏爱的版本

### 1.30 / 1.31

- 需手动把 CASC 内容解包为文件夹（1.30 名为 `.mpq`，1.31 名为 `.w3mod`），它们不是真正的 MPQ 归档
- `MaxPlayers=28`
- CASC 解析器仅支持 1.32.10+，因此这两档只能靠手动解包 + 特有的地砖文件夹名探测
- 长期未测试

### 1.32.10+

- 直接用 CASC 数据源 + `Prefixes` 机制
- `MaxPlayers=28`
- 变化：
  - 纹理从 BLP 改为 DDS（不再需要 BLP 的 sRGB 修正，历史上因此出现过纹理过暗）
  - 音频从 WAV 改为 FLAC，运行时转 WAV 有损，声音可能发闷
  - 音效数据表未完整支持，单位语音可能不加载
  - 经典画质下的 DDS 压缩伪影比 BLP 明显（如英雄辉光出现方块）

### 1.33+

- 模型格式发生根本性变化，Warsmash 不解析
- 这些版本保存的地图或许能用 1.32.10 资产打开，但 3D 模型无法加载

## 配置映射

各版本对应的完整 ini 片段见 [准备游戏资产与 ini](setup-assets.md)，字段全集见 [版本支持矩阵](../reference/supported-versions.md)。

## See also

- Tutorial → [准备游戏资产与 ini](setup-assets.md)
- How-to → [排查资产缺失](../how-to/troubleshoot-assets.md)
- Reference → [版本支持矩阵](../reference/supported-versions.md)
- Explanation → [虚拟文件系统](../explanation/virtual-filesystem.md)
