# Design

## Context

见 proposal.md 的 Why。补充现状约束：

- `tools/check_all.py` 自动发现 `tools/checks/check_*.py` 并调用 `run(root) -> (errors, notes)`；现有 14 项检查全部是 Python 标准库脚本，`check_script_conventions.py` 强制中文注释/英文运行时输出、仅标准库与跨平台约定；`check_encoding.py` 的 `INCLUDED_PREFIXES` 为 `tools/`、`docs/`、`openspec/`、`.github/workflows/`、`shared/proto/`，`INCLUDED_FILES` 只有 `CODEBUDDY.md`，不覆盖 `.codebuddy/`。
- 已落地的 `check_git_boundary.py` 验证了「规范文本 + 工具层配置 + 拦截脚本 + 一致性门禁 + 内嵌真红真绿自测 + CI 显式步骤 + Windows 自动覆盖」这一形态；`openspec/config.yaml` 的 context 与 `docs/development/contributing.md` 已建立「单一权威 + 引用」口径。
- CI 三个 job：`conventions`（Ubuntu + Python 3.12，已有显式 `Run Git operation boundary gate`）、`build`（Temurin 25）、`verify-windows`（Windows + Python 3.12，跑 `check_all.py`），`actions/checkout` 均为 `fetch-depth: 0`。
- 本项目 `.codebuddy/` 只有随仓库提交的 `skills/` 与 `settings.json`（`permissions.allow/deny` + `PreToolUse` 挂载 `tools/guard_git_remote.py`），没有 `agents/`、`workflows/` 或 `commands/`；会话级规则默认不主动派生 subagent，`Workflow` 是 opt-in 延迟工具。
- 源码规模：`core` 3589、`desktop` 132、`shared` 83、`server` 28、`fdfparser` 45、`jassparser` 234 个 Java 文件；`check_java_hotswap_shape.py` 与 `check_java_size.py` 是全量硬门禁，`check_java_format.py` 是相对 `origin/main` 的增量 ratchet。仓库无 `sourceSets.test` 配置，唯一 JUnit 测试在 `core/test/` 且默认不编译运行。
- 本机 `core.autocrlf=true`，`check_encoding.py` 按 `git ls-files`（索引）取文件；归档/移动类操作必须 staging 后才全绿。

## Goals / Non-Goals

**Goals:**

- 形成一份可执行、随仓库分发的 subagent 工作流：显式 opt-in、角色所有权、不相交 manifest、leader 单点副作用、结论对抗验证。
- 让角色定义、工作流维度、Git 边界与规范文本保持同口径，并由第 15 项机械门禁与双平台 CI 兜底。
- 把参考项目已实测的静默失败防线适配到本项目的 `git ls-files` / `core.autocrlf` / 全量硬门禁语境。

**Non-Goals:**

- 不引入第三方框架、Gradle 插件、Python/Node 包或 Git hook 框架；不改动 Java 源码与构建配置。
- 不改 20 Hz 锁步、渲染线程状态所有权、Java 热更结构门禁、源码规模门禁与 Java 格式门禁。
- 不扩展 `check_encoding.py` 白名单到 `.codebuddy/`；不新增 `sourceSets.test` 或 JUnit 契约测试来承载工作流校验。
- 不复制两个参考项目的 JS / Markdown 文件与代码；不引入 C++/Unity 考古、上游资产导出链路、五个参考项目矩阵或 `decision-memo.md` 全套。
- 不改远端配置、不代程序员执行任何远端同步动作。

## Decisions

**D1 三层强制映射到本项目既有体系。** 文档约定（`CODEBUDDY.md` 新小节 + `contributing.md` 引用 + `openspec/config.yaml` context）→ 工具层（`.codebuddy/agents/` 的 `tools` / `disallowedTools`、`permissions.deny` 与 `PreToolUse` hook）→ 机械门禁（`tools/checks/check_subagent_workflow.py` 由 `check_all.py` 自动发现，CI 显式步骤 + Windows 自动覆盖）。依据：两个参考项目分别验证了「角色固化 + 脚本化编排 + 契约测试」与「单一权威 + critic + 机械门禁」的可行性；本项目已有统一入口与配置一致性门禁，只需再补一层「编排配置不被改坏」的校验。备选：只加 `agents/`（无机械校验）、只写共识文档（不可验证）、照搬 `verify_all.py` 的四件套指纹与决策纪要（超出需求，见 D7）。代价是角色约束内联复制，改一条需同步多个定义文件，由门禁校验一致性兜底。

**D2 显式 opt-in 且 leader 只编排。** 编排仅由用户显式请求或调用指定 `scriptPath` 工作流触发；leader 只编排不写；不使用 `bypassPermissions`；所有 subagent 继承 deny 与 hook。依据：与会话级「不主动派生 subagent」和 `Workflow` opt-in 一致，也避免参考项目里「只有用户明确要求才调用」的经验被绕过。备选：默认自动编排（放大越界写入与静默失败风险）、常驻 Agent Team（引入共享任务列表与状态，超出本变更范围）。

**D3 按领域包边界切 owner，而非按 Gradle 模块或临时角色。** 定义 `spec-steward`、四个 `core` 领域 owner（`simulation` / `render` / `data` / `parser`）、`net-owner`、`gate-owner`、`docs-owner`、只读 `critic` 与可选只读 `runtime-verifier`；每个定义用 frontmatter 的 `tools` / `disallowedTools` 落实「可写范围 / 不得修改 / 验收命令 / 禁止」。依据：`core` 单模块 3589 个文件，按模块切仍会撞车；按领域包切能写出交集为空的 manifest，且能对应到硬红线（锁步 / 渲染线程 / ANTLR 生成源码 / proto 基线）。备选：按 change 临时命名角色（不可复用、无法门禁校验）、一人全包（失去并行价值）。

**D4 两条 JS 工作流 + 一条串行编排链。** `.codebuddy/workflows/change-review.js`：Scout 锁定范围 → 8 维度 `pipeline` 并行评审 → 每条 finding 对抗验证 → 汇总；`.codebuddy/workflows/parallel-implement.js`：manifest 分组 `parallel` → leader 单点验证；规格门/代码门/人拍板/归档作为编排层串行链，不写进 JS。维度按本项目裁剪为规则合规、锁步确定性与线程归属、Java 热更形态与规模、格式/编码/注释语言、架构原则检查表、规格与任务一致性、版权头与 AGPL 转写来源、门禁与 CI 影响。依据：java_last-war 的 WF-1/2/3 形状已试点通过；`rust_dazhang` 的串行链负责不可并行的门与拍板。备选：把评审维度写进 Python 门禁（无法并行与对抗验证）、把实施也串行化（失去并行价值）、用 `agent()` 的 `schema`（参考项目实测 `StructuredOutput` 不可用，见 D5）。

**D5 结构化产出与静默失败防线本地化。** 产出用「prompt 钉死 JSON 字段名 + 文本解析」，不用 `schema`；对抗验证默认 `refuted=true`，解析失败按不成立；Scout 空范围即中止；`parallel` / `pipeline` 的 null 结果 `.filter(Boolean)` 并 log 未覆盖项；`git diff --stat` 抽查假成功；越界写入回退；`core.autocrlf=true` 下禁批量 `sed -i`；`check_encoding.py` 的 `git ls-files` staging 敏感性与 `git add`/`commit`/全量 `check_all.py`/`./gradlew build`/归档统一由 leader 单点处理，避免并发 gradle daemon 与 `~/.gradle` 冲突。依据：java_last-war `02-开发流程-多Agent协作.md` §7/§8 记录了字段名漂移、null 静默截断、CRLF 噪音等实测故障；本项目 `git ls-files` 与全量硬门禁使「主 agent 单点验证」成为必需而非风格偏好。备选：信任子 agent 自报完成、允许各组跑全量门禁（并发冲撞且结论不可信）。

**D6 一致性门禁复用 `check_git_boundary.py` 的已验证形态。** `check_subagent_workflow.py` 校验权威文本与 `contributing.md` / `config.yaml` 引用、角色定义存在且 `tools` 与可写范围一致（只读角色无 Write/Edit）、两个工作流存在且评审维度集合齐全、`settings.json` 的 deny 与 hook 接线未被削弱、`.codebuddy/` 新增配置的编码基线、CI 显式步骤与 `run` 无远端同步命令；内嵌每维度的真红/真绿自测与削弱样本；诊断与 notes 英文并含文件路径；检查数由 14 增至 15。依据：与 D1 同形态，静态检查不依赖 Git 远端，双平台结果一致；`check_all.py` 自动发现机制无需修改。备选：扩 `check_encoding.py` 白名单（会把 `.codebuddy/skills/` 大量文件一次性纳入）、加 Java 契约测试（无 test sourceSet，成本高）、CI 另写检查逻辑（破坏统一入口）。

**D7 规格门轻量采纳，不引入决策纪要。** 采纳「人拍板不拿沉默当授权」与「实现期改任一 artifact 视为解锁、须重走规格门」作为编排层约定；不引入 `decision-memo.md`、四件套指纹或新的门禁脚本，因为本项目已有 OpenSpec 四件套、`design.md` 的「架构原则合规」表与 `check_openspec.py` 的严格校验。依据：rust_dazhang 的规格门服务于其 ADR/规则文档体系，本项目的等价约束已由 `openspec/config.yaml` 的 rules 与现有门禁承载，再叠加一套机制会与单一权威冲突。备选：完整照搬（新增模板、指纹脚本与文档同步规则，超出最小改动）。

**D8 试点顺序按风险递增。** 先落地只读 `critic` + `change-review.js` 与共识文档小节，用刚归档的 `git-boundary-gate` 之类小样本验证输出格式、对抗验证与静默失败防线；通过后补 `check_subagent_workflow.py` + CI 显式步骤 + 双平台验证并固化全部角色；最后在一个文件集确实不相交的小 change 上试 `parallel-implement.js`。依据：java_last-war 的推广顺序（只读 + 独立文档先行 → 固化角色 → 并行实施 → 评审）已试点通过，且本项目全量硬门禁使写入阶段风险最高。备选：一次性落全部（无法定位是哪一层出问题）。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | 角色定义只描述所有权，工作流只做编排，门禁只做配置一致性与自测，规范文本只做约定；互不重叠 |
| OCP | 是 | 角色以数据表登记、评审维度以数组登记；`check_all.py` 自动发现机制无需修改 |
| LSP | 否 | 不引入类型层次或可替换实现 |
| DIP | 是 | 门禁依赖 `run(root)` 抽象接口与文件内容，不假设具体工具、CLI 或平台 |
| ISP | 是 | 新脚本只暴露 `run(root)`，每个角色只暴露自己职责所需的工具集 |
| LoD | 是 | 只与仓库内文件、YAML frontmatter 与工作流维度表交互，不读角色内部实现 |
| CARP | 是 | 以组合方式复用既有检查入口、Git 边界门禁与脚本约定，不继承、不复制其它项目实现 |

以上原则**不放宽** Java 热更结构门禁、源码规模门禁、Java 格式门禁、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头。

## Risks / Trade-offs

- [`.codebuddy/agents/` 与 workflow 的语法与本机 CLI 版本不兼容，或需重启会话才加载] → 采用参考项目已验证的 frontmatter 与 `scriptPath` 形态；门禁校验定义可解析、维度与工具集齐全；用 stdin/小样本试跑验证判定逻辑，文档中说明重启 IDE/CLI 加载
- [角色约束内联复制导致不同角色拿到不同版本规则] → 门禁比对必需条款与工具集，`CODEBUDDY.md` 为单一权威，改动时逐文件同步
- [JS 工作流不在 `check_script_conventions.py` 的 Python 扫描范围内] → 由 `check_subagent_workflow.py` 静态校验工作流存在、维度齐全与 `run` 步骤无远端命令；JS 只做编排、不承载检查逻辑
- [无 `sourceSets.test`，并行实施阶段缺少定向测试] → 组内定向验证退化为单门禁脚本或编译检查，合并后由 leader 跑一次 `check_all.py` 与 `./gradlew build`；不自报「已测」
- [并发写入与 `git ls-files` / `core.autocrlf` 冲突] → staging、全量门禁、构建、归档全部 leader 单点；禁批量 `sed -i`
- [`agent()` 返回 null 或输出字段名漂移被读成「已覆盖全部」] → 空范围中止、null 过滤并 log、模板钉死字段名、验证解析失败保守判否
- [并行实施越界写入共享文件] → manifest 交集为空 + `shared` 行只由 leader 改 + 越界发现只报告不动手 + `git diff --stat` 抽查
- [机械门禁无法证明工作流在真实会话中生效] → 明确诚实边界：门禁验证配置与接线一致性、工作流结构与自测，实际加载由使用者重启会话后确认
- [参考项目代码与文档的许可证差异] → 只借鉴流程形态，不复制其 JS / Markdown 文件、不引入依赖，不改动任何转写文件版权头

## Migration Plan

无数据或 API 迁移。上线顺序：规范文本与 `openspec/config.yaml` → `.codebuddy/agents/` 与两条工作流 → 第 15 项门禁与自测 → CI 显式步骤 → 本地与 CI 顺序复现全绿 → 按 D8 试点。回滚只需移除新增的 `agents/`、`workflows/`、门禁脚本、CI 步骤与文档小节，其余 14 项门禁不受影响。工具层配置在新会话加载后生效；本变更不执行任何远端同步动作。
