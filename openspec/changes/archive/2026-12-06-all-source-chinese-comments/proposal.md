# Proposal

## Why

上一轮 `comment-language-gate` 只处理了 v0.0.3 新增的 37 个受管文件，且 `CODEBUDDY.md` 明确写了"存量第三方转写文件的英文注释不追溯整改"。review 要求把范围扩展到**项目全部业务逻辑 Java 源码与全部 Python 脚本**：注释统一为简体中文，仅排除 protobuf/ANTLR/Bison/JFlex 等第三方自动生成代码、开源许可与版权声明注释，以及 Javadoc/符号结构行等非自然语言内容。全量统计的基线是 4100 个手写 Java 文件、662 个文件含自然语言英文注释、4670 行 / 3903 条唯一英文注释（Python 脚本为 0 行）。现有 `check_comment_language.py` 只有 37 个文件的白名单，覆盖不了全量，因此必须把门禁改成全量扫描并分批整改。

## What Changes

- 规范文本：`CODEBUDDY.md`、`docs/development/code-style.md`、`contributing.md`、`writing-docs.md` 把"新增/修改源码"扩展为"全部手写源码"，明确排除口径（生成源码、版权/许可声明、Javadoc 标签与纯符号结构行），删除"存量英文注释不追溯整改"的例外
- 门禁升级：`tools/checks/check_comment_language.py` 从 37 文件白名单改为全量扫描 `<module>/src/**/*.java` 与 `tools/**/*.py`（复用 `java_source_common.java_source_files` 的生成源码排除口径），判定自然语言注释必须含汉字；内嵌自测覆盖英文注释、中文注释、版权头豁免、生成源码豁免、字符串字面量不误判
- **BREAKING（流程层面）**：`python tools/check_all.py` 在整改完成前会持续 FAIL；按包/模块分批推进，每批 `./gradlew build` + 门禁复检
- 分批把 4670 行自然语言英文注释改写为简体中文，只改注释文本，不改任何代码逻辑、字段名、协议定义与许可声明
- 同步 `repository-conventions` 与 `repository-checks` 的 Requirements，使规范、门禁与文档同源

## Capabilities

### New Capabilities

无。

### Modified Capabilities

- `repository-conventions`: 「Comment and runtime output languages」需从"仅新增源码"扩展为"全部手写源码注释中文"，明确排除项，运行时输出仍为英文。
- `repository-checks`: 「Local repository check suite」需覆盖全量注释语言检查（不再按白名单抽样），并要求自测与双平台一致。

## Impact

- 源码：约 662 个手写 Java 文件仅注释文本变化，涉及 `core` / `shared` / `server` / `desktop` / `fdfparser` / `jassparser` 六个模块；Python 脚本内容不变但纳入全量门禁
- 门禁：`check_comment_language.py` 扫描范围与自测；`check_all.py` 自动发现，CI 的 `conventions` / `verify-windows` 无需改动
- 规范：`CODEBUDDY.md`、三页 `docs/development/`、两份 delta spec
- **模拟逻辑与锁步确定性**：本变更**不触及** `CSimulation`、技能、寻路、JASS 的语义、数值或控制流；只做注释文本等价改写，不改 20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与 `postRunnable` 分布；两个 Java 全量门禁把注释从有效行中剔除，结构/规模判定不变
- **War3 资产版本**：**不影响**支持范围，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）
- **AGPL 与版权头**：逐文件保留前 30 行内的原版权头与许可声明，转写文件的英文版权头不动；`check_copyright.py` 必须继续通过
