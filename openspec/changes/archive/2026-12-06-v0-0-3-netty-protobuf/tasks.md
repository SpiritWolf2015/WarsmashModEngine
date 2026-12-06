# Tasks

## 1. 依赖、测试基础设施与规范对齐

- [x] 1.1 在根 `build.gradle` 增加 `nettyVersion` / `protobufVersion` 与 protobuf 生成插件，`shared` 以 `api` 暴露运行时依赖；按 Gradle 9.3 + JDK 25 兼容矩阵实测固定版本，验证 `./gradlew build` 通过且依赖冒烟可解析
- [x] 1.2 给 `shared` 模块加 `sourceSets.test` 与 JUnit 5 `testImplementation`（不动 `core/test/` 的既有测试），验证 `./gradlew :shared:test` 空跑通过、`./gradlew build` 不回归
- [x] 1.3 把 `openspec/config.yaml` 的 design 规则由 "no Netty" 改为「新增框架须在 design 中记录理由、许可证与里程碑依据」，验证 `openspec instructions design --change "v0-0-3-netty-protobuf" --json` 能读到新规则且其余 context/rules 不变
- [x] 1.4 在 `docs/development/licensing.md` 的依赖许可表补 Netty(Apache-2.0) 与 Protobuf(BSD-3-Clause) 及 AGPL-3.0 兼容说明，验证 `python tools/checks/check_doc_links.py` 通过且四向 See also 有效

## 2. `.proto` 定义、生成源码与协议检查

- [x] 2.1 新增 `shared/proto/` 下对局协议 `.proto`：两个方向的 envelope + `oneof`，字段编号与旧 `ClientToServerProtocol` / `ServerToClientProtocol` 常量一一映射，已删除编号写入 `reserved`，验证 `python tools/checks/check_proto.py` 由 SKIP 转为实检并报告文件数与定义数
- [x] 2.2 新增 uberserver 大厅协议 `.proto`（登录、建房、加入、聊天、游戏列表及失败原因枚举），验证 `check_proto.py` 的 import 与自定义字段类型检查全部通过
- [x] 2.3 配置 protoc 生成源码输出到 `build/generated-src/` 并保留生成器头，验证 `./gradlew build`、`check_java_hotswap_shape.py`、`check_java_size.py` 全绿且生成源码被 `java_source_common.py` 的排除规则命中
- [x] 2.4 给 `check_encoding.py` 白名单增补 `shared/proto/` 使 `.proto` 纳入编码基线；给 `check_proto.py` 增补 `reserved` 编号与字段编号基线快照比对，验证注入复用编号/改义字段时检查真红、恢复后 `python tools/check_all.py` 通过
- [x] 2.5 把 `docs/reference/network-protocol.md` 重写为 Protobuf 消息表（消息名、字段编号、字段、类型、语义、 framing 与协议版本握手），并把 `check_protocol.py` 改为解析 `.proto` 定义与文档表逐项比对，验证 `check_protocol.py` 通过、`check_doc_links.py` 通过且文档链接有效

## 3. 对局协议 codec 与编解码迁移

- [x] 3.1 新增 length-prefixed framing 与 Protobuf 编解码的具名顶层 handler / codec 类（一文件一主体、无 lambda / 方法引用 / 匿名与嵌套类型 / switch，遵守 2000/200 有效行红线），验证 JUnit 5 覆盖往返一致、一个数据报多消息、坏包跳过且通道不终止
- [x] 3.2 把客户端 `WarsmashClientWriter` / `WarsmashClientParser` 与 `WarsmashClient` 的 9 个 `ServerToClientListener` 回调切到新 codec，保持 `postRunnable` 回投，验证 `./gradlew build` 与对应单测通过、`WarsmashConstants.SIMULATION_STEP_TIME` 未改
- [x] 3.3 把服务端 `WarsmashServerWriter` / `WarsmashServerParser` 切到新 codec，原样保留 `MAGIC_DELAY_OFFSET=4`、`turnActions`、`clientToTurnFinished`、`sessionTokenToPermittedSlot` 与心跳计时，验证 `./gradlew build` 与回合 barrier 单测（全客户端完成才广播、落后客户端等待）通过
- [x] 3.4 补前后兼容测试：旧端忽略新增字段、未知消息类型不崩溃、`reserved` 编号不被复用，验证 `./gradlew :shared:test` 与 `check_proto.py` 基线比对同时通过

## 4. 大厅协议迁移

- [x] 4.1 新增大厅 TCP 的 `NioSocketChannel` bootstrap、`LengthFieldBasedFrameDecoder` 与 Protobuf codec（具名顶层类，遵守 Java 门禁），验证登录/建房/加入消息的编解码往返测试通过
- [x] 4.2 把 `core` 侧 `GamingNetworkConnectionImpl` 切到 Netty 通道，确认 `MenuUI` 的 `loginOk` / `disconnected` 等回调仍只在渲染线程更新 UI，验证 `./gradlew build` 通过并逐处核对 `Gdx.app.postRunnable()` 分布未丢失
- [x] 4.3 把 `server` 侧 `TCPGamingNetworkServer` 与 `GamingNetworkServerToClientWriter` 切到 Netty 通道，验证 `./gradlew server:run` 可启动且登录-建房-进入对局全流程冒烟通过
- [x] 4.4 更新 `docs/how-to/run-server.md` 的启动命令与协议说明，验证文档命令可直接执行且 `check_doc_links.py` 通过

## 5. 通道层替换与线程模型核对

- [x] 5.1 用 `NioDatagramChannel` bootstrap 与自研有序层 handler 替换对局 UDP 通道装配，保留序号、重传请求、心跳与 `framesSkipped()` 联系机制，验证 `./gradlew build` 与重传/心跳/回合推进测试通过
- [x] 5.2 移除已被替换的自研通道类（`UdpClient`、`UdpServer`、`OrderedUdpCommuncation`、`SelectableChannelOpener` 等）及其派生具名类，验证 `./gradlew build`、`check_java_hotswap_shape.py`、`check_java_size.py` 全绿且无悬空引用
- [x] 5.3 逐文件核对网络线程只做 I/O 与解码、模拟状态仍只在渲染线程访问、20 Hz 固定步长与 `simulation.getSeededRandom()` 不变，验证 `postRunnable` 与 `SIMULATION_STEP_TIME` 静态计数对比与迁移前一致、无新增挂钟时间/线程调度/未播种 RNG
- [x] 5.4 重写 `docs/explanation/thread-model.md`、`docs/explanation/network-vs-netty.md`、`docs/explanation/lockstep-liveness.md`、`docs/explanation/networking.md` 反映 EventLoop 与 codec pipeline，验证 `check_doc_links.py` 通过且四向 See also 有效

## 6. CI、发布产物与集成验证

- [x] 6.1 更新 `.github/workflows/ci.yml`：conventions job 的 `check_all.py` 覆盖 `.proto`，build job 通过 `./gradlew build` 跑 JUnit 兼容测试，验证本地按 CI 顺序复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build` 全绿
- [x] 6.2 验证 `./gradlew desktop:runtime`、`./gradlew desktop:dist` 与 `server:dist` 产物包含 Netty / Protobuf 运行时 jar 与许可声明，验证从镜像/dist 启动服务器与客户端无 missing-class 错误
- [x] 6.3 更新 `docs/development/build-and-test.md` 与 `docs/reference/modules.md` 的依赖、测试与构建说明，验证文中命令可直接执行且 `check_doc_links.py` 通过
- [x] 6.4 在干净工作区执行 `python tools/check_all.py`、`./gradlew build`、`openspec validate "v0-0-3-netty-protobuf" --strict`，验证全绿且 `git status --porcelain` 无意外未跟踪产物
- [x] 6.5 对照四份 delta spec 逐条复现场景（消息往返、字段编号复用被拒、生成源码排除、前后兼容、全流程、barrier、重传、启动命令、CI 与发布产物、proto 检查），验证每个场景有对应测试、检查或可观察结果；实测 14 个 JUnit 测试（编解码往返、前后兼容、有序层重传、回合 barrier、大厅端到端）全绿，check_proto 基线真红注入可复现，check_all 11 checks 0 issues，openspec validate --strict 通过，server:dist 发布 jar 在 JDK 25 下启动并监听 UDP 6115，desktop:runtime 镜像与 dist jar 含 Netty/protobuf 类与许可声明

## Workflow follow-up

- 归档后按里程碑继续 v0.0.4 开发工作流，或按依赖链进入 Phase 1 的 v0.1 确定性内核。
- 归档前确认 `openspec/specs/` 已反映最终行为，并运行 `python tools/check_all.py` 与 `openspec validate --strict`。
