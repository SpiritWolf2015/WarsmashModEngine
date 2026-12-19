# Proposal

## Why

`cover-core-ability-definition-and-scene-dispatch-logic` 已归档，本机 HEAD `a9ce9a90` 同步到 Debian 13 VM、归一化 LF 并重建 git 基线后复核最新 JaCoCo XML 与 `python tools/warsmash.py coverage`：六模块含生成源码总行 23.88%（28316/118563）、总分支 17.11%（8162/47711），`core` 行 18.67%（15392/82441）、分支 13.11%（4485/34222），手写源码口径同源复核一致。按「排除生成源码后的干净文件 + 从未被既有 184 个 `core/test/` 文件引用 + 平台无关」反查，仍有 170 个干净文件、4222 行 / 2011 个分支从未被任何测试引用；其中 `LocalDataFiles`(166/58)、`Storage`(134/64)、`CascDataSource`(115/56)、`MPQArchive`(145/80)、`War3Map`(89/10)、`CUnitMethodsPart2`(153/574)、`CommonEnvironmentInitPart3`(107/0)、`SdSequence`(114/84)、`AnimatedObject`(67/44) 等按既有口径需真实文件路径、合法 TVFS 二进制根、图形上下文、`CSimulation` 状态或 JASS 运行时，明确排除。第十四批已把能力定义空壳、viewer5 更新/场景回调、转发接收器与零散分派深挖一轮，第十五批改选此前十四批从未选过、装配成本可控的四组新面：其一是 `viewer5/handlers/mdx` 的静态替换表与数组/节点描述符小值对象（`ReplaceableIds` 22/2、`Batch` 17/0、`MdxShaders` 16/0、三个 `SdArrayDescriptorAnon*` 9/0、`MdxNodeDescriptor` 3/0、`GenericObjectVariants` 6/0 与枚举/材质），可用固定字符串、null 引用与内存列表直接断言；其二是 `simulation/abilities` 与 `abilitybuilder/ability` 的两个 rawcode Visitor（各 26 个 `accept` 重载、合计约 87 行 / 34 分支）与 `abilities/targeting` 的 4 个接口常量、4 个具名 Anon Visitor、4 个 INSTANCE Visitor、`AbilityTargetVisitorJass` 句柄值对象（约 114 行 / 10 分支），可用固定 null 目标与反射枚举公开 `accept` 重载逐个断言空返回与「非平凡 accept 需非空能力对象」契约；其三是 `rendersim/commandbuttons/CommandCardActivationReceiverPreviewCallback`(62/14) 与 `simulation/util/MeleeUIAbilityActivationReceiver`(39/0)，前者可用真实 `FrameTemplateEnvironment` 与内存字符串断言需求文本累积、禁用/省略/魔法/冷却标记，后者可用具名 `CommandErrorListener` 与 `UiSoundLookup` 记录器断言 12 类失败分派的错误文本与音效键；其四是 `simulation/data/CUpgradeData` 剩余效果分派链（48/28，既有 `CUpgradeDataContractTest` 只覆盖 4 个等价类），可用内存 `DataTable` / `Element` 按 `effectN` / `baseN` / `modN` / `codeN` 字段补齐约 12 个效果分支与短/未知标识分支。深水残余 `json`(132/132)、`units/manager`(108/127)、`objectdata`(128/104)、`mpq/compression`(83/60) 与 `HashedGameObject`(50/66)、`MakeMeTFTBeROC`(46/38) 记为第二梯队视实测决定深度。主选约 400 行 / 40 分支。其余模块与高成本包按既有口径复核仍不适合作为本批：`desktop` 剩余需音频设备、LWJGL / Swing 窗口或真实文件；`server` 165 行 / 68 分支走 `users.db`、临时文件与真实端口；`shared` 236 行 / 56 分支主要是 protoc 生成源码与 UDP 端口；`jassparser` 手写剩余主导为 ANTLR 生成源码；`fdfparser` 手写口径 98.56%。

## What Changes

- 在 `core/test/` 新增断言型回归单测，覆盖 MDX 静态替换表与描述符小值对象、两个 rawcode Visitor 与 targeting 分派空壳、命令卡预览回调与近战 UI 激活接收器、`CUpgradeData` 剩余效果分派链；全部用固定内存字符串、内存 `DataTable` / `Element`、真实 `FrameTemplateEnvironment`、具名记录器与固定输入，不启动窗口、OpenGL 上下文、音频设备、真实端口或 `CSimulation` 对局，不加载正版 War3 资产与真实文件。
- 复用 `core/build.gradle` 既有 JUnit 5 接线与 `core/test/` 内存装配基建（`DataTable` / `Element` / `GameObject` / 具名记录器），新增具名装配辅助类独立文件；不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 `coverageMinimums`、CI 步骤与 16 项门禁。
- 在 Debian 13 VM 实测 `./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `core-descriptor-dispatch-chain-regression-tests`：用固定内存输入、具名记录器与公开重载反射核对 `core` 的 MDX 描述符/静态表、能力与目标的 rawcode / 目标分派、命令卡与近战 UI 接收器、升级效果分派链的可观察结果与失败原因。

### Modified Capabilities

无。不改 `module-coverage-convergence`、`test-coverage-tracking` 与既有 `core-*-regression-tests` 的既有需求，六模块汇总总口径、按模块下限与变更行门禁分母均不变。

## Impact

- 改动限于 `core/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
