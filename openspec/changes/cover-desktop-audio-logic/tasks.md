# Tasks

## 1. 测试接线与基线实测

- [x] 1.1 在 `desktop/build.gradle` 末尾按 `core/build.gradle` 同形补 `sourceSets.test.java.srcDirs = ["test/"]`、`testImplementation` / `testRuntimeOnly` 的 JUnit 5.10.2 依赖与 `test { useJUnitPlatform() }`，不新增其它依赖、不改根 `build.gradle` 的 `coverageMinimums`；在 Debian 13 VM 用 `./gradlew desktop:test` 验证任务可执行且无测试时 SKIPPED/NO-SOURCE 不报错。
- [x] 1.2 把 `tools/warsmash.py` 的 `COVERAGE_MODULES` 扩为六模块（末尾加 `desktop`），不改 `COVERAGE_MIN`、`CHANGED_LINE_MIN`、`CHANGED_LINE_MIN_COVERABLE` 与生成源码排除清单；在 VM 用 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 记录五模块基线向六模块分母切换前的 covered/total 数值（desktop 尚无测试源码时 `jacocoTestReport` SKIPPED、`coverage` 报缺报告属预期中间态），desktop XML 产出与六模块汇总由 3.2 / 4.1 的构建与覆盖率实测一并验证。

## 2. WAV 容器读取断言回归

- [x] 2.1 在 `desktop/test/` 新增 `WavInputStream` 的内存装配测试：用固定字节数组构造 RIFF / WAVE / fmt / data 块，断言 `channels` / `sampleRate` / `dataRemaining`、分批 `read(byte[])` 的字节序列与 EOF，以及 data 块尾部附加字节不进入采样数据；不改生产 Java；用 `./gradlew desktop:test` 验证全绿。
- [x] 2.2 补非法输入等价类：缺少 RIFF / WAVE 标识、非 PCM 格式码、非 1 或 2 通道、非 16 位位深、缺少 fmt / data 块与截断块，逐项用 try/catch 断言英文失败原因；用 `./gradlew desktop:test`、`python tools/checks/check_java_format.py --base origin/main` 与 `python tools/check_all.py` 验证断言与增量格式门禁通过。

## 3. FLAC 元数据与样本往返断言回归

- [x] 3.1 在 `desktop/test/` 新增 FLAC 内存往返测试：`ByteArrayOutputStream` → `BitOutputStream` → `fLaC` 魔数 → `StreamInfo.write(true, out)` → `FlacEncoder` → `out.flush()` 生成字节数组，再由 `FlacDecoder` 读完元数据块并逐块读音频，断言流信息字段、块大小、各通道样本值与流末返回 0；用 `./gradlew desktop:test` 验证全绿。
- [x] 3.2 补 FLAC 失败等价类：magic 错误、首块非流信息、重复流信息、重复 seek table、元数据未读完就读音频，逐项断言可复现的英文异常原因；用 `./gradlew desktop:test`、`./gradlew build` 与 `python tools/check_all.py` 验证 16 checks 0 issues 且全项目构建成功。

## 4. 两套分母实测与中文文档同步

- [x] 4.1 在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`desktop` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都因新增 desktop 而变大、总行百分比的升降属新模块纳入与分母变化而非存量模块质量变化；确认 `COVERAGE_MIN` 与 desktop 按模块下限 0.0 未被改写，不虚构达标结论。
- [x] 4.2 更新 `docs/development/build-and-test.md` 的「测试现状」与「测试覆盖率」小节：desktop 已接入 JUnit 与本批无设备断言测试、六模块汇总口径、两套分母实测与「分母差异不是质量变化」、阈值待拍板状态，维护 `last_updated` 与四向 See also；验证 `python tools/checks/check_doc_links.py`、`check_encoding.py`、`check_script_conventions.py` 与 `python tools/check_all.py` 通过。

## 5. 集成验收与本地提交

- [x] 5.1 运行 `python tools/check_all.py`、`python tools/warsmash.py check` / `verify`、`./gradlew build`、`openspec validate --strict cover-desktop-audio-logic`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`，验证 16 checks 0 issues、build 成功、增量 ratchet 与提交信息门禁通过；用 `git diff --stat` 核对改动只含 `desktop/build.gradle`、`desktop/test/`、`tools/warsmash.py`、`docs/development/build-and-test.md` 与本 change 四件套，不含 `tools/checks/`、`.github/workflows/`、AOT 元数据与依赖版本线。
- [x] 5.2 按项目流程做本地提交并报告本地提交 hash（明确**未推送**），验证 `git status --short` 干净；归档前复核本 change 的 delta 与主 specs 的一致性。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
