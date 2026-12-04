---
title: 模块职责
last_updated: 2026-12-04
status: stub
---

# 模块职责

`settings.gradle` 中 6 个模块的职责与依赖关系。

> 占位文档。以下内容为写作提纲。

## 模块清单

| 模块 | 职责 |
|---|---|
| `desktop` | 平台入口与桌面工具；`DesktopLauncher`、MDX 编辑器、FLAC→WAV 解码器 |
| `core` | 游戏本体：屏幕/UI、数据源、解析器、viewer5、JASS 运行时、单位数据 |
| `shared` | 平台无关网络栈、大厅协议、`WarsmashServer` |
| `server` | uberserver 大厅/账号服务器，依赖 `shared` |
| `fdfparser` | ANTLR `FDF.g4` 生成的 FDF UI 解析器 |
| `jassparser` | ANTLR `Jass.g4` 生成的 JASS 解析器与 AST |

## 要覆盖的要点

- 依赖方向：`desktop` → `core` → `shared` / `fdfparser` / `jassparser`；`server` → `shared`
- 各模块的关键入口类
- 生成的解析代码位于 `build/generated-src`

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [运行联机服务器](../how-to/run-server.md)
- Reference → [CLI 参数](cli-arguments.md)
- Explanation → [架构总览](../explanation/architecture.md)
