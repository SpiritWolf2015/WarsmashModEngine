# Proposal

## Why

本项目 4100 个手写 Java 文件至今没有代码格式规范与自动检测：`check_encoding.py` 的白名单不含 Java 源码，`docs/development/code-style.md` 声称「4 空格缩进」并列出四个并不存在的格式化配置文件，而实测 3931/4100 文件为 TAB 缩进。存量摸底显示 4055 文件含 TAB、2003 文件 import 顺序不合规、1562 文件单行语句无大括号、728 文件超 120 行宽、331 文件有行尾空白、222 文件用通配符 import、88 文件无末尾换行，因此全量硬门禁不可行，必须采用相对基线的增量门禁。参考项目 `java_last-war` 已用「规范文档 + 四处执行点 + CI 增量 ratchet」把这类机械分歧挡在 review 之外，本项目需要一套适配自身 Gradle / Python 标准库门禁体系的等价机制。

## What Changes

- 新增 `docs/development/java-code-format.md`（中文规范）：明确 TAB 缩进基线并禁用空格缩进、行尾空白与末尾换行、连续空行、120 行宽及例外、大括号、import 分组与通配符、命名、注释排版，以及增量收敛原则
- 新增根目录 `.editorconfig`：让 IDE 按 TAB 缩进、UTF-8、LF、末尾换行、无行尾空格对齐
- 修正 `docs/development/code-style.md`：「格式化配置」表格与实际文件不符、「4 空格缩进」与存量不符，并把第 10 条指向新规范
- 更新 `CODEBUDDY.md`、`docs/development/contributing.md`：把 Java 格式规范与门禁写入仓库权威说明与贡献检查清单
- 新增 `tools/checks/check_java_format.py`：仅用 Python 标准库，复用 `java_source_common.java_source_files` 的排除口径，按相对 `origin/main` 的变更文件（ratchet）检查可枚举格式规则，诊断与 notes 用英文、注释与 docstring 用中文，并实现内嵌自测
- `.github/workflows/ci.yml`：`conventions` job 增加显式的 Java 格式检查步骤并保留 `fetch-depth: 0`；`verify-windows` job 经 `check_all.py` 自动发现同一门禁，保证双平台同口径
- **BREAKING（流程层面）**：新增门禁后，相对基线有变更且格式不合规的 `.java` 文件会使 `python tools/check_all.py` 与 CI 失败；存量文件不受追溯整改

## Capabilities

### New Capabilities

- `java-source-format`: Java 源码的排版与命名约定、TAB 缩进基线、增量检测范围与生成源码排除口径。

### Modified Capabilities

- `repository-checks`: 「Local repository check suite」需把 Java 源码格式检查纳入覆盖清单，并要求增量基线、自测与双平台一致。

## Impact

- 门禁：`check_all.py` 自动发现新脚本，检查数由 12 增至 13；不改动 `check_encoding.py` 的白名单，避免 Java 文件的行尾空白被重复报错
- 规范：`CODEBUDDY.md`、`docs/development/code-style.md`、`contributing.md` 与新增规范页；两份 delta spec
- CI：`.github/workflows/ci.yml` 的 `conventions` job 显式步骤；`build` job 与 `verify-windows` job 不需要新增第三方依赖或 Gradle 插件
- 源码：不批量重写任何 Java 文件；仅相对基线有变更的文件需顺手收敛格式
- **模拟逻辑与锁步确定性**：本变更**不触及** `CSimulation`、技能、寻路、JASS 的语义、数值或控制流，不改 20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与 `postRunnable` 分布；门禁只做静态文本检查
- **War3 资产版本**：**不影响**支持范围，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）
- **依赖与版权**：不引入任何第三方框架或 Gradle 插件；不改动任何文件头部的版权声明，`check_copyright.py` 必须继续通过
