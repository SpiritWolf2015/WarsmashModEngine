# Proposal

## Why

用户指出容器里跑服务器更适合 GraalVM Native Image：当前 `Dockerfile` 的 runtime 阶段是 `debian:13-slim` + Temurin 25 JRE + `server:dist` fat jar（约 431MB），仍要带 JVM 才能启动；而项目已有的 GraalVM AOT 产物线只覆盖桌面客户端 `DesktopLauncher`（`desktop/build.gradle:101-137`），服务器没有 native binary。本变更把两套服务器也做成不带 JRE 的 native 可执行文件，让容器运行镜像去掉 JRE、缩小体积并改善冷启动，同时沿用用户拍板的 Debian 13 基础镜像与开源工具链。

> 范围拍板（2026-12-11）：两套服务器都做（`WarsmashServer` UDP 6115 与 `GamingNetworkServerMain` TCP 6119）；无 JRE 的运行镜像仍用 `debian:13-slim`；只用开源 GraalVM CE（排除 Oracle GraalVM）。
>
> 设计假设（记录在案，不改变拍板范围）：Native Image 不支持交叉编译，服务器 native 产物以 **Linux x86_64 容器目标**为唯一目标；桌面 AOT 的 Windows / Linux / macOS 三平台 job 保持冻结不变。为让服务器 native 线被门禁与 CI 覆盖，人拍板允许对第 16 项 `check_native_image_config.py` 做 marker / 自测扩展并新增 Linux CI job，但**检查数保持 16、`GATE_DIMENSIONS` 保持 8 维、`check_all.py` 自动发现与 `FROZEN_CHECKS` 一律不动**。

## What Changes

- **服务器 native 构建**：`server/build.gradle` 应用 `org.graalvm.buildtools.native` 1.1.20，配置两个具名 native binary 分别指向 `WarsmashServer` 与 `GamingNetworkServerMain`，共用 `--no-fallback`、`metadataRepository` 1.0.24 与版本化配置目录；`graalvmNative.agent` 的 tracing 覆盖 `server:run` 与大厅启动路径并经 `config-merge-dir` 合并。
- **版本化元数据**：新增 `server/src/main/resources/META-INF/native-image/warsmash-server/`，登记 Netty 4.2 / Protobuf 4.36 / log4j2 / Gson / commons-codec 的反射、JNI、资源、ServiceLoader 与动态代理目标，以及大厅用户持久化用到的类型；`-H:Preserve=all` 不作为脚手架，元数据从第一天起精确登记。
- **Docker 产物线**：`Dockerfile` 的 builder 阶段补开源 GraalVM CE 25.6.5.1 的 `native-image` 与 Debian 13 上的 C 工具链，产出两个服务器可执行文件；runtime 阶段仍为 `debian:13-slim`，**去掉 Temurin JRE 下载与 fat jar**，只复制两个可执行文件与必要运行资源，`EXPOSE 6115/udp` / `6119/tcp` 不变。
- **compose 与文档**：`docker-compose.yml` 的 `server` / `lobby` command 指向可执行文件，`stdin_open: true` 与端口映射不变；`docs/development/build-and-test.md`、`docs/how-to/run-server.md` 同步容器启动与回退说明。
- **CI 与门禁**：`.github/workflows/ci.yml` 新增 Linux 服务器 native 构建 job（桌面三平台 job 不动）；第 16 项门禁新增服务器 binary 接线、元数据与 CI job 的 marker / 自测扩展，与配置内容原子提交，保持 16 项检查、8 维度、自动发现与冻结清单不变。
- **验收与回退**：在 Debian 13 虚拟机上实测两个镜像构建、镜像层无 JRE、两套服务器端口与 `start` 标准输入语义、镜像体积对比；若封闭世界无法闭合或验收不达标，**回退 JRE + fat jar 镜像**为默认容器产物，`desktop:runtime`（jlink）与 `desktop:dist` 仍原样保留。
- **BREAKING（仅容器运行产物）**：`warsmash-server:latest` 不再包含 JRE 与 `server-1.0.jar`，容器内的 `java` 命令不再可用；本机 `./gradlew server:run`、`server:dist` 与 CI 既有路径不变。

## Capabilities

### New Capabilities

- `server-native-image-distribution`: 服务器两套 native binary 的构建接线、版本化可达性元数据与 tracing 覆盖、无 JRE 容器运行镜像、Linux CI 与第 16 项门禁扩展、验收与回退口径。

### Modified Capabilities

- `containerized-build-and-server`: MODIFIED `Multi-stage image layers`，runtime 阶段改为只携带服务器 native 可执行文件而非 JRE + fat jar；其余 requirement 与场景保持原样。
- `containerized-game-server-startup`: MODIFIED `Game server starts from the runtime image`，对局服务器从 runtime 镜像的 native 可执行文件启动，标准输入与端口场景语义不变。

> 不改 `native-image-distribution`：桌面 AOT 产物线是并存的第三类产物，其 8 条 requirement 与三平台 CI 口径保持冻结；不新增 `build-toolchain` delta：JDK 25 / Gradle 9.3.0 版本线不变。

## Impact

- 改动文件：`server/build.gradle`、`Dockerfile`、`docker-compose.yml`、`.github/workflows/ci.yml`、`tools/checks/check_native_image_config.py`、新增服务器元数据目录、`docs/development/build-and-test.md` 与 `docs/how-to/run-server.md`
- 依赖：不新增 Java 依赖；沿用开源 GraalVM CE 25.6.5.1、Native Build Tools 1.1.20、reachability metadata 1.0.24（与桌面 AOT 版本线一致），按 ADR 0003 复核 SubstrateVM 与 AGPL-3.0 的许可组合
- 运行时：容器不再依赖 JVM；native 产物不具备 JVMTI / `java.lang.instrument` / attach / javaagent APM / 类重定义能力，运维上以重新发版代替热更（**产物属性**，不改写 JVM 热更规范）
- 门禁与 CI：`python tools/check_all.py` 仍为唯一入口，检查数 16；CI 的 `conventions` / `build` / `verify-windows` 与桌面三平台 native job 不变，固定 Python 3.12 与 `@fission-ai/openspec@2.3.0` 不变
- **模拟逻辑与锁步确定性**：不触及 `CSimulation`、技能、行为、寻路与 JASS 触发器，不改 20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与 `Gdx.app.postRunnable()` 分布；仅替换容器内进程形态
- **War3 资产版本**：不影响，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）；资产只读卷与正斜杠 ini 的挂载约定不变
- **许可与版权**：基础镜像与工具链全部开源（Debian 13、GraalVM CE、NBT），不引入闭源发行版；不改动任何转写文件版权头，不把正版资产打进镜像
