# Design

## Context

现状约束（动机见 proposal.md）：

- `check_comment_language.py` 采用 37 个文件的受管白名单，只覆盖 v0.0.3 新增源码；`CODEBUDDY.md` 还写明"存量第三方转写文件的英文注释不追溯整改"。两者都不能满足"全部业务逻辑源码注释中文"的要求。
- 全量基线：`java_source_common.java_source_files()` 扫描到 4100 个手写 Java 文件（已排除 `build/generated-src`、带生成器头的 `SmashJassParser.java` / `SmashJassLexer.java` 与 protobuf 生成源码）；其中 662 个文件有自然语言英文注释，共 4670 行 / 3903 条唯一文本；3351 个文件无任何注释；`tools/` 下 14 个 Python 脚本无自然语言英文注释。
- Java 门禁 `check_java_hotswap_shape.py` / `check_java_size.py` 把注释从有效行中剔除；`check_copyright.py` 检查前 30 行内的版权关键词；`check_encoding.py` 按 `git ls-files` 白名单检查编码基线。
- 项目历史（v0-0-2c）采用"全量硬门禁 + 分批整改、每批 `./gradlew build` + `check_all.py`"的模式，整改期间 CI 阻断是可接受的。

## Goals / Non-Goals

**Goals:**

- 门禁从白名单改为全量扫描，判定自然语言注释必须为简体中文，且对生成源码、版权/许可声明、Javadoc 结构行有明确豁免。
- 把 4670 行自然语言英文注释改写为中文，Python 脚本注释保持中文并由门禁防回归。
- 规范文本、贡献者细则、delta spec、门禁与 CI 完全同源。

**Non-Goals:**

- 不整改生成源码、protobuf/ANTLR/Bison/JFlex 输出、开源许可与版权声明注释、Javadoc 标签行与纯符号分隔线。
- 不给 3351 个原本无注释的文件凭空新增注释（只统一"已有注释"的语言）。
- 不改任何代码逻辑、协议定义、提交信息规范、CI workflow 结构，不动 `docs/` 中文文档的运行输出规则。

## Decisions

### D1 全量扫描 + 三层豁免

`check_comment_language.py` 的文件集合改为：`java_source_common.java_source_files(root)`（自带生成源码排除）+ `tools/` 下 `*.py`（排除 `__pycache__`）。判定前按顺序豁免：
1. 前 30 行内含版权/许可关键词（copyright、license、licensed、agpl、gpl、apache、mit、redistribution、warranty、all rights reserved）的注释行整体跳过；
2. 生成器头文件由 `java_source_files` 排除，不进入集合；
3. 非自然语言行跳过：纯符号/空白、Javadoc 标签语法（`@param`、`@return`、`@throws`、`@since`、`@author` 等仅标签+标识符）、代码片段行（含 `;`、`{`、`}`、`()` 等且不足两个英文单词）。

只有"含至少两个 ASCII 单词且不含汉字"的注释行会被判为英文注释并报错，诊断带文件与行号。这样既满足"所有业务注释中文"，又不会把 5516 行里的结构符号、版权头、IDE 生成的 Javadoc 标签误判成需要翻译的自然语言。

### D2 分批翻译映射，只替换注释文本

3903 条唯一英文注释按"出现频次 + 所属包"分批生成 `英文文本 → 中文文本` 映射（一次性数据放临时目录，不入库），由临时 Python 工具按 `_comments()` 提取的 `(行号, 文本)` 逐行替换：仅改写注释文本内容，保留 `//` / `/* */` 分隔符、缩进与代码行，不改字符串字面量。每批完成后运行 `./gradlew build` 与 `python tools/check_all.py`，确认门禁报出的剩余英文注释数下降且编译不回归。重复文本只翻译一次，映射覆盖全部唯一文本后门禁归零。

### D3 规范与门禁同源

`CODEBUDDY.md`（单一权威）、贡献者细则、`repository-conventions` / `repository-checks` 的 delta spec 同步表述"全部手写源码注释用简体中文、运行时输出用英文"与 D1 的豁免口径；删除上一轮引入的"受管清单登记"要求。新门禁由 `check_all.py` 自动发现，因此 CI 的 `conventions` 与 `verify-windows` 自动获得全量检查，无需改 workflow。

### D4 真红与回滚

`_self_test()` 扩展为覆盖全量判定口径（英文自然注释报错、中文注释通过、版权头豁免、Javadoc 标签豁免、符号行豁免、字符串字面量不误判、生成源码不进入集合）。整改期间的回滚点是"仅注释文本变化"，必要时用 `git diff` 逐批核对；不含数据迁移。

## Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | 注释语言仍由单一脚本负责；翻译映射是临时数据，不成为长期模块。 |
| OCP | 是 | 扩展检查覆盖面靠修改文件集合与豁免规则，不改 `check_all.py` 或 Java 门禁判定逻辑。 |
| LSP | 否 | 无类型层次变化。 |
| DIP | 是 | 门禁依赖 `java_source_files` 抽象与 `run(root)` 契约，不依赖具体平台。 |
| ISP | 是 | `(errors, notes)` 契约不变。 |
| LoD | 是 | 只读取受检文件自身内容，不深入其它检查内部状态。 |
| CARP | 是 | 注释提取以独立函数组合实现，无框架继承。 |

原则层不得放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头；本变更只改注释文本与静态检查。

## Risks / Trade-offs

- [4670 行 / 3903 条唯一注释的中文改写工作量大，质量依赖分批人工核对] → 按频次与包分批、每批编译与门禁复检，重复文本只处理一次，映射只替换注释行。
- [门禁全量后整改期间 `check_all.py` 与 CI 持续 FAIL] → 沿用 v0-0-2c 的"全量硬门禁 + 分批整改"模式，tasks 记录每批剩余数。
- [豁免规则可能漏掉版权头变体] → 关键词表与 `check_copyright.py` 口径一致（前 30 行），自测覆盖该场景。
- [中文注释触发编码基线或 Java 门禁误判] → 注释被 Java 门禁从有效行中剔除；改后文件保持 UTF-8 无 BOM / LF / 末尾换行 / 无行尾空格，由 `check_encoding.py` 白名单覆盖的文本文件与 `check_all.py` 复核。
