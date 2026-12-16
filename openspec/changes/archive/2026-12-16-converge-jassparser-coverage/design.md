# Design

## Context

动机与范围见 `proposal.md` 的 Why，需求契约见 `specs/jass-interpreter-ast-regression-tests/spec.md`。现状与约束（本机只读实测与源码核对）：

- `python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 实测：总行 11.32%（12864/113617）、总分支 6.94%（3149/45379）；手写源码总行 8.14%（7429/91241）、总分支 4.65%（1693/36405）。`jassparser` 含生成源码行 299/6879（4.35%）、分支 48/2235（2.15%），手写源码行 299/5735（5.21%）、分支 48/1415（3.39%）；两套口径的差额 1144 行 / 820 分支来自 `net/warsmash/parsers/jass` 的 `SmashJassParser.java` / `SmashJassLexer.java`。
- 手写口径逐包洼地：`com/etheller/interpreter` 1812 行 0%（其中 ANTLR 生成的 `JassParser.java` 1700 行、`JassLexer.java` 32 行、`JassBaseVisitor.java` 80 行）、`com/etheller/interpreter/ast/execution/instruction` 740 行 0.41%、`.../ast/scope` 666 行 9.31%、`.../ast/value/visitor` 452 行 0.22%、`.../ast/expression/visitor` 263 行 0%、`.../ast/definition` 227 行 9.25%、`.../ast/value` 467 行 13.49%、`.../ast/value/visitor/cast` 138 行 0%、`.../ast/statement` 128 行 0.78%、`net/warsmash/parsers/jass/util` 90 行 0%、`.../ast/scope/trigger` 74 行 0%。即手写口径分母中仍有 1812 行 ANTLR 生成源码未列入 `GENERATED_COVERAGE_FILES`，会稀释抬升幅度。
- 候选对比（手写源码口径）：`jassparser` 5735 行、5.21%、8 个既有测试且 `jassparser/src` 无 `com.badlogic` / `org.lwjgl` / `java.awt` / `javax.swing` 导入；`core` 82441 行、5.43%，主导洼地 `parsers/jass`（10176 行）、`viewer5/handlers/w3x/ui`（6763 行）、`simulation`（6451 行）等强依赖 Gdx / OpenGL / `CSimulation` 状态，按 `module-coverage-convergence` 的「高成本模块留待后续批次」排除。上轮 `converge-server-coverage` 的 design D1 把 `jassparser` 记为本轮范围外（收敛面约为 `server` 的 5 倍、生成/转写大块稀释口径）；前三轮收敛后它是唯一剩余可行候选，按同一「最小收敛面 + 已有测试基建 + 无图形/状态依赖」判据选为第四个模块。
- `jassparser/build.gradle` 已配 `sourceSets.test.java.srcDirs = ["test/"]`、`testImplementation "org.junit.jupiter:junit-jupiter:5.10.2"`、`testRuntimeOnly` launcher 与 `useJUnitPlatform()`；`jassparser/test/` 现有 8 个测试（`ArithmeticSignsTest`、`DefaultNativeFunctionTest`、`JassNativeManagerTest`、`JassParameterDefinitionTest`、`GlobalScopeTest`、`LiteralJassTypeTokenTest`、`JassProgramTest`、`JassTypeTest`），已示范用 `GlobalScope` / `DefaultScope` / `LiteralJassTypeToken` 的内存装配断言。`sourceSets.main.java.srcDirs = ["src/", "build/generated-src"]`，ANTLR 生成源码位于 `build/generated-src`，不入库。
- 可单测性核对：AST 节点、值、visitor 与执行指令均为具名顶层类（受 H1 一文件一主体约束），无图形上下文与资产依赖；可用固定输入装配断言作用域解析、类型/值转换、表达式/语句求值、执行指令指针与 visitor 分派；具名记录器实现既有接口契约即可断言回调次数与失败原因。`JassParser.java` 等 ANTLR 生成源码不补测，按 `--exclude-generated` 现有排除清单口径如实留痕。
- 既有门禁：`build.gradle` 的按模块 `coverageMinimums`（core 4.9%、shared 24%、server 75%、jassparser 2.5%、fdfparser 75%）、`tools/warsmash.py` 的 `COVERAGE_MIN = 0.052` 与 `CHANGED_LINE_MIN = 0.80` / `CHANGED_LINE_MIN_COVERABLE = 20`。`jassparser` 按模块门禁分母含 ANTLR 生成源码（6879 行），新增测试源码位于 `jassparser/test/`，不在 `<module>/src/<package>/<sourcefile>` 的 JaCoCo 映射内，不进入变更行分母。
- 硬约束：可热更 Java 25 语法子集（禁 record / sealed / permits / 紧凑源文件 / 模块导入 / 预览特性）、H1/H2/H3/H4、2000/200 有效行、中文注释、`check_java_format.py` 增量 ratchet（`--base origin/main`）、`check_java_hotswap_shape.py` 与 `check_java_size.py` 全量硬门禁；`assertThrows` 用 try/catch 替代，不用 lambda 与匿名类。不新增 `tools/checks/check_*.py`、不改 CI 步骤、不改 15 项冻结脚本 / 16 项检查数 / 8 维度 / AOT 权威文本与依赖版本线；`git fetch` / `pull` 等远端同步仅程序员手动。
- 用户工作方式偏好：阈值数值逐次人拍板；先起 OpenSpec change 规划、评审后再 apply；运维能力一律收敛到 `tools/warsmash.py`；本地提交后报告 hash 并明确未推送；日常重负载开发在 VirtualBox Debian 13 XFCE VM 上做，本机只做轻量只读查看与文件读写（VM 副本需按 `git ls-files` 清单归一化 LF 并建最小 git 基线，否则门禁全红）。

## Goals / Non-Goals

**Goals:**

- 把 `jassparser` 手写源码的行/分支覆盖率显著抬升，形成第四个可收敛的单模块样例；用内存 AST 装配与具名记录器断言作用域、值、表达式、语句、定义、执行指令与 visitor 语义。
- 以测促修：等价类真红先核对契约，确认生产缺陷才做最小等价改写并逐个本地提交。
- 同时实测含生成源码与手写源码两套分母，只报实测与相对结论，明确生成源码稀释口径；冻结面、既有门禁与确定性不变。

**Non-Goals:**

- 不为凑行数补无断言的「触达型」测试，不给 ANTLR 生成源码（`JassParser.java` / `JassLexer.java` / `JassBaseVisitor.java` / `SmashJassParser.java` / `SmashJassLexer.java`）补测，不改生产 Java 源码以外的实现（缺陷修复除外）。
- 不设「项目整体 80%」目标，不追溯补测 UI / 渲染 / simulation 状态层，不改 `GENERATED_COVERAGE_FILES` 或按模块门禁分母。
- 不新增框架或依赖，不改 `build.gradle` 的 JaCoCo 配置、不新增 CI 步骤、`tools/checks/` 脚本或 AOT 元数据；不为新增测试启动真实网络服务或加载地图资产。

## Decisions

### D1 选 `jassparser` 作为第四个收敛模块，沿用上轮选点判据

判据：手写源码规模（5735 行，剩余模块最小）、无图形/状态依赖（`jassparser/src` 无 Gdx / LWJGL / AWT 导入）、已有 JUnit 5 基建与 8 个既有测试。
- 备选：按未覆盖行数取最大模块（`core` 约 7.8 万行）。**不采纳**——主导洼地强依赖 Gdx / OpenGL / `CSimulation` 状态与重 fixture 装配，违背 `module-coverage-convergence` 的「高成本模块留待后续批次」与主 spec 场景。
- 备选：同时收敛两个模块或改写 `GENERATED_COVERAGE_FILES` 让分母更好看。**不采纳**——用户要求「下一个模块」，且放宽排除清单属于改 `tools/warsmash.py` 常量与冻结面，会把口径调整写成质量变化；本轮只如实披露稀释。

### D2 用内存 AST 装配与具名记录器断言语义

用固定输入装配 AST 节点、作用域、值、visitor 与执行指令，具名记录器断言回调次数、原因与失败分支；沿用既有 8 个测试的 `GlobalScope` / `DefaultScope` / `LiteralJassTypeToken` 装配手法，不加载 `.w3x`、不启动 `WarsmashGdxMapScreen`、不引入线程调度或图形上下文。
- 备选：用 Mockito 等新框架生成记录器。**不采纳**——需新增依赖、许可与 roadmap 记录，且具名顶层类已足够覆盖契约并满足 H1 一文件一主体。
- 备选：从 `Jass.g4` 走完整 ANTLR 解析链做集成测试。**不采纳**——生成的 `JassParser` 属生成源码，不补测；且完整链装配成本高、断言的是生成代码行为而非本轮目标的手写 AST 语义。

### D3 三批推进，每批以门禁与构建验证

1. 值与表达式/visitor 批：`JassType` / 各 `JassValue` 与 cast visitor、算术与表达式节点、表达式 visitor 的分派与等价类。
2. 作用域、定义与语句批：`GlobalScope` / `DefaultScope` / `ScopedScope` / `StructScope` 的函数与变量解析、函数/参数/库定义、语句节点、trigger 与 variableevent 的回调次数与失败原因。
3. 执行指令与工具批：`.../ast/execution/instruction` 的指令指针、循环与局部变量、`JassProgram` / `JassVisitor` 工具类，以及 `net/warsmash/parsers/jass/util` 中无需真实端口的分支（视实测决定深度）。
每批结束跑 `./gradlew jassparser:test`、`python tools/checks/check_java_format.py --base origin/main`、`python tools/check_all.py`、`./gradlew build` 与 `python tools/warsmash.py coverage --exclude-generated`。

### D4 真红按契约核对，生产缺陷最小等价改写并逐个提交

断言失败先核对被测类的公开契约与上游语义：属测试构造错误的按契约修正断言，不放宽；确认为生产缺陷的做最小等价改写（不改 20 Hz 步长、不引入未播种 RNG / 墙钟时间 / 线程调度），每个缺陷一个中文本地提交并报告 hash（明确未推送）。触及生产 Java 源码时按增量 ratchet 「改动到哪个文件就收敛哪个文件」一并收敛存量格式问题。

### D5 两套分母实测与阈值拍板

收敛后同时记录 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 的逐模块与总行/分支数值，只报实测与相对变化，明确按模块分母 6879 行、手写诊断分母 5735 行，且 `com/etheller/interpreter` 的 1812 行 ANTLR 生成源码仍计入两套分母、稀释抬升。`jassparser` 按模块下限（现 2.5%，分母 6879 行含生成源码）是否抬升**待人拍板**；拍板则同步 `coverageMinimums` 与 `docs/development/build-and-test.md` 并重新实测，未拍板则保持常量并在文档如实说明待拍板状态。不把门禁通过写成覆盖率达标，也不改 `COVERAGE_MIN` 与变更行门禁常量。

### D6 文档与冻结面口径

`docs/development/build-and-test.md` 的「测试现状」与「测试覆盖率」小节补第四个收敛模块、三批补测、两套分母实测与「分母差异不是质量变化」口径、生成源码稀释披露、变更行门禁分母不受影响、CI 不自动执行 ops 链门禁的披露，维护 `last_updated` 与四向 See also。`git diff --stat` 不得含 `tools/checks/`、`.github/workflows/`、冻结脚本、AOT 元数据与依赖版本线。

## Risks / Trade-offs

- 生成源码稀释：按模块门禁分母含 `SmashJassParser` / `SmashJassLexer`（1144 行），手写诊断分母含 `JassParser` 等 ANTLR 转写（1812 行）；本轮不改排除清单，抬升幅度在两套口径下都会明显小于同等行数的前几轮，如实记录、不预设 80% 之类数值目标。
- 转写大块：`InstructionAppendingJassStatementVisitor.java`（约 36KB）与 `GlobalScope.java`（约 29KB）是机械拆分/转写产物，装配成本较高；单类 ≤2000 / 单方法 ≤200 有效行仍适用于测试源码，视实测决定补测深度，不强行覆盖每个分支。
- 记录器规模：具名顶层类各自独立文件、体量较大但属测试源码，不进生产行分母；H1 一文件一主体与中文注释、增量 ratchet 仍适用。
- 变更行门禁：只加测试源码不进分母，`verify` 链仍会跑既有 `COVERAGE_MIN` 与变更行判定；若将来改动生产源码，需按 `CHANGED_LINE_MIN = 0.80` 补测相应变更行。
- 脚本与门禁冻结：CI 现有 14 个 run 步骤不跑 `warsmash.py coverage` / `verify`，本轮文档与门禁口径与既有 `COVERAGE_MIN` 一致，属于本地 ops 链的实测记录。

## Migration Plan

无数据或配置迁移。实施顺序：选点复核（D1）→ 三批内存装配测试（D2/D3）→ 真红核对与逐个提交（D4）→ 两套分母实测与阈值拍板（D5）→ 文档同步（D6）→ 集成验收（`python tools/check_all.py`、`python tools/warsmash.py check` / `verify`、`./gradlew build`、`openspec validate --strict converge-jassparser-coverage`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`）→ 本地提交（不推送）。回退策略：三批测试与文档同步分别是独立本地提交，可分别 revert；无生产缺陷时不产生缺陷提交。

## Open Questions

- `jassparser` 按模块下限的抬升值待人拍板；拍板前不改 `coverageMinimums`，该数值不影响测试内容、方案与任务拆分。

## Architecture Principles Compliance

- **SRP**：测试按值/表达式、作用域/定义/语句、执行指令三批分组，每组只断言一类语义；不修改生产类的职责边界，触及且方向正确。
- **OCP**：通过新增测试源码扩展验证面，不改 `jassparser/build.gradle` 的测试接线与 JaCoCo 配置，触及。
- **LSP**：不新增生产继承层次，具名记录器实现既有接口契约，未触及。
- **DIP**：测试依赖 AST 抽象与内存装配，不依赖具体图形上下文或资产，触及且方向正确。
- **ISP**：不新增或拆分接口，未触及。
- **LoD**：断言只取装配结果与记录器事件值，不深入被测类内部协作对象，触及。
- **CARP**：复用既有 8 个测试的 `GlobalScope` / `DefaultScope` 装配手法，不引入新框架，触及且方向正确。
- 以上原则均不用于放宽 Java 源码门禁（可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行）、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。
