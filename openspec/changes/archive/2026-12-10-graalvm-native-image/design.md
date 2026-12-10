# Design

## Context

见 proposal.md 的 Why。补充现状约束与可行性分析结论：

- 现有产物线：`desktop:runtime`（`org.beryx.runtime` 2.0.1 → `desktop/build/image`，jlink 精简 JRE）与 `desktop:dist`（fat jar `warsmash-dist.jar`）；`desktop/build.gradle` 的 `application.mainClass` 为 `com.etheller.warsmash.desktop.DesktopLauncher`，`runGame` 的 `workingDir = ../core/assets`。
- `DesktopLauncher.java:62-65` 用 `Files.FileType.Internal` 加载 `resources/Icon*.png`；`DesktopLauncher.java:121-129` 的 `loadExtensions()` 先 `LwjglNativesLoader.load()` 再绑定 `ANGLEInstancedArrays` / `DynamicShadowExtension` / `WireframeExtension` 与 `GL33` 常量；`desktop/src/com/badlogic/gdx/backends/lwjgl/LwjglCanvas.java:45` 等用 `SharedLibraryLoader`。
- `WarsmashConstants` 有大量非 final static 字段由 `loadConstants(ini)` 运行时写入（`MAX_PLAYERS`、`GAME_VERSION`、`RACE_MANAGER` 等）；`CascDataSource.java:172` 与 `MpqDataSource.java:102` 读 `java.io.tmpdir`；`War3ObjectDataChangeset.java:39` 的静态块只构建常量集合。
- `jars/blp-iio-plugin.jar` 通过 `META-INF/services/javax.imageio.spi.ImageReaderSpi` / `ImageWriterSpi` 注册 `BLPReaderSpi` / `BLPWriterSpi`；`core/src/com/etheller/warsmash/viewer5/handlers/blp/BlpTexture.java:30` 等调用 `ImageIO.read`。`AbilityBuilderGsonBuilder*.java` 约 628 处 `register*`。`server/src/com/etheller/warsmash/networking/uberserver/users/InRAMUserManager.java:17,62` 用 `new XStream()` 持久化用户。根 `build.gradle` 以 `api files(fileTree(dir:'../jars', ...))` 引入本地 jar。
- `check_all.py` 现有 15 项门禁；CI 三 job：`conventions`（Ubuntu + Python 3.12）、`build`（Temurin 25）、`verify-windows`（Windows + Python 3.12），`actions/checkout` 均 `fetch-depth: 0`。
- 主规格：`build-toolchain` 7 条 requirement、`java-hotswap-shape` 6 条（含刚归档的 `java25-syntax-baseline` 新增两条）；`subagent-workflow` 仍有一个针对 `repository-checks`「Local repository check suite」的活动 MODIFIED delta 未归档。
- 公开资料结论：GraalVM for JDK 25 与 JDK 25 同步 GA，25.x 月度稳定线；Native Build Tools 1.1.x 与 Gradle 9.3 兼容；LWJGL 3.3.3+ 官方支持 Native Image；LibGDX 内部反射改由 tracing agent 与 reachability metadata repository 覆盖（`gdx-svmhelper` 2.0.1 的 AnnotationFeature 依赖 GraalVM 22.3.1 已移除的内部 API，已由后续 `remove-gdx-svmhelper` 变更移除）；Native Image 不支持 JVMTI / `java.lang.instrument` / attach / 动态类加载 / 交叉编译，反射、JNI、资源、ServiceLoader、动态代理需构建期元数据。

## Goals / Non-Goals

**Goals:**

- 产出不带 JRE、可回退的第三类可执行产物，并让构建接线、元数据、运行形态改造、CI 与机械门禁同口径且可验证。
- 在 native 产物放弃热更与 APM 的前提下，**冻结**现有 JVM 热更规范、H1 一文件一主体、H1/H2/H3/H4、2000/200 有效行红线与全部 15 项 CI 检查，不改写其依据表述、不放宽也不收紧任何硬红线。
- 用实测（启动冒烟 + 直接实测帧时间 / 20 Hz 步进稳定性对比）决定 native 产物能否成为默认，失败则留在 jlink。

**Non-Goals:**

- 不移除 `desktop:runtime`、`desktop:dist`，不改六个模块 `sourceCompatibility = JavaVersion.VERSION_25` 与 Java 25 可热更语法子集。
- **不改** `openspec/specs/java-hotswap-shape/spec.md` 的 Purpose 与任何 requirement/场景、不改 `CODEBUDDY.md` 的「Java 源码与架构原则」与「注意事项」既有表述、不改 ADR 0002 修订段、不改 `check_java_hotswap_shape.py` / `check_java_size.py` / `check_java_format.py` 等既有 15 项门禁脚本与 CI 检查步骤；不新增该 capability 的 delta spec。
- 不新增 `repository-checks` delta（避免与 `subagent-workflow` 活动 MODIFIED 同 requirement 冲突），不改 `check_encoding.py` 白名单、不新增 `sourceSets.test`。
- 不改 `CSimulation`、技能、行为、战斗、投射物、寻路与 JASS 触发器的语义、数值与控制流；不改 20 Hz 固定步长与渲染线程状态所有权。
- 不把 MPQ / CASC / Folder 资产、地图或任何游戏派生文件打进镜像；不扩大 War3 资产版本范围；不引入预览版 GraalVM 特性。
- 不改动 Git 操作边界与 Subagent 工作流单一权威口径；不复制参考项目代码。

## Decisions

**D1 AOT 作为第三类产物，渐进接入而非替换。** 保留 jlink 与 fat jar，`nativeCompile` 独立成线，验收不达标即回退。依据：可行性分析指出 XStream / ImageIO SPI / Gson 元数据与三平台构建成本，一次性替换风险过高；用户要求的是"去 JRE 分发"能力而非"删除 JRE 产物"。备选：直接替换 `desktop:runtime`（无回退路径）、只做 spike 不落仓库产物（不满足硬需求）。

**D2 依赖取当前最新稳定线，并记录理由 / 许可 / roadmap 依据。** GraalVM 25.x 最新稳定版、Native Build Tools 1.1.x 最新 Final、LWJGL 显式覆盖到 3.3.3+ 的最新 3.3.x、`reachabilityMetadataVersion` 1.0.24；选型前查 release metadata 并在 `./gradlew nativeCompile` 实测兼容矩阵。**理由**：JDK 25 class file 69 需要 GraalVM 25.x；LibGDX 1.12.1 默认 LWJGL 偏早，3.3.3 才有 `ThreadLocalUtil` 的 native-image 修复；LibGDX / LWJGL / AWT 内部反射由 `graalvmNative.agent` 四路径采集、`metadataRepository` 与版本化 `META-INF/native-image/...` 配置共同覆盖，不依赖第三方 Feature。**许可**：GraalVM CE GPLv2 + Classpath Exception / Oracle GraalVM GFTC，元数据仓库为构建期版本源、不引入运行时代码依赖，LWJGL 按各自许可登记；与 AGPL-3.0 项目静态链接 SubstrateVM 运行时分发前须按 ADR 复核并写进 NOTICE。**roadmap 依据**：现有 `docs/development/roadmap.md` 无 AOT 条目，本变更依据是用户拍板的去 JRE 硬需求（proposal Why），tasks 中补写 roadmap 条目。备选：沿用社区示例的 GraalVM 22.3.1 / NBT 0.9.x / 默认 LWJGL 或 `gdx-svmhelper` 1.12.1 / 2.0.1（不满足 JDK 25 或 GraalVM 25 内部 API 兼容，且违反最新稳定线偏好，已否决）。**实测结论（2026-12-06，GraalVM CE 25.6.5.1 + VS 2022 cl 19.44）**：2.0.1 的 `AnnotationFeature.beforeAnalysis` 仍调用 `FeatureImpl$FeatureAccessImpl.findAnnotatedClasses`，在 GraalVM 25 上抛 `NoSuchMethodError`；临时移除该依赖可成功产出 84.06 MiB 的 `warsmash.exe`（无 JRE 启动到 `DesktopLauncher.main`），但启动期因 AWT JNI 元数据缺失报 `NoSuchMethodError: java.awt.Toolkit.getDefaultToolkit()`。因此本变更依赖线不含 `gdx-svmhelper`，其反射覆盖由后续 `remove-gdx-svmhelper` 变更以 tracing agent + `metadataRepository` 1.0.24 + 版本化配置承责；该变更同步本四件套文本属规格解锁，须人拍板后重走规格门。

**D3 元数据以 tracing agent 采集、版本化配置为准，`-H:Preserve` 只作脚手架。** 首版 spike 可用 `-H:Preserve=all --no-fallback` 先跑通；验收后必须收缩为 `META-INF/native-image/...` 的 `reachability-metadata.json` 与 resources / JNI / proxy 清单，覆盖 `BLPReaderSpi` / `BLPWriterSpi`、`META-INF/services`、Gson 注册类型、`resources/Icon*.png` 与 log4j2 配置、按平台 `.*\.(so|dll|dylib)`，并把 `jars/*.jar` 显式纳入 native-image classpath。依据：元数据仓库只覆盖库自身内部用法，业务类型与自定义 SPI 必须自己声明；`--no-fallback` 让缺失在构建期暴露。备选：长期依赖 `-H:Preserve=all`（镜像膨胀且不可审计）、纯手写配置（628 处 Gson 注册易漏）。

**D4 静态初始化与原生库加载是两类不同的运行时边界。** `WarsmashConstants` 等从 ini / `java.io.tmpdir` 取值的类声明 `--initialize-at-run-time`，避免构建期常量折叠让 `[Emulator]` 配置失效；纯字面量静态集合可构建期初始化。LWJGL 原生库改为随可执行文件分发并在 `LwjglApplication` 初始化前设 `org.lwjgl.librarypath`（或 `SHARED_LIBRARY_EXTRACT_PATH`），`GL.createCapabilities()` 仍走纯 JNI 的 `dlsym`/`GetProcAddress`，须在上下文 current 的渲染线程调用。依据：`desktop` 的 `SharedLibraryLoader` 在 Native Image 下不稳；`DataSource` 读取外部 MPQ/CASC/Folder 资产不受封闭世界约束，是有利面。备选：继续从 jar 解压 natives（未验证）、把 ini 值改成编译期常量（破坏资产版本可配置性）。

**D5 XStream 持久化迁移到 Gson/Protobuf，其余源码改动最小化。** `InRAMUserManager` 的 `new XStream()` / `toXML` 换成已有 Gson 或 `shared/proto` 的生成类型；ANTLR 4.7 元数据条目逐条核对或升级；其余 Java 源码**不改语义**，只做初始化与加载路径适配。依据：XStream 靠运行时反射遍历字段 + 动态代理 + Unsafe，未注册类型只在 native 构建暴露 `CannotResolveClassException`/`ForbiddenClassException`；Netty 4.2 / Protobuf 4.36 / Log4j2 2.26 在元数据仓库覆盖较全，网络协议层不是主要障碍。备选：给 XStream 全量枚举类型（维护成本随字段增长）、不改（验收期必然暴露）。

**D6 源码规范与 CI 检查冻结，热更能力缺失只作为产物属性记录。** 用户明确要求本项目 Java 源码仍严格符合 JVM 热更规范、一个 `.java` 只允许声明一个语法主体，**现有项目规范与 CI 检查不变**。因此：不改 `java-hotswap-shape` 主规格 Purpose 与 6 条 requirement、不改 `CODEBUDDY.md` 既有小节、不改 ADR 0002 修订段、不改 `check_java_hotswap_shape.py` 的 H1/H2/H3/H4 判据与 15 项门禁配置；不新增该 capability 的 delta spec。仅在**新增**的 `CODEBUDDY.md` AOT 小节、docs 与运维说明中如实标注「native 产物不具备 JVMTI / `java.lang.instrument` / attach / javaagent APM / 类重定义能力」，并说明这是 AOT 产物属性而非源码规范退役——HotSpot 产物线（jlink / fat jar）仍按既有规范可热更。依据：用户约束高于可行性分析中"动机退役"的建议；且 H1–H4 消除 lambda / 嵌套类 / switch / record / sealed 恰好降低 AOT 静态分析不确定性，无需改规范即可获益。备选：改写主规格 Purpose 或门禁语义（违反用户约束，已否决）、把 native 产物能力缺失写成规范退役（口径失真，已否决）。

**D7 第 16 项门禁复用 `check_git_boundary.py` / `check_subagent_workflow.py` 的已验证形态。** `check_native_image_config.py` 暴露 `run(root) -> (errors, notes)`，校验权威文本与引用、`nativeCompile` 接线与 `--no-fallback`、依赖版本线、元数据与资源清单、CI 三平台 job 与显式步骤、新增配置编码基线，并**额外校验既有 15 项门禁脚本、`java-hotswap-shape` 主规格与 H1/H2/H3/H4 依据表述未被改动**（D6 的冻结约束机械兜底）；诊断与 notes 英文含文件路径；内嵌每维度真红/真绿自测；`check_all.py` 自动发现，检查数 15→16。依据：与本项目已有两层配置一致性门禁同源，静态检查不依赖目标平台，双平台结果一致。备选：扩 `check_encoding.py` 白名单、CI 内另写检查逻辑（破坏统一入口）。

**D8 CI 按目标平台分别构建，验收以实测为准。** native-image 不支持交叉编译，Windows 需 VS C++ 工具链、Linux 需 gcc/glibc；每个目标平台一条 job。直接实测 native 与 HotSpot 的帧时间与 20 Hz 步进稳定性，只报实测曲线与相对结论、不设数值阈值；用本机 1.27a 资产 + 临时 ini 做启动 / OpenGL 3.3 / 音频 / 加载地图冒烟。依据：可行性分析明确指出无一手帧率基准，通用微服务吞吐曲线不能外推；`--no-fallback` 保证构建期暴露问题；开源工具链（GraalVM CE / Mandrel / Liberica NIK）无 PGO 与 GraalNN / ML 静态 profile 推断，CE 下 `-O3`≡`-O2`，峰值吞吐不是硬指标，优化旋钮限 Serial GC 堆调优与 `-march=native`。备选：只在一个平台出包（不满足三平台承担）、跳过性能对比直接设默认（可能吃掉 50 ms 帧预算）、改用闭源 Oracle GraalVM 取得 PGO（用户否决）。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | 构建接线、元数据配置、运行形态适配、门禁、规范文本各司其职，互不重叠 |
| OCP | 是 | 元数据与资源以配置清单登记；`check_all.py` 自动发现机制无需修改；新增平台只加 job |
| LSP | 否 | 不引入类型层次或可替换实现 |
| DIP | 是 | 门禁依赖 `run(root)` 抽象与文件内容，不假设具体 GraalVM 安装或平台 |
| ISP | 是 | 新脚本只暴露 `run(root)`；native 产物只暴露既有命令行参数契约 |
| LoD | 是 | 只与仓库内构建文件、元数据清单、CI 配置与规范文本交互 |
| CARP | 是 | 以组合方式复用既有 `desktop:dist` 打包、门禁形态与文档口径，不继承、不复制参考项目实现 |

以上原则**不放宽、不改写** Java 热更结构门禁（H1 一文件一主体与 H1/H2/H3/H4）、源码规模门禁、Java 格式门禁、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头；这些门禁脚本与 CI 检查步骤在本变更中一律冻结。

**确定性 / UI 线程说明**：本变更不改模拟语义与 20 Hz 固定步长，随机数仍用 `simulation.getSeededRandom()`；AOT 只改变编译与优化方式，不改变状态推进与帧序。无 JIT 的峰值吞吐下降是**性能风险**而非确定性风险，由 D8 的直接实测帧时间 / 20 Hz 步进稳定性验收兜底，不达标即回退。OpenGL 上下文创建、能力解析与所有游戏状态访问仍只在渲染线程进行，网络线程仍经 `Gdx.app.postRunnable()` 回交。

## Risks / Trade-offs

- [native 产物上 JVM 热更 / Arthas / javaagent APM / attach 诊断不可用] → 用户已接受；仅在新增的 AOT 权威小节、docs 与运维说明中作为**产物属性**标注并改为"重新发版"，不改 `CODEBUDDY.md` 既有表述、ADR 0002 修订段与 `java-hotswap-shape` 主规格 Purpose；HotSpot 产物线仍按既有热更规范运行
- [无 JIT 的峰值吞吐下降吃掉 50 ms 帧预算] → 直接实测帧时间 / 20 Hz 步进稳定性曲线与相对结论，只报实测、不设数值阈值、不虚构通过结论，不达标保留 jlink 为默认；峰值吞吐不是硬指标，开源工具链无 PGO 与 GraalNN / ML 静态 profile 推断，CE 下 `-O3`≡`-O2`，优化旋钮限 Serial GC 堆调优与 `-march=native`
- [628 处 Gson 注册类型、自定义 ImageIO SPI、JNI / 动态代理元数据漏配] → tracing agent 多路径采集 + 合并 config，第 16 项门禁校验清单，`--no-fallback` 构建期暴露，逐项收缩 `-H:Preserve`
- [`WarsmashConstants` 被构建期常量折叠导致 ini 失效] → `--initialize-at-run-time` 明确指定，冒烟测试用不同 `[Emulator]` 值验证
- [LWJGL 原生库加载路径在 native image 下不稳] → 随包分发 + `org.lwjgl.librarypath`，锁 3.3.3+，按平台 `IncludeResources`
- [XStream 运行期 `CannotResolveClassException`] → 迁到 Gson/Protobuf，或全量显式注册
- [三平台 native 构建成本与 CI 复杂度] → 每平台一条 job，复用统一检查入口；`conventions` 不装 JDK/Gradle 的现状不变
- [与 `subagent-workflow` 活动 delta 的 `repository-checks` 冲突] → 本变更不写该 capability 的 delta，门禁契约放在 `native-image-distribution`；`repository-checks` 覆盖清单由后续独立变更同步
- [AGPL-3.0 与 GraalVM CE / GFTC 静态链接分发的许可边界] → 按 ADR 复核并写进 NOTICE；未复核前不把 native 产物作为对外默认发布物
- [ANTLR 4.7 元数据条目与所选 GraalVM 版本不对齐] → 逐条核对 `graalvm-reachability-metadata` 的 index，必要时升级或 `-H:Preserve` 兜底

## Migration Plan

无数据或 API 迁移；存档格式仅 `InRAMUserManager` 的 XML→Gson/Protobuf 需要一次性读取兼容或显式迁移说明。上线顺序：规范文本与 ADR / roadmap → 构建接线与依赖版本线（先 spike）→ 元数据与运行形态适配 → 第 16 项门禁与真红验证 → CI 三平台 job → 冒烟与直接实测验收 → 决定是否设为默认产物。回滚只需停用 native job、移除 `nativeCompile` 接线与元数据配置，`desktop:runtime` / `desktop:dist` 始终可用，15→16 项门禁之外的检查不受影响；本变更不执行任何远端同步动作。
