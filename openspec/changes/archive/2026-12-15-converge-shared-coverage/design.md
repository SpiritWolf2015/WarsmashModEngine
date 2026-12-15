# Design

## Context

动机与范围见 `proposal.md` 的 Why，需求契约见 `specs/network-protocol-regression-tests/spec.md`。现状与约束（本机只读实测与源码核对）：

- `python tools/warsmash.py coverage --exclude-generated` 实测：总行 6.81%（7742/113616）、总分支 3.75%；手写源码总行 6.57%（5995/91240）、总分支 3.41%。`shared` 含生成源码行 6.13%（1325/21603）、分支 4.71%（393/8337）；手写源码行 21.06%（281/1334）、分支 12.57%（46/366）。
- `shared` 手写源码共 10 个包，4 个零覆盖包 365 行且全部无 Gdx / LWJGL / AWT / Swing 导入：`net/warsmash/uberserver` 264 行（`GamingNetworkServerToClientNotifier` 112、`GamingNetworkClientToServerWriter` 90、`GamingNetworkServerToClientListenerAdapter` 28、若干 3 行枚举）、`com/etheller/warsmash/util` 56 行（`War3ID` 39、`RawcodeUtils` 17）、`net/warsmash/map` 41 行（`NetMapDownloader`）、`net/warsmash/nio/util` 4 行（回调接口与一个匿名类）。部分覆盖的大包为 `com/etheller/warsmash/networking` 81/453、`networking/codec` 144/358、`net/warsmash/uberserver/lobby/state` 40/117、`networking/transport` 12/32。
- 候选对比（手写源码口径）：`server` 1104 行、29.26%、零覆盖包 0 个，剩余空间主要是会话/用户管理；`jassparser` 5735 行、5.21%、零覆盖包 11 个 / 2519 行，收敛面最大；`shared` 1334 行、21.06%、零覆盖包 4 个 / 365 行，且上轮 `module-coverage-convergence` 的 design D1 已明确把 `shared` 记为「留给后续批次」。按同一「最小收敛面 + 单一主导洼地 + 已有测试基建」判据选 `shared`。
- `shared/build.gradle` 已配 `sourceSets.test.java.srcDirs = ["test/"]`、`testImplementation "org.junit.jupiter:junit-jupiter:5.10.2"`、`testRuntimeOnly` launcher 与 `useJUnitPlatform()`；`shared/test/` 现有 6 个 JUnit 5 测试，其中 `LobbyFrameCodecTest` 已示范 `EmbeddedChannel` + `LengthFieldBasedFrameDecoder` + `GameFrameEncoder` 的编解码往返。根 `build.gradle` 声明 `nettyVersion = '4.2.21.Final'`（最新稳定线）、`protobufVersion = '4.36.2'`，`shared` 以 `api` 依赖 `netty-transport` 与 `protobuf-java`，`EmbeddedChannel` 属 `netty-transport` 主 jar、无需新增依赖。
- `GamingNetworkClientToServerWriter` 持有 `io.netty.channel.Channel`，`send(...)` 调用 `writeAndFlush(builder.setProtocolVersion(GameProtocolVersion.CURRENT).build())`；用 `EmbeddedChannel` 可捕获 outbound 的 `LobbyClientToServerEnvelope` 断言字段，不启动真实网络。`GamingNetworkServerToClientNotifier` 维护 `List<GamingNetworkServerToClientListener>` 并逐一下发事件，可用一个具名测试 listener（独立文件，遵守 H1 一文件一主体）记录调用次数与参数。`NetMapDownloader` 用 `FileChannel` 写地图数据、校验序列号与 CRC，可用 JUnit 5 `@TempDir` 提供临时路径。
- 既有门禁：`build.gradle` 的按模块 `coverageMinimums`（core 4.9%、shared 5.5%、server 25%、jassparser 2.5%、fdfparser 75%）、`tools/warsmash.py` 的 `COVERAGE_MIN = 0.052` 与 `CHANGED_LINE_MIN = 0.80` / `CHANGED_LINE_MIN_COVERABLE = 20`。**`shared` 的按模块门禁分母是含生成源码的 21603 行**（151 个 protoc 文件约 20269 行），因此手写源码覆盖率的抬升对含生成口径百分比贡献有限，两套分母差异必须如实披露；新增测试源码位于 `shared/test/`，不在 `<module>/src/<package>/<sourcefile>` 的 JaCoCo 映射内，不进入变更行分母。
- 硬约束：可热更 Java 25 语法子集（禁 record / sealed / permits / 紧凑源文件 / 模块导入 / 预览特性）、H1/H2/H3/H4、2000/200 有效行、中文注释、`check_java_format.py` 增量 ratchet（`--base origin/main`）、`check_java_hotswap_shape.py` 与 `check_java_size.py` 全量硬门禁；`assertThrows` 用 try/catch 替代，不用 lambda 与匿名类。不新增 `tools/checks/check_*.py`、不改 CI 步骤、不改 15 项冻结脚本 / 16 项检查数 / 8 维度 / AOT 权威文本与依赖版本线；`git fetch` / `pull` 等远端同步仅程序员手动。
- 用户工作方式偏好：阈值数值逐次人拍板；先起 OpenSpec change 规划、评审后再 apply；运维能力一律收敛到 `tools/warsmash.py`；本地提交后报告 hash 并明确未推送。

## Goals / Non-Goals

**Goals:**

- 把 `shared` 手写源码的行/分支覆盖率显著抬升，形成第二个可收敛的单模块样例；用内存通道与 JUnit 管理的临时文件断言协议字段、转发次数与序列语义。
- 以测促修：等价类真红先核对契约，确认生产缺陷才做最小等价改写并逐个本地提交。
- 同时实测含生成源码与手写源码两套分母，只报实测与相对结论；冻结面、既有门禁与确定性不变。

**Non-Goals:**

- 不为凑行数补无断言的「触达型」测试，不改生产 Java 源码以外的实现（缺陷修复除外）。
- 不设「项目整体 80%」目标，不追溯补测 UI / 渲染 / JASS / simulation 状态层，不把本轮收敛结论推广为其他模块可达。
- 不新增框架或依赖，不改 `build.gradle` 的 JaCoCo 配置、不新增 CI 步骤、`tools/checks/` 脚本或 AOT 元数据；不启动真实网络服务。

## Decisions

### D1 选 `shared` 作为第二个收敛模块，沿用上轮选点判据

判据：手写源码规模（1334 行，仅大于 `server`）、零覆盖包集中度（4 个 365 行 vs `jassparser` 11 个 2519 行）、是否有图形/状态依赖（无）、已有 JUnit 5 基建与 `EmbeddedChannel` 往返样例（6 个测试）。`server` 无零覆盖包但会话/用户管理构造成本高；`jassparser` 与状态层 `abilitybuilder` 记为本轮范围外。
- 备选：按零覆盖未覆盖行数取最大模块（`jassparser` 2519 行）。**不采纳**——收敛面约为 `shared` 的 7 倍，且 `com/etheller/interpreter/JassParser.java` 等生成/转写大块会稀释口径，违背 spec 的「最小收敛面」判据。
- 备选：同时收敛两个模块。**不采纳**——用户要求「下一个模块」，且并行会稀释单模块样例的可复现性。

### D2 用内存通道与 JUnit 管理的临时文件断言语义，不启动真实网络

协议写入器用 `EmbeddedChannel` 捕获 outbound `LobbyClientToServerEnvelope` 并断言 `getProtocolVersion()`、各 `has*()` 与字段值；通知器用具名测试 listener 断言订阅者 fan-out 与参数；`NetMapDownloader` 用 `@TempDir` 提供临时路径、用内存 `ByteBuffer` 喂入数据并断言 `finish()` 的序列号与校验行为；`War3ID` / `RawcodeUtils` 与各类枚举用固定输入断言边界与等价类。`@TempDir` 属 JUnit 5 内置能力，临时文件由测试框架创建与清理，不读 `core/assets`、不依赖 X11。
- 备选：启动真实 TCP/UDP 端口做集成测试。**不采纳**——需要端口占用、线程调度与超时，违反「不引入线程调度」与 spec 的「不打开真实 socket」约束，且会破坏 20 Hz 锁步确定性口径。
- 备选：为覆盖静态 LOGGER 或网络异常引入 Mockito 等新框架。**不采纳**——「运维能力收敛」「只用开源工具链」「依赖最新稳定线」之外还要记录许可与 roadmap，且 `EmbeddedChannel` 已足够覆盖协议路径。

### D3 三批推进，每批以门禁与构建验证

1. 纯工具与值对象批：`War3ID`、`RawcodeUtils`、`net/warsmash/nio/util` 回调、`net/warsmash/uberserver` 各原因枚举与 `GamingNetworkServerToClientListenerAdapter`、`net/warsmash/uberserver/lobby/state` 剩余分支。
2. 协议写入器/通知器批：`GamingNetworkClientToServerWriter` 的各 `send` 形态与长度截断、`GamingNetworkServerToClientNotifier` 的 fan-out、`NetMapDownloader` 的序列与 CRC 路径。
3. 编解码与网络批（视实测决定）：`networking/codec` 与 `com/etheller/warsmash/networking` 剩余分支，复用既有 `EmbeddedChannel` 往返手法。
每批结束跑 `./gradlew shared:test`、`python tools/checks/check_java_format.py --base origin/main`、`python tools/check_all.py`、`./gradlew build` 与 `python tools/warsmash.py coverage --exclude-generated`。

### D4 真红按契约核对，生产缺陷最小等价改写并逐个提交

断言失败先核对被测类的公开契约与上游语义：属测试构造错误的按契约修正断言，不放宽；确认为生产缺陷的做最小等价改写（不改 20 Hz 步长、不引入未播种 RNG / 墙钟时间 / 线程调度），每个缺陷一个中文本地提交并报告 hash（明确未推送）。触及生产 Java 源码时按增量 ratchet 「改动到哪个文件就收敛哪个文件」一并收敛存量格式问题。

### D5 两套分母实测与阈值拍板

收敛后同时记录 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 的逐模块与总行/分支数值，只报实测与相对变化，并明确 `shared` 含生成源码口径受 151 个 protoc 文件稀释。`shared` 按模块下限（现 5.5%，分母含生成源码的 21603 行）是否抬升**待人拍板**；拍板则同步 `coverageMinimums` 与 `docs/development/build-and-test.md` 并重新实测，未拍板则保持常量并在文档如实说明。不把门禁通过写成覆盖率达标，也不改 `COVERAGE_MIN` 与变更行门禁常量。

### D6 文档与冻结面口径

`docs/development/build-and-test.md` 的「测试现状」与「测试覆盖率」小节补第二个收敛模块、三批补测、两套分母实测与「分母差异不是质量变化」口径、变更行门禁分母不受影响、CI 不自动执行 ops 链门禁的披露，维护 `last_updated` 与四向 See also。`git diff --stat` 不得含 `tools/checks/`、`.github/workflows/`、冻结脚本、AOT 元数据与依赖版本线。

## Risks / Trade-offs

- 分母稀释：即使 `shared` 手写源码收敛到 80%，含生成源码口径也只从 6.13% 提升到约 9%，按模块下限的抬升幅度远小于上轮 `fdfparser`；这是 protoc 生成源码计入分母的结构性结果，不是质量变化，文档需明确。
- 收敛上限：`com/etheller/warsmash/networking` 81/453 与 `codec` 144/358 的部分覆盖分支多为 Netty 处理器与异常路径，构造成本高于零覆盖包；三批顺序按可单测性排，第三批视实测决定深度，不预设 80% 之类数值目标，也不虚构达标。
- 临时文件：`NetMapDownloader` 需 `@TempDir`，与上一轮「全内存输入」口径不同；已按 D2 说明由测试框架管理、不依赖资产文件，属可接受的最小偏差。
- 变更行门禁：只加测试源码不进分母，`verify` 链仍会跑既有 `COVERAGE_MIN` 与变更行判定；若将来改动生产源码，需按 `CHANGED_LINE_MIN = 0.80` 补测相应变更行。
- 脚本与门禁冻结：CI 现有 14 个 run 步骤不跑 `warsmash.py coverage` / `verify`，本轮文档与门禁口径与既有 `COVERAGE_MIN` 一致，属于本地 ops 链的实测记录。

## Migration Plan

无数据或配置迁移。实施顺序：选点复核（D1）→ 三批内存/临时文件测试（D2/D3）→ 真红核对与逐个提交（D4）→ 两套分母实测与阈值拍板（D5）→ 文档同步（D6）→ 集成验收（`python tools/check_all.py`、`python tools/warsmash.py check` / `verify`、`./gradlew build`、`openspec validate --strict converge-shared-coverage`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`）→ 本地提交（不推送）。回退策略：三批测试与文档同步分别是独立本地提交，可分别 revert；无生产缺陷时不产生缺陷提交。

## Architecture Principles Compliance

- **SRP**：测试按纯工具、协议写入器/通知器、编解码三批分组，每组只断言一类语义；不修改生产类的职责边界，触及且方向正确。
- **OCP**：通过新增测试源码扩展验证面，不改 `shared/build.gradle` 的测试接线与 JaCoCo 配置，触及。
- **LSP**：不新增继承层次、不改 `GamingNetworkServerToClientListener` / `Channel` 等接口契约，未触及。
- **DIP**：测试依赖 `EmbeddedChannel` 的抽象通道与 protobuf 生成消息的公开 API，不依赖具体网络端口或 OpenGL 上下文，触及且方向正确。
- **ISP**：不新增或拆分接口，未触及。
- **LoD**：断言只取通道 outbound 消息与 listener 记录值，不深入被测类内部协作对象，触及。
- **CARP**：复用现有 JUnit 5 基建、`EmbeddedChannel` 与既有 codec 往返手法，不引入新框架，触及且方向正确。
- 以上原则均不用于放宽 Java 源码门禁（可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行）、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。
