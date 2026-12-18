# Proposal

## Why

`cover-desktop-flac-remaining-logic` 已归档，六模块含生成源码总行 20.15%（23886/118563）、总分支 14.58%（6955/47711），手写源码总行 19.18%（18451/96187）、总分支 14.20%（5499/38737）；`core` 行 13.30%（10962/82441）、分支 9.58%（3278/34222）。按 VM 上各模块 JaCoCo XML 复核剩余洼地：`core` 主导洼地 `parsers/jass`（10176 行）、`viewer5/handlers/w3x/ui`（6763 行）、`simulation`（6451 行）、`parsers/fdf`（1424 行的 `GameUI` / `GameUIInflatePart*`）按 `module-coverage-convergence` 主规格记为「高成本模块留待后续批次」；`com/hiveworkshop/rms/parsers/mdlx` 剩余分支主要来自 `readMdl` 机械拆分遗留的 `throw new IllegalStateException("unreachable")` 死代码；`VirtualFileSystem` / `LocalDataFiles` / `Storage` / `CascDataSource` / `MpqDataSource` / `MPQArchive` 需真实文件路径、内存 `Storage` 桩与合法 TVFS 二进制根内容。`desktop` FLAC 三包上批已深挖且剩余高阶编码器需真实文件；`shared` 15773 未覆盖行绝大多数是 protoc 生成的 `proto` / `proto/lobby` 包（手写口径 82.31%）；`server` 165 行、`fdfparser` 269 行需文件副作用、端口或 ANTLR 生成源码；`jassparser` 剩余约 438 手写行上批已深挖，主导类需高成本装配。

`core` 内部仍有 16 个低装配成本纯 Java 包共 2063 行 / 1469 个分支未覆盖（94 个源码文件，无 `com.badlogic` / `org.lwjgl` / `java.awt` / `javax.swing` 导入与 `Gdx` / `CSimulation` 引用）：`com/hiveworkshop/json` 376/336、`com/etheller/warsmash/util` 375/234、`com/etheller/warsmash/units` 258/247、`units/manager` 195/215、`mpq/compression/huffman` 147/53、`parsers/w3x/objectdata` 128/104、`units/collapsed` 120/96、`parsers/w3x/unitsdoo` 97/43、`parsers/w3x` 89/10、`parsers/w3x/w3r` 68/6、`mpq/compression/pkware` 64/27、`mpq/compression/adpcm` 45/40、`parsers/w3x/w3e` 43/24、`parsers/w3x/doo` 39/17、`parsers/w3x/wpm` 16/3、`parsers/w3x/w3i` 3/14。这些包与前六批已覆盖的 MDLX 块、配置值对象、对象数据容器和标准变体不重叠，且 `core/test/` 已有 `JSONObjectOptContractTest` / `JsonSerializationContractTest`、`RenderMathUtils` / `Quadtree` / `ImageUtils` 边界、`CompressionContractTest` / `CompressionRemainingContractTest`、`War3MapW3eTest` / `War3MapW3iRoundTripTest` / `War3MapDooTest` / `War3MapUnitsDooTest` 等成熟的内存字节数组与内存文本流装配基建。用固定内存输入逐项断言 JSONObject / JSONArray 剩余转换、util 值对象与数学边界、Huffman / ADPCM / PKExploder 压缩算法分派、w3x 小格式解析器剩余分支，是本轮装配成本最低、覆盖增量最明显的下一批。

## What Changes

- 在 `core/test/` 新增断言型回归单测，覆盖 `JSONObject` / `JSONArray` 的累积/追加/递增/查询/指针/类型化 option 与英文失败原因，`com/etheller/warsmash/util` 的列表项值对象、`RenderMathUtils` / `Vector4` / `Quadtree` / `ImageUtils` 剩余边界，`mpq/compression/{huffman,adpcm,pkware}` 的解码分派与失败原因，`parsers/w3x` 小格式解析器与 `units` / `units/manager` / `units/collapsed` 的剩余值对象分支；全部用固定内存字节数组、内存文本流与固定输入，不启动窗口、OpenGL 上下文、音频设备、真实端口或 `CSimulation` 对局，不加载正版 War3 资产与真实文件。
- 复用 `core/build.gradle` 既有 JUnit 5 接线与 `core/test/` 内存装配基建，新增具名装配辅助类独立文件；不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 `coverageMinimums`、CI 步骤与 16 项门禁。
- 在 Debian 13 VM 实测 `./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `core-json-util-codec-regression-tests`：用内存字节数组与固定输入验证 `core` 剩余 JSON 转换、util 值对象、压缩算法分派与 w3x 小格式解析器的可观察结果和失败原因。

### Modified Capabilities

无。不改 `module-coverage-convergence`、`test-coverage-tracking` 与既有 `core-*-regression-tests` 的既有需求，六模块汇总口径、按模块下限与变更行门禁分母均不变。

## Impact

- 改动限于 `core/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
