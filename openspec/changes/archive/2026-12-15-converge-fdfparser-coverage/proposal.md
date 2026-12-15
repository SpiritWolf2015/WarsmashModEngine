# Proposal

## Why

两轮补测把总行覆盖率从 3.57% 抬到 5.81%（含生成源码）/ 6.09%（手写源码），但排除生成源码后 259 个手写包中仍有 197 个 0% 覆盖，广撒网式补测对百分比的抬升有限。用户拍板本轮**收敛单个模块**：与其继续按零覆盖包清单铺开，不如选一个手写源码规模小、无图形上下文依赖、已有 JUnit 5 基建的模块，把手写源码覆盖率补到较高水平，形成一个可收敛样例并验证「单模块目标」这条路线。`fdfparser` 手写源码仅 626 行（28.27% 行覆盖），零覆盖包只有一个 `com/etheller/warsmash/fdfparser`（225 行），其主体是 ANTLR visitor，可用 `CharStreams.fromString` 内存输入直接构造 lexer/parser 断言语义，不需要 Gdx / OpenGL / CSimulation，是收敛成本最低的候选。

## What Changes

- 在 `fdfparser/test/` 新增 JUnit 5 回归单测，按「内存 FDF 文本 → `FDFLexer`/`FDFParser` → 具名 visitor → 数据模型」的链路覆盖 `FrameDefinitionVisitor`、`FrameDefinitionFieldVisitor` 与 `com/etheller/warsmash/parsers/fdf/datamodel` 及其 `fields/visitor` 的剩余分支；断言具体字段值、模板继承、字符串表与等价类，而不是只求行被触达。
- 只新增测试源码与必要的测试内固定输入（内存字符串或临时文件由测试自身管理），不改生产 Java 源码、不改 `build.gradle` 的 JaCoCo 配置与 `coverageMinimums`、不改 `tools/warsmash.py` 的 `COVERAGE_MIN` / `CHANGED_LINE_MIN` / `CHANGED_LINE_MIN_COVERABLE`，不触及 `tools/checks/`、CI 步骤与 AOT 元数据。
- 实测收敛效果并同时报含生成源码与手写源码两套分母；按模块下限是否抬升**待人拍板**，未拍板不改版本化常量，也不把门禁通过写成整体覆盖率达标。
- 同步中文 `docs/development/build-and-test.md` 的测试现状与覆盖率小节，如实记录实测与相对结论。

## Capabilities

### New Capabilities

- `module-coverage-convergence`: 单模块覆盖率收敛的可复现契约——按可收敛性选点、用内存输入覆盖 ANTLR 解析链路、两套分母下如实报告增长且阈值抬升须人拍板，冻结面与既有门禁不变。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；logic-layer-regression-tests 的「阈值抬升须人拍板」与 test-coverage-tracking 的既有需求不改，本能力以新增 capability 承载。 -->

## Impact

- 代码范围：`fdfparser/test/**`（新增测试类）、`docs/development/build-and-test.md`，以及本 change 的四件套；生产 Java 源码与构建配置不变。
- **不触及 simulation 逻辑与锁步确定性**：只测 `fdfparser` 的解析与数据模型，不改 20 Hz 锁步固定步长、不改 `getSeededRandom()`、不引入未播种 RNG / 墙钟时间 / 线程调度；游戏状态仍只在渲染线程访问，网络线程仍通过 `Gdx.app.postRunnable()` 回交。
- **支持的 War3 资产版本不变**：仍为 1.22–1.32.10（1.27a 为 BLP/MPQ、1.32.10 为 DDS/CASC），不假设 1.33+ 模型格式或 Lua；ini 路径继续只用正斜杠。
- 规范约束：新增 Java 测试源码同样纳入可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行、中文注释与 `check_java_format.py` 增量 ratchet；`assertThrows` 等用 try/catch 替代，不用 lambda 与匿名类；UTF-8 无 BOM / LF。
- **与变更行门禁的关系**：本变更只新增 `fdfparser/test/` 下的测试源码，不在 `<module>/src/<package>/<sourcefile>` 的 JaCoCo 映射内，因此不进入 `changed-line-coverage-gate` 的分母；`coverage` / `verify` 的既有判定行为保持不变。
