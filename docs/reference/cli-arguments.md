---
title: CLI 参数
last_updated: 2026-12-04
status: stub
---

# CLI 参数

`DesktopLauncher` 支持的参数全集。

> 占位文档。以下内容为写作提纲。

## 参数表

| 参数 | 作用 |
|---|---|
| `-window` | 窗口模式（默认全屏） |
| `-nolog` | 不把 stdout/stderr 重定向到 `Logs/` |
| `-loadfile <路径>` | 加载 `.w3x` 地图或 `.toc` FDF 测试文件 |
| `-ini <路径>` | 指定 ini 配置文件 |

## 要覆盖的要点

- 参数通过 Gradle `-Pargs="..."` 传入
- Windows `welaunch.bat` 的等价形式
- 各参数的实现位置（`DesktopLauncher`）
- 参数组合示例

## See also

- Tutorial → [加载测试地图](../getting-started/run-a-map.md)
- How-to → [使用 MDX 模型查看器](../how-to/use-model-viewer.md)
- Reference → [ini 字段大全](ini-reference.md)
- Explanation → [架构总览](../explanation/architecture.md)
