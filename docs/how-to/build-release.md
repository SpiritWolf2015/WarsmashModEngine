---
title: 构建发布版镜像
last_updated: 2026-12-04
status: stub
---

# 构建发布版镜像

**目标**：产出可分发、自带资产的发布镜像。

> 占位文档。以下内容为写作提纲。

## 要覆盖的要点

- `./gradlew desktop:runtime` — 输出在 `desktop/build/image`
- 在 image 中放入 War3 资产与 `warsmash.ini`
- 启动：Windows `./bin/warsmash.bat`，其他系统 `./bin/warsmash.sh`
- `./gradlew desktop:dist` — 打包为单个可执行 jar（含 assets）
- 可选：Warsmash Windows Wrapper 制作 EXE
- 全项目编译：`./gradlew build`

## 写作注意

- 区分 `runtime`（可发布镜像）与 `dist`（单 jar）的用途

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [运行联机服务器](run-server.md)
- Reference → [模块职责](../reference/modules.md)
- Development → [构建与测试](../development/build-and-test.md)
