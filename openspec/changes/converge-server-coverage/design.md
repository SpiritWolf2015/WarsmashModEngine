# Design

## Context

动机与范围见 `proposal.md` 的 Why，需求契约见 `specs/server-lobby-logic-regression-tests/spec.md`。现状与约束（本机只读实测与源码核对）：

- `python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 实测：总行 10.78%（12247/113616）、总分支 6.53%（2961/45379）；手写源码总行 7.47%（6812/91240）、总分支 4.13%（1505/36405）。`server` 行 29.26%（323/1104）、分支 22.42%（74/330），且两套口径下 `server` 数值一致（该模块无生成源码）。
- `server` 手写源码共 31 个 `.java` 文件、2 个包，`server/src` 内无 `com.badlogic` / `org.lwjgl` / `java.awt` / `javax.swing` / `viewer5` 导入；零覆盖类 12 个仅 49 行（多为小枚举与空壳），781 行未覆盖中 `com/etheller/warsmash/networking/uberserver` 占 614 行（875 行覆盖 261 行、276 分支覆盖 57），`.../users` 占 167 行（229 行覆盖 62 行、54 分支覆盖 17）。未覆盖最集中的 6 个类合计 664 行：`GamingNetworkServerBusinessLogicImpl` 87/353、`HostedGame` 55/182、`GamingNetworkServerToClientWriter` 42/123、`InRAMUserManager` 29/105、`LoggingGamingNetworkServerTracker` 16/76、`UserImpl` 5/59。
- 候选对比（手写源码口径）：`server` 1104 行、29.26%、零覆盖包 0 个、未覆盖行 79% 集中在一个包；`jassparser` 5735 行、5.21%、11 个零覆盖包 / 2519 行且含 `SmashJassParser` 等生成/转写大块；`core` 82441 行且强依赖 Gdx / OpenGL。上轮 `converge-shared-coverage` 的 design D1 已把 `server` 记为候选、`jassparser` 记为本轮范围外。按同一「最小收敛面 + 单一主导洼地 + 已有测试基建」判据选 `server`。
- `server/build.gradle` 已配 `sourceSets.test.java.srcDirs = ["test/"]`、`testImplementation "org.junit.jupiter:junit-jupiter:5.10.2"`、`testRuntimeOnly` launcher 与 `useJUnitPlatform()`；`server/test/` 现有 `LobbyEndToEndTest` 与 `RecordingLobbyListener`，前者用真实本机 TCP 端口做端到端冒烟（既有测试，不在本轮改动范围）。`EmbeddedChannel` 属 `netty-transport` 主 jar、无需新增依赖。
- 可单测性核对：`GamingNetworkServerBusinessLogicImpl` 的公开方法接受 `GamingNetworkClientConnectionContext` / `GamingNetworkServerToClientWriter` 与 `GamingNetworkServerTracker`，可用具名内存记录器断言握手、账号、登录、频道、建房、加入、地图、游戏列表、槽位与失败原因分支；`GamingNetworkServerToClientWriter` 持有 `io.netty.channel.Channel`，用 `EmbeddedChannel` 可捕获 outbound 的 `LobbyServerToClientEnvelope` 断言字段与截断；`HostedGame` / `ChatChannel` / `SessionImpl` 的包级字段可由同一包内测试直接装配；`UserImpl` 的 `UserManager` 变更通知可用具名记录器断言；`PasswordAuthentication` 可用低代价实例断言 `hash` / `authenticate` 往返与非法 token。
- 既有门禁：`build.gradle` 的按模块 `coverageMinimums`（core 4.9%、shared 24%、server 25%、jassparser 2.5%、fdfparser 75%）、`tools/warsmash.py` 的 `COVERAGE_MIN = 0.052` 与 `CHANGED_LINE_MIN = 0.80` / `CHANGED_LINE_MIN_COVERABLE = 20`。`server` 按模块门禁分母是 1104 行手写源码、不受生成源码稀释；新增测试源码位于 `server/test/`，不在 `<module>/src/<package>/<sourcefile>` 的 JaCoCo 映射内，不进入变更行分母。
- 硬约束：可热更 Java 25 语法子集（禁 record / sealed / permits / 紧凑源文件 / 模块导入 / 预览特性）、H1/H2/H3/H4、2000/200 有效行、中文注释、`check_java_format.py` 增量 ratchet（`--base origin/main`）、`check_java_hotswap_shape.py` 与 `check_java_size.py` 全量硬门禁；`assertThrows` 用 try/catch 替代，不用 lambda 与匿名类。不新增 `tools/checks/check_*.py`、不改 CI 步骤、不改 15 项冻结脚本 / 16 项检查数 / 8 维度 / AOT 权威文本与依赖版本线；`git fetch` / `pull` 等远端同步仅程序员手动。
- 用户工作方式偏好：阈值数值逐次人拍板；先起 OpenSpec change 规划、评审后再 apply；运维能力一律收敛到 `tools/warsmash.py`；本地提交后报告 hash 并明确未推送；日常重负载开发在 VirtualBox Debian 13 XFCE VM 上做，本机只做轻量只读查看与文件读写。

## Goals / Non-Goals

**Goals:**

- 把 `server` 手写源码的行/分支覆盖率显著抬升，形成第三个可收敛的单模块样例；用内存记录器与嵌入式通道断言会话/游戏/频道语义、字段截断与 tracker 事件。
- 以测促修：等价类真红先核对契约，确认生产缺陷才做最小等价改写并逐个本地提交。
- 同时实测含生成源码与手写源码两套分母，只报实测与相对结论；冻结面、既有门禁与确定性不变。

**Non-Goals:**

- 不为凑行数补无断言的「触达型」测试，不改生产 Java 源码以外的实现（缺陷修复除外）。
- 不设「项目整体 80%」目标，不追溯补测 UI / 渲染 / JASS / simulation 状态层，不把本轮收敛结论推广为其他模块可达。
- 不新增框架或依赖，不改 `build.gradle` 的 JaCoCo 配置、不新增 CI 步骤、`tools/checks/` 脚本或 AOT 元数据；不为新增测试启动真实网络服务。

## Decisions

### D1 选 `server` 作为第三个收敛模块，沿用上轮选点判据

判据：手写源码规模（1104 行，最小）、未覆盖行集中度（781 行中 79% 在一个包）、是否有图形/状态依赖（无）、已有 JUnit 5 基建与 `LobbyEndToEndTest` 往返样例（2 个测试）。
- 备选：按零覆盖未覆盖行数取最大模块（`jassparser` 2519 行）。**不采纳**——收敛面约为 `server` 的 5 倍，且生成/转写大块会稀释口径，违背 spec 的「最小收敛面」判据。
- 备选：同时收敛两个模块。**不采纳**——用户要求「下一个模块」，且并行会稀释单模块样例的可复现性。

### D2 用内存记录器与嵌入式通道断言语义，不新开真实端口

业务逻辑用具名内存 `GamingNetworkClientConnectionContext` / `GamingNetworkServerTracker` / `UserManager` 记录器断言回调次数、原因枚举、会话与游戏状态；协议写入器用 `EmbeddedChannel` 捕获 `LobbyServerToClientEnvelope` 断言 `getProtocolVersion()`、各 `has*()` 与字段值；`HostedGame` 的地图写读路径用 JUnit 5 `@TempDir` 提供临时文件路径，断言序列号、CRC 与 `sendMapData` 内容；`PasswordAuthentication` 用低代价实例断言哈希往返与非法 token。既有 `LobbyEndToEndTest` 的真实 TCP 冒烟保留不动，新测试不再新增端口占用与线程调度。
- 备选：用 Mockito 等新框架生成记录器。**不采纳**——需新增依赖、许可与 roadmap 记录，且具名顶层类已足够覆盖契约并满足 H1 一文件一主体。
- 备选：为每个业务分支启动 `LobbyServerBootstrap` 做集成测试。**不采纳**——端口占用、线程调度与超时会破坏「不引入线程调度」口径，也难以断言 tracker 事件参数。

### D3 三批推进，每批以门禁与构建验证

1. 值对象与工具批：`AcceptedGameListKey` 相等性 / `toString`、`UserStats` / `UserRanking` / `UserRank` / `UserImpl` 的字段往返与通知次数、`PasswordAuthentication` 的低代价哈希往返与非法 token、`SessionImpl` / `HostedGamePlayerData` / `LobbyActionFailureReason`。
2. 业务逻辑批：`GamingNetworkServerBusinessLogicImpl` 的握手、账号、登录（含重复登录踢 session / 错误密码 / 未知用户 / bad session）、频道、建房、加入、离开、地图上传、游戏列表、聊天 / emote、槽位与开局失败分支，逐项断言内存 context 与 tracker 的事件名与参数。
3. 协议与游戏批：`GamingNetworkServerToClientWriter` 的各事件与长度截断、`HostedGame` / `ChatChannel` 的槽位与消息 fan-out、`LoggingGamingNetworkServerTracker` 的日志行格式，以及 `GamingNetworkServerMain` / `LobbyServerPipeline` 中不需要真实端口的分支（视实测决定深度）。
每批结束跑 `./gradlew server:test`、`python tools/checks/check_java_format.py --base origin/main`、`python tools/check_all.py`、`./gradlew build` 与 `python tools/warsmash.py coverage --exclude-generated`。

### D4 真红按契约核对，生产缺陷最小等价改写并逐个提交

断言失败先核对被测类的公开契约与上游语义：属测试构造错误的按契约修正断言，不放宽；确认为生产缺陷的做最小等价改写（不改 20 Hz 步长、不引入未播种 RNG / 墙钟时间 / 线程调度），每个缺陷一个中文本地提交并报告 hash（明确未推送）。触及生产 Java 源码时按增量 ratchet 「改动到哪个文件就收敛哪个文件」一并收敛存量格式问题。

### D5 两套分母实测与阈值拍板

收敛后同时记录 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 的逐模块与总行/分支数值，只报实测与相对变化，并明确 `server` 无生成源码、两套口径下该模块数值一致，总行分母差异来自其它模块生成源码。`server` 按模块下限（现 25%，分母 1104 行）是否抬升**待人拍板**；拍板则同步 `coverageMinimums` 与 `docs/development/build-and-test.md` 并重新实测，未拍板则保持常量并在文档如实说明。不把门禁通过写成覆盖率达标，也不改 `COVERAGE_MIN` 与变更行门禁常量。

### D6 文档与冻结面口径

`docs/development/build-and-test.md` 的「测试现状」与「测试覆盖率」小节补第三个收敛模块、三批补测、两套分母实测与「分母差异不是质量变化」口径、变更行门禁分母不受影响、CI 不自动执行 ops 链门禁的披露，维护 `last_updated` 与四向 See also。`git diff --stat` 不得含 `tools/checks/`、`.github/workflows/`、冻结脚本、AOT 元数据与依赖版本线。

## Risks / Trade-offs

- `HostedGame.onStartGame()` 会构造 `WarsmashServer(0, ...)` 绑定真实 UDP 端口；`InRAMUserManager` 构造函数硬编码相对路径 `users.db`（已被 `.gitignore` 覆盖，既有 E2E 测试已使用）。本轮不新增对 `HostedGame.onStartGame` 的调用，不为 `InRAMUserManager` 新增文件副作用测试，改用具名内存 `UserManager` 记录器覆盖业务逻辑；相应未覆盖行如实留在报告中。
- 生产既有 `SessionImpl.getToken()` 依赖 `System.currentTimeMillis()` 与 `new Random()`，`LoggingGamingNetworkServerTracker` 用 `new Date(System.currentTimeMillis())`：测试只对观测到的 token / 日志内容做相对断言（如「两次登录 token 不同」「日志行含事件名与用户名」），不固定种子、不伪造时间、不新增 RNG 或线程调度。
- 记录器规模：`GamingNetworkServerTracker` 有 30+ 方法、`GamingNetworkClientConnectionContext` 有 27+ 方法，具名顶层类各自独立文件、体量较大但属测试源码，不进生产行分母；单类 ≤2000 / 单方法 ≤200 有效行仍适用。
- 变更行门禁：只加测试源码不进分母，`verify` 链仍会跑既有 `COVERAGE_MIN` 与变更行判定；若将来改动生产源码，需按 `CHANGED_LINE_MIN = 0.80` 补测相应变更行。
- 脚本与门禁冻结：CI 现有 14 个 run 步骤不跑 `warsmash.py coverage` / `verify`，本轮文档与门禁口径与既有 `COVERAGE_MIN` 一致，属于本地 ops 链的实测记录。

## Migration Plan

无数据或配置迁移。实施顺序：选点复核（D1）→ 三批内存/临时文件测试（D2/D3）→ 真红核对与逐个提交（D4）→ 两套分母实测与阈值拍板（D5）→ 文档同步（D6）→ 集成验收（`python tools/check_all.py`、`python tools/warsmash.py check` / `verify`、`./gradlew build`、`openspec validate --strict converge-server-coverage`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`）→ 本地提交（不推送）。回退策略：三批测试与文档同步分别是独立本地提交，可分别 revert；无生产缺陷时不产生缺陷提交。

## Open Questions

- `server` 按模块下限的抬升值待人拍板；拍板前不改 `coverageMinimums`，该数值不影响测试内容、方案与任务拆分。

## Architecture Principles Compliance

- **SRP**：测试按值对象、业务逻辑、协议与游戏三批分组，每组只断言一类语义；不修改生产类的职责边界，触及且方向正确。
- **OCP**：通过新增测试源码扩展验证面，不改 `server/build.gradle` 的测试接线与 JaCoCo 配置，触及。
- **LSP**：不新增生产继承层次，具名记录器实现既有接口契约，未触及。
- **DIP**：测试依赖 `EmbeddedChannel` 与接口抽象，不依赖具体网络端口或 OpenGL 上下文，触及且方向正确。
- **ISP**：不新增或拆分接口，未触及。
- **LoD**：断言只取通道 outbound 消息与记录器事件值，不深入被测类内部协作对象，触及。
- **CARP**：复用现有 JUnit 5 基建、`EmbeddedChannel` 与既有 codec 往返手法，不引入新框架，触及且方向正确。
- 以上原则均不用于放宽 Java 源码门禁（可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行）、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。
