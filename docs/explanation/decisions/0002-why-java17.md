---
title: 使用 Java 17 但只用 Java 8 语法
last_updated: 2026-12-04
status: accepted
---

# 0002 — 使用 Java 17 但只用 Java 8 语法

## 背景

项目依赖 LibGDX 1.12.1 与 Gradle 7.3.3，构建环境要求 Java 17。但部分代码转写自较老的开源项目，且需要兼顾旧工具链的可读性。

## 决策

运行时与编译目标使用 Java 17（`sourceCompatibility = 1.17`），但源码仅使用 Java 8 语法特性。

## 后果

- 正面：满足现代依赖与 Gradle 要求；源码对习惯 Java 8 的贡献者仍然友好。
- 负面：无法使用 Java 9+ 的语言特性（如 `var`、record、文本块）。

## 备选方案

- 全面使用 Java 17 语法 — 与转写代码的风格不一致，已否决。
- 降到 Java 8 — 不满足 LibGDX/Gradle 要求，已否决。

## See also

- Explanation → [架构决策记录](README.md)
- Development → [构建与测试](../../development/build-and-test.md)
- Development → [代码风格](../../development/code-style.md)
