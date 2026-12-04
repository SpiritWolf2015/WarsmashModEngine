---
title: 构建发布版镜像
last_updated: 2026-12-04
status: complete
---

# 构建发布版镜像

**目标**：产出可分发、自带资产的发布镜像。

## 发布镜像（runtime）

```bash
./gradlew desktop:runtime
```

输出在 `desktop/build/image`。该任务由 `desktop/build.gradle` 中的 `org.beryx.runtime` 插件提供。

然后：

1. 进入 `desktop/build/image`
2. 放入 War3 资产与一份 `warsmash.ini`
3. 启动：
   - Windows：`./bin/warsmash.bat`
   - 其他系统：`./bin/warsmash.sh`

可选：用 [Warsmash Windows Wrapper](https://github.com/Retera/WarsmashWindowsWrapper/tree/experimental) 把 `.bat` 包装成 EXE。

## 单 jar 打包（dist）

```bash
./gradlew desktop:dist
```

生成包含 assets 的可执行 jar，manifest 的 `Main-Class` 为 `DesktopLauncher`。适合快速分发，但不含 JRE。

## 全项目编译

```bash
./gradlew build
```

Windows 下把 `./gradlew` 换成 `gradlew.bat`。

## 构建前提

- JDK 17（推荐 Temurin）
- 根目录存在 `jars/`（BLP 图像插件、Gson 等本地依赖）
- 网络可访问 Maven 仓库（首次构建需下载依赖）

## 与运行任务的区别

| 任务 | 用途 |
|---|---|
| `desktop:runGame` | 开发时直接运行，工作目录为 `core/assets` |
| `desktop:dist` | 打包单 jar |
| `desktop:runtime` | 生成可发布镜像（含 JRE 裁剪） |

详见 [构建与测试](../development/build-and-test.md)。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [运行联机服务器](run-server.md)
- Reference → [模块职责](../reference/modules.md)
- Development → [构建与测试](../development/build-and-test.md)
