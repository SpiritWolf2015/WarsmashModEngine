# Design

## Context

见 `proposal.md` 的 Why：`cover-core-residual-value-and-binary-format-logic` 归档并推送后，本机 HEAD `020b6a4b` 同步到 VM、归一化 LF 并重建 git 基线，复核 VM 最新 JaCoCo XML 与两套覆盖率命令，六模块含生成源码总行 23.01%（27282/118563）、总分支 16.90%（8062/47711），手写源码总行 22.71%（21847/96187）、总分支 17.05%（6606/38737）。逐模块含生成源码行/分支实测：`core` 17.42%（14358/82441）/ 12.81%（4385/34222）、`shared` 26.99%（5830/21603）/ 19.80%（1651/8337）、`server` 85.07%（940/1105）/ 79.39%（262/330）、`jassparser` 50.66%（3485/6879）/ 33.24%（743/2235）、`fdfparser` 83.07%（1320/1589）/ 72.55%（185/255）、`desktop` 27.27%（1349/4946）/ 35.85%（836/2332）；手写源码逐模块：`shared` 82.31%（1098/1334）/ 84.70%（310/366）、`jassparser` 60.77%（3485/5735）/ 52.51%（743/1415）、`fdfparser` 98.56%（617/626）/ 97.22%（70/72）。`coverageMinimums` 对 core 取 `8.8`，`COVERAGE_MIN` 为 5.2%，`changed-line-coverage-gate` 分母仍为 0/0 并 `SKIP`。

本批主选 5 组纯 Java 目标（拟选 22 包 / 280 干净文件 / 2637 行 / 1350 分支中约 900–1000 行 / 250 分支）：

| 目标 | 未覆盖行/分支 | 主导未覆盖方法或文件 | 装配评估 |
| --- | --- | --- | --- |
| `com/etheller/warsmash/viewer5` 基础层 | 335/100（36 文件） | `TexturePathResolver.resolve` / `exists` / `candidates` / `addForms` / `addUnique` 25/14；`SolvedPath` 8/0、`TextureMapper` 9/0、`GenericResource` 9/0、`Resource` 18/0；`GridCell` 17/2、`RenderBatch` 16/4、`AudioPanner` 15/2、`AudioContext` 15/2；`Emitter` 37/12、`SimpleScene` 36/20、`WorldScene` 24/10、`EmittedObjectUpdater` 18/6、`WorldSceneInstanceProcessor` 25/18 | 低到中，静态解析用 `MemoryDataSource`；小值对象可用 null 与固定值；更新/场景回调需具名内存桩，视实测决定深度 |
| `simulation` 值对象与通知器 | 约 233/53（除 `CUnitMethodsPart2`） | `CItemType` 50/0、`CUnitStateNotifier` 45/22、`CUnitClassification` 32/2、`CPlayerStateNotifier` 24/12、`CUnitTypeRequirement` 6/0、`ScopeBuilder` 8/0、两个 `CWorldCollision*RangeEnumFunction` 各 9/2、`CGameplayConstants` 残余 18/7 | 低，`CItemType` 24 参数均为简单值与枚举；通知器只需 `SubscriberSetNotifier` 与具名 listener 记录器 |
| 转发与空壳凑数面 | 约 724/16 | `simulation/util` 214/8（26 文件）、`abilities/types/definitions/impl` 192/2（38 文件）、`abilities/types/impl` 163/0（31 文件）、`behaviors/build` 155/6（2 文件） | 低到中，LevelData 与定义类多为 `DataTable` / `Element` 装配；Visitor 依赖约 30 个能力类型，按 D1 排除 |
| 零散小值对象与分派 | 约 500/100 | `players` 114/7、`rendersim` 118/42、`abilities/targeting` 83/10、`ui/dialog` 41/2、`camera` 36/14、`unit` 37/8、`abilitybuilder/*` 约 190/66、`rendersim/commandbuttons` 62/14 | 低，多数为值对象与内存分派；需 `GlobalScope` / `GameUI` / 能力对象的视实测决定深度 |
| 深水残余具名方法（第二梯队） | 约 383/396 | `json` 132/143（`JSONObject` 91/104、`JSONArray` 22/21）、`units/manager` 90/127、`mpq/compression` 79/60、`parsers/w3x/objectdata` 82/66 | 中到高，前十二批已多遍深挖，按 D1 记为第二梯队 |

可单测性核对：`TexturePathResolver` 全部方法为静态字符串解析，接受 `DataSource`，可用 `core/test` 已有的 `MemoryDataSource`（`put` / `has` / `getRequests`）断言候选顺序与去重。`CItemType` 构造接受 `List<War3ID>` / `War3ID` / 标量 / `CItemTypeJass`，30 个 getter 可直接断言。`CUnitStateNotifier` / `CPlayerStateNotifier` 继承 `SubscriberSetNotifier` 并实现各自 listener 接口；新增两个具名记录器即可断言 11 + 6 个 `xxxChanged()` 分派、`subscribe` / `unsubscribe` 与英文失败原因。`CUnitClassification.parseUnitClassification` 是静态映射，`getDisplayName` / `setDisplayName` 可直接往返。`viewer5` 的 `SolvedPath` / `TextureMapper` / `GenericResource` / `Resource` 是字段装配与 `loadData` / `detach` 的短路分支，可用 null 或固定值触发。

其余模块与高成本包：`core` 的 `rms/parsers/mdlx` 剩余 3948 分支主要来自 `readMdl` 机械拆分遗留的 `throw new IllegalStateException("unreachable")` 死代码；`viewer5/handlers/mdx` 的 `SdSequence` / `AnimatedObject` 经 `Sd` 依赖 `MdxModel` 图形上下文；`parsers/jass` 干净文件为 `JassNative*` / `CommonEnvironmentInitPart3` 机械拆分零件，需 JASS 运行时与 CUnit/CSimulation；`parsers/jass/scope` 的 `CommonTriggerExecutionScope`（297/1）需 GameUI；`simulation` 的 `CUnitMethodsPart2`（153/574）需 `CUnit` 游戏状态；`mpq` 的 `MPQArchive` / `ArchivedFile` 与 `casc/{trash,vfs}` 按既有「需真实文件路径、内存 `Storage` 桩与合法 TVFS 二进制根内容」口径排除；`SequenceUtils.randomSequence` 需 `MdxComplexInstance`。`desktop` 剩余需音频设备、LWJGL / Swing 窗口或真实文件与 GUI；`server` 剩余走 `users.db`、临时文件与真实端口；`shared` 剩余主要是 protoc 生成源码与 UDP 端口；`jassparser` 主导剩余是 ANTLR 生成的 `JassParser.java`（1700 行），其余约 268 行 / 188 分支已两批深挖；`fdfparser` 手写口径 98.56%。重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写、只读 git 查看与 `openspec validate` 等轻量门禁。

## Goals / Non-Goals

**Goals:**

- 在 `core/test/` 新增一批断言型、无设备、无窗口、无资产、无真实文件的 viewer5 基础层、模拟层值对象/通知器与剩余空壳凑数面回归单测。
- 让 `core` 的覆盖数在六模块汇总与手写源码诊断视图下如实增长，两套分母同时实测并只报相对结论。
- 保持 16 项门禁、8 维度、CI 步骤、`COVERAGE_MIN`、`coverageMinimums`、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不抬升 `core` 的按模块行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `rms/parsers/mdlx` 拆分死代码、`viewer5/handlers/mdx` 的 `SdSequence` / `AnimatedObject`、`parsers/jass` 拆分零件、`CUnitMethodsPart2`、`parsers/jass/scope` 的 `GameUI` 链、`mpq` 存储层与 `casc/{trash,vfs}` 的真实文件路径与 TVFS 二进制根路径，也不补 `behaviors/build` 两个 Visitor 的高成本装配；不重复前十二批已覆盖的等价类。
- 不改生产 Java 源码，不加载正版 War3 资产与地图。

## Decisions

### D1：选 `core` 第十三批的 viewer5 基础层新面，而非继续深水残余或换其他 Gradle 模块

按 VM 复核，`viewer5` 基础层 36 个干净文件 / 335 行 / 100 分支是此前十二批从未选过的新面，其中 `TexturePathResolver` 的静态解析与两个状态通知器的分派分支集中、装配成本低；`simulation` 的 `CItemType` / `CUnitClassification` 与通知器可直接断言，凑数面能带来稳定行增量。替代方案：换到 `desktop`（需设备/GUI/真实文件）、`server`（`users.db` 与真实端口）、`shared`（生成源码与 UDP 端口）、`jassparser`（ANTLR 生成源码主导且已深挖）、`fdfparser`（手写 98.56%）；或继续 `core` 深水残余（`json` / `units/manager` / `mpq/compression` / `objectdata` 已多遍深挖，边际成本上升）与高成本包（需图形上下文、`CSimulation` 状态、真实文件或 TVFS 二进制根）。深水残余与 Visitor 记为第二梯队/排除项，视实测决定深度。

### D2：只新增 `core/test/` 源码，复用既有测试接线与六模块汇总

`core/build.gradle` 已有 JUnit 5.10.2 的 `sourceSets.test.java.srcDirs` 与 `useJUnitPlatform()`；根 `build.gradle` 的 `allprojects` 已给 core 应用 jacoco，`coverageMinimums` 取 `8.8`；`tools/warsmash.py` 的 `COVERAGE_MODULES` 已含 core。替代方案：改接线、改模块清单或改阈值常量——都会改动版本化口径并需人拍板，本轮不做。

### D3：用固定输入 + 具名记录器断言，而不是只触达行或加载文件

路径解析侧：用 `MemoryDataSource` 与固定路径断言原路径优先、反斜杠/正斜杠两种形式、`.dds` 变体、去重、null 与全部缺失时返回原路径。通知器侧：用具名 listener 记录器断言 17 个分派方法、订阅/退订与集合行为。值对象侧：用固定构造参数断言 30 个 getter、编辑器键映射与显示名往返；`viewer5` 小值对象用 null / 固定值断言字段与短路分支。替代方案：加载真实 `.w3x` 或正版资产——违反无文件副作用、无设备与可复现约束；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：两套分母实测，阈值常量全部不动

在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`core` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都保持不变、总行百分比变化只来自新增测试覆盖的行；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 core 仍取 8.8，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。替代方案：按实测抬升 core 下限——需人拍板，本轮不做；也不把门禁通过写成整体覆盖率达标。

### D5：不引入新依赖、新脚本与新门禁

JUnit 5.10.2 已是仓库版本化稳定线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内既有子命令上跑。新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写，具名装配辅助类独立文件以守 H1。

## Architecture Principles Compliance

本轮只新增测试源码，不改生产 Java：SRP（每个测试文件聚焦一个被测类或一组同契约方法）、OCP（复用既有 fixture 与具名装配辅助类，不改被测类）、LSP / DIP / ISP（断言走公开接口与内存实现，不引入新抽象）、LoD（只调用被测类公开方法与固定输入）、CARP（固定输入与具名记录器组合，不用继承桩）均不被破坏；正确性 > 可读性 > 为原则而抽象，项目级硬约束（H1/H2/H3/H4、2000/200 有效行、中文注释、增量格式 ratchet、20 Hz 锁步与渲染线程状态归属）不借原则放宽。

## Risks / Mitigations

- [等价类真红可能来自测试构造错误] → 逐条核对被测类公开契约与前十二批 `cover-core-*-logic` 的断言口径，属构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按本轮「只新增测试源码」口径不改生产 Java。
- [`viewer5` 更新/场景回调可能需要 `ModelViewer` / `ModelInstance` 内存桩] → 按主选批次先实测低装配成本类，再决定是否纳入需桩的类，纳入时单独记录实测数值与相对结论。
- [通知器 listener 记录器与既有断言可能重叠] → 先复核既有测试覆盖的行为，只补未被断言的分派与订阅/退订，不写只触达行的空测试。
- [LevelData / 定义类空壳凑数面构造签名不直观] → 复用前几批 `LevelDataValueObjectContractTest` / `LevelDataRemainingContractTest` 的装配手法，构造不出的分支如实留痕、不虚构通过结论。
- [增量格式 ratchet 与编码基线] → 每批同步到 VM 后跑 `python tools/checks/check_java_format.py --base` 与 `python tools/check_all.py`，续行不以字符串字面量开头、TAB 缩进、import 组内字典序、无未使用 import、`else` 与 `}` 同行。
