---
title: 渲染管线
last_updated: 2026-12-04
status: stub
---

# 渲染管线

> 占位文档。以下内容为写作提纲。

## 要覆盖的要点

- `core/src/com/etheller/warsmash/viewer5` 是 mdx-m3-viewer 的 Java 转写
- `ModelViewer` / `Model` / `Scene` / `RenderBatch` 职责
- `viewer5/handlers` 下地形、MDX 模型、BLP/TGA/DDS 纹理处理器
- `War3MapViewer.java` 作为地图场景总装配点：地形、光照、阴影、单位、特效、寻路网格
- GLSL 版本差异的历史原因（转写自多项目）
- OpenGL 3.3 与扩展依赖（`DesktopLauncher.loadExtensions()`）

## 写作注意

- 引用来源项目的版权声明需保留

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [使用 MDX 模型查看器](../how-to/use-model-viewer.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [架构总览](architecture.md)
