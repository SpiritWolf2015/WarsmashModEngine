# Tasks

## 1. 规范文本与项目上下文

- [x] 1.1 在 `CODEBUDDY.md` 新增「Git 操作边界」小节作为单一权威：本地只读/本地写入 Git 操作归 AI、所有远端同步命令仅程序员手动、禁止脚本/CI/alias/IDE/MCP 等间接形式、提交后报告本地 hash 与「未推送」、例外无、三层强制说明；验证 `python tools/checks/check_encoding.py` 与 `python tools/checks/check_doc_links.py` 通过
- [x] 1.2 更新 `docs/development/contributing.md` 的检查清单与 CI 分层说明，并在 `openspec/config.yaml` 的 context 注入同一边界约束；验证 `python tools/check_all.py` 全绿、`openspec validate git-boundary-gate --strict` 通过且文档链接无死链

## 2. 工具层强制

- [x] 2.1 新增 `.codebuddy/settings.json`：`permissions.allow` 列本地 Git 与本项目门禁命令，`permissions.deny` 覆盖全部远端同步命令并禁止 `Edit(.git/**)` 与 `Edit(.codebuddy/settings.json)`，`hooks.PreToolUse` 以 `^Bash$` 挂载 `python tools/guard_git_remote.py`；验证 JSON 可解析、UTF-8 无 BOM / LF / 末尾换行 / 无行尾空格
- [x] 2.2 新增 `tools/guard_git_remote.py`：中文注释与 docstring、英文拒绝理由、仅标准库，从 stdin 读 hook JSON 并按 `BLOCKED_PATTERNS` 拒绝，暴露 `is_blocked()`；验证 `echo '<hook json>' | python tools/guard_git_remote.py` 对远端命令输出 deny、对本地命令无输出，且 `python tools/checks/check_script_conventions.py` 通过

## 3. 机械门禁与真红验证

- [x] 3.1 新增 `tools/checks/check_git_boundary.py`：`run(root) -> (errors, notes)`，校验规范文本、contributing 与 config 引用、`settings.json` 的 allow/deny/hook 接线、拦截脚本模式集合、CI `run` 步骤不含远端同步命令、`settings.json` 编码基线，并内嵌每条模式的通过/失败自测；验证 `python tools/check_all.py` 自动发现为 14 项且 `[PASS] check_git_boundary`
- [x] 3.2 做真红注入：临时移除一个 deny 条目或断开 hook 接线，运行 `python tools/check_all.py` 确认 `[FAIL] check_git_boundary` 且英文诊断点名缺失项，恢复后确认检查数与被检项数值不变；验证 `git status --porcelain` 无注入残留

## 4. CI 流水线与集成复现

- [x] 4.1 在 `.github/workflows/ci.yml` 的 `conventions` job 增加显式 `Run Git operation boundary gate` 步骤并保留 `fetch-depth: 0` 的说明注释；验证 YAML 可解析、`check_encoding` 通过，且 `verify-windows` job 经 `check_all.py` 自动覆盖同一脚本
- [x] 4.2 按 CI 顺序复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`，验证全绿且 `git status --porcelain` 无意外未跟踪产物
- [x] 4.3 对照两份 delta spec 逐条复现场景：本地命令放行、远端命令拒绝、间接形式与无例外、配置随仓库分发、防自改、一致性 PASS、削弱配置 FAIL、自测真红真绿、CI 显式步骤与双平台同口径、既有 13 项门禁不回归；验证每个场景有对应检查或可观察输出

## Workflow follow-up

- 归档前确认 `openspec/specs/` 已反映最终规范；本次 change 的 `git-operation-boundary` 为新增 capability，`repository-checks` 的 delta 为 MODIFIED 且需保留现有全部场景。
- `.codebuddy/settings.json` 与 `PreToolUse` hook 在新会话加载后生效，实施阶段用 stdin 注入验证判定逻辑，实际会话加载由使用者重启 IDE/CLI 后确认。
