---
title: 代码风格
last_updated: 2026-12-06
status: complete
---

# 代码风格

## 硬性规则

1. **JDK 25 编译，源码限于可热更 Java 25 语法子集** — 以 `CODEBUDDY.md` 的「Java 源码与架构原则」小节为单一权威；[ADR 0002](../explanation/decisions/0002-why-java17.md) 记录 Java 17 时期的原始决策及末尾修订段，编译版本升级见 [构建与测试](build-and-test.md)。允许 `var`、文本块、`instanceof` 模式匹配、灵活构造器体；禁止 record、sealed、紧凑源文件、模块导入、lambda、方法引用、嵌套类、任何 switch 与预览特性，H1/H2/H3/H4 由 `check_java_hotswap_shape.py` 强制。
2. **UTF-8 编码** — `core/build.gradle` 与两个 parser 模块均已设置 `[compileJava, compileTestJava]*.options*.encoding = 'UTF-8'`；入库文本文件还须无 BOM、LF 行尾、末尾换行、无行尾空格，见 [贡献指南](contributing.md)。
3. **保留版权声明** — 大量代码转写自外部项目，修改时保留文件头部的原始版权声明。见 [ADR 0001](../explanation/decisions/0001-agpl-license.md)。
4. **不要编辑生成代码** — `build/generated-src` 由 ANTLR 自动生成。
5. **工具脚本约定** — `tools/` 下检查脚本只用 Python 标准库且跨平台（`sys.executable`、`shutil.which()`、`os.pathsep`、`subprocess` 列表形式），注释与 docstring 用中文、运行时输出用英文，不得新增平台专属脚本承载检查逻辑；提交信息描述需含中文。权威说明见根目录 `CODEBUDDY.md`。
6. **注释语言** — 全部手写源码（Java、`.proto`、`tools/` 下 Python 脚本）的自然语言注释用简体中文，运行时日志与检查脚本诊断、notes、状态行、摘要用英文；第三方自动生成源码、开源许可与版权声明注释、Javadoc 标签与纯符号结构行豁免。由 `check_comment_language.py` 全量检查，`check_all.py` 自动发现。
7. **JVM 热更友好结构（H1/H2/H3）** — 每个 `.java` 恰好一个顶层类型，禁止嵌套类/接口/枚举/注解、局部类与匿名内部类；禁止 lambda 与方法引用；禁止任何 `switch` 语法（箭头/冒号、enum/int/String、语句/表达式一律禁）。替代写法见 [架构设计原则](architecture-principles.md) 与 `CODEBUDDY.md`。生成源码与 `build/generated-src` 等构建产物不纳入门禁。
8. **源规模红线** — 单类 ≤2000、单方法 ≤200 有效行；有效行只剔除注释与空行，字符串/文本块内容与 `import`/`package` 行算代码；阈值严格大于才违规。由 `python tools/check_all.py` 全量硬门禁判定。
9. **架构原则** — agent 写代码与 PR 评审遵循 SRP/OCP/LSP/DIP/ISP/LoD/CARP，提交前按 [架构设计原则](architecture-principles.md) 的检查表自查；原则不得放宽热更结构、规模红线与 20 Hz 锁步确定性。
10. **Java 格式规范** — 手写 Java 源码按 [Java 代码格式规范](java-code-format.md) 排版：TAB 缩进、120 行宽、K&R 大括号、import 分组与命名等；`tools/checks/check_java_format.py` 只对相对 `origin/main` 有变更的文件做增量门禁，改动到哪个文件就收敛哪个文件。
11. **AOT 友好形态** — [GraalVM Native Image AOT 产物](../../CODEBUDDY.md) 走封闭世界静态分析：H1 一文件一主体、H2 无 lambda 与方法引用、H3 无 switch、H4 无结构生成型语法恰好降低静态分析的不确定性，**不需要为 AOT 放宽或改写上述任何规则**。反射、JNI、资源与 ServiceLoader 目标须版本化登记在 `META-INF/native-image/...`；新增字段 / 类型可能需同步 reachability metadata，由 `check_native_image_config.py` 校验。源码仍严格符合 JVM 热更规范，native 产物上热更 / APM 不可用只是产物属性；详见 [ADR 0003](../explanation/decisions/0003-graalvm-native-image.md)。

## 源码布局

各模块使用自定义源码目录，不是 Gradle 默认的 `src/main/java`：

```
<module>/src/...
```

两个 parser 模块额外把 `build/generated-src` 加入主源码集。

## 格式化配置

仓库根目录只提供 `.editorconfig`（通用编辑器配置：`indent_style = tab`、UTF-8、LF、末尾换行、去行尾空格）。仓库并未提供 `.clang-format`、`.rustfmt.toml`、`.pylintrc`，也没有引入 Spotless / Checkstyle / Eclipse formatter 等 Java 自动格式化器。

Java 侧以 TAB 缩进为基线（实测绝大多数存量文件如此），不用 4 空格缩进；可枚举排版规则由 `tools/checks/check_java_format.py` 增量检查，详见 [Java 代码格式规范](java-code-format.md)。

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
