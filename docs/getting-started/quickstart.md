---
title: 快速开始
last_updated: 2026-12-04
status: stub
---

# 快速开始

**目标**：让第一次接触项目的开发者在本地编译并启动 Warsmash。

> 占位文档。以下内容为写作提纲。

## 要覆盖的要点

- 前置条件：JDK 17（推荐 Temurin）、Git、Gradle wrapper（7.3.3）
- 克隆仓库；`jars/` 目录缺失会导致编译失败
- 执行 `./gradlew desktop:runGame`（Windows 用 `gradlew.bat`）
- 首次启动必须修改 `core/assets/warsmash.ini` 指向正版 War3 资产
- 窗口模式：`.w3x` 地图加载
- 常见问题：黑屏 / 找不到资产 / OpenGL 扩展不支持

## 写作注意

- 只讲"跑起来"的最短路径；ini 细节链接到 [准备游戏资产与 ini](setup-assets.md)
- 命令与路径必须可复制粘贴，Windows / Linux 差异明确标注

## See also

- Tutorial → [准备游戏资产与 ini](setup-assets.md)
- How-to → [构建发布版](../how-to/build-release.md)
- Reference → [CLI 参数](../reference/cli-arguments.md)
- Explanation → [架构总览](../explanation/architecture.md)
