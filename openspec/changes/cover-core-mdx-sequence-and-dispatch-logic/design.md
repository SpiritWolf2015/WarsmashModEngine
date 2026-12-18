# Design

## Context

见 `proposal.md` 的 Why：`cover-core-unitdata-and-static-utility-logic` 归档后六模块含生成源码总行 21.40%（25372/118563）、总分支 15.83%（7554/47711），手写源码总行 20.73%（19937/96187）、总分支 15.74%（6098/38737）。逐模块含生成源码行/分支实测：`core` 15.10%（12448/82441）/ 11.33%（3877/34222）、`shared` 26.99%（5830/21603）/ 19.80%（1651/8337）、`server` 85.07%（940/1105）/ 79.39%（262/330）、`jassparser` 50.66%（3485/6879）/ 33.24%（743/2235）、`fdfparser` 83.07%（1320/1589）/ 72.55%（185/255）、`desktop` 27.27%（1349/4946）/ 35.85%（836/2332）；手写源码逐模块：`shared` 82.31%（1098/1334）/ 84.70%（310/366）、`server` 85.07%（940/1105）/ 79.39%（262/330）、`jassparser` 60.77%（3485/5735）/ 52.51%（743/1415）、`fdfparser` 98.56%（617/626）/ 97.22%（70/72）、`desktop` 27.27%（1349/4946）/ 35.85%（836/2332）。`coverageMinimums` 对 core 取 `8.8`，`COVERAGE_MIN` 为 5.2%，`changed-line-coverage-gate` 分母仍为 0/0 并 `SKIP`。六模块未覆盖行/分支总数为 `core` 69993/30345、`desktop` 3597/1496、`jassparser` 2250/672、`server` 165/68、`shared` 236/56、`fdfparser` 9/2。

在 VM 的 `core/build/reports/jacoco/test/jacocoTestReport.xml` 上按 `package` 与 `sourcefile` 复核，并按「源码无 `com.badlogic` / `org.lwjgl` / `java.awt` / `javax.swing` / `Gdx` / `CSimulation` / 真实文件/GL 依赖」筛出干净文件，本批主选 6 个包约 1872 行 / 872 个分支：

| 包 | 干净文件 | 未覆盖行 | 未覆盖分支 | 主导文件 |
| --- | --- | --- | --- | --- |
| `viewer5/handlers/mdx` | 47/82 | 973 | 386 | `SdSequence` 114/84、`Sd` 78/22、`SetupGroups` 75/50、`AnimatedObject` 67/44、`GenericObject` 66/40、`Sequence` 44/14 |
| `viewer5/handlers/w3x` | 20/55 | 329 | 154 | `SequenceUtils` 173/102、`SecondaryTagSequenceComparator` 18/8 |
| `mpq`（排除 `MPQArchive`） | 10/10 | 146 | 94 | `ArchivedFile` 61/52、`ArchivedFileStream` 56/20、`ArchivedFileExtractor` 29/22 |
| `camera` | 7/9 | 154 | 60 | `CameraSetup` 73/44、`CameraPreset` 29/8 |
| `simulation/data` | 6/42 | 141 | 56 | `CUpgradeData` 110/46、`CUnitRace` 18/4 |
| `simulation/combat` | 10/10 | 129 | 122 | `CTargetType` 80/110、`CWeaponType` 20/4 |

备选凑数面：`simulation/util` 214/8（26/29 干净文件，`MeleeUIAbilityActivationReceiver` 39/0 等转发类）与 `simulation/abilities/types/impl` 282/0（31/68 干净文件，各 `CAbilityType*LevelData` 16~22 行），分支价值低但装配成本极低，视实测决定深度。上批 12 包残余 1127 行 / 936 分支（`units` 234/229、`util` 243/157、`units/manager` 172/194、`com/hiveworkshop/json` 153/153、`parsers/w3x/objectdata` 128/104、`mpq/compression` 80/61 等）主导为更隐蔽等价类与 `load` 静态链，按 D1 记为第二梯队。

可单测性核对：`Sequence` 的公开构造接受内存 `MdlxSequence`（`Bounds.fromExtents` 为纯 Java），`getName` / `getInterval` / `getMoveSpeed` / `getFlags` / `getRarity` / `getSyncPoint` 与静态 `populateTags` / `any` / `anySecondary` 可直接断言；`Sd` 的 `forcedInterpMap` / `defVals` 静态表、`SdSequence` 构造接受内存 `MdlxTimeline` 与 `SdArrayDescriptor`，`AnimatedObject` / `GenericObject` 接受可为 null 的 `MdxModel` 与内存 `MdlxAnimatedObject`；`SequenceUtils.filterSequences` / `selectSequence` / `matchCount` 只依赖 `Sequence` 与 `EnumSet` 标签；`CTargetType.parseTargetType` / `parseTargetTypeSet` 是纯静态字符串解析（110 个未覆盖分支集中于此）；`CameraSetup` / `CUpgradeData` / `ArchivedFile` 可用固定字段与内存 `ByteBuffer` 装配。

其余模块：`core` 的 `parsers/jass`（10176 行）、`viewer5/handlers/w3x/ui`（6754 行）、`simulation`（6120 行）、`parsers/fdf`（1424 行的 `GameUI` / `GameUIInflatePart*`）按 `module-coverage-convergence` 主规格记为「高成本模块留待后续批次」；`casc/{trash,storage,vfs}`、`MPQArchive` / `MpqDataSource` / `CascDataSource` 按既有「需真实文件路径、内存 `Storage` 桩与合法 TVFS 二进制根内容」口径排除；`com/hiveworkshop/rms/parsers/mdlx` 剩余分支主要来自 `readMdl` 机械拆分遗留的 `throw new IllegalStateException("unreachable")` 死代码；`viewer5` 与 `simulation` 的 dirty 文件需 `ModelViewer` / `ModelInstance` 图形上下文。`desktop` 剩余需音频设备、LWJGL / Swing 窗口、`io/nayuki/flac/app` 的真实文件与 GUI，且 FLAC app/高阶编码路径已被 `cover-desktop-flac-remaining-logic` 列为 Non-Goals；`server` 剩余 165 行中 `InRAMUserManager` 走 `users.db` 文件副作用、`HostedGame` 走临时文件、main 与 bootstrap 走真实端口；`shared` 剩余主要是 protoc 生成源码与 `WarsmashServer` 的 UDP 端口；`jassparser` 主导剩余是 ANTLR 生成的 `JassParser.java`（1700 行）且其余约 550 行已深挖；`fdfparser` 手写口径 98.56%。重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写、只读 git 查看与 `openspec validate` / `warsmash.py check` 等轻量门禁。

## Goals / Non-Goals

**Goals:**

- 在 `core/test/` 新增一批断言型、无设备、无窗口、无资产、无真实文件的 MDX 动画序列静态表、序列标签分派、目标类型解析与相机/升级/存档值对象回归单测。
- 让 `core` 的覆盖数在六模块汇总与手写源码诊断视图下如实增长，两套分母同时实测并只报相对结论。
- 保持 16 项门禁、8 维度、CI 步骤、`COVERAGE_MIN`、`coverageMinimums`、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不抬升 `core` 的按模块行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `parsers/fdf` 的 `GameUI` inflate 链、`casc` 存储层、`MPQArchive` / `MpqDataSource` / `CascDataSource` 的真实文件路径与 TVFS 二进制根路径，也不补 `parsers/jass` / `viewer5` / `simulation` 高成本模块与 `rms/parsers/mdlx` 机械拆分死代码；不重复前八批已覆盖的 JSON / util / 压缩算法 / w3x 小格式 / 单位数据容器等价类。
- 不改生产 Java 源码，不加载正版 War3 资产与地图。

## Decisions

### D1：选 `core` 第九批的 MDX 动画序列与静态分派链，而非上批深水残余或其他 Gradle 模块

按 VM 复核，上批 12 包残余 1127 行 / 936 分支主导为 `JSONObject` / `MutableObjectDataMutableGameObject` / `Compression` 的更隐蔽等价类与 `objectdata.load` 的 `StandardObjectData` 装配，边际成本已上升；而此前八批从未选过的 `viewer5/handlers/mdx` 干净文件 973/386、`SequenceUtils` 173/102、`CTargetType` 80/110 等主选 6 包约 1872 行 / 872 分支全部为静态表、字符串解析与内存值对象，且 `core/test/` 已有 `MdlxBinaryRoundTripTest`、固定内存字节/小端流与具名装配辅助基建，是当前边际收益/装配成本比最合理的下一批。替代方案：换到 `desktop`（需设备/GUI/真实文件）、`server`（`users.db` 与真实端口）、`shared`（生成源码与 UDP 端口）、`jassparser`（ANTLR 生成源码主导）、`fdfparser`（手写 98.56%）；或继续 `core` 高成本包（需图形上下文、`CSimulation` 状态、真实文件或 TVFS 二进制根）。本轮主选与前八批断言不重叠的动画序列、标签分派、目标类型解析与值对象确定值。

### D2：只新增 `core/test/` 源码，复用既有测试接线与六模块汇总

`core/build.gradle` 已有 JUnit 5.10.2 的 `sourceSets.test.java.srcDirs` 与 `useJUnitPlatform()`；根 `build.gradle` 的 `allprojects` 已给 core 应用 jacoco，`coverageMinimums` 取 `8.8`；`tools/warsmash.py` 的 `COVERAGE_MODULES` 已含 core。替代方案：改接线、改模块清单或改阈值常量——都会改动版本化口径并需人拍板，本轮不做。

### D3：用内存装配 + 失败等价类断言，而不是只触达行或加载文件

MDX 侧：用固定 `MdlxSequence` / `MdlxTimeline` / `MdlxAnimatedObject` 与可为 null 的 `MdxModel` 断言 `Sequence.populateTags` 的主/次标签分派、`Sd` 静态表映射、`SdSequence` 帧/值/切线数组、`AnimatedObject.getScalarValue` 与 `SetupGroups.getPrio` 分派。分派侧：用固定动画名与 `EnumSet` 标签断言 `SequenceUtils.filterSequences` / `selectSequence` / `matchCount`，用固定目标类型字符串与列表断言 `CTargetType.parseTargetType` / `parseTargetTypeSet` 的枚举结果与非法输入。值对象侧：用固定字段、内存 `ByteBuffer` 与内存表断言 `CameraSetup` / `CameraPreset` / `CUpgradeData` / `ArchivedFile` 的字段往返、默认值与英文失败原因。替代方案：加载真实 `.w3x` 或 MDX 资产——违反无文件副作用、无设备与可复现约束；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：两套分母实测，阈值常量全部不动

在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`core` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都保持不变、总行百分比变化只来自新增测试覆盖的行；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 core 仍取 8.8，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。替代方案：按实测抬升 core 下限——需人拍板，本轮不做；也不把门禁通过写成整体覆盖率达标。

### D5：不引入新依赖、新脚本与新门禁

JUnit 5.10.2 已是仓库版本化稳定线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内既有子命令上跑。新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写，具名装配辅助类独立文件以守 H1。

## Architecture Principles Compliance

本轮只新增测试源码，不改生产 Java：SRP（每个测试文件聚焦一个被测类或一组同契约类）、OCP（复用既有 `MemoryDataSource` 与具名装配辅助类，不改被测类）、LSP / DIP / ISP（断言走公开接口与内存实现，不引入新抽象）、LoD（只调用被测类公开方法与固定输入）、CARP（固定输入与具名记录器组合，不用继承桩）均不被破坏；正确性 > 可读性 > 为原则而抽象，项目级硬约束（H1/H2/H3/H4、2000/200 有效行、中文注释、增量格式 ratchet、20 Hz 锁步与渲染线程状态归属）不借原则放宽。

## Risks / Mitigations

- [等价类真红可能来自测试构造错误] → 逐条核对被测类公开契约与前八批 `cover-core-*-logic` 的断言口径，属构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按本轮「只新增测试源码」口径不改生产 Java。
- [`MdlxSequence` / `MdlxTimeline` / `Sd` 子类体系的装配入口不直观] → 复用既有 `MdlxBinaryRoundTripTest` 的内存字节装配手法，只在 VM 上实测，构造不出的分支如实留痕、不虚构通过结论。
- [`viewer5/handlers/mdx` 干净文件可能间接依赖 GL 上下文] → 逐文件复核 import 与构造链，触到 `ModelViewer` / `ModelInstance` 的按 D1 排除并记录在 design。
- [增量格式 ratchet 与编码基线] → 每批同步到 VM 后跑 `python tools/checks/check_java_format.py --base` 与 `python tools/check_all.py`，续行不以字符串字面量开头、TAB 缩进、无未使用 import。
