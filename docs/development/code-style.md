---
title: 代码风格
last_updated: 2026-12-04
status: complete
---

# 代码风格

## 硬性规则

1. **Java 17 编译，但只用 Java 8 语法** — 见 [ADR 0002](../explanation/decisions/0002-why-java17.md)。不要使用 `var`、record、文本块等 Java 9+ 特性。
2. **UTF-8 编码** — `core/build.gradle` 与两个 parser 模块均已设置 `[compileJava, compileTestJava]*.options*.encoding = 'UTF-8'`。
3. **保留版权声明** — 大量代码转写自外部项目，修改时保留文件头部的原始版权声明。见 [ADR 0001](../explanation/decisions/0001-agpl-license.md)。
4. **不要编辑生成代码** — `build/generated-src` 由 ANTLR 自动生成。

## 源码布局

各模块使用自定义源码目录，不是 Gradle 默认的 `src/main/java`：

```
<module>/src/...
```

两个 parser 模块额外把 `build/generated-src` 加入主源码集。

## 格式化配置

仓库根目录提供：

| 文件 | 用途 |
|---|---|
| `.clang-format` | C/C++ 风格配置（项目内 C 相关代码） |
| `.editorconfig` | 通用编辑器配置 |
| `.rustfmt.toml` | Rust 代码配置 |
| `.pylintrc` | Python 代码配置 |

Java 侧没有引入自动格式化器，保持与既有代码一致的 4 空格缩进与换行风格。

## 命名

- 包名全小写
- 类名 PascalCase
- 方法/变量 camelCase
- 常量 UPPER_SNAKE_CASE

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建发布版镜像](../how-to/build-release.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [架构决策记录](../explanation/decisions/README.md)
