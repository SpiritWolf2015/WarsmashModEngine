# Design

## Context

见 `proposal.md` 的 Why：`cover-core-ability-definition-and-scene-dispatch-logic` 归档后，本机 HEAD `a9ce9a90` 同步到 VM、归一化 LF 并重建 git 基线，复核 VM 最新 JaCoCo XML 与两套覆盖率命令，六模块含生成源码总行 23.88%（28316/118563）、总分支 17.11%（8162/47711），`core` 行 18.67%（15392/82441）/ 分支 13.11%（4485/34222）。逐模块含生成源码行/分支实测：`shared` 26.99%（5830/21603）/ 19.80%（1651/8337）、`server` 85.07%（940/1105）/ 79.39%（262/330）、`jassparser` 50.66%（3485/6879）/ 33.24%（743/2235）、`fdfparser` 83.07%（1320/1589）/ 72.55%（185/255）、`desktop` 27.27%（1349/4946）/ 35.85%（836/2332）。`coverageMinimums` 对 core 取 `8.8`，`COVERAGE_MIN` 为 5.2%，`changed-line-coverage-gate` 分母仍为 0/0 并 `SKIP`。用「干净文件（无 Gdx / LWJGL / AWT / Swing 导入与 `Gdx` / `CSimulation` 引用）+ 未被既有 184 个 `core/test/` 文件引用 + 未覆盖行 ≥8」判据复核，得 170 个文件 / 4222 行 / 2011 个分支；本批主选四组约 400 行 / 40 分支：

| 目标 | 未覆盖行/分支 | 主导未覆盖方法或文件 | 装配评估 |
| --- | --- | --- | --- |
| MDX 静态表与描述符小值对象 | 约 100/5 | `ReplaceableIds` 22/2、`Batch` 17/0、`MdxShaders` 16/0、三个 `SdArrayDescriptorAnon*` 9/0、`MdxNodeDescriptor` 3/0、`GenericObjectVariants` 6/0、`Material` 5/0 与小枚举 | 低，固定字符串、null 引用与内存 `List` 即可断言；不构造 `MdxModel` |
| 能力/目标 rawcode 与 targeting 分派 | 约 200/45 | `GetAbilityByRawcodeVisitor` 50/24、`GetABAbilityByRawcodeVisitor` 37/10、`AbilityTargetVisitorJass` 31/0、4 个接口常量与 8 个具名 Visitor 约 83/10、`CAbilityCategory` / `CAbilityDisableType` / `JassOrderButtonType` | 低，反射枚举公开 `accept` 重载传固定 null 目标，逐项断言空返回与 `NullPointerException` 契约 |
| 命令卡与近战 UI 接收器 | 约 101/14 | `CommandCardActivationReceiverPreviewCallback` 62/14、`MeleeUIAbilityActivationReceiver` 39/0 | 低到中，真实 `FrameTemplateEnvironment` 与具名 `CommandErrorListener` / `UiSoundLookup` 记录器；音效链返回空音效后按公开契约断言 |
| 升级效果分派残余 | 48/28 | `CUpgradeData.getUpgradeTypeInstance` 的约 15 个 effect id 等价类 | 低，内存 `DataTable` / `Element` 的 `effectN` / `baseN` / `modN` / `codeN` 字段；既有 `CUpgradeDataContractTest` 已覆盖 4 个等价类，本批只补剩余分支 |
| 明确排除 | 约 3800/1900 | `LocalDataFiles`、`Storage`、`CascDataSource`、`MPQArchive`、`War3Map`、`SdSequence` / `AnimatedObject`、`CUnitMethodsPart2`、`CommonEnvironmentInitPart3`、`behaviors/build` 两个 Visitor | 需真实路径、TVFS 二进制根、图形上下文、`CSimulation` 状态或约 30 个能力类型，按既有口径排除 |

深水残余 `json` 132/132、`units/manager` 108/127、`objectdata` 128/104、`mpq/compression` 83/60、`HashedGameObject` 50/66、`MakeMeTFTBeROC` 46/38 记为第二梯队视实测决定深度。其余模块与高成本包：`desktop` 剩余需音频设备、LWJGL / Swing 窗口或真实文件；`server` 剩余走 `users.db`、临时文件与真实端口；`shared` 剩余主要是 protoc 生成源码与 UDP 端口；`jassparser` 主导剩余是 ANTLR 生成的 `JassParser.java`；`fdfparser` 手写口径 98.56%。重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写、只读 git 查看与 `openspec validate` 等轻量门禁。

## Goals / Non-Goals

**Goals:**

- 在 `core/test/` 新增一批断言型、无设备、无窗口、无资产、无真实文件的 MDX 描述符/静态表、能力/目标分派、激活接收器与升级效果分派回归单测。
- 让 `core` 的覆盖数在六模块汇总与手写源码诊断视图下如实增长，两套分母同时实测并只报相对结论。
- 保持 16 项门禁、8 维度、CI 步骤、`COVERAGE_MIN`、`coverageMinimums`、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不抬升 `core` 的按模块行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `rms/parsers/mdlx` 拆分死代码、`MdxModel` 图形上下文链、`parsers/jass` 拆分零件、`CUnitMethodsPart2`、`GameUI` 链、真实文件路径与 TVFS 二进制根路径，也不补 `behaviors/build` 两个 Visitor 的高成本装配；不重复前十四批已覆盖的等价类。
- 不改生产 Java 源码，不加载正版 War3 资产与地图。

## Decisions

### D1：选 `core` 第十五批的描述符与分派链新面，而非继续深水残余或换其他 Gradle 模块

按 VM 复核，170 个从未被测试引用的干净文件里，四组新面能同时带来约 400 行与约 40 个分支的可断言增量，且都只需固定内存输入与具名记录器；`StatBuffType`、`CameraSetup`、`Sd` 静态表、`CUpgradeData` 前 4 个效果等已被既有测试覆盖的等价类不重复。替代方案：换到 `desktop`（需设备/GUI/真实文件）、`server`（`users.db` 与真实端口）、`shared`（生成源码与 UDP 端口）、`jassparser`（ANTLR 生成源码主导且已深挖）、`fdfparser`（手写 98.56%）；或继续 `core` 深水残余（`json` / `units/manager` / `mpq/compression` / `objectdata` 已多遍深挖，边际成本上升）与高成本包（需图形上下文、`CSimulation` 状态、真实文件或 TVFS 二进制根）。深水残余记为第二梯队，视实测决定深度。

### D2：只新增 `core/test/` 源码，复用既有测试接线与六模块汇总

`core/build.gradle` 已有 JUnit 5.10.2 的 `sourceSets.test.java.srcDirs` 与 `useJUnitPlatform()`；根 `build.gradle` 的 `allprojects` 已给 core 应用 jacoco，`coverageMinimums` 取 `8.8`；`tools/warsmash.py` 的 `COVERAGE_MODULES` 已含 core。替代方案：改接线、改模块清单或改阈值常量——都会改动版本化口径并需人拍板，本轮不做。

### D3：用固定内存输入、具名记录器与公开重载反射断言，而不是只触达行或加载文件

描述符侧用固定字符串、`null` 引用与内存 `List` 断言数组长度、节点身份、HD 标志与静态映射；分派侧用反射枚举两个 Visitor 的全部 26 + 26 个 `accept` 重载（跳过桥接方法）并断言平凡重载返回 null、非平凡重载按公开契约拒绝 null；接收器侧用真实 `FrameTemplateEnvironment` 与具名 `CommandErrorListener` / `UiSoundLookup` 记录器断言文本与错误键；升级效果侧用内存 `DataTable` / `Element` 字段逐项断言效果类名。替代方案：加载真实 `.w3x` 或正版资产——违反无文件副作用、无设备与可复现约束；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：两套分母实测，阈值常量全部不动

在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`core` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都保持不变、总行百分比变化只来自新增测试覆盖的行；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 core 仍取 8.8，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。替代方案：按实测抬升 core 下限——需人拍板，本轮不做；也不把门禁通过写成整体覆盖率达标。

### D5：不引入新依赖、新脚本与新门禁

JUnit 5.10.2 已是仓库版本化稳定线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内既有子命令上跑。新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写，`else` 与 `}` 同行，具名装配辅助类独立文件以守 H1。

## Architecture Principles Compliance

本轮只新增测试源码，不改生产 Java：SRP（每个测试文件聚焦一组同契约方法）、OCP（复用既有 fixture 与具名装配辅助类，不改被测类）、LSP / DIP / ISP（断言走公开接口与内存实现，不引入新抽象）、LoD（只调用被测类公开方法与固定输入）、CARP（固定输入与具名记录器组合，不用继承桩）均不被破坏；正确性 > 可读性 > 为原则而抽象，项目级硬约束（H1/H2/H3/H4、2000/200 有效行、中文注释、增量格式 ratchet、20 Hz 锁步与渲染线程状态归属）不借原则放宽。

## Risks / Mitigations

- [等价类真红可能来自测试构造错误] → 逐条核对被测类公开契约与前十四批 `cover-core-*-logic` 的断言口径，属构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按本轮「只新增测试源码」口径不改生产 Java。本批实测真红均为测试构造错误：`WarsmashConstants.MAX_PLAYERS` 默认 28 使 `getIdString(16)` 返回 `"16"` 而非 null；泛型 `CAbilityVisitor` 的 accept 重载产生 26 个桥接方法使反射计数翻倍；`MeleeUIAbilityActivationReceiver.useOk()` 是成功回调不产生错误消息故记录器只有 11 条；`CUpgradeData` 的 `Requires` 字段缺失使 `CUnitData.parseRequirements` 收到 null 列表。
- [两个 Visitor 的非平凡 `accept` 需要具体能力对象] → 按公开契约用反射传 null 并断言 `NullPointerException`，不为约 30 个能力类型逐一造桩；平凡重载逐个断言返回 null。
- [音效链可能触碰音频设备] → `FixedUiSoundLookup.getSound` 只记录错误键并返回 null，`onClick` 在音效播放前的错误文本分派与查询都按实际可观察行为断言，之后的 NPE 用 try/catch 收敛。
- [升级效果装配可能与既有 `CUpgradeDataContractTest` 重叠] → 只补既有 4 个等价类以外的约 12 个 effect 分支与短/未知标识分支，`Requires` / `Requiresamount` 字段按公开契约补齐。
- [增量格式 ratchet 与编码基线] → 每批同步到 VM 后跑 `python tools/checks/check_java_format.py --base` 与 `python tools/check_all.py`，续行不以字符串字面量开头、TAB 缩进、`else` 与 `}` 同行、import 组内字典序、无未使用 import。
