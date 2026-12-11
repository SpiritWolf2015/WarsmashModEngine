# Proposal

## Why

项目当前只有「开发者本机装 JDK 25 + 用 Gradle 9.3.0 wrapper」这一条构建路径：Windows 走 `gradlew.bat`，Linux/macOS 走 `./gradlew`，CI 则由 GitHub runner 上的 Temurin 25 单独复现一次。开发者缺少一个可复现、无本机 JDK 依赖的 Linux 环境来编译、跑 JUnit 测试、跑仓库门禁与启动联机服务器；换机器或换发行版时容易出现环境差异。本变更把这套环境固化为容器化入口，让 Linux 上的日常操作在一致的镜像里完成。

> 范围拍板（2026-12-10）：采用「多阶段 Dockerfile + docker-compose」形态；容器定位为 headless，**不纳入**图形客户端所需的 OpenGL 3.3 / X11 转发；**暂不新增** Docker 静态门禁与 CI job，保持现有 16 项检查与 AOT 冻结口径不变，验证靠本机 `docker build` / `docker compose` 实测。

## What Changes

- **构建镜像**：新增多阶段 `Dockerfile`，以 Debian 13 (trixie) 为基础镜像，叠加开源 Eclipse Temurin 25 固定版本的 JDK / JRE（与 CI 的 `actions/setup-java` `distribution: temurin` 主线一致，带 SHA256 校验），builder 阶段固定 JDK 25、预装 Gradle wrapper 所需的无头工具并预热依赖缓存；不使用 Oracle JDK / Oracle GraalVM 等闭源发行版。
- **运行镜像**：runtime 阶段只携带 JRE 与 `server:dist` 产物（对局服务器 `WarsmashServer`、大厅服务器 `GamingNetworkServerMain`），不复制源码、不复制 `jars/` 之外的构建中间物，声明 UDP 6115 与 TCP 6119。
- **compose 服务**：新增 `docker-compose.yml`，提供 `build`（`./gradlew build`）、`test`（`:shared:test` / `:server:test`）、`check`（`python tools/check_all.py`）与 `server`（`server:run` / 大厅产物）等入口；仓库源码与 Gradle/Python 缓存经挂载或命名卷提供，便于反复执行而不重建镜像。
- **资产边界**：新增 `.dockerignore` 排除 `build/`、`.gradle/`、`Logs/`、`.git/`、本机资产与 ini 中的绝对路径；正版 War3 资产**不入镜像**，运行时以只读卷挂载并用正斜杠路径的临时 ini 指向，符合 AGPL 与资产版权边界。
- **文档**：在 `docs/development/build-and-test.md` 与 `docs/how-to/run-server.md` 补充容器化命令、端口映射、资产挂载与「不提供图形客户端」的说明，遵循四向 See also 与 front matter 规则。
- **明确不变**：不改 `.github/workflows/ci.yml`、不新增 `tools/checks/check_*.py`、不改 `check_all.py` 自动发现的 16 项检查、不改 JDK 25 / Gradle 9.3.0 / `nativeCompile` 等既有产物线与 Java 源码规范；`desktop:runtime`（jlink）仍为默认回退产物。
- **BREAKING**：无。既有本地命令与 CI 路径保持原样，容器入口是新增的并列入口。

## Capabilities

### New Capabilities

- `containerized-build-and-server`: 多阶段镜像的分层与基础镜像口径、compose 服务与等价命令、Gradle/依赖缓存复用、服务器端口与运行形态、正版资产与 ini 的挂载边界、headless 范围与验收方式。

### Modified Capabilities

- `build-toolchain`: ADDED 一条「Containerized build entry points」requirement，声明容器入口与本地 `./gradlew` 命令等价、不改既定 JDK 25 与 Gradle 9.3.0 版本线；保留现有 8 条 requirement 与全部场景。

> 不新增 `repository-checks` / `native-image-distribution` 的 delta：本变更不新增门禁脚本、不改第 16 项门禁的冻结清单与 8 维度自测、不改 native 产物线与三平台 CI job。

## Impact

- 新增文件：`Dockerfile`、`docker-compose.yml`、`.dockerignore`；文档改动限于 `docs/development/build-and-test.md` 与 `docs/how-to/run-server.md`
- 构建与依赖：不改 `build.gradle`、`settings.gradle`、`gradle/wrapper/gradle-wrapper.properties` 与六个模块的 `sourceCompatibility`；镜像内依赖仍由 Gradle wrapper 从 Maven 仓库拉取，`jars/*.jar` 从挂载的仓库目录读取
- 门禁与 CI：`python tools/check_all.py` 仍为唯一入口，检查数保持 16；CI 的 `conventions` / `build` / `verify-windows` / 三平台 native job 不变，固定 Python 3.12 与 `@fission-ai/openspec@2.3.0` 不变
- 运行形态：服务器容器以 headless 方式绑定 UDP 6115 / TCP 6119；不安装 Mesa/OpenGL/X11 栈，也不提供 `-window` 图形启动示例
- **模拟逻辑与锁步确定性**：不触及 `CSimulation`、技能、行为、寻路与 JASS 触发器，不改 20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与 `Gdx.app.postRunnable()` 分布；容器只是运行环境的替换，不改变游戏状态语义
- **War3 资产版本**：不影响，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）；资产经只读卷与 ini 的 `[DataSources]` 读取，`MaxPlayers` 等版本相关配置口径不变
- **许可与版权**：基础镜像取 Debian 13，JDK / JRE 取开源 Temurin 25 固定版本，与 AGPL-3.0 项目及「只用开源工具链」偏好一致；不复制任何转写文件版权头内容，不把正版资产打包进镜像
