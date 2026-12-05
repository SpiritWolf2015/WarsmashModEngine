# Design

## Context

见 `proposal.md` 的 Why。当前状态：`tools/check_all.py` 自动发现 `tools/checks/check_*.py` 并调用 `run(root)` 返回 `(errors, notes)`；6 个脚本仅用 Python 标准库，编码基线已机械核验合规，但运行输出为中文；`.github/workflows/ci.yml` 是单 job `validate`，把 `python tools/check_all.py` 与 `./gradlew build` 串在一起，Python 版本为浮动的 `'3.x'`。规范分散在 `CODEBUDDY.md`、`openspec/config.yaml`、`docs/development/writing-docs.md`、`contributing.md`、`code-style.md` 五处，其中 `code-style.md` 仍写「Java 17 编译」、`config.yaml` 的 apply guidance 只要求 `./gradlew build`。

外部只读对照：`rust_dazhang` 用 `conventions` 独立 job（编码/源码约定/代码预算/提交信息）+ Windows/Linux 双平台 `verify_all.py`，`run` 只写单行命令、平台差异在 Python 内部 `os.name` 处理，并有 `check_source_conventions.py` 自检工具脚本；`java_last-war` 用 `.codebuddy/rules/` 细则 + `scripts/ci/check_all.py` 12 步逐条对应规则，脚本用 `sys.executable`、`shutil.which()`、`os.pathsep`、`subprocess` 列表形式。两项目的 Python 检测都不违反自身规范，反而是规范的可执行化。

## Goals / Non-Goals

**Goals:**

- 把编码基线、注释/运行输出语言、跨平台脚本写法、提交信息、OpenSpec 制品校验固化为规范并接入 `check_all.py` 自检
- 让 CI 的纯 Python 门禁与 JDK 25 / Gradle 构建解耦，并在 Windows 上复验同一入口
- 保持本地与 CI 同源：CI 只调用 `python tools/check_all.py`，不写独立检查逻辑

**Non-Goals:**

- 不新建 `.codebuddy/rules/` 细则目录，不改动 `CODEBUDDY.md` 的项目结构/命令/架构章节
- 不做 Java 源码注释语言的全量改造，不引入 spotless / checkstyle / markdownlint / `CODEOWNERS`
- 不新增 `.proto` 检查之外的模拟器相关检查，不改 `logging` 与 `build-toolchain` 的任何 Requirement
- 不引入 Python 第三方包、Java 依赖或 Gradle 变更

## Decisions

### 决策 1：规范层级沿用 `CODEBUDDY.md` + `config.yaml` 双层

在 `CODEBUDDY.md` 增补「仓库校验与工具脚本约定」小节，`config.yaml` 的 context 与 `operations.*.guidance` 补充入口契约与 `openspec validate --strict`，`docs/development/` 下三页同步细则。
备选：照搬 `java_last-war` 的 `.codebuddy/rules/*.md` 细则目录。
理由：本项目已有 `CODEBUDDY.md` 单一权威 + `config.yaml` 产物约束 + `writing-docs.md` 文档治理三层，再加 rules 目录会产生两处权威且规则同步成本更高（rust 需要专门的 `rule_doc_sync_check()` 正是这个代价）。把规范集中在已有层级更省维护。

### 决策 2：语言规范采用「中文注释 / 英文运行时输出 + 新增即合规」

把现有 6 个脚本的 notes、errors、SKIP 等运行输出改为英文，docstring 与注释保持中文；`check_script_conventions.py` 只扫 `tools/**/*.py`，用「是否存在中文运行时输出」与「是否用中文写注释」两个方向做轻量检查。Java 源码的注释语言不做全量改造。
备选：照搬 `java_last-war` 的 `check_language.py` 双向扫描并把存量中文运行时输出/英文注释全量清零。
理由：本仓库大量代码转写自 mdx-m3-viewer、HiveWE 等，注释语言混杂且与 AGPL 版权头相邻，全量改造代价大且触碰版权声明风险高；工具脚本只有 6 个文件，一次改净后即可「新增即合规」。规范只约束工具脚本，不波及 Java 源码。

### 决策 3：编码检测基于 `git ls-files` + 排除清单

`check_encoding.py` 用 `git ls-files` 取受版本控制的文本文件，排除二进制扩展名、`.jar`、`build/generated-src`、生成物与 `.gitignore` 已忽略路径，检查 UTF-8 无 BOM、LF、末尾换行、行尾空格。
备选：对仓库全目录做无差别扫描。
理由：全仓扫描会把 `jars/*.jar`、`*.blp`/第三方资源与 ANTLR 生成源码误报为违规；`git ls-files` 与门禁语义一致（只管入库文件），也与 rust `check_encoding.py` 做法一致。

### 决策 4：新检查沿用 `run(root)` 契约，入口增加 `--root` 与 SKIP

四个新检查都实现 `run(root) -> (errors, notes)`，由 `check_all.py` 自动发现；`check_all.py` 增加 `--root` 参数与三态 `[PASS]/[FAIL]/[SKIP]`（SKIP 由 notes 中的 `SKIP:` 前缀识别，不新增返回字段），退出码契约不变。
备选：每个脚本独立 `main`，由 CI 逐条 `run:` 调用（rust conventions job 的做法）。
理由：本项目 CI 与本地共用同一入口是 v0.0.2 已确立的设计，逐条调用会把检查清单复制到 YAML，产生规范与实现不同步（正是 `java_last-war` ci.yml 注释「共 10 步」与实际 12 步的成因）。`--root` 借鉴 `java_last-war` 的 `check_all.py`，便于 CI 与本地一致。

### 决策 5：提交信息按 `--base` 增量校验，无 base 时 SKIP

`check_commit_messages.py` 用 `git log <base>..HEAD --format=%s` 取增量提交，要求描述含中文字符；本地无 base 时 SKIP。CI 用 `fetch-depth: 0` 保证 base 可用。
备选：全历史校验。
理由：存量提交信息中英文混杂，全历史校验会立即阻断所有 PR 且无法渐进收敛；增量校验与 `java_last-war` 的 spotless `ratchetFrom=origin/main` 思路一致。

### 决策 6：CI 拆 `conventions` / `build` / `verify-windows` 三层

`conventions` 只装 Python 3.12 与 OpenSpec CLI，跑 `python tools/check_all.py`、提交信息检查、`openspec validate --strict --all`；`build` 装 Temurin 25 跑 `./gradlew build`；`verify-windows` 用 Windows runner 重跑 `python tools/check_all.py`。加 `permissions: contents: read`、`fetch-depth: 0`、`on.push.branches: [main]`。所有 `run` 保持单行命令、不含 shell 语法。
备选：保持单 job 顺序执行（现状）；或照搬 rust 的完整双平台 `verify_all.py` matrix（含 Rust/protoc/Node）。
理由：本项目只有 Python 门禁与 Gradle 构建两类工作，不需要 protoc/Node；把纯 Python 门禁剥离能「失败快且结果单独可见」（rust 的原话），又因为 Windows 是主开发环境而 `gradlew.bat` 是日常入口，至少让检查入口在 Windows 上复验一次。CI 不新增检查逻辑，只调入口。

### 决策 7：OpenSpec CLI 固定为 `@fission-ai/openspec@2.3.0`

本机实测 `openspec --version` 为 2.3.0（npm 全局 `@fission-ai/openspec@2.3.0`），CI 用 `npm install -g @fission-ai/openspec@2.3.0` 固定同版本；`check_openspec.py` 走 `subprocess` 列表形式调用 `openspec validate --strict`，CLI 不可用或不在 PATH 时报告 SKIP 而非误判通过。
备选：纯 Python 校验 change 目录结构；或照抄 rust 的 `@fission-ai/openspec@1.3.1`。
理由：CLI 是制品格式的权威校验者，纯 Python 复刻会漏规则；1.3.1 与本项目的 OpenSpec 2.x 工作流不匹配（`--strict`、`status --json` 等行为不同）。CLI 缺失时 SKIP 保证本地无 CLI 的开发者不被阻断，CI 显式安装后即为硬门禁。

### 决策 8：修正过时的规范表述

`docs/development/code-style.md` 的「Java 17 编译」改为 JDK 25（与 `build-toolchain` spec 一致）；`contributing.md` 的改动流程与 `writing-docs.md` 的「治理 / 已落地」同步新门禁；`config.yaml` 的 apply/archive guidance 补上 `python tools/check_all.py` 与 `openspec validate --strict`。
备选：只在本次新增文档里写新规则，不改旧页。
理由：规范分散不同步正是 rust `rule_doc_sync_check()` 与 java `docs-information-architecture` 门禁要防的问题；`writing-docs.md` 硬性规则 6 要求 docs-as-code，旧页必须同 PR 更新。

## Risks / Trade-offs

- [编码门禁误报大量转写源码] → 用 `git ls-files` + 显式排除清单，并把首轮结果作为基线核对；若仍有存量违规，采用 `STALE` 逐批销项而非一次性全量改造
- [中文运行时输出改为英文后，贡献者读诊断成本上升] → 规范明确「中文注释 / 英文运行时输出」与参考项目一致；docs/ 中文文档不受约束，诊断含文件名与行号
- [`check_openspec.py` 在本地无 CLI 时 SKIP，可能让制品缺陷漏检] → CI 显式安装固定版本 CLI，SKIP 只发生在本地；`contributing.md` 提示本地安装同版本
- [Windows job 暴露 `tools/*.py` 的路径/编码差异] → 先让 `check_script_conventions.py` 强制 `sys.executable` / `os.pathsep` / 列表形式 subprocess，再启用 Windows job；若失败则该 job 只做诊断不阻断（`continue-on-error`），待脚本合规后取消
- [固定 Python 3.12 与 CLI 2.3.0 需要后续维护升级] → 版本集中写在 `ci.yml` 与 `CODEBUDDY.md`，升级时同 PR 更新并跑一次 `check_all.py`
- [CI `validate --strict --all` 对归档目录也生效，可能受历史归档制品影响] → 实施时先本地跑一次确认范围，必要时只对活动 change 校验，记录实际结果

## Migration Plan

1. 先改规范文档与 `config.yaml`（无行为变化），跑 `python tools/check_all.py` 确认仍通过
2. 把 6 个脚本运行输出英文化、入口加 `--root` 与 SKIP，验证干净仓库通过
3. 逐个加入 4 个新检查，每加一个做一次「注入缺陷 → 真红 → 恢复」验证
4. 改 CI 分层，本地按 `conventions` → `build` 顺序复现全部命令
5. 集成验证 `openspec validate --strict`、`python tools/check_all.py`、`./gradlew build`，逐条核对两份 delta spec 的场景
6. 回滚策略：本变更全部为新增检查脚本、文档与 CI 配置，回滚即还原这些文件；不改变 Java 源码、构建产物或运行时行为，无需数据迁移
