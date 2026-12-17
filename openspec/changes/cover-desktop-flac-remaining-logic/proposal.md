# Proposal

## Why

`cover-core-config-objectdata-and-compression-logic` 已归档，`core` 行覆盖 13.30%（10962/82441）、分支 9.58%（3278/34222）；六模块含生成源码总行 20.11%（23841/118563）、总分支 14.52%，手写源码总行 19.14%（18406/96187）、总分支 14.13%。按 VM 上各模块 JaCoCo XML 复核剩余洼地：`core` 连续四批按包补测后，主导洼地 `parsers/jass`（10176 行）、`viewer5/handlers/w3x/ui`（6763 行）、`simulation`（6451 行）按 `module-coverage-convergence` 主规格记为「高成本模块留待后续批次」；`com/hiveworkshop/rms/parsers/mdlx` 剩余分支主要来自 `readMdl` 机械拆分遗留的 `throw new IllegalStateException("unreachable")` 死代码，无法用合法输入覆盖；`VirtualFileSystem` / `LocalDataFiles` / `Storage` / `CascDataSource` / `MpqDataSource` / `MPQArchive` 需真实文件路径、内存 `Storage` 桩与合法 TVFS 二进制根内容，装配成本显著更高。`shared` 15773 未覆盖行中绝大多数是 protoc 生成的 `proto` / `proto/lobby` 包（手写口径 82.31%）；`server` 165 行、`fdfparser` 269 行需 `users.db` 文件副作用、真实端口或 ANTLR 生成源码；`jassparser` 剩余约 590 手写未覆盖行在上批已深挖，主导类需高成本装配。

`desktop` 的 `io/nayuki/flac/{common,decode,encode}` 三包是六模块轮转里唯一还没做第三批、且仍可用纯内存装配明显补测的模块：三包共 314 行 / 331 个分支未覆盖，其中 `AdvancedFlacEncoder`（59 行 / 32 分支）、`SeekableFileFlacInput`（16 行 / 2 分支）、`RandomAccessFileOutputStream`（14 行 / 2 分支）需真实文件、GUI 或高阶搜索，按既有「无真实文件、无设备」口径排除；其余约 225 行 / 295 分支集中在 `FlacDecoder`（52 行 / 33 分支）、`FrameDecoder`（42 行 / 68 分支）、`FrameEncoder`（36 行 / 22 分支）、`LinearPredictiveEncoder`（24 行 / 30 分支）、`FrameInfo`（22 行 / 36 分支）、`AbstractFlacLowLevelInput`（12 行 / 26 分支）与 `SubframeEncoder` / `RiceEncoder` / `FastDotProduct` / `StreamInfo` / `SeekTable` 的零散边界，全部无 `com.badlogic` / `org.lwjgl` / `java.awt` / `javax.swing` 导入，且 `desktop/test/` 已建立 `FlacTestSupport` 的 `BitOutputStream` → `FlacEncoder` → 字节数组 → `FlacDecoder` 内存链路、`FlacCodecRoundTripTest` 的六种样本往返、`FlacDecoderFailureContractTest` 的块拼装方式，以及 `FrameInfoContractTest` / `StreamInfoContractTest` / `SeekTableContractTest` / `BitOutputStreamContractTest` / `RiceEncoderContractTest` / `SubframeEncoderContractTest` 等 14 个测试文件的断言基建。用不同 `SearchOptions` 与常量/阶梯/固定种子样本可逐项断言 `FrameEncoder.computeBest` 与 `LinearPredictiveEncoder.computeBest` 的 LPC 搜索分派，用固定内存字节流可断言 `FlacDecoder` / `FrameDecoder` 的剩余失败等价类与低层输入边界，是本轮装配成本最低、模块轮转最自然的下一批。

## What Changes

- 在 `desktop/test/` 新增断言型回归单测，覆盖 `FrameEncoder` / `LinearPredictiveEncoder` 在合法与非法 `SearchOptions`、阶数上限与固定种子样本下的 size estimate、rice 参数、写出位流与英文失败原因，`FlacDecoder` 的元数据分派、音频块读取与 seek 边界，`FrameDecoder` 的非法子帧、CRC 不符、位深不符、输出数组越界与低层输入 EOF / 非字节对齐失败原因，以及 `FrameInfo` / `AbstractFlacLowLevelInput` / `RiceEncoder` / `FastDotProduct` / `StreamInfo` / `SeekTable` 的剩余边界；全部用固定内存字节数组与固定样本数组，不启动窗口、OpenGL 上下文、音频设备、真实端口，也不加载正版 War3 资产与真实文件。
- 复用 `desktop/build.gradle` 既有 JUnit 5 接线与 `desktop/test/` 内存装配基建，新增具名装配辅助类独立文件；不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 `coverageMinimums`、CI 步骤与 16 项门禁。
- 在 Debian 13 VM 实测 `./gradlew desktop:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `desktop-flac-remaining-regression-tests`：用内存字节流与固定样本验证 FLAC 编码器 LPC 搜索分派、解码器剩余失败等价类与帧头/位流/熵编码剩余边界的可观察结果和失败原因。

### Modified Capabilities

无。不改 `module-coverage-convergence`、`test-coverage-tracking` 与既有 `desktop-*-regression-tests` 的既有需求，六模块汇总口径、按模块下限与变更行门禁分母均不变。

## Impact

- 改动限于 `desktop/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
