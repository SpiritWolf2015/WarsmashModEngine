# Design

## Context

动机与拍板见 `proposal.md` 的 Why，行为契约见 `specs/server-native-image-distribution/spec.md` 及两个 MODIFIED delta。现状约束：`desktop/build.gradle:101-137` 的 `graalvmNative` 只给 `DesktopLauncher` 产出 `warsmash` 可执行文件，agent 仅覆盖 `runGame`，元数据在 `desktop/src/main/resources/META-INF/native-image/warsmash/`；`server/build.gradle` 只有 `application`（`warsmashgn`）与 `dist` fat jar。`Dockerfile` 的 builder 用 Temurin 25 JDK 跑 `:server:dist`，runtime 是 `debian:13-slim` + Temurin 25 JRE + `server-1.0.jar`（约 431MB）；compose 的 `server` / `lobby` 以 `java -cp` 启动。`check_native_image_config.py` 是第 16 项门禁，`NATIVE_JOBS` 固定桌面三平台、`GATE_DIMENSIONS` 8 维、`FROZEN_CHECKS` 15 项，`check_all.py` 自动发现 16 项检查；`CODEBUDDY.md:133-140` 是 AOT 单一权威小节。本机装有 GraalVM CE 25.6.5.1，CI 用 `graalvm/setup-graalvm@v1` + `graalvm-community`，均为开源工具链。

本变更**不触及任何 Java 源码**：可热更 Java 25 语法子集与 H1/H2/H3/H4、2000/200 有效行红线继续作为硬门禁；JVM 热更规范、`java-hotswap-shape` 主规格、ADR 0002 修订段与既有 15 项门禁脚本 / CI 步骤保持冻结。AOT 侧确认：`--no-fallback` 作为冻结参数原样保留（不是可调整的优化旋钮），版本化可达性元数据、桌面三平台 CI job 与 helper-free 依赖线不变（无第三方 Feature 依赖已移除的 GraalVM 内部 API）；`graalvmNative.agent` + `metadataRepository` 1.0.24 的覆盖路径扩展到服务器；第 16 项门禁的 marker / 自测扩展留在门禁内部，保持 8 维度、16 检查数与 `check_all.py` 自动发现不变。模拟逻辑、20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与 `Gdx.app.postRunnable()` 分布均不变。

## Goals / Non-Goals

**Goals:**

- 为 `WarsmashServer` 与 `GamingNetworkServerMain` 各产出一个无 JRE 的 native 可执行文件
- 容器 runtime 仍以 `debian:13-slim` 为基础，去掉 JRE 与 fat jar，仅携带两个可执行文件
- 版本化元数据 + tracing agent + 第 16 项门禁 marker / Linux CI job 让新产物线可复现、可校验
- 保留回退路径：验收不达标即回退 JRE + fat jar 镜像

**Non-Goals:**

- 改桌面 AOT 产物线（`nativeCompile`、三平台 job、`native-image-distribution` 主规格、ADR 0003 状态）
- 为服务器 native 产物做 Windows / macOS 交叉编译或新增跨平台 native job（容器目标仅 Linux x86_64）
- 改动 Java 源码语义、20 Hz 锁步、CI 既有 job、门禁脚本数量与 `check_all.py` 自动发现
- 引入闭源发行版（Oracle GraalVM）、PGO / GraalNN / Leyden AOT Cache 等专有特性
- 把图形栈、正版资产或仓库源码打进运行镜像

## Decisions

### D1 在 server 模块注册两个具名 native binary

`server/build.gradle` 应用 `org.graalvm.buildtools.native` 1.1.20（与桌面一致），在 `graalvmNative.binaries` 容器注册 `gameServer`（`WarsmashServer`）与 `lobbyServer`（`GamingNetworkServerMain`）两个具名 binary，各自 `imageName` 与 `mainClass`，共用 `--no-fallback`、`-H:+AddAllCharsets`、`metadataRepository` 1.0.24 与版本化配置目录；`jars/*.jar` 显式进 native-image classpath。理由：Native Image 的 mainClass 在构建期固定，两套服务器必须各自成可执行文件；具名 binary 让一份 Gradle 配置承载两者，避免复制插件配置。备选「一个 binary + 运行参数切换主类」需要改 Java 入口源码，超出范围；「两个子项目」会打乱 `settings.gradle` 模块结构。**实测结论**（`./gradlew :server:tasks --all`）：`binaries` 是 NamedDomainObjectContainer，`create('gameServer')` / `create('lobbyServer')` 生成 `nativeGameServerCompile` / `nativeLobbyServerCompile`，以及 `nativeGameServerRun` / `nativeLobbyServerRun`、classpath jar 与 layer 任务，而非 `nativeCompile<Name>`；后续命令、Dockerfile 与 CI 一律使用实测任务名，不扩大范围。

### D2 builder 保留 Temurin JDK 25，另装开源 GraalVM CE 用于 native-image

builder 的 `JAVA_HOME` 仍是固定版本 Temurin 25 JDK（`Dockerfile:9-22`），用于 Gradle 9.3.0 wrapper 与 `:server:dist`；另在 `/opt/graalvm` 安装开源 GraalVM CE 25.6.5.1（固定 release + SHA256 校验）与 Debian 13 的 `build-essential` / `zlib1g-dev`，`GRAALVM_HOME` 指向它，仅供 native-image 构建使用。理由：`containerized-build-and-server` 的「Open-source base distribution」场景明确 JDK 25 来自开源 Temurin release，换 `JAVA_HOME` 会与该 requirement 冲突；而 native-image 需要 GraalVM 的 JDK。备选「整个 builder 换成 GraalVM CE JDK」会改写既有口径；「用 Oracle GraalVM」违反只用开源工具链约束。builder 变大不影响 runtime 体积。

### D3 元数据从第一天起精确登记，agent 覆盖两条服务器路径

新增 `server/src/main/resources/META-INF/native-image/warsmash-server/`，登记 `reachability-metadata.json`、`reflect-config.json`、`resource-config.json`、`jni-config.json`、`proxy-config.json`、`native-image.properties` 与说明文件；覆盖 Netty 4.2 / Protobuf 4.36 / log4j2 / Gson / commons-codec 的反射、`META-INF/services` ServiceLoader 资源、log4j2 配置与大厅用户持久化类型。`graalvmNative.agent` 的 `metadataCopy` 覆盖 `server:run` 与大厅启动路径，与 `metadataRepository` 1.0.24 经 `config-merge-dir` 合并。理由：桌面 AOT 线的教训是 `-H:Preserve=all` 脚手架要逐项收缩，服务器线直接精确登记更省维护成本；helper-free 依赖线不引入 `gdx-svmhelper` 等依赖 GraalVM 内部 API 的 Feature。备选「先 `-H:Preserve=all` 再收缩」被显式排除。

实测补登记（2026-12-11，Debian 13 虚拟机）：`metadataRepository` 1.0.24 对 Netty 4.2.21 只能匹配旧版元数据（4.1.79 / 4.1.80 / 5.0.0.Alpha2），Native Build Tools 会据此对 netty jar 加 `--exclude-config`，把 Netty 官方自带的 `native-image.properties`（运行时初始化类）与 `reflect-config.json`（Unsafe / JCTools 字段）一并排除，导致两个服务器可执行文件启动时抛 `NoClassDefFoundError: Could not initialize class io.netty.buffer.ByteBufAllocator`。因此 `metadataRepository` 用 `excludedModules` 排除 `netty-common` / `netty-buffer` / `netty-transport` / `netty-resolver` 四个模块，让上游官方配置生效，其余依赖仍与 1.0.24 合并；手工复刻官方配置或扩大 `--initialize-at-run-time` 的实验均未能解阻，只有排除冲突元数据后通过冒烟。

### D4 runtime 仍用 debian:13-slim，只换进程形态

runtime 阶段保留 `debian:13-slim`（glibc / CA 证书 / 时区），删除 Temurin JRE 下载与 `server-1.0.jar` 的 COPY，改为 `COPY --from=builder` 两个可执行文件到 `/opt/warsmash/`，`EXPOSE 6115/udp` / `6119/tcp` 不变，CMD 指向对局服务器可执行文件；compose 的 `server` / `lobby` command 覆盖为各自可执行文件路径，`stdin_open: true` 与端口映射不变。理由：用户拍板运行基础仍是 Debian 13，native 可执行文件静态链接 SubstrateVM 与 libc 依赖，无需 scratch/distroless 的额外处理；去掉 JRE 后镜像体积主要剩 Debian slim 基线与可执行文件。备选「scratch / distroless」被用户否决。

### D5 CI 新增独立 Linux job，不改桌面三平台 job

`.github/workflows/ci.yml` 新增 `server-native-linux` job：`graalvm/setup-graalvm@v1` + `distribution: graalvm-community` + `java-version: '25'`，跑两个服务器 native 任务并上传产物；`conventions` / `build` / `verify-windows` 与 `native-windows` / `native-linux` / `native-macos` 不动。理由：Native Image 不支持交叉编译，容器目标是 Linux x86_64，一个匹配 runner 足够；桌面三平台 job 属于冻结口径。备选「把 server job 塞进 `NATIVE_JOBS`」会让门禁的 `./gradlew nativeCompile` 计数检查误判，不采用。

### D6 第 16 项门禁做窄扩展，冻结项一律不动

`check_native_image_config.py` 内部新增 `SERVER_NATIVE_JOBS` 常量与服务器 binary / 元数据 / CI 的 marker、编码基线检查与真红/真绿自测案例；**不改** `NATIVE_JOBS` 三元组、`GATE_DIMENSIONS` 8 维、`FROZEN_CHECKS`、`check_all.py` 自动发现与检查数 16。`CODEBUDDY.md` 的 AOT 小节仅**新增**一段服务器 native 线描述（不改既有表述），`docs/` 与 `openspec/config.yaml` 不因此改写冻结项。marker 扩展与 `server/build.gradle`、CI、元数据内容原子提交。理由：CODEBUDDY.md:135-139 的冻结口径允许「逐次人拍板」的窄例外，用户已拍板「同步冻结口径与 CI」；把扩展限制在第 16 项门禁内部可保持 16 检查 / 8 维不变。备选「新增第 17 项门禁」会改检查数，被明确排除。

### D7 验收口径沿用 AOT 既有规则

在 Debian 13 虚拟机 `/srv/WarsmashModEngine` 实测：两个镜像 target 构建、runtime 层无 JRE / 无 fat jar、`docker compose up -d server lobby` 的 6115/udp 与 6119/tcp、`printf "start\n" | docker compose run --rm -T server` 的 `sending finishedTurn`、镜像体积与启动时间对比。只报实测留痕与相对结论、不设数值阈值、不虚构通过结论；不达标即记录**回退 JRE + fat jar 镜像**为默认容器产物，`desktop:runtime`（jlink）与 `desktop:dist` 原样保留。备选「设体积/启动时间硬阈值」与既有 AOT 验收口径冲突，不采用；峰值吞吐不是硬指标，不评估 Leyden / PGO。

### D8 文档与许可

`docs/development/build-and-test.md` 与 `docs/how-to/run-server.md` 更新容器启动方式、无 JRE 说明与回退口径，front matter `last_updated` 更新为 2026-12-11、四向 See also 不变；许可沿用 ADR 0003 的 GraalVM CE / SubstrateVM 与 AGPL-3.0 复核结论，不新增 ADR。native 产物无 JVMTI / javaagent APM / attach / 类重定义能力，仅作为**产物属性**在文档标注，不改写 JVM 热更规范。

## Risks / Trade-offs

- [封闭世界反射缺口：Netty / Protobuf / log4j2 / Gson / 用户持久化] → 按 D3 用 agent 覆盖两条服务器路径 + 版本化元数据 + 门禁 marker；实测启动日志逐项核对 `NoSuchMethodError` / `unsafeAllocated` 类缺口
- [NBT 1.1.20 具名 binary 行为与假设不符] → tasks 第一步用 `./gradlew :server:tasks --all` 核对任务名，必要时在 change 内按实测调整配置形态，不改 Java 源码
- [双 JDK（Temurin + GraalVM CE）让 builder 镜像变大] → builder 不进 runtime；仅增加首次构建时间，命名卷与层缓存复用
- [native-image 构建慢、内存占用高] → Linux CI job 独立运行，Gradle 低影响参数沿用；实测记录构建耗时但不设阈值
- [无 JRE 后可执行文件缺 glibc / CA 证书 / 时区] → 保留 `debian:13-slim` 基线与 `ca-certificates`，VM 实测启动与网络端口
- [冻结口径被误改] → D6 把扩展限定在第 16 项门禁内部，`git diff` 核对 `NATIVE_JOBS` / `GATE_DIMENSIONS` / `FROZEN_CHECKS` / `check_all.py` 不变
- [Windows / macOS 无服务器 native 产物] → 明确 Linux 容器目标为唯一目标，桌面三平台 job 冻结；本机开发与 CI 既有路径不受影响

## Migration Plan

无迁移：仅替换容器运行产物形态，不涉及数据库、协议、存档格式或端口变更。上线顺序为「核对 NBT 具名 binary 能力 → 配 `server/build.gradle` 与元数据 → 改 Dockerfile / compose → 扩展第 16 项门禁与 Linux CI job → VM 实测 → 更新两页中文文档 → 过既有门禁与 `./gradlew build`」。回退策略：把 `Dockerfile` runtime 恢复为 Temurin JRE + fat jar、compose command 恢复 `java -cp`、文档段落与门禁 marker / CI job 一并回滚即可；桌面三平台 native job 与 jlink / fat jar 产物始终不受影响，也不产生远端同步动作。

## Architecture Principles Compliance

本变更不写 Java 代码，原则层只用于约束构建配置、元数据与文档的职责划分；任何原则都不得覆盖 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权与转写文件版权头。

- **SRP**：触及。两个具名 binary 各对应一套服务器，元数据目录只服务服务器路径，桌面 AOT 配置不混入。
- **OCP**：触及。通过新增 binary 与窄门禁扩展加入新产物线，不改桌面 `graalvmNative` 主体与既有 15 项检查。
- **LSP**：不触及。无类型层次与替换关系。
- **DIP**：触及（配置层）。compose 服务依赖可执行文件路径与端口约定，不再依赖 JRE / classpath 细节；native 构建依赖 `metadataRepository` 与版本化配置注入。
- **ISP**：触及。服务器 native 产物只暴露启动、端口与标准输入，不携带图形栈、资产或 Gradle 缓存。
- **LoD**：触及。runtime 镜像只与 builder 产出的可执行文件交互，不接触源码树、wrapper 缓存与桌面 AOT 元数据。
- **CARP**：不触及（无新增代码组件）；复用 NBT 插件、GraalVM CE 与 Debian 13 slim 属于既有工具链组合，不引入为原则而做的抽象。
