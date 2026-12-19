# Design

## Context

见 `proposal.md` 的 Why：`cover-core-json-option-and-abilitybuilder-logic` 归档并推送后，本机 HEAD `fb06d7e4` 同步到 VM、归一化 LF 并重建 git 基线，复核 VM 最新 JaCoCo XML 与两套覆盖率命令，六模块含生成源码总行 22.64%（26845/118563）、总分支 16.74%（7987/47711），手写源码总行 22.26%（21410/96187）、总分支 16.86%（6531/38737）。逐模块含生成源码行/分支实测：`core` 16.89%（13921/82441）/ 12.59%（4310/34222）、`shared` 26.99%（5830/21603）/ 19.80%（1651/8337）、`server` 85.07%（940/1105）/ 79.39%（262/330）、`jassparser` 50.66%（3485/6879）/ 33.24%（743/2235）、`fdfparser` 83.07%（1320/1589）/ 72.55%（185/255）、`desktop` 27.27%（1349/4946）/ 35.85%（836/2332）；手写源码逐模块：`shared` 82.31%（1098/1334）/ 84.70%（310/366）、`jassparser` 60.77%（3485/5735）/ 52.51%（743/1415）、`fdfparser` 98.56%（617/626）/ 97.22%（70/72）。`coverageMinimums` 对 core 取 `8.8`，`COVERAGE_MIN` 为 5.2%，`changed-line-coverage-gate` 分母仍为 0/0 并 `SKIP`。

按未覆盖行反查所属方法后，本批主选 6 组纯 Java 目标（干净文件口径 22 包 / 211 文件 / 2216 行 / 1460 分支，主选约 900–1100 行 / 400 分支）：

| 目标 | 未覆盖行/分支 | 主导未覆盖方法或文件 | 装配评估 |
| --- | --- | --- | --- |
| 内存二进制格式链 | 189/97 | `rms/util/BinaryWriter` 25/9；`casc/storage/IndexFile` 56/10、`BankStream` 24/14；`mpq/compression/Compression` 79/60（`blockDecompress2` 11、`blockDecompress` 10、`sector*` 约 18） | 低到中，固定 `ByteBuffer` / 字节数组；已有 `BinaryReaderContractTest` 与 `CompressionContractTest` 装配手法 |
| 静态工具与适配器 | 138/77 | `gson/typeadapters/RuntimeTypeAdapterFactoryTypeAdapter` 29/14、`RuntimeTypeAdapterFactory` 9/8；`util/ListItemMapProperty` 19/8、`AbstractListItemProperty` 13/4；`orders/OrderIdUtils` 22/6、`OrderIds` 5/8 | 低，`Gson` 与内存表、静态映射即可 |
| 零散值对象与分派 | 约 700/130 | `abilities/targeting/AbilityTargetVisitorJass` 31/0、`state/FalseTimeOfDay` 14/2、`environment/IVec3` 14/0、`camera/PortraitCameraManager` 27/8、`ui/dialog/CScriptDialogButton` 12/0、`players/CPlayerUnitOrderListenerDelaying` 23/2、`rendersim/RenderSpellEffect` 54/28、`rendersim/ability/AbilityUI` 37/4、`combat/attacks/listeners` 若干 18–19 行结果类、`parsers/fdf/GameUIInflatePart14` 35/26、`viewer5/Emitter` 37/12、`SimpleScene` 36/20 | 低到中，多数为值对象与内存分派；需内存桩的视实测决定深度 |
| 深水残余具名方法 | 约 480/450 | `json/JSONObject` 104/110、`JSONArray` 22/21（`getAnnotationDepth` 10、`getAnnotation` 8、`write` 6、`populateMap` 3）；`units/HashedGameObject` 50/66（`getName` 22）；`units/manager/MutableObjectDataMutableGameObject` 48/84、 `MutableObjectData` 41/43 | 中，复用 5 个 JSON 测试文件与 `MutableObjectDataFixture` / `AbilitiesObjectDataFixture` |
| 常量与对象数据静态链 | 约 250/110 | `simulation/CGameplayConstants` 81/13（`getTableValue` 5 与剩余 getter）、`parsers/w3x/objectdata` 82/66 | 中，上批已有内存 Misc 表与 objectdata fixture |
| 备选凑数面 | 约 450/120 | `abilities/types/definitions/impl` 192/2、`abilities/types/impl` 163/0、`simulation/util` 214/8、`behaviors/build` 155/6 | 低分支价值，视实测决定是否纳入 |

可单测性核对：`BinaryWriter` 全部方法接受内存 `ByteBuffer` 与定长值，与既有 `BinaryReaderContractTest` 对称；`IndexFile` / `BankStream` 构造接受 `ByteBuffer`，可按固定页头、哈希块与 BLTE 内容装配，失败等价类给出英文异常原因；`RuntimeTypeAdapterFactory.of` / `registerSubtype` / `create` 接受 `Class` / `String` / `Gson` / `TypeToken`，可用内存 `Gson` 往返断言；`ListItemMapProperty` / `AbstractListItemProperty` 可用 `ListItemEnum`、内存 `DataSource` 与固定 rawValue 装配；`OrderIdUtils` 是静态双向映射，直接断言；`CGameplayConstants` 上批已示范内存 `DataTable` 装配，剩余 getter 可直接断言。

其余模块与高成本包：`core` 的 `parsers/jass` 36 个干净文件为 `JassNative*` / `CommonEnvironmentInitPart3` 机械拆分零件，需 JASS 运行时与 CUnit/CSimulation；`viewer5/handlers/mdx` 的 `SdSequence` / `AnimatedObject` 经 `Sd` 依赖 `MdxModel` 图形上下文；`CUnitMethodsPart2`（153/574）需 `CUnit` 游戏状态；`parsers/jass/scope` 的 `CommonTriggerExecutionScope`（297/1）需 GameUI；`com/hiveworkshop/rms/parsers/mdlx` 剩余分支主要来自 `readMdl` 机械拆分遗留的 `throw new IllegalStateException("unreachable")` 死代码；`mpq` 的 `MPQArchive` / `ArchivedFile` 与 `casc/{trash,vfs}` 按既有「需真实文件路径、内存 `Storage` 桩与合法 TVFS 二进制根内容」口径排除；`SequenceUtils.randomSequence` 需 `MdxComplexInstance` 模型实例。`desktop` 剩余需音频设备、LWJGL / Swing 窗口、`io/nayuki/flac/app` 的真实文件与 GUI；`server` 剩余走 `users.db`、临时文件与真实端口；`shared` 剩余主要是 protoc 生成源码与 UDP 端口；`jassparser` 主导剩余是 ANTLR 生成的 `JassParser.java`（1700 行），其余约 550 行已由两批深挖；`fdfparser` 手写口径 98.56%。重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写、只读 git 查看与 `openspec validate` 等轻量门禁。

## Goals / Non-Goals

**Goals:**

- 在 `core/test/` 新增一批断言型、无设备、无窗口、无资产、无真实文件的内存二进制格式、静态工具与适配器、零散值对象/分派及深水残余具名方法回归单测。
- 让 `core` 的覆盖数在六模块汇总与手写源码诊断视图下如实增长，两套分母同时实测并只报相对结论。
- 保持 16 项门禁、8 维度、CI 步骤、`COVERAGE_MIN`、`coverageMinimums`、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不抬升 `core` 的按模块行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `parsers/jass` 机械拆分零件、`viewer5/handlers/mdx` 的 `SdSequence` / `AnimatedObject`、`CUnitMethodsPart2`、`parsers/fdf` 的 `GameUI` inflate 链、`mpq` 存储层与 `casc/{trash,vfs}` 的真实文件路径与 TVFS 二进制根路径，也不补 `rms/parsers/mdlx` 机械拆分死代码；不重复前十一批已覆盖的等价类。
- 不改生产 Java 源码，不加载正版 War3 资产与地图。

## Decisions

### D1：选 `core` 第十二批的内存格式新面 + 深水残余具名方法，而非换其他 Gradle 模块

按 VM 复核，其他五模块剩余洼地均需设备、端口、文件副作用或为生成源码，且 `converge-*`、`cover-desktop-*`、`cover-jassparser-*` 批次已各自收敛过；`core` 仍有 22 包 / 211 个干净文件 / 2216 行 / 1460 分支是此前十一批从未选过的低装配成本面，其中内存二进制格式与静态工具/适配器的分支价值高于纯值对象凑数。主选约 900–1100 行 / 400 分支，是当前边际收益/装配成本比最合理的下一批。替代方案：换到 `desktop`（需设备/GUI/真实文件）、`server`（`users.db` 与真实端口）、`shared`（生成源码与 UDP 端口）、`jassparser`（ANTLR 生成源码主导且已深挖）、`fdfparser`（手写 98.56%）；或继续 `core` 高成本包（需图形上下文、`CSimulation` 状态、真实文件或 TVFS 二进制根）。

### D2：只新增 `core/test/` 源码，复用既有测试接线与六模块汇总

`core/build.gradle` 已有 JUnit 5.10.2 的 `sourceSets.test.java.srcDirs` 与 `useJUnitPlatform()`；根 `build.gradle` 的 `allprojects` 已给 core 应用 jacoco，`coverageMinimums` 取 `8.8`；`tools/warsmash.py` 的 `COVERAGE_MODULES` 已含 core。替代方案：改接线、改模块清单或改阈值常量——都会改动版本化口径并需人拍板，本轮不做。

### D3：用固定字节输入 + 失败等价类断言，而不是只触达行或加载文件

二进制格式侧：用固定 `ByteBuffer` / 字节数组断言 `BinaryWriter` 的定长与数组写出、`IndexFile` / `BankStream` 的解析结果、`Compression` 的英文失败原因。工具与适配器侧：用内存 `Gson`、`ListItemEnum`、静态映射与内存 `DataTable` 断言 `RuntimeTypeAdapterFactory`、`ListItemMapProperty`、`OrderIdUtils` 与 `CGameplayConstants` 的返回值。深水残余侧：复用既有 5 个 JSON 测试文件与 `MutableObjectDataFixture` / `AbilitiesObjectDataFixture`，只补未被断言的方法与失败原因。替代方案：加载真实 `.w3x` 或正版资产——违反无文件副作用、无设备与可复现约束；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：两套分母实测，阈值常量全部不动

在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`core` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都保持不变、总行百分比变化只来自新增测试覆盖的行；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 core 仍取 8.8，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。替代方案：按实测抬升 core 下限——需人拍板，本轮不做；也不把门禁通过写成整体覆盖率达标。

### D5：不引入新依赖、新脚本与新门禁

JUnit 5.10.2 与 Gson 已是仓库版本化线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内既有子命令上跑。新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写，具名装配辅助类独立文件以守 H1。

## Architecture Principles Compliance

本轮只新增测试源码，不改生产 Java：SRP（每个测试文件聚焦一个被测类或一组同契约方法）、OCP（复用既有 fixture 与具名装配辅助类，不改被测类）、LSP / DIP / ISP（断言走公开接口与内存实现，不引入新抽象）、LoD（只调用被测类公开方法与固定输入）、CARP（固定输入与具名记录器组合，不用继承桩）均不被破坏；正确性 > 可读性 > 为原则而抽象，项目级硬约束（H1/H2/H3/H4、2000/200 有效行、中文注释、增量格式 ratchet、20 Hz 锁步与渲染线程状态归属）不借原则放宽。

## Risks / Mitigations

- [等价类真红可能来自测试构造错误] → 逐条核对被测类公开契约与前十一批 `cover-core-*-logic` 的断言口径，属构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按本轮「只新增测试源码」口径不改生产 Java。
- [CASC 索引/BLTE 字节装配不直观] → 先复核 `IndexFile` / `BankStream` 构造对页头、哈希块与内容块的最低要求，只在 VM 上实测，构造不出的分支如实留痕、不虚构通过结论。
- [零散值对象与 `viewer5` 基础类可能需要 `ModelInstance` / `GameUI` 桩] → 按主选批次先实测增量，再决定是否纳入，纳入时单独记录实测数值与相对结论。
- [深水残余方法可能与既有 5 个 JSON 测试文件、2 个 MutableObjectData fixture 断言重叠] → 先复核既有测试覆盖的行为，只补未被断言的方法与失败原因，不写只触达行的空测试。
- [增量格式 ratchet 与编码基线] → 每批同步到 VM 后跑 `python tools/checks/check_java_format.py --base` 与 `python tools/check_all.py`，续行不以字符串字面量开头、TAB 缩进、无未使用 import、`else` 与 `}` 同行。
