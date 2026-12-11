# Design

## Context

动机见 `proposal.md` 的 Why，行为契约见 `specs/containerized-build-and-server/spec.md` 与 `specs/build-toolchain/spec.md`。现状约束：项目以 JDK 25 + Gradle 9.3.0 wrapper 构建，六个模块共用根 `build.gradle` 的 flatDir 本地 `jars/*.jar`；`shared` 与 `server` 已有 JUnit 5 测试与 `test { useJUnitPlatform() }`；`python tools/check_all.py` 自动发现 16 项门禁，CI 有 `conventions` / `build` / `verify-windows` 与三平台 native job；`server:run` 的 `mainClass` 是 `shared` 模块的 `WarsmashServer`（UDP 6115），大厅服务器 `GamingNetworkServerMain`（TCP 6119）来自 `server:dist`（`applicationName` 为 `warsmashgn`）。仓库不含正版 War3 资产，资产路径由 ini 的 `[DataSources]` 提供且必须用正斜杠。人已拍板三件事：多阶段 + compose、不纳入图形客户端、暂不新增门禁与 CI。

本变更**不触及任何 Java 源码**：可热更 Java 25 语法子集（禁 record / sealed / 紧凑源文件 / 模块导入）与 H1/H2/H3/H4、2000/200 有效行红线继续作为硬门禁，无需也不得为容器适配而放宽。也**不触及 AOT 产物线**：`--no-fallback`、版本化 `META-INF/native-image/...` 可达性元数据、三平台 CI job、冻结的 JVM 热更源码规则与既有检查全部原样保留；`desktop:runtime`（jlink）仍为默认回退产物。模拟逻辑（`CSimulation`、技能、行为、寻路、JASS）与 20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权均不变，容器只是运行时环境的替换，锁步确定性不受影响。

## Goals / Non-Goals

**Goals:**

- 用一份多阶段 `Dockerfile` 同时产出「可编译/测试/校验的 builder 镜像」与「只含服务器运行时的 runtime 镜像」
- 用 `docker-compose.yml` 把编译、JUnit 测试、仓库门禁、服务器启动收敛为具名服务，命令与本地入口等价
- 源码与依赖缓存通过挂载/命名卷复用，二次执行不重建镜像
- 正版资产与 ini 通过运行时只读挂载提供，镜像层不含资产

**Non-Goals:**

- 容器内运行图形客户端、OpenGL 3.3 上下文、X11 转发或 Mesa 软件渲染
- 新增 `tools/checks/check_*.py` 静态门禁、改动 `.github/workflows/ci.yml` 或 `check_all.py` 自动发现逻辑
- 改动 JDK 25 / Gradle 9.3.0 / LibGDX / Netty / Protobuf 等既有版本线，或为容器引入新的 Java 依赖
- 把 `nativeCompile`、`desktop:runtime`、`desktop:dist` 搬进容器或替换 CI 的三平台 native job

## Decisions

### D1 多阶段 Dockerfile + compose，而不是单镜像或多份 Dockerfile

选择单份多阶段 `Dockerfile`（`builder` / `runtime`）加一份 `docker-compose.yml`：builder 阶段装 JDK 25 与 wrapper 所需无头工具并产出 `server:dist`，runtime 阶段只从 builder 复制服务器产物与 JRE 运行时，不复制仓库源码与 `build/` 中间物；compose 的 `build` / `test` / `check` 服务复用 builder 镜像并 bind mount 仓库根目录，改源码后无需重建。人已按此拍板。备选方案中，「单个开发镜像」没有精简运行镜像，服务器部署仍要带整套源码与 Gradle 缓存；「按用途拆分多个 Dockerfile」会让 JDK 版本与依赖预热逻辑重复、后续易漂移。多阶段在一份文件里保持分层单一职责，又让运行镜像与构建期解耦。

### D2 基础镜像固定为 Debian 13，JDK 取开源 Temurin 25 固定版本

用户拍板基础镜像用 **Debian 13 (trixie)**：builder 用 `debian:13`，runtime 用 `debian:13-slim`；JDK / JRE 则从 Adoptium 官方 release 下载开源 Eclipse Temurin `25.0.5.1+2` 的固定版本 tarball，硬编码 SHA256 校验后解到 `JAVA_HOME=/opt/java/openjdk`。理由：实测 `eclipse-temurin:25-jdk` 默认变体是 Ubuntu 26.04.1 LTS，且官方无 `25-jdk-trixie` / `25-jdk-debian` 标签，直接沿用会与 Debian 13 要求冲突；Debian 13 仓库自带的 OpenJDK 只有 21，不满足 JDK 25。固定 release 与校验和避免 `latest` 漂移，也与 CI 的 `actions/setup-java` `distribution: temurin` 复现同一 JDK 25 主线。许可：Debian、Temurin（GPLv2 + Classpath Exception）、Docker Engine / Compose 均为开源，符合 AGPL-3.0 项目「只用开源工具链」的硬约束；明确排除 Oracle JDK / Oracle GraalVM 等闭源发行版。备选「Gradle 官方镜像」自带 Gradle 但项目已用 9.3.0 wrapper，版本口径会变成两套；「带 GraalVM 的镜像」会把 AOT 工具链拖进本次范围，无必要。

### D3 缓存靠命名卷，不在镜像内预热 Gradle 依赖

`GRADLE_USER_HOME` 指向命名卷，首次构建填充、后续复用；`.dockerignore` 排除 `.gradle/`、各模块 `build/`、`Logs/`、`.git/` 与本机资产，减小构建 context。理由：若把预热缓存打进镜像层，compose 挂载命名卷会遮蔽该层，预热收益归零且镜像变大。备选「镜像内预热 + 不挂载缓存」会让本机依赖下载每次重建镜像都重来，也不允许源码改动即时生效。容器内的 Gradle 命令沿用 `tools/warsmash.py` 的低影响口径（`--no-daemon` 等），避免占满宿主机资源。

### D4 服务器入口分两类，端口分别声明

`server:run` 需要 Gradle 项目（`mainClass` 在 `shared` 模块），因此由挂载源码的 builder 服务执行；`server:dist` 产物（`warsmashgn`，含大厅服务器）从 builder 复制进 runtime 镜像，供不挂载源码的独立启动。compose 声明 UDP 6115 与 TCP 6119 映射，与 `docs/how-to/run-server.md` 的两套服务器口径一致。备选「只跑 `server:run`」会让运行镜像失去意义；「把 Gradle 项目也塞进 runtime」违背 D1 的分层目标。

### D5 资产与 ini 只在运行时挂载

`.dockerignore` 明确排除本机游戏资产目录与 ini 中的绝对路径；运行时以只读卷挂载资产，并用正斜杠路径的临时 ini（`-ini` 传入）指向。理由：仓库不含正版资产、AGPL 与资产版权都不允许把资产打进可分发的镜像层；`[DataSources]` 还必须包含仓库根 `resources/`。headless 范围下只要求数据源可解析，不要求出画面，也不触碰 1.22–1.32.10 的资产版本约束（不支持 1.33+ 模型、不支持 Lua）。

### D6 保持 16 项门禁与 CI 冻结

不新增 `check_docker_config.py`、不改 `check_all.py` 自动发现、不改 `.github/workflows/ci.yml`。理由：第 16 项 `check_native_image_config.py` 的冻结清单、8 维度自测与「第 16 项门禁」权威措辞属于 AOT 冻结口径，新增第 17 项会连带改动 `CODEBUDDY.md`、`docs/` 与 `openspec/config.yaml` 多处文本，超出本次范围。验收改由本机 `docker build` / `docker compose run` 实测，配合已有的 `python tools/check_all.py`、`openspec validate --strict` 与 `./gradlew build` 作为不改动的回归基线。是否补 CI 冒烟与静态门禁留待后续独立变更，由人拍板。

### D7 编码与文档口径

新增 `Dockerfile` / `compose` / `.dockerignore` 与文档改动一律按 UTF-8 无 BOM、LF、末尾换行、无行尾空格的编码基线；docs 保持中文，遵循 `docs/development/writing-docs.md` 的 front matter 与四向 See also。文档落点：`docs/development/build-and-test.md` 补容器化命令与构建前提，`docs/how-to/run-server.md` 补容器启动、端口映射与资产挂载说明；两页都注明「不提供图形客户端」。

## Risks / Trade-offs

- [首次构建需要网络访问 Maven 仓库下载 Gradle distribution 与依赖] → 在文档标注前提，命名卷缓存后续复用；不把依赖打进镜像层
- [命名卷为空时遮蔽镜像内任何预置缓存] → 按 D3 不在镜像内预热，缓存唯一来源是命名卷，行为可预期
- [容器内 Gradle daemon / 内存占用拖慢宿主机] → 沿用低影响参数（`--no-daemon`、`--max-workers`），不新增平台专属脚本承载检查逻辑
- [ini 中的资产绝对路径在容器内不存在，抛 `NoSuchFileException`] → 按 D5 用只读挂载 + 正斜杠临时 ini；文档给出示例，不在镜像内置默认资产
- [LWJGL 原生库 / OpenGL 在容器无显示环境下初始化失败] → headless 范围只覆盖编译、测试、门禁与服务器；服务器路径不依赖 OpenGL，明确不验收图形客户端
- [新增文件触发 `check_encoding.py` 等既有门禁失败] → 新文件按编码基线书写，`python tools/check_all.py` 作为不改动的回归基线逐项核对
- [基础镜像后续升级导致 JDK 小版本漂移] → 固定 Debian 13 基础镜像标签与 Temurin `25.0.5.1+2` 的 release URL、SHA256 校验和并在文档登记；不引入闭源发行版作为替代

## Migration Plan

无迁移：容器入口是并列新增路径，本地 `./gradlew`、CI 与 AOT 产物线保持原样。上线顺序为「新增三个根文件 → 本机 `docker build` 实测 → `docker compose run` 逐服务实测 → 更新两页中文文档 → 过既有门禁与 `./gradlew build`」。回退策略：删除 `Dockerfile`、`docker-compose.yml`、`.dockerignore` 与两页文档中的新增段落即可，命名卷与镜像由使用者自行清理，不影响任何既有构建与运行路径；不涉及数据库、协议或存档格式变更，也不产生远端同步动作。

## Architecture Principles Compliance

本变更不写 Java 代码，原则层只用于约束配置与文档的职责划分；任何原则都不得覆盖 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权与转写文件版权头。

- **SRP**：触及。builder / runtime / compose 服务各自只承担一类职责（构建、运行时、命令编排），文档按 Diátaxis 分工落在 development 与 how-to 两页。
- **OCP**：触及。容器入口是对既有命令的并列扩展，不修改 `build.gradle`、CI 与门禁即可新增能力。
- **LSP**：不触及。无类型层次与替换关系。
- **DIP**：触及（配置层）。compose 服务依赖具名入口与挂载约定，而非具体镜像内部路径；Gradle 依赖缓存与资产路径都通过卷/ini 注入。
- **ISP**：触及。compose 暴露编译、测试、校验、服务器四个窄入口，不强迫使用者拿到图形或 AOT 能力。
- **LoD**：触及。runtime 镜像只与 builder 产出的服务器分发交互，不接触源码树与构建中间物。
- **CARP**：不触及（无新增代码组件）；镜像分层复用属于构建产物组合，不引入为原则而做的抽象。
