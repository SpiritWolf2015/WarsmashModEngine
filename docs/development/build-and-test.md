---
title: 构建与测试
last_updated: 2026-12-04
status: stub
---

# 构建与测试

> 占位文档。以下内容为写作提纲。

## 要覆盖的要点

- 全项目编译 `./gradlew build`；快速编译 `./gradlew classes`
- 运行 `desktop:runGame` / `runViewer` / `debug`
- 测试现状：唯一 JUnit 5 测试 `core/test/com/etheller/warsmash/util/QuadtreeTest.java`
- 由于没有 `testImplementation` 和 `sourceSets.test`，测试默认不会编译运行
- 启用测试的配置片段：

```gradle
sourceSets.test.java.srcDirs = ["test/"]
dependencies {
    testImplementation "org.junit.jupiter:junit-jupiter:5.10.2"
}
test { useJUnitPlatform() }
```

- 运行单个测试：`./gradlew core:test --tests com.etheller.warsmash.util.QuadtreeTest`
- Windows 用 `gradlew.bat`

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建发布版镜像](../how-to/build-release.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [架构总览](../explanation/architecture.md)
