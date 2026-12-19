# Design

## Context

见 `proposal.md` 的 Why：`cover-core-viewer5-basics-and-notifier-logic` 归档并推送后，本机 HEAD `4fd357bc` 同步到 VM、归一化 LF 并重建 git 基线，复核 VM 最新 JaCoCo XML 与两套覆盖率命令，六模块含生成源码总行 23.53%（27896/118563）、总分支 17.04%（8128/47711），手写源码总行 23.35%（22461/96187）、总分支 17.22%（6672/38737）。逐模块含生成源码行/分支实测：`core` 18.16%（14972/82441）/ 13.01%（4451/34222）、`shared` 26.99%（5830/21603）/ 19.80%（1651/8337）、`server` 85.07%（940/1105）/ 79.39%（262/330）、`jassparser` 50.66%（3485/6879）/ 33.24%（743/2235）、`fdfparser` 83.07%（1320/1589）/ 72.55%（185/255）、`desktop` 27.27%（1349/4946）/ 35.85%（836/2332）。`coverageMinimums` 对 core 取 `8.8`，`COVERAGE_MIN` 为 5.2%，`changed-line-coverage-gate` 分母仍为 0/0 并 `SKIP`。

本批主选 5 组纯 Java 目标（拟选 28 包 / 268 干净文件 / 2096 行 / 884 分支中约 800–1000 行 / 200 分支）：

| 目标 | 未覆盖行/分支 | 主导未覆盖方法或文件 | 装配评估 |
| --- | --- | --- | --- |
| 能力定义空壳 | 192/2（38 文件） | `CAbilityTypeDefinition*` 的 `createLevelData` 与 `innerCreateAbilityType`；`CAbilityTypeDefinitionCoupleInstant` 13/0、`CAbilityTypeDefinitionImmolation` 9/0 等 | 低，`AbstractCAbilityTypeDefinition.createAbilityType(War3ID, GameObject)` 只需内存 `Element` 与 `levels` / `code` 固定字段，已有 `AbilityDefinitionHelpersContractTest` 手法 |
| `viewer5` 更新/场景回调 | 188/78（36 文件） | `Emitter` 37/12、`SimpleScene` 36/20、`WorldScene` 24/10、`EmittedObjectUpdater` 18/6、`WorldSceneInstanceProcessor` 25/18、`Model` 10/2 | 中，需具名 `ModelViewer` / `ModelInstance` / `EmittedObject` 内存桩，视实测决定深度 |
| 转发接收器与零散分派 | 约 500/80 | `simulation/util` 157/2（26 文件）、`rendersim` 118/42、`abilities/targeting` 83/10、`parsers/fdf` 88/32、`abilitybuilder/*` 约 220/66、`data` 61/34、`camera` 36/14、`unit` 37/8、`ui/dialog` 41/2、`util` 53/40、`casc/trash` 58/17、`rendersim/commandbuttons` 62/14 | 低到中，多数为值对象与内存分派；需 `GlobalScope` / `GameUI` / 能力对象的视实测决定深度 |
| 深水残余具名方法（第二梯队） | 约 462/486 | `json/JSONObject` 91/104（`write` 6、`populateMap` 3、`getAnnotationDepth` 3、`optEnum` / `optNumber` / `optQuery` 各 2）、`JSONArray` 22/21；`units/manager` 90/127（`getName` 14、`getFieldStringFromSLKs` 7、`copySelectedObjects` 10）；`objectdata` 82/66；`mpq/compression` 79/60（`blockDecompress2` 11、`sector*` 约 18）；`units/HashedGameObject` 50/66 | 中到高，前十三批已多遍深挖，按 D1 记为第二梯队 |
| 明确排除 | 约 2800/4700 | `rms/parsers/mdlx` 958/3948 拆分死代码、`viewer5/handlers/mdx` 858/359 图形上下文、`parsers/jass` 733/176 拆分零件、`parsers/jass/scope` 314/1 GameUI、`mpq` 291/174 与 `casc/vfs` 真实文件、`CUnitMethodsPart2` 153/574 CUnit 状态、`SequenceUtils` 89/64 模型实例、`behaviors/build` 155/6 约 30 个能力类型 | 按既有口径排除 |

可单测性核对：38 个定义类均继承 `AbstractCAbilityTypeDefinition`，其 `createAbilityType` 读 `levels` 字段循环调用 `createLevelData` 再交给 `innerCreateAbilityType`；`Element` 实现 `GameObject`，缺字段走 `getFieldAsString` / `getFieldAsFloat` / `getFieldAsBoolean` 的默认返回，设置 `code` 为 4 字符与 `levels=1` 即可批量装配并断言返回的 `CAbilityType` 别名与等级数据。`viewer5` 的 `EmittedObjectUpdater` 是 `List` 更新、`Emitter` 只需一个具名 `EmittedObject` 子类与 `ModelInstance` 桩；`SimpleScene` / `WorldScene` 的 `innerUpdate` / `innerRemove` 在同包测试可直接访问。深水残余侧的 `JSONObject.write` / `populateMap`、`MutableObjectData*.getName` / `copySelectedObjects`、`Compression.blockDecompress2` 均已有 5 个 JSON 测试文件、2 个 MutableObjectData fixture 与 4 个 Compression 测试文件作为装配基线，可补不同等价类、不重复既有断言。

其余模块与高成本包：`desktop` 剩余需音频设备、LWJGL / Swing 窗口或真实文件与 GUI；`server` 剩余走 `users.db`、临时文件与真实端口；`shared` 剩余主要是 protoc 生成源码与 UDP 端口；`jassparser` 主导剩余是 ANTLR 生成的 `JassParser.java`（1700 行），其余约 268 行 / 188 分支已两批深挖；`fdfparser` 手写口径 98.56%。重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写、只读 git 查看与 `openspec validate` 等轻量门禁。

## Goals / Non-Goals

**Goals:**

- 在 `core/test/` 新增一批断言型、无设备、无窗口、无资产、无真实文件的能力定义空壳、viewer5 更新/场景回调、转发接收器与零散分派回归单测。
- 让 `core` 的覆盖数在六模块汇总与手写源码诊断视图下如实增长，两套分母同时实测并只报相对结论。
- 保持 16 项门禁、8 维度、CI 步骤、`COVERAGE_MIN`、`coverageMinimums`、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不抬升 `core` 的按模块行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `rms/parsers/mdlx` 拆分死代码、`MdxModel` 图形上下文链、`parsers/jass` 拆分零件、`CUnitMethodsPart2`、`GameUI` 链、真实文件路径与 TVFS 二进制根路径，也不补 `behaviors/build` 两个 Visitor 的高成本装配；不重复前十三批已覆盖的等价类。
- 不改生产 Java 源码，不加载正版 War3 资产与地图。

## Decisions

### D1：选 `core` 第十四批的能力定义空壳与场景回调新面，而非继续深水残余或换其他 Gradle 模块

按 VM 复核，能力定义空壳 38 文件 / 192 行是低装配成本、可批量断言的新面，`viewer5` 更新/场景回调 188 行 / 78 分支的分支价值高于纯值对象凑数，转发接收器与零散分派能带来稳定行增量。替代方案：换到 `desktop`（需设备/GUI/真实文件）、`server`（`users.db` 与真实端口）、`shared`（生成源码与 UDP 端口）、`jassparser`（ANTLR 生成源码主导且已深挖）、`fdfparser`（手写 98.56%）；或继续 `core` 深水残余（`json` / `units/manager` / `mpq/compression` / `objectdata` 已多遍深挖，边际成本上升）与高成本包（需图形上下文、`CSimulation` 状态、真实文件或 TVFS 二进制根）。深水残余记为第二梯队，视实测决定深度。

### D2：只新增 `core/test/` 源码，复用既有测试接线与六模块汇总

`core/build.gradle` 已有 JUnit 5.10.2 的 `sourceSets.test.java.srcDirs` 与 `useJUnitPlatform()`；根 `build.gradle` 的 `allprojects` 已给 core 应用 jacoco，`coverageMinimums` 取 `8.8`；`tools/warsmash.py` 的 `COVERAGE_MODULES` 已含 core。替代方案：改接线、改模块清单或改阈值常量——都会改动版本化口径并需人拍板，本轮不做。

### D3：用固定内存 GameObject + 具名桩断言，而不是只触达行或加载文件

定义类侧：用 `Element` 与固定 `levels` / `code` / 字段批量调用 `createAbilityType`，断言返回的 `CAbilityType` 别名、等级数据列表 getter 与失败原因。场景回调侧：用具名 `ModelViewer` / `ModelInstance` / `EmittedObject` 桩断言 `Emitter` 的产生/杀死/清理、`SimpleScene` / `WorldScene` 的移动与更新、`EmittedObjectUpdater` 的推进。转发接收器侧：用具名 `UiSoundLookup` / `CommandErrorListener` 记录器断言错误文本与英文失败原因。替代方案：加载真实 `.w3x` 或正版资产——违反无文件副作用、无设备与可复现约束；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：两套分母实测，阈值常量全部不动

在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`core` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都保持不变、总行百分比变化只来自新增测试覆盖的行；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 core 仍取 8.8，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。替代方案：按实测抬升 core 下限——需人拍板，本轮不做；也不把门禁通过写成整体覆盖率达标。

### D5：不引入新依赖、新脚本与新门禁

JUnit 5.10.2 已是仓库版本化稳定线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内既有子命令上跑。新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写，具名装配辅助类独立文件以守 H1。

## Architecture Principles Compliance

本轮只新增测试源码，不改生产 Java：SRP（每个测试文件聚焦一个被测类或一组同契约方法）、OCP（复用既有 fixture 与具名装配辅助类，不改被测类）、LSP / DIP / ISP（断言走公开接口与内存实现，不引入新抽象）、LoD（只调用被测类公开方法与固定输入）、CARP（固定输入与具名记录器组合，不用继承桩）均不被破坏；正确性 > 可读性 > 为原则而抽象，项目级硬约束（H1/H2/H3/H4、2000/200 有效行、中文注释、增量格式 ratchet、20 Hz 锁步与渲染线程状态归属）不借原则放宽。

## Risks / Mitigations

- [等价类真红可能来自测试构造错误] → 逐条核对被测类公开契约与前十三批 `cover-core-*-logic` 的断言口径，属构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按本轮「只新增测试源码」口径不改生产 Java。
- [38 个定义类可能依赖各自不同的 `Element` 字段] → 先用通用字段集批量实测，抛异常的逐个核对 `createLevelData` 所需字段，构造不出的如实留痕、不虚构通过结论。
- [`viewer5` 场景回调与转发接收器桩成本可能高于预期] → 按主选批次先实测定义类与低装配成本类，再决定是否纳入需桩的类，纳入时单独记录实测数值与相对结论。
- [深水残余方法可能与既有 5 个 JSON 测试文件、4 个 Compression 测试文件、2 个 MutableObjectData fixture 断言重叠] → 先复核既有测试覆盖的行为，只补未被断言的方法与失败原因，不写只触达行的空测试。
- [增量格式 ratchet 与编码基线] → 每批同步到 VM 后跑 `python tools/checks/check_java_format.py --base` 与 `python tools/check_all.py`，续行不以字符串字面量开头、TAB 缩进、import 组内字典序、无未使用 import、`else` 与 `}` 同行。
