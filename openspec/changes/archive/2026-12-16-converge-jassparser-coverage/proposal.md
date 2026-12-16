# Proposal

## Why

前三轮 `converge-fdfparser-coverage` / `converge-shared-coverage` / `converge-server-coverage` 把三个模块的手写源码行覆盖率分别收敛到 98.56% / 82.31% / 85.07%，验证了「收敛单个模块」路线可复用；按 `module-coverage-convergence` 的选点判据复核剩余模块后，`jassparser` 是唯一满足「最小收敛面 + 无图形/状态依赖 + 已有 JUnit 5 基建」的候选：手写源码 5735 行、仅 299 行覆盖（5.21%）、8 个既有测试与 `jassparser/test/` 基建，`core` 82441 行且强依赖 Gdx / OpenGL / simulation 状态，按主 spec 的「高成本模块留待后续批次」排除。与前三轮不同，`jassparser` 的按模块门禁分母含 ANTLR 生成源码，且手写口径分母仍含 1700 行的 `JassParser.java`，收敛效果会被稀释，需按两套分母如实报告。

## What Changes

- 在 `jassparser/test/` 新增断言型 JUnit 5 回归单测，用内存装配的 AST 节点、作用域、值、visitor 与执行指令、具名记录器覆盖 JASS 解释器的表达式/语句/定义/作用域/执行指令/值转换与错误等价类；断言具体字段、次数与失败原因，而不是只求行被触达。
- 只新增测试源码，不改生产 Java 源码（确认生产缺陷才做最小等价改写并逐个本地提交）、不改 `build.gradle` 的 JaCoCo 配置与 `coverageMinimums`、不改 `tools/warsmash.py` 的 `COVERAGE_MIN` / `CHANGED_LINE_MIN` / `CHANGED_LINE_MIN_COVERABLE` / `GENERATED_COVERAGE_FILES`，不触及 `tools/checks/`、CI 步骤与 AOT 元数据。
- 实测收敛效果并同时报含生成源码与手写源码两套分母；`jassparser` 按模块下限是否抬升**待人拍板**，未拍板不改版本化常量，也不把门禁通过写成整体覆盖率达标。
- 同步中文 `docs/development/build-and-test.md` 的测试现状与覆盖率小节，如实记录实测与相对结论、生成源码稀释口径与待拍板状态。

## Capabilities

### New Capabilities

- `jass-interpreter-ast-regression-tests`: JASS 解释器 AST 与执行指令回归断言的可复现契约——用内存装配与具名记录器断言作用域、值、表达式、语句、定义、执行指令与 visitor 语义，两套分母如实报告且阈值抬升须人拍板，冻结面与既有门禁不变。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；module-coverage-convergence 的选点与报告需求、test-coverage-tracking 的既有需求不改，本能力以新增 capability 承载。 -->

## Impact

- 代码范围：`jassparser/test/**`（新增测试类）、`docs/development/build-and-test.md`，以及本 change 的四件套；生产 Java 源码与构建配置不变。
- **不触及 simulation 逻辑与锁步确定性**：只测 `jassparser` 的解释器 AST 与执行指令，不改 20 Hz 锁步固定步长、不改 `getSeededRandom()`、不引入未播种 RNG / 墙钟时间 / 线程调度；游戏状态仍只在渲染线程访问，网络线程仍通过 `Gdx.app.postRunnable()` 回交。被测类既有的时间与随机行为按实际观测值断言，不新增不确定性来源。
- **支持的 War3 资产版本不变**：仍为 1.22–1.32.10（1.27a 为 BLP/MPQ、1.32.10 为 DDS/CASC），不假设 1.33+ 模型格式或 Lua；ini 路径继续只用正斜杠。
- 规范约束：新增 Java 测试源码同样纳入可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行、中文注释与 `check_java_format.py` 增量 ratchet；`assertThrows` 等用 try/catch 替代，不用 lambda 与匿名类；UTF-8 无 BOM / LF。
- **与变更行门禁的关系**：本变更只新增 `jassparser/test/` 下的测试源码，不在 `<module>/src/<package>/<sourcefile>` 的 JaCoCo 映射内，因此不进入 `changed-line-coverage-gate` 的分母；`coverage` / `verify` 的既有判定行为保持不变。
- **分母口径披露**：`jassparser` 含生成源码门禁分母 6879 行、手写源码诊断分母 5735 行；手写口径仅排除 `net/warsmash/parsers/jass` 的 `SmashJassParser.java` / `SmashJassLexer.java`（1144 行），`com/etheller/interpreter` 的 ANTLR 生成 `JassParser.java`（1700 行）等 1812 行仍计入两套分母。本轮不改 `GENERATED_COVERAGE_FILES` 与按模块门禁配置，收敛带来的行/分支抬升在这两套分母下都会被稀释，如实记录、不虚构达标。
