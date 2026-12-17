# Design

## Context

见 `proposal.md` 的 Why：`cover-desktop-audio-logic` 已把 `desktop` 接入 JUnit 并纳入六模块覆盖率汇总，含生成源码行 19.33%（956/4946）、分支 531/2332。在 VM 的 `desktop/build/reports/jacoco/test/jacocoTestReport.xml` 上按包复核，`io/nayuki/flac/common` 204/350 行、95/262 分支（4 文件），`io/nayuki/flac/decode` 301/513 行、171/356 分支（7 文件），`io/nayuki/flac/encode` 396/700 行、226/484 分支（15 文件），合计 662 行 / 610 个分支未覆盖；这三个包共 26 个文件、1563 行纯 Java，无 `com.badlogic` / `org.lwjgl` / `java.awt` / `javax.swing` 导入。其余零覆盖包是 `com/etheller/warsmash/audio`（1179 行中仅 55 行覆盖）、`com/etheller/warsmash/desktop`、`com/badlogic/gdx/backends/lwjgl` 与各 Swing 编辑器包，需要音频设备、窗口或显示上下文；`io/nayuki/flac/app` 379 行零覆盖，主体是文件与 GUI 命令行入口。

`core` 的 JaCoCo XML 复核显示仍有约 9286 行平台无关未覆盖行，但前三批 `cover-core-*-logic-packages` 已把低装配成本包选完，主导洼地 `parsers/jass`（10176 行）与 `viewer5/handlers/w3x/ui`（6763 行）按 `module-coverage-convergence` 主规格记为「高成本模块留待后续批次」。`shared` 82.31%、`server` 85.07%、`fdfparser` 98.56%、`jassparser` 46.96%（手写口径）均已收敛过一轮并抬过按模块下限。

重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写、只读 git 查看与 `openspec validate` / `warsmash.py check` 等轻量门禁。

## Goals / Non-Goals

**Goals:**

- 在 `desktop/test/` 新增一批断言型、无设备、无窗口、无资产、无真实文件的 FLAC 编解码内部回归单测，覆盖帧头、元数据、位流、熵编码、子帧编码、搜索选项与解码边界。
- 让 `desktop` 的覆盖数在六模块汇总与手写源码诊断视图下如实增长，两套分母同时实测并只报相对结论。
- 保持 16 项门禁、8 维度、CI 步骤、`COVERAGE_MIN`、`coverageMinimums`、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不给 `desktop` 设新的正数行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `OpenALAudio` / `LwjglApplication` / Swing 编辑器 / `io/nayuki/flac/app` 的 CLI 与 GUI 路径，这些需要真实设备、显示或文件副作用。
- 不改 `core` 剩余高成本洼地，不改生产 Java 源码，不加载正版 War3 资产与地图。

## Decisions

### D1：选 `desktop` 的 FLAC 编解码内部包作为下一批，而不是重复 `core` 洼地或收敛已达标的模块

三包共 662 行 / 610 个分支未覆盖、26 个文件零平台依赖，且上一批已建立 `BitOutputStream` → `FlacEncoder` → 字节数组 → `FlacDecoder` 的内存链路与 `FlacFailureContractTest` 的块拼装方式，装配成本最低；`FrameInfo.writeHeader` / `readFrame`、`StreamInfo(byte[])` / `write`、`SeekTable(byte[])` / `write`、`AbstractFlacLowLevelInput`、`RiceEncoder` 与各 `SubframeEncoder` 都是可用固定内存输入逐项断言的公开/包级接口。替代方案：继续 `core` 第四批按包补测——前三批已选完低装配成本包，剩余块需图形上下文或高成本装配；重复收敛 `shared` / `server` / `fdfparser` 的边际收益低于把刚接入的 `desktop` 续做一批。

### D2：只新增 `desktop/test/` 源码，复用既有测试接线与六模块汇总

`desktop/build.gradle` 已有 `sourceSets.test.java.srcDirs`、`testImplementation` / `testRuntimeOnly` 的 JUnit 5.10.2 与 `useJUnitPlatform()`；根 `build.gradle` 的 `allprojects` 已给 desktop 应用 jacoco 且 `coverageMinimums` 对 desktop 取 `0.0`；`tools/warsmash.py` 的 `COVERAGE_MODULES` 已含 desktop。替代方案：改接线、改模块清单或改阈值常量——都会改动版本化口径并需人拍板，本轮不做。

### D3：用内存往返 + 失败等价类断言，而不是只触达行或加载文件

帧头与元数据侧：`FrameInfo` 设好 `sampleOffset` / `blockSize` / `sampleRate` / `sampleDepth` / `channelAssignment` 后 `writeHeader`，再由 `ByteArrayFlacInput` 走 `FrameInfo.readFrame` 断言各字段、CRC-8 与位位置，覆盖 `decodeBlockSize` / `decodeSampleRate` / `decodeSampleDepth` 的各 code 分支与 UTF-8 变长整数；`StreamInfo` / `SeekTable` 用 34 字节与 18 字节倍数的固定内存载荷往返，断言 `checkValues` / `checkFrame` / 顺序校验的每条英文失败原因与 `getMd5Hash` 的深度、通道、2048 样本缓冲边界。位流与编码侧：`BitOutputStream` 的 `writeInt` / `alignToByte` / `getCrc8` / `getCrc16` / `getByteCount` 与 `AbstractFlacLowLevelInput.readRiceSignedInts` 配合 `RiceEncoder.computeBestSizeAndOrder` / `encode` 做固定 `long[]` 往返；`SearchOptions`、`SizeEstimate`、`ConstantEncoder` / `VerbatimEncoder` / `FixedPredictionEncoder` 用固定样本断言 size estimate、写出字节数与非法参数；再用不同 `SearchOptions` 与常量/阶梯/固定种子样本经 `FlacEncoder` → `FlacDecoder` 解码断言样本逐项一致，覆盖 `FrameEncoder` / `LinearPredictiveEncoder` 等分派。解码侧：用非法 sync、reserved 位、非法 UTF-8 数、非法码字、CRC 不符、截断载荷等固定字节流断言 `FrameDecoder` / `FlacDecoder` / 低层输入的英文失败原因与 seek / 位位置。替代方案：加载真实 `.flac` 文件或正版资产——违反无文件副作用、无设备与可复现约束；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：两套分母实测，阈值常量全部不动

在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`desktop` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都保持不变、总行百分比变化只来自新增测试覆盖的行；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 desktop 仍取 0.0，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。替代方案：按实测约九折抬升 desktop 下限——需人拍板，本轮不做；也不把门禁通过写成整体覆盖率达标。

### D5：不引入新依赖、新脚本与新门禁

JUnit 5.10.2 已是仓库版本化稳定线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内既有子命令上跑。新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写，具名装配辅助类独立文件以守 H1。

## Risks / Trade-offs

- [`FrameInfo.writeHeader` 在 `frameIndex` 分支写的是 `sampleOffset`] → 往返测试按公开契约只走 `sampleOffset` 有效、`frameIndex == -1` 的分支，不把该遗留路径写成通过结论；若等价类真红确认属生产缺陷，按本轮「只新增测试源码」口径如实留痕，不改生产代码。
- [FLAC 编码器每帧用 log4j2 输出进度，测试输出较吵] → 只断言返回值与样本，不过滤输出、不加日志配置；噪音不构成失败条件。
- [LAX / 高阶 LPC 搜索选项可能显著拉长单测耗时] → 用短样本数组与固定阶数上限的 `SUBSET_MEDIUM` / `SUBSET_BEST` 一类选项，不启用 `SUBSET_INSANE` / `LAX_INSANE`；在 VM 用 `./gradlew desktop:test` 实测验证。
- [本机 Windows 上的重负载会拖到无响应] → Gradle 构建、单测、覆盖率与 `check_all.py` 一律在 Debian 13 VM 上执行；本机只编辑四件套、测试源码与文档，并做只读查看与轻量门禁。
- [同步到 VM 的副本需保持 LF 与最小 git 基线] → 沿用既有 `git archive` + 行尾归一化 + `git init` 基线的同步口径，单文件改动用 `scp`；`openspec validate --strict` 在本机跑。
- [增量格式 ratchet、注释语言与 H1/H2/H3/H4 门禁覆盖 `desktop/test/`] → 新增测试源码按 D5 的排版与语法约束编写，用 `check_java_format.py --base origin/main` 与 `python tools/check_all.py` 验证。

## Migration Plan

无运行时迁移：改动只涉及测试源码、中文文档与本变更制品。回退路径是撤掉本批新增的 `desktop/test/` 文件，回退后 `desktop` 覆盖率恢复上一批 956/4946 行、531/2332 分支，六模块汇总口径与生产产物（`desktop:runtime` / `desktop:dist` / `nativeCompile`）不受影响。

## Architecture Principles Compliance

- **SRP**：每个测试类只覆盖一个被测关注面（帧头往返、流信息校验、seek table、位流与 Rice、子帧编码、解码失败等价类），装配工具集中在独立具名辅助类；不触及生产类职责。
- **OCP**：通过新增 `desktop/test/` 源码扩展，不修改既有五批判定逻辑、门禁脚本与汇总口径。
- **LSP**：不新增继承层次、不替换既有实现，无替换型风险。
- **DIP**：测试依赖 JDK 流 API 与既有类的公开/包级构造与方法，不引入容器、注入框架或新抽象层。
- **ISP**：只使用被测类的实际接口，不通过反射访问私有成员。
- **LoD**：测试直接调用被测类的公开方法，不穿透到内部结构；ops 脚本仍只按模块名读取 XML。
- **CARP**：用内存字节数组与固定样本数组组合完成装配，不用继承或克隆生产类构造夹具。
- 上述原则均不凌驾于 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态归属与各文件版权头；本轮不改生产源码，故不涉及这些硬约束的宽限。
