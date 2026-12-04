---
title: ANTLR 工作流
last_updated: 2026-12-04
status: stub
---

# ANTLR 工作流

> 占位文档。以下内容为写作提纲。

## 要覆盖的要点

- 语法文件：`fdfparser/antlr-src/FDF.g4`、`jassparser/antlr-src/Jass.g4`
- Gradle 自动重新生成解析代码；不要直接编辑 `build/generated-src` 下的文件
- 生成参数：`-visitor -no-listener`
- Eclipse 的 ANTLR 插件设置不会持久保存，需按 README 手动切换为 visitor 模式
- IntelliJ / Gradle 构建自动处理
- 修改语法后的验证步骤

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [使用 MDX 模型查看器](../how-to/use-model-viewer.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [FDF UI 系统](../explanation/ui-fdf.md)
