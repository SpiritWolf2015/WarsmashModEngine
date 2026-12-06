# Proposal

## Why

v0-0-2b-repo-governance 已把编码、脚本、提交信息与制品校验做成可执行门禁，但 Java 源码侧仍只有叙述性约定：只读对照 `java_last-war` 可见该仓库把「JVM 热更友好结构」「源文件规模红线」「SOLID 架构原则」分别固化成细则、CI 门禁与 `openspec/config.yaml` 产物注入，形成规范 → 可执行细则 → 自检脚本 → CI 的闭环。本仓库目前缺少这一层，且排除自动生成源码后存量手写 Java 源码已实测 283 个文件不合规：278 个文件含 1878 处形态违规，另有 5 个超 2000 有效行的类与 25 个超 200 有效行的方法（18 个文件，其中 5 个仅有规模违规）。按 [版本里程碑规划](../../../docs/development/roadmap.md) 的「基础设施先行」，应在 v0.0.3 网络栈替换前补齐，避免新写代码继续放大存量问题。

## What Changes

- 新增 Java 源码规范细则：H1 一文件一主体（禁止嵌套类/接口/枚举/注解/局部类/匿名内部类）、H2 禁止 lambda 与方法引用、H3 禁止任何 `switch` 语法（含箭头/冒号、enum/int/String、语句/表达式）；依据 Arthas `retransform` 的限制与 `java_last-war` 的「第一层日常硬约束」口径
- 新增规模红线：单类 ≤2000 有效行、单方法 ≤200 有效行；**有效行只剔除注释与空行**（字符串/字符/文本块内容、`import`/`package` 行算代码）；类按整个文件、方法按签名行到配对右括号（含首尾），阈值严格大于才违规（照搬 `java_last-war` 口径）
- 门禁范围明确排除第三方库自动生成与构建产出的 Java 源码（`build/generated-src` 下 ANTLR 生成物、带生成器头的 `SmashJassParser.java`（Bison）与 `SmashJassLexer.java`（JFlex），以及 protobuf 等生成源码）；手写源码中仅注释出现 "auto-generated" 字样的不排除
- 新增架构原则层：SRP / OCP / LSP / DIP / ISP / LoD / CARP 七项原则与评审检查项，作为 agent 写代码与 PR 评审的约束，注入 `openspec/config.yaml` 的 context 与 `design` / `tasks` rules，并写入 `CODEBUDDY.md` 与 `docs/development/` 页面
- 新增两个全量硬门禁脚本（`check_java_hotswap_shape.py`、`check_java_size.py`），由 `python tools/check_all.py` 自动发现；按 Warsmash 的 `<module>/src/` 源码布局与制表符缩进适配参考项目的判据，带真红自测
- **BREAKING**：选择「全量硬门禁 + 立即整改」，即在本次变更内把 283 个存量违规手写文件全部改写至零违规；`check_all.py`、`./gradlew build` 与 CI 在整改完成前会失败，整改期间以分批次方式推进，每批编译并跑门禁
- 同步 `openspec/config.yaml`、`CODEBUDDY.md`、`docs/development/code-style.md`、`contributing.md`、`writing-docs.md` 与 `.github/workflows/ci.yml`，使规范、门禁与文档同源

## Capabilities

### New Capabilities

- `java-hotswap-shape`: Java 源码的 JVM 热更友好静态形态（一文件一主体、禁 lambda/方法引用、禁 switch）及其全量硬门禁与零存量违规
- `java-source-size`: Java 源文件与方法的有效行规模红线（单类 2000 / 单方法 200）及其全量硬门禁
- `architecture-principles`: agent 写代码与评审须遵循的 SOLID 等设计原则，以及这些原则在 OpenSpec 产物、规范文档与评审检查项中的落地

### Modified Capabilities

- `repository-checks`: 「Local repository check suite」需把 Java 热更形态与源码规模纳入检查覆盖面，并要求全量扫描而非仅增量抽样

## Impact

- 新增文件：`tools/checks/check_java_hotswap_shape.py`、`check_java_size.py`、`docs/development/architecture-principles.md`，以及整改拆分出的具名顶层类 `.java` 文件（数量按实际拆分结果登记）
- 修改文件：约 283 个存量手写 Java 文件（含 97 个 `simulation/` 包文件、18 个 `check_copyright.py` 基线文件），以及 25 个超长方法的等价拆分、`tools/check_all.py` 相关说明、`openspec/config.yaml`、`CODEBUDDY.md`、三页 `docs/development/`、`.github/workflows/ci.yml`
- **模拟逻辑与锁步确定性**：整改会触及 `CSimulation`、`CUnit`、JASS 与 `viewer5` 下的 Java 源码，但只做等价的结构改写（匿名类 → 具名顶层类、lambda → 显式循环/具名类、switch → if-else、超大文件拆分），**不得**改变 20 Hz 固定步长、不得引入未播种 RNG / 墙钟时间 / 线程调度，随机数仍用 `simulation.getSeededRandom()`；全部游戏状态仍在渲染线程访问，网络线程仍通过 `Gdx.app.postRunnable()` 回交
- **AGPL 与版权头**：18 个整改文件在 `check_copyright.py` 基线清单内，逐文件保留原版权声明（前 30 行内）；`check_copyright.py` 必须继续通过
- **War3 资产版本**：不影响支持范围，仍为 1.22–1.32.10（1.33+ 模型不支持、无 Lua）；不改资产解析、CASC 前缀与 ini 正斜杠路径约定
- 构建与依赖：不引入 Java 依赖或 Gradle 变更；Python 侧仍仅用标准库，CI 不新增第三方工具
