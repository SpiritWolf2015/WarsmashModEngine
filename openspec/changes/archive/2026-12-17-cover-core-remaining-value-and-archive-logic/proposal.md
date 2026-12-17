# Proposal

## Why

`cover-core-mdlx-branch-and-units-logic` 已归档，`core` 行覆盖 12.11%（9985/82441）、分支 8.24%（2820/34222）；六模块含生成源码总行 19.28%（22864/118563）、总分支 13.56%，手写源码总行 18.12%（17429/96187）、总分支 12.95%。按 VM 上各模块 JaCoCo XML 复核剩余洼地：`desktop` 的 3642 未覆盖行集中在 `OpenALAudio` / `OggInputStream` / `OpenALMusic`（需音频设备）、`LwjglApplication` / `LwjglCanvas`（需窗口与显示上下文）、Swing 编辑器与 `io/nayuki/flac/app`（需真实文件与 GUI）；`desktop` 的 FLAC 编解码三包仅剩 314 行 / 331 分支，且 `AdvancedFlacEncoder`（59 行）、`SeekableFileFlacInput`（16 行）、`RandomAccessFileOutputStream`（14 行）与高阶 LPC 搜索需真实文件、GUI 或显著拉长单测耗时；`shared` 15773 未覆盖行中绝大多数是 protoc 生成的 `proto` / `proto/lobby` 包（手写口径 82.31%）；`server` 165 行、`fdfparser` 269 行分别需 `users.db` 文件副作用、真实端口与 ANTLR 生成源码；`jassparser` 剩余约 590 手写未覆盖行在上批已深挖。

`core` 内部仍是唯一有集中平台无关、低装配成本洼地的模块：排除 `parsers/jass`（10176 行）、`viewer5/handlers/w3x/ui`（6763 行）、`simulation`（6451 行）等按 `module-coverage-convergence` 主规格记为「高成本模块留待后续批次」的包后，`com/hiveworkshop/json`、`com/etheller/warsmash/units/custom`、`com/etheller/warsmash/units/manager`、`com/etheller/warsmash/units`、`mpq` / `mpq/compression`、`com/hiveworkshop/blizzard/casc/vfs`、`com/etheller/warsmash/parsers/w3x/objectdata` 八包共 2421 行 / 1842 个分支未覆盖，全部无 `com.badlogic` / `org.lwjgl` / `java.awt` / `javax.swing` 导入、无 `Gdx` / `CSimulation` 引用，且 `core/test/` 已建立 `JSONObjectTest` / `JSONArrayContractTest`、`War3ObjectDataChangesetTest` / `ObjectMapValueObjectContractTest`、`MutableObjectDataTest` / `MutableObjectDataMutableGameObjectTest` 与具名记录器、`MpqTableContractTest` / `CompressionContractTest`、`VirtualFileSystemPathConversionTest` 等内存装配基建。主导洼地 `JSONObject`（301 行 / 283 分支的序列化、构造、`wrap` / `similar` / `write`）、`JSONArray`（141 行 / 92 分支）、`War3ObjectDataChangeset`（246 行 / 264 分支的 `loadtable` / `saveTable` / `merge` / `renameids`）、`VirtualFileSystem`（173 行）、`MPQArchive`（145 行）、`MutableObjectData`（141 行）、`MutableObjectDataMutableGameObject`（134 行）、`WarcraftObject`（130 行）、`StandardObjectData`（128 行）、`Compression`（121 行）与 `HashedGameObject`（109 行）都可用固定内存字节数组、内存文本流与具名记录器逐项断言，是本轮可观察结果最明确、边际收益最高的下一批。

## What Changes

- 在 `core/test/` 新增断言型回归单测，覆盖 `JSONObject` / `JSONArray` 的序列化文本、缩进写出、构造入口、`wrap` / `similar` / `quote` / `valueToString` 与失败原因，`War3ObjectDataChangeset` 的内存小端流载入/写出/合并/重命名/变量类型分派，`MutableObjectData` / `MutableObjectDataMutableGameObject` / `WarcraftObject` / `HashedGameObject` / `Element` 的剩余字段与回调分支，`mpq` / `mpq/compression` 与 `VirtualFileSystem` 的剩余值对象与路径分派；全部用内存字节数组、内存文本流与固定输入，不启动窗口、OpenGL 上下文、音频设备、真实端口或 `CSimulation` 对局，不加载正版 War3 资产与真实文件。
- 复用 `core/build.gradle` 既有 JUnit 5 接线与 `core/test/` 内存装配基建，新增具名装配辅助类独立文件；不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 `coverageMinimums`、CI 步骤与 16 项门禁。
- 在 Debian 13 VM 实测 `./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `core-value-archive-regression-tests`：用内存字节流与文本流验证 core 剩余 JSON 值对象、对象数据变更集、可变单位数据、MPQ 压缩与 CASC 虚拟文件系统分支的可观察结果和失败原因。

### Modified Capabilities

无。不改 `module-coverage-convergence`、`test-coverage-tracking` 与既有 `core-*-regression-tests` 的既有需求，六模块汇总口径、按模块下限与变更行门禁分母均不变。

## Impact

- 改动限于 `core/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
