---
title: 模块职责
last_updated: 2026-12-14
status: complete
---

# 模块职责

`settings.gradle` 中声明了 6 个模块：`desktop`、`core`、`server`、`shared`、`fdfparser`、`jassparser`。

## 模块清单

| 模块 | 职责 | 关键入口 |
|---|---|---|
| `desktop` | 平台入口与桌面工具 | `DesktopLauncher`、`MdxEditorMain`、`WorldEditorMain`、`io/nayuki/flac` |
| `core` | 游戏本体与绝大部分逻辑 | 屏幕/UI、数据源、解析器、`viewer5`、`Jass2`、单位数据 |
| `shared` | 平台无关网络栈 | `shared/proto/` 的 Protobuf 定义、Netty EventLoop 与 codec/有序层 handler、`net.warsmash.uberserver` 协议、`WarsmashServer` |
| `server` | uberserver 大厅/账号服务器 | `GamingNetworkServerMain`、会话管理、用户管理 |
| `fdfparser` | ANTLR `FDF.g4` 生成的 FDF UI 解析器 | `com.etheller.warsmash.parsers.fdf.datamodel` |
| `jassparser` | ANTLR `Jass.g4` 生成的 JASS 解析器与 AST | `com.etheller.interpreter.ast` |

## 依赖关系

```
desktop ──→ core ──→ shared
                 ├──→ fdfparser
                 └──→ jassparser ──→ shared
server ──→ shared
```

- `core` 依赖 `shared`、`fdfparser`、`jassparser`
- `desktop` 依赖 `core`
- `server` 依赖 `shared`
- `jassparser` 依赖 `shared`

## 源码布局

各模块使用自定义 `sourceSets.main.java.srcDirs = ["src/"]`，不是 Gradle 默认的 `src/main/java`：

```
core/src/...
desktop/src/...
```

`fdfparser` 与 `jassparser` 额外把 `build/generated-src` 加入主源码集。两个 parser 模块的语法文件在各自的 `antlr-src/` 下。`shared` 额外把 `proto/` 加入 proto 源码集、把 `build/generated/sources/proto/main/java` 加入主 Java 源码集，生成源码不入库。

## 第三方依赖

- `core`：LibGDX（gdx / box2d / freetype）、Guava、commons-compress，以及 `jars/` 下的本地 jar（BLP ImageIO 插件、Gson、`dds-1.0.0.jar`）
- `desktop`：gdx 后端（lwjgl）、natives、Guava、commons-compress，`jars/` 本地 jar 由 `core` 的 `api files(...)` 传递
- `shared`：log4j2、Netty（`netty-codec-base` / `netty-transport` 4.2.21.Final）、`protobuf-java` 4.36.2、protoc 生成插件
- `server`：Gson（`jars/gson-2.10.jar`）、commons-codec
- 构建工具：Gradle 9.3.0 wrapper，JDK 25（可热更 Java 25 语法子集，见 `CODEBUDDY.md`）

详见 [ANTLR 工作流](../development/antlr-workflow.md) 与 [代码风格](../development/code-style.md)。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [运行联机服务器](../how-to/run-server.md)
- Reference → [CLI 参数](cli-arguments.md)
- Explanation → [架构总览](../explanation/architecture.md)
