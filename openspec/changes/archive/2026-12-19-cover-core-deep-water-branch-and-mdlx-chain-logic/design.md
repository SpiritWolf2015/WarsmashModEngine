# Design

## Context

见 `proposal.md` 的 Why：`cover-core-casc-config-and-scattered-value-logic` 归档后，本机 HEAD `f803197b` 同步到 VM 并重建 git 基线，复核 VM 最新 JaCoCo XML 与两套覆盖率命令，六模块含生成源码总行 24.50%（29043/118563）、总分支 17.27%（8242/47711），`core` 行 19.55%（16119/82441）/ 分支 13.34%（4565/34222）。逐模块含生成源码行/分支实测：`shared` 26.99%（5830/21603）/ 19.80%（1651/8337）、`server` 85.07%（940/1105）/ 79.39%（262/330）、`jassparser` 50.66%（3485/6879）/ 33.24%（743/2235）、`fdfparser` 83.07%（1320/1589）/ 72.55%（185/255）、`desktop` 27.27%（1349/4946）/ 35.85%（836/2332）。`coverageMinimums` 对 core 取 `8.8`，`COVERAGE_MIN` 为 5.2%，`changed-line-coverage-gate` 分母仍为 0/0 并 `SKIP`。用「干净文件 + 未被既有 `core/test/` 文件引用 + 未覆盖行 ≥6」判据复核，得 177 个文件 / 3915 行 / 1972 个分支；低垂果实逐渐耗尽后按未覆盖行反查所属方法，本批主选四组约 140 行 / 140 分支：

| 目标 | 未覆盖行/分支 | 主导未覆盖方法或文件 | 装配评估 |
| --- | --- | --- | --- |
| `HashedGameObject` 本体名称链 | 50/58 | `getName` 的 code / EditorName / Editorname / BuffTip / Bufftip 回退、WESTRING 单词与词组、引号、WESTRING_UNKNOWN、campaign Propernames、EditorSuffix；`getFieldWithDefaultValue` 的 index clamp 与 NumberFormatException；`toString` | 中，需具名 `FixedHashedGameObject` 与 `FixedObjectData`（`DataTable.put` 只收 `Element`，故 code 回退需可存任意 `GameObject` 的桩），既有 `FixedLocalizedStringBundle` 可复用 |
| `WarcraftObject` 名称链残余 | 42/20 | `getName` 的 code 回退、WESTRING 词组、引号、campaign、后缀；`getLegacyName` / `getFieldAsList` 空分支 | 中，沿用既有 `WarcraftObjectRemainingContractTest` 的 `WarcraftData` / `WorldEditStrings` 内存装配 |
| `DataTable` 文本解析 | 78/85 | `readTXT` 的 BOM、注释、引号、列表、`canProduce`；`readSLK` 的 flipMode、引号、option skip、异常头 | 中，内存 `ByteArrayInputStream` 与固定 TXT/SLK 文本，既有 `StandardObjectDataInMemoryTest` 的 SYLK 载荷可复用 |
| MDLX 泛型对象与时间线/token 链 | 约 85/110 | `MdlxGenericObject` 的 `writeGenericHeader` / `isGeneric` / `getGenericByteLength` / `readMdx`；`MdlxAnimatedObject` 的 `writeTimelines` / `writeTimeline` / `getByteLength`；`WrappedMdlTokenIterator` 的属性写入与未知 token 返回 | 中，具名 `FixedMdlxGenericObject`、内存 `BinaryWriter` / `BinaryReader`、`MdlTokenOutputStream` / `MdlTokenInputStream` 与固定 `MdlxFloatTimeline` |
| 明确排除 | 约 3600/1700 | `LocalDataFiles`、`Storage`、`CascDataSource`、`MPQArchive`、`War3Map`、`SdSequence` / `AnimatedObject`、`CUnitMethodsPart2`、`CommonEnvironmentInitPart3`、`MakeMeTFTBeROC`、`parsers/jass` 的 `JassNative*` 拆分零件、`behaviors/build` 两个 Visitor | 需真实路径、TVFS 二进制根、图形上下文、`CSimulation` 状态、JASS 运行时或约 30 个能力类型，按既有口径排除 |

其余模块与高成本包：`desktop` 剩余需音频设备、LWJGL / Swing 窗口或真实文件；`server` 剩余走 `users.db`、临时文件与真实端口；`shared` 剩余主要是 protoc 生成源码与 UDP 端口；`jassparser` 主导剩余是 ANTLR 生成的 `JassParser.java`；`fdfparser` 手写口径 98.56%。重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写、只读 git 查看与 `openspec validate` 等轻量门禁。

## Goals / Non-Goals

**Goals:**

- 在 `core/test/` 新增一批断言型、无设备、无窗口、无资产、无真实文件的深水类名称链、文本解析等价类与 MDLX 时间线/token 分派回归单测。
- 让 `core` 的覆盖数在六模块汇总与手写源码诊断视图下如实增长，两套分母同时实测并只报相对结论；本批以分支深挖为主。
- 保持 16 项门禁、8 维度、CI 步骤、`COVERAGE_MIN`、`coverageMinimums`、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不抬升 `core` 的按模块行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `rms/parsers/mdlx` 拆分死代码、`MdxModel` 图形上下文链、`parsers/jass` 拆分零件、`CUnitMethodsPart2`、`GameUI` 链、真实文件路径与 TVFS 二进制根路径，也不补 `behaviors/build` 两个 Visitor 的高成本装配；不重复前十六批已覆盖的等价类。
- 不改生产 Java 源码，不加载正版 War3 资产与地图。

## Decisions

### D1：选 `core` 第十七批的深水具名方法与 MDLX 分派链，而非继续零散凑数或换其他 Gradle 模块

按 VM 复核，177 个从未被测试引用的干净文件里剩余多数是高成本包，而按未覆盖行反查所属方法可发现一批仍未装配的具名方法与分派分支；本批以分支深挖为主，约 140 行 / 140 分支。替代方案：换到 `desktop`（需设备/GUI/真实文件）、`server`（`users.db` 与真实端口）、`shared`（生成源码与 UDP 端口）、`jassparser`（ANTLR 生成源码主导且已深挖）、`fdfparser`（手写 98.56%）；或继续零散小值对象凑数（第十六批已把低成本面收口）。

### D2：只新增 `core/test/` 源码，复用既有测试接线与六模块汇总

`core/build.gradle` 已有 JUnit 5.10.2 的 `sourceSets.test.java.srcDirs` 与 `useJUnitPlatform()`；根 `build.gradle` 的 `allprojects` 已给 core 应用 jacoco，`coverageMinimums` 取 `8.8`；`tools/warsmash.py` 的 `COVERAGE_MODULES` 已含 core。替代方案：改接线、改模块清单或改阈值常量——都会改动版本化口径并需人拍板，本轮不做。

### D3：用具名装配辅助类与内存流断言，而不是只触达行或加载文件

名称链侧用 `FixedHashedGameObject`（不覆盖 `getName` 的 `HashedGameObject` 直接子类）、`FixedObjectData`（可存任意 `GameObject`）与既有 `FixedLocalizedStringBundle`；文本解析侧用内存 `ByteArrayInputStream` 与固定 TXT/SLK 文本；MDLX 侧用 `FixedMdlxGenericObject` 与内存 `BinaryWriter` / `BinaryReader` / `MdlTokenOutputStream` / `MdlTokenInputStream`。替代方案：加载真实 `.w3x` 或正版资产——违反无文件副作用、无设备与可复现约束；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：两套分母实测，阈值常量全部不动

在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`core` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都保持不变、总行百分比变化只来自新增测试覆盖的行；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 core 仍取 8.8，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。替代方案：按实测抬升 core 下限——需人拍板，本轮不做；也不把门禁通过写成整体覆盖率达标。

### D5：不引入新依赖、新脚本与新门禁

JUnit 5.10.2 已是仓库版本化稳定线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内既有子命令上跑。新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写，`else` 与 `}` 同行，续行不以字符串字面量开头，具名装配辅助类独立文件以守 H1。

## Architecture Principles Compliance

本轮只新增测试源码，不改生产 Java：SRP（每个测试文件聚焦一组同契约方法）、OCP（复用既有 fixture 与具名装配辅助类，不改被测类）、LSP / DIP / ISP（断言走公开接口与内存实现，不引入新抽象）、LoD（只调用被测类公开方法与固定输入）、CARP（固定输入与具名记录器组合，不用继承桩）均不被破坏；正确性 > 可读性 > 为原则而抽象，项目级硬约束（H1/H2/H3/H4、2000/200 有效行、中文注释、增量格式 ratchet、20 Hz 锁步与渲染线程状态归属）不借原则放宽。

## Risks / Mitigations

- [等价类真红可能来自测试构造错误] → 逐条核对被测类公开契约与前十六批 `cover-core-*-logic` 的断言口径，属构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按本轮「只新增测试源码」口径不改生产 Java。本批实测真红均为测试构造错误：`DataTable.put` 只接受 `Element` 故需 `FixedObjectData` 才能装配 code 回退、`readTXT` / `readSLK` 的 null 重载有歧义须显式转型 `(InputStream) null`、`InterpolationType` 无 `NONE` 值（改用 `DONT_INTERP`）、flipMode 的 `B;X3;Y2;` 载荷缺少行首标记使 `currentUnit` 为 null（按契约改为 try/catch 断言并留痕）。
- [机械拆分留下的两份平行 `getName` 实现] → 既有 `HashedGameObjectNameContractTest` 测的是覆盖 `getName` 的 `Element` 子类，本批用不覆盖该方法的具名子类测 `HashedGameObject` 本体；`WarcraftObject` 名称链同理用内存 `WarcraftData` 装配，不虚构通过结论。
- [SLK flipMode 复杂等价类可能拉长单测耗时] → 构造不出的布局如实留痕、用 try/catch 断言失败原因，不强造载荷。
- [WrappedMdlTokenIterator 的怪异 if 链] → 通过 `readMdlGeneric` / `MdlxGenericObjectIterable` 的公开链装配，只断言可观察的 objectId / parentId / flags 与未知 token 返回，不改写生产代码。
- [增量格式 ratchet 与编码基线] → 每批同步到 VM 后跑 `python tools/checks/check_java_format.py --base` 与 `python tools/check_all.py`，续行不以字符串字面量开头、TAB 缩进、`else` 与 `}` 同行、import 组内字典序、无未使用 import。
