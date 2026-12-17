# Design

## Context

见 `proposal.md` 的 Why：`cover-core-config-objectdata-and-compression-logic` 归档后六模块含生成源码总行 20.11%（23841/118563）、总分支 14.52%（6929/47711），手写源码总行 19.14%（18406/96187）、总分支 14.13%（5473/38737）。`desktop` 含生成源码（无排除项）行 26.36%（1304/4946）、分支 34.73%（810/2332）；`coverageMinimums` 对 desktop 取 `0.0`，`COVERAGE_MIN` 为 5.2%，`changed-line-coverage-gate` 分母仍为 0/0 并 `SKIP`。

在 VM 的 `desktop/build/reports/jacoco/test/jacocoTestReport.xml` 上按 `sourcefile` 复核，`io/nayuki/flac/{common,decode,encode}` 三包共 314 行 / 331 个分支未覆盖：

| 文件 | 未覆盖行 | 未覆盖分支 |
| --- | --- | --- |
| `AdvancedFlacEncoder.java` | 59 | 32 |
| `FlacDecoder.java` | 52 | 33 |
| `FrameDecoder.java` | 42 | 68 |
| `FrameEncoder.java` | 36 | 22 |
| `LinearPredictiveEncoder.java` | 24 | 30 |
| `FrameInfo.java` | 22 | 36 |
| `SeekableFileFlacInput.java` | 16 | 2 |
| `RandomAccessFileOutputStream.java` | 14 | 2 |
| `AbstractFlacLowLevelInput.java` | 12 | 26 |
| 其余 16 个文件 | 37 | 80 |

其中 `AdvancedFlacEncoder`（GUI/文件）、`SeekableFileFlacInput` 与 `RandomAccessFileOutputStream`（真实文件/输出流）按既有口径排除，其余约 225 行 / 295 分支可用纯内存装配断言。`desktop/test/` 已有 `FlacTestSupport` 的 `BitOutputStream` → `FlacEncoder` → 字节数组 → `FlacDecoder` 内存链路、`FlacCodecRoundTripTest` 的六种样本往返、`FlacDecoderFailureContractTest` 的块拼装方式，以及 `FrameInfoContractTest` / `StreamInfoContractTest` / `SeekTableContractTest` / `BitOutputStreamContractTest` / `RiceEncoderContractTest` / `SubframeEncoderContractTest` 等 14 个测试文件。

其余模块：`core` 连续四批按包补测后剩余主导洼地需图形上下文、`CSimulation` 状态、真实文件/TVFS 二进制根或受 `readMdl` 机械拆分死代码阻断；`shared` 剩余主要是 protoc 生成源码（手写口径 82.31%）；`server` 165 行、`fdfparser` 269 行需文件副作用、端口或生成源码；`jassparser` 剩余约 590 手写行上批已深挖。重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写、只读 git 查看与 `openspec validate` / `warsmash.py check` 等轻量门禁。

## Goals / Non-Goals

**Goals:**

- 在 `desktop/test/` 新增一批断言型、无设备、无窗口、无资产、无真实文件的 FLAC 剩余逻辑回归单测。
- 让 `desktop` 的覆盖数在六模块汇总与手写源码诊断视图下如实增长，两套分母同时实测并只报相对结论。
- 保持 16 项门禁、8 维度、CI 步骤、`COVERAGE_MIN`、`coverageMinimums`、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不给 `desktop` 设新的正数行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `AdvancedFlacEncoder` / `SeekableFileFlacInput` / `RandomAccessFileOutputStream` 的 GUI、真实文件与高阶搜索路径，也不补 `io/nayuki/flac/app` 的 CLI/GUI 入口。
- 不改 `core` 剩余高成本洼地，不改生产 Java 源码，不加载正版 War3 资产与地图。

## Decisions

### D1：选 `desktop` FLAC 三包剩余逻辑作为下一批，而非继续 core 或设备依赖洼地

`core` 连续四批已覆盖值对象、虚拟文件系统、MDLX 块、数据表、JSON、配置类与对象数据容器的低垂果实，剩余洼地需图形上下文、`CSimulation` 状态、真实文件/TVFS 二进制根，或受 `readMdl` 机械拆分遗留的 `throw new IllegalStateException("unreachable")` 死代码阻断；`desktop` FLAC 三包剩余 314 行 / 331 分支中约 225 行 / 295 分支可用纯内存装配与固定样本逐项断言，且已有 14 个测试文件的成熟基建，是当前边际收益/装配成本比最合理、模块轮转最自然的下一批。替代方案：继续 `core` 第七批（低垂果实已尽，剩余需高成本装配）；重复收敛 `shared` / `server` / `fdfparser`（剩余行需真实端口、文件副作用或为生成源码）；`jassparser` 第二批深挖（剩余 590 手写行中主导类上批已覆盖低垂果实）；`desktop` 音频/Swing/LWJGL 包（需音频设备、窗口或显示上下文）。`desktop` 前两批已覆盖 WAV/FLAC 基础往返与 FLAC 编解码内部基础契约，本轮是针对剩余 LPC 搜索与失败等价类的第三批深挖，不重复既有断言。

### D2：只新增 `desktop/test/` 源码，复用既有测试接线与六模块汇总

`desktop/build.gradle` 已有 JUnit 5.10.2 的 `sourceSets.test.java.srcDirs` 与 `useJUnitPlatform()`；根 `build.gradle` 的 `allprojects` 已给 desktop 应用 jacoco，`coverageMinimums` 取 `0.0`；`tools/warsmash.py` 的 `COVERAGE_MODULES` 已含 desktop。替代方案：改接线、改模块清单或改阈值常量——都会改动版本化口径并需人拍板，本轮不做。

### D3：用内存往返 + 失败等价类断言，而不是只触达行或加载文件

编码侧：用常量、阶梯、起伏与固定种子样本数组配不同 `SearchOptions`（`SUBSET_MEDIUM` / `SUBSET_BEST` 一类、不启用 `SUBSET_INSANE` / `LAX_INSANE`）断言 `FrameEncoder.computeBest` / `encode` 与 `LinearPredictiveEncoder.computeBest` / `encode` 的 size estimate、rice 参数、写出位流与非法参数失败原因，并断言 `FlacEncoder` → `FlacDecoder` 逐样本往返。解码侧：用非法 sync、reserved 位、非法 UTF-8 数、非法码字、CRC 不符、截断载荷与非法子帧的固定内存字节流断言 `FlacDecoder` / `FrameDecoder` / `AbstractFlacLowLevelInput` 的英文失败原因与 seek / 位位置边界。值对象侧：用 `BitOutputStream` / `ByteArrayFlacInput` 交叉验证 `FrameInfo` 各 code 分支、`StreamInfo` / `SeekTable` 剩余边界、`RiceEncoder.computeBestSizeAndOrder` 与 `FastDotProduct` 的固定输入。替代方案：加载真实 `.flac` 文件或正版资产——违反无文件副作用、无设备与可复现约束；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：两套分母实测，阈值常量全部不动

在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`desktop` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都保持不变、总行百分比变化只来自新增测试覆盖的行；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 desktop 仍取 0.0，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。替代方案：按实测约九折抬升 desktop 下限——需人拍板，本轮不做；也不把门禁通过写成整体覆盖率达标。

### D5：不引入新依赖、新脚本与新门禁

JUnit 5.10.2 已是仓库版本化稳定线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内既有子命令上跑。新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写，具名装配辅助类独立文件以守 H1。

## Risks / Trade-offs

- [LPC 高阶搜索选项可能显著拉长单测耗时] → 用短样本数组与固定阶数上限的 `SUBSET_MEDIUM` / `SUBSET_BEST` 一类选项，不启用 `SUBSET_INSANE` / `LAX_INSANE`；在 VM 用 `./gradlew desktop:test` 实测验证。
- [FLAC 编码器每帧用 log4j2 输出进度，测试输出较吵] → 只断言返回值与样本，不过滤输出、不加日志配置。
- [等价类真红可能来自测试构造错误] → 逐条核对被测类公开契约与前两批 `cover-desktop-*-logic` 的断言口径，属构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按本轮「只新增测试源码」口径不改生产 Java。已确认的遗留缺陷：`LinearPredictiveEncoder.applyLpc` 在立体声 side 子帧（`sampleDepth + 1`）配合 `lpcRoundVariables > 0` 与起伏样本时抛 `IllegalArgumentException`（残差或系数超出声明的 int33 / int15 范围），本轮把往返断言收敛到 `SUBSET_MEDIUM` / `SUBSET_BEST` 与阶梯样本，避开该组合、不改生产 Java、不虚构通过结论。
- [本机 Windows 上的重负载会拖到无响应] → Gradle 构建、单测、覆盖率与 `check_all.py` 一律在 Debian 13 VM 上执行；本机只编辑四件套、测试源码与文档，并做只读查看与轻量门禁。
- [增量格式 ratchet、注释语言与 H1/H2/H3/H4 门禁覆盖 `desktop/test/`] → 新增测试源码按 D5 的排版与语法约束编写，用 `check_java_format.py --base` 与 `python tools/check_all.py` 验证。

## Migration Plan

无运行时迁移：改动只涉及测试源码、中文文档与本变更制品。回退路径是撤掉本批新增的 `desktop/test/` 文件，回退后 `desktop` 覆盖率恢复上一批 1304/4946 行、810/2332 分支，六模块汇总口径与生产产物（`desktop:runtime` / `desktop:dist` / `nativeCompile`）不受影响。

## Architecture Principles Compliance

- **SRP**：每个测试类只覆盖一个被测关注面（LPC 搜索分派、解码失败等价类、帧头/位流/熵编码边界），装配工具集中在独立具名辅助类；不触及生产类职责。
- **OCP**：通过新增 `desktop/test/` 源码扩展，不修改既有判定逻辑、门禁脚本与汇总口径。
- **LSP**：不新增继承层次、不替换既有实现，无替换型风险。
- **DIP**：测试依赖 JDK 流 API 与既有类的公开/包级构造与方法，不引入容器、注入框架或新抽象层。
- **ISP**：只使用被测类的实际接口，不通过反射访问私有成员。
- **LoD**：测试直接调用被测类的公开方法，不穿透到内部结构；ops 脚本仍只按模块名读取 XML。
- **CARP**：用内存字节数组与固定样本数组组合完成装配，不用继承或克隆生产类构造夹具。
- 上述原则均不凌驾于 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态归属与各文件版权头；本轮不改生产源码，故不涉及这些硬约束的宽限。
