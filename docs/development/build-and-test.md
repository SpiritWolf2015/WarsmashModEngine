---
title: 构建与测试
last_updated: 2026-12-17
status: complete
---

# 构建与测试

## 工具链

项目使用 **JDK 25** 编译与运行，构建使用 **Gradle 9.3.0 wrapper**（`gradle/wrapper/gradle-wrapper.properties`）。`JAVA_HOME` 必须指向 JDK 25；可用 `./gradlew --version` 核对 Gradle 版本与 Launcher JVM。

Windows 用 `gradlew.bat`，Linux/macOS 用 `./gradlew`。所有命令在项目根目录执行。

6 个模块通过 `java { sourceCompatibility = JavaVersion.VERSION_25 }` 设置编译版本；Gradle 9 已移除 `JavaPluginConvention`，不能再在顶层写 `sourceCompatibility = 1.17`。源码使用 **可热更 Java 25 语法子集**（允许 `var`、文本块、`instanceof` 模式匹配、灵活构造器体；禁止 record、sealed、紧凑源文件、模块导入、lambda、switch 等结构生成型语法），以 `CODEBUDDY.md` 的「Java 源码与架构原则」小节为单一权威，由 `check_java_hotswap_shape.py` 的 H1/H2/H3/H4 强制。

## 常用命令

```bash
./gradlew build                 # 全项目编译
./gradlew desktop:runGame       # 运行游戏（工作目录 core/assets）
./gradlew desktop:runViewer     # 运行 MDX 模型查看器
./gradlew desktop:debug         # 带调试器启动游戏（JDWP 端口 5005）
./gradlew desktop:runtime       # 构建发布镜像 → desktop/build/image
./gradlew desktop:dist          # 打包单 jar → desktop/build/libs/warsmash-dist.jar
./gradlew nativeCompile         # 构建不带 JRE 的 Native Image 可执行文件
./gradlew server:run            # 运行 WarsmashServer
```

Windows 根目录的 `welaunch.bat` 等价于 `gradlew.bat desktop:runGame -Pargs="%*"`，可双击带参启动。

`desktop:runtime` 及 server 的 application 任务由 `org.beryx.runtime` **2.0.1** 插件提供；1.12.5 在 Gradle 9 / JDK 25 下会在 `desktop:jre` 失败（Groovy 4 移除了 `PluginDefaultGroovyMethods`）。

`desktop:dist` 产出含 assets 的 fat jar `warsmash-dist.jar`，与常规 `desktop-1.0.jar` 分开存放，避免 Gradle 9 的任务输出校验冲突。

## 一站式运维脚本

克隆仓库后，常规操作统一走 `tools/warsmash.py`，无需记忆多套入口（完整用法见 [使用一站式运维脚本](../how-to/use-ops-script.md)）：

```bash
python tools/warsmash.py --help                        # 查看全部子命令
python tools/warsmash.py doctor                       # 只读环境自检
python tools/warsmash.py run --window --ini my.ini    # 启动游戏
python tools/warsmash.py build                        # 全项目编译（默认低影响）
python tools/warsmash.py check                        # 仓库门禁
python tools/warsmash.py clean --dry-run              # 只列出将删除的目录
```

子命令分组（完整清单由 `commands` 子命令给出）：

| 分组 | 子命令 |
|---|---|
| 构建 | `build`、`test`、`runtime`、`dist`、`server-dist`、`native`、`gradle-version` |
| 启动 | `run`、`viewer`、`debug`、`server` |
| 校验 | `check`、`java-format`、`openspec`、`verify` |
| 清理 | `clean` |
| 查询 | `doctor`、`env`、`status`、`version`、`commands`、`help` |

脚本只用 Python 标准库且跨平台：Windows 自动选 `gradlew.bat`，Linux/macOS 选 `./gradlew`。`run` 把 `--window`、`--nolog`、`--loadfile`、`--ini` 拼成单个 `-Pargs=` 元素传给 Gradle，口径见 [CLI 参数](../reference/cli-arguments.md)。所有会调用外部命令的子命令都支持 `--dry-run`，只打印命令行、不触发环境校验；`clean` 另有 `--level build|logs|all` 分级清理。脚本不包装任何远端同步命令，`status` 只做本地只读 `git status` 与 `git log`。

构建类子命令（`build`、`test`、`runtime`、`dist`、`server-dist`、`native`、`verify`）默认走 `--lite`，避免编译时占满本机 CPU 与内存拖慢桌面：

```bash
python tools/warsmash.py build                  # 默认 lite（4 核 / 4 GiB 上限）
python tools/warsmash.py build --lite          # 显式声明，与默认等价
python tools/warsmash.py build --full          # 不加资源限制
```

`--lite` 与 `--full` 互斥，不传默认 `--lite`。lite 在 Gradle 命令行前追加 `--max-workers 4`（并发 worker 上限）、`--priority low`（降低 Gradle daemon 及其所有子进程的操作系统调度优先级）、`--no-parallel`、`--no-daemon`（避免常驻 daemon）与 `-Dorg.gradle.jvmargs=-Xmx4096m -XX:ActiveProcessorCount=4`（覆盖 `gradle.properties` 的 `-Xmx1500m` 堆上限，并让 Gradle JVM 只识别 4 核）。`--full` 不追加任何限制选项，适合与宿主机隔离、已设 4 核 / 8 GiB 的 Debian 13 VM。`run`、`viewer`、`debug`、`server` 等启动类命令不受影响，避免把游戏进程一起降到低优先级；`--dry-run` 可直接查看拼装结果。

## 容器化构建与校验

容器入口是并列的 headless 路径：多阶段 `Dockerfile` 以 Debian 13 (trixie) 为基础镜像（`builder` 用 `debian:13`、`runtime` 用 `debian:13-slim`），叠加开源 Eclipse Temurin `25.0.5.1+2` 固定版本的 JDK / JRE（带 SHA256 校验，与 CI 的 `actions/setup-java` `distribution: temurin` 主线一致）。`builder` 阶段编译、跑测试与跑门禁，并用固定版本 GraalVM CE 25.6.5.1 产出两个服务器 native 可执行文件；`runtime` 阶段只携带这两个可执行文件，不含 JRE 与 fat jar。`Dockerfile`、`docker-compose.yml` 与 `Dockerfile.dockerignore` 集中在 `tools/docker/`，命令仍在仓库根目录执行，需 Docker Engine 与 Compose 插件（`docker build` 用 `-f` 指定 Dockerfile、构建上下文为仓库根，compose 用 `-f` 指定配置文件）；首次构建需网络访问 Maven 仓库下载 Gradle 9.3.0 distribution 与依赖，之后由 `gradle-cache` 命名卷复用。

```bash
docker build -f tools/docker/Dockerfile --target builder -t warsmash-builder .     # 编译 / 测试 / 门禁镜像
docker build -f tools/docker/Dockerfile --target runtime -t warsmash-server .     # 仅含服务器产物的运行镜像
docker compose -f tools/docker/docker-compose.yml run --rm build                  # 等价于 ./gradlew build
docker compose -f tools/docker/docker-compose.yml run --rm test                   # 等价于 ./gradlew :shared:test :server:test
docker compose -f tools/docker/docker-compose.yml run --rm check                  # 等价于 python tools/check_all.py
docker compose -f tools/docker/docker-compose.yml run --rm server                # 对局服务器，UDP 6115
docker compose -f tools/docker/docker-compose.yml run --rm lobby                 # 大厅服务器，TCP 6119
```

`tools/docker/docker-compose.yml` 的 `build` / `test` / `check` 服务把仓库根目录（`../..`，相对 compose 文件所在目录）bind mount 到 `/workspace`，把 `gradle-cache` 命名卷挂到 `/gradle-cache`（即 `GRADLE_USER_HOME`），因此改源码后无需重建镜像；Gradle 命令沿用低影响参数（`--no-daemon`、`--max-workers 2`、`--priority low`、`--no-parallel`）。顶层 `name: warsmashmodengine` 固定 compose 项目名，`build.context` 与 `dockerfile` 分别指向 `../..` 与 `tools/docker/Dockerfile`（相对 context）。`check` 服务在镜像内用 `python`（由 `python-is-python3` 提供）执行统一门禁入口，输出仍为 `[PASS]` / `[FAIL]` / `[SKIP]`。`tools/docker/Dockerfile.dockerignore` 作为该 Dockerfile 专属的 ignore 文件，排除 `.git/`、`.gradle/`、各模块 `build/`、`Logs/` 与资产类文件，门禁所需的 `CODEBUDDY.md`、`openspec/`、`.codebuddy/`、`.github/workflows/ci.yml` 与 `tools/` 仍在构建上下文内。

**服务器容器**：`server` 与 `lobby` 都基于 `runtime` 镜像的 native 可执行文件（`warsmash-game-server` / `warsmash-lobby-server`）启动，不挂载源码与 `gradle-cache` 卷，镜像内无 JRE 与 fat jar；容器内不再提供 `./gradlew server:run` 开发入口。可执行文件带 `--no-fallback` 与 `-march=compatibility`，元数据见 [运行联机服务器](../how-to/run-server.md)；若验收不达标按回退口径恢复 JRE + fat jar 镜像为默认容器产物。`server` 保持 `stdin_open` 且不分配 TTY，交互终端输入 `start` 或管道送入都能调用 `startGame()`，日志出现 `sending finishedTurn`：

```bash
printf "start\n" | docker compose -f tools/docker/docker-compose.yml run --rm -T server
```

**不提供图形客户端**：镜像内不装 Mesa / OpenGL / X11 栈，也不做 `DISPLAY` 转发；`desktop:runGame`、`desktop:runViewer`、`nativeCompile` 与 `desktop:runtime` 仍按本机命令使用。正版 War3 资产不入镜像，需要时以只读卷挂载并用正斜杠路径的临时 ini 指向：

```bash
docker compose -f tools/docker/docker-compose.yml run --rm \
  -v /path/to/war3:/opt/war3:ro \
  -v /path/to/my.ini:/opt/warsmash.ini:ro \
  server
```

ini 的 `[DataSources]` 必须包含仓库根 `resources`，路径一律正斜杠；`MaxPlayers` 等版本相关口径见 [ini 配置参考](../reference/ini-reference.md)，容器入口不改变 JDK 25 / Gradle 9.3.0 与 16 项门禁口径。服务器容器启动细节见 [运行联机服务器](../how-to/run-server.md)。

## GraalVM Native Image AOT 产物

`nativeCompile` 是并存的**第三类产物**：用 GraalVM Native Image 产出不带 JRE、不要求机器装有 JVM 的单可执行文件；`desktop:runtime`（jlink 镜像）与 `desktop:dist`（fat jar）**原样保留**作为回退，不替换、不废弃。单一权威为 `CODEBUDDY.md` 的「GraalVM Native Image AOT 产物」小节，许可复核见 [ADR 0003](../explanation/decisions/0003-graalvm-native-image.md)。

- **平台要求**：Native Image 不支持交叉编译，构建机必须与目标平台一致；Windows 需 VS C++ 工具链，Linux 需 gcc/glibc，且 `JAVA_HOME` 指向匹配 JDK 25 的 GraalVM 25.x。CI 因此为 Windows / Linux 各跑一条 native job；macOS hosted runner 长期无法获取，暂不提供 CI native job，本地仍可按对应 C 工具链自行构建。
- **构建参数**：固定 `--no-fallback`（封闭世界无法闭合时构建失败，绝不产出仍依赖 JVM 的 fallback image）、`-O3`、`-H:+AddAllCharsets`；`jars/*.jar` 显式进 native-image classpath，`resources/Icon*.png`、log4j2 配置与按平台 `.*\.(so|dll|dylib)` 纳入资源。`-H:Preserve=all` 只作首版 spike 脚手架。`-O3` 在 GraalVM Community Edition 中与 `-O2` 等价，保留该参数是因为第 16 项门禁 `check_native_image_config.py` 静态校验 `desktop/build.gradle` 含 `'-O3'`，不构成 PGO 平替。
- **元数据**：反射 / JNI / 资源 / ServiceLoader / 动态代理目标版本化登记在 `META-INF/native-image/...` 的 `reachability-metadata.json` 与资源清单；依赖线为 helper-free（不含 `gdx-svmhelper`），由 `graalvmNative.agent` 的 tracing agent 覆盖菜单 / 加载地图 / 联机 / 存档路径，与 `metadataRepository` 1.0.24 一起经 `config-merge-dir` 合并后逐项收缩 `-H:Preserve`。新增字段 / 类型可能需同步元数据，由 `check_native_image_config.py` 校验。
- **运行时边界**：`WarsmashConstants` 等从 ini 赋值的类声明 `--initialize-at-run-time`；LWJGL 原生库随可执行文件分发并在应用启动前设 `org.lwjgl.librarypath`。
- **能力边界与验收**：native 产物不具备 JVMTI / `java.lang.instrument` / attach / javaagent APM / 类重定义能力，只能重新发版；这是**产物属性**，不改写 JVM 热更规范与 H1/H2/H3/H4。用本机 1.27a 资产 + 临时 ini 验证能启动、能出 OpenGL 3.3 画面、能出声、能加载 `.w3x`，并直接实测 native 与 HotSpot 的帧时间与 20 Hz 步进稳定性，只报实测曲线与相对结论、不设数值阈值、不虚构通过结论，不达标则**回退 jlink 为默认产物**。开源工具链（GraalVM CE / Mandrel / Liberica NIK）无 PGO 与 GraalNN / ML 静态 profile 推断，CE 下 `-O3`≡`-O2`，峰值吞吐不是硬指标，优化旋钮限开源可达项（Serial GC 堆调优与 `-march=native`）。2026-12-06 helper-free 冒烟实测：可启动、创建 OpenGL 3.3 上下文且 `java.awt.Toolkit.getDefaultToolkit()` 不再报错；但存量 `mpq.compression.pkware.PKExploder` 的 `ClassCastException` 阻断菜单与地图资源加载，音频与 `.w3x` 加载未达验收，故按口径**记录回退 `desktop:runtime`（jlink）为默认产物**，待该存量问题另行处理。留痕：`remove-gdx-svmhelper` 的 `native-image-libgdx-metadata` delta 共 15 条场景，其中「Smoke test passes」与「Startup metadata failure」（其 WHEN 为未解析的反射 / JNI 目标）两条**未由本次失败分支复现**——原因是存量 `PKExploder` 的 `ClassCastException`，与本次元数据覆盖无关；这两条与数值阈值口径均留待后续独立变更复现或由人拍板，其余 13 条已有对应门禁、注入或采集输出可观察证据。

- **2026-12-09 验收复测与回退结论**：用本机 1.27a 资产、正斜杠临时 ini 与 `-window -nolog -loadfile ...OrcX02.w3x` 重建 helper-free native exe（`nativeCompile` 4m35s，带 `--no-fallback`），冒烟观测到 `LwjglGraphics: created OpenGL 3.3+ core profile`、`About to run loading file`、`Loaded` 与地形装饰物模型加载；补齐 `AbilityBuilderFile` 的 `unsafeAllocated` 与无参构造器元数据后，native 日志不再出现该反射缺口。但 HotSpot 与 native 双路径随后都在 `AbilityDataUIAbilityDataUIPart1` 的自赋值遗留缺陷上抛 `NullPointerException`（`StringKey.hashCode`），进不了对局，音频与帧时间 / 20 Hz 步进稳定性无可观察输出；且本机 GraalVM CE 25.6.5.1 的 `native-image` 实测不接受 PGO 插桩参数（`Unrecognized option`），开源工具链（GraalVM CE / Mandrel / Liberica NIK）无 PGO 与 GraalNN / ML 静态 profile 推断，CE 下 `-O3`≡`-O2`；PGO 属闭源 Oracle GraalVM GFTC 路径，不在本项目工具链候选中，须按 [ADR 0003](../explanation/decisions/0003-graalvm-native-image.md) 复核许可边界。据此按「直接实测 native 与 HotSpot 帧时间 / 20 Hz 步进稳定性、只报实测曲线与相对结论」口径验收不达标，**保留 `desktop:runtime`（jlink）为默认产物**，`desktop:dist` 一并保留；不设数值阈值、不虚构通过结论，峰值吞吐不是硬指标。

- **2026-12-09 按新口径的验收留痕**：沿用本机 1.27a 资产、正斜杠临时 ini 与 `-window -nolog -loadfile ...OrcX02.w3x` 的 HotSpot / helper-free native 双路径冒烟日志（`/tmp/jass_fix_hotspot_smoke.log`、`/tmp/jass_fix_native_smoke.log`），两条路径均观测到 `About to run loading file`、`LwjglGraphics: created OpenGL 3.3+ core profile`、`WarsmashGdxMenuScreen - Loaded` 与 `WarsmashGdxMapScreen - Loaded`；但随后双路径都在 `com.etheller.warsmash.parsers.jass.JassNative707_SetHeroLevel.call`（HotSpot 为 `JassNative707_SetHeroLevel.java:271`，native 栈不精确为 `:268`）抛 `NullPointerException`（`whichUnit is null` / `CUnit.getHeroData()`），进不了代表性对局，两份日志均无帧时间与 20 Hz 步进稳定性的可观察输出。按新口径该分支记为**失败分支**：只报上述实测留痕、不设数值阈值、不虚构通过结论、不声称音频或 `.w3x` 完整加载成功；据此**保留 `desktop:runtime`（jlink）为默认产物**，`desktop:dist` 一并保留，ADR 0003 仍为 `proposed`，是否切换默认产物属后续编排层决策。当前 `fix-jass-set-hero-level-null-unit` 活动变更正处理该双路径阻断，其修复与冒烟通过后再按本口径采集帧时间与 20 Hz 步进稳定性曲线与相对结论。按 `native-image-measured-acceptance` 的 6 个 requirement / 12 个场景逐条做「场景 → 检查或可观察输出」对照并留痕：峰值吞吐不是硬指标，数值阈值按「只报实测曲线与相对结论」口径，优化旋钮只用开源可达项（Serial GC 堆调优与 `-march=native`），未引入 Leyden AOT Cache / Oracle GraalVM / Liberica NIK 变更；每个场景均有对应命令输出或静态检查。

- **2026-12-10 按新口径的验收复测（失败分支）**：沿用本机 1.27a 资产、正斜杠临时 ini 与 `-window -nolog -loadfile ...OrcX02.w3x`，先用 `D:/soft/green/jdk/native_build.bat` 以 `--no-fallback` 重建 helper-free native exe（`BUILD SUCCESSFUL in 46s`），再跑 HotSpot（`--rerun` 强制重跑，避免 `UP-TO-DATE` 空转）与 native 双路径冒烟，日志为 `/tmp/gvm_hotspot_map2.log` 与 `/tmp/gvm_native_map.log`。两条路径均观测到 `LwjglGraphics: created OpenGL 3.3+ core profile`、`WarsmashGdxMenuScreen - Loaded`、`About to run loading file` 与 `WarsmashGdxMapScreen - Loaded`；日志时间戳给出的可观察时间线为 native `16:07:13.753` 启动 → `16:07:15.525` 菜单 Loaded → `16:07:50.167` 地图 Loaded，HotSpot `16:07:59.808` 启动 → `16:08:01.394` 菜单 Loaded → `16:08:32.747` 地图 Loaded。但双路径随后都在 `com.etheller.warsmash.parsers.jass.JassNative758_CreateUnitAtLoc.call`（`JassNative758_CreateUnitAtLoc.java:278`，`Scripts\Blizzard.j:2829` 的 `CreateUnitAtLocSaveLast` → `Trig_Intro_Setup_Actions(war3map.j:7203)`）经 `CSimulation.internalCreateUnit(CSimulation.java:295)`、`CUnitData.create(CUnitData.java:256)`、`CUnitDataGetUnitTypeInstancePart1.run(CUnitDataGetUnitTypeInstancePart1.java:262)` 抛 `StringKey.hashCode` 空指针（HotSpot 精确为 `StringKey.java:19` 的 `String.toLowerCase()` 因 `this.string` 为 null，native 栈不精确为 `StringKey.java:17`），进不了代表性对局。两份日志均无帧时间与 20 Hz 步进稳定性的可观察输出，也无音频初始化 / OpenAL 正向行，故按 `native-image-measured-acceptance` 的「Missing measurements are a failed branch」记为**失败分支**：点名上述真实文件与行号，只报实测留痕与相对结论，不设数值阈值、不虚构通过结论、不声称音频或 `.w3x` 完整加载成功。据此**保留 `desktop:runtime`（jlink）为默认产物**，`desktop:dist` 一并保留，ADR 0003 仍为 `proposed`；开源工具链（GraalVM CE / Mandrel / Liberica NIK）无 PGO 与 GraalNN / ML 静态 profile 推断，CE 下 `-O3`≡`-O2`，峰值吞吐不是硬指标，未引入 Leyden AOT Cache / Oracle GraalVM / Liberica NIK，优化旋钮仅考虑开源可达项（Serial GC 堆调优与 `-march=native`）。是否切换默认产物属后续编排层决策；`StringKey` 空值链路需另起变更处理后再按本口径复测曲线。

- **2026-12-10 双路径解阻与最终验收复测**：按「直接修复、每个缺陷单独本地提交」方式连续解除 `StringKey` / `CUnitDataGetUnitTypeInstancePart1`、`CUnitData.create:248`、`buffKeyMap`、41 个 JASS native 空单位句柄、拾取物品事件 `game` / `item` 上下文、`-` 字段解析、光环模板空 buff 类型与 `auraGroup`、`fogOfWar` 上下文、`tempQuat`、过场肖像空单位类型与空动画名集合、小地图空图标等拆分转写遗留缺陷（每个缺陷一个本地提交，**均未推送**）。最终以 `--no-fallback` 重建 helper-free native exe（3m9s），HotSpot（`--rerun`）与 native 双路径用 1.27a 资产 + 正斜杠临时 ini + `-loadfile OrcX02.w3x` 各跑满 150s 超时：`Exception in thread` 均为 0，OpenGL 3.3、`WarsmashGdxMenuScreen - Loaded`、`WarsmashGdxMapScreen - Loaded`、`# Engine requested sound environment: Default` 均在，native 侧 `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` / `unsafeAllocated` / `Class cannot be created` 全部为 0，日志末尾有 `AL lib: (EE) alc_cleanup: 1 device not closed`（OpenAL 设备初始化证据）。实测时间线：HotSpot `17:54:08.564` 启动 → `17:54:09.851` 菜单 Loaded（1.287s）→ `17:54:28.234` 地图 Loaded（19.670s）→ `17:56:34.274` 最后心跳；native `18:05:58.965` 启动 → `18:05:59.917` 菜单 Loaded（0.952s）→ `18:06:17.136` 地图 Loaded（18.171s）→ `18:08:23.179` 最后心跳。周期性 `RemoveRect` 日志心跳（秒级 JASS 输出，非帧时间 / 20 Hz 步进直接测量）：HotSpot 224 个采样、稳定间隔 993–1000 ms，native 204 个采样、稳定间隔 997–1008 ms，两者后期曲线形态接近且无明显漂移。帧时间与 20 Hz 步进稳定性**无直接观测输出**（`SHOW_FPS` 仅把 FPS 绘制到 UI，`WarsmashGdxGame` 的每 1000 帧 FPS 日志属查看器路径），故按「直接实测、只报实测曲线与相对结论、不设数值阈值、不虚构通过结论」口径只报上述实测留痕与相对结论，不声称帧时间达标；据此**保留 `desktop:runtime`（jlink）为默认产物**，`desktop:dist` 一并保留，ADR 0003 仍为 `proposed`，是否切换默认产物属后续编排层决策。2.1 的「能出声」按口径如实标注：有音频环境请求与 OpenAL 设备初始化证据，但 `CMIDISound - Not starting MIDI sound...` 与 `SetSoundPosition` 等未实现 native 日志表明实际音效播放无可观察输出，不虚构通过结论；`-H:Preserve=all` 已按 3.1 收缩为精确版本化元数据，首版 spike 接线与依赖版本线均已完成，`./gradlew build` 与 `check_encoding.py` 通过。

- **规格解锁后续项披露**：主 `openspec/specs/native-image-awt-raster-jni/spec.md:78` 与 `openspec/specs/native-image-reflection-pool-metadata/spec.md:78`、以及已完成 / 已归档 change 的「PGO 口径核对」任务中 `--pgo-instrument` / `--pgo` 历史措辞未回溯整改；其 THEN 的「只报实测曲线与相对结论、措辞继承活动 delta 与权威 AOT 小节、数值阈值列为待人拍板」口径仍成立，与本变更的新口径一致，故按项目惯例只在验收报告如实披露、不改写既有文本。本变更验收报告不设数值阈值、不虚构通过结论。

## 测试现状

`shared` / `server` 自 v0.0.3 起、`core` / `jassparser` / `fdfparser` 自本轮质量建设起，均声明 `testImplementation "org.junit.jupiter:junit-jupiter:5.10.2"`、`testRuntimeOnly "org.junit.platform:junit-platform-launcher"`、`sourceSets.test.java.srcDirs = ["test/"]` 与 `test { useJUnitPlatform() }`。`./gradlew build`、`python tools/warsmash.py test` 与 CI 的 build job 都会运行这些测试；`python tools/warsmash.py test --core` 仍可单独跑历史遗留的 `QuadtreeTest`。

测试按被测模块放在各自 `test/` 下，覆盖：`units`（`DataTable` / `Element` 字段与继承）、`datasources`（`FolderDataSource` / `CompoundDataSource` 的路径归一与优先级）、`parsers/w3x`（W3E / W3I / DOO 解析的空流默认值）、`simulation`（订单状态机、`OrderIds`、`War3MapConfig`、`CSimulation` 固定种子 20 Hz 步进）、`jassparser`（`GlobalScope`、`JassNativeManager`、`DefaultNativeFunction`、类型 token）、`fdfparser`（`FrameDefinition` / `FrameClass`），以及 `MeleeUITouchDownPart9` 等已修拆分转写缺陷的定向回归。`core/test/com/etheller/warsmash/util/SplitPartContractTest.java` 是全仓源码级契约回归：递归扫描 `core/src` 下所有机械拆分 `*Part*.java`（当前 394 个），不再用 `CRITICAL_PART_NAMES` 白名单限制覆盖范围；对每个部件的「构造函数自赋值」（`this.X = X;` 且 X 不是构造参数）继续判定该字段是否在部件 `run()` 体内或以调用方 `<instance>.<field> =` 形式被显式补偿赋值，只有两处都无才算违规，同时断言 `run()` 局部变量不遮蔽同名字段。测试还用反射断言动画部件的帧参数字段、训练队列部件与本次修复部件的构造参数个数，以及 FDF 帧膨胀、Melee UI 更新与单位状态计算部件的上下文字段存在性；这正是多次「进游戏随便一玩就报错」的根因形态。可用「临时新增一个带未补偿自赋值的 Part 类」验证真红诊断点名文件与字段，移除后恢复绿。强依赖 `Gdx.input` / OpenGL 的 UI 与渲染层不做单测，由下述自动玩一局冒烟覆盖。

`grow-unit-test-coverage` 起新增纯逻辑层回归单测：`util`（`ParseUtils` 小端无符号边界与定长数组往返、`Vector4` 链式修改与等价类、`RenderMathUtils` 数学与缓冲区工具的边界 / 端点断言、`MappedData` / `IniFile` / `SlkFile` 空流初值与键值往返）、`units/custom`（`War3ObjectDataChangeset` 空集合、字段往返与内存流序列化往返）、`com/hiveworkshop/json`（`JSONObject` 空集合默认值与序列化往返）、`com/hiveworkshop/rms/parsers/mdlx`（`MdlxExtent` / `MdlxSequence` 的内存字节数组读写往返与 MDL 输出等价类）。断言用内存字节数组与固定输入，不需要图形上下文或 X11；等价类断言暴露的 `Vector4.scl` w 分量缺陷按最小等价改写修复并单独本地提交。`assertThrows` 用 try/catch 替代，无 lambda 与匿名类，新测试文件同样纳入 H1/H2/H3/H4、2000/200 有效行与增量格式 ratchet。

`cover-zero-coverage-logic-packages` 起以「排除 ANTLR / protoc 生成源码后的零覆盖手写包」为选点继续补测：`fdfparser` 的 FDF 字段与 visitor 分派、`jassparser` 的 JASS 算术符号 / 值类型 / 表达式节点、`core` 的 w3x 预置单位与运行时对象数据、`mpq` 哈希查找与标志位、CASC 存储引用与编码键、触发执行作用域、可变单位数据容器，以及 `shared` 的大厅槽位值对象。断言沿用内存字节数组、空输入与等价类，不需要图形上下文；等价类真红均确认为测试构造错误并按契约修正，本轮未发现生产缺陷。

`converge-fdfparser-coverage` 起按「收敛单个模块」选点补测：`fdfparser` 手写源码仅 626 行、零覆盖包只有一个（225 行），其主体是 ANTLR visitor，可用 `CharStreams.fromString` → `FDFLexer` → `CommonTokenStream` → `FDFParser` → 具名 visitor 的全内存链路断言语义，不需要图形上下文、X11、资产文件或 `CSimulation`。新增 7 个测试文件覆盖三批：解析链路（`FrameDefinitionVisitor` 的字符串表、模板继承、include、匿名子结构与各 `INHERITS` 形态；`FrameDefinitionFieldVisitor` 的标量/向量/字体/文本对齐/菜单项/锚点/setpoint 字段分派）、数据模型与 visitor（`Get*FieldVisitor` 的十种字段类型等价类、`FontFlags` / `ControlStyle` / `BackdropCornerFlags` 的 `|` 分隔解析、值类型与枚举）、CLI 与错误处理（`Main` 无参分支、`TestFDFParserBuilder` 的 IO 异常包装、`MainAnon901` 的语法错误诊断）。`FdfTestSupport` 与 `InMemoryFDFParserBuilder` 把 include 路径映射到内存文本；等价类真红确认为测试构造错误（`INHERITS "Base"` 后自身字段覆盖继承值）并按契约修正，本轮未发现生产缺陷。`Main` 与 `TestFDFParserBuilder` 的成功路径需真实 FDF 文件，按内存输入口径不补。

`converge-shared-coverage` 起把「收敛单个模块」路线复用到第二个模块 `shared`：手写源码 1334 行、4 个零覆盖包 365 行且全部无图形依赖。新增测试按三批补测：纯工具与值对象（`War3ID` / `RawcodeUtils` 的四字符边界与等价类、`nio/util` 回调与默认异常监听器、各原因枚举的 `VALUES` 与 ordinal 对齐 `GamingNetworkServerToClientListenerAdapter` 空实现分派、`lobby/state` 槽位与状态转换）、协议写入器/通知器/下载器（`EmbeddedChannel` 捕获 `LobbyClientToServerEnvelope` 逐方法断言协议版本、消息类型与各字段及用户名/频道名/文本/地图名的截断等价类；具名 listener 断言 27 个事件的 fan-out 次数与参数；`@TempDir` 断言 `NetMapDownloader` 的序列号诊断、写入顺序与 CRC32C）、编解码与对局网络（`LobbyServerHandler` / `LobbyClientHandler` 的全部 payload 分派与协议版本不符时的忽略、`LobbyValueCodec` 哈希往返、帧解码与 pipeline 组装、`WarsmashClientWriter` / `WarsmashServerWriter` 与两个 parser 的订单字段、会话令牌、发送地址透传和 fan-out）。临时文件由 JUnit 5 管理、不读 `core/assets`，不打开真实 socket、不启动真实网络服务；`assertThrows` 仍用 try/catch 替代，具名 listener / recorder 各自独立文件以守 H1 一文件一主体。唯一等价类真红是 recorder 把 `char` 哈希按字符而非数值打印，属测试构造错误，按契约修正后不放宽断言；本轮未改生产 Java 源码、未发现需修复的生产缺陷。`LobbyStateImplBuilder.addSlot` 依赖 `beginLobby` 未初始化的槽位数组，属无调用点的遗留缺陷，按本轮「只新增测试源码」与内存输入口径不补、不改生产代码。
`converge-server-coverage` 起把「收敛单个模块」路线复用到第三个模块 `server`：手写源码 1104 行、行覆盖 29.26%、分支 22.42%，零覆盖包 0 个、781 行未覆盖行中约 79% 集中在 `com/etheller/warsmash/networking/uberserver` 一个包，全部源码无 Gdx / LWJGL / AWT / Swing 依赖，且已有 `LobbyEndToEndTest` 与 JUnit 5 基建。新增测试按三批补测：值对象与工具（`AcceptedGameListKey` 相等性 / `toString`、`UserStats` / `UserRanking` / `UserRank` / `UserImpl` 字段往返与变更通知次数、`PasswordAuthentication` 低代价哈希往返与非法 token、`SessionImpl` token 语义、`HostedGamePlayerData` 默认值），业务逻辑（具名内存 `GamingNetworkClientConnectionContext` / `GamingNetworkServerTracker` / `UserManager` 记录器断言握手、账号、重复登录踢 session / 错误密码 / 未知用户 / bad session、频道、建房、加入、离开、地图上传、游戏列表、聊天 / emote、槽位与开局失败分支的事件名与参数），协议与游戏（`EmbeddedChannel` 捕获 `LobbyServerToClientEnvelope` 逐方法断言协议版本、payload 类型与各字段及欢迎消息 / 频道名 / 游戏名 / 地图名 / 用户名 / 消息文本的截断等价类；`@TempDir` 断言 `HostedGame` 地图写读序列号、CRC32C 与 `sendMapData` 内容；`LoggingGamingNetworkServerTracker` 的 36 个日志行格式与客户端分派类的全方法转发）。`assertThrows` 仍用 try/catch 替代，具名记录器各自独立文件以守 H1 一文件一主体；不新开真实 TCP / UDP 端口、不启动 `LobbyServerBootstrap`、不读 `core/assets`。等价类真红除一处外均为测试构造错误（`resendLobby` 按 slot 交错发送、`closeGame` 先发槽位事件再回默认频道），按契约修正断言、不放宽；唯一生产缺陷是 `UserImpl` 构造丢弃 `userHash` 参数导致 `getHash()` 返回 null，按最小等价改写修复并单独本地提交。`HostedGame.onStartGame()` 会绑定真实 UDP 端口、`InRAMUserManager` 构造硬编码相对路径 `users.db`，按「不新增真实端口与文件副作用」口径不补，相应未覆盖行如实留在报告中。

`converge-jassparser-coverage` 起把「收敛单个模块」路线复用到第四个模块 `jassparser`：手写源码 5735 行、仅 299 行覆盖（5.21%）、11 个手写口径零覆盖包、已有 8 个 JUnit 5 测试与 `jassparser/test/` 基建，且 `jassparser/src` 无 Gdx / LWJGL / AWT 导入。新增 19 个测试文件按三批补测：值与表达式 / visitor 批（`JassType` 与零值可赋值性、各 `JassValue`、31 个值 visitor 与 9 个 cast visitor 的十种固定输入逐项分派结果、表达式节点与类型推导 / 新建类型替换 visitor）、作用域 / 定义 / 语句批（`GlobalScope` / `DefaultScope` / `ScopedScope` / `StructScope` / `LibraryScopeTree` 的全局变量与限定名解析、各定义块字段与 `define` 分派、19 个语句节点的具名记录器分派、trigger 与 variableevent 的回调次数与失败原因）、执行指令与工具批（`JassThread` 固定栈帧下的指令指针跳转、局部与全局数组边界、类型转换与栈帧恢复，以及 `InstructionAppendingJassStatementVisitor` 的语句到指令追加顺序与循环回填）。等价类真红均为测试构造错误（如字符串零值 `getValue()` 为 null、`StructJassValue` 无成员时 `setMember` 的索引、指令栈顺序与分支回填位置），逐条按被测类公开契约修正断言、不放宽；本轮未发现生产缺陷、未改生产 Java 源码。具名记录器各自独立文件以守 H1 一文件一主体，`assertThrows` 用 try/catch 替代，无 lambda 与匿名类；全部用内存 AST 装配，不需要图形上下文、X11、正版资产、真实端口或 `CSimulation`，不为 ANTLR 生成源码补测。

`cover-core-mdlx-logic-packages` 起按「排除生成源码后的零覆盖 / 低覆盖手写包 + 平台无关」判据在 `core` 内部按包选点：`core` 手写源码 82441 行、227 个包 / 3589 个 `sourcefile`、185 个零覆盖包、31 个平台无关零覆盖包，主导洼地 `parsers/jass`（10176 行）与 `viewer5/handlers/w3x/ui`（6763 行）强依赖图形上下文与 `CSimulation` 状态，按主规格「高成本模块留待后续批次」不作为单模块收敛样例。新增 10 个测试文件按三批补测：MDLX 块与描述符批（`MdlxBlockDescriptor` 的 19 个分派、`MdlxModel` 的 chunk 装配与 MDL 文本往返、各模型块 `readMdx` / `writeMdx` 字段往返与默认值、边界与非法输入等价类）、时间线与 MDL 文本流批（`Mdlx*Timeline` 的字节长度与插值分派、`MdlTokenInputStream` / `MdlTokenOutputStream` / `MdlUtils` 的 token 切分与写出文本、`com/hiveworkshop/rms/parsers/mdlx/mdl` 与 `timeline` 子包）、平台无关辅助包批（`com/hiveworkshop/json`、`mpq/compression` 与 `huffman`、`com/hiveworkshop/blizzard/casc/info` / `nio` / `storage`）。全部用内存字节数组、文本流与固定输入断言字段往返、默认值、写出字节数、边界与失败原因，不需要图形上下文、X11、正版资产、真实端口或 `CSimulation`；等价类真红逐条核对被测类公开契约后均为测试构造错误（如 `MdlxModel.load` 需至少 4 字节、时间线 `readMdx` / `readMdl` 由调用方消费块标签与块名、`MdlTokenInputStream.read()` 末尾 token 需分隔符、`Node.removeFromList()` 返回 next），按契约修正断言、不放宽；本轮未发现生产缺陷、未改生产 Java 源码。`assertThrows` 仍用 try/catch 替代，无 lambda 与匿名类，新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。

`cover-core-data-logic-packages` 起沿用「排除生成源码后的零覆盖 / 低覆盖手写包 + 平台无关」判据，在 `core` 内部续做第二批按包选点：主选 `units/manager`、`datasources`、`casc/vfs` / `trash` / `storage`、`parsers/w3x/w3i` / `objectdata` 与 `abilitybuilder/parser`，辅以 `com/hiveworkshop/json` 与 `mdlx` 剩余分支；主导洼地 `parsers/jass`（10176 行）与 `viewer5/handlers/w3x/ui`（6763 行）仍按「高成本模块留待后续批次」排除。新增 17 个测试文件（含 2 个具名记录器与 1 个内存数据源桩）按三批补测：数据模型与变更通知批（`MutableObjectDataMutableGameObject` 的字段往返、默认值、别名与九类通知回调顺序、`War3MapW3i` 版本分支与 12 个 W3I 值对象的小端流往返、对象数据容器的类型映射与 WTS 载入分派）、数据源与虚拟文件系统批（描述符前缀编辑 / 等值判定 / 创建分派与失败原因、`CompoundDataSource` 的缓存与刷新、`SubdirDataSource` 的前缀拼接、`TVFSDecoder` 的路径节点与各类失败原因、`PathNode` / `VirtualFileSystemPathResult` / 路径片段转换、`casc/trash` 值对象、`StorageContainer` / `BankStream` 的块解码与边界）、剩余平台无关洼地批（`abilitybuilder/parser` 的值对象字段、枚举契约与内存 JSON 回调分派）。全部用内存字节数组、内存文本流、具名记录器与固定输入断言字段往返、默认值、写出字节数、token / 路径结果、迭代与回调次数、边界 / 非法输入等价类和失败原因，不需要图形上下文、X11、正版资产、真实端口或 `CSimulation` 状态；等价类真红逐条核对被测类公开契约后均为测试构造错误（如 TVFS 头部偏移、容器长度与块流编码模式、`War3MapW3i` 版本字段写出字节数），按契约修正断言、不放宽；本轮未发现生产缺陷、未改生产 Java 源码。`assertThrows` 仍用 try/catch 替代，无 lambda 与匿名类，具名记录器各自独立文件以守 H1 一文件一主体；新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。

`cover-core-remaining-logic-packages` 起沿用「排除生成源码后的零覆盖 / 低覆盖手写包 + 平台无关」判据，在 `core` 内部续做第三批按包选点：主选 `com/hiveworkshop/json` 的文本流与值对象、`units/custom`、`mpq` 与 `mpq/data`、`parsers/w3x/doo` / `w3e`，辅以 `abilitybuilder/parser/template` 的枚举分派、`util` 的插值器与 `casc/storage` 的比较器；主导洼地 `parsers/jass`（10176 行）与 `viewer5/handlers/w3x/ui`（6763 行）仍按「高成本模块留待后续批次」排除。新增 15 个测试文件（含 4 个具名装配辅助类）按三批补测：文本流与 JSON 批（`JSONTokener` 的 token 序列 / 索引回退 / 转义 / 失败原因、`JSONWriter` / `JSONStringer` 的作用域 / 写出字节数 / 值转换 / `IOException` 转换、`JSONPointer` 的路径解析 / 转义 / 查询分派）、值对象与存档压缩批（`units/custom` 的 `ObjectMap` / `ChangeMap` / `Change` / `WTSFile` 与具名记录器回调次数、`mpq` 表项与 `mpq/data` 小端结构、DOO 值对象与 W3E `Corner` 的小端流往返与版本分支）、剩余平台无关洼地批（`Interpolator` 四种类型分派、`StatBuffType` 的枚举与布尔组合分派、`IndexFileEntryKeyComparator` 的正反向比较）。全部用内存字节数组、内存文本流、固定输入与具名记录器断言字段往返、默认值、写出字节数、token 序列、分派结果、迭代与回调次数、边界 / 非法输入等价类和失败原因，不需要图形上下文、X11、正版资产、真实端口或 `CSimulation` 状态；等价类真红逐条核对被测类公开契约后均为测试构造错误（如 `JSONPointer` 的 URI fragment 把 `~` 编码为 `%7E`、`/units/0` 返回数组元素对象、`War3ID.fromString` 只接受 4 字符、DOO 版本 7 不写 itemTable），按契约修正断言、不放宽；增量格式 ratchet 对 `serialVersionUID` 常量名的机械判定以删除冗余字段收敛，本轮未发现生产缺陷、未改生产 Java 源码。`assertThrows` 仍用 try/catch 替代，无 lambda 与匿名类，具名辅助类各自独立文件以守 H1 一文件一主体；新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。

`cover-desktop-audio-logic` 起把「平台无关、无设备、断言型」选点复用到此前唯一没有 JUnit 的 `desktop` 模块：`desktop/build.gradle` 按 `core/build.gradle` 同形补 `sourceSets.test.java.srcDirs`、JUnit 5.10.2 依赖与 `useJUnitPlatform()`，根 `build.gradle` 的 `allprojects` JaCoCo 配置与 `coverageMinimums`（desktop 取 `0.0`）不变；`tools/warsmash.py` 的 `COVERAGE_MODULES` 与 `test` 子命令都扩为六模块。新增 5 个测试文件（含 1 个内存装配辅助类、19 个断言型单测）覆盖 WAV PCM 头字段 / 分批读取 / data 块边界、七类非法 WAV 输入的英文失败原因、FLAC 流信息与样本内存往返，以及 magic / 首块 / 重复元数据 / 读取顺序五类失败等价类；全部用固定内存字节数组与固定样本数组，不启动窗口、OpenGL 上下文、音频设备、真实端口，也不加载正版 War3 资产。FLAC 编码尾帧样本数需不小于固定预测阶数 4、WAV 块标识偏移按实际布局取值，两处等价类真红均为测试构造错误，按被测类公开契约修正断言、不放宽；本轮未发现生产缺陷、未改生产 Java 源码。`assertThrows` 仍用 try/catch 替代，无 lambda 与匿名类，辅助类独立文件以守 H1 一文件一主体；新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。

`cover-desktop-flac-codec-logic` 起沿用「平台无关、无设备、断言型」判据，在刚接入 JUnit 的 `desktop` 模块续做第二批：`io/nayuki/flac/common` / `decode` / `encode` 三包共 26 个文件、1563 行纯 Java，无 Gdx / LWJGL / AWT / Swing 导入，是上一批之后最集中、装配成本最低的洼地；`io/nayuki/flac/app` 的 CLI / GUI 入口、Swing 编辑器与 `OpenALAudio` 需真实文件、显示或音频设备，按既有口径不补。新增 9 个测试文件（含 1 个具名内存装配辅助类、67 个断言型单测）按三批补测：帧头与元数据值对象批（`FrameInfo.writeHeader` → `readFrame` 的块大小 / 采样率 / 位深 / 声道分配 / UTF-8 变长偏移与 CRC-8 分派、`StreamInfo` 的默认值 / 34 字节载荷往返 / `checkValues` / `checkFrame` 与 `getMd5Hash` 的深度、通道与 2048 样本缓冲边界、`SeekTable` 的 18 字节载荷往返 / 顺序校验 / 解码器分派）、位流与编码批（`BitOutputStream` 的写出 / 对齐 / CRC 与低层输入交叉验证、`RiceEncoder` 的最佳分区搜索与残差逐项往返、`SearchOptions` / `SizeEstimate` / 各 `SubframeEncoder` / `FrameEncoder` 的估计与非法参数）、解码与往返批（常量 / 阶梯 / 起伏样本在不同 `SearchOptions` 下的 `FlacEncoder` → `FlacDecoder` 样本逐项一致、`seekAndReadAudioBlock` 的采样位置分派、`FrameDecoder` 的非法 padding / 保留子帧类型 / CRC-16 不符 / 位深不符 / 输出数组越界与低层输入 EOF / 非字节对齐失败等价类）。全部用固定内存字节数组与固定样本数组，不启动窗口、OpenGL 上下文、音频设备、真实端口，也不加载正版 War3 资产与真实文件；等价类真红逐条核对被测类公开契约后均为测试构造错误（如 LPC 高阶选项配短尾帧、Rice 位流未补零字节、`sizeEstimate` 属估计值而非精确字节数、非零 padding 只在立体声 side 子帧出现），按契约修正断言、不放宽；增量格式 ratchet 报出的 `else` 换行与未使用 import 按排版基线收敛，本轮未发现生产缺陷、未改生产 Java 源码。`assertThrows` 仍用 try/catch 替代，无 lambda 与匿名类，辅助类独立文件以守 H1 一文件一主体；新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。

`cover-jassparser-ast-remaining-logic` 起沿用「平台无关、无设备、断言型」判据，把 `jassparser` 手写 AST 剩余逻辑作为下一批：`jassparser/src` 236 个文件无 `com.badlogic` / `org.lwjgl` / `java.awt` / `javax.swing` 导入，排除生成源码包后仍有 1169 行 / 961 个分支未覆盖，其中前五个手写类（`InstructionAppendingJassStatementVisitor`、`GlobalScope`、`ArithmeticSigns`、`ReplaceNewExpressionVisitor`、`StructJassType`）占 801 行、405 个分支，且 `jassparser/test/` 已有 `GlobalScope` / `LiteralJassTypeToken` / 具名记录器的内存装配基建；`desktop` 剩余包需音频设备、窗口或真实文件，`shared` / `server` / `fdfparser` 剩余行需真实端口或文件副作用，`core` 主导洼地仍按「高成本模块留待后续批次」排除。新增 9 个测试文件（含 1 个具名记录器辅助类、38 个断言型单测）按三批补测：算术符号与表达式重写批（12 个符号常量 × 11 个重载的数值 / 布尔 / 比较 / 相等结果与英文失败原因、null 与句柄 / struct 相等边界、`predictType` 与短路值，`ReplaceNewExpressionVisitor` 对各类表达式与语句节点在含 / 不含 `JassNewExpression` 时的同一性保持与重建字段）、结构体方法表与作用域解析批（`StructJassType` 的默认 `allocate` / `create` / `destroy` / `deallocate` 方法、成员继承与按名查询失败原因，`GlobalScope` 的栈与行号、类型装载、`defineStruct` / 模块实现、函数指针、线程 / 触发器回调，`JassTypeExpressionVisitor` 与 `ScopedScope` / `StructScope` 的类型推导与委托）、语句指令追加与小洼地批（`JassCallStatement` / 函数引用 / 短路 / `JassIfElseIfStatement` 的指令序列与失败原因，结构体成员与方法调用的分派和私有访问 / 非法转换失败原因，以及值对象、函数包装、类型 token、算术 / 转换 visitor 的边界）。全部用内存 AST 装配、固定输入与具名记录器，不启动窗口、OpenGL 上下文、音频设备、真实端口或 `CSimulation` 对局，不加载正版 War3 资产与真实文件，也不为 ANTLR 生成源码补测；等价类真红逐条核对被测类公开契约后均为测试构造错误（如 `{this}` 须映射结构体类型、短路分支回填位置、`JassSettings.DEBUG` 下接口方法语句带调试包装、`IntegerJassValue.of` 不缓存实例、续行以字符串字面量开头违反 TAB 缩进基线），按契约修正断言、不放宽；本轮未发现生产缺陷、未改生产 Java 源码。`assertThrows` 仍用 try/catch 替代，无 lambda 与匿名类，辅助类独立文件以守 H1 一文件一主体；新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。

`cover-core-mdlx-branch-and-units-logic` 起沿用「平台无关、无设备、断言型」判据，在 `core` 内部续做第四批按包选点：排除 `parsers/jass`、`viewer5/handlers/w3x/ui`、`simulation` 等按主规格「高成本模块留待后续批次」的包后，`com/hiveworkshop/rms/parsers/mdlx`（63 文件、1803 未覆盖行 / 4370 未覆盖分支）、`com/etheller/warsmash/units`（11 文件、855 行 / 507 分支）、`com/hiveworkshop/json`（13 文件、540 行 / 439 分支）、`com/etheller/warsmash/util`（37 文件、476 行 / 282 分支）四包共 124 个纯 Java 文件、3674 行 / 5598 个分支未覆盖，无 Gdx / LWJGL / AWT / Swing 导入，且 `core/test/` 已有 `MdlxBlockDescriptor` + `BinaryWriter` / `BinaryReader` 内存往返、`MdlTokenInputStream` 内存文本流、`DataTable` / `Element`、`JSONObject` 与 `RenderMathUtils` 等装配基建；`desktop` 剩余包需音频设备、窗口或真实文件，`shared` / `server` / `fdfparser` 剩余行主要是生成源码、真实文件或端口，`jassparser` 剩余手写行上批已深挖。新增 5 个测试文件（25 个断言型单测）按三批补测：MDLX 块版本往返与 MDL token 分派批（`MdlxModel.saveMdl()` 全块文本写出与「安全块」`readMdl` 往返、800/1000 版本的 `FaceFX` / `BindPose` / `Popcorn` 分派、`MdlxLayer.writeMdl` 标志位与版本字段、`MdlxParticleEmitter2` / `MdlxGeoset` / `MdlxLayer` / `MdlxMaterial` / `MdlxRibbonEmitter` 的 800/900/1000 二进制长度、字段、tangents / skin 与写出字节数）、数据表与 JSON 批（`StandardObjectData` 各 `getStandard*` 变体用内存 `DataSource` 与固定 TXT / SYLK 载荷装配、 `WorldEditStrings` 本地化与 `WarcraftObject` 字段写入、`JSONObject` 的 put 重载 / opt-get 类型转换 / 查询 / 英文失败原因）、util 洼地批（`ImageUtils` 的 RGBA 缓冲区与 sRGB 判定、`WarsmashConstants.loadConstants` 常量与种族管理器、`FixedIntersector` 射线-三角形相交、`StringKey` / `Vector4` 边界）。全部用内存字节数组、内存文本流与固定输入，不启动窗口、OpenGL 上下文、音频设备、真实端口或 `CSimulation` 对局，不加载正版 War3 资产与真实文件；等价类真红逐条核对被测类公开契约后均为测试构造错误（如 SYLK 的 `B;Y3;X2;` 尺寸行格式、`BindPose` 每个矩阵 12 个 float、`optInt` 对字符串 `3.5` 返回 3、非有限数失败消息为 `JSON does not allow non-finite numbers.`、续行以字符串字面量开头违反 TAB 缩进基线），按契约修正断言、不放宽。已确认的机械拆分遗留缺陷如实留痕、不改生产 Java：`MdlxCamera` / `MdlxGeoset` / `MdlxLayer` / `MdlxParticleEmitter` / `MdlxParticleEmitter2` 的 `readMdl` 在解析完任一 token 后无条件 `throw new IllegalStateException("unreachable")`，`MdlxParticleEmitterPopcorn.writeMdl` 写出 `ParticleEmitter2` token 与 `MdlxModel.loadMdl` 的 `ParticleEmitterPopcorn` 分派不一致；本轮把 `writeMdl` 全块文本断言与 `readMdl` 安全块往返分开装配，不虚构通过结论。`assertThrows` 仍用 try/catch 替代，无 lambda 与匿名类；新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。

```bash
python tools/warsmash.py test --full                     # 六模块全部单测
./gradlew build                                          # 全项目编译 + 测试
./gradlew core:test --tests com.etheller.warsmash.util.QuadtreeTest
```

`shared/build.gradle` 里 `compileJava.dependsOn "generateProto"` 保证 protoc 生成源码先于编译。新增 `<module>/test/**/*.java` 会被 `java_source_files()` 纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet，因此测试类统一一文件一主体、无 lambda 与匿名类、`assertThrows` 用 try/catch 替代、TAB 缩进、固定种子与内存字节数组，不触碰渲染线程与 `Gdx.input`。

## 测试覆盖率

覆盖率由 Gradle 内置 `jacoco` 插件（`jacocoVersion = '0.8.16'`，当前最新稳定线）采集：`./gradlew build` / `check` 会为有测试的 Java 模块生成 XML 报告到 `<module>/build/reports/jacoco/test/jacocoTestReport.xml`，并执行 `jacocoTestCoverageVerification` 的按模块行覆盖率下限（core 8.8%、shared 24%、server 75%、jassparser 35%、fdfparser 75%；desktop 沿用 `coverageMinimums.get(project.name, 0.0)` 的 0.0，不新增下限）；`desktop` 自 `cover-desktop-audio-logic` 起也有测试源码，六个模块的报告任务均正常产出。`python tools/warsmash.py coverage` 汇总 6 个 XML、打印英文的逐模块与总行/分支覆盖率，并断言总行覆盖率不低于 5.2%（脚本常量 `COVERAGE_MIN`），`verify` 链也包含该命令；`--min` 只用于诊断注入，不改动版本化下限。

```bash
python tools/warsmash.py coverage               # 汇总报告并执行 ratchet 门禁
python tools/warsmash.py coverage --min 0.9     # 诊断注入：应失败并给出英文诊断
python tools/warsmash.py coverage --skip-changed-lines  # 仅当次绕过变更行门禁
```

`add-changed-line-coverage-gate` 起 `python tools/warsmash.py coverage` 在既有汇总之后追加**变更行覆盖率门禁**：以 `git merge-base origin/main HEAD` 解析基线，用 `git diff --unified=0 <基线> -- '*.java'` 取新增/修改行号，与五个 JaCoCo XML 的 `<package>/<sourcefile>/<line nr ci mi>` 按 `<module>/src/<package>/<sourcefile>` 相交，只统计被插桩的生产代码变更行，`ci>0` 记已覆盖；生成源码按 `GENERATED_COVERAGE_FILES` / `GENERATED_COVERAGE_PACKAGES` 排除，测试源码与非插桩行天然不在表中。低于 80.0%（`CHANGED_LINE_MIN`，与 Sonar way New Code / Google Level 4 changelist 对齐，数值经人拍板）时输出英文 `ERROR:` 点名文件与未覆盖行号并返回 2，`verify` 链随之停止；可覆盖变更行少于 20 条（`CHANGED_LINE_MIN_COVERABLE`，类比 Sonar fudge factor）、0 条、基线不可解析或 git 不可用时输出英文 `SKIP:` 且不阻断，报告缺失沿用既有 `ERROR: coverage report missing for:`。`--skip-changed-lines` 仅当次诊断绕过，`--dry-run` 不读 git 与 XML，`--min` 与 `--exclude-generated` 行为不变。口径复现实测：相对 `origin/main` 为 0 条可覆盖变更行 → SKIP；相对 `60d63a58` 为 19 个变更 Java 文件中 3/3 条已覆盖（100%）但低于 20 条 → SKIP；临时注入 26 条未覆盖生产变更行时 0/26 → `ERROR:` 点名 416–441 行、退出码 2，移除后恢复绿。该门禁只统计行是否被触达、不判断断言质量，也不设「整体 80%」目标；两套既有分母（5.81% 含生成源码 / 6.09% 手写源码）、`COVERAGE_MIN` 与 `coverageMinimums` 均未改，CI 现有 run 步骤冻结、不执行 `warsmash.py coverage` / `verify`，进 CI 需另起人拍板变更；门禁通过不代表整体覆盖率达标。

首次实测基线（JDK 25 + JaCoCo 0.8.16）：总行 3.57%（4061/113616）、总分支 1.78%（808/45379）、指令 3.10%、方法 3.24%、类 5.97%；分模块行覆盖率 core 2.70%、shared 5.93%、server 29.26%、jassparser 3.08%、fdfparser 1.32%。分母包含 ANTLR 生成源码（`FDFParser` / `FDFLexer`）与 protoc 输出，因而数值结构性偏低；强依赖 `Gdx.input` / OpenGL 的 UI 与渲染层不做单测，由下述自动玩一局冒烟覆盖。**下限是 ratchet 式阈值，只阻止倒退，门禁通过不代表覆盖率达标，也不把阈值提升写成质量达标结论**；覆盖率提升靠补业务单测逐步推进。报告落在各模块 `build/` 下，是构建产物、不入库；CI 的 `./gradlew build` 步骤会自动执行门禁，无需新增 CI 步骤或 `tools/checks/` 脚本，16 项检查数与 8 个评审维度不变。

`grow-unit-test-coverage` 补测后实测：总行 5.01%（5695/113616）、总分支 3.03%（1374/45379），相对首次基线 +1.44 / +1.25 个百分点、多覆盖 1634 行；分模块行覆盖率 core 4.68%（3858/82441）、core 分支 2.59%（887/34222），shared 5.93%、server 29.26%、jassparser 3.08%、fdfparser 1.32% 未变。`RenderMathUtils` 由 0/410 行提升到 358/410 行、55/90 分支、37/39 方法；`parsers/jass`、`viewer5/handlers/mdx` 等 0% 大块仍在，且分母含 ANTLR / protoc 生成源码，故百分比抬升有限。阈值经人拍板按「约为实测值九折的保守棘轮」从 core 2.5% / 总行 3.0% 抬到 core 4.2% / 总行 4.5% 并重新实测通过，其余模块阈值不动；参照 Netty 63.15%（Codecov 2025-07）、Apache Commons Lang 96.9% 行 / 93.5% 分支（官方 JaCoCo 0.8.16）、Google 自愿分档 60% / 75% / 90% 与 Fowler「覆盖率作为质量数值指标无用」的共识，Linux 内核只提供 gcov/lcov 与 KCOV 工具而不公布整体覆盖率百分比，本项目的下限只是防倒退线、不是目标值，不据此声称质量达标。

`python tools/warsmash.py coverage --exclude-generated` 增加可复现的「手写源码」诊断视图：按 JaCoCo XML 的 `<sourcefile>` 剔除 `fdfparser` 的 ANTLR 输出、`jassparser` 的 `SmashJassParser.java` / `SmashJassLexer.java` 与 `shared` 的两个 protoc 包，额外打印英文的逐模块与总行/分支数值；默认汇总、`COVERAGE_MIN` 门禁、`verify` 链与 `build.gradle` 的 JaCoCo 配置分母均不变。该视图实测排除 22376 行生成源码（其中 1044 行已覆盖）与 8974 个生成源码分支（其中 347 个已覆盖）：手写源码总行 6.09%（5555/91240）、总分支 3.22%（1171/36405），分模块行覆盖率 core 5.43%、shared 21.06%、server 29.26%、jassparser 5.21%、fdfparser 28.27%。含生成源码的同批实测为总行 5.81%（6599/113616）、总分支 3.35%（1518/45379），分模块 core 5.43%、shared 6.13%、server 29.26%、jassparser 4.35%、fdfparser 11.14%；相对上一轮 5.01% / 5.10% 行基线分别 +0.80 / +0.99 个百分点、多覆盖 1004 / 904 行。两套分母的差异来自生成源码自身约 4.67% 行 / 3.87% 分支覆盖，不是质量变化；`parsers/jass`、`viewer5/handlers/mdx` 等 0% 大块仍在。阈值经人拍板按实测约九折从 core 4.2% / 总行 4.5% 抬到 core 4.9% / 总行 5.2%，其余模块阈值不动，重新实测与 `./gradlew core:jacocoTestCoverageVerification --rerun` 均通过；门禁通过只说明未倒退，不把阈值提升写成覆盖率达标。

`converge-fdfparser-coverage` 收敛 `fdfparser` 后实测：含生成源码总行 6.81%（7742/113616）、总分支 3.75%（1703/45379）；手写源码总行 6.57%（5995/91240）、总分支 3.41%（1241/36405），相对上一轮 5.81% / 6.09% 行基线分别 +1.00 / +0.48 个百分点、多覆盖 1143 / 440 行。`fdfparser` 含生成源码行 83.07%（1320/1589）、分支 72.55%（185/255），手写源码行 98.56%（617/626）、分支 97.22%（70/72），即手写口径从 28.27% 提升到 98.56%；剩余 9 行需真实 FDF 文件的 CLI 成功路径，按内存输入契约不补。两套分母的差异来自 ANTLR 生成源码自身的行覆盖，不是质量变化；本轮只新增 `fdfparser/test/` 测试源码，不在 `<module>/src/<package>/<sourcefile>` 映射内，因此 `changed-line-coverage-gate` 的分母与 `SKIP` 结论不变。按模块下限 `coverageMinimums` 的 `fdfparser` 经人拍板按实测约九折从 1.0% 抬到 75%（该门禁分母是含生成源码的 1589 行），其余四个模块阈值不动，`./gradlew fdfparser:jacocoTestCoverageVerification --rerun` 与 `python tools/warsmash.py coverage` 重新实测通过；`COVERAGE_MIN` 与变更行门禁常量未改。门禁通过只说明未倒退，不把单模块收敛写成整体覆盖率达标；CI 现有 run 步骤冻结、不执行 `warsmash.py coverage` / `verify`，该门禁与既有 `COVERAGE_MIN` 同属本地 ops 链。

`converge-shared-coverage` 收敛 `shared` 后实测：含生成源码总行 10.78%（12247/113616）、总分支 6.53%（2961/45379）；手写源码总行 7.47%（6812/91240）、总分支 4.13%（1505/36405），相对上一轮 6.81% / 6.57% 行基线分别 +3.97 / +0.90 个百分点、多覆盖 4505 / 817 行。`shared` 含生成源码行 26.99%（5830/21603）、分支 19.80%（1651/8337），手写源码行 82.31%（1098/1334）、分支 84.70%（310/366），即手写口径从 21.06% 提升到 82.31%。151 个 protoc 生成文件（约 20269 行）计入按模块 `jacocoTestCoverageVerification` 的分母，因此手写口径的大幅抬升在含生成源码口径下只表现为 6.13% → 26.99%；两套分母的差异不是质量变化。剩余 236 行集中在 `WarsmashServer` 与其机械拆分匿名类（需真实 UDP 端口）、`OrderedGameDatagramHandler` 的异常路径与 `LobbyStateImplBuilder.addSlot`（需改写生产代码），按「不打开真实 socket」「只新增测试源码」口径不补，不预设 80% 之类数值目标。本轮只新增 `shared/test/` 测试源码，不在 `<module>/src/<package>/<sourcefile>` 的 JaCoCo 映射内，因此 `changed-line-coverage-gate` 的分母与 `SKIP` 结论不变。按模块下限 `coverageMinimums` 的 `shared` 经人拍板按实测约九折从 5.5% 抬到 24%（该门禁分母是含生成源码的 21603 行），其余四个模块阈值不动，`./gradlew shared:jacocoTestCoverageVerification --rerun` 与 `python tools/warsmash.py coverage` 重新实测通过；`COVERAGE_MIN` 与变更行门禁常量未改。门禁通过只说明未倒退，不把单模块收敛写成整体覆盖率达标；CI 现有 run 步骤冻结、不执行 `warsmash.py coverage` / `verify`，该门禁与既有 `COVERAGE_MIN` 同属本地 ops 链。
`converge-server-coverage` 收敛 `server` 后实测：含生成源码总行 11.32%（12864/113617）、总分支 6.94%（3149/45379）；手写源码总行 8.14%（7429/91241）、总分支 4.65%（1693/36405），相对上一轮 10.78% / 7.47% 行基线分别 +0.54 / +0.67 个百分点、两套口径总行均多覆盖 617 行。`server` 行 85.07%（940/1105）、分支 79.39%（262/330），即手写口径从 29.26% 提升到 85.07%、分支从 22.42% 提升到 79.39%；`server` 无 protoc / ANTLR 生成源码，两套口径下该模块数值与按模块 `jacocoTestCoverageVerification` 的 1105 行分母一致，两套总行分母（113617 / 91241）的差异来自其它模块的生成源码，不是本模块的质量变化。剩余未覆盖行集中在 `InRAMUserManager` 的 `users.db` 文件副作用、`GamingNetworkServerMain` 与 `HostedGame.onStartGame()` 的真实端口路径和异常 catch 分支，按内存输入与「不打开真实 socket」口径不补，不预设 80% 之类数值目标。本轮除缺陷修复外只新增 `server/test/` 测试源码，不在 `<module>/src/<package>/<sourcefile>` 的 JaCoCo 映射内，因此 `changed-line-coverage-gate` 的分母与 `SKIP` 结论不变。按模块下限 `coverageMinimums` 的 `server` 经人拍板按实测约九折从 25% 抬到 75%（该门禁分母是 1105 行手写源码，不受生成源码稀释），其余四个模块阈值不动，`./gradlew server:jacocoTestCoverageVerification --rerun` 与 `python tools/warsmash.py coverage` 重新实测通过；`COVERAGE_MIN` 与变更行门禁常量未改。门禁通过只说明未倒退，不把单模块收敛写成整体覆盖率达标；CI 现有 run 步骤冻结、不执行 `warsmash.py coverage` / `verify`，该门禁与既有 `COVERAGE_MIN` 同属本地 ops 链。

`converge-jassparser-coverage` 收敛 `jassparser` 后实测：含生成源码总行 13.43%（15258/113617）、总分支 7.83%（3555/45379）；手写源码总行 10.77%（9823/91241）、总分支 5.77%（2099/36405），相对上一轮 11.32% / 8.14% 行基线分别 +2.11 / +2.63 个百分点、两套口径总行均多覆盖 2394 行，总分支均多覆盖 406 个。`jassparser` 含生成源码行 39.15%（2693/6879）、分支 20.31%（454/2235），手写源码行 46.96%（2693/5735）、分支 32.08%（454/1415），即手写口径从 5.21% / 3.39% 提升到 46.96% / 32.08%；两套分母的差异不是质量变化。按模块 `jacocoTestCoverageVerification` 的 6879 行分母含 `SmashJassParser.java` / `SmashJassLexer.java`（1144 行），手写诊断分母 5735 行仍含 `com/etheller/interpreter` 的 1812 行 ANTLR 生成源码（`JassParser.java` 1700 行等），两者都稀释抬升；本轮不改 `GENERATED_COVERAGE_FILES` 与排除清单，如实留痕、不预设 80% 之类数值目标。本轮只新增 `jassparser/test/` 测试源码与按模块下限常量，不在 `<module>/src/<package>/<sourcefile>` 的 JaCoCo 映射内，因此 `changed-line-coverage-gate` 的分母与 `SKIP` 结论不变。按模块下限 `coverageMinimums` 的 `jassparser` 经人拍板按实测约九折从 2.5% 抬到 35%（该门禁分母是含生成源码的 6879 行），其余四个模块阈值不动，`./gradlew jassparser:jacocoTestCoverageVerification --rerun` 与 `python tools/warsmash.py coverage` 重新实测通过；`COVERAGE_MIN` 与变更行门禁常量未改。门禁通过只说明未倒退，不把单模块收敛写成整体覆盖率达标；CI 现有 run 步骤冻结、不执行 `warsmash.py coverage` / `verify`，该门禁与既有 `COVERAGE_MIN` 同属本地 ops 链，16 项检查数与 8 个评审维度不变。

`cover-core-mdlx-logic-packages` 在 `core` 内部按包选点后两套口径同时实测：含生成源码总行 15.13%（17187/113617）、总分支 8.98%（4073/45379）；手写源码总行 12.88%（11752/91241）、总分支 7.19%（2617/36405），相对上一轮 13.43% / 10.77% 行基线分别 +1.70 / +2.11 个百分点、两套口径总行均多覆盖 1929 行，总分支均多覆盖 518 个。`core` 在两套口径下行 7.77%（6404/82441）、分支 4.44%（1521/34222），相对基线 5.43% / 2.93% 分别 +2.34 / +1.51 个百分点；`core` 无 `GENERATED_COVERAGE_FILES` / `GENERATED_COVERAGE_PACKAGES` 排除项，两套口径下分母同为 82441 行 / 34222 分支，两套总行分母（113617 / 91241）与总分支分母（45379 / 36405）的差异来自其它模块的生成源码，不是本模块的质量变化。按包实测：`com/hiveworkshop/rms/parsers/mdlx` 1170/2973 行、230/4600 分支，`mdl/timeline` 121/128 行、32/36 分支，`com/hiveworkshop/json` 682/1363 行、374/922 分支，`mpq/compression` 63/187 行、31/112 分支，`casc/info` 50/50 行、14/14 分支；需真实端口、资产或 `Gdx` / OpenGL / `CSimulation` 状态的包不补测，不预设 80% 之类数值目标。本轮只新增 `core/test/` 测试源码与经人拍板的按模块下限常量，不在 `<module>/src/<package>/<sourcefile>` 的 JaCoCo 映射内，因此 `changed-line-coverage-gate` 的分母与 `SKIP` 结论不变。按模块下限 `coverageMinimums` 的 `core` 经人拍板按实测约九折从 4.9% 抬到 7.0%（该门禁分母是 82441 行），其余四个模块阈值不动，`./gradlew core:jacocoTestCoverageVerification --rerun` 与 `python tools/warsmash.py coverage` 重新实测通过；`COVERAGE_MIN` 与变更行门禁常量未改。门禁通过只说明未倒退，不把按包补测写成整体覆盖率达标；CI 现有 run 步骤冻结、不执行 `warsmash.py coverage` / `verify`，该门禁与既有 `COVERAGE_MIN` 同属本地 ops 链，16 项检查数与 8 个评审维度不变。

`cover-core-data-logic-packages` 第二批按包补测后两套口径同时实测：含生成源码总行 16.63%（18893/113617）、总分支 9.94%（4511/45379）；手写源码总行 14.75%（13458/91241）、总分支 8.39%（3055/36405），相对上一轮 15.13% / 12.88% 行基线分别 +1.50 / +1.87 个百分点、两套口径总行均多覆盖 1706 行，总分支均多覆盖 438 个（8.98% → 9.94% / 7.19% → 8.39%）。`core` 在两套口径下行 9.84%（8110/82441）、分支 5.72%（1959/34222），相对基线 7.77% / 4.44% 分别 +2.07 / +1.28 个百分点，多覆盖 1706 行 / 438 个分支；按包实测 `parsers/w3x/w3i` 由 27/388 行、1/96 分支抬升到 385/388 行、82/96 分支，`casc/vfs` 由 30/436 行、0/164 分支抬升到 237/436 行、45/164 分支，`units/manager` 由 109/670 行、33/458 分支抬升到 394/670 行、201/458 分支，`datasources` 由 60/429 行、26/188 分支抬升到 202/429 行、89/188 分支，`abilitybuilder/parser` 由 7/432 行、1/12 分支抬升到 158/432 行、8/12 分支。`core` 无 `GENERATED_COVERAGE_FILES` / `GENERATED_COVERAGE_PACKAGES` 排除项，两套口径下分母同为 82441 行 / 34222 分支，两套总行分母（113617 / 91241）与总分支分母（45379 / 36405）的差异来自其它模块的生成源码，不是本模块的质量变化；需 `Gdx` / OpenGL / `CSimulation` 状态、真实端口或正版资产的包按内存输入口径不补，不预设 80% 之类数值目标。本轮只新增 `core/test/` 测试源码与经人拍板的按模块下限常量，不在 `<module>/src/<package>/<sourcefile>` 的 JaCoCo 映射内，因此 `changed-line-coverage-gate` 的分母与 `SKIP` 结论不变。按模块下限 `coverageMinimums` 的 `core` 经人拍板按实测约九折从 7.0% 抬到 8.8%（该门禁分母是 82441 行），其余四个模块阈值不动，`./gradlew core:jacocoTestCoverageVerification --rerun` 与 `python tools/warsmash.py coverage` 重新实测通过；`COVERAGE_MIN` 与变更行门禁常量未改。门禁通过只说明未倒退，不把按包补测写成整体覆盖率达标；CI 现有 run 步骤冻结、不执行 `warsmash.py coverage` / `verify`，该门禁与既有 `COVERAGE_MIN` 同属本地 ops 链，16 项检查数与 8 个评审维度不变。

`cover-core-remaining-logic-packages` 第三批按包补测后两套口径同时实测：含生成源码总行 17.13%（19458/113617）、总分支 10.47%（4751/45379）；手写源码总行 15.37%（14023/91241）、总分支 9.05%（3295/36405），相对上一轮 16.63% / 14.75% 行基线分别 +0.50 / +0.62 个百分点、两套口径总行均多覆盖 565 行，总分支均多覆盖 240 个（9.94% → 10.47% / 8.39% → 9.05%）。逐模块含生成源码行：core 10.52%、shared 26.99%（5830/21603）、server 85.07%（940/1105）、jassparser 39.15%（2693/6879）、fdfparser 83.07%（1320/1589）；手写源码行：core 10.52%、shared 82.31%（1098/1334）、server 85.07%、jassparser 46.96%（2693/5735）、fdfparser 98.56%（617/626）。`core` 在两套口径下行 10.52%（8675/82441）、分支 6.43%（2199/34222），相对基线 9.84% / 5.72% 分别 +0.68 / +0.71 个百分点，多覆盖 565 行 / 240 个分支；按包实测 `com/hiveworkshop/json` 由 682/1363 行、374/922 分支抬升到 823/1363 行、483/922 分支，`parsers/w3x/doo` 由 14/161 行、1/36 分支抬升到 122/161 行、19/36 分支，`w3e` 由 22/135 行、1/36 分支抬升到 92/135 行、12/36 分支，`mpq/data` 由零覆盖抬升到 74/77 行，`util` 由 835/1345 行、248/554 分支抬升到 869/1345 行、272/554 分支；`mdlx`、`casc/trash` / `storage` / `vfs`、`objectdata`、`unitsdoo` 与 `abilitybuilder/parser` 主包数值未变，需装配成本高的剩余块、真实端口或 `Gdx` / OpenGL / `CSimulation` 状态的包按内存输入口径不补，不预设 80% 之类数值目标。`core` 无 `GENERATED_COVERAGE_FILES` / `GENERATED_COVERAGE_PACKAGES` 排除项，两套口径下分母同为 82441 行 / 34222 分支，两套总行分母（113617 / 91241）与总分支分母（45379 / 36405）的差异来自其它模块的生成源码，不是本模块的质量变化。本轮只新增 `core/test/` 测试源码与中文文档，不在 `<module>/src/<package>/<sourcefile>` 的 JaCoCo 映射内，因此 `changed-line-coverage-gate` 的分母仍为 0/0、`SKIP` 结论不变；`COVERAGE_MIN` 与变更行门禁常量未改。按模块下限 `coverageMinimums` 的 `core` 现为 8.8%（该门禁分母是 82441 行），曾报出按实测约九折抬升到 9.5% 的建议值请人拍板，本轮**经人拍板保持 8.8%**、不改写版本化下限，也不把门禁通过写成整体覆盖率达标。CI 现有 run 步骤冻结、不执行 `warsmash.py coverage` / `verify`，该门禁与既有 `COVERAGE_MIN` 同属本地 ops 链，16 项检查数与 8 个评审维度不变。

`cover-desktop-audio-logic` 给此前唯一无测试的 `desktop` 接入 JUnit 后六模块两套口径同时实测：含生成源码逐模块行 `core` 10.52%（8675/82441）、`shared` 26.99%（5830/21603）、`server` 85.07%（940/1105）、`jassparser` 39.15%（2693/6879）、`fdfparser` 83.07%（1320/1589）、`desktop` 19.33%（956/4946），总行 17.22%（20414/118563）、总分支 11.07%（5282/47711）；手写源码总行 15.57%（14979/96187）、总分支 9.88%（3826/38737），`desktop` 无生成源码排除项、两套口径同为 956/4946 行、531/2332 分支。相对上一轮 17.13% / 15.37% 行基线分别 +0.09 / +0.20 个百分点、两套口径总行均多覆盖 956 行，总分支均多覆盖 531 个（10.47% → 11.07% / 9.05% → 9.88%）；两套总行分母由 113617 / 91241 增至 118563 / 96187、总分支分母由 45379 / 36405 增至 47711 / 38737，均因新增 desktop 的 4946 行 / 2332 个分支，五模块既有数值未变。由于 `desktop` 覆盖率 19.33% 高于既有总覆盖率，总行百分比是小幅上升而非下降，这仍是新模块纳入与分母变化，不代表存量模块质量变化；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 desktop 仍取 0.0，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。本轮只新增 `desktop/test/`、测试接线、`tools/warsmash.py` 模块清单与中文文档，未改生产 Java、CI 步骤、AOT 元数据与依赖版本线；是否给 `desktop` 设新的正数行覆盖率下限**待人拍板**，门禁通过只说明未倒退，不把本批补测写成整体覆盖率达标。

`cover-desktop-flac-codec-logic` 续做 `desktop` 第二批后六模块两套口径同时实测：含生成源码逐模块行 `core` 10.52%（8675/82441）、`shared` 26.99%（5830/21603）、`server` 85.07%（940/1105）、`jassparser` 39.15%（2693/6879）、`fdfparser` 83.07%（1320/1589）、`desktop` 26.36%（1304/4946），总行 17.51%（20762/118563）、总分支 11.66%（5561/47711）；手写源码总行 15.93%（15327/96187）、总分支 10.60%（4105/38737），`desktop` 无生成源码排除项、两套口径同为 1304/4946 行、810/2332 分支。相对上一轮 17.22% / 15.57% 行基线分别 +0.29 / +0.36 个百分点、两套口径总行均多覆盖 348 行，总分支均多覆盖 279 个（11.07% → 11.66% / 9.88% → 10.60%）；按包实测 `io/nayuki/flac/common` 由 204/350 行、95/262 分支抬升到 320/350 行、216/262 分支，`decode` 由 301/513 行、171/356 分支抬升到 386/513 行、222/356 分支，`encode` 由 396/700 行、226/484 分支抬升到 543/700 行、333/484 分支。两套总行分母（118563 / 96187）与总分支分母（47711 / 38737）保持六模块不变，五模块既有数值未变，变化只来自新增测试覆盖的行与分支；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 desktop 仍取 0.0，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。本轮只新增 `desktop/test/` 测试源码与中文文档，未改生产 Java、构建接线、CI 步骤、AOT 元数据与依赖版本线；是否给 `desktop` 设新的正数行覆盖率下限仍**待人拍板**，门禁通过只说明未倒退，不把本批补测写成整体覆盖率达标。

`cover-jassparser-ast-remaining-logic` 续做 `jassparser` 手写 AST 剩余逻辑后六模块两套口径同时实测：含生成源码逐模块行 `core` 10.52%（8675/82441）、`shared` 26.99%（5830/21603）、`server` 85.07%（940/1105）、`jassparser` 50.66%（3485/6879）、`fdfparser` 83.07%（1320/1589）、`desktop` 26.36%（1304/4946），总行 18.18%（21554/118563）、总分支 12.26%（5850/47711）；手写源码总行 16.76%（16119/96187）、总分支 11.34%（4394/38737），`jassparser` 手写源码行 60.77%（3485/5735）、分支 52.51%（743/1415），含生成源码口径分支 33.24%（743/2235）。相对上一轮 17.51% / 15.93% 行基线分别 +0.67 / +0.83 个百分点、两套口径总行均多覆盖 792 行，总分支均多覆盖 289 个（11.66% → 12.26% / 10.60% → 11.34%）；按类实测 `ArithmeticSigns` 由 55/199 行、10/95 分支抬升到 192/199 行、94/95 分支，`ReplaceNewExpressionVisitor` 由 48/188 行、25/98 分支抬升到 188/188 行、98/98 分支，`InstructionAppendingJassStatementVisitor` 由 201/457 行、50/148 分支抬升到 358/457 行、77/148 分支，`GlobalScope` 由 206/372 行、33/116 分支抬升到 319/372 行、83/116 分支，`StructJassType` 由 116/211 行、45/100 分支抬升到 165/211 行、73/100 分支。两套总行分母（118563 / 96187）与总分支分母（47711 / 38737）保持六模块不变，五模块既有数值未变，变化只来自新增测试覆盖的行与分支；按模块门禁分母 6879 行含 `SmashJassParser.java` / `SmashJassLexer.java` 的 1144 行、手写诊断分母 5735 行仍含 `com/etheller/interpreter` 的 1812 行 ANTLR 生成源码，两套分母都不改排除清单，如实留痕、不预设 80% 之类数值目标。`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 `jassparser` 仍取 35%，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`；是否按实测抬升 `jassparser` 按模块下限仍**待人拍板**，门禁通过只说明未倒退，不把本批补测写成整体覆盖率达标。

`cover-core-mdlx-branch-and-units-logic` 续做 `core` 第四批后六模块两套口径同时实测：含生成源码逐模块行 `core` 12.11%（9985/82441）、`shared` 26.99%（5830/21603）、`server` 85.07%（940/1105）、`jassparser` 50.66%（3485/6879）、`fdfparser` 83.07%（1320/1589）、`desktop` 26.36%（1304/4946），总行 19.28%（22864/118563）、总分支 13.56%（6471/47711）；手写源码总行 18.12%（17429/96187）、总分支 12.95%（5015/38737），`core` 在两套口径下行 12.11%（9985/82441）、分支 8.24%（2820/34222），相对上一轮 10.52% / 6.43% 分别 +1.59 / +1.81 个百分点。相对上一轮 18.18% / 16.76% 行基线分别 +1.10 / +1.36 个百分点、两套口径总行均多覆盖 1310 行，总分支均多覆盖 621 个（12.26% → 13.56% / 11.34% → 12.95%）；按类实测 `MdlxParticleEmitter2` 由 25/355 行、0/2286 分支抬升到 146/355 行、16/2286 分支，`MdlxGeoset` 由 20/350 行、0/466 分支抬升到 167/350 行、49/466 分支，`JSONObject` 由 297/676 行、196/524 分支抬升到 375/676 行、241/524 分支，`StandardObjectData` 由零覆盖抬升到 88/216 行，`DataTable` 由 39/231 行、15/164 分支抬升到 161/231 行、79/164 分支。两套总行分母（118563 / 96187）与总分支分母（47711 / 38737）保持六模块不变，五模块既有数值未变，变化只来自新增测试覆盖的行与分支；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 `core` 仍取 8.8%，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。是否按实测抬升 `core` 按模块下限仍**待人拍板**，门禁通过只说明未倒退，不把本批补测写成整体覆盖率达标。

## 自动玩一局自测

Java 侧 `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/AutoPlayGameTest.java` 用 `MiscDataStubFactory` 与 `SimulationRenderControllerStub` 构造最小 `CSimulation`，复现「默认人工操作正常玩一局」的订单下发（`smart` 目标订单）与 20 Hz 步进：断言初始状态、`getGameTurnTick()` 单调递增、同 seed 两次运行结果一致，随 `./gradlew build` 自动执行、无需 X11。

Python 侧 `python tools/warsmash.py play` 负责真实启动、驱动、等待、日志/截图断言与报告：`--mode native|hotspot` 复用 `run-native` / `runGame` 的启动链，Linux 下用 `xdotool` 按默认序列框选 5 个农民并右键金矿、`scrot` 截图落 `--out`，断言日志中 `Exception in thread` / `JassException` / `NullPointerException` 为 0 且有 `WarsmashGdxMapScreen - Loaded`，输出 `OK:` / `ERROR:` 与 0/2 退出码；无 X11 自动化工具时跳过输入注入并给英文 WARN，不伪装通过。该子命令不挂进 `test` 任务、不改 CI 步骤。

```bash
python tools/warsmash.py play --mode native --ini <ini 路径> \
  --loadfile <地图路径> --display :0 --out /tmp/autoplay --wait 60 --steps 30
```

人工验收前建议按上述命令与 `python tools/warsmash.py verify`、`python tools/warsmash.py openspec` 跑完整套，再核对截图中的城镇大厅、5 个农民、金矿与 HUD 人口/资源变化。

## 日志

启动与运行日志统一经由 log4j2，配置在 `shared/resources/log4j2.xml`（ConsoleAppender + RollingFileAppender）。`DesktopLauncher` 不再用 `System.setOut/setErr` 重定向标准流。

- 默认启动：控制台输出，同时写入工作目录下的 `Logs/warsmash.log`（按大小滚动）
- `-nolog`：切换到 `log4j2-console.xml`，只输出到控制台，不创建日志文件
- 可用 JVM 参数 `-Dwarsmash.log.level=<级别>` 调整根级别、`-Dwarsmash.log.dir=<目录>` 调整日志目录

```bash
./gradlew desktop:runGame -Pargs="-window -nolog"
```

## 构建前提

- JDK 25（`JAVA_HOME` 指向该版本）
- Gradle 9.3.0 wrapper（随仓库提供，无需单独安装 Gradle）
- 根目录 `jars/`（BLP 图像插件、Gson、DDS ImageIO 插件 `dds-1.0.0.jar` 等本地依赖）
- 网络可访问 Maven 仓库（首次构建需下载依赖）
- 仅 `nativeCompile` 另需：匹配 JDK 25 的 GraalVM 25.x 与本机 C 工具链（见上文「GraalVM Native Image AOT 产物」）

## 生成代码

`fdfparser` 与 `jassparser` 的 ANTLR 生成代码在各自 `build/generated-src`。修改 `antlr-src/*.g4` 后 Gradle 自动重新生成；不要直接编辑生成目录。Gradle 9 下由 `compileJava.dependsOn generateGrammarSource` 显式保证生成先于编译。详见 [ANTLR 工作流](antlr-workflow.md)。

`shared/proto/` 的 `.proto` 由 `com.google.protobuf` 插件（`protobuf-gradle-plugin` 0.10.1）调用固定版本 `protoc`（与 `protobufVersion` 一致）生成 Java 源码到 `shared/build/generated/sources/proto/main/java`。生成源码带生成器头、不入库，按仓库约定排除在 `check_java_hotswap_shape.py` / `check_java_size.py` 之外；`.proto` 定义由 `check_proto.py` 的基线与 `check_protocol.py` 的文档表格校验，见 [网络消息协议](../reference/network-protocol.md)。

## 资产路径与日志断言

可替换纹理、阴影与模型路径统一由 `core/src/com/etheller/warsmash/viewer5/TexturePathResolver.java` 解析：候选顺序为原路径优先、DDS 仅当数据源确认存在，分隔符同时尝试 `\` 与 `/`；大小写由具体数据源负责（CASC 内部统一小写，MPQ 哈希大小写不敏感）。1.22–1.28 的 1.27a 资产走 BLP/MPQ，1.32.10 走 DDS/CASC，两条线共用"数据源里存在才用"的判据，不拼 `_diffuse.dds` / `_normal.dds` / `_orm.dds` 一类不存在的 HD 派生名。

可选资源缺失时由 `ModelViewer.reportMissingResource()` 按路径去重给出一条英文 WARN（`Optional resource not found: <path>`），不再逐条打 `Attempting to load non-existant file:` 的 ERROR；必需资源的失败行为不变。验收时用 1.27a 资产加载 `LostTemple.w3x` 并断言日志里没有 `Attempting to load non-existant file: ReplaceableTextures\LordaeronTree\LordaeronSnowTree_*.dds`、`Attempting to load non-existant file: _.mdx`，同时核对地形/树木/阴影仍渲染；HotSpot 用 `desktop:runGame`，native 产物用 `python tools/warsmash.py run-native`（见 [使用一站式运维脚本](../how-to/use-ops-script.md)）。

## JASS native 注册验收

`common.j` / `Blizzard.j` / `war3map.j` 声明的 native 由 `JassNativeManager` 统一装配：环境通过 `createNative` 注册实现，`registerNativeCode` 在环境未提供实现时记录名字并改用 `DefaultNativeFunction`（返回声明类型零值），`checkUnregisteredNatives()` 在 `loadCommon` / `loadConfig` / `loadJUI` 三处调用点按名称排序打印一次有界英文诊断 `Declared natives without implementation: ...`。因此 1.27a 加载 `LostTemple.w3x` 的日志里不应再出现逐次 `Call to native function that was declared but had no native implementation: CreateTimer / CreateGroup`，诊断只在环境装配结束时出现一次。`CommonEnvironment` 的 `CreateTimer` / `CreateGroup` 实现仍分别返回 `CTimerJass` / `UnitGroup` 句柄，计时器事件由 `CSimulation` 的 20 Hz 固定步进驱动；验收时同一 seed 重复两次冒烟，断言日志一致。

## Melee 初始化诊断

`fix-melee-map-initialization` 的诊断落在 `jassparser` 的 `InitializationDiagnostics`：按路径 / 函数名 / 对象类别去重输出有界英文 INFO，不改变加载行为。挂钩点为 `GlobalScope.createThread(String, ...)`（函数名与声明状态）、`War3Map.getResourceAsStream()` / `has()`（实际命中的 `.j` 路径与大小写）与 `War3Map.readUnits()` / `readDoodads()`（预置单位、预置物、地形装饰物总数）。

诊断命令（1.27a 资产 + 临时 ini，路径用正斜杠；`--loadfile` 的 token 不接受括号等 shell 元字符，可先把地图复制成无括号路径）：

```bash
python tools/warsmash.py native                 # 改过 Java 后需重建 native 二进制
python tools/warsmash.py run-native --window --nolog \
  --loadfile /tmp/LostTemple.w3x --ini /path/to/warsmash-linux.ini
./gradlew desktop:runGame -Pargs="-window -nolog -loadfile /tmp/LostTemple.w3x -ini /path/to/warsmash.ini"
```

日志断言（每类只出现一次，按去重键）：`JASS script path resolved: <path>` 与 `JASS script path not found: <path>` 用于核对 `WarsmashConstants.JASS_FILE_LIST` 三个脚本在 MPQ 上的命中与基名回退；`Initialization thread <name> declared=<true|false>` 用于核对 `config` / `abilities_main` / `main` / `PreloadFiles` 的装配；`Map <kind> count: <n>` 用于核对 `war3mapUnits.doo` / `war3map.doo` 是否真的被读取。截图验收在 X11 下用 `scrot -o /tmp/melee-diag.png`，对照 `melee-map-initialization` 的场景核对城镇大厅、5 个农民、金矿、HUD 人口与资源数字以及 3D 场景黑色区域；同一 seed 重复两次冒烟应得到一致的计数与诊断。

Debian 13 VM 上的 HotSpot 路径若用 GraalVM CE 作 JVM，会因 `libjawt.so` 不带 `SUNWprivate_1.1` 版本符号而报 `NoClassDefFoundError: org.lwjgl.Sys`；这是 VM 的 JDK 限制，native 二进制用 `native-run-lib` 的 stub 不受影响。双路径冒烟的 HotSpot 一侧需在 libjawt 匹配的 JDK 上进行，不据此虚构通过结论。

**melee 初始化验收**：`fix-melee-map-initialization` 的结论是 `CommonEnvironmentInitPart3` 末行把机械拆分错配名的 `JassNative760_RemoveDestructable`（实际为 `CreateUnit` 实现）赋给了自身字段，导致 `CommonEnvironment` 用 null 注册 `CreateUnit`，`JassNativeManager` 回退到 `DefaultNativeFunction` 的零值，melee 脚本创建起始单位、金矿与城镇大厅全部失效。修复后验收断言：日志中不再出现 `JassException: Exception on Line -1` 与 `Unable to spawn jass thread`（可选入口 `abilities_main` 缺失改由 `Optional initialization thread not declared: abilities_main` 一次有界 WARN 报告，`main` 线程仍排队），不再出现重复的 `IllegalArgumentException: input == null!` 堆栈（可选资源缺失由 `ModelViewer.reportMissingResource()` 去重并跳过 null 流），且 `Declared natives without implementation in this environment` 的差集不再含 `CreateUnit`；截图核对城镇大厅、5 个农民、金矿、HUD 人口与资源数字以及 3D 场景黑色区域，逐条对照 `melee-map-initialization` 的场景。同一 seed 重复两次冒烟应得到一致的计数与诊断。2026-12-13 双路径实测留痕：native 侧 `/tmp/melee-fix-native.log` / `/tmp/melee-fix-native.png` 与 HotSpot 侧 `/tmp/melee-fix-hotspot.log` 的三类初始化 ERROR 均为 0、`NoSuchMethodError` / `NoSuchFieldError` 均为 0；native 截图出现城镇大厅、5 个农民、金矿与完整雪地场景，HUD 人口由 `0/12` 变为 `5/12`。Debian 13 VM 的 HotSpot 一侧受 GraalVM CE 的 `libjawt.so` 限制，改由本机 Windows + KonaJDK 25 补齐。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建发布版镜像](../how-to/build-release.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [架构总览](../explanation/architecture.md)
