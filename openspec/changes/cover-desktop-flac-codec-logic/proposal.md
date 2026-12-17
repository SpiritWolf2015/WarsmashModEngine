# Proposal

## Why

`cover-desktop-audio-logic` 已归档，`desktop` 接入 JUnit 后行覆盖 19.33%（956/4946）、分支 531/2332；按 VM 上 `desktop` 的 JaCoCo XML 复核，`io/nayuki/flac/common`（204/350 行、95/262 分支）、`io/nayuki/flac/decode`（301/513 行、171/356 分支）、`io/nayuki/flac/encode`（396/700 行、226/484 分支）三个包共 26 个文件、1563 行纯 Java，无 `com.badlogic` / `org.lwjgl` / `java.awt` / `javax.swing` 导入，仍有 662 行与 610 个分支未覆盖，是当前最集中、装配成本最低的平台无关洼地。其余零覆盖包（`com/etheller/warsmash/audio`、`com/etheller/warsmash/desktop` 与 Swing 编辑器各包）需要音频设备、窗口或显示上下文；`core` 剩余主导洼地 `parsers/jass` 与 `viewer5/handlers/w3x/ui` 按 `module-coverage-convergence` 主规格记为「高成本模块留待后续批次」。`shared` / `server` / `jassparser` / `fdfparser` 已各自收敛过并抬过下限，边际收益低于续做刚接入的模块。

## What Changes

- 在 `desktop/test/` 新增断言型回归单测，覆盖 FLAC 帧头与流信息值对象的编码/解析往返、`checkValues` 与 `checkFrame` 的失败原因、seek table 的解析/写出/顺序校验、UTF-8 变长整数与 CRC、位流的读写与 Rice 熵编码往返、各子帧编码器与搜索选项的合法/非法参数，以及解码器帧头、非法子帧、元数据分派与低层输入边界的英文失败原因；全部用固定内存字节数组与固定样本数组，不启动窗口、OpenGL 上下文、音频设备、真实端口，也不加载正版 War3 资产与真实文件。
- 复用 `desktop/build.gradle` 既有 JUnit 5 接线与 `desktop/test/` 内存装配基建，新增具名装配辅助类独立文件，不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 CI 步骤与 16 项门禁。
- 在 Debian 13 VM 实测 `./gradlew desktop:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `desktop-flac-codec-regression-tests`：用确定性内存输入验证 FLAC 帧头、元数据、位流、熵编码、子帧编码与解码边界的可观察结果和失败原因。

### Modified Capabilities

无。上一批已把 `desktop` 纳入 `test-coverage-tracking` 的六模块汇总，本批不改汇总口径、不新增正数下限。

## Impact

- 改动限于 `desktop/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
