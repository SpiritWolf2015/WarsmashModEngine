# Proposal

## Why

`cover-core-descriptor-and-dispatch-chain-logic` 已归档，本机 HEAD `86352256` 同步到 Debian 13 VM 并重建 git 基线后复核最新 JaCoCo XML 与 `python tools/warsmash.py coverage`：六模块含生成源码总行 24.22%（28715/118563）、总分支 17.19%（8200/47711），`core` 行 19.15%（15791/82441）、分支 13.22%（4523/34222），手写源码口径同源复核一致。按「干净文件 + 未被既有 192 个 `core/test/` 文件引用 + 平台无关」反查，仍有 197 个干净文件、4205 行 / 2010 个分支从未被任何测试引用；其中 `LocalDataFiles`(166/58)、`Storage`(134/64)、`CascDataSource`(115/56)、`MPQArchive`(145/80)、`War3Map`(89/10)、`SdSequence`(114/84)、`AnimatedObject`(67/44)、`CUnitMethodsPart2`(153/574)、`CommonEnvironmentInitPart3`(107/0) 与 `behaviors/build` 两个 Visitor 按既有口径需真实文件路径、合法 TVFS 二进制根、图形上下文、`CSimulation` 状态、JASS 运行时或约 30 个能力类型，明确排除；`WrappedMdlTokenIterator`(40/97) 与 `MakeMeTFTBeROC`(46/38) 分别依赖机械拆分的怪异 token 分派链与硬编码真实安装路径，记为第二梯队视实测决定深度。第十五批已把 MDX 描述符、rawcode 分派、激活接收器与升级效果链深挖一轮，第十六批改选此前十五批从未选过、装配成本可控的三组新面：其一是 `com/hiveworkshop/blizzard/casc` 的 `ConfigurationFile`(30/12)，公开构造只取 `ByteBuffer`，可用内存 UTF-8 文本逐项断言键值解码、`#` 注释、空行、缺赋值与重复键的英文失败原因；其二是 `parsers/fdf/DataSourceFDFParserBuilder`(12/0) 与 `rendersim/RenderWidgetTypeData`(20/6)，可用既有 `MemoryDataSource` / `DataTable` 内存桩与一个具名 `RenderWidgetTypeData<String>` 子类断言缓存分派与阴影路径回退；其三是散布在 `simulation/abilities/hero`、`pathing`、`units`、`players`、`util`、`ui`、`combat/attacks`、`abilitybuilder/types/impl`、`rendersim` 等包的纯值对象、枚举解析与事件/接收器小分派（`CPrimaryAttribute` 14/8、`CBuildingPathingType` 17/8、`GameObjectAnon701` 17/0、`MenuCursorState` 17/0、`RecordingAbilityTargetCheckReceiver` 23/0、`CPlayerEvent` 15/0、`CWidgetEvent` 13/0、`CAbilityTypeAbilityBuilderLevelData` 14/0、`CUnitAttackMissileLine` 14/0、`CUnitAttackReplacementPriority` 12/0、`ResourceHandlerConstructionParams` 12/0、`RenderShadowType` 12/0、`CScriptDialogButton` 12/0、`AbilityActivationErrorHandler` 11/2 等），可用固定字符串、内存 `Trigger`、具名记录器与固定字段批量断言。主选约 330 行 / 40 分支。其余模块与高成本包按既有口径复核仍不适合作为本批：`desktop` 剩余需音频设备、LWJGL / Swing 窗口或真实文件；`server` 165 行 / 68 分支走 `users.db`、临时文件与真实端口；`shared` 236 行 / 56 分支主要是 protoc 生成源码与 UDP 端口；`jassparser` 手写剩余主导为 ANTLR 生成源码；`fdfparser` 手写口径 98.56%。

## What Changes

- 在 `core/test/` 新增断言型回归单测，覆盖 CASC 配置文件的内存字节缓冲解码、FDF 解析器构造器与渲染部件类型数据缓存分派、以及散布的纯值对象/枚举解析/事件接收器小分派；全部用固定内存字节、内存文本、内存 `DataTable` / `Element` / `Trigger`、既有 `MemoryDataSource` 与 `FixedCommandErrorListener` 记录器及具名装配辅助类，不启动窗口、OpenGL 上下文、音频设备、真实端口或 `CSimulation` 对局，不加载正版 War3 资产与真实文件。
- 复用 `core/build.gradle` 既有 JUnit 5 接线与 `core/test/` 内存装配基建，新增具名装配辅助类独立文件；不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 `coverageMinimums`、CI 步骤与 16 项门禁。
- 在 Debian 13 VM 实测 `./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `core-casc-config-scattered-value-regression-tests`：用内存字节缓冲、内存数据表与固定字符串验证 `core` 的 CASC 配置解码、FDF 解析器构造与类型数据缓存，以及散布值对象、枚举解析与事件/接收器小分派的可观察结果与失败原因。

### Modified Capabilities

无。不改 `module-coverage-convergence`、`test-coverage-tracking` 与既有 `core-*-regression-tests` 的既有需求，六模块汇总总口径、按模块下限与变更行门禁分母均不变。

## Impact

- 改动限于 `core/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
