# Tasks

## 1. 变更制品与选点复核

- [x] 1.1 新建 `cover-desktop-flac-codec-logic` 四件套：proposal / `specs/desktop-flac-codec-regression-tests/spec.md`（英文）/ design / tasks；在本机用 `openspec validate --strict cover-desktop-flac-codec-logic` 验证通过。
- [x] 1.2 在 VM 复核 `desktop` 的 JaCoCo XML 包级覆盖与源码导入，确认 `io/nayuki/flac/{common,decode,encode}` 的未覆盖行/分支数、平台无关性与既有 `desktop/test/` 装配基建，作为选点依据写入 design。

## 2. 帧头与元数据值对象断言回归

- [x] 2.1 新增具名内存装配辅助类与帧头往返测试：`FrameInfo.writeHeader` → `ByteArrayFlacInput` → `FrameInfo.readFrame`，断言块大小、采样率、采样深度、声道分配、采样偏移与 CRC-8 的各 code 分支及默认值；用 `./gradlew desktop:test` 验证全绿。
- [x] 2.2 新增 `StreamInfo` / `SeekTable` 测试：34 字节与 18 字节倍数固定载荷往返、写出字节数、`getMd5Hash` 的深度/通道/2048 样本缓冲边界，并逐项 try/catch 断言 `checkValues` / `checkFrame` / 顺序校验 / 非法长度的英文失败原因；用 `./gradlew desktop:test`、`python tools/checks/check_java_format.py --base origin/main` 验证断言与增量格式门禁通过。

## 3. 位流、熵编码与子帧编码断言回归

- [x] 3.1 新增 `BitOutputStream` / `AbstractFlacLowLevelInput` / `RiceEncoder` 测试：`writeInt` 各宽度、`alignToByte`、`getByteCount`、CRC-8/CRC-16，以及固定 `long[]` 的 `computeBestSizeAndOrder` → `encode` → `readRiceSignedInts` 往返；断言 size estimate、位位置与写出字节数。
- [x] 3.2 新增 `SearchOptions` / `SizeEstimate` / `ConstantEncoder` / `VerbatimEncoder` / `FixedPredictionEncoder` 测试：合法与非法参数等价类、size estimate 与写出字节数；再用常量、阶梯与固定种子样本配不同 `SearchOptions` 经 `FlacEncoder` → `FlacDecoder` 断言各通道样本逐项一致、块大小与流末返回 0；用 `./gradlew desktop:test`、`./gradlew build` 与 `python tools/check_all.py` 验证 16 checks 0 issues 且全项目构建成功。

## 4. 解码边界与失败等价类断言回归

- [x] 4.1 新增低层输入与帧解码失败测试：seek / 位位置 / 读取边界，以及非法 sync、reserved 位、非法 UTF-8 数、非法码字、CRC 不符、截断载荷与非法子帧的英文失败原因；补充 `FlacDecoder` 的 seek table / 未知元数据块分派与音频块 offset 边界，全部用固定内存字节数组，不启动窗口、设备、真实端口或加载资产。
- [x] 4.2 等价类真红逐条核对被测类公开契约：属测试构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按「只新增测试源码」口径不改生产 Java。用 `./gradlew desktop:test` 与 `python tools/check_all.py` 验证全绿。

## 5. 两套分母实测、文档同步与集成验收

- [x] 5.1 在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`desktop` 的行/分支覆盖数，明确两套分母保持六模块不变、总行百分比变化只来自新增测试覆盖的行；确认 `COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 desktop 仍取 0.0、`changed-line-coverage-gate` 仍 SKIP，不虚构达标结论。
- [x] 5.2 更新 `docs/development/build-and-test.md` 的「测试现状」与「测试覆盖率」小节：本批断言型测试范围、两套分母实测与「分母不变、只报相对结论」、阈值待拍板状态，维护 `last_updated` 与四向 See also；验证 `python tools/checks/check_doc_links.py`、`check_encoding.py`、`check_script_conventions.py` 与 `python tools/check_all.py` 通过。
- [x] 5.3 运行 `python tools/check_all.py`、`python tools/warsmash.py check` / `verify`、`./gradlew build`、`openspec validate --strict cover-desktop-flac-codec-logic`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`，验证 16 checks 0 issues、build 成功、增量 ratchet 与提交信息门禁通过；用 `git diff --stat` 核对改动只含 `desktop/test/`、`docs/development/build-and-test.md` 与本 change 四件套，不含 `tools/checks/`、`.github/workflows/`、构建接线、AOT 元数据与依赖版本线。
- [x] 5.4 按项目流程做本地提交并报告本地提交 hash（明确**未推送**），验证 `git status --short` 干净；归档前复核本 change 的 delta 与主 specs 的一致性。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
