# Design

## Context

见 proposal.md 的 Why。补充现状约束：

- `tools/check_all.py` 自动发现 `tools/checks/check_*.py` 并调用 `run(root) -> (errors, notes)`；现有 13 项检查全部是 Python 标准库脚本，`check_script_conventions.py` 强制中文注释与 docstring、英文运行时字符串、禁止平台专属脚本与 `shell=True`；`check_encoding.py` 的 `INCLUDED_PREFIXES` 为 `tools/`、`docs/`、`openspec/`、`.github/workflows/`、`shared/proto/`，`INCLUDED_FILES` 只有 `CODEBUDDY.md`。
- CI 已有三个 job：`conventions`（Ubuntu + Python 3.12）、`build`（Ubuntu + Temurin 25）、`verify-windows`（Windows + Python 3.12）；`conventions` 与 `verify-windows` 都跑 `python tools/check_all.py`，且 `actions/checkout` 均为 `fetch-depth: 0`。
- 本项目 `.codebuddy/` 目前只有随仓库提交的 `skills/` 目录，没有 `settings.json`、hook 或规则文件；`CODEBUDDY.md` 的「仓库校验与工具脚本约定」是仓库规范的单一权威。
- 参考项目 `rust_dazhang` 的三层强制为 `CODEBUDDY.md` 权限矩阵 + `CONTRIBUTING.md` 引用 + `openspec/config.yaml` context、`.codebuddy/settings.json` 的 `permissions.allow/deny` 与 `PreToolUse` hook `tools/guard_git_remote.py`、`tools/verify_all.py` 与双平台 CI；参考项目 `java_last-war` 只有随 Git 分发的规则文档与 `openspec/config.yaml` context，CI 不含边界专属检查。本项目已有统一入口与双平台 CI，缺的是规范文本、工具层拦截与一项「配置不被改坏」的机械门禁。

## Goals / Non-Goals

**Goals:**

- 形成一份可执行、随仓库分发的 Git 权限边界：本地 Git 操作归 AI、所有远端同步归程序员手动，且禁止间接形式。
- 工具层 `deny` 优先 + `PreToolUse` hook 正则兜底，与规范文本同口径。
- 一项与现有 13 项门禁同源、零第三方依赖、双平台一致的配置一致性检查，并由 CI 明确执行。
- 让 `CODEBUDDY.md`、`docs/development/contributing.md`、`openspec/config.yaml` 与门禁口径一致。

**Non-Goals:**

- 不引入第三方框架、Gradle 插件、Python 包或 Git hook 框架；不改动 Java 源码与构建配置。
- 不改动 20 Hz 锁步、渲染线程状态所有权、Java 热更结构门禁、源码规模门禁与 Java 格式门禁。
- 不扩展 `check_encoding.py` 的白名单到 `.codebuddy/`，避免把 `skills/` 下大量文件一次性纳入编码门禁。
- 不追溯改写历史提交、不改远端配置、不代程序员执行任何远端同步动作。

## Decisions

**D1 三层强制，映射到本项目既有体系。** 文档约定（`CODEBUDDY.md` 新小节 + `contributing.md` 引用 + `openspec/config.yaml` context）→ 工具层（`.codebuddy/settings.json` 的 `permissions.deny` 与 `PreToolUse` hook）→ 机械门禁（`tools/checks/check_git_boundary.py` 由 `check_all.py` 自动发现，CI 显式步骤 + Windows 自动覆盖）。依据：两个参考项目分别验证了「规则文档随 Git 分发」与「deny + hook + 统一入口」的可行性；本项目已有统一入口与双平台 CI，只需补一层配置一致性检查即可让规范本身可验证。代价是 `settings.json` 需在会话启动时加载，本次会话无法实测 hook 生效，用 stdin 注入 JSON 的方式做真红/真绿验证。

**D2 权限配置照抄已验证的形态，按本项目命令集调整。** `permissions.allow` 列本地 Git 操作与常用门禁命令（`git status/log/diff/show/blame/branch/add/commit/tag/stash/worktree`、`python tools/check_all.py`、`./gradlew`、`openspec` 等）；`permissions.deny` 覆盖 `git push`（含 `git push *`）、`fetch`、`pull`、`clone`、`submodule update`、`remote add/set-url/remove/rename/prune`、`gh pr/repo/release/issue`、`glab`，并禁止 `Edit(.git/**)` 与 `Edit(.codebuddy/settings.json)` 防止自改。`hooks.PreToolUse` 的 `matcher` 为 `^Bash$`，`command` 指向 `python tools/guard_git_remote.py`。依据：`deny` 优先级最高（`bypassPermissions` 也不能绕过），hook 正则兜底防止规则语法漏匹配；与参考项目一致可降低配置语法风险。

**D3 拦截脚本只用 Python 标准库并暴露可复用判定。** `tools/guard_git_remote.py` 从 stdin 读 hook JSON，取 `tool_input.command`，对 `BLOCKED_PATTERNS` 做 `re.IGNORECASE` 匹配，命中则输出 `hookSpecificOutput.permissionDecision: deny` 与英文理由；同时暴露 `is_blocked(command)` 供门禁 import 做自测。注释与 docstring 中文、运行时输出英文、无平台专属脚本、`subprocess` 不涉及。依据：`check_script_conventions.py` 会检查 `tools/` 下所有 Python 脚本；`java_source_common` 的既有模式证明「脚本内小函数 + 门禁复用」是本项目惯例。

**D4 门禁做静态配置一致性与真红自测。** `check_git_boundary.py` 校验：`CODEBUDDY.md` 含权限矩阵与「仅程序员手动」口径；`contributing.md` 与 `openspec/config.yaml` 引用该口径；`.codebuddy/settings.json` 可解析且 `allow`/`deny`/`hooks` 结构与必需条目齐全；`tools/guard_git_remote.py` 存在且被 hook 引用；每个禁止命令模式都同时出现在 `deny` 与拦截脚本的模式集合中；CI 的 `run` 步骤不含远端同步命令；`settings.json` 自身满足 UTF-8 无 BOM、LF、末尾换行、无行尾空格；CI 显式步骤存在。内嵌自测对每条禁止模式构造一条会拒绝的命令、对本地命令构造一条放行的命令，并覆盖「移除 deny 项 / 断 hook」的失败样本。诊断与 notes 英文并含文件路径。依据：规格要求「缺失、削弱或断线即 FAIL」与「通过/失败样本」；静态检查不依赖 Git 远端，双平台结果一致。

**D5 CI 可观察性与双平台同口径。** `conventions` 在检查入口之后新增 `Run Git operation boundary gate` 显式步骤，`verify-windows` 通过 `check_all.py` 自动发现跑同一脚本；保留 `fetch-depth: 0` 并在注释中说明完整历史用于增量门禁。依据：与 `java-format-gate` 已落地的做法一致，便于 CI 日志里单独看到该门禁结果。

**D6 不新增独立 docs 页。** 规范写入 `CODEBUDDY.md` 单一权威小节，`contributing.md` 只引用并更新检查清单与 CI 分层表，`openspec/config.yaml` context 增加一行与 java_last-war 等价的约束。依据：rust_dazhang 用 `CODEBUDDY.md` + `CONTRIBUTING.md` 引用而非另立规则文档；本项目 `writing-docs.md` 要求新文档有 front matter 与四向 See also，为一段权限矩阵新增整页文档不符合「单一权威」与最小改动原则。

**D7 不改 `check_encoding.py` 白名单。** `.codebuddy/settings.json` 的编码基线由新门禁在 D4 中覆盖；白名单保持原样，避免 `.codebuddy/skills/` 下大量文件被一次性纳入编码检查，也避免与 `check_git_boundary.py` 对同一文件重复诊断。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | 拦截脚本只做命令判定，门禁脚本只做配置一致性与自测，规范文本只做约定；互不重叠 |
| OCP | 是 | 拦截模式以数据表登记，门禁以规则列表登记；`check_all.py` 自动发现机制无需修改 |
| LSP | 否 | 不引入类型层次或可替换实现 |
| DIP | 是 | 门禁依赖 `run(root)` 抽象接口与文件内容，不假设具体工具或平台 |
| ISP | 是 | 新脚本只暴露 `run(root)` 与 `is_blocked(command)`，与其它检查脚本接口一致 |
| LoD | 是 | 只与仓库内文件、JSON 与拦截脚本的模式集合交互 |
| CARP | 是 | 以组合方式复用既有检查入口与脚本约定，不继承、不复制其它项目实现 |

以上原则**不放宽** Java 热更结构门禁、源码规模门禁、Java 格式门禁、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头。

## Risks / Trade-offs

- [`.codebuddy/settings.json` 的钩子语法与本机 CLI 版本不兼容，或需重启会话才加载] → 采用参考项目已验证的配置形态；门禁校验 JSON 可解析、matcher 与 command 路径存在；用 `echo '<hook json>' | python tools/guard_git_remote.py` 做真红/真绿验证，并在文档中说明重启 IDE/CLI 加载
- [`permissions.deny` 语法漏匹配某条远端命令] → `PreToolUse` hook 正则兜底；门禁要求每个禁止模式同时出现在 deny 与拦截脚本模式集合中
- [通过脚本、CI 步骤或 MCP 入口间接推送] → 规范明确禁止间接形式；门禁扫描 CI 的 `run` 步骤不含远端同步命令
- [误拦本地 Git 命令] → 拦截脚本与门禁自测均包含本地命令放行样本
- [`.codebuddy/settings.json` 不满足编码基线] → 由新门禁自行校验，不改 `check_encoding.py` 白名单
- [新增 Python 脚本与 `check_script_conventions.py` 冲突] → 中文注释与 docstring、英文运行时输出、仅标准库、`subprocess` 列表形式、`sys.executable` / `shutil.which()` 口径
- [机械门禁无法证明 hook 在真实会话中生效] → 明确诚实边界：门禁验证配置与接线一致性、拦截脚本判定逻辑，实际会话加载由使用者重启后确认

## Migration Plan

无数据或 API 迁移。上线顺序：规范文本与 `openspec/config.yaml` → `.codebuddy/settings.json` 与拦截脚本 → 门禁与自测 → CI 显式步骤 → 本地与 CI 顺序复现全绿。回滚只需移除新脚本、配置与 CI 步骤，其余 13 项门禁不受影响。工具层配置在新会话加载后生效；本变更不执行任何远端同步动作。
