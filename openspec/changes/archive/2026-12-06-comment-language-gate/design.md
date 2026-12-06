# Design

## Context

现状约束（动机见 proposal.md）：

- `CODEBUDDY.md:113` 与 `openspec/specs/repository-conventions/spec.md` 的「Comment and runtime output languages」把中文注释限定在 `tools/` 下检查脚本 / repository tooling；`docs/` 中文文档不受运行输出规则约束。
- `tools/checks/check_script_conventions.py` 只扫描 `tools/` 下 `*.py`，检查中文 module docstring、函数体内中文字符串常量、`shell=True` 等；`check_encoding.py` 只检查编码基线；Java 门禁只查结构与规模。因此 `.proto` 与 Java 源码的注释语言没有任何可执行门禁。
- v0.0.3 新增 3 个 `.proto`（11 行英文注释）与 34 个 Java 文件（无注释）；存量 4000+ 手写 Java 文件含大量第三方转写版权头与英文注释，不能全量改判。
- `check_all.py` 自动发现 `tools/checks/check_*.py` 并调用 `run(root) -> (errors, notes)`，CI 的 `conventions` job 与 `verify-windows` 都以此为唯一入口；检查脚本约定要求中文 docstring、英文诊断、只用标准库且跨平台。

## Goals / Non-Goals

**Goals:**

- 把"新增/修改源码注释用简体中文、运行时输出用英文"写成明确的规范文本与可执行门禁，覆盖 `.proto` 与受管新增 Java 源码。
- 整改 v0.0.3 新增文件的注释，让新门禁真红可复现、双平台结果一致、CI 自动纳入。
- 以白名单口径处理存量例外，不改动转写文件的英文版权头与既有英文注释。

**Non-Goals:**

- 不整改存量 Java 源码的英文注释，不改动任何代码逻辑或协议定义。
- 不新增平台专属脚本、不引入第三方 Python 依赖、不改 CI workflow 结构。
- 不把 `docs/` 中文文档纳入运行输出语言规则。

## Decisions

### D1 采用"受管新增源码清单"口径

`check_comment_language.py` 内嵌受管清单：`shared/proto/*.proto` 全部纳入；Java 侧列出 v0.0.3 新增的源码目录与文件前缀（`shared/src/.../networking/codec/`、`.../networking/transport/`、`shared/test/`、`server/test/`、`server/src/.../uberserver/Lobby*`、`core/src/.../uberserver/LobbyClientBootstrap.java`）。清单内文件要求：注释必须含简体中文，且每个 Java 文件至少有一条中文注释。清单外的存量文件不检查，避免 4000+ 文件误报。这与 `check_encoding.py` 以 `git ls-files` 白名单落地、2b「先白名单避免误报」的既有做法一致；未来新增源码目录需把前缀加入清单（由检查的 notes 报告受管文件数，便于审阅）。

### D2 轻量注释提取而非完整词法分析

逐行状态机处理 `//`、`/* */`、字符串与字符字面量：把字面量内容替换为空格后提取注释文本，避免把英文字符串（如日志文本）误判为英文注释。只判断注释文本是否含中日韩统一表意文字范围内的汉字（`[\u4e00-\u9fff]`）；纯符号/代码行不算注释。该实现只用 Python 标准库，Windows 与 Linux 行为一致。

### D3 真红自测与 CI 自动发现

脚本自带 `_self_test()`（由 `run()` 每次调用前执行），覆盖：英文注释报错、无中文注释报错、中文注释通过、字符串字面量不被当注释、生成源码与清单外文件不误报；另在集成验证中临时注入一条英文注释使 `check_all.py` 非零并恢复。`check_all.py` 自动发现新脚本，因此新门禁同时进入 CI 的 `conventions` 与 `verify-windows`，无需改 workflow。

### D4 规范文本同源

`CODEBUDDY.md`（单一权威）、贡献者细则与 `repository-conventions` / `repository-checks` 的 delta spec 同步表述：`tools/` 检查脚本 + 新增/修改源码注释用简体中文，运行时诊断/日志/notes/状态/摘要用英文，存量转写文件的英文注释不追溯整改。规范制品改动通过本次 change 的 delta spec 管理，归档时合并进 `openspec/specs/`。

## Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | 新脚本只负责注释语言；编码、脚本约定、Java 形态与规模仍由各自脚本负责。 |
| OCP | 是 | 扩展检查覆盖面靠新增 `check_*.py` 与受管清单前缀，不改 `check_all.py` 或其它检查的判定逻辑。 |
| LSP | 否 | 无类型层次或可替换实现的变化。 |
| DIP | 是 | 新脚本依赖 `run(root)` 契约与文件路径抽象，不依赖具体 CI 平台或外部 CLI。 |
| ISP | 是 | 检查入口的 `(errors, notes)` 契约不变，新脚本不要求其它检查提供额外接口。 |
| LoD | 是 | 脚本只读取受管文件自身内容，不深入其它检查的内部状态。 |
| CARP | 是 | 注释提取以独立小函数组合实现，不引入框架继承。 |

原则层不得放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头；本变更只改注释文本与静态检查，不触碰这些硬约束。

## Risks / Trade-offs

- [受管清单需人工维护，未来新增目录可能漏检] → notes 报告受管文件数，且规范文本与贡献者细则明确"新增源码目录需登记"；后续可演进为自动增量判定。
- [汉字判定可能把中文标点或日文汉字误当作中文注释] → 只要求注释含汉字即可，属于宽松正向判定，不产生误报；英文注释判定依赖"无任何汉字"。
- [字符串字面量含中文被误判] → D2 的词法清理先把字面量替换为空格，自测覆盖该场景。
- [注释改动触碰 Java 门禁] → 注释被两个 Java 门禁从有效行中剔除，改动后仍需 `check_all.py` 与 `./gradlew build` 全绿。
