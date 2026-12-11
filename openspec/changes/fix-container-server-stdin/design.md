# Design

## Context

动机与实测缺口见 `proposal.md` 的 Why，行为契约见 `specs/containerized-game-server-startup/spec.md`。现状：`docker-compose.yml` 的 `server` 服务复用 `x-builder-base`（builder 镜像 + 源码 bind mount + `gradle-cache` 命名卷），命令为 `./gradlew server:run`，并设 `tty: true`；`lobby` 服务已基于 `runtime` 目标构建的 `warsmash-server:latest`，用 `java -cp /opt/warsmash/server-1.0.jar` 启动 `GamingNetworkServerMain`。`Dockerfile` 的 runtime 阶段内置 Temurin 25 JRE、`server:dist` 产出的 fat jar 与 `CMD ["java", "-jar", ...]`（Main-Class 为 `WarsmashServer`）；`WarsmashServer.main` 用 `Scanner(System.in)` 读 `start` 并调用 `startGame()`，后者经 `startTurn()` 打出 `sending finishedTurn <tick>` 日志。实测已确认 fat jar 直接启动输入 `start` 得到 `sending finishedTurn 4`，而 Gradle `server:run` 路径无可观察输出且 `docker attach` 因 TTY 拒绝非终端 stdin。

本变更**不触及任何 Java 源码**：可热更 Java 25 语法子集与 H1/H2/H3/H4、2000/200 有效行红线继续作为硬门禁。也**不触及 AOT 产物线**：`--no-fallback`、版本化可达性元数据、三平台 CI job、冻结的 JVM 热更源码规则与既有 16 项检查全部原样保留。模拟逻辑、20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与 `Gdx.app.postRunnable()` 分布均不变，只替换容器内进程启动方式。

## Goals / Non-Goals

**Goals:**

- 让 `server` 服务从 runtime 镜像的打包 fat jar 启动 `WarsmashServer`，stdin 直达 Java 进程
- 让 `start` 在交互终端与管道非 TTY 两种路径下都能触发 `startGame()` 并留下可观察日志
- 保持 compose 服务集合、端口语义、镜像分层与既有门禁不变

**Non-Goals:**

- 新增容器内的 Gradle `server:run` 开发服务（用户已拍板「不保留」）
- 改 `Dockerfile`、`server/build.gradle`、`server:dist` 产物、`.dockerignore` 或其它 compose 服务
- 改动 CI、门禁脚本、AOT 产物线、Java 源码与 20 Hz 锁步语义
- 引入图形显示栈或改变资产只读卷 / 正斜杠 ini 的挂载约定

## Decisions

### D1 server 服务改用 runtime 镜像与 fat jar

`server` 服务去掉 `<<: *builder-base`，改为与 `lobby` 同款的 `build: {context: ., target: runtime}` + `image: warsmash-server:latest`，命令覆盖 runtime 的 CMD 为 `["java", "-cp", "/opt/warsmash/server-1.0.jar", "com.etheller.warsmash.networking.WarsmashServer"]`；不再挂载 `.:/workspace` 与 `gradle-cache:/gradle-cache`，也不再设 `GRADLE_USER_HOME`。理由：Gradle `run` 的 JavaExec 不透传 stdin 且需要 Gradle daemon 与源码挂载，是缺口的根因；fat jar 路径已实测可透传，且与 `add-docker-support` 设计 D1 的「runtime 只携带服务器产物」分层一致。备选「保留 builder 服务并给 Gradle 加 stdin 参数」不可行：application 插件的 `run` 任务没有命令行 stdin 开关，改 `server/build.gradle` 又超出本变更范围；「把 Gradle 项目塞进 runtime」违背分层目标。

### D2 去掉 `tty: true`，保留 `stdin_open: true`

`tty: true` 使 `docker attach` 对非终端 stdin 报 `cannot attach stdin to a TTY-enabled container`，也让自动化验收只能走伪终端模拟。去掉后 `stdin_open: true` 保证 stdin 保持打开，`docker compose run --rm -T server` 配 `printf "start\n"` 与交互终端两条路径都可达。备选「保留 tty 并只用交互终端」无法在 CI/自动化中复现验收，也不满足新 spec 的管道场景。

### D3 compose 服务集合不变，x- 扩展字段保持

`x-builder-base` 锚点继续由 `build` / `test` / `check` 复用，`gradle-cache` 命名卷只服务构建类服务；`x-asset-mounts` 的示例命令仍指向 `server`，追加 `-v` 只读卷的用法不变。`server` 与 `lobby` 同名镜像配置重复声明 build 段，compose 会按相同 target 复用缓存，成本可忽略。备选「抽出 x-runtime-base 锚点」属于额外重构，不改行为，不做。

### D4 验收以 Debian 13 虚拟机实测为准

用户已提供装有 Docker 的 Debian 虚拟机（`/srv/WarsmashModEngine`），验收在那里跑：`docker compose config --quiet`、`printf "start\n" | docker compose run --rm -T server` 观察 `sending finishedTurn`、`docker compose up -d server lobby` 检查 6115/udp 与 6119/tcp、`docker top` 确认无 Gradle 进程；本机回归用 `python tools/check_all.py`、`openspec validate --strict` 与 `./gradlew build`。备选「只改文件不做容器实测」正是上一轮留下缺口的原因，不采用。

### D5 文档口径

`docs/how-to/run-server.md` 的「容器启动」段落改写：`server` 与 `lobby` 都基于 runtime 镜像 fat jar，补 `printf "start\n" | docker compose run --rm -T server` 示例，删除「挂载源码后执行 `./gradlew server:run`」的表述；`docs/development/build-and-test.md` 的容器化段落补充 `server` 服务启动方式与 stdin 示例。两页 `last_updated` 更新为 2026-12-11，四向 See also 与 front matter 规则不变，改动后跑 `check_doc_links.py`。

## Risks / Trade-offs

- [runtime 镜像未重建时 server 服务用的是旧 fat jar] → 文档已列 `docker build --target runtime` 前置命令；compose 的 build 段在镜像缺失时也会触发构建，验收时显式重建
- [去掉 tty 影响交互终端下的信号 / 行缓冲行为] → 保留 `stdin_open`，按 D4 同时实测交互与管道两条路径
- [`docker compose up -d server` 无 stdin 输入源] → 文档给出 `run` + `printf` 的验收命令；`up -d` 只用于端口与进程检查，不作为 start 验收路径
- [两个服务重复声明同一 image 的 build 段导致重复构建] → 同 target 缓存命中，实测 `docker compose config` 与构建日志确认
- [新增 capability 与活动 change 的 delta 领域重叠] → 采用细分 capability 且只用 ADDED，避免归档时同步冲突；归档顺序仍建议先归档 `add-docker-support`
- [改动触发编码基线或文档链接门禁] → 新文本按 UTF-8 / LF / 末尾换行 / 无行尾空格书写，`python tools/check_all.py` 作为不改动的回归基线

## Migration Plan

无迁移：仅替换 compose 中一个服务的启动方式，不涉及数据库、协议、存档格式或端口变更。上线顺序为「改 compose → Debian 虚拟机实测 stdin 与端口 → 更新两页中文文档 → 过既有门禁与 `./gradlew build`」。回退策略：把 `server` 服务恢复为 `<<: *builder-base`、`./gradlew server:run` 命令与 `tty: true`，并回滚两页文档段落即可；命名卷与镜像由使用者自行清理，本机 `./gradlew server:run` 与 CI 路径始终不受影响，也不产生远端同步动作。

## Architecture Principles Compliance

本变更不写 Java 代码，原则层只用于约束 compose 与文档的职责划分；任何原则都不得覆盖 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权与转写文件版权头。

- **SRP**：触及。`server` 只负责启动对局服务器，`build` / `test` / `check` 继续负责构建类任务，不再混用 builder 镜像职责。
- **OCP**：触及。通过替换一个服务的镜像与命令扩展行为，不修改 `Dockerfile`、Gradle 配置或其它服务。
- **LSP**：不触及。无类型层次与替换关系。
- **DIP**：触及（配置层）。`server` 依赖 runtime 镜像的打包产物与 `stdin_open` 约定，不再依赖 Gradle 项目结构与源码挂载。
- **ISP**：触及。`server` 只暴露 UDP 6115 与标准输入，不再被迫携带构建期依赖与缓存卷。
- **LoD**：触及。compose 服务与 runtime 镜像只通过镜像名、端口与命令交互，不接触 builder 阶段内部路径。
- **CARP**：不触及（无新增代码组件）；复用已有 runtime 镜像与 fat jar 属于既有产物组合，不引入为原则而做的抽象。
