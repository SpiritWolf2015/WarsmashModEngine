# Design

## Context

见 `proposal.md` 的 Why：`cover-core-json-util-and-codec-logic` 归档后六模块含生成源码总行 20.87%（24740/118563）、总分支 15.58%（7432/47711），手写源码总行 20.07%（19305/96187）、总分支 15.43%（5976/38737）。逐模块含生成源码行/分支实测：`core` 14.33%（11816/82441）/ 10.97%（3755/34222）、`shared` 26.99%（5830/21603）/ 19.80%（1651/8337）、`server` 85.07%（940/1105）/ 79.39%（262/330）、`jassparser` 50.66%（3485/6879）/ 33.24%（743/2235）、`fdfparser` 83.07%（1320/1589）/ 72.55%（185/255）、`desktop` 27.27%（1349/4946）/ 35.85%（836/2332）；手写源码逐模块：`shared` 82.31%（1098/1334）/ 84.70%（310/366）、`server` 85.07%（940/1105）/ 79.39%（262/330）、`jassparser` 60.77%（3485/5735）/ 52.51%（743/1415）、`fdfparser` 98.56%（617/626）/ 97.22%（70/72）、`desktop` 27.27%（1349/4946）/ 35.85%（836/2332）。`coverageMinimums` 对 core 取 `8.8`，`COVERAGE_MIN` 为 5.2%，`changed-line-coverage-gate` 分母仍为 0/0 并 `SKIP`。

在 VM 的 `core/build/reports/jacoco/test/jacocoTestReport.xml` 上按 `package` 与 `sourcefile` 复核，本批 12 个低装配成本纯 Java 包共 1543 行 / 1043 个分支未覆盖（110 个文件）：

| 包 | 文件数 | 未覆盖行 | 未覆盖分支 |
| --- | --- | --- | --- |
| `com/etheller/warsmash/units` | 11 | 244 | 239 |
| `com/etheller/warsmash/util` | 37 | 243 | 157 |
| `com/etheller/warsmash/units/manager` | 5 | 195 | 215 |
| `com/etheller/warsmash/viewer5/handlers/w3x/simulation/trigger/enumtypes` | 18 | 187 | 12 |
| `com/hiveworkshop/json` | 13 | 153 | 153 |
| `com/etheller/warsmash/parsers/w3x/objectdata` | 3 | 128 | 104 |
| `com/etheller/warsmash/parsers/w3x/unitsdoo` | 7 | 97 | 43 |
| `mpq/compression` | 2 | 80 | 61 |
| `com/etheller/warsmash/viewer5/handlers/w3x/simulation/config` | 5 | 78 | 11 |
| `com/hiveworkshop/rms/util` | 3 | 63 | 23 |
| `com/etheller/warsmash/parsers/w3x/doo` | 5 | 39 | 17 |
| `mpq/util` | 1 | 36 | 8 |

主导文件：`MutableObjectDataMutableGameObject`（127 行 / 147 分支，194/321 已覆盖）、`MutableObjectData`（67 / 68，231/298）、`HashedGameObject`（60 / 71，116/176）、`JSONObject`（109 / 114，567/676）、`Compression`（80 / 61，100/180）、`Cryption`（36 / 8，20/56）、`BinaryReader`（38 / 14，35/73）、`Unit`（42 / 35，159/201）、`Warcraft3MapObjectData` 与 `Warcraft3MapRuntimeObjectData`（各 41 / 33）、`War3MapDoo`（34 / 13，14/48）、`War3MapConfig`（34 / 8）、`CBasePlayer`（32 / 3），以及 `viewer5/handlers/w3x` 内的 `Variations`（140 / 4，0/140）、`SecondaryTag`（68 / 10，0/68）与 trigger 枚举 18 个小类（合计 187 / 12）。上批 design 的 16 包表格逐项对比显示：`units` / `units/manager` / `parsers/w3x/objectdata` / `parsers/w3x/unitsdoo` / `parsers/w3x/doo` 共 703 行 / 618 分支未覆盖数与上批完全一致，是本批最明确的零增量遗留洼地；JSON / util / 压缩三处则是上批深挖后的残余分支，按公开契约补不同等价类，不重复既有断言。

其余模块：`core` 的 `parsers/jass`（10176 行）、`viewer5/handlers/w3x/ui`（6754 行）、`simulation`（6120 行）、`parsers/fdf`（1424 行的 `GameUI` / `GameUIInflatePart*`）按 `module-coverage-convergence` 主规格记为「高成本模块留待后续批次」；`casc/{trash,storage,vfs}`（约 2800 行）、`mpq` / `datasources` 按既有「需真实文件路径、内存 `Storage` 桩与合法 TVFS 二进制根内容」口径排除；`com/hiveworkshop/rms/parsers/mdlx` 剩余分支主要来自 `readMdl` 机械拆分遗留的 `throw new IllegalStateException("unreachable")` 死代码。`desktop` 剩余 `io/nayuki/flac/app` CLI/GUI 入口、`AdvancedFlacEncoder` / `SeekableFileFlacInput` / `RandomAccessFileOutputStream` 高阶路径与音频 / LWJGL / Swing 包需真实文件、GUI 或设备，且已被 `cover-desktop-flac-remaining-logic` 列为 Non-Goals；`server` 剩余 165 行中 `InRAMUserManager` 走 `users.db` 文件副作用、`HostedGame` 走临时文件、main 与 bootstrap 走真实端口；`shared` 剩余主要是 protoc 生成源码与 `WarsmashServer` 的 UDP 端口；`jassparser` 主导剩余是 ANTLR 生成的 `JassParser.java`（1700 行）且其余约 550 行上批已深挖；`fdfparser` 手写口径 98.56%。重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写、只读 git 查看与 `openspec validate` / `warsmash.py check` 等轻量门禁。

## Goals / Non-Goals

**Goals:**

- 在 `core/test/` 新增一批断言型、无设备、无窗口、无资产、无真实文件的单位数据容器、对象数据变更集、w3x 小格式剩余字段、静态工具与配置/枚举值对象回归单测。
- 让 `core` 的覆盖数在六模块汇总与手写源码诊断视图下如实增长，两套分母同时实测并只报相对结论。
- 保持 16 项门禁、8 维度、CI 步骤、`COVERAGE_MIN`、`coverageMinimums`、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不抬升 `core` 的按模块行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `parsers/fdf` 的 `GameUI` inflate 链、`casc` 存储层、`MPQArchive` / `MpqDataSource` / `CascDataSource` 的真实文件路径与 TVFS 二进制根路径，也不补 `parsers/jass` / `viewer5` / `simulation` 高成本模块；不重复上批 7 个测试文件已覆盖的 JSON 转换、util 值对象、Huffman / ADPCM / PKExploder 与 w3x 小端往返等价类。
- 不改生产 Java 源码，不加载正版 War3 资产与地图。

## Decisions

### D1：选 `core` 第八批的上批遗留五包与同口径静态工具包，而非换到其他 Gradle 模块

按 VM 复核，上批 16 个候选包中五个包的未覆盖数逐项未变，共 703 行 / 618 分支仍是零增量洼地；再叠加同口径的 `com/hiveworkshop/rms/util`、`mpq/util`、`simulation/config`、`simulation/trigger/enumtypes`、`Variations` / `SecondaryTag` 静态常量与上批 JSON / util / 压缩残余，共 1543 行 / 1043 分支，且 `core/test/` 已有 `MutableObjectDataTest`、`DataTableTest` / `ElementTest`、`War3MapDooTest` / `War3MapUnitsDooTest`、`Warcraft3MapRuntimeObjectDataTest`、`War3MapConfigTest`、`CompressionContractTest` 等成熟的内存装配基建，是当前边际收益/装配成本比最合理的下一批。替代方案：换到 `desktop`（剩余需真实文件、GUI 或设备）、`server`（`users.db` 文件副作用与真实端口）、`shared`（生成源码与 UDP 端口）、`jassparser`（ANTLR 生成源码主导且上批已深挖）、`fdfparser`（手写口径 98.56%）；或继续 `core` 高成本包（需图形上下文、`CSimulation` 状态、真实文件或 TVFS 二进制根）。本轮主选与上批断言不重叠的遗留值对象、变更集分派、小格式剩余字段与静态工具/枚举确定值。

### D2：只新增 `core/test/` 源码，复用既有测试接线与六模块汇总

`core/build.gradle` 已有 JUnit 5.10.2 的 `sourceSets.test.java.srcDirs` 与 `useJUnitPlatform()`；根 `build.gradle` 的 `allprojects` 已给 core 应用 jacoco，`coverageMinimums` 取 `8.8`；`tools/warsmash.py` 的 `COVERAGE_MODULES` 已含 core。替代方案：改接线、改模块清单或改阈值常量——都会改动版本化口径并需人拍板，本轮不做。

### D3：用内存往返 + 失败等价类断言，而不是只触达行或加载文件

单位数据侧：用固定 `DataTable` / `Element` / `War3ID` 与内存变更集输入断言 `HashedGameObject` 字段、`MutableObjectData` 与 `MutableObjectDataMutableGameObject` 的变更通知、继承与英文失败原因。对象数据与小格式侧：用内存字节块与 `MemoryDataSource` 断言 `Warcraft3MapObjectData` / `Warcraft3MapRuntimeObjectData`、`Unit`、`War3MapDoo` 的字段往返、默认值、写出字节数与失败等价类。静态工具侧：用固定 `ByteBuffer` / 字节数组 / 掩码断言 `BinaryReader` 的读取边界、`Cryption.HashString` / `cryptData` 的确定值与 `Compression` 掩码分派；配置与枚举侧：断言 `War3MapConfig` / `CBasePlayer` 字段、trigger 枚举的 `values` / 转换、`Variations` 常量表与 `SecondaryTag` 枚举的确定值。替代方案：加载真实 `.w3x` 文件或正版资产——违反无文件副作用、无设备与可复现约束；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：两套分母实测，阈值常量全部不动

在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`core` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都保持不变、总行百分比变化只来自新增测试覆盖的行；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 core 仍取 8.8，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。替代方案：按实测抬升 core 下限——需人拍板，本轮不做；也不把门禁通过写成整体覆盖率达标。

### D5：不引入新依赖、新脚本与新门禁

JUnit 5.10.2 已是仓库版本化稳定线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内既有子命令上跑。新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写，具名装配辅助类独立文件以守 H1。

## Architecture Principles Compliance

本轮只新增测试源码，不改生产 Java：SRP（每个测试文件聚焦一个被测类或一组同契约类）、OCP（复用既有 `MemoryDataSource` 与具名装配辅助类，不改被测类）、LSP / DIP / ISP（断言走公开接口与内存实现，不引入新抽象）、LoD（只调用被测类公开方法与固定输入）、CARP（固定输入与具名记录器组合，不用继承桩）均不被破坏；正确性 > 可读性 > 为原则而抽象，项目级硬约束（H1/H2/H3/H4、2000/200 有效行、中文注释、增量格式 ratchet、20 Hz 锁步与渲染线程状态归属）不借原则放宽。

## Risks / Mitigations

- [等价类真红可能来自测试构造错误] → 逐条核对被测类公开契约与前七批 `cover-core-*-logic` 的断言口径，属构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按本轮「只新增测试源码」口径不改生产 Java。
- [可变对象数据与对象数据变更集的构造入口依赖具体容器类型] → 复用既有 `MutableObjectDataTest` / `Warcraft3MapRuntimeObjectDataTest` 的装配手法，只在 VM 上实测，构造不出的分支如实留痕、不虚构通过结论。
- [静态工具与枚举类可能只需加载即可覆盖] → 仍按「断言确定值」口径写断言，不写只触达行的空测试；纯静态初始化块用常量表映射值逐项断言。
- [增量格式 ratchet 与编码基线] → 每批同步到 VM 后跑 `python tools/checks/check_java_format.py --base` 与 `python tools/check_all.py`，续行不以字符串字面量开头、TAB 缩进、无未使用 import。
