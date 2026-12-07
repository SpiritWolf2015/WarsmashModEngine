# Design

## Context

见 proposal.md 的 Why。补充现状事实与实测依据：

- 根 `build.gradle` 第 31–36 行登记 GraalVM AOT 版本线：`graalVmVersion = '25.6.5.1'`、`nativeBuildToolsVersion = '1.1.20'`、`reachabilityMetadataVersion = '1.0.24'`、`lwjglVersion = '3.3.6'`、`svmHelperVersion = '2.0.1'`；第 86–89 行是「`gdx-svmhelper` 自动注册 LibGDX 内部反射；排除其内置的 GraalVM 22.3.1 svm，避免与 25.x 冲突」注释、`implementation("io.github.berstanio:gdx-svmhelper:$svmHelperVersion")` 与 `exclude group: 'org.graalvm.nativeimage', module: 'svm'`。
- `desktop/build.gradle` 已接 `org.graalvm.buildtools.native` 1.1.20 与 `graalvmNative { ... }`，含 `metadataRepository { version = rootProject.ext.reachabilityMetadataVersion }`、`metadataCopy`、`configurationFileDirectories`、`nativeImageClasspath`、`--no-fallback`、`-O3`、`-H:+AddAllCharsets`、`-H:IncludeResources`、`--initialize-at-run-time`、`fallback = false`、`toolchainDetection = true`。版本化配置目录为 `desktop/src/main/resources/META-INF/native-image/warsmash`，已含 `reachability-metadata.json`、`reflect-config.json`、`resource-config.json`、`jni-config.json`、`proxy-config.json`、`native-image.properties` 与 `README.md`。
- `tools/checks/check_native_image_config.py` 是 `check_all.py` 自动发现的第 16 项门禁：`VERSION_MARKERS` 5 条（含 `svmHelperVersion = '2.0.1'`）、`METADATA_MARKERS` 13 条、`GATE_DIMENSIONS` 8 维、`FROZEN_CHECKS` 15 项、`FROZEN_MARKERS` 7 条；内嵌真红/真绿自测中「version lines」维度削弱的是 `VERSION_MARKERS[0]`、「authority text」维度削弱 `AUTHORITY_MARKERS[0][1]`、「build wiring」维度削弱 `'--no-fallback'`、「metadata manifests」维度削弱 `BLPReaderSpi`；`inspected` 项数按各常量长度动态统计；`_frozen_diff_errors` 相对 `origin/main` 校验 15 项既有门禁与 `java-hotswap-shape` 主规格 / ADR 0002 未改。当前三套标记尚无 AWT / LibGDX / LWJGL / 覆盖路径 / helper-free 权威文本条目，因此本变更需在内容就位后原子扩展它们（见 D5）。
- 实测（本机 GraalVM CE 25.6.5.1 + VS 2022 BuildTools cl 19.44）：`gdx-svmhelper` 1.12.1 与 2.0.1 的 `AnnotationFeature.beforeAnalysis` 都调用已移除的 `FeatureImpl$FeatureAccessImpl.findAnnotatedClasses(java.lang.Class)`，`nativeCompile` BUILD FAILED；临时移除该依赖后成功产出 84.06 MiB 的 `warsmash.exe`（11,314 types / 1,036 reflection types / 152 resources），无 JRE 即可到 `DesktopLauncher.main`，随后 AWT JNI 元数据缺失报 `NoSuchMethodError: java.awt.Toolkit.getDefaultToolkit()`，构建输出建议 tracing agent 采集 AWT 元数据。
- `graalvm-native-image` 仍是活动 in-progress（`openspec list` 显示 7/13），持有 `specs/native-image-distribution/spec.md`（ADDED 整个 capability，8 条 requirement）与 `specs/build-toolchain/spec.md`（ADDED 一条 requirement）两份活动 delta；主规格 `openspec/specs/` 尚无 `native-image-distribution`。`subagent-workflow` 已 complete 但仍有未归档的 `repository-checks` MODIFIED delta，历史上同 capability 的 delta 冲突已两次被特意规避。
- **事实说明：`--no-fallback` 在 GraalVM 25 已废弃且无效果。** 它只是本仓库冻结的既有构建参数（`BUILD_MARKERS` 与 `native-image.properties` 均校验其存在，不改 `CODEBUDDY.md:133` 与该门禁标记），不能用来解释封闭世界缺失为何暴露。真正的暴露机制是**封闭世界 AOT + `fallback = false`（拒绝 JVM 依赖的 fallback image）+ 版本化 `META-INF/native-image/...` 元数据 + 第 16 项门禁静态校验 + 启动冒烟**：静态层面由门禁点名缺失标记，运行层面由 `--initialize-at-run-time` 与冒烟暴露未解析的反射/JNI 目标。因此四件套中所有「`--no-fallback` 保证暴露缺失」的表述一律改为上述机制，`--no-fallback` 仅作为冻结参数保留（见 D3、D8、Risks / Trade-offs 与 Migration Plan）。
- 冻结口径：`CODEBUDDY.md`「GraalVM Native Image AOT 产物」小节、`java-hotswap-shape` 主规格 Purpose、ADR 0002 修订段、H1 一文件一主体 / H2 无 lambda 与方法引用 / H3 无 switch / H4 无结构生成型语法、2000/200 有效行红线、既有 15 项门禁脚本与 CI 检查步骤一律不改。

## Goals / Non-Goals

**Goals:**

- 让 `nativeCompile` 在 GraalVM 25 上不再被第三方 Feature 的内部 API 调用阻塞，并用可审计的 tracing agent + 元数据仓库 + 版本化配置补齐 LibGDX / LWJGL / AWT 反射覆盖。
- 让权威文本、许可登记、ADR、项目 context、第 16 项门禁与活动 AOT 变更制品对同一策略同口径，且封闭世界冒烟（保留冻结 `--no-fallback` 参数）可验证。
- 保持检查数 16、`check_all.py` 自动发现机制与全部冻结约束不变。

**Non-Goals:**

- 不写 `native-image-distribution` 或 `build-toolchain` 的活动 delta，避免同 capability 的 delta 冲突；不改 `repository-checks` 的活动 MODIFIED delta 与覆盖清单。
- 不改 `java-hotswap-shape` 主规格 Purpose、ADR 0002 修订段、`CODEBUDDY.md` 既有「Java 源码与架构原则」「注意事项」表述、既有 15 项门禁脚本与 CI 检查步骤；不改 `check_all.py`、`check_encoding.py` 白名单、CI 三平台 job 与 `conventions` 显式步骤。
- 不改任何 Java 源码与六个模块 `sourceCompatibility`；不改 20 Hz 锁步固定步长、渲染线程状态所有权、AGPL 版权头。
- 不引入新的第三方框架或 Gradle 插件（本变更是净移除一个依赖）；不改 `desktop:runtime`（jlink）与 `desktop:dist`（fat jar）回退产物；不扩大 War3 资产版本范围；不把 MPQ / CASC / Folder 资产、地图打进镜像。
- 不由本角色执行归档、delta 同步、提交或任何远端同步动作；不把用户沉默当作规格门授权。

## Decisions

**D1 直接移除 helper Feature，而不是修补 / 降级 GraalVM。** `gdx-svmhelper` 的价值是自动注册 LibGDX 内部反射，但它在 GraalVM 25 上的阻塞点是编译期 Feature 调用了 22.3.1 时代已删除的内部 API 签名，2.0.1 仅把 Feature 数从 3 减到 2，并未修复。依据：对照实验移除依赖后立刻产出 84.06 MiB exe，证明阻塞只在该 Feature，且 GraalVM 25 是 JDK 25 class file 69 的硬要求。备选：fork 并自行维护 Feature（引入新代码依赖与维护面，且仍依赖内部 API，已否决）、把 GraalVM 降到 22.3.1（违反 JDK 25 与最新稳定线，已否决）、保留依赖但禁用 Feature（exclude 注释与版本常量仍在，门禁口径失真，已否决）。

**D2 覆盖策略 = tracing agent（采集）+ metadataRepository 1.0.24（库内用法）+ 版本化配置（项目自有类型）。** `graalvmNative.agent` 覆盖菜单 / 加载地图 / 联机 / 存档路径，`config-merge-dir` 合并后落 `META-INF/native-image/...`；`metadataRepository` 取已登记的 `reachabilityMetadataVersion = '1.0.24'`。**理由**：元数据仓库只覆盖库自身内部用法，业务类型与自定义 SPI 必须自己声明；tracing agent 正是构建输出对 AWT 缺失给出的建议路径；两者都是构建期元数据源，不进入运行时。**许可与依赖**：本变更净移除一个第三方运行时依赖，`metadataRepository` 与 tracing agent 都只是构建期元数据版本源 / 采集工具，不引入运行时代码依赖或新版权头；`docs/development/licensing.md` 与 ADR 0003 需各补一条登记行（「reachability metadata repository（`graalvm-reachability-metadata` 1.0.24）：构建期元数据版本源，按上游声明登记，不随运行时产物分发」与「GraalVM Native Image tracing agent（`graalvmNative.agent`）：随 GraalVM CE / Native Build Tools 提供的构建期工具，不进入分发产物」），并登记「不再随 AOT 产物分发 `gdx-svmhelper`」；GraalVM CE（GPLv2 + CPE）/ Oracle GraalVM（GFTC）与 AGPL-3.0 的既有复核结论不变，`1.0.24` 须由 tasks 5.2 对照 release metadata 核实为与 GraalVM 25 兼容的最新稳定线（非 RC / 预览）。**roadmap 依据**：`docs/development/roadmap.md` 已有「去 JRE 分发」条目，本次方向来自用户拍板与本机实测阻塞结论，不是新增 roadmap 条目。备选：继续用 `-H:Preserve=all` 兜底（镜像膨胀、不可审计，与既有 D3 决策冲突）、纯手写配置（628 处 Gson 注册与 AWT JNI 易漏）。

**D3 AWT / LibGDX / LWJGL 条目进版本化清单，并与 `-H:Preserve` 收缩同口径。** 在既有 `reachability-metadata.json` / `reflect-config.json` / `resource-config.json` / `jni-config.json` / `proxy-config.json` 与资源清单中补齐 `java.awt.Toolkit.getDefaultToolkit()` 所需的 JNI / 反射条目、LibGDX 内部反射目标、LWJGL JNI 条目，并保留 `BLPReaderSpi` / `BLPWriterSpi`、`META-INF/services`、Gson 注册类型、`resources/Icon*.png`、log4j2 配置与按平台 `.*\.(so|dll|dylib)`。依据：缺失 AWT 元数据是移除依赖后唯一已观测的启动期错误；后续缺失由封闭世界 AOT + `fallback = false` + 版本化元数据 + 第 16 项门禁静态校验与启动冒烟显式暴露，而非由已废弃且无效果的 `--no-fallback` 暴露（见 Context 事实说明）。备选：只在冒烟失败时临时加参数（不可版本化、无法门禁）、把 AWT 条目写进 `native-image.properties`（破坏既有清单分工）。

**D4 规格契约只新增一个 capability，避开活动 delta 冲突。** 新建 `native-image-libgdx-metadata` 作为唯一 delta（ADDED 7 条 requirement），声明「元数据由谁产生、如何校验、为何不再依赖 helper Feature」；不写 `native-image-distribution` / `build-toolchain` 的活动 delta，也不写 `repository-checks` delta。依据：`graalvm-native-image` 的 `native-image-distribution` 已 ADDED 整个 capability（含「Reachability metadata and resources」「Dependency and license baseline」「Acceptance and rollback」），`build-toolchain` 已 ADDED 一条 requirement；两份活动 delta 与 `openspec/specs/` 的现状决定了同 capability 再写 delta 会在归档同步时冲突，`subagent-workflow` 与 `repository-checks` 已有先例。新 capability 与它们是互补关系，不改写任何既有 requirement 名称与场景结构（仅消除其中已失效的「libGDX helper version」措辞，见 D7）。备选：把新要求塞进 `native-image-distribution` 的 MODIFIED delta（与 ADDED 整个 capability 的活动 delta 直接冲突，已否决）、`skip_specs: true`（本次确有规格级行为变化，不成立）。

**D5 第 16 项门禁做「原子版本标记移除 + 三套标记扩展」，仍是同一脚本、8 维、16 项检查数。** 采用评审建议的方案 (a)：
- **原子前置（tasks 2.1）**：`VERSION_MARKERS` 移除 `svmHelperVersion = '2.0.1'`（剩 4 条版本线）必须与根 `build.gradle` 删依赖 / 常量 / exclude 注释在**同一步**完成，否则 `_version_errors` 立刻真红、夹在中间的 3.2 / 3.3 门禁断言无法实现。同一步调整 `_self_test`：「version lines」真红样本仍削弱 `VERSION_MARKERS[0]`（`graalVmVersion`，删末位不改变索引），新增「向 root build 注入 `svmHelperVersion` 必须被点名」的注入样本，`_version_errors` 增加对 `svmHelperVersion` / `gdx-svmhelper` 残留的英文诊断，使「不得回归 helper」成为机械判定。
- **原子扩展分两步**：在被检内容已就位后，各自与其被检内容同原子步扩展——**tasks 4.1** 扩展 `METADATA_MARKERS`（AWT/Toolkit、LibGDX、LWJGL、四路径代表性标记）与 `BUILD_MARKERS`（`desktop/build.gradle` 已存在的字面量 `agent {`、`metadataCopy {`、`mergeWithExisting = true`；若某个字面量缺失，须在 4.1 同一步补齐）；**tasks 5.1** 在权威文本改动同一步扩展 `AUTHORITY_MARKERS`（helper-free 依赖线、tracing agent 元数据线）。**不得在 4.1 提前加入权威标记**，否则 4.1→5.1 窗口门禁转红；并为每个被检维度补真红注入 / 真绿自测样本。这样 `## ADDED Requirements` 中「Coverage path missing」「Metadata entry removed」「Consistent authority text」三条场景才有可复现的英文点名诊断，4.2 的「删一个 AWT 元数据模式」才能产生 `[FAIL]`。
- **不变项**：`GATE_DIMENSIONS` 8 维、`FROZEN_CHECKS` 15 项、`FROZEN_MARKERS` 7 条、`check_all.py` 自动发现机制、既有 15 项门禁脚本与 CI 检查步骤一律不改；`inspected` 项数由各常量长度动态统计（`VERSION_MARKERS` −1、三套标记 +N、自测 cases +N），不硬编码。

依据：先内容后标记、标记与内容同原子步，可保证任一时刻 `check_native_image_config.py` 与 `check_all.py` 都通过；维度集合与自动发现不变即可保持第 16 项身份。备选：只删版本标记不扩标记（三条场景无机械支撑，评审 blocker）、新增第 17 项门禁脚本（检查数变化，违反约束）、方案 (b) 改写场景为纯观察验证（会削弱「英文诊断点名」这一可复现契约，且需同步四件套，已否决）。

**D6 权威文本同步与配置复核，冻结约束以门禁兜底。** 实现期同步 `CODEBUDDY.md` AOT 小节的依赖线（去掉 `gdx-svmhelper` 2.0.1、写入 agent + metadataRepository 1.0.24）、`docs/development/licensing.md` 许可表、ADR 0003 决策段、`docs/development/build-and-test.md`；`openspec/config.yaml` 的 context / rules **已由本角色在规格门阶段预同步为目标态**（使四件套的 `openspec instructions` 注入同口径），实现期只复核、不重复改写（见 tasks 5.1）。`AUTHORITY_MARKERS` 的 helper-free 依赖线与 tracing agent 元数据线必须与本节权威文本改动同原子步加入（见 D5），使「Consistent authority text」场景由门禁机械判定；`openspec/config.yaml` 的 context / rules 已在规格门阶段预同步为目标态，实现期只复核。依据：`check_native_image_config.py` 校验权威文本标记与引用、冻结的 `--no-fallback` 参数、版本线、元数据清单、三平台 CI job、三平台 native 构建与 15 项冻结脚本，是既有单一权威链；`java-hotswap-shape` 主规格 Purpose、ADR 0002 修订段、H1/H2/H3/H4 与 2000/200 红线仍由 `FROZEN_MARKERS` 与 `_frozen_diff_errors` 机械兜底。备选：只改构建不改文本（门禁立刻真红、文档口径失真）。

**D7 同步 `graalvm-native-image` 四件套文本属于规格解锁，须人拍板，不拿沉默当授权。** 该 change 仍为活动 in-progress（7/13），其 proposal / design / tasks / 两份 delta spec 中仍有 `gdx-svmhelper` 2.0.1 与 D2 版本线措辞，以及 `native-image-distribution` delta 的「libGDX helper version」场景措辞；这些文本若不同步，会与本变更的规格契约互相矛盾。本角色按用户要求只做**措辞同步的制品文本**（不改 requirement 名称、不增删 requirement、不改场景结构、不勾任务完成状态），并在此如实说明：改动活动 change 的任一 artifact 视为**规格解锁**，按 Subagent 工作流单一权威口径须由人拍板后重走规格门；「用户没有反对」不构成授权。归档 `graalvm-native-image` 与 delta spec 同步到 `openspec/specs/` 由 leader 串行执行，本角色不执行 `openspec archive`，也不声称 `openspec/specs/` 已反映最终规范。依据：`CODEBUDDY.md`「Subagent 工作流」小节与 `subagent-workflow` 的 D7（规格门轻量采纳，人拍板不拿沉默当授权）。备选：完全不动活动制品（口径矛盾且用户已明确要求同步）、擅自归档活动 change（越权且会触发 delta 冲突）。

**D8 验收以实测为准，回退口径与阈值来源不变。** 带冻结 `--no-fallback` 参数、由 `fallback = false` 拒绝 fallback image 的 helper-free 构建后，用本机 1.27a 资产 + 临时 ini（路径正斜杠）验证能启动、能出 OpenGL 3.3 画面、能出声、能加载 `.w3x`，并确认 `java.awt.Toolkit.getDefaultToolkit()` 不再报错。**PGO/帧时间验收阈值不另设、不虚构数值**：本变更显式继承活动 delta `openspec/changes/graalvm-native-image/specs/native-image-distribution/spec.md` 的 `### Requirement: Acceptance and rollback`（`#### Scenario: Performance regression` 的 "worse than the acceptance threshold"）与 `#### Scenario: Smoke test passes`，以及 `CODEBUDDY.md`「验收与回退口径」；这些位置只给口径、未给可观察的数值阈值，故 tasks 6.2 的 PGO 对比只报告实测曲线与相对结论，数值阈值须由人拍板或后续独立变更定义（列为开放问题）。不达标即保留 jlink 为默认产物。依据：移除依赖后的 exe 已证明可达 `DesktopLauncher.main`，剩余阻塞就是元数据覆盖，必须用启动冒烟而非静态检查定性。备选：只凭门禁全绿宣布成功（无法证明 AWT / OpenGL / 音频 / 地图路径）。

### Architecture Principles Compliance（架构原则合规）

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | 依赖移除、tracing agent 采集、元数据仓库版本线、版本化配置、第 16 项门禁、权威文本各自只承担一项职责，互不重叠 |
| OCP | 是 | 反射目标以配置清单登记而非改 Feature 代码；`check_all.py` 自动发现机制无需修改，新增目标只扩清单 |
| LSP | 否 | 不引入类型层次、子类或可替换实现，无 Java 源码改动 |
| DIP | 是 | 构建与门禁依赖 `graalvmNative` 扩展配置、`run(root)` 抽象与文件内容，不假设具体 Feature 实现或本机 GraalVM 安装路径 |
| ISP | 是 | 第 16 项门禁仍只暴露 `run(root)`；native 产物仍只暴露既有命令行参数契约（`-window` / `-nolog` / `-loadfile` / `-ini`） |
| LoD | 是 | 只与构建文件、元数据清单、门禁常量与规范文本交互，不穿透第三方 Feature 的内部 API |
| CARP | 是 | 以组合方式复用既有 `graalvmNative` 接线、`desktop:dist` 打包、元数据清单与门禁形态，不继承、不 fork 第三方 Feature、不复制参考项目实现 |

无刻意偏离。以上原则**不放宽、不改写** Java 热更结构门禁（H1 一文件一主体与 H1/H2/H3/H4）、源码规模门禁、Java 格式门禁、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头；这些门禁脚本与 CI 检查步骤在本变更中一律冻结。

**确定性 / UI 线程说明**：本变更不改任何 Java 源码与模拟语义，20 Hz 固定步长不变，随机数仍用 `simulation.getSeededRandom()`；tracing agent 只在构建/采集阶段运行，收集的元数据只影响封闭世界可达性，不影响状态推进与帧序，因此不引入未播种 RNG、墙钟时间或线程调度。OpenGL 上下文创建、能力解析与所有游戏状态访问仍只在渲染线程进行，网络线程仍经 `Gdx.app.postRunnable()` 回交；无 UI 状态变更由本变更触发。无 JIT 的峰值吞吐风险仍由 D8 的 PGO 对比与 20 Hz 步进稳定性验收兜底，属性能风险而非确定性风险。

## Risks / Trade-offs

- [tracing agent 未覆盖到某条运行时路径导致启动后才报反射/JNI 缺失] → 强制覆盖菜单 / 加载地图 / 联机 / 存档四路径 + `config-merge-dir` 合并 + 版本化清单 + 第 16 项门禁校验 + 封闭世界 `fallback = false` 启动冒烟（冻结 `--no-fallback` 参数保留但不承担暴露职责）；新增字段/类型或升级 LibGDX / LWJGL 须重跑 agent
- [AWT Toolkit / LibGDX 内部反射条目补不全，或 1.0.24 元数据仓库条目与 GraalVM 25 不严格对齐] → 先用已复现的 `NoSuchMethodError: java.awt.Toolkit.getDefaultToolkit()` 做真红基线，逐项收缩，缺口以本地显式条目补齐，不靠 `-H:Preserve=all` 掩盖
- [`svmHelperVersion` / `gdx-svmhelper` 在构建文件或门禁中残留或回归] → `_version_errors` 增加残留英文诊断，内嵌自测增加注入样本；`openspec validate --strict` 与 `check_encoding.py` 兜底编码基线
- [改动活动 in-progress change 的制品被视为未授权规格解锁] → D7 如实说明并等待人拍板；本角色不归档、不执行 delta 同步、不拿沉默当授权；归档与 delta 同步由 leader 串行执行
- [与 `graalvm-native-image` 活动 delta 冲突] → 只写新 capability 的 delta；不改 `build-toolchain` / `native-image-distribution` 活动 delta 的 requirement 结构与名称，仅同步失效措辞
- [许可表与 ADR 0003 仍暗示随包分发 `gdx-svmhelper`] → 同步登记「不再分发」并保留 GraalVM CE / GFTC 与 AGPL-3.0 复核结论；ADR 0003 保持 `proposed`，未复核前 native 产物不作对外默认
- [门禁 `inspected` 项数因 `VERSION_MARKERS` 减一、三套标记与自测样本扩展而变化] → 版本标记移除与 `build.gradle` 删依赖同原子步、标记扩展与被检内容同原子步，维度集合 8 维与检查数保持 16；`inspected` 由门禁按实际常量动态统计，不硬编码
- [冒烟依赖本机 1.27a 资产与临时 ini，仓库默认 ini 的资产路径无效] → 用正斜杠临时 ini 显式列资产目录与 `resources`，仅做只读验证，不改资产与默认 ini

## Migration Plan

无数据或 API 迁移，无 Java 源码改动。上线顺序（每步结束时 `check_native_image_config.py` 与 `check_all.py` 均须通过）：规格门人拍板 → **原子步 2.1**：根 `build.gradle` 删依赖 / 常量 / exclude 注释，同一步删 `VERSION_MARKERS` 的 `svmHelperVersion` 并调整 `_version_errors` 残留诊断与 `_self_test` 注入样本 → 2.2/2.3 确认 `graalvmNative.agent` 与 `metadataRepository` 1.0.24 接线、`nativeCompile` 产出 → 3.1 tracing agent 四路径采集并 `config-merge-dir` 合并 → 3.2 版本化配置补 AWT / LibGDX / LWJGL / 四路径代表性条目（此段不做门禁断言）→ 3.3 收缩 `-H:Preserve` → **原子步 4.1**：内容已就位后扩展 `METADATA_MARKERS` / `BUILD_MARKERS` 与自测注入维度 → 4.2 真红注入与恢复 → **原子步 5.1**：权威文本同步（helper-free 依赖线 / tracing agent 元数据线）、`openspec/config.yaml` context/rules 仅复核（规格门阶段已预同步），同一步扩展 `AUTHORITY_MARKERS` 与自测注入维度 → 5.2 许可表 / ADR 许可登记与 `1.0.24` 最新稳定线核实 → 5.3 活动 change 制品措辞同步 → 5.4 冻结清单复核 → `openspec validate --strict`、`python tools/checks/check_openspec.py`、`python tools/checks/check_encoding.py`、`python tools/check_all.py`（leader 单点）与 `./gradlew build`（leader 单点）→ 封闭世界启动冒烟（保留冻结 `--no-fallback` 参数、`fallback = false` 拒绝 fallback image）与继承自活动 delta 的 PGO 口径对比。回滚：恢复依赖会重新触发 `NoSuchMethodError`，因此回退语义是「停用 native 产物、保留 jlink 为默认产物」，而非恢复 helper；`desktop:runtime` 与 `desktop:dist` 始终可用，16 项门禁之外的检查不受影响。本变更不执行归档、提交或任何远端同步动作。
