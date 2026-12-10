# Tasks

## 1. 镜像骨架与构建上下文

- [x] 1.1 新增根目录 `.dockerignore`，排除 `.git/`、`.gradle/`、各模块 `build/`、`Logs/`、`__pycache__/`、本机游戏资产目录与 ini 中的绝对路径，验证方式：执行 `docker build` 时构建 context 不含上述路径，且用 `docker run --rm <builder> ls` 确认仓库根无资产与构建中间物
- [x] 1.2 新增多阶段 `Dockerfile` 的 `builder` 阶段，以开源 Eclipse Temurin JDK 25 为基础镜像、预装 wrapper 所需无头工具，并让 `GRADLE_USER_HOME` 指向可被卷覆盖的目录，验证方式：`docker build --target builder -t warsmash-builder .` 成功，且 `docker run --rm warsmash-builder ./gradlew --version` 报告 Gradle 9.3.0 与 JDK 25 launcher JVM
- [x] 1.3 在 `builder` 阶段产出 `server:dist`，并新增 `runtime` 阶段只复制服务器分发产物与 JRE 运行时，验证方式：`docker build --target runtime -t warsmash-server .` 成功，镜像内不含仓库源码、`build/` 与 wrapper 缓存，且 `warsmashgn` 分发产物可直接启动

## 2. 编译、测试、门禁服务与对应文档

- [x] 2.1 新增 `docker-compose.yml` 的 `build` / `test` / `check` 具名服务，复用 builder 镜像并 bind mount 仓库根目录，命令分别等价于 `./gradlew build`、`:shared:test` 与 `:server:test`、`python tools/check_all.py`，验证方式：逐条 `docker compose run --rm <service>` 执行，编译六模块成功、JUnit 套件运行、门禁输出 `[PASS]` / `[FAIL]` / `[SKIP]`
- [x] 2.2 为 `GRADLE_USER_HOME` 配置命名卷并沿用低影响 Gradle 参数（`--no-daemon`、`--max-workers`），验证方式：第二次执行 `build` 服务复用缓存不重新下载依赖；修改任一源码文件后不重建镜像即可在 `build` 服务中观察到变化；本地 `./gradlew build` 结果保持不变
- [x] 2.3 在 `docs/development/build-and-test.md` 补充容器化命令、构建前提（首次需网络访问 Maven）、缓存与挂载说明及「不提供图形客户端」声明，验证方式：按文档命令逐条执行成功，`python tools/checks/check_doc_links.py` 通过且 front matter 的 `last_updated` 与四向 See also 完整

## 3. 服务器运行、资产边界与对应文档

- [x] 3.1 在 compose 中提供 `server` 服务（挂载源码跑 `server:run`，声明 UDP 6115）与基于 runtime 镜像的独立启动入口（大厅服务器，声明 TCP 6119），验证方式：分别启动后端口映射生效、日志与 `docs/how-to/run-server.md` 描述一致，`start` 标准输入仍可调用 `startGame()`
- [x] 3.2 在 compose 与文档中约定资产只读卷与正斜杠路径的临时 ini 挂载，验证方式：容器内 `[DataSources]` 可解析挂载路径，且 `docker history` / 镜像层检查确认任何镜像都不含 MPQ、BLP 等正版资产文件
- [x] 3.3 在 `docs/how-to/run-server.md` 补充容器启动两套服务器、端口映射、资产挂载与 headless 边界说明，验证方式：按文档命令启动成功，`python tools/checks/check_doc_links.py` 通过且四向 See also 无失效链接

## 4. 回归与验收

- [x] 4.1 以既有基线回归：执行 `python tools/check_all.py`、`openspec validate --strict`、`./gradlew build`，验证方式：门禁全为 `[PASS]` / `[SKIP]` 且检查数仍为 16，制品严格校验通过，全项目编译与测试成功
- [x] 4.2 核对范围与冻结面：确认 `Dockerfile` / compose 无 Mesa、OpenGL、X11 与 `DISPLAY` 声明，`.github/workflows/ci.yml`、`tools/checks/check_*.py`、`check_all.py`、`build.gradle` 与 AOT 产物线均无改动，验证方式：`git diff --stat` 只列出本变更预期的三个新文件与两页中文文档，`git status --short` 与 `docker compose config` 输出一致

## Workflow follow-up

- 完成实现与验收后归档本 change，按项目流程同步 specs 并运行 `python tools/check_all.py` 与 `openspec validate --strict`。
- 是否补 CI 的 docker 冒烟 job 与 Docker 静态门禁，由人拍板后另起独立变更，不在本 change 内实施。
