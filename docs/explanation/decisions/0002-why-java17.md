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

## 修订（2026-12-06）

**状态**：本节只追加修订结论，上文背景 / 决策 / 后果 / 备选方案为 Java 17 时期的原始记录，一律不改。

编译与运行 JDK 已随构建工具链升级为 **25**（六个模块 `sourceCompatibility = JavaVersion.VERSION_25`、Gradle 9.3.0）。用户拍板「Java 8 太老」，源码语法基线放宽为**可热更 Java 25 语法子集**：允许编译期擦除或只影响方法体/常量池的语法（`var`、文本块、`instanceof` 模式匹配、灵活构造器体），禁止一切声明新类型、生成合成成员或改变类 schema 的语法（record、sealed、紧凑源文件与实例 main、模块导入、lambda、方法引用、嵌套类、任何 switch、预览特性）。判据是 Arthas `retransform` 底层 `Instrumentation#retransformClasses` 只允许替换已加载类的方法体；H1/H2/H3/H4 与 2000/200 有效行红线**继续严格遵守**，单一权威为 `CODEBUDDY.md` 的「Java 源码与架构原则」小节。

- 被否备选：全面使用 Java 25 语法（违反「不能热更的新语法禁止使用」，已否决）；维持仅 Java 8 语法（用户认为太老，已否决）；只补 record 门禁而不改口径（sealed 与紧凑源文件仍会漏，已否决）。
- 后果：可用语法扩大但仍受热更形态硬门禁约束；本修订**不做**存量手写 Java 文件的语法迁移，是否采用允许的子集语法由后续各 change 决定，并继续受 `check_java_format.py` 增量 ratchet 约束。
- 预览特性（如 JEP 507）一律禁止；方法/字段增删与签名变更、枚举值增删、`extends`/`implements` 变更仍是 patch/hotfix 发布的 retransform 阻断项，日常停服更新不受限。

## See also

- Explanation → [架构决策记录](README.md)
- Development → [构建与测试](../../development/build-and-test.md)
- Development → [代码风格](../../development/code-style.md)
