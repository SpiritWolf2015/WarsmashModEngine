# Proposal

## Why

前四轮 `converge-fdfparser-coverage` / `converge-shared-coverage` / `converge-server-coverage` / `converge-jassparser-coverage` 把四个模块的手写源码行覆盖率收敛到 98.56% / 82.31% / 85.07% / 46.96%；按 `module-coverage-convergence` 的选点判据复核，唯一剩余模块 `core` 手写源码 82441 行、185 个零覆盖包，主导洼地 `com/etheller/warsmash/parsers/jass`（10176 行，1029 个文件、5766 处 Gdx / `CSimulation` 导入）与 `viewer5/handlers/w3x/ui`（6763 行）强依赖图形上下文与游戏状态，主规格明确记为「高成本模块留待后续批次」，不宜作为单模块收敛样例。改按 `zero-coverage-logic-regression-tests` 的「排除生成源码后的零覆盖手写包 + 平台无关」判据在 `core` 内部选点：`com/hiveworkshop/rms/parsers/mdlx` 是最大的平台无关洼地（63 个文件、2973 行仅 69 行覆盖、4600 个分支仅 13 个覆盖，0 处图形 / 状态导入），且 `core/test/` 已有 `MdlxBinaryRoundTripTest` 的 `BinaryWriter` / `BinaryReader` / `MdlTokenOutputStream` 内存装配基建，可用内存字节数组与文本流补断言型回归单测。

## What Changes

- 在 `core/test/` 新增断言型 JUnit 5 回归单测，以 `com/hiveworkshop/rms/parsers/mdlx` 的块描述符、模型块、时间线与 MDL 文本流为主，辅以 `com/hiveworkshop/json`、`mpq/compression` / `mpq/compression/huffman`、`com/hiveworkshop/blizzard/casc/vfs` / `storage` 等同样无图形 / 状态导入的低覆盖包；用内存字节数组、内存文本流与固定输入断言字段往返、默认值、边界、非法输入与失败原因，而不是只求行被触达。
- 只新增测试源码，不改生产 Java 源码（确认生产缺陷才做最小等价改写并逐个本地提交）、不改 `build.gradle` 的 JaCoCo 配置与 `coverageMinimums`、不改 `tools/warsmash.py` 的 `COVERAGE_MIN` / `CHANGED_LINE_MIN` / `CHANGED_LINE_MIN_COVERABLE` / `GENERATED_COVERAGE_FILES`，不触及 `tools/checks/`、CI 步骤与 AOT 元数据。
- 实测收敛效果并同时报含生成源码与手写源码两套分母；`core` 按模块下限是否抬升**待人拍板**，未拍板不改版本化常量，也不把门禁通过写成整体覆盖率达标。
- 同步中文 `docs/development/build-and-test.md` 的测试现状与覆盖率小节，如实记录实测与相对结论、两套分母口径与待拍板状态。

## Capabilities

### New Capabilities

- `core-mdlx-logic-regression-tests`: core 内平台无关逻辑包（以 MDLX 模型块 / 时间线 / MDL 文本流为主）回归断言的可复现契约——用内存字节数组、文本流与等价类断言字段往返、默认值与失败原因，两套分母如实报告且阈值抬升须人拍板，冻结面与既有门禁不变。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；zero-coverage-logic-regression-tests 的选点与报告需求、test-coverage-tracking 的既有需求不改，本能力以新增 capability 承载。 -->

## Impact

- 代码范围：`core/test/**`（新增测试类）、`docs/development/build-and-test.md`，以及本 change 的四件套；生产 Java 源码与构建配置不变。
- **不触及 simulation 逻辑与锁步确定性**：只测平台无关的解析 / 数据模型 / 压缩与虚拟文件系统辅助类，不改 20 Hz 锁步固定步长、不改 `getSeededRandom()`、不引入未播种 RNG / 墙钟时间 / 线程调度；游戏状态仍只在渲染线程访问，网络线程仍通过 `Gdx.app.postRunnable()` 回交。被测类既有的时间与随机行为按实际观测值断言，不新增不确定性来源。
- **支持的 War3 资产版本不变**：仍为 1.22–1.32.10（1.27a 为 BLP/MPQ、1.32.10 为 DDS/CASC），不假设 1.33+ 模型格式或 Lua；MDX/MDL 测试用内存构造的字节数组与文本，不加载正版资产或地图。ini 路径继续只用正斜杠。
- 规范约束：新增 Java 测试源码同样纳入可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行、中文注释与 `check_java_format.py` 增量 ratchet；`assertThrows` 等用 try/catch 替代，不用 lambda 与匿名类；UTF-8 无 BOM / LF。
- **与变更行门禁的关系**：本变更只新增 `core/test/` 下的测试源码，不在 `<module>/src/<package>/<sourcefile>` 的 JaCoCo 映射内，因此不进入 `changed-line-coverage-gate` 的分母；`coverage` / `verify` 的既有判定行为保持不变。
- **分母口径披露**：`core` 无 `GENERATED_COVERAGE_FILES` / `GENERATED_COVERAGE_PACKAGES` 排除项，含生成源码与手写源码两套口径下 `core` 的分母同为 82441 行 / 34222 分支；两套总行分母（113617 / 91241）与总分支分母（45379 / 36405）的差异来自其它模块的生成源码，不是本模块的质量变化。本轮不改排除清单与按模块门禁配置，如实记录、不虚构达标。
