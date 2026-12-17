# Proposal

## Why

`cover-core-data-logic-packages` 在 `core` 内部按包选点后把 `core` 行覆盖从 7.77%（6404/82441）提升到 9.84%（8110/82441）、分支从 4.44%（1521/34222）提升到 5.72%（1959/34222），并按人拍板把按模块下限从 7.0% 抬到 8.8%；但 `core` 仍有 82441 行手写源码、227 个包 / 3589 个 `sourcefile`，主导洼地 `parsers/jass`（10176 行）与 `viewer5/handlers/w3x/ui`（6763 行）强依赖图形上下文与 `CSimulation` 状态，主规格明确记为「高成本模块留待后续批次」。因此沿用 `zero-coverage-logic-regression-tests` 的「排除生成源码后的零覆盖 / 低覆盖手写包 + 平台无关」判据，在 `core` 内部续第三批：以 JSON / 文本流、w3x 值对象、压缩与存档辅助包为主，复用 `core/test/` 已有的内存装配基建补断言型回归单测，而不是把整模块收敛写成已达成的目标。

## What Changes

- 在 `core/test/` 新增断言型 JUnit 5 回归单测，主选 `com/hiveworkshop/json`（682/1363 行、374/922 分支、13 文件）、`com/etheller/warsmash/units/custom`（409/681、90/364）、`mpq`（44/364、22/206）、`com/etheller/warsmash/parsers/w3x/doo`（14/161、1/36）、`w3e`（22/135、1/36）、`unitsdoo`（184/281、23/66）与 `objectdata`（81/322、8/154）、`com/hiveworkshop/blizzard/casc/trash`（88/312、9/84）、`storage`（176/395、54/146）、`vfs`（237/436、45/164）、`abilitybuilder/parser`（158/432、8/12）；辅以 `com/hiveworkshop/rms/parsers/mdlx`（1170/2973、230/4600）与 `com/etheller/warsmash/util`（835/1345、248/554）中无 `com.badlogic` / `CSimulation` / LWJGL / AWT 导入的文件。用内存字节数组、内存文本流、固定输入与具名记录器断言字段往返、默认值、写出字节数、token 序列、边界 / 非法输入等价类、失败原因与回调次数，而不是只求行被触达。
- 只新增测试源码，不改生产 Java 源码（确认生产缺陷才做最小等价改写并逐个本地提交）、不改 `build.gradle` 的 JaCoCo 配置与 `coverageMinimums`（`core` 现 8.8%，是否抬升**待人拍板**）、不改 `tools/warsmash.py` 的 `COVERAGE_MIN` / `CHANGED_LINE_MIN` / `CHANGED_LINE_MIN_COVERABLE` / `GENERATED_COVERAGE_FILES`，不触及 `tools/checks/`、CI 步骤与 AOT 元数据。
- 实测收敛效果并同时报含生成源码与手写源码两套分母；只报实测与相对结论，不把门禁通过写成整体覆盖率达标。
- 同步中文 `docs/development/build-and-test.md` 的测试现状与覆盖率小节，如实记录实测、两套分母口径与待拍板状态。

## Capabilities

### New Capabilities

- `core-parser-helper-regression-tests`: core 内 JSON / 文本流、w3x 值对象、压缩与存档辅助等平台无关逻辑包回归断言的可复现契约——用内存缓冲、文本流与具名记录器断言字段往返、默认值、分派结果与失败原因，两套分母如实报告且阈值抬升须人拍板，冻结面与既有门禁不变。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；zero-coverage-logic-regression-tests 的选点与报告需求、test-coverage-tracking 的既有需求、core-mdlx-logic-regression-tests 与 core-data-logic-regression-tests 的既有契约不改，本能力以新增 capability 承载。 -->

## Impact

- 代码范围：`core/test/**`（新增测试类）、`docs/development/build-and-test.md`，以及本 change 的四件套；生产 Java 源码与构建配置不变。
- **不触及 simulation 逻辑与锁步确定性**：只测平台无关的 JSON / 文本流、解析辅助、值对象与压缩 / 存档辅助类，不改 20 Hz 锁步固定步长、不改 `getSeededRandom()`、不引入未播种 RNG / 墙钟时间 / 线程调度；游戏状态仍只在渲染线程访问，网络线程仍通过 `Gdx.app.postRunnable()` 回交。被测类既有的时间与随机行为按实际观测值断言，不新增不确定性来源。含 `com.badlogic` / `CSimulation` / LWJGL / AWT 导入的文件按平台无关判据排除；`parsers/jass`（10176 行）与 `viewer5/handlers/w3x/ui`（6763 行）等主导洼地按 `module-coverage-convergence` 的「高成本模块留待后续批次」排除。
- **支持的 War3 资产版本不变**：仍为 1.22–1.32.10（1.27a 为 BLP/MPQ、1.32.10 为 DDS/CASC），不假设 1.33+ 模型格式或 Lua；测试用内存构造的字节数组与文本，不加载正版资产或地图。ini 路径继续只用正斜杠。
- 规范约束：新增 Java 测试源码同样纳入可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行、中文注释与 `check_java_format.py` 增量 ratchet；`assertThrows` 等用 try/catch 替代，不用 lambda 与匿名类；UTF-8 无 BOM / LF。
- **与变更行门禁的关系**：本变更只新增 `core/test/` 下的测试源码，不在 `<module>/src/<package>/<sourcefile>` 的 JaCoCo 映射内，因此不进入 `changed-line-coverage-gate` 的分母；`coverage` / `verify` 的既有判定行为保持不变。
- **分母口径披露**：`core` 无 `GENERATED_COVERAGE_FILES` / `GENERATED_COVERAGE_PACKAGES` 排除项，含生成源码与手写源码两套口径下 `core` 的分母同为 82441 行 / 34222 分支；两套总行分母（113617 / 91241）与总分支分母（45379 / 36405）的差异来自其它模块的生成源码，不是本模块的质量变化。本轮不改排除清单与按模块门禁配置，如实记录、不虚构达标。
