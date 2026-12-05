# Design

## Context

构建链已稳定在 JDK 25 + Gradle 9.3.0（见 [构建与测试](../../../docs/development/build-and-test.md) 与 `build-toolchain` spec）。当前 6 个模块共 123 个 Java 文件含 415 处 `System.out`/`System.err` 输出调用、106 处 `printStackTrace`；根 `build.gradle` 无日志依赖；无 CI 配置、无 Python 脚本、无 `tools/` 目录。远程为 GitHub，适用 Actions。

`DesktopLauncher` 在非 `-nolog` 时用 `System.setOut`/`setErr` 把标准流重定向到 `Logs/<时间戳>.out.log`；`core/assets/Logs` 已被 `.gitignore` 忽略。`docs/development/contributing.md` 仍写着 JDK 17 / Gradle 7.3.3，且"已知未落地事项"里明确记着 CI 未接入链接检查。

动机见 proposal.md 的 Why，行为契约见 `specs/logging/spec.md` 与 `specs/repository-checks/spec.md`。

## Goals / Non-Goals

**Goals:**

- 用最小依赖形状让全部 6 个模块共用一份日志配置，且不残留直接控制台输出
- 让 `-nolog` 与默认启动两种模式都由日志配置控制，并保持控制台可见
- 提供本地可运行、CI 可复用的静态校验入口
- 在 PR 上自动执行校验与全项目构建
- 全量替换过程中逐文件保留第三方版权头，且不改变模拟语义

**Non-Goals:**

- 不引入 slf4j、logback、日志桥接或结构化日志/日志采集平台
- 不改动 20 Hz 锁步、`CSimulation`、技能、寻路、JASS 的语义与控制流
- 不实现 v0.0.3 的 Netty/Protobuf 迁移，不实现 `.proto` 内容本身
- 不引入 markdownlint、CODEOWNERS、多语言文档镜像（属于后续治理项）
- 不改变支持的 War3 资产版本与 ini 路径格式

## Decisions

### 1. log4j2 以"api + runtimeOnly"单点引入

在根 `build.gradle` 的 `allprojects.ext` 增加 `log4j2Version`（沿用 `gdxVersion`/`antlrVersion` 的既有写法）。只在 `:shared` 加 `api "org.apache.logging.log4j:log4j-api:$log4j2Version"` 与 `runtimeOnly "org.apache.logging.log4j:log4j-core:$log4j2Version"`；`api` 会经 `project(":shared")` 传递到 `:core`/`:desktop`/`:server`/`:jassparser`，`runtimeOnly` 会经 `runtimeElements` 进入消费者的运行时 classpath。给 `:fdfparser` 补一行 `implementation project(":shared")`（与 `:jassparser` 现有写法一致），避免为单模块重复声明日志依赖。

理由：项目 `config.yaml` 要求"prefer minimal dependencies"，只新增两个 jar、不引入桥接层；单点声明也避免 6 份版本漂移。替代方案（每个模块各声明一份，或改用 slf4j + 桥接）依赖更重且无收益。

### 2. 单一 `log4j2.xml` 放在 `:shared` 资源目录

给 `:shared` 加 `sourceSets.main.resources.srcDirs = ["resources/"]`，新增 `shared/resources/log4j2.xml`：一个 ConsoleAppender（默认开启）+ 一个 RollingFileAppender（可由系统属性关闭）。因为几乎所有模块都依赖 `:shared`，配置随 classpath 到达每个进程，包括 `desktop:runGame`、`server:run` 与两个 parser 的 `run` 任务。

理由：避免 `:desktop`/`:server` 各放一份配置导致行为分叉；也避开 `processResources NO-SOURCE` 现状需要额外改 3 个模块。替代方案（放工作目录 `core/assets/`）会让 `server:run` 读不到配置。

### 3. 移除 `System.setOut/setErr` 重定向，由 `-nolog` 控制 appender

`-nolog` 在参数解析阶段于日志系统初始化之前设置一个系统属性（如 `warsmash.log.file=false`）；`log4j2.xml` 用该属性决定 RollingFileAppender 是否启用。删除 `DesktopLauncher` 里手动创建 `Logs/` 与 `System.setOut/setErr` 的代码块。ConsoleAppender 始终开启，保证 `fdfparser:run` 等 CLI 任务的输出仍可见。

理由：保留 `setOut` 会让 log4j2 的 ConsoleAppender 在初始化时捕获已被重定向的流，文件输出既无法分级也无法滚动，且"级别与输出目标可独立配置"无法满足。这是 proposal 标注的 **BREAKING** 点：日志文件名/格式与 `-nolog` 的实现方式都变了。替代方案（只加 ConsoleAppender、保留重定向）不满足 spec 的可配置输出目标要求。

实现上用 `log4j2.configurationFile` 而非 `warsmash.log.file` 作为开关：`-nolog` 时在首次 `getLogger` 之前设为 `log4j2-console.xml`（仅 ConsoleAppender），默认则自动加载 `log4j2.xml`（Console + RollingFile）。因此 `DesktopLauncher` 不能用静态 `LOGGER` 字段（会提前初始化日志系统），改为在参数解析后取局部 `Logger`；`log4j2.xml` 的 `<AppenderRef level="${sys:warsmash.file.level:-info}">` 保留单文件 appender 级别的细粒度开关。

### 4. 全量替换的映射、白名单与分批顺序

- 映射：`System.out.println/print/printf` → `LOGGER.info`（高频诊断路径用 `LOGGER.debug`）；`System.err.*` → `LOGGER.error`/`warn`；`e.printStackTrace()` → `LOGGER.error("<上下文>", e)`。每个类加 `private static final Logger LOGGER = LogManager.getLogger(<类名>.class);`，保持 Java 8 语法、使用参数化日志避免字符串拼接开销。
- 白名单（不替换）：`System.setOut`/`System.setErr` 等流配置调用、`System.in`、`PrintStream` 类型声明与形参、注释与字符串字面量中的 "System.out"、Gradle 脚本里的 `System.in`。
- 分批按调用量降序，每批独立提交验证：`:core`(297) → `:shared`(50) → `:desktop`(41) → `:jassparser`(18) → `:server`(5) → `:fdfparser`(4)。每批跑 `./gradlew build`，并用 `git diff` 检查删除行不含版权头关键词（第三方版权头集中在约 49 个文件）。

理由：一次改 123 个文件无法定位回归；按模块分批可把每批的编译与版权头核对绑定在一起。

三处带流参数的 `printStackTrace(ps)` / `printStackTrace(writer)` 是**功能性写入**（`ExceptionPopup` 的 Swing 弹窗文本、`JassLog` 的 `.jass.log` 文件），不是直接诊断打印，不能简单丢弃：实现改用 `LOGGER.catching` / `LOGGER.error` 记录堆栈，同时用 `Throwable.getStackTrace()` 格式化到原 `PrintStream`，保留弹窗与日志文件内容。另有两处 `new XxxException(...).printStackTrace()` 链式调用改为 `LOGGER.catching(new XxxException(...))`。`System.err.println()` 的空参调用记为 `LOGGER.info("")`，`printf` 调用包一层 `String.format(...)`。

### 5. 校验脚本只用 Python 标准库，集中在 `tools/checks/`

`tools/check_all.py` 作为统一入口，聚合 `check_ini.py`（`[DataSources]` 的 Count 与 TypeNN/PathNN 配对、合法类型、正斜杠、必需 `resources` 文件夹）、`check_protocol.py`（协议定义与文档一致性）、`check_doc_links.py`（`docs/**/*.md` 相对链接存在性）、`check_copyright.py`（第三方版权头仍在）、`check_proto.py`（存在 `.proto` 时校验定义与引用，无文件时显式报告跳过）。每项打印结果，任一失败则入口非零退出。

理由：仓库当前无 `tools/`、无 Python 依赖管理；标准库方案无需 pip/requirements，CI 上只需 `actions/setup-python`。`.proto` 检查按 v0.0.3 预留，当前仓库 0 个 `.proto`，不虚报覆盖。

### 6. GitHub Actions 单 workflow

`.github/workflows/ci.yml`：`on: pull_request`，`checkout` + `setup-java`(Temurin 25, `cache: gradle`) + `setup-python`(3.x)，依次执行 `python tools/check_all.py` 与 `./gradlew build`。

理由：里程碑只要求 PR 上自动触发并通过；一个 workflow 便于把"校验脚本 + 构建"作为同一个必需检查。`jars/` 已在仓库中，runner 不需要额外资产。

### 7. 许可证与确定性的边界

log4j2 为 Apache-2.0，与项目 AGPL-3.0 的组合在 `docs/development/licensing.md` 补记一条依赖许可说明，并沿用该文"非法律建议"声明。日志调用只替换语句本身：`LOGGER` 产生的时间戳、线程名只进入 appender 输出，不写入模拟状态、不参与指令序列、不作为模拟分支条件；不改变 20 Hz 固定步长，也不改"全部游戏状态在渲染线程访问、网络线程经 `Gdx.app.postRunnable()` 交回"的既有线程模型。

## Risks / Trade-offs

| 风险 | 缓解 |
|---|---|
| 123 文件批量改动误删第三方版权头 | 按模块分批；每批 `git diff` 核对删除行；`check_copyright.py` 纳入本地与 CI 校验 |
| 替换把 CLI 任务必需的 stdout 变成不可见日志 | ConsoleAppender 默认开启；实测 `fdfparser:run`、`jassparser:run` 与 `-nolog` |
| log4j2 初始化与 `System.setOut` 顺序冲突 | 按决策 3 移除手动重定向，统一由 appender 承担 |
| `-nolog` 语义变化影响人工流程 | proposal 标记 BREAKING；`build-and-test.md` 与 `contributing.md` 同步更新 |
| 415 处日志带来性能开销 | 默认 INFO；高频路径用 DEBUG + 参数化日志，不在模拟热循环拼接字符串 |
| CI 需要下载 Gradle 9.3.0 与 Maven 依赖 | `setup-java` 的 Gradle 缓存；`jars/` 已随仓库提供 |
| Apache-2.0 与 AGPL-3.0 组合需合规复核 | 文档补记并声明非法律建议；发布前逐文件核查 |

## Migration Plan

1. 依赖与配置：加 `log4j2Version`、`:shared` 的 api/runtimeOnly 与资源目录、`:fdfparser` 的 shared 依赖、`log4j2.xml`；`./gradlew build` 验证
2. 校验脚本：先落地 `tools/checks/` 与 `check_all.py`，使后续批次可用 `check_copyright.py`
3. 日志迁移：按决策 4 分 6 批，每批 build + 版权头核对；最后处理 `-nolog` 与 `DesktopLauncher` 重定向，实测启动
4. CI：新增 workflow 并本地复现其命令；更新 `contributing.md`（含 JDK 17/Gradle 7.3.3 修正）、`build-and-test.md`、`writing-docs.md`、`licensing.md`
5. 集成：干净构建 + 全量脚本 + 启动实测 + 对照两份 spec 的场景逐条验证
6. 回滚：按批 `git revert` 即可；`log4j2.xml`、workflow 与脚本为新增文件可单独删除；`config.yaml` 与本变更制品不受影响

## Open Questions

- `log4j2Version` 的具体补丁版本以实现时 Maven Central 上支持 JDK 25 的最新 2.x 稳定版为准；这不改变 specs、方案或任务拆分。
