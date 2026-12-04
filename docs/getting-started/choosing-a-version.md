---
title: 选择 War3 版本
last_updated: 2026-12-04
status: stub
---

# 选择 War3 版本

**目标**：帮助读者在 1.22–1.32.10 之间选择合适的资产版本，并理解取舍。

> 占位文档。以下内容为写作提纲。

## 要覆盖的要点

- 支持范围：TFT 1.22–1.32.10；1.33+ 模型格式不受支持
- `MaxPlayers`：1.22–1.28 用 `16`，1.29+ 用 `28`
- 数据源差异：1.22–1.29 用 MPQ（1.29 移除 `War3Patch.mpq`）；1.30/1.31 需手动解包文件夹；1.32.10+ 直接用 CASC
- CASC 解析器仅支持 1.32.10+
- 1.32+ 的变化：DDS 替代 BLP、FLAC 替代 WAV（转 WAV 有损）、音效数据表未完整支持导致单位语音可能不加载
- 1.30/1.31 长期未测试，可能有意外问题
- 推荐路线：想稳定 → 1.27/1.29；想看 Reforged 画质 → 1.32.10 + `_hd.w3mod`

## 写作注意

- 用决策树/对照表呈现，避免大段文字
- 完整矩阵见 [版本支持矩阵](../reference/supported-versions.md)

## See also

- Tutorial → [准备游戏资产与 ini](setup-assets.md)
- How-to → [排查资产缺失](../how-to/troubleshoot-assets.md)
- Reference → [版本支持矩阵](../reference/supported-versions.md)
- Explanation → [虚拟文件系统](../explanation/virtual-filesystem.md)
