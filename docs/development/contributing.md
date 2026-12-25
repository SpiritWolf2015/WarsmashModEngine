---
title: 贡献指南
last_updated: 2026-12-06
status: complete
---

# 贡献指南

## 授权与署名

- 项目采用 **AGPL**，见 [ADR 0001](../explanation/decisions/0001-agpl-license.md) 与根目录 `LICENSE`。
- 大量代码转写自 mdx-m3-viewer、HiveWE 等开源项目。**修改转写文件时必须保留该文件自身的版权声明**。
- 文档与代码分别授权，见 [文档许可](../LICENSE)。

## 开发环境

- **JDK 25**（`JAVA_HOME` 指向该版本），源码限于可热更 Java 25 语法子集，以 `CODEBUDDY.md` 的「Java 源码与架构原则」小节为单一权威；历史决策与修订见 [ADR 0002](../explanation/decisions/0002-why-java17.md)
- 根目录 `jars/` 必须存在，否则编译失败
- **Gradle 9.3.0 wrapper**（随仓库提供）
- Python 3（仅用标准库）用于运行仓库校验脚本

构建与测试见 [构建与测试](build-and-test.md)。

## 改动流程

1. 从 `main` 创建分支
2. 改动代码与对应文档（**docs-as-code**：文档与代码同 PR 更新）
3. 按 [代码风格](code-style.md) 与 [Java 代码格式规范](java-code-format.md) 检查格式、编码基线、注释语言（全量手写源码）、**必要注释**（新增顶层类型的类级 Javadoc 与重要公开方法 Javadoc，见「必要注释」小节）、H1/H2/H3 结构、2000/200 有效行与版权头，并按 [架构设计原则](architecture-principles.md) 的检查表逐条自查 SRP/OCP/LSP/DIP/ISP/LoD/CARP；design.md 需写明「架构原则合规」声明，偏离原则时写明理由
4. 运行 `python tools/check_all.py` 通过全部静态校验：ini 配置、协议定义、文档链接、版权头、`.proto` 定义与引用、编码基线、检查脚本约定、**注释语言**、提交信息、OpenSpec 制品、**Java 源码格式**、**Java 热更形态**、**Java 源规模**、**Git 操作边界**、**Subagent 工作流**、**Native Image 配置**（第 16 项 `check_native_image_config.py`）。后两项为全量硬门禁，扫描全部手写 Java 源码（`build/generated-src` 与带生成器头的生成源码排除），无 allowlist、不按增量抽样；**Java 源码格式**是增量 ratchet，只检查相对 `origin/main` 有变更的手写 Java 文件。检查逐项打印 `[PASS]` / `[FAIL]` / `[SKIP]`，任一 FAIL 即非零退出；无 `.proto`、无提交 base、无 OpenSpec CLI、无格式基线或无变更 Java 文件时对应检查打印 `[SKIP]` 而不阻断
5. 运行 `openspec validate --all --strict --no-interactive` 严格校验制品格式
6. 运行 `./gradlew build` 验证编译
7. 提交 PR，说明改了什么、为什么、如何验证；CI 会在 PR 与 `main` 推送上自动重跑第 4～6 步，任一失败即阻断合并

### CI 分层

`.github/workflows/ci.yml` 拆成校验 / 构建 / 两平台 native 三类 job，便于纯 Python 门禁失败快且结果单独可见：

| Job | 运行环境 | 内容 |
|---|---|---|
| `conventions` | Ubuntu + Python 3.12 | 不装 JDK/Gradle；只读权限与完整 checkout；`python tools/check_all.py`、显式的 `Run Git operation boundary gate`、`Run subagent workflow gate`、`Run native image config gate`、显式的 Java 格式增量门禁、提交信息增量检查、`openspec validate` 严格校验 |
| `build` | Ubuntu + Temurin 25 | `./gradlew build` |
| `verify-windows` | Windows + Python 3.12 | 重跑 `python tools/check_all.py`，自动发现同一 Java 格式门禁、Git 操作边界、Subagent 工作流与 Native Image 配置门禁，复验双平台同口径 |
| `native-windows` / `native-linux` | 各目标平台 runner | 用匹配 runner 与 C 工具链单独执行 `nativeCompile`（不支持交叉编译），产出不带 JRE 的可执行文件 |

`conventions` 固定 `@fission-ai/openspec@2.3.0` 与 Python 3.12，与本地使用同一检查入口，不在 YAML 里另写检查逻辑。CI 的 `run` 只放单行命令、不含 shell 语法，也不含远端同步命令。各 job 的 `fetch-depth: 0` 保留完整历史，供增量基线解析。

### Git 操作边界

Git 权限边界以根目录 [`CODEBUDDY.md`](../../CODEBUDDY.md) 的「Git 操作边界」小节为单一权威：AI 只做本地只读与本地写入操作（含提交后报告本地 hash 与「未推送」），`push` / `fetch` / `pull` / `clone` / `remote` / `gh` / `glab` 等远端同步命令**仅程序员手动执行、例外无**，且禁止脚本、CI、alias、IDE/MCP 等间接形式。工具层由 `.codebuddy/settings.json` 的 `permissions.deny` 与 `PreToolUse` hook `tools/guard_git_remote.py` 兜底；`tools/checks/check_git_boundary.py` 由 `check_all.py` 自动发现（检查数由 13 增至 14），并在 `conventions` job 以 `Run Git operation boundary gate` 显式执行、`verify-windows` 自动覆盖。配置与拦截脚本随仓库分发，改动 hook 后需重启 IDE/CLI 才会加载。

### Subagent 工作流

多 agent 编排以根目录 [`CODEBUDDY.md`](../../CODEBUDDY.md) 的「Subagent 工作流」小节为单一权威：**仅用户显式要求或调用指定工作流时启动**，leader 只编排不写，不用 `bypassPermissions`，所有 subagent 继承 `permissions.deny` 与 hook。角色定义在 `.codebuddy/agents/`（只读 `critic` / `runtime-verifier` 无 Write/Edit），编排脚本在 `.codebuddy/workflows/`；并行的唯一判据是「agent → 文件集合」manifest 交集为空，`shared` 行与 staging / 全量 `check_all.py` / `./gradlew build` / 归档一律 leader 单点。`tools/checks/check_subagent_workflow.py` 由 `check_all.py` 自动发现（检查数由 14 增至 15），在 `conventions` job 以 `Run subagent workflow gate` 显式执行、`verify-windows` 自动覆盖。配置随仓库分发，改动 `agents/` 或 hook 后需重启 IDE/CLI 才会加载。

#### 串行编排链与规格门

`/opsx:propose`（或 `/openspec-propose`）→ `spec-steward` 产出四件套 → **规格门**：只读 `critic` 按清单第 6 项核四件套一致性与 `design.md`「架构原则合规」表，**由人拍板（不拿沉默当授权）**，无证据项 MUST NOT 写成「用户已确认」→ `/openspec-apply-change`（对应 owner）→ `critic` **代码门**（全清单）→ leader 本地 commit 并报告 hash 与「未推送」→ **人工 push** → 双平台 CI 跑 `python tools/check_all.py` → `/openspec-archive-change`。

实现期确需改动四件套任一 artifact 即视为**规格解锁**：MUST 同步回查其余三份，由 `spec-steward` 修订后**重走规格门**（重新出报告、重新由人拍板），不得由实现方自行放行。目标与方向已清楚的小改动、纯文档 / 规则改动可显式声明省略规格门，但人工清单如实标注与 `python tools/check_all.py` 门禁不可省。

#### 试点顺序

按风险递增：① 只读 `critic` + `change-review.js`（零写入风险，先用已归档的小 change 验证输出格式、对抗验证与静默失败防线）→ ② `check_subagent_workflow.py` + CI 显式步骤 + 双平台验证 → ③ 固化全部角色 → ④ 在文件集确实不相交的小 change 上试 `parallel-implement.js`。一次性全上无法定位是哪一层出问题。

### GraalVM Native Image AOT 产物

AOT 产物线以根目录 [`CODEBUDDY.md`](../../CODEBUDDY.md) 的「GraalVM Native Image AOT 产物」小节为单一权威，`nativeCompile` 产出不带 JRE 的可执行文件，`desktop:runtime` / `desktop:dist` 作为回退原样保留；构建与平台要求见 [构建与测试](build-and-test.md)，许可复核见 [ADR 0003](../explanation/decisions/0003-graalvm-native-image.md)，版本目标见 [版本里程碑规划](roadmap.md)。

`tools/checks/check_native_image_config.py` 由 `check_all.py` 自动发现为第 16 项门禁，在 `conventions` job 以 `Run native image config gate` 显式执行、`verify-windows` 自动覆盖；它校验 `--no-fallback` 接线、依赖版本线、`META-INF/native-image/...` 元数据与资源清单、两平台 native job 与新增配置编码基线，并**额外校验既有 15 项门禁脚本、`java-hotswap-shape` 主规格与 H1/H2/H3/H4 依据表述未被改动**。新增字段 / 类型可能需同步 reachability metadata。

**冻结口径**：本项目 Java 源码仍严格符合 JVM 热更规范、一个 `.java` 只允许声明一个语法主体；native 产物不具备 JVMTI / `java.lang.instrument` / attach / javaagent APM / 类重定义能力，仅作为**产物属性**记录，不是规范退役或依据改写。改动 AOT 接线时不得顺手改「Java 源码与架构原则」「注意事项」既有表述、ADR 0002 修订段与任何既有 CI 检查步骤。

### Java 格式门禁口径与豁免

`python tools/checks/check_java_format.py --base origin/main` 由 `conventions` 显式执行，`check_all.py` 也会自动发现它（可用 `CHECK_JAVA_FORMAT_BASE` 环境变量提供基线）。基线经 `git merge-base` 解析后，用 `git diff --name-only` 取变更 Java 文件并与 `java_source_common.java_source_files()` 的手写源码范围取交集；基线不可解析或无变更 Java 文件时输出 `SKIP:` 且不阻断。

豁免与分工：生成源码与构建产物排除（注释里的 auto-generated 字样不构成豁免）；存量文件的既有缺陷不追溯整改，只收敛变更文件；`package` / `import` 行、URL 与不可折行长字符串不受 120 行宽约束；结构性命名完整性与 Javadoc 缺失由 review 负责；`check_encoding.py` 白名单不扩到 `<module>/src`，避免行尾空白被重复报错。规则、例外与词法清理口径见 [Java 代码格式规范](java-code-format.md)。

### 本地 OpenSpec CLI

本地建议安装与 CI 同版本的 CLI：`npm install -g @fission-ai/openspec@2.3.0`，用 `openspec --version` 核对。未安装 CLI 时 `check_openspec.py` 打印 `[SKIP]`、不阻断本地检查，但 CI 显式安装后即为硬门禁；CLI 缺失时请用上面的 `openspec validate` 命令自行确认制品格式。

## 文档改动

- 遵循 [如何撰写文档](writing-docs.md) 的 Diátaxis 分类与硬性规则
- 一篇文档只做一件事
- 多语言：一次 PR 只改一种语言
- 每篇保留四向 `See also` 页脚，断链条目直接删掉

## 已知未落地事项

- `CODEOWNERS` 尚未配置
- markdownlint 尚未接入

CI 已接入编码基线、检查脚本约定、注释语言、提交信息、OpenSpec 制品、Java 源码格式（增量）、Java 热更形态、Java 源规模、Git 操作边界、Subagent 工作流、Native Image 配置、文档链接、ini 配置、版权头与协议定义校验，见 [如何撰写文档](writing-docs.md) 的校验脚本一节。

### 整改期 CI 说明

`v0-0-2c-java-source-governance` 采用全量硬门禁 + 立即整改：在 278 个存量违规手写文件清零前，`python tools/check_all.py` 与 CI 的 `conventions` / `verify-windows` 会持续失败。整改按 H3 → H2 → H1c → H1b → 规模五批推进，每批跑 `./gradlew build` 与 `python tools/check_all.py`；PR 需说明当前所处的批次与预计阻断窗口。生成源码（ANTLR/Bison/JFlex/protobuf 输出）不在检查范围内，手写源码中注释里的 "auto-generated" 字样不构成豁免。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建发布版镜像](../how-to/build-release.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [架构决策记录](../explanation/decisions/README.md)
