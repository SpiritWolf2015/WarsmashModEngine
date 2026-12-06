# Proposal

## Why

用户已拍板「去 JRE 分发」是硬需求，并明确接受放弃 JVM 热更与 APM、承担三平台 native 构建与 reachability metadata 的持续维护成本。现有两条产物线都带 JRE：`desktop:runtime` 用 `org.beryx.runtime` 2.0.1 走 jlink 精简 JRE（`desktop/build/image`），`desktop:dist` 出 fat jar；二者都要求玩家机器上有可运行的 JVM。GraalVM Native Image 的封闭世界 AOT 可把应用与裁剪 JDK 运行时静态链接成单个可执行文件，配合 JDK 25 已 GA 的 GraalVM 25.x、Native Build Tools 1.1.x、LWJGL 3.3.3+ 的官方 native-image 兼容与 `gdx-svmhelper` 1.12.1，技术路径已成立。可行性分析同时指出必须正面处理的代价：反射/资源/JNI/ServiceLoader 元数据（`jars/blp-iio-plugin.jar` 的 ImageIO SPI、约 628 处 Gson 类型注册、XStream 用户持久化）、`LwjglNativesLoader.load()` 的原生库加载方式、`WarsmashConstants` 的运行时 ini 赋值与构建期初始化冲突、三平台无交叉编译的 CI 成本，以及 H1/H2/H3/H4 的「热更依据」在 AOT 下退役。本变更把该路径固化为可实施、可验证、可回退的第三类产物线。

## What Changes

- **第三类产物**：以 `org.graalvm.buildtools.native` 1.1.x 增加 `nativeCompile`，产出不带 JRE 的可执行文件；**保留** `desktop:runtime`（jlink）与 `desktop:dist`（fat jar）作为回退路径，不替换、不废弃
- **依赖取当前最新稳定线**：GraalVM 25.x 最新稳定版、Native Build Tools 1.1.x 最新 Final、LWJGL 显式覆盖到 3.3.3+ 的最新 3.3.x（LibGDX 1.12.1 默认版本偏早）、`io.github.berstanio:gdx-svmhelper` 1.12.1 系列；在 `build.gradle` 登记版本常量、许可证与复核结论，并在构建中实测兼容矩阵
- **构建参数**：`--no-fallback`（禁止悄悄产出仍依赖 JVM 的 fallback image）、`-O3`、`-H:+AddAllCharsets`；`-H:Preserve=all` 仅作为首版 spike 脚手架，验收后逐项收缩为精确 `reachability-metadata.json`
- **元数据与资源**：用 tracing agent 覆盖菜单 / 加载地图 / 联机 / 存档路径并合并 config；版本化 `META-INF/native-image/...` 配置，至少覆盖 `BLPReaderSpi` / `BLPWriterSpi` 的 `META-INF/services`、Gson 注册类型、JNI 与动态代理、`resources/Icon*.png` 与 log4j2 配置、按平台包含 `.*\.(so|dll|dylib)`；`jars/*.jar`（flatDir 本地 jar）显式进 native-image classpath
- **运行形态改造**：`WarsmashConstants` 等从 `warsmash.ini` 运行时赋值的类声明 `--initialize-at-run-time`，避免构建期常量折叠使 `[Emulator]` 配置失效；`SharedLibraryLoader` 路径改为随可执行文件分发原生库并设 `org.lwjgl.librarypath`；`server` 的 XStream 用户持久化迁移到 Gson/Protobuf，消除 `CannotResolveClassException` 类风险；ANTLR 4.7 元数据条目逐条核对或升级
- **热更规范口径**：H1/H2/H3/H4 与 2000/200 有效行红线**继续严格遵守**（对 AOT 静态分析反而有利），但把 `java-hotswap-shape` 主规格 Purpose 与 `CODEBUDDY.md`、ADR 0002 修订段中「依据 Arthas retransform」的表述改为「确定性与 AOT 静态分析友好形态」，并显式记录 JVMTI / `java.lang.instrument` / attach / javaagent APM / 类重定义能力已放弃
- **门禁与 CI**：新增第 16 项 `tools/checks/check_native_image_config.py`，复用 `check_git_boundary.py` / `check_subagent_workflow.py` 的已验证形态（规范文本与引用、构建接线、元数据与资源清单、依赖版本线、CI 三平台 job、编码基线 + 内嵌真红/真绿自测）；CI 新增 Windows / Linux / macOS（或先 Win+Linux）native 构建 job，`conventions` 增加显式步骤，`verify-windows` 经 `check_all.py` 自动覆盖
- **验收与回退**：`--no-fallback` 强制构建期暴露问题；用本机 1.27a 资产 + 临时 ini 验证能启动、能出 OpenGL 3.3 画面、能出声、能加载 `.w3x`；`--pgo-instrument` / `--pgo` 对比 native 与 HotSpot 的帧时间与 20 Hz 步进稳定性，不达标则回退 jlink 产物
- **BREAKING（流程与运维层面）**：native 产物不再支持 JVM 热更、Arthas、attach 诊断与 javaagent APM；发布必须为每个目标平台单独构建；新增字段/类型可能需要同步元数据

## Capabilities

### New Capabilities

- `native-image-distribution`: 不带 JRE 的 AOT 可执行文件构建、可达性元数据与资源配置、运行时初始化与原生库分发、三平台 CI 与配置一致性机械门禁、验收与回退口径。

### Modified Capabilities

- `build-toolchain`: ADDED 一条「Native image artifact」requirement，声明第三类产物与既有 jlink/fat jar 并存；保留现有 7 条 requirement 与全部场景。
- `java-hotswap-shape`: ADDED 一条「Hot-swap motivation retired under AOT」requirement，声明 H1/H2/H3/H4 继续强制但依据改为确定性与 AOT 友好；保留现有 6 条 requirement 与全部场景。

> 不新增 `repository-checks` 的 delta：`subagent-workflow` 尚有一个针对该 capability「Local repository check suite」的活动 MODIFIED delta，同时改同一 requirement 会在归档同步时冲突。第 16 项门禁的行为契约写入 `native-image-distribution`，`repository-checks` 覆盖清单由后续独立变更同步。

## Impact

- 构建：`desktop/build.gradle`、根 `build.gradle` 版本常量；新增 native-image 配置目录；不改 Java 语法基线、不改六个模块 `sourceCompatibility = JavaVersion.VERSION_25`
- 门禁：`check_all.py` 自动发现新脚本，检查数由 15 增至 16；不扩 `check_encoding.py` 白名单，由新门禁自校验新增配置编码基线
- 规范：`CODEBUDDY.md` 新增小节与既有「Java 源码与架构原则」「注意事项」表述、`openspec/config.yaml` context/rules、`docs/development/{build-and-test,contributing,code-style}.md`、ADR 0002 修订段或新增 ADR；`docs/` 中文文档受 `check_doc_links.py` 约束
- CI：`.github/workflows/ci.yml` 新增 native 构建 job 与 `conventions` 显式步骤；`build`（Temurin 25）与 `verify-windows`（Python 3.12）保持；固定 Python 3.12 与 `@fission-ai/openspec@2.3.0` 不变
- 源码：为适配 AOT 需改动 `WarsmashConstants` 初始化策略、`SharedLibraryLoader` 加载路径、`InRAMUserManager` 持久化实现；**不改** `CSimulation`、技能、行为、战斗、投射物、寻路与 JASS 触发器的语义、数值与控制流
- **模拟逻辑与锁步确定性**：不触及 20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与 `Gdx.app.postRunnable()` 分布；但无 JIT 的峰值吞吐下降可能吃掉 50 ms 帧预算，必须实测帧时间曲线与步进稳定性，不达标即回退
- **War3 资产版本**：不影响，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）；`[DataSources]` 外部资产经自建 `DataSource` 读取，不受封闭世界假设约束
- **依赖与版权**：新增 Gradle 插件与若干依赖，需按 ADR 复核 GraalVM CE（GPLv2 + CPE）/ Oracle GraalVM（GFTC）与 AGPL-3.0 组合、以及静态链接 SubstrateVM 运行时的分发边界；`NOTICE`/许可登记同步；不改动任何转写文件版权头，不复制参考项目代码
