# Proposal

## Why

v0.0.2 已落地 `python tools/check_all.py` 与 PR CI，但规范仍是叙述性的：编码基线、注释与运行输出语言、工具脚本跨平台写法、提交信息、OpenSpec 制品校验都没有可执行门禁，且 `openspec/config.yaml` 的 apply/archive guidance 未与 `contributing.md` 的改动流程同步。只读对照 `rust_dazhang`（`conventions` 独立 job + 双平台 `verify_all.py` + 脚本自检）与 `java_last-war`（`.codebuddy/rules/` 细则 + `check_all.py` 12 步逐条对应规则）后可见，本项目缺少「规范 → 可执行细则 → 自检脚本 → CI 分层」的闭环。按 [版本里程碑规划](../../../docs/development/roadmap.md) 的「基础设施先行」原则，应在 v0.0.3 网络栈替换与 Phase 1 帧同步改造前把这层地基补齐。

## What Changes

- 在 `CODEBUDDY.md` 与 `openspec/config.yaml` 固化仓库约定：UTF-8 无 BOM / LF / 末尾换行 / 无行尾空格、中文注释与 docstring、英文运行时输出、工具脚本仅用 Python 标准库且跨平台（`sys.executable`、`shutil.which()`、`os.pathsep`、`subprocess` 列表形式）、禁止 `.ps1/.sh/.bat/.cmd` 入仓、提交信息中文描述；并把 `python tools/check_all.py` 与 `openspec validate --strict` 写入 apply/archive guidance，消除与 `contributing.md` 的不同步
- 把现有 `tools/check_all.py` 与 6 个 `tools/checks/check_*.py` 的运行输出统一为英文（docstring 保持中文），给入口增加 `--root` 参数与显式 `SKIP` 状态；**BREAKING**：依赖中文 notes/errors 文本的下游脚本需复核，退出码契约与 `run(root)` 返回 `(errors, notes)` 不变
- 新增检查（`check_encoding.py`、`check_script_conventions.py`、`check_commit_messages.py`、`check_openspec.py`），编码基线先以 `git ls-files` 白名单方式落地，避免大量第三方转写源码误报
- 改 `.github/workflows/ci.yml`：`permissions: contents: read`、`fetch-depth: 0`、固定 Python 3.12、`on` 增加 `push: [main]`；拆成 `conventions`（纯 Python 门禁，快失败）与 `build`（Temurin 25 + `./gradlew build`）两个 job，并增加 Windows 复验 job；CI `run` 保持单行命令、不写独立逻辑，仍以 `python tools/check_all.py` 为唯一检查入口
- 增加 `openspec validate --strict` 作为 CI 与本地的制品门禁；修正 `docs/development/code-style.md` 仍写「Java 17 编译」的过时表述；更新 `contributing.md`、`writing-docs.md` 的改动流程与「治理 / 已落地」清单

## Capabilities

### New Capabilities

- `repository-conventions`: 仓库源码、文档与工具脚本的编码基线、注释/运行输出语言、跨平台写法与提交信息约定，以及这些约定由自检脚本强制、并随 Git 分发的行为。

### Modified Capabilities

- `repository-checks`: 现有 4 条 Requirement 中的「Local repository check suite」与「Pull request validation」需在 spec 层面变化——检查覆盖面从 4 类扩展到编码/脚本约定/提交信息/OpenSpec 制品，PR 校验从单 job 混合执行改为分层 job + 双平台 + 最小权限 + 固定工具链版本；「Check documentation」的文本不变，仅同步文档内容。

## Impact

- 新增文件：`tools/checks/check_encoding.py`、`check_script_conventions.py`、`check_commit_messages.py`、`check_openspec.py`
- 修改文件：`tools/check_all.py`、`tools/checks/check_*.py`（输出英文化）、`.github/workflows/ci.yml`、`CODEBUDDY.md`、`openspec/config.yaml`、`docs/development/contributing.md`、`docs/development/writing-docs.md`、`docs/development/code-style.md`
- 构建与依赖：**不引入**任何 Java 依赖或 Gradle 变更；Python 侧仍仅用标准库，CI 侧不新增第三方工具（OpenSpec CLI 版本沿用本机已有版本，需先确认）
- 规范层级：`CODEBUDDY.md` 为单一权威，`docs/development/` 下页面为贡献者细则；本次不新建 `.codebuddy/rules/` 细则目录，避免与现有 `CODEBUDDY.md` + `config.yaml` 双层结构重复
- **模拟逻辑与锁步确定性**：本变更**不触及** `CSimulation`、技能、寻路、JASS 的任何 Java 源码，不改变 20 Hz 固定步长与渲染线程状态约定；新增门禁只做只读静态扫描
- **War3 资产版本**：**不影响**支持范围，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）；不改资产解析、CASC 前缀与 ini 的正斜杠路径约定
