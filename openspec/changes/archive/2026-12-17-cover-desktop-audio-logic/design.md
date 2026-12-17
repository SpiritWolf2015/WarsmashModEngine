# Design

## Context

见 `proposal.md` 的 Why：`cover-core-remaining-logic-packages` 已归档，`core` 剩余主导洼地 `parsers/jass`（10176 行）与 `viewer5/handlers/w3x/ui`（6763 行）强依赖图形上下文与 `CSimulation` 状态，主规格已记为「高成本模块留待后续批次」。`desktop` 是唯一尚未声明 `testImplementation` 与 `sourceSets.test` 的 Java 模块，文档与 `test-coverage-tracking` 主规格明确记录「desktop 无测试源码，报告任务 SKIPPED」。

关键现状（只读核对）：根 `build.gradle` 在 `allprojects` 内用 `plugins.withId('java')` 给所有 Java 项目应用 `jacoco`，并已配置 `jacocoTestReport` 的 XML 输出与 `jacocoTestCoverageVerification`；`coverageMinimums.get(project.name, 0.0)` 对 `desktop` 返回 `0.0`，因此只需在 `desktop/build.gradle` 补测试接线即可产出 XML，根 `build.gradle` 无需改动。`tools/warsmash.py` 的 `COVERAGE_MODULES` 为五模块元组，`cmd_coverage` / `report_handwritten_coverage` / `coverage_line_table` 都按该元组遍历，加 `desktop` 后汇总分母由 5 变 6。`desktop/src` 的 `io/nayuki/flac` 与 `com/etheller/warsmash/audio/WavInputStream.java` 都可用内存流装配：前者 `EncodeWavToFlac` 展示了 `BitOutputStream` → `StreamInfo.write` → `FlacEncoder` → `FlacDecoder` 的完整内存等价路径，后者可用 `(InputStream, Object)` 构造避开 `FileHandle`。

重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写与只读查看。

## Goals / Non-Goals

**Goals:**

- 给 `desktop` 接上现有 JUnit 5 基建，产出首个可复现、有行为断言、无图形与无音频设备的桌面单测批次。
- 让该模块进入统一覆盖率汇总、手写源码诊断视图与变更行映射，且两套分母如实报告。
- 保持 16 项门禁、8 维度、CI 步骤、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不给 `desktop` 设新的正数行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `OpenALAudio` / `LwjglApplication` / Swing 编辑器 / `CSimulation` 相关包，这些需要真实设备、显示或游戏状态。
- 不改 `core` 剩余高成本洼地，不改生产 Java 源码，不加载正版 War3 资产与地图。

## Decisions

### D1：选 `desktop` 的无设备音频包作为下一批，而不是继续 `core` 洼地

`core` 第三批已把平台无关、低装配成本的包选完，剩余成本高的包按主规格排除；`shared` / `server` / `jassparser` / `fdfparser` 已各自收敛过并抬过下限。`desktop` 是唯一的零测试模块，`io/nayuki/flac`（编解码纯 Java + log4j2）与 WAV 容器读取（纯 Java + Gdx 的 `FileHandle` / `GdxRuntimeException` / `StreamUtils`）可用固定内存输入完成断言。替代方案：继续 `core` 洼地需图形上下文或游戏状态，违反「零覆盖逻辑包 + 平台无关」的既有选点判据；收敛已达标模块的边际收益低于新增一个可测模块。

### D2：只改 `desktop/build.gradle` 的测试接线，复用根构建已有 JaCoCo 配置

在 `desktop/build.gradle` 末尾加 `sourceSets.test.java.srcDirs = ["test/"]`、`testImplementation "org.junit.jupiter:junit-jupiter:5.10.2"`、`testRuntimeOnly "org.junit.platform:junit-platform-launcher"` 与 `test { useJUnitPlatform() }`，与 `core/build.gradle` 完全同形。根 `build.gradle` 的 `allprojects` 块已给 desktop 应用 jacoco 并配置 XML 报告，且其 `coverageMinimums` 对 desktop 为 `0.0`，无需新增下限。替代方案：改根 `build.gradle` 的 `coverageMinimums` 给 desktop 设正数下限——这会改动版本化阈值并需人拍板，本轮不做；也不改 `tools/checks/` 与 CI 步骤。

### D3：用内存装配 + 断言，而不是只触达行或加载资产

WAV 侧用 `ByteArrayInputStream` 构造 RIFF / WAVE / fmt / data 块，以具名字符串作 `loggableFile`，断言 `channels` / `sampleRate` / `dataRemaining`、逐次 `read(byte[])` 的字节与 EOF，并用非法格式码、通道、位深、缺失块、截断块构造等价类断言英文失败原因。FLAC 侧用 `ByteArrayOutputStream` → `BitOutputStream` → 写 `fLaC` 魔数 → `StreamInfo.write(true, out)` → `new FlacEncoder(info, samples, blockSize, SearchOptions.SUBSET_ONLY_FIXED, out)` → `out.flush()` 生成字节数组，再 `new FlacDecoder(bytes)`、`readAndHandleMetadataBlock()`、`readAudioBlock(samples, off)` 断言流信息字段、块大小、样本逐项一致与流末返回 0；另用 magic 错误、首块非流信息、重复流信息 / seek table、元数据未读完就读音频断言失败原因。替代方案：加载真实 `.wav` / `.flac` 文件或正版资产——违反无设备、无资产与可复现约束；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：`COVERAGE_MODULES` 加入 `desktop`，阈值常量全部不动

把 `("core", "shared", "server", "jassparser", "fdfparser")` 扩为六模块，不改 `COVERAGE_MIN = 0.052`、`CHANGED_LINE_MIN`、`CHANGED_LINE_MIN_COVERABLE`、`GENERATED_COVERAGE_FILES` / `GENERATED_COVERAGE_PACKAGES`（desktop 无生成源码排除项）。加入 desktop 会同时抬高含生成源码与手写源码两套总行/总分支分母；总行百分比相对上一轮是升是降取决于新模块覆盖率与既有总覆盖率的关系，实测属分母变化而非存量模块质量变化，文档与报告须同时给出两套分母的 covered/total 实测与相对结论，不把门禁通过写成整体覆盖率达标。替代方案：把 desktop 排除在汇总之外只跑单测——则本批补测无法被统一度量，且与 `test-coverage-tracking` 的可复现契约不符。

### D5：不引入新依赖与新脚本

JUnit 5.10.2 已是仓库版本化稳定线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内做元组扩展。替代方案：为 desktop 单独写启动脚本或新检查脚本——违反项目「只用跨平台 Python 脚本」与 16 项门禁冻结口径。

## Risks / Trade-offs

- [FLAC 编码器每帧用 log4j2 输出进度，log4j2 无配置时也可能打印警告，测试输出较吵] → 只断言返回值与样本，不过滤输出、不加日志配置；噪音不构成失败条件。
- [`desktop` 的 test runtime classpath 含 LWJGL 原生库，静态初始化可能触发原生加载] → 测试只引用 `io/nayuki/flac` 与 WAV 纯 Java 路径，不实例化 `OpenALAudio` / `LwjglApplication`；在 VM 的无显示环境下用 `./gradlew desktop:test` 实测验证。
- [新增 desktop 分母让总行百分比变化，可能被误读为质量变化或触发 `COVERAGE_MIN`] → 实测先算分母，文档明确「分母差异不是质量变化」；`COVERAGE_MIN` 保持 0.052，desktop 的按模块下限仍为 0.0；只报实测与相对结论。
- [增量格式 ratchet、注释语言与 H1/H2/H3/H4 门禁覆盖 `desktop/test/`] → 新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写。
- [本机 Windows 上的重负载会拖到无响应] → Gradle 构建、单测、覆盖率与 `check_all.py` 一律在 Debian 13 VM 上执行；本机只编辑四件套与只读查看。
- [同步到 VM 的副本需保持 LF 与最小 git 基线，否则门禁全红] → 沿用既有 `git archive` + 行尾归一化 + `git init` 基线的同步口径，单文件改动用 `scp`；VM 无 openspec CLI，`openspec validate --strict` 与 `warsmash.py check` 在本机跑。

## Migration Plan

无运行时迁移：改动只涉及测试接线、测试源码、ops 脚本元组与文档。回退路径是撤掉 `desktop/build.gradle` 的测试接线与 `COVERAGE_MODULES` 中的 `desktop`，回退后覆盖率口径恢复为五模块，生产产物（`desktop:runtime` / `desktop:dist` / `nativeCompile`）不受影响。

## Architecture Principles Compliance

- **SRP**：每个测试类只覆盖一个被测关注面（WAV 容器读取、FLAC 元数据/往返、FLAC 失败等价类），不把装配工具与断言混进生产类；不触及生产类职责。
- **OCP**：通过新增 `desktop/test/` 源码与在 `COVERAGE_MODULES` 元组末尾追加模块来扩展，不修改既有五模块的判定逻辑与门禁脚本。
- **LSP**：不新增继承层次、不替换既有实现，无替换型风险。
- **DIP**：测试依赖 JDK 流 API 与既有类的公开构造/方法，不引入容器、注入框架或新抽象层。
- **ISP**：只使用被测类的公开接口，不通过反射访问私有成员（除既有源码级契约测试外，本轮不新增反射断言）。
- **LoD**：测试直接调用被测类的公开方法，不穿透到内部结构；ops 脚本仍只按模块名读取 XML。
- **CARP**：用内存字节数组与固定样本数组组合完成装配，不用继承或克隆生产类构造夹具。
- 上述原则均不凌驾于 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态归属与各文件版权头；本轮不改生产源码，故不涉及这些硬约束的宽限。
