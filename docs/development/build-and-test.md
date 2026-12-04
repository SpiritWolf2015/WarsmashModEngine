---
title: 构建与测试
last_updated: 2026-12-04
status: complete
---

# 构建与测试

## 常用命令

所有命令在项目根目录执行。Windows 用 `gradlew.bat`，Linux/macOS 用 `./gradlew`。

```bash
./gradlew build                 # 全项目编译
./gradlew desktop:runGame       # 运行游戏
./gradlew desktop:runViewer     # 运行 MDX 模型查看器
./gradlew desktop:debug         # 带调试器启动游戏
./gradlew desktop:runtime       # 构建发布镜像 → desktop/build/image
./gradlew desktop:dist          # 打包单 jar
./gradlew server:run            # 运行 WarsmashServer
```

Windows 根目录的 `welaunch.bat` 等价于 `gradlew.bat desktop:runGame -Pargs="%*"`，可双击带参启动。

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

注意 `core/build.gradle` 已设置 `[compileJava, compileTestJava]*.options*.encoding = 'UTF-8'` 与 `sourceCompatibility = 1.17`，与上述配置不冲突。

## 构建前提

- JDK 17
- 根目录 `jars/`（BLP 图像插件、Gson 等本地依赖）
- 网络可访问 Maven 仓库（首次构建）

## 生成代码

`fdfparser` 与 `jassparser` 的 ANTLR 生成代码在各自 `build/generated-src`。修改 `antlr-src/*.g4` 后 Gradle 自动重新生成；不要直接编辑生成目录。详见 [ANTLR 工作流](antlr-workflow.md)。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建发布版镜像](../how-to/build-release.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [架构总览](../explanation/architecture.md)
