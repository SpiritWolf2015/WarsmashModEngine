---
title: 使用 MDX 模型查看器
last_updated: 2026-12-04
status: complete
---

# 使用 MDX 模型查看器

**目标**：启动独立的 MDX 模型编辑器查看单位模型，不进入游戏主流程。

## 启动

```bash
./gradlew desktop:runViewer          # Linux / macOS
gradlew.bat desktop:runViewer        # Windows
```

入口类：`com.etheller.warsmash.desktop.editor.mdx.MdxEditorMain`（位于 `desktop` 模块）。

## 前置条件

查看器同样依赖资产解析，因此需要先配好 `warsmash.ini`：

- `[DataSources]` 指向包含 MDX 模型的 MPQ/CASC/文件夹
- 必须包含 `resources` 文件夹
- 纹理路径可被解析（BLP / TGA / DDS）

配置方法见 [准备游戏资产与 ini](../getting-started/setup-assets.md)。

## 调试运行

```bash
./gradlew desktop:debug
```

`debug` 任务以调试模式启动**游戏主程序**（`DesktopLauncher`），不是查看器。需要调试查看器时，在 IDE 中直接以调试方式运行 `MdxEditorMain`。

## 与游戏内渲染的差异

查看器复用 `viewer5` 渲染引擎，但没有游戏逻辑层（`CSimulation`）与 UI 层（`GameUI`）。渲染管线的整体设计见 [渲染管线](../explanation/rendering-pipeline.md)。

## 相关工具

- W3M 地图编辑器：`com.etheller.warsmash.desktop.editor.w3m.WorldEditorMain`（无现成 Gradle 任务，需从 IDE 运行）

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [排查资产缺失](troubleshoot-assets.md)
- Reference → [CLI 参数](../reference/cli-arguments.md)
- Explanation → [渲染管线](../explanation/rendering-pipeline.md)
