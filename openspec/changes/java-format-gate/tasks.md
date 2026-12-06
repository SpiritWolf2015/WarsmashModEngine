# Tasks

## 1. 规范文本与 IDE 配置

- [x] 1.1 新增 `docs/development/java-code-format.md`：按 `writing-docs.md` 的 front matter 与四向 See also 写中文规范，覆盖 TAB 缩进基线、禁用空格缩进、行尾空白/末尾换行/连续空行、120 行宽与例外、大括号、import 分组与通配符、命名、注释紧贴、增量收敛原则；验证 `python tools/check_all.py` 的 `check_doc_links` 与 `check_encoding` 通过
- [x] 1.2 修正 `docs/development/code-style.md` 的「格式化配置」表格与「4 空格缩进」过时描述，并新增根目录 `.editorconfig`（`indent_style = tab`、UTF-8、LF、末尾换行、去行尾空格）；验证 `check_encoding` 与 `check_doc_links` 通过
- [x] 1.3 更新 `CODEBUDDY.md` 的仓库校验小节与 `docs/development/contributing.md` 检查清单，写明格式规范、门禁口径与豁免；验证 `python tools/check_all.py` 全绿且文档链接无死链

## 2. 门禁实现

- [x] 2.1 新增 `tools/checks/check_java_format.py` 骨架：中文 docstring/注释、英文诊断与 notes，`run(root)` 接口，复用 `java_source_common.java_source_files` 的范围，`--base` 与 `CHECK_JAVA_FORMAT_BASE` 解析基线、用 `git diff --name-only` 取变更 Java 文件并取交集，无基线或无变更时返回 `SKIP:`；验证 `python tools/checks/check_java_format.py --base origin/main` 输出 SKIP 或文件数且 `check_all.py` 自动发现为 13 项
- [x] 2.2 实现 TAB 缩进基线规则：用 `clean_java()` 排除注释与字面量后判定非空行缩进前缀含空格即报错；验证 `python tools/checks/check_java_format.py` 的自测真红通过且 `check_script_conventions.py` 通过
- [x] 2.3 实现其余可枚举规则与例外（行尾空白、末尾换行、连续空行、120 行宽及长字符串/URL/package/import 例外、通配符与未使用 import、import 分组顺序、命名、控制语句大括号、Javadoc 与元素间空行），CRLF 先归一化为 LF；验证 `./gradlew build` 与 `python tools/check_all.py` 通过
- [x] 2.4 扩展内嵌自测：每条规则各有一组通过与一组失败样本，另覆盖生成源码排除、字面量不误判、SKIP 口径；验证 `python tools/check_all.py` 的 `check_script_conventions` 与 `check_java_format` 均 PASS

## 3. CI 流水线与真红验证

- [x] 3.1 在 `.github/workflows/ci.yml` 的 `conventions` job 增加显式 `Run Java source format gate (ratchet origin/main)` 步骤并保留 `fetch-depth: 0` 的说明注释；验证 YAML 可解析、`check_encoding` 通过，且 `verify-windows` job 经 `check_all.py` 自动覆盖同一脚本
- [x] 3.2 做真红注入：临时在一个相对基线有变更的 Java 文件注入空格缩进或行尾空白，运行 `python tools/check_all.py` 确认 `[FAIL] check_java_format` 且诊断含文件与行号，恢复后确认基线数值不变；验证 `git status --porcelain` 无残留
- [x] 3.3 按 CI 顺序复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`，验证全绿且 `git status --porcelain` 无意外未跟踪产物

## 4. 规格场景复现

- [x] 4.1 对照两份 delta spec 逐条复现场景：TAB 缩进通过、空格缩进报错、字面量不误判、干净变更文件通过、注入格式缺陷报错、长字符串例外、只检查变更文件、基线不可用 SKIP、变更文件缺陷 FAIL、生成源码排除、自测与双平台同口径、`check_script_conventions` 不回归；验证每个场景有对应检查或可观察输出

## Workflow follow-up

- 归档前确认 `openspec/specs/` 已反映最终规范；本次 change 的 `java-source-format` 为新增 capability，`repository-checks` 的 delta 为 MODIFIED 且需保留现有全部场景。
