# Proposal

## Why

参考项目 `java_last-war` 用 `.codebuddy/workflows/*.js` 的动态编排 + `.codebuddy/agents/*.md` 固化角色 + 文件所有权 manifest + 对抗验证与静默失败防线，`rust_dazhang` 用 `CODEBUDDY.md` §9 单一权威 + crate 级唯一 owner + 只读 critic + 规格门/代码门 + `verify_all.py` 指纹门禁，都把多 agent 协作从「会话内口头约定」变成随仓库分发、可机械校验的流程。本项目已具备统一检查入口、双平台 CI、Git 操作边界与配置一致性门禁的成熟形态，但没有任何 subagent 角色、编排工作流或权威说明；一旦引入多 agent，越界写入、并发跑全量门禁、`check_encoding.py` 的 staging 敏感性、`agent()` 返回 null 的静默截断等失败会被放大 N 倍。因此需要把「何时启动、谁可写什么、结论如何验证、配置不被改坏」固化，只借鉴两项目的流程形态，不复制其代码与文档。

## What Changes

- 在 `CODEBUDDY.md` 新增「Subagent 工作流」小节作为单一权威：**仅当用户显式要求多 agent 编排或调用指定工作流时启动**；leader 只编排不写文件；不使用 `bypassPermissions`；所有 subagent 继承 `permissions.deny` 与 `PreToolUse` hook
- 定义随仓库分发的角色表（`.codebuddy/agents/*.md`）：`spec-steward`、`simulation-owner`、`render-owner`、`data-owner`、`parser-owner`、`net-owner`、`gate-owner`、`docs-owner`、只读 `critic`，可选只读 `runtime-verifier`；每个定义用 frontmatter 的 `tools` / `disallowedTools` 落实「可写范围 / 不得修改 / 验收命令 / 禁止」
- 固化并行的唯一判据：能写出交集为空的「agent → 文件集合」manifest 才并行；`shared` 行（`CODEBUDDY.md`、根 `build.gradle`、`settings.gradle`、`.github/workflows/ci.yml`、`tools/check_all.py`）只能 leader 单点改
- 单点动作归 leader：`git add` / `commit`、`python tools/check_all.py`、`./gradlew build`、`openspec archive`、CI 与权限配置改动；远端同步仍由程序员手动执行、例外无
- 新增 `.codebuddy/workflows/change-review.js`（只读，Scout → 维度并行评审 → 每条 finding 对抗验证 → 汇总）与 `.codebuddy/workflows/parallel-implement.js`（按所有权 manifest 并行实施 → leader 单点验证）；规格门/代码门作为编排层串行链，实现期改任一 artifact 须重走规格门
- 产出采用「prompt 钉死 JSON 字段名 + 文本解析」，不用 `agent()` 的 `schema`；对抗验证默认判不成立，解析失败一律保守判否；落实静默失败防线（空范围中止、null 结果过滤并 log、字段名漂移、`git diff --stat` 抽查、越界写入回退、`core.autocrlf=true` 下禁批量 `sed -i`）
- 新增 `tools/checks/check_subagent_workflow.py`：`run(root) -> (errors, notes)`，校验权威文本与引用、角色定义与工具/所有权一致性、工作流评审维度集合、Git 边界未被削弱、`settings.json` 与新增配置的编码基线，并内嵌每条维度的真红/真绿自测；由 `check_all.py` 自动发现，检查数由 14 增至 15
- 更新 `docs/development/contributing.md` 的检查清单与 CI 分层说明、`openspec/config.yaml` 的 context 注入同一口径；`.github/workflows/ci.yml` 的 `conventions` job 增加显式 `Run subagent workflow gate` 步骤，`verify-windows` 经 `check_all.py` 自动覆盖
- **BREAKING（流程层面）**：编排只在用户显式请求时启动；subagent 一律不执行提交、归档、全量门禁/构建与任何远端同步动作；只读角色不得获得 Write / Edit 工具

## Capabilities

### New Capabilities

- `subagent-workflow`: AI 编排的显式授权边界、角色所有权与不相交文件 manifest、结构化产出与对抗验证、静默失败防线、配置一致性机械门禁与双平台 CI 校验。

### Modified Capabilities

- `repository-checks`: 「Local repository check suite」需把 Subagent 工作流配置检查纳入覆盖清单并保留现有全部场景；「Pull request validation」需覆盖显式步骤与双平台同口径。

## Impact

- 门禁：`check_all.py` 自动发现新脚本，检查数由 14 增至 15；不改 `check_encoding.py` 的 `INCLUDED_PREFIXES`，由新门禁自行校验 `.codebuddy/` 下新增配置的 UTF-8 无 BOM / LF / 末尾换行 / 无行尾空格，避免把 `.codebuddy/skills/` 大量文件纳入编码白名单
- 规范：`CODEBUDDY.md`、`docs/development/contributing.md`、`openspec/config.yaml`；两份 delta spec
- 工具层：新增 `.codebuddy/agents/`（约 10 个 Markdown）、`.codebuddy/workflows/`（2 个 JS）、`tools/checks/check_subagent_workflow.py`；全部随仓库分发；`check_script_conventions.py` 检查新 Python 脚本的中文注释、英文运行时输出与跨平台约定；JS 工作流只做编排、不承载检查逻辑
- CI：`.github/workflows/ci.yml` 的 `conventions` job 增加显式步骤；`build` 与 `verify-windows` 不新增第三方依赖、JDK 或 Gradle 插件
- 源码：**不改动任何 Java 源文件、游戏状态、网络线程分布、构建配置与依赖**；提交信息中文描述规则不变；`check_copyright.py` 必须继续通过
- **模拟逻辑与锁步确定性**：本变更**不触及** `CSimulation`、技能、寻路、JASS 的语义、数值或控制流，不改 20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与 `postRunnable` 分布；门禁只做静态文本与配置检查
- **War3 资产版本**：**不影响**支持范围，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）；`runtime-verifier` 仅用本机 1.27a 资产做只读验证，不改资产与 ini
- **依赖与版权**：不引入任何第三方框架、Gradle 插件、Python 包或 Node 包；只借鉴两个参考项目的流程形态，不复制其 JS / Markdown 文件，不改动任何文件头部的版权声明
