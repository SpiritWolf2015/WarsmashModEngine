---
title: 构建与测试
last_updated: 2026-12-06
status: complete
---

# 构建与测试

## 工具链

项目使用 **JDK 25** 编译与运行，构建使用 **Gradle 9.3.0 wrapper**（`gradle/wrapper/gradle-wrapper.properties`）。`JAVA_HOME` 必须指向 JDK 25；可用 `./gradlew --version` 核对 Gradle 版本与 Launcher JVM。

Windows 用 `gradlew.bat`，Linux/macOS 用 `./gradlew`。所有命令在项目根目录执行。

6 个模块通过 `java { sourceCompatibility = JavaVersion.VERSION_25 }` 设置编译版本；Gradle 9 已移除 `JavaPluginConvention`，不能再在顶层写 `sourceCompatibility = 1.17`。源码使用 **可热更 Java 25 语法子集**（允许 `var`、文本块、`instanceof` 模式匹配、灵活构造器体；禁止 record、sealed、紧凑源文件、模块导入、lambda、switch 等结构生成型语法），以 `CODEBUDDY.md` 的「Java 源码与架构原则」小节为单一权威，由 `check_java_hotswap_shape.py` 的 H1/H2/H3/H4 强制。

## 常用命令

```bash
./gradlew build                 # 全项目编译
./gradlew desktop:runGame       # 运行游戏（工作目录 core/assets）
./gradlew desktop:runViewer     # 运行 MDX 模型查看器
./gradlew desktop:debug         # 带调试器启动游戏（JDWP 端口 5005）
./gradlew desktop:runtime       # 构建发布镜像 → desktop/build/image
./gradlew desktop:dist          # 打包单 jar → desktop/build/libs/warsmash-dist.jar
./gradlew server:run            # 运行 WarsmashServer
```

Windows 根目录的 `welaunch.bat` 等价于 `gradlew.bat desktop:runGame -Pargs="%*"`，可双击带参启动。

`desktop:runtime` 及 server 的 application 任务由 `org.beryx.runtime` **2.0.1** 插件提供；1.12.5 在 Gradle 9 / JDK 25 下会在 `desktop:jre` 失败（Groovy 4 移除了 `PluginDefaultGroovyMethods`）。

`desktop:dist` 产出含 assets 的 fat jar `warsmash-dist.jar`，与常规 `desktop-1.0.jar` 分开存放，避免 Gradle 9 的任务输出校验冲突。

## 测试现状

v0.0.3 起 `shared` 与 `server` 模块声明了 `testImplementation "org.junit.jupiter:junit-jupiter:5.10.2"`、`testRuntimeOnly "org.junit.platform:junit-platform-launcher"` 与 `sourceSets.test.java.srcDirs = ["test/"]`，并配置 `test { useJUnitPlatform() }`。`./gradlew build` 与 CI 的 build job 会运行这些测试（Protobuf 编解码往返、前后兼容、有序层重传、回合 barrier、大厅端到端流程）。

```bash
./gradlew :shared:test                                   # shared 模块全部测试
./gradlew :server:test                                   # 大厅端到端测试
./gradlew build                                          # 全项目编译 + 测试
```

`shared/build.gradle` 里 `compileJava.dependsOn "generateProto"` 保证 protoc 生成源码先于编译。

`core/test/com/etheller/warsmash/util/QuadtreeTest.java` 仍是历史遗留测试，位于 `core/test/` 而非 Gradle 默认的 `src/test/java`，且 `core` 未配置 `sourceSets.test` 与 JUnit 依赖，因此**默认不会运行它**。若要单独启用，在 `core/build.gradle` 末尾加入：

```gradle
sourceSets.test.java.srcDirs = ["test/"]
dependencies {
    testImplementation "org.junit.jupiter:junit-jupiter:5.10.2"
}
test { useJUnitPlatform() }
```

然后 `./gradlew core:test --tests com.etheller.warsmash.util.QuadtreeTest`。

## 日志

启动与运行日志统一经由 log4j2，配置在 `shared/resources/log4j2.xml`（ConsoleAppender + RollingFileAppender）。`DesktopLauncher` 不再用 `System.setOut/setErr` 重定向标准流。

- 默认启动：控制台输出，同时写入工作目录下的 `Logs/warsmash.log`（按大小滚动）
- `-nolog`：切换到 `log4j2-console.xml`，只输出到控制台，不创建日志文件
- 可用 JVM 参数 `-Dwarsmash.log.level=<级别>` 调整根级别、`-Dwarsmash.log.dir=<目录>` 调整日志目录

```bash
./gradlew desktop:runGame -Pargs="-window -nolog"
```

## 构建前提

- JDK 25（`JAVA_HOME` 指向该版本）
- Gradle 9.3.0 wrapper（随仓库提供，无需单独安装 Gradle）
- 根目录 `jars/`（BLP 图像插件、Gson 等本地依赖）
- 网络可访问 Maven 仓库（首次构建需下载依赖）

## 生成代码

`fdfparser` 与 `jassparser` 的 ANTLR 生成代码在各自 `build/generated-src`。修改 `antlr-src/*.g4` 后 Gradle 自动重新生成；不要直接编辑生成目录。Gradle 9 下由 `compileJava.dependsOn generateGrammarSource` 显式保证生成先于编译。详见 [ANTLR 工作流](antlr-workflow.md)。

`shared/proto/` 的 `.proto` 由 `com.google.protobuf` 插件（`protobuf-gradle-plugin` 0.10.1）调用固定版本 `protoc`（与 `protobufVersion` 一致）生成 Java 源码到 `shared/build/generated/sources/proto/main/java`。生成源码带生成器头、不入库，按仓库约定排除在 `check_java_hotswap_shape.py` / `check_java_size.py` 之外；`.proto` 定义由 `check_proto.py` 的基线与 `check_protocol.py` 的文档表格校验，见 [网络消息协议](../reference/network-protocol.md)。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建发布版镜像](../how-to/build-release.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [架构总览](../explanation/architecture.md)
