---
title: 加载测试地图
last_updated</arg_key:6124c78e><arg_value:6124c78e>2026-12-04
status: stub
---

# 加载测试地图

**目标**：以窗口模式自动加载一张 `.w3x` 地图，用于反复调试。

> 占位文档。以下内容为写作提纲。

## 要覆盖的要点

- 命令：`./gradlew desktop:runGame -Pargs="-loadfile WorldEditTestMap.w3x -window"`
- Windows 根目录 `welaunch.bat` 等价于 `gradlew.bat desktop:runGame -Pargs="%*"`，可双击带参启动
- `-loadfile` 也接受 `.toc` FDF 测试文件，进入 `WarsmashGdxFDFTestRenderScreen`
- `-nolog` 关闭日志重定向，便于调试
- 地图加载失败时先看 [排查资产缺失](../how-to/troubleshoot-assets.md)

## 写作注意

- 给出真实可运行的命令，并解释每个参数的作用
- 与 [CLI 参数](../reference/cli-arguments.md) 互补：本文讲用法，那篇讲全集

## See also

- Tutorial → [快速开始](quickstart.md)
- How-to → [排查资产缺失](../how-to/troubleshoot-assets.md)
- Reference → [CLI 参数](../reference/cli-arguments.md)
- Explanation → [架构总览](../explanation/architecture.md)
