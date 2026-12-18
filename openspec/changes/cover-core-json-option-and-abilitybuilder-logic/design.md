# Design

## Context

见 `proposal.md` 的 Why：`cover-core-player-trigger-and-residual-value-logic` 归档后，复核 VM 最新 JaCoCo XML 与两套覆盖率命令，六模块含生成源码总行 22.35%（26494/118563）、总分支 16.55%（7897/47711），手写源码总行 21.89%（21059/96187）、总分支 16.63%（6441/38737）。逐模块含生成源码行/分支实测：`core` 16.46%（13570/82441）/ 12.33%（4220/34222）、`shared` 26.99%（5830/21603）/ 19.80%（1651/8337）、`server` 85.07%（940/1105）/ 79.39%（262/330）、`jassparser` 50.66%（3485/6879）/ 33.24%（743/2235）、`fdfparser` 83.07%（1320/1589）/ 72.55%（185/255）、`desktop` 27.27%（1349/4946）/ 35.85%（836/2332）；手写源码逐模块：`shared` 82.31%（1098/1334）/ 84.70%（310/366）、`server` 85.07%（940/1105）/ 79.39%（262/330）、`jassparser` 60.77%（3485/5735）/ 52.51%（743/1415）、`fdfparser` 98.56%（617/626）/ 97.22%（70/72）、`desktop` 27.27%（1349/4946）/ 35.85%（836/2332）。`coverageMinimums` 对 core 取 `8.8`，`COVERAGE_MIN` 为 5.2%，`changed-line-coverage-gate` 分母仍为 0/0 并 `SKIP`。六模块未覆盖行/分支为 `core` 68871/30002、`desktop` 3597/1496、`jassparser` 3394/1492（含 ANTLR 生成源码，手写口径 2250/672）、`server` 165/68、`shared` 236/56、`fdfparser` 269/70（含 ANTLR 生成源码，手写口径 9/2）。

按未覆盖行反查所属方法后，本批主选 7 组纯 Java 目标（约 600–700 行 / 300 分支）：

| 目标 | 未覆盖行/分支 | 主导未覆盖方法 | 装配评估 |
| --- | --- | --- | --- |
| `com/hiveworkshop/json` | 153/153 | `JSONObject.getAnnotation` / `getAnnotationDepth` / `write` / `optEnum` / `optNumber` / `optQuery` / `toMap` / `populateMap`；`JSONArray.optEnum` / `optNumber` / `similar` / `toString` / `optBoolean` / `optJSONArray` / `optJSONObject` | 低，已有 5 个 JSON 测试文件与固定内存输入 |
| `units/manager` | 144/166 | `readSLKTag*` 的 Data*/useSpecific 分派（约 57 行）、`getName` 10、`getFieldStringFromSLKs` 7、`getCode` 4；`copySelectedObjects` 9、`get` 6 | 中，需 ABILITIES 类型 fixture 与 meta `useSpecific` 字段 |
| `simulation/CGameplayConstants` | 89/24 | 构造器与字段访问（内存 DataTable） | 中 |
| `abilitybuilder/types/definitions/impl` | 91/54 | `CAbilityTypeDefinitionAbilityTemplateBuilder` 47/26、`CAbilityTypeDefinitionAbilityBuilder` 44/28 | 低到中 |
| `abilitybuilder/parser/template` | 78/21 | `StatBuffFromDataField` 68/20 | 中 |
| `parsers/jass` 文本生成 | 74/10 | `JassTextGeneratorImpl1` 61/10（14 个确定性文本生成方法）、`JassTextGeneratorType` 13/0 | 低 |
| `abilitybuilder/parser` | 121/0 | `AbilityBuilderConfiguration` 68/0、`AbilityBuilderParser` 25/0 | 低 |

视实测决定深度：`mpq/compression` 79/60（`blockDecompress2`、`sectorHuffmanExpand` / `sectorADPCMReconstruct` / `sectorExplode` / `sectorInflate`、`blockDecompress1`，需合法压缩字节块）；备选凑数面 `rendersim` 144/42、`combat/attacks/listeners` 106/8、`abilities/targeting` 83/10、`util` 73/41、`ui/dialog` 41/2、`camera` 53/14 的小值对象约 700 行 / 130 分支。第十批 13 包中其余残余（`parsers/w3x/objectdata` 82/66、`units` 85/93、`HashedGameObject.getName` 18 等）按 D1 记为第二梯队。

可单测性核对：`JassTextGeneratorImpl1` 的 14 个公开方法均为纯字符串生成与 `PrintWriter` 写出，无外部依赖；`AbilityBuilderConfiguration` / `StatBuffFromDataField` / 两个 definition 类是值对象与内存列表；`CGameplayConstants` 构造接受 `DataTable`，可用固定字段装配；`JSONObject` / `JSONArray` 的 option/写出/查询方法接受固定输入；`MutableObjectDataMutableGameObject.readSLKTag*` 的 Data* 分支需 `worldEditorDataType == ABILITIES`、meta 元素含 `field="data"` 与 `useSpecific` 列表，可用既有 `MutableObjectDataFixture` 派生装配；`MutableObjectData.copySelectedObjects` / `mergeChangset` 可用内存 changeset 与 `ObjectMap` 装配。

其余模块与高成本包：`core` 的 `parsers/jass`（10176 行）、`viewer5/handlers/w3x/ui`（6754 行）、`simulation`（6120 行）、`parsers/fdf`（1424 行的 `GameUI` / `GameUIInflatePart*`）按 `module-coverage-convergence` 主规格记为「高成本模块留待后续批次」；`parsers/jass` 其余 36 个干净文件为 `JassNative*` / `CommonEnvironmentInitPart3` 机械拆分零件，需 JASS 运行时与 CUnit/CSimulation；`viewer5/handlers/mdx` 的 `SdSequence` / `AnimatedObject` 经 `Sd` 依赖 `MdxModel` 图形上下文；`CUnitMethodsPart2`（153/574）需 `CUnit` 游戏状态；`parsers/jass/scope` 的 `CommonTriggerExecutionScope`（297/1）需 GameUI；`com/hiveworkshop/rms/parsers/mdlx` 剩余分支主要来自 `readMdl` 机械拆分遗留的 `throw new IllegalStateException("unreachable")` 死代码；`casc/{trash,storage,vfs}`、`MPQArchive` / `MpqDataSource` / `CascDataSource` 按既有「需真实文件路径、内存 `Storage` 桩与合法 TVFS 二进制根内容」口径排除。`desktop` 剩余需音频设备、LWJGL / Swing 窗口、`io/nayuki/flac/app` 的真实文件与 GUI，且 FLAC app/高阶编码路径已被 `cover-desktop-flac-remaining-logic` 列为 Non-Goals；`server` 剩余 165 行中 `InRAMUserManager` 走 `users.db` 文件副作用、`HostedGame` 走临时文件、main 与 bootstrap 走真实端口；`shared` 剩余主要是 protoc 生成源码与 `WarsmashServer` 的 UDP 端口；`jassparser` 主导剩余是 ANTLR 生成的 `JassParser.java`（1700 行），其余约 550 行已深挖；`fdfparser` 手写口径 98.56%。重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写、只读 git 查看与 `openspec validate` / `warsmash.py check` 等轻量门禁。

## Goals / Non-Goals

**Goals:**

- 在 `core/test/` 新增一批断言型、无设备、无窗口、无资产、无真实文件的 JSON 剩余 option/注解/写出方法、可变对象数据 SLK 标签分派、JASS 文本生成与 abilitybuilder 配置/模板值对象回归单测。
- 让 `core` 的覆盖数在六模块汇总与手写源码诊断视图下如实增长，两套分母同时实测并只报相对结论，行与分支增量比第十批更均衡。
- 保持 16 项门禁、8 维度、CI 步骤、`COVERAGE_MIN`、`coverageMinimums`、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不抬升 `core` 的按模块行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `parsers/fdf` 的 `GameUI` inflate 链、`casc` 存储层、`MPQArchive` / `MpqDataSource` / `CascDataSource` 的真实文件路径与 TVFS 二进制根路径，也不补 `parsers/jass` / `viewer5` / `simulation` 高成本模块与 `rms/parsers/mdlx` 机械拆分死代码；不重复前十批已覆盖的等价类。
- 不改生产 Java 源码，不加载正版 War3 资产与地图。

## Decisions

### D1：选 `core` 第十一批的具名可装配方法 + 文本生成/配置新面，而非继续值对象凑数或其他 Gradle 模块

按 VM 复核，第十批以值对象为主虽 +439 行但仅 +75 分支；而反查未覆盖行发现 `JSONObject` / `JSONArray` 的 option/注解/写出与 `MutableObjectDataMutableGameObject.readSLKTag*` 等具名方法分支密集且基建成熟，另有 `JassTextGeneratorImpl1` / abilitybuilder 配置值对象等此前十批从未选过的低装配成本新面。主选约 600–700 行 / 300 分支，是当前边际收益/装配成本比最合理、行与分支增量最均衡的下一批。替代方案：换到 `desktop`（需设备/GUI/真实文件）、`server`（`users.db` 与真实端口）、`shared`（生成源码与 UDP 端口）、`jassparser`（ANTLR 生成源码主导且已深挖）、`fdfparser`（手写 98.56%）；或继续 `core` 高成本包（需图形上下文、`CSimulation` 状态、真实文件或 TVFS 二进制根）。第十批其余残余（`objectdata` / `units` / `HashedGameObject.getName`）记为第二梯队；`mpq/compression` 与小值对象凑数面视实测决定深度。

### D2：只新增 `core/test/` 源码，复用既有测试接线与六模块汇总

`core/build.gradle` 已有 JUnit 5.10.2 的 `sourceSets.test.java.srcDirs` 与 `useJUnitPlatform()`；根 `build.gradle` 的 `allprojects` 已给 core 应用 jacoco，`coverageMinimums` 取 `8.8`；`tools/warsmash.py` 的 `COVERAGE_MODULES` 已含 core。替代方案：改接线、改模块清单或改阈值常量——都会改动版本化口径并需人拍板，本轮不做。

### D3：用固定输入 + 失败等价类断言，而不是只触达行或加载文件

JSON 侧：用固定 `Map` / `Collection` / `JSONPointer` / `Writer` / bean 输入断言 `getAnnotation` / `getAnnotationDepth`、`write` 的缩进与紧凑文本、`optEnum` / `optNumber` / `optQuery` / `toMap` / `populateMap` / `similar` 与英文失败原因。可变对象数据侧：用 ABILITIES 类型内存 fixture 与含 `useSpecific` 的 meta 元素断言 `readSLKTag*` 的 DataA/DataB 分派、`getFieldStringFromSLKs` 回退、`getCode` 与 `copySelectedObjects` / `mergeChangset` 的字段与通知。文本生成与配置侧：用固定键、类型与 `PrintWriter` 断言 `JassTextGeneratorImpl1` 的 14 个方法与 `AbilityBuilderConfiguration` / `StatBuffFromDataField` / 两个 definition 类 / `CGameplayConstants` 的字段往返、默认值与英文失败原因。替代方案：加载真实 `.w3x` 或正版资产——违反无文件副作用、无设备与可复现约束；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：两套分母实测，阈值常量全部不动

在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`core` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都保持不变、总行百分比变化只来自新增测试覆盖的行；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 core 仍取 8.8，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。替代方案：按实测抬升 core 下限——需人拍板，本轮不做；也不把门禁通过写成整体覆盖率达标。

### D5：不引入新依赖、新脚本与新门禁

JUnit 5.10.2 已是仓库版本化稳定线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内既有子命令上跑。新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写，具名装配辅助类独立文件以守 H1。

## Architecture Principles Compliance

本轮只新增测试源码，不改生产 Java：SRP（每个测试文件聚焦一个被测类或一组同契约方法）、OCP（复用既有 fixture 与具名装配辅助类，不改被测类）、LSP / DIP / ISP（断言走公开接口与内存实现，不引入新抽象）、LoD（只调用被测类公开方法与固定输入）、CARP（固定输入与具名记录器组合，不用继承桩）均不被破坏；正确性 > 可读性 > 为原则而抽象，项目级硬约束（H1/H2/H3/H4、2000/200 有效行、中文注释、增量格式 ratchet、20 Hz 锁步与渲染线程状态归属）不借原则放宽。

## Risks / Mitigations

- [等价类真红可能来自测试构造错误] → 逐条核对被测类公开契约与前十批 `cover-core-*-logic` 的断言口径，属构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按本轮「只新增测试源码」口径不改生产 Java。
- [ABILITIES 类型 fixture 与 `useSpecific` meta 装配不直观] → 复用既有 `MutableObjectDataFixture` 与 `RecordingMutableObjectDataChangeListener`，只在 VM 上实测，构造不出的分支如实留痕、不虚构通过结论。
- [JSON option/写出方法可能与既有 5 个 JSON 测试文件断言重叠] → 先复核既有测试覆盖的行为，只补未被断言的方法与失败原因，不写只触达行的空测试。
- [`mpq/compression` 与凑数面深度不确定] → 按主选批次先实测增量，再决定是否纳入，纳入时单独记录实测数值与相对结论。
- [增量格式 ratchet 与编码基线] → 每批同步到 VM 后跑 `python tools/checks/check_java_format.py --base` 与 `python tools/check_all.py`，续行不以字符串字面量开头、TAB 缩进、无未使用 import、`else` 与 `}` 同行。
