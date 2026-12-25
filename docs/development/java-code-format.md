---
title: Java 代码格式规范
last_updated: 2026-12-25
status: complete
---

# Java 代码格式规范

本文规定手写 Java 源码的排版与命名约定，以及 `tools/checks/check_java_format.py` 的门禁口径。权威摘要见根目录 `CODEBUDDY.md` 的「仓库校验与工具脚本约定」，流程见 [贡献指南](contributing.md)。

## 适用范围与增量收敛

- 范围：各模块 `<module>/src/**/*.java` 的手写源码；`build/generated-src`、其它构建产物以及带生成器头的第三方生成源码（ANTLR/Bison/JFlex/protobuf 输出、`SmashJassParser.java`、`SmashJassLexer.java`）排除。手写源码注释里出现 "auto-generated" 字样不构成豁免。
- 门禁是**增量 ratchet**：只检查相对基线 `origin/main` 有变更的手写 Java 文件，存量文件的既有缺陷不追溯整改，也不做一次性「格式基线 commit」。
- 原则：**改动到哪个文件就收敛哪个文件**。修改一个存量文件时，顺手把该文件的下列规则全部补齐；不得因为存量缺陷普遍而把新缺陷带进变更文件。
- 结构性命名完整性（`MissingJavadocMethod` / `JavadocVariable` 一类）只作为 review 要求，不进门禁，避免与「只查变更文件」冲突；但**必要注释是强制 review 要求**，新增手写 Java 源码必须遵守下文「必要注释」，不得因门禁不检查而省略。

## 缩进

- **TAB 为缩进基线**：代码与续行一律用 TAB 字符缩进，缩进前缀不得含空格；续行追加 TAB，不设「续行空格宽度」。
- 字符串、字符字面量、注释与 Javadoc 内容里的空白不算缩进，门禁用词法清理后的行判定。
- 根 `.editorconfig` 声明 `indent_style = tab`，IDE 应据此对齐。

## 空白与行宽

- 行尾不得有空格或制表符；文件必须以**恰好一个**换行结尾（不多不少）。
- 连续空行不得超过两行。
- 单行不超过 **120** 字符。例外：`package` / `import` 行、含 URL 的行、以及含不可折行长字符串（日志模板、SQL、长常量 token）的行。
- 入库文本统一 UTF-8 无 BOM、LF 行尾；门禁读取后先把 CRLF 归一化为 LF，保证 Windows 与 Linux 同口径。

## 大括号

- 采用 K&R：`{` 与声明同行，不单独占一行；`}` 与 `else` / `catch` / `finally` 同行。
- `if` / `for` / `while` / `do` / `else` 的控制体**必须带大括号**，即使只有一条语句。

## import

- 禁止通配符导入（`import x.*;` 与 `import static x.*;`）。
- 禁止未使用的 import；Javadoc 的 `{@link ...}` / `@see` 引用算作使用。
- import 按分组排列并在组间留一个空行：`static` 组 → `java.` / `javax.` 组 → 其它组；组内按字典序升序，组号不得回退。

## 命名

- 包名全小写；类名 PascalCase；方法与变量 camelCase；`static final` 常量 UPPER_SNAKE_CASE。
- 命名只检查可用词法清理可靠判定的声明，完整语义命名由 review 负责。
- 既有的机械拆分类名 `JassNative<数字>_<PascalCase>` 与 `Jass2Anon<数字>` 是历史结构，由 `check_java_format.py` 的 `MECHANICAL_SPLIT_TYPE` 形态白名单豁免类型名判定；其它含下划线或小写开头的类名仍报 `FMT_NAMING`，逐次扩展豁免均须人拍板。
- 构造表达式 `new <Type>(` 不是方法声明，由 `check_java_format.py` 对 `METHOD_DECL` 匹配 `new` 前缀的窄豁免跳过方法名判定；其它含下划线或首字母大写的方法声明仍报 `FMT_NAMING`，逐次扩展豁免均须人拍板。

## 注释排版

- Javadoc 与行注释紧贴其描述的元素，中间不留空行；自然语言注释用简体中文（见 [代码风格](code-style.md) 第 6 条与 `check_comment_language.py`）。

## 必要注释

本节是新增/改写手写 Java 源码的**强制 review 要求**，与「注释语言」「注释排版」并列，不进机械门禁（沿用「结构性 Javadoc 完整性不进门禁」的口径，避免与增量 ratchet 冲突），由 subagent 角色定义、PR review 与提交前自查落实。

- **每个新增顶层类型必须有类级 Javadoc**，用简体中文一段话说明该类型的职责、行为约束或与其它类型的分工；单行 `/** 职责：……。 */` 即可，勿写「这是一个类」这类无信息量文字。
- **重要的 public / protected 方法（含构造器）应有 Javadoc**，说明用途、参数含义或副作用；`@Override` 方法、不言自明的 getter/setter、以及类级 Javadoc 已完整覆盖其行为的短方法可省略（与 Checkstyle `JavadocMethod` 的 `allowedAnnotations=Override`、Google Java Style Guide §7.3.1/§7.3.2 口径一致）。
- **实现注释解释「为什么」而非复述「是什么」**：仅在存在非显然的约束、近似行为边界、确定性/线程归属理由、字段单位或时序假设时补注释；禁止为凑数给每个字段/分支写重复标签。
- **近似行为必须留痕**：移植或复用其它实现时，若省略了原实现的语义（如召唤事件、反隐等级、暂停补偿），应在类级或方法级 Javadoc 中写明边界，不得让阅读者误以为行为已对齐。
- **与其它规则的关系**：注释语言仍由 `check_comment_language.py` 全量检查，注释紧贴元素仍由 `check_java_format.py` 的 `FMT_COMMENT_GAP` 检查；版权头规则见「注意事项」，转写文件前 30 行版权声明保留。

参考口径（2026-12-25 检索）：Netty [Developer guide](https://netty.io/wiki/developer-guide.html) 的 checkstyle/inspection profile 与「不引入新检查器警告」清单、Netty 提交 `e2d9665` 为 `LineBasedFrameDecoder` 等类补 Javadoc 说明「仅兼容 UTF-8/ASCII」这一隐含契约的做法、[Google Java Style Guide §7.3](https://google.github.io/styleguide/javaguide.html) 的「至少每个 public 类及 public/protected 成员有 Javadoc」与 §7.3.4「说明类或成员目的时用 Javadoc」、AOSP 面向贡献者的 Java 代码样式指南的「每个类和重要公开方法至少一句话说明用途」，以及 Checkstyle `JavadocType` / `JavadocMethod` 的默认豁免。本项目的中文注释、TAB 缩进与一文件一主体等硬约束优先于上述风格指南。

## 门禁口径

- 入口：`python tools/check_all.py` 自动发现检查脚本；也可单独运行 `python tools/checks/check_java_format.py --base origin/main`。
- 基线可由 `--base` 或环境变量 `CHECK_JAVA_FORMAT_BASE` 提供，默认 `origin/main`；用 `git merge-base` + `git diff --name-only` 取变更 Java 文件，再与 `java_source_common.java_source_files()` 的手写源码范围取交集。
- 基线不可解析或没有变更的 Java 文件时返回 `SKIP:` 且不阻断；CI 的 `fetch-depth: 0` 与显式 `--base origin/main` 保证 PR 场景始终有基线。
- 检查结果打印 `[PASS]` / `[FAIL]` / `[SKIP]` 与英文诊断（含文件与行号、规则标识）；任一 FAIL 即非零退出。
- 检查脚本只用 Python 标准库、跨平台，内含逐条规则的通过/失败样本自测；`conventions` 与 `verify-windows` 两个 CI job 跑同一入口，双平台同口径。
- 与 `check_encoding.py` 的分工：Java 文件的行尾空白与末尾换行由本门禁在增量范围内覆盖，编码白名单不扩到 `<module>/src`，避免同一缺陷产生两条诊断。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建发布版镜像](../how-to/build-release.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [架构决策记录](../explanation/decisions/README.md)
