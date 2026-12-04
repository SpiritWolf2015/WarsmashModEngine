---
title: FDF UI 系统
last_updated: 2026-12-04
status: stub
---

# FDF UI 系统

> 占位文档。以下内容为写作提纲。

## 要覆盖的要点

- `fdfparser` 模块：`antlr-src/FDF.g4` → `FrameDefinition`
- `core/.../parsers/fdf/GameUI.java` 构建并渲染帧层次
- 资源位置：`core/assets/UI`、根目录 `resources/UI`、`resources/Scripts`
- `.toc` 测试文件与 `WarsmashGdxFDFTestRenderScreen`
- ANTLR 生成的 visitor 模式注意事项（见 [ANTLR 工作流](../development/antlr-workflow.md)）

## 写作注意

- 讲清 FDF → 解析器 → `GameUI` → 帧层次的链路

## See also

- Tutorial → [加载测试地图](../getting-started/run-a-map.md)
- How-to → [使用 MDX 模型查看器](../how-to/use-model-viewer.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [架构总览](architecture.md)
