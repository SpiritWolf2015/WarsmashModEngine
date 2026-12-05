# Proposal

## Why

项目当前锁定在 Gradle 7.3.3 + Java 17，这是路线图中所有后续工作的地基阻塞项：Netty/Protobuf 迁移、测试基础设施、CI 流水线都依赖一个现代化的构建链。JDK 17 的 Gradle 支持已到生命周期末期，且项目在 Java 17 上常年出现依赖兼容性问题（XStream 强封装、ANTLR 4.7 生成代码）。现在升级可以为 Phase 0 其余阶段扫清障碍。

本变更**不触及模拟逻辑或锁步确定性**，也不改变支持的 War3 资产版本（1.22–1.32.10；不支持 1.33+ 模型、不支持 Lua）。

## What Changes

- 将 Gradle wrapper 从 7.3.3 升级到 9.3.x
- 将编译与运行 JDK 从 17 升级到 25，6 个模块的 `sourceCompatibility` 同步更新（源码仍保持 Java 8 语法）
- 处理 `org.beryx.runtime` 1.12.5 插件在 Gradle 9 / JDK 25 下的兼容性：优先升级插件，不兼容则移除 `desktop:runtime` / `server:dist` 相关任务或改用 jlink 官方方案（**BREAKING**：`desktop:runtime` 任务可能消失）
- 验证 ANTLR 4.7 生成的代码在 JDK 25 下可编译
- 验证 LibGDX 1.12.1 / LWJGL native、XStream 1.4.19 强封装在 JDK 25 下可运行，必要时增加 `--add-opens`
- 更新 `docs/development/build-and-test.md` 与 `docs/development/jdk25-migration.md`，使其反映新的构建要求

## Capabilities

### New Capabilities

- `build-toolchain`: 项目构建链对 JDK 25 / Gradle 9.x 的兼容性、可用任务、以及运行时的 JDK 要求。承载"如何构建、用哪个 JDK、哪些 Gradle 任务可用"这类系统行为。

### Modified Capabilities

无（项目尚无已建立的 specs）。

## Impact

- 构建脚本：`gradle/wrapper/gradle-wrapper.properties`、根 `build.gradle`、`desktop/build.gradle`、`server/build.gradle` 及 4 个模块的小版本设置
- 依赖：`org.beryx.runtime` 插件、ANTLR 4.7、LibGDX 1.12.1、XStream 1.4.19
- 文档：`docs/development/build-and-test.md`、`docs/development/jdk25-migration.md`
- 开发者环境：需要安装 JDK 25；Windows 下 `gradlew.bat` 命令不变
