# Tasks

## 1. 服务器 native 构建接线与元数据

- [x] 1.1 核对 Native Build Tools 1.1.20 在 `server` 模块的具名 binary 能力，验证方式：`./gradlew :server:tasks --all` 列出实际 native 任务名，登记 `nativeCompileGameServer` / `nativeCompileLobbyServer`（或实测等价名）作为后续命令依据，且不改 `settings.gradle` 模块结构
- [x] 1.2 在 `server/build.gradle` 应用 `org.graalvm.buildtools.native` 1.1.20，注册两个具名 binary 分别指向 `WarsmashServer` 与 `GamingNetworkServerMain`，共用 `--no-fallback`、`metadataRepository` 1.0.24、版本化配置目录与 `nativeImageClasspath`，验证方式：`./gradlew :server:tasks --all` 显示两个任务，`./gradlew build` 仍成功，且 `git diff -- server/build.gradle` 不触碰 `application` / `dist` 既有配置
- [x] 1.3 新增 `server/src/main/resources/META-INF/native-image/warsmash-server/` 的六份配置与说明文件，并让 `graalvmNative.agent` 的 `metadataCopy` 覆盖 `server:run` 与大厅启动路径，验证方式：配置文件符合 UTF-8 / LF / 末尾换行基线，`config-merge-dir` 合并后的配置含 Netty / Protobuf / log4j2 / Gson 与 `META-INF/services` 条目，且 `git diff` 不出现 `gdx-svmhelper` 或 `-H:Preserve=all`
- [x] 1.4 用开源 GraalVM CE 25.6.5.1 构建两个服务器可执行文件，验证方式：两个 native 任务均 BUILD SUCCESSFUL，产出的可执行文件在 `debian:13-slim` 容器内不带 JRE 即可启动并绑定预期端口；`./gradlew build` 回归成功

## 2. 容器与 compose 产物线

- [x] 2.1 在 `Dockerfile` 的 builder 阶段安装固定版本 GraalVM CE 25.6.5.1（SHA256 校验）与 Debian 13 C 工具链，保留 Temurin 25 JDK 作为 `JAVA_HOME`，验证方式：`docker build --target builder -t warsmash-builder .` 成功，容器内 `native-image --version` 与 `./gradlew --version` 分别报告 GraalVM CE 25 与 Gradle 9.3.0 / JDK 25
- [x] 2.2 改写 runtime 阶段与 `docker-compose.yml`：runtime 去掉 Temurin JRE 下载与 `server-1.0.jar`，只 COPY 两个可执行文件到 `/opt/warsmash/`；`server` / `lobby` command 指向各自可执行文件，`stdin_open: true` 与 6115/udp、6119/tcp 不变，验证方式：`docker build --target runtime -t warsmash-server .` 成功，镜像层内无 `java` 可执行文件、无 JRE 目录与 fat jar，`docker compose config --quiet` 通过且服务集合仍为 5 个
- [x] 2.3 在 Debian 13 虚拟机同步改动并实测，验证方式：`docker compose up -d server lobby` 后 `ss -lntup` 显示 6115/udp 与 6119/tcp，`printf "start\n" | docker compose run --rm -T server` 出现 `sending finishedTurn`，`docker top` 只见 native 进程，记录镜像体积与启动时间的实测留痕和相对结论，不设数值阈值、不虚构通过结论

## 3. CI、门禁与对应文档

- [x] 3.1 在 `.github/workflows/ci.yml` 新增 `server-native-linux` job（`graalvm/setup-graalvm@v1` + `graalvm-community` + JDK 25）构建并上传两个可执行文件，验证方式：`git diff -- .github/workflows/ci.yml` 只新增该 job，`native-windows` / `native-linux` / `native-macos` 与 `conventions` / `build` / `verify-windows` 步骤原样，CI 文本无远端同步命令
- [x] 3.2 在第 16 项 `check_native_image_config.py` 内新增服务器 binary / 元数据 / `server-native-linux` job 的 marker 与真红/真绿自测案例，与 `server/build.gradle`、CI、元数据内容原子提交，验证方式：`python tools/check_native_image_config.py` 通过且报告新增检查项，`GATE_DIMENSIONS` 仍 8 维、`NATIVE_JOBS` 仍三平台、`FROZEN_CHECKS` 与 `check_all.py` 自动发现不变，`python tools/check_all.py` 仍为 16 项检查 0 问题
- [x] 3.3 更新 `docs/development/build-and-test.md` 与 `docs/how-to/run-server.md` 的容器启动、无 JRE 产物与回退口径说明，验证方式：`python tools/checks/check_doc_links.py` 通过，两页 front matter 的 `last_updated` 为 2026-12-11 且四向 See also 完整，`CODEBUDDY.md` AOT 小节仅新增段落、既有冻结表述未改

## 4. 集成回归

- [x] 4.1 以既有基线回归并核对范围，验证方式：`python tools/check_all.py` 为 16 项检查 0 问题、`openspec validate --strict` 通过、`./gradlew build` 成功；`git diff --stat` 与 `git status --short` 只列出本变更预期文件与 change 目录，`java-hotswap-shape` 主规格、ADR 0002 修订段、既有 15 项门禁脚本与冻结 CI 步骤均无改动；验收不达标时按回退口径记录 JRE + fat jar 镜像为默认容器产物

## Workflow follow-up

- 完成实现与验收后归档本 change，按项目流程同步 specs 并运行 `python tools/check_all.py` 与 `openspec validate --strict`。
- 是否把服务器 native 产物扩展到 Windows / macOS，以及是否评估峰值吞吐或 Leyden AOT Cache，均由人拍板后另起变更；本 change 不做。
