---
title: 构建与测试
last_updated: 2026-12-05
status: complete
---

# 构建与测试

## 工具链

项目使用 **JDK 25** 编译与运行，构建使用 **Gradle 9.3.0 wrapper**（`gradle/wrapper/gradle-wrapper.properties`）。`JAVA_HOME` 必须指向 JDK 25；可用 `./gradlew --version` 核对 Gradle 版本与 Launcher JVM。

Windows 用 `gradlew.bat`，Linux/macOS 用 `./gradlew`。所有命令在项目根目录执行。

6 个模块通过 `java { sourceCompatibility = JavaVersion.VERSION_25 }` 设置编译版本；Gradle 9 已移除 `JavaPluginConvention`，不能再在顶层写 `sourceCompatibility = 1.17`。源码仍保持 **Java 8 语法**（不使用 `var`、record、文本块、switch 表达式）。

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

仓库中唯一的 JUnit 5 测试是：

```
core/test/com/etheller/warsmash/util/QuadtreeTest.java
```

但当前**默认不会运行它**，原因有两个：

1. 全项目没有声明 `testImplementation` 依赖
2. 没有配置 `sourceSets.test`，而测试文件位于 `core/test/`，不是 Gradle 默认的 `src/test/java`

## 启用测试

在 `core/build.gradle` 末尾加入：

```gradle
sourceSets.test.java.srcDirs = ["test/"]
dependencies {
    testImplementation "org.junit.jupiter:junit-jupiter:5.10.2"
}
test { useJUnitPlatform() }
```

然后：

```bash
./gradlew core:test                                        # 运行全部测试
./gradlew core:test --tests com.etheller.warsmash.util.QuadtreeTest   # 运行单个测试
```

注意 `core/build.gradle` 已设置 `[compileJava, compileTestJava]*.options*.encoding = 'UTF-8'` 与 `java { sourceCompatibility = JavaVersion.VERSION_25 }`，与上述配置不冲突。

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

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建发布版镜像](../how-to/build-release.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [架构总览](../explanation/architecture.md)
