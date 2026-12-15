# Design

## Context

动机与范围见 `proposal.md` 的 Why，需求契约见 `specs/module-coverage-convergence/spec.md`。现状与约束（本机只读实测与源码核对）：

- `python tools/warsmash.py coverage --exclude-generated` 实测：总行 5.81%（6599/113616）、总分支 3.35%；手写源码总行 6.09%（5555/91240）、总分支 3.22%。排除生成源码后 259 个手写包中 197 个 covered=0，共 53090 条未覆盖行；其中 149 个纯逻辑零覆盖包、13896 行无 Gdx / LWJGL / AWT / Swing 导入。
- 单模块候选对比（均为手写源码口径）：`fdfparser` 626 行、已覆盖 177 行（28.27%），零覆盖包仅 `com/etheller/warsmash/fdfparser` 一个（225 行），另有 `datamodel` 81/238 与 `fields/visitor` 41/108 部分覆盖；`shared` 1334 行、已覆盖 281 行（21.06%），零覆盖包 4 个（`net/warsmash/uberserver` 264 行等）且涉及网络写入器。`fdfparser` 收敛面更小、依赖更纯，符合「按可收敛性选点」。
- `fdfparser` 零覆盖包构成：`FrameDefinitionVisitor.java` 123 行、`FrameDefinitionFieldVisitor.java` 70 行、`Main.java` 17 行、`TestFDFParserBuilder.java` 8 行、`MainAnon901.java` 7 行、`FDFParserBuilder.java` 0 行。两个 visitor 继承 `FDFBaseVisitor`，输入是 ANTLR `FDFParser.*Context`，可用 `CharStreams.fromString` → `FDFLexer` → `CommonTokenStream` → `FDFParser` → `visit(...)` 全内存链路构造，无需文件、图形上下文或游戏状态；`FDFParserBuilder` 是接口、`TestFDFParserBuilder` 用 `CharStreams.fromFileName`，`Main` / `MainAnon901` 是 log4j CLI 与错误监听器。
- `fdfparser/build.gradle` 已配 `sourceSets.test.java.srcDirs = ["test/"]`、`testImplementation "org.junit.jupiter:junit-jupiter:5.10.2"`、`testRuntimeOnly` launcher 与 `useJUnitPlatform()`；`fdfparser/test/` 现有 `FrameClassTest`、`FrameDefinitionTest`、`FrameDefinitionFieldTest` 三个 JUnit 5 测试。ANTLR 生成源码在 `build/generated-src`，`generateGrammarSource` 带 `-visitor -no-listener`，`compileJava` 依赖它。
- 既有门禁：`build.gradle` 的按模块 `coverageMinimums`（core 4.9%、shared 5.5%、server 25%、jassparser 2.5%、fdfparser 1.0%）、`tools/warsmash.py` 的 `COVERAGE_MIN = 0.052` 与 `CHANGED_LINE_MIN = 0.80` / `CHANGED_LINE_MIN_COVERABLE = 20`。新增测试源码位于 `fdfparser/test/`，不在 `<module>/src/<package>/<sourcefile>` 的 JaCoCo 映射内，因此不进入变更行分母；`coverage` / `verify` 行为不变。
- 硬约束：可热更 Java 25 语法子集（禁 record / sealed / permits / 紧凑源文件 / 模块导入 / 预览特性）、H1/H2/H3/H4、2000/200 有效行、中文注释、`check_java_format.py` 增量 ratchet（`--base origin/main`）、`check_java_hotswap_shape.py` 与 `check_java_size.py` 全量硬门禁；`assertThrows` 用 try/catch 替代，不用 lambda 与匿名类。不新增 `tools/checks/check_*.py`、不改 CI 步骤、不改 15 项冻结脚本 / 16 项检查数 / 8 维度 / AOT 权威文本与依赖版本线；`git fetch` / `pull` 等远端同步仅程序员手动。
- 用户工作方式偏好：阈值数值逐次人拍板；先起 OpenSpec change 规划、评审后再 apply；运维能力一律收敛到 `tools/warsmash.py`；本地提交后报告 hash 并明确未推送。

## Goals / Non-Goals

**Goals:**

- 把 `fdfparser` 手写源码的行/分支覆盖率显著抬升，形成一个可收敛的单模块样例；用内存 FDF 文本覆盖解析链路并断言具体语义。
- 以测促修：等价类真红先核对契约，确认生产缺陷才做最小等价改写并逐个本地提交。
- 同时实测含生成源码与手写源码两套分母，只报实测与相对结论；冻结面、既有门禁与确定性不变。

**Non-Goals:**

- 不为凑行数补无断言的「触达型」测试，不改生产 Java 源码以外的实现（缺陷修复除外）。
- 不设「项目整体 80%」目标，不追溯补测 UI / 渲染 / JASS / simulation 状态层，不把本轮收敛结论推广为其他模块可达。
- 不新增框架或依赖，不改 `build.gradle` 的 JaCoCo 配置、不新增 CI 步骤、`tools/checks/` 脚本或 AOT 元数据。

## Decisions

### D1 选 `fdfparser` 作为唯一收敛模块，按可收敛性而非行数排序

判据：手写源码规模（626 vs 1334 行）、零覆盖包集中度（1 个 225 行 vs 4 个 365 行）、是否有图形/状态依赖（无 vs 网络写入器）、已有 JUnit 5 基建（3 个测试文件）。`shared` 与状态层 `abilitybuilder` 记为本轮范围外，留给后续批次。
- 备选：按零覆盖未覆盖行数取最大包（`abilitybuilder/behavior/action/unit` 752 行等）。**不采纳**——需构造 `CSimulation` / `CUnit`，触及 20 Hz 锁步与渲染线程状态所有权，构造成本高且违背 spec 的选点约束。
- 备选：同时收敛两个模块。**不采纳**——用户拍板「收敛单个模块」，且两模块并行会稀释「单模块样例」的可复现性。

### D2 用全内存 ANTLR 链路断言语义，不依赖资产文件

测试自建 `FDFLexer(CharStreams.fromString(text))` → `CommonTokenStream` → `FDFParser`，再用具名 visitor 访问 `program()` 或具体 `*Context`，断言 `FrameTemplateEnvironment` 的模板/装饰字符串、`FrameDefinition` 的字段集合与各类 `FrameDefinitionField` 的取值、visitor 分派结果、模板继承与重复字段、空/最小/畸形输入的默认值与错误行为。固定输入用 Java 字符串常量或文本块（文本块属允许的可热更 Java 25 子集）；不读 `core/assets`、不依赖 X11。
- 备选：复用 `TestFDFParserBuilder.build(path)` 读真实 FDF 文件。**不采纳**——`CharStreams.fromFileName` 需要仓库外资产或临时文件，且会引入文件系统与路径依赖，偏离「内存输入」契约。
- 备选：为 visitor 的每个分支写一个独立测试类。**不采纳**——文件数激增且重复构造 lexer/parser，用一个或少数测试类按等价类分组即可。

### D3 三批推进，每批以门禁与构建验证

1. 解析链路批：`FrameDefinitionVisitor` 的字符串表/模板/include/frame 定义分支与 `FrameDefinitionFieldVisitor` 的字段构造与分派分支，用内存 FDF 片段覆盖 visitor 主体。
2. 数据模型批：`datamodel`（81/238）与 `fields/visitor`（41/108）尚未触达的分支，含 `FrameTemplateEnvironment`、`FrameDefinition`、`FrameClass` 与 `Get*FieldVisitor` 的边界/空值/等价类。
3. CLI 与错误处理批（视实测决定）：`Main.main(new String[0])` 的无参分支、`TestFDFParserBuilder` 的 IO 异常包装、`MainAnon901.syntaxError` 的语法错误诊断；`Main`/`MainAnon901` 依赖 log4j 但不需要图形上下文，可用固定输入触发，不为覆盖静态 LOGGER 引入额外框架。
每批结束跑 `./gradlew fdfparser:test`、`python tools/checks/check_java_format.py --base origin/main`、`python tools/check_all.py`、`./gradlew build` 与 `python tools/warsmash.py coverage --exclude-generated`。

### D4 真红按契约核对，生产缺陷最小等价改写并逐个提交

断言失败先核对被测类的公开契约与上游语义：属测试构造错误的按契约修正断言，不放宽；确认为生产缺陷的做最小等价改写（不改 20 Hz 步长、不引入未播种 RNG / 墙钟时间 / 线程调度），每个缺陷一个中文本地提交并报告 hash（明确未推送）。触及生产 Java 源码时按增量 ratchet 「改动到哪个文件就收敛哪个文件」一并收敛存量格式问题。

### D5 两套分母实测与阈值拍板

收敛后同时记录 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 的逐模块与总行/分支数值，只报实测与相对变化。`fdfparser` 按模块下限（现 1.0%）是否抬升**待人拍板**；拍板则同步 `build.gradle` 的 `coverageMinimums` 与 `docs/development/build-and-test.md` 并重新实测，未拍板则保持常量并在文档如实说明。不把门禁通过写成覆盖率达标，也不改 `COVERAGE_MIN` 与变更行门禁常量。

实施记录（阈值经人拍板）：`coverageMinimums.fdfparser` 由 0.010 抬到 0.750，其余四个模块不动。三批共新增 7 个测试文件（`FdfTestSupport`、`InMemoryFDFParserBuilder`、`FrameDefinitionVisitorTest`、`FrameDefinitionFieldVisitorTest`、`GetFieldVisitorTest`、`FdfDataModelHelpersTest`、`FdfCliTest`）；`fdfparser` 手写行由 177/626（28.27%）提升到 617/626（98.56%）、分支由 0/72 提升到 70/72（97.22%），含生成源码行由 177/1589（11.14%）提升到 1320/1589（83.07%）、分支 185/255（72.55%）；两套总行口径分别由 5.81% → 6.81%、6.09% → 6.57%，总分支 3.35% → 3.75% 与 3.22% → 3.41%。等价类真红 1 处为测试构造错误（`INHERITS "Base"` 后自身 `Width 0.3` 覆盖继承值），按契约修正并补上继承字段断言，未发现生产缺陷、无缺陷提交。剩余 9 行是 `Main` / `TestFDFParserBuilder` 需真实 FDF 文件的成功路径，按 D2 内存输入口径不补。

### D6 文档与冻结面口径

`docs/development/build-and-test.md` 的「测试现状」与「测试覆盖率」小节补单模块收敛选点、批次、实测数值与「两套分母差异不是质量变化」的口径，维护 `last_updated` 与四向 See also。`git diff --stat` 不得含 `tools/checks/`、`.github/workflows/`、冻结脚本、AOT 元数据与依赖版本线。

## Risks / Trade-offs

- 收敛上限：626 行手写源码中 `Main` / `MainAnon901` 的 CLI 行与 log4j 静态初始化不易触达，且 `FDFParserBuilder` 接口无插桩行；因此「收敛到较高水平」应是实测后的相对结论，不预设 80% 之类数值目标，也不虚构达标。
- ANTLR 生成源码依赖：`fdfparser/build/generated-src` 由 `generateGrammarSource` 生成并纳入 `sourceSets.main`，测试引用其 `FDFParser.*Context` 类型；语法文件未改，生成源码稳定，但要避免把生成源码的覆盖率误记为本轮成果。
- 语义断言成本：visitor 分支众多，需按等价类挑选固定 FDF 片段；片段语法错误会表现为解析异常而非断言失败，真红诊断需区分「测试片段写错」与「生产缺陷」。
- 变更行门禁：只加测试源码不进分母，`verify` 链仍会跑既有 `COVERAGE_MIN` 与变更行判定；若将来改动生产源码，需按 `CHANGED_LINE_MIN = 0.80` 补测相应变更行。
- 脚本与门禁冻结：CI 现有 14 个 run 步骤不跑 `warsmash.py coverage` / `verify`，本轮文档与门禁口径与既有 `COVERAGE_MIN` 一致，属于本地 ops 链的实测记录。

## Migration Plan

无数据或配置迁移。实施顺序：选点复核（D1）→ 三批内存输入测试（D2/D3）→ 真红核对与逐个提交（D4）→ 两套分母实测与阈值拍板（D5）→ 文档同步（D6）→ 集成验收（`python tools/check_all.py`、`python tools/warsmash.py check` / `verify`、`./gradlew build`、`openspec validate --strict converge-fdfparser-coverage`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`）→ 本地提交（不推送）。回退策略：三批测试与文档同步分别是独立本地提交，可分别 revert；无生产缺陷时不产生缺陷提交。

## Architecture Principles Compliance

- **SRP**：测试按解析链路、数据模型、CLI 三批分组，每组只断言一类语义；不修改生产类的职责边界，触及且方向正确。
- **OCP**：通过新增测试源码扩展验证面，不改 `fdfparser/build.gradle` 的测试接线与 JaCoCo 配置，触及。
- **LSP**：不新增继承层次、不改 `FDFBaseVisitor` / `FrameDefinitionFieldVisitor` 等接口契约，未触及。
- **DIP**：测试依赖 ANTLR 的抽象 `CharStreams` / visitor 访问结果与数据模型公开 API，不依赖具体资产路径或 OpenGL 上下文，触及且方向正确。
- **ISP**：不新增或拆分接口，未触及。
- **LoD**：断言只取 visitor 返回值与数据模型 getter，不深入被测类内部协作对象，触及。
- **CARP**：复用现有 JUnit 5 基建、`CharStreams.fromString` 与既有 `Get*FieldVisitor`，不引入新框架，触及且方向正确。
- 以上原则均不用于放宽 Java 源码门禁（可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行）、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。
