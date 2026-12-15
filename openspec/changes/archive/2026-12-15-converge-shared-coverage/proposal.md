# Proposal

## Why

上一轮 `converge-fdfparser-coverage` 把 `fdfparser` 手写源码覆盖率收敛到 98.56%，验证了「收敛单个模块」这条路可行；`module-coverage-convergence` 的 design D1 已把 `shared` 记为「留给后续批次」的候选。当前 `shared` 手写源码仅 1334 行、覆盖 281 行（21.06%），4 个零覆盖包共 365 行且全部无 Gdx / LWJGL / AWT / Swing 依赖：`net/warsmash/uberserver` 264 行是协议写入器与通知器、`com/etheller/warsmash/util` 56 行是 `War3ID` / `RawcodeUtils` 纯工具、`net/warsmash/map` 41 行是地图下载器、`net/warsmash/nio/util` 4 行是回调接口。模块已有 6 个 JUnit 5 测试与 `EmbeddedChannel` 编解码往返基建，是第二个收敛成本最低的模块，可继续按同一路线抬升可追踪覆盖率而不设「项目整体 80%」目标。

## What Changes

- 在 `shared/test/` 新增 JUnit 5 回归单测，用内存 `ByteBuffer`、Netty `EmbeddedChannel` 与 JUnit 5 `@TempDir` 临时文件覆盖 `net/warsmash/uberserver` 协议写入器与通知器、`War3ID` / `RawcodeUtils`、地图下载器序列语义、回调接口与枚举，以及 `com/etheller/warsmash/networking` / `codec` / `lobby/state` 尚未触达的分支；断言具体协议字段、转发次数、长度截断与序列错误行为，而不是只求行被触达。
- 只新增测试源码，不改生产 Java 源码、不改 `build.gradle` 的 JaCoCo 配置与 `coverageMinimums`、不改 `tools/warsmash.py` 的 `COVERAGE_MIN` / `CHANGED_LINE_MIN` / `CHANGED_LINE_MIN_COVERABLE`，不触及 `tools/checks/`、CI 步骤与 AOT 元数据。
- 实测收敛效果并同时报含生成源码与手写源码两套分母；`shared` 按模块下限是否抬升**待人拍板**，未拍板不改版本化常量，也不把门禁通过写成整体覆盖率达标。
- 同步中文 `docs/development/build-and-test.md` 的测试现状与覆盖率小节，如实记录实测与相对结论。

## Capabilities

### New Capabilities

- `network-protocol-regression-tests`: shared 网络协议层回归断言的可复现契约——用内存通道与临时文件断言协议字段与序列语义、两套分母如实报告且阈值抬升须人拍板，冻结面与既有门禁不变。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；module-coverage-convergence 的选点与报告需求、test-coverage-tracking 的既有需求不改，本能力以新增 capability 承载。 -->

## Impact

- 代码范围：`shared/test/**`（新增测试类）、`docs/development/build-and-test.md`，以及本 change 的四件套；生产 Java 源码与构建配置不变。
- **不触及 simulation 逻辑与锁步确定性**：只测 `shared` 的网络协议栈，不改 20 Hz 锁步固定步长、不改 `getSeededRandom()`、不引入未播种 RNG / 墙钟时间 / 线程调度；游戏状态仍只在渲染线程访问，网络线程仍通过 `Gdx.app.postRunnable()` 回交。
- **支持的 War3 资产版本不变**：仍为 1.22–1.32.10（1.27a 为 BLP/MPQ、1.32.10 为 DDS/CASC），不假设 1.33+ 模型格式或 Lua；ini 路径继续只用正斜杠。
- 规范约束：新增 Java 测试源码同样纳入可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行、中文注释与 `check_java_format.py` 增量 ratchet；`assertThrows` 等用 try/catch 替代，不用 lambda 与匿名类；UTF-8 无 BOM / LF。
- **与变更行门禁的关系**：本变更只新增 `shared/test/` 下的测试源码，不在 `<module>/src/<package>/<sourcefile>` 的 JaCoCo 映射内，因此不进入 `changed-line-coverage-gate` 的分母；`coverage` / `verify` 的既有判定行为保持不变。
- **分母口径披露**：`shared` 的 151 个 protoc 生成文件（约 20269 行）计入按模块 `jacocoTestCoverageVerification` 的分母，因此手写源码覆盖率的抬升对含生成源码口径的百分比贡献有限；两套分母的差异不是质量变化。
