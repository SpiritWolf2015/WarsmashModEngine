# Proposal

## Why

v0.0.1～v0.0.2c 已把 JDK 25 + Gradle 9.3 构建链、log4j2 日志、PR CI 与 Java 源码全量门禁落地；按 [版本里程碑规划](../../../docs/development/roadmap.md) 的「基础设施先行」原则，下一个阻塞项是 v0.0.3 网络栈替换。`shared` 模块现有自研 UDP/TCP 通道与手写 `ByteBuffer` 编解码缺少统一消息定义、前后兼容保证与连接生命周期管理，而 Phase 1 的 FRAMEINFO checksum、回合号与乐观推进都要「借 v0.0.3 的 Protobuf」承载，日志与校验脚本也已为 `.proto` 预留检查能力（`check_proto.py` 当前报 SKIP）。同时 `openspec/config.yaml` 的 design 规则仍写着 "the project avoids heavy frameworks (e.g. no Netty)"，与 roadmap 明确规划的 Netty + Protobuf 冲突，需在本变更内同步消除，避免后续制品指导相互矛盾。

## What Changes

- 引入 Netty（Apache-2.0）与 Protobuf / `protoc` 生成的 Java 运行时（BSD-3-Clause）依赖，Gradle 配置生成源码目录；生成源码按现有约定排除在 `check_java_hotswap_shape.py` / `check_java_size.py` 之外
- 新增 `.proto` 定义，覆盖对局协议（现 `ClientToServerProtocol` 10 条 / `ServerToClientProtocol` 11 条消息）与 uberserver 大厅协议（登录、建房、加入、聊天、游戏列表等），以 Protobuf 消息 + Netty codec 替换手写 `ByteBuffer` 编解码；**BREAKING**：线上字节格式改变，新旧客户端/服务端不能互通，[网络消息协议](../../../docs/reference/network-protocol.md) 的字节布局章节需重写
- 用 Netty `EventLoopGroup` / `NioDatagramChannel` / `NioSocketChannel` 替换自研 `UdpClient`、`UdpServer`、`OrderedUdpCommuncation`、`SelectableChannelOpener` 等通道层；**BREAKING**：网络线程由「每连接平台线程 + 自写 Selector 循环」变为 EventLoop，[线程模型](../../../docs/explanation/thread-model.md) 需重写
- 保留锁步业务语义不变：20 Hz 回合 barrier、`MAGIC_DELAY_OFFSET=4`、3 秒心跳、可靠有序重传、`sessionToken` → 玩家槽位映射；网络线程仍只做 I/O 与解码，状态变更仍通过 `Gdx.app.postRunnable()` 回投渲染线程
- `check_proto.py` 从「无 `.proto` 时 SKIP」变为实际校验定义与引用；新增 Protobuf 前后兼容测试（字段编号不复用、新增字段可被旧端忽略、编解码往返一致）
- 更新 `openspec/config.yaml` 的 design 规则：把 "no Netty" 改为「新增框架须在 design 中记录理由、许可证与里程碑依据」，并同步 `CODEBUDDY.md`（如涉及）与 `docs/development/licensing.md` 的依赖许可表
- 更新中文文档：`docs/reference/network-protocol.md`、`docs/explanation/thread-model.md`、`docs/explanation/network-vs-netty.md`、`docs/explanation/lockstep-liveness.md`、`docs/explanation/networking.md`、`docs/how-to/run-server.md`、`docs/development/build-and-test.md`、`docs/reference/modules.md`

## Capabilities

### New Capabilities

- `protobuf-protocol`: 对局与大厅消息的 Protobuf 定义、字段编号与前后兼容规则、生成源码与手写编解码的边界，以及 `.proto` 定义校验的实际行为。
- `netty-transport`: 基于 Netty EventLoop 的 TCP 大厅 / UDP 对局传输、消息 codec 装配、连接生命周期与线程模型，以及大厅登录-建房-进入对局全流程可用。

### Modified Capabilities

- `repository-checks`: 「Protobuf definition check」需从「当前仓库无 `.proto` 时跳过」变为对实际 `.proto` 集合做定义/引用校验，并把前后兼容测试纳入 PR 校验覆盖面。
- `build-toolchain`: 「Third-party runtime compatibility」需覆盖新增的 Netty 与 Protobuf 运行时在 JDK 25 下的兼容性，以及发布镜像/打包任务包含新依赖。

## Impact

- 源码：`shared`（113 个 Java 文件，其中对局协议、UDP/NIO 通道与 uberserver 协议包为主体）、`core/src/com/etheller/warsmash/networking/` 客户端侧、`server/src/com/etheller/warsmash/networking/uberserver/` 大厅服务器侧
- 构建与依赖：根 `build.gradle` 增加 `nettyVersion` / `protobufVersion`，`shared` / `core` / `server` 依赖块调整，新增 protoc 生成任务与生成源码目录；`desktop:runtime` / `desktop:dist` 产物需包含新 jar
- 新增文件：`*.proto`（位置在 design 中确定）、Netty codec / bootstrap 的具名顶层类、前后兼容测试、许可说明
- 门禁与 CI：`tools/checks/check_proto.py` 由 SKIP 转实检；`check_encoding.py` 的 `git ls-files` 白名单需覆盖 `.proto`；`check_java_hotswap_shape.py` / `check_java_size.py` 的排除范围需覆盖 protobuf 生成源码；CI 需能解析 protoc 与新增依赖
- 兼容性：**BREAKING** 协议字节格式与线程模型改变；客户端与服务器必须同一版本；`WarsmashServer` 与 uberserver 的启动命令保持可用
- **模拟逻辑与锁步确定性**：本变更**不修改** `CSimulation`、技能、寻路、JASS 的语义、数值或控制流；不改 20 Hz 固定步长、不引入未播种 RNG / 墙钟时间 / 线程调度到模拟状态，随机数仍走 `simulation.getSeededRandom()`；全部游戏状态仍在渲染线程访问，网络线程仍通过 `Gdx.app.postRunnable()` 回交
- **War3 资产版本**：**不影响**支持范围，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）；不改资产解析、CASC 前缀与 ini 的正斜杠路径约定
- **AGPL 与版权头**：Netty(Apache-2.0)、Protobuf(BSD-3-Clause) 与 AGPL-3.0 的兼容性及分发义务记入 `licensing.md`；转写文件逐文件保留原版权头，新增 Java 文件遵守一文件一主体、禁 lambda/switch 与 2000/200 有效行门禁
