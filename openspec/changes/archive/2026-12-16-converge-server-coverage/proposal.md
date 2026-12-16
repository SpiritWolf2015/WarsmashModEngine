# Proposal

## Why

上一轮 `converge-shared-coverage` 把 `shared` 手写源码覆盖率收敛到 82.31%，验证了「收敛单个模块」路线可复用；`module-coverage-convergence` 的选点判据与 `converge-shared-coverage` 的 design D1 候选对比都指向下一个最小收敛面 `server`：手写源码仅 1104 行、覆盖 323 行（29.26%），零覆盖包 0 个、781 行未覆盖行中约 79% 集中在 `com/etheller/warsmash/networking/uberserver` 一个包，全部源码无 Gdx / LWJGL / AWT / Swing 依赖，且已有 2 个 JUnit 5 测试与 `LobbyEndToEndTest` 基建。与 `shared` 不同，`server` 的按模块门禁分母不含 protoc 生成源码，手写口径的抬升可直接体现在门禁口径上。

## What Changes

- 在 `server/test/` 新增断言型 JUnit 5 回归单测，用具名内存记录型 `GamingNetworkClientConnectionContext` / `GamingNetworkServerTracker` / `UserManager`、Netty `EmbeddedChannel` 与 JUnit 5 `@TempDir` 覆盖大厅业务逻辑的会话 / 建房 / 加入 / 频道 / 聊天 / 地图上传 / 游戏列表 / 槽位分支、tracker 事件名与参数、协议 envelope 字段与长度截断，以及 `users` 值对象、`PasswordAuthentication` 与 `AcceptedGameListKey` 的等价类；断言具体字段、次数与失败原因，而不是只求行被触达。
- 只新增测试源码，不改生产 Java 源码、不改 `build.gradle` 的 JaCoCo 配置与 `coverageMinimums`、不改 `tools/warsmash.py` 的 `COVERAGE_MIN` / `CHANGED_LINE_MIN` / `CHANGED_LINE_MIN_COVERABLE`，不触及 `tools/checks/`、CI 步骤与 AOT 元数据。
- 实测收敛效果并同时报含生成源码与手写源码两套分母；`server` 按模块下限是否抬升**待人拍板**，未拍板不改版本化常量，也不把门禁通过写成整体覆盖率达标。
- 同步中文 `docs/development/build-and-test.md` 的测试现状与覆盖率小节，如实记录实测与相对结论。

## Capabilities

### New Capabilities

- `server-lobby-logic-regression-tests`: server 大厅业务逻辑回归断言的可复现契约——用内存记录器与嵌入式通道断言会话、游戏与频道语义、字段截断和 tracker 事件，两套分母如实报告且阈值抬升须人拍板，冻结面与既有门禁不变。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；module-coverage-convergence 的选点与报告需求、test-coverage-tracking 的既有需求不改，本能力以新增 capability 承载。 -->

## Impact

- 代码范围：`server/test/**`（新增测试类）、`docs/development/build-and-test.md`，以及本 change 的四件套；生产 Java 源码与构建配置不变。
- **不触及 simulation 逻辑与锁步确定性**：只测 `server` 的大厅业务逻辑与协议写入器，不改 20 Hz 锁步固定步长、不改 `getSeededRandom()`、不引入未播种 RNG / 墙钟时间 / 线程调度；游戏状态仍只在渲染线程访问，网络线程仍通过 `Gdx.app.postRunnable()` 回交。被测类既有的 `System.currentTimeMillis()` / `Random` / `SecureRandom` 行为按实际观测值断言，不新增不确定性来源。
- **支持的 War3 资产版本不变**：仍为 1.22–1.32.10（1.27a 为 BLP/MPQ、1.32.10 为 DDS/CASC），不假设 1.33+ 模型格式或 Lua；ini 路径继续只用正斜杠。
- 规范约束：新增 Java 测试源码同样纳入可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行、中文注释与 `check_java_format.py` 增量 ratchet；`assertThrows` 等用 try/catch 替代，不用 lambda 与匿名类；UTF-8 无 BOM / LF。
- **与变更行门禁的关系**：本变更只新增 `server/test/` 下的测试源码，不在 `<module>/src/<package>/<sourcefile>` 的 JaCoCo 映射内，因此不进入 `changed-line-coverage-gate` 的分母；`coverage` / `verify` 的既有判定行为保持不变。
- **分母口径披露**：`server` 无 protoc / ANTLR 生成源码，含生成源码与手写源码两套口径下 `server` 的行 / 分支数与按模块 `jacocoTestCoverageVerification` 的 1104 行分母一致；两套总行分母（113616 / 91240）的差异来自其它模块的生成源码，不是本模块的质量变化。
