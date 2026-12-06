# Proposal

## Why

参考项目 `java_last-war` 用 `.codebuddy/rules/Git操作边界规则.md` 与 `openspec/config.yaml` 的 context 固化「AI 可做本地提交、绝不 push」，参考项目 `rust_dazhang` 进一步用 `CODEBUDDY.md` 权限矩阵、`.codebuddy/settings.json` 的 `permissions.deny` 与 `PreToolUse` hook `tools/guard_git_remote.py` 做三层强制，并由 `tools/verify_all.py` + 双平台 CI 门禁兜底。本项目目前没有 Git 权限边界的权威说明、工具层拦截或机械校验，AI 会话对 `git push` 等改变远端共享状态的动作缺少与这两个项目同等的约束；远端同步必须始终由程序员手动执行。两项目均为只读参考，本变更只把这套规范形态与 CI 校验适配到本项目，不复制其代码。

## What Changes

- 在 `CODEBUDDY.md` 新增「Git 操作边界」小节作为单一权威：AI 可执行本地只读与本地写入 Git 操作（`status` / `log` / `diff` / `show` / `blame` / `branch` / `add` / `commit` / `tag` / `stash` / `worktree` 等），包括提交后报告本地 hash 与「未推送」；所有与远端交换的命令（`push` 含 `--force` / `--tags` / `--all` / `--mirror`、`fetch`、`pull`、`clone`、`submodule update`、`remote add/set-url/remove/rename/prune`、`gh pr/repo/release/issue`、`glab` 等）**仅由程序员手动执行**，并禁止通过脚本、CI 配置、alias、IDE/MCP「同步」入口等间接形式完成，例外无
- 更新 `docs/development/contributing.md` 检查清单与 CI 分层说明、`openspec/config.yaml` 的 context，注入同一边界口径
- 新增 `.codebuddy/settings.json`：`permissions.allow` 列出本地 Git 与常用门禁命令，`permissions.deny` 列出全部远端同步命令并禁止编辑 `.git/**` 与 `.codebuddy/settings.json`，`hooks.PreToolUse` 挂载拦截脚本
- 新增 `tools/guard_git_remote.py`：Python 标准库、中文注释与 docstring、英文运行时输出，从 stdin 读 hook JSON，用正则兜底拒绝远端同步命令；暴露 `is_blocked()` 供门禁复用
- 新增 `tools/checks/check_git_boundary.py`：`run(root) -> (errors, notes)`，机械校验规范文本、`settings.json` 的 allow/deny/hook 接线、拦截脚本的阻断模式（含内嵌真红/真绿自测）与编码基线；由 `check_all.py` 自动发现，检查数由 13 增至 14
- `.github/workflows/ci.yml` 的 `conventions` job 增加显式 `Run Git operation boundary gate` 步骤，`verify-windows` 经 `check_all.py` 自动覆盖同一脚本，构成双平台同口径
- **BREAKING（流程层面）**：`.codebuddy/settings.json` 生效后，AI 会话中的远端同步命令被 `permissions.deny` 与 `PreToolUse` hook 拒绝；推送、拉取、克隆、远端配置与 PR/发布类操作一律由程序员手动执行

## Capabilities

### New Capabilities

- `git-operation-boundary`: AI 与程序员在 Git 操作上的权限边界、工具层强制拦截、配置一致性机械门禁与双平台 CI 校验。

### Modified Capabilities

- `repository-checks`: 「Local repository check suite」需把 Git 操作边界配置检查纳入覆盖清单，并保留现有全部场景；「Pull request validation」需覆盖显式步骤与双平台同口径。

## Impact

- 门禁：`check_all.py` 自动发现新脚本，检查数由 13 增至 14；不改动 `check_encoding.py` 的 `INCLUDED_PREFIXES`，由新门禁自行校验 `.codebuddy/settings.json` 的 UTF-8 无 BOM / LF / 末尾换行 / 无行尾空格，避免把 `.codebuddy/skills/` 大量文件引入编码白名单
- 规范：`CODEBUDDY.md`、`docs/development/contributing.md`、`openspec/config.yaml`；两份 delta spec
- CI：`.github/workflows/ci.yml` 的 `conventions` job 增加显式步骤；`build` job 与 `verify-windows` job 不需要新增第三方依赖、JDK 或 Gradle 插件
- 工具层：新增 `.codebuddy/settings.json` 与 `tools/guard_git_remote.py`，随仓库分发，任何机器检出后自动加载；`check_script_conventions.py` 会检查新 Python 脚本的中文注释、英文运行时输出与跨平台约定
- 源码：不改动任何 Java 源文件、游戏状态、网络线程分布或构建配置；提交信息中文描述规则不变
- **模拟逻辑与锁步确定性**：本变更**不触及** `CSimulation`、技能、寻路、JASS 的语义、数值或控制流，不改 20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与 `postRunnable` 分布；门禁只做静态文本与配置检查
- **War3 资产版本**：**不影响**支持范围，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）
- **依赖与版权**：不引入任何第三方框架、Gradle 插件或 Python 包；不改动任何文件头部的版权声明，`check_copyright.py` 必须继续通过
