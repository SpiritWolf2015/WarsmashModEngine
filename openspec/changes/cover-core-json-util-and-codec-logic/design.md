# Design

## Context

见 `proposal.md` 的 Why：`cover-desktop-flac-remaining-logic` 归档后六模块含生成源码总行 20.15%（23886/118563）、总分支 14.58%（6955/47711），手写源码总行 19.18%（18451/96187）、总分支 14.20%（5499/38737）。`core` 行 13.30%（10962/82441）、分支 9.58%（3278/34222）；`coverageMinimums` 对 core 取 `8.8`，`COVERAGE_MIN` 为 5.2%，`changed-line-coverage-gate` 分母仍为 0/0 并 `SKIP`。

在 VM 的 `core/build/reports/jacoco/test/jacocoTestReport.xml` 上按 `sourcefile` 复核，16 个低装配成本纯 Java 包共 2063 行 / 1469 个分支未覆盖（94 个文件）：

| 包 | 文件数 | 未覆盖行 | 未覆盖分支 |
| --- | --- | --- | --- |
| `com/hiveworkshop/json` | 13 | 376 | 336 |
| `com/etheller/warsmash/util` | 37 | 375 | 234 |
| `com/etheller/warsmash/units` | 11 | 258 | 247 |
| `com/etheller/warsmash/units/manager` | 5 | 195 | 215 |
| `mpq/compression/huffman` | 2 | 147 | 53 |
| `com/etheller/warsmash/parsers/w3x/objectdata` | 3 | 128 | 104 |
| `com/etheller/warsmash/units/collapsed` | 1 | 120 | 96 |
| `com/etheller/warsmash/parsers/w3x/unitsdoo` | 7 | 97 | 43 |
| `com/etheller/warsmash/parsers/w3x` | 1 | 89 | 10 |
| `com/etheller/warsmash/parsers/w3x/w3r` | 2 | 68 | 6 |
| `mpq/compression/pkware` | 2 | 64 | 27 |
| `mpq/compression/adpcm` | 2 | 45 | 40 |
| `com/etheller/warsmash/parsers/w3x/w3e` | 2 | 43 | 24 |
| `com/etheller/warsmash/parsers/w3x/doo` | 5 | 39 | 17 |
| `com/etheller/warsmash/parsers/w3x/wpm` | 1 | 16 | 3 |
| `com/etheller/warsmash/parsers/w3x/w3i` | 12 | 3 | 14 |

主导文件：`JSONObject`（250 行 / 249 分支）、`JSONArray`（107 / 69）、`MPQArchive`（145 / 80，排除：真实文件）、`Huffman`（约 100 行）、`RenderMathUtils`（52 / 35）、`Vector4`（33 / 49）、`Quadtree`（28 / 36）、`ImageUtils`（60 / 33）、`CollapsedObjectData`（120 / 96）。`com/etheller/warsmash/parsers/fdf`（1424 行 / 784 分支的 `GameUI` 与 `GameUIInflatePart*`）、`casc/{trash,storage,vfs}`（642 / 286）、`mpq` / `datasources`（518 / 273）按既有「需图形上下文、真实文件路径、内存 `Storage` 桩与合法 TVFS 二进制根内容」口径排除并如实留痕。

其余模块：`desktop` FLAC 三包上批已深挖，剩余高阶编码器需真实文件；`shared` 剩余主要是 protoc 生成源码（手写口径 82.31%）与 `WarsmashServer` 的 UDP 端口；`server` 165 行、`fdfparser` 269 行需 `users.db` 文件副作用、真实端口或 ANTLR 生成源码；`jassparser` 剩余约 438 手写行上批已深挖。重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写、只读 git 查看与 `openspec validate` / `warsmash.py check` 等轻量门禁。

## Goals / Non-Goals

**Goals:**

- 在 `core/test/` 新增一批断言型、无设备、无窗口、无资产、无真实文件的剩余 JSON / util / 压缩算法 / w3x 解析器逻辑回归单测。
- 让 `core` 的覆盖数在六模块汇总与手写源码诊断视图下如实增长，两套分母同时实测并只报相对结论。
- 保持 16 项门禁、8 维度、CI 步骤、`COVERAGE_MIN`、`coverageMinimums`、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不抬升 `core` 的按模块行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `parsers/fdf` 的 `GameUI` inflate 链、`casc` 存储层、`MPQArchive` / `MpqDataSource` / `CascDataSource` 的真实文件路径与 TVFS 二进制根路径，也不补 `parsers/jass` / `viewer5` / `simulation` 高成本模块。
- 不改生产 Java 源码，不加载正版 War3 资产与地图。

## Decisions

### D1：选 `core` 第七批的 16 个低装配成本纯 Java 包，而非继续设备依赖洼地

`core` 前六批已覆盖 MDLX 块、数据表、JSON、变更集、配置值对象、对象数据容器与解压分派，剩余主导洼地需图形上下文、`CSimulation` 状态、真实文件/TVFS 二进制根，或受 `readMdl` 机械拆分遗留的 `throw new IllegalStateException("unreachable")` 死代码阻断；但按包级复核仍有 16 个纯 Java 包共 2063 行 / 1469 分支未覆盖，且 `core/test/` 已有 `JSONObjectOptContractTest` / `JsonSerializationContractTest`、`CompressionContractTest` / `CompressionRemainingContractTest`、`War3MapW3eTest` / `War3MapW3iRoundTripTest` / `War3MapDooTest` / `War3MapUnitsDooTest` 等成熟的内存字节数组与文本流装配基建，是当前边际收益/装配成本比最合理的下一批。替代方案：重复收敛 `desktop` FLAC（上批已深挖，剩余 314 行中高阶编码器需真实文件）；`shared` / `server` / `fdfparser`（剩余行需真实端口、文件副作用或为生成源码）；`jassparser` 第二批深挖（剩余 438 手写行主导类上批已覆盖低垂果实）；`core` 高成本包（需图形上下文、真实文件或 TVFS 二进制根）。本轮主选与前六批不重叠的 JSON 转换、util 值对象、压缩算法与 w3x 小格式解析器，不重复既有断言。

### D2：只新增 `core/test/` 源码，复用既有测试接线与六模块汇总

`core/build.gradle` 已有 JUnit 5.10.2 的 `sourceSets.test.java.srcDirs` 与 `useJUnitPlatform()`；根 `build.gradle` 的 `allprojects` 已给 core 应用 jacoco，`coverageMinimums` 取 `8.8`；`tools/warsmash.py` 的 `COVERAGE_MODULES` 已含 core。替代方案：改接线、改模块清单或改阈值常量——都会改动版本化口径并需人拍板，本轮不做。

### D3：用内存往返 + 失败等价类断言，而不是只触达行或加载文件

JSON 侧：用固定 `Map` / `Collection` / `JSONTokener` / `JSONPointer` 输入断言 `accumulate` / `append` / `increment` / `putOnce` / `opt*` / `get*` / `query` / `toMap` / `similar` / `numberToString` / `testValidity` 与英文失败原因。util 侧：用固定数组与几何输入断言列表项显示/属性对象、`RenderMathUtils` / `Vector4` / `Quadtree` / `ImageUtils` 的边界。压缩算法侧：用固定内存字节数组断言 `Huffman` / `ADPCM` / `PKExploder` 的分派、解码结果与英文失败原因。w3x 侧：用内存字节块与 `MemoryDataSource` 断言 `War3Map` / `w3e` / `w3i` / `w3r` / `wpm` / `doo` / `unitsdoo` / `objectdata` 与 `units` / `units/manager` / `units/collapsed` 的剩余值对象分支。替代方案：加载真实 `.w3x` 文件或正版资产——违反无文件副作用、无设备与可复现约束；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：两套分母实测，阈值常量全部不动

在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`core` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都保持不变、总行百分比变化只来自新增测试覆盖的行；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 core 仍取 8.8，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。替代方案：按实测抬升 core 下限——需人拍板，本轮不做；也不把门禁通过写成整体覆盖率达标。

### D5：不引入新依赖、新脚本与新门禁

JUnit 5.10.2 已是仓库版本化稳定线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内既有子命令上跑。新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写，具名装配辅助类独立文件以守 H1。

## Risks / Mitigations

- [等价类真红可能来自测试构造错误] → 逐条核对被测类公开契约与前六批 `cover-core-*-logic` 的断言口径，属构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按本轮「只新增测试源码」口径不改生产 Java。
- [压缩算法与 w3x 二进制格式的固定输入难构造] → 复用既有 `CompressionContractTest` / `War3MapW3eTest` 的字节装配手法，只在 VM 上实测，构造不出的分支如实留痕、不虚构通过结论。
- [增量格式 ratchet 与编码基线] → 每批同步到 VM 后跑 `python tools/checks/check_java_format.py --base` 与 `python tools/check_all.py`，续行不以字符串字面量开头、TAB 缩进、无未使用 import。
