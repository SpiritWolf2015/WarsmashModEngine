# Proposal

## Why

`add-docker-support` 在 Debian 虚拟机实测时发现一处验收缺口：compose 的 `server` 服务走 `./gradlew server:run`，`start` 标准输入无法触发 `startGame()`——`docker attach` 因 `tty: true` 报 `cannot attach stdin to a TTY-enabled container because stdin is not a terminal`，`docker compose run -T` 与 pty 模拟交互终端均未出现 `sending finishedTurn` 日志；而 runtime 镜像直接 `java -cp /opt/warsmash/server-1.0.jar com.etheller.warsmash.networking.WarsmashServer` 输入 `start` 已实测得到 `sending finishedTurn 4`，证明程序语义没问题，缺口在 Gradle `run` 的 stdin 透传。本变更把 `server` 服务改为基于 runtime 镜像的 fat jar 启动，闭合该行为契约。

> 范围拍板（2026-12-11）：改为 fat jar 启动后**不保留**容器内的 Gradle `server:run` 开发入口，compose 服务集合不变；本机 `./gradlew server:run` 仍是开发入口。

## What Changes

- **server 服务换镜像与命令**：`docker-compose.yml` 的 `server` 不再复用 `x-builder-base`，改用 `runtime` 目标构建的 `warsmash-server:latest`，命令改为 `java -cp /opt/warsmash/server-1.0.jar com.etheller.warsmash.networking.WarsmashServer`，不再挂载仓库源码与 `gradle-cache` 命名卷。
- **stdin 可透传**：保留 `stdin_open: true`，去掉 `tty: true`，使 `docker compose run --rm -T server` 配 `printf "start\n"` 与交互终端两种路径都能把 `start` 送到 `WarsmashServer`；`6115:6115/udp` 端口映射不变。
- **移除容器内 Gradle 开发入口**：compose 不再提供 `./gradlew server:run` 服务，也未新增替代服务；本地 `./gradlew server:run` 与 `docs/how-to/run-server.md` 记载的开发入口保持原样。
- **文档同步**：`docs/how-to/run-server.md` 与 `docs/development/build-and-test.md` 更新 `server` 服务的启动方式、`start` 示例与 headless 边界说明，遵循 front matter 与四向 See also。
- **明确不变**：`Dockerfile`、`.dockerignore`、`build` / `test` / `check` / `lobby` 服务、`server:dist` 产物、`server/build.gradle`、CI、16 项门禁、AOT 产物线与 Java 源码规范均不改动。
- **BREAKING（仅容器开发入口）**：`server` 容器内不再有源码与 Gradle 缓存挂载，不能再用它跑 `server:run`；这是用户拍板的取舍，不影响本机与 CI 路径。

## Capabilities

### New Capabilities

- `containerized-game-server-startup`: 对局服务器容器从运行镜像的打包产物启动、标准输入 `start` 的两种可达路径、UDP 6115 端口与服务集合边界。

### Modified Capabilities

无。

> 不用 `containerized-build-and-server` 的 MODIFIED delta：该 capability 只存在于活动 change `add-docker-support` 的 delta，主规格尚未归档；`openspec validate` 明确提示归档时「target spec does not exist; only ADDED requirements are allowed for new specs」会拒绝 MODIFIED。改新增细分 capability，符合主规格按具体行为拆分的既有组织方式（`native-image-distribution` / `native-image-measured-acceptance` 等），也不与活动 delta 抢同一 requirement。归档顺序仍建议先归档已完成的 `add-docker-support`，再归档本 change。
>
> 不新增 `build-toolchain` delta：容器入口仍与本地命令等价，JDK 25 / Gradle 9.3.0 版本线不变。

## Impact

- 改动文件：`docker-compose.yml`、`docs/how-to/run-server.md`、`docs/development/build-and-test.md`；不改 Dockerfile、门禁脚本、CI 配置与任何 Java 源码
- compose：`x-builder-base` 锚点仍由 `build` / `test` / `check` 三个服务复用；`server` 与 `lobby` 共用 `warsmash-server:latest` 镜像，`gradle-cache` 命名卷只服务于构建类服务
- 运行形态：`server` 容器不再依赖 Gradle daemon 与源码挂载，启动更快、stdin 直达 Java 进程；UDP 6115 与 TCP 6119 端口语义不变
- 门禁与 CI：`python tools/check_all.py` 仍为唯一入口，检查数保持 16；CI 的 `conventions` / `build` / `verify-windows` 与三平台 native job 不变
- **模拟逻辑与锁步确定性**：不触及 `CSimulation`、技能、行为、寻路与 JASS 触发器，不改 20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与 `Gdx.app.postRunnable()` 分布；仅替换容器内进程启动方式
- **War3 资产版本**：不影响，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）；资产只读卷与正斜杠 ini 的挂载约定不变
- **许可与版权**：继续使用 Debian 13 基础镜像与开源 Temurin 25 JRE，不引入新依赖、不改任何转写文件版权头
