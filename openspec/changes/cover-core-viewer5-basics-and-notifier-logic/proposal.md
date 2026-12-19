# Proposal

## Why

`cover-core-residual-value-and-binary-format-logic` 已归档并推送，本机 HEAD `020b6a4b` 同步到 Debian 13 VM 后复核 VM 上最新 JaCoCo XML 与 `python tools/warsmash.py coverage` / `coverage --exclude-generated`，六模块含生成源码总行 23.01%（27282/118563）、总分支 16.90%（8062/47711），手写源码总行 22.71%（21847/96187）、总分支 17.05%（6606/38737）；`core` 在两套口径下行 17.42%（14358/82441）、分支 12.81%（4385/34222）。第十二批收口了内存二进制格式、静态工具/适配器与 JSON 注解层级后，复核干净文件口径仍有 22 包 / 280 文件 / 2637 行 / 1350 分支的候选面，其中一组此前十二批从未选过、装配成本低的新面是 `com/etheller/warsmash/viewer5` 基础层（335 行 / 100 分支、36 个干净文件）：`TexturePathResolver` 的 `resolve` / `exists` / `candidates` / `addForms` / `addUnique`（25/14，纯静态字符串解析，可用既有 `MemoryDataSource` 装配）、`SolvedPath` / `TextureMapper` / `GenericResource` / `Resource` 的资源值对象与 `loadData` / `detach`（约 44/0）、`GridCell` / `RenderBatch` / `AudioPanner` / `AudioContext` 的小值对象与分派（约 63/10），以及 `Emitter` / `SimpleScene` / `WorldScene` / `EmittedObjectUpdater` / `WorldSceneInstanceProcessor` / `Model` 的更新与场景回调（约 150/68，视内存桩成本决定深度）。

同批复核还显示 `com/etheller/warsmash/viewer5/handlers/w3x/simulation` 有可装配的值对象与通知器：`CItemType`（50/0，24 参数构造与 30 个 getter）、`CUnitClassification`（32/2，编辑器键解析与显示名）、`CUnitStateNotifier`（45/22，11 个分发方法）与 `CPlayerStateNotifier`（24/12，6 个分发方法）——后者只需 `SubscriberSetNotifier` 与具名 listener 记录器即可断言全部通知路径；另有 `CUnitTypeRequirement`、`ScopeBuilder`、两个 `CWorldCollision*RangeEnumFunction` 等小类。此前多批按「视实测决定深度」留待后续的凑数面也仍完整：`simulation/util` 转发类（214/8，26 个干净文件）、`abilities/types/definitions/impl`（192/2，38 文件）、`abilities/types/impl`（163/0，31 文件）、`behaviors/build` 两个 Visitor（155/6）与 `players`（114/7）等小值对象。主选约 900–1000 行 / 250 分支，且 `TexturePathResolver` 与两个通知器的分支价值高于第十二批以值对象为主的收口面。

其余模块与高成本包按既有口径复核仍不适合作为本批：`core` 的 `rms/parsers/mdlx` 958 行 / 3948 分支主要来自 `readMdl` 机械拆分遗留的 `throw new IllegalStateException("unreachable")` 死代码；`viewer5/handlers/mdx` 的 `SdSequence`（114/84）/ `AnimatedObject`（67/44）经 `Sd` 依赖 `MdxModel` 图形上下文；`parsers/jass`（733 行干净文件）为 `JassNative*` / `CommonEnvironmentInitPart3` 机械拆分零件，需 JASS 运行时与 CUnit/CSimulation；`parsers/jass/scope` 的 `CommonTriggerExecutionScope`（297/1）需 GameUI；`simulation` 的 `CUnitMethodsPart2`（153/574）需 `CUnit` 游戏状态；`mpq` 的 `MPQArchive`（145/80）/ `ArchivedFile`（61/52）与 `casc/{trash,vfs}` 需真实文件路径、内存 `Storage` 桩与合法 TVFS 二进制根内容；`SequenceUtils.randomSequence` 需 `MdxComplexInstance` 模型实例；`behaviors/build` 两个 Visitor 依赖约 30 个能力类型，装配成本高于其 6 个分支。深水残余 `json`（132/143）、`units/manager`（90/127）、`mpq/compression`（79/60）、`parsers/w3x/objectdata`（82/66）按 D1 记为第二梯队。`desktop` 剩余需音频设备、LWJGL / Swing 窗口或 `io/nayuki/flac/app` 的真实文件与 GUI；`server` 165 行 / 68 分支走 `users.db`、临时文件与真实端口；`shared` 236 行 / 56 分支主要是 protoc 生成源码与 `WarsmashServer` 的 UDP 端口；`jassparser` 手写剩余 2250 行中 `JassParser.java`（1700 行）为 ANTLR 生成源码，其余约 268 行 / 188 分支已由两批深挖；`fdfparser` 手写口径 98.56%。

## What Changes

- 在 `core/test/` 新增断言型回归单测，覆盖 `TexturePathResolver` 的原路径/双分隔符/DDS 变体与去重、`SolvedPath` / `TextureMapper` / `Resource` / `GenericResource` 的字段与加载/分离、`GridCell` / `RenderBatch` / `AudioPanner` / `AudioContext` 的小值对象与分派、可用的 `viewer5` 更新与场景回调内存桩、`CItemType` 的 24 参数构造与 30 个 getter、`CUnitClassification` 的编辑器键与显示名，以及 `CUnitStateNotifier` / `CPlayerStateNotifier` 的订阅与全量通知分派；视实测深度补剩余 LevelData / 定义类空壳与小值对象凑数面。全部用固定内存字节表、具名记录器与固定输入，不启动窗口、OpenGL 上下文、音频设备、真实端口或 `CSimulation` 对局，不加载正版 War3 资产与真实文件。
- 复用 `core/build.gradle` 既有 JUnit 5 接线与 `core/test/` 内存装配基建（`MemoryDataSource`、`MutableObjectDataFixture` 等），新增具名装配辅助类独立文件；不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 `coverageMinimums`、CI 步骤与 16 项门禁。
- 在 Debian 13 VM 实测 `./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `core-viewer5-basics-notifier-regression-tests`：用内存字节表、具名记录器与固定输入验证 `core` 的 viewer5 基础层小值对象与路径解析、模拟层物品/分类值对象与状态通知器、以及剩余 LevelData 空壳的可观察结果和失败原因。

### Modified Capabilities

无。不改 `module-coverage-convergence`、`test-coverage-tracking` 与既有 `core-*-regression-tests` 的既有需求，六模块汇总口径、按模块下限与变更行门禁分母均不变。

## Impact

- 改动限于 `core/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
