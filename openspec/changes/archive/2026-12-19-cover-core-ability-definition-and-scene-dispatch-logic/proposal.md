# Proposal

## Why

`cover-core-viewer5-basics-and-notifier-logic` 已归档并推送，本机 HEAD `4fd357bc` 同步到 Debian 13 VM 后复核 VM 上最新 JaCoCo XML 与 `python tools/warsmash.py coverage` / `coverage --exclude-generated`，六模块含生成源码总行 23.53%（27896/118563）、总分支 17.04%（8128/47711），手写源码总行 23.35%（22461/96187）、总分支 17.22%（6672/38737）；`core` 在两套口径下行 18.16%（14972/82441）、分支 13.01%（4451/34222）。第十三批收口 viewer5 基础层静态解析、模拟层值对象/通知器、LevelData 与延迟订单监听链后，`simulation` 由 386/627 降到 235/591、`viewer5` 由 335/100 降到 188/78、`simulation/util` 由 214/8 降到 157/2、`players` 由 114/7 降到 25/5；复核干净文件口径仍有 28 包 / 268 文件 / 2096 行 / 884 分支的候选面。

本批主选一组此前十三批未深挖、装配成本仍可控的面：其一是 `abilities/types/definitions/impl` 的 38 个能力定义空壳（192 行 / 2 分支），它们继承 `AbstractCAbilityTypeDefinition` 且公开入口 `createAbilityType(War3ID, GameObject)` 只需内存 `Element` 与 `levels` / `code` 等固定字段即可批量断言等级数据与别名，`core/test/` 已有 `AbilityDefinitionHelpersContractTest` 的内存 `GameObject` 装配手法；其二是 `com/etheller/warsmash/viewer5` 剩余更新/场景回调（188 行 / 78 分支、36 干净文件，`Emitter` / `SimpleScene` / `WorldScene` / `EmittedObjectUpdater` / `WorldSceneInstanceProcessor` / `Model`），可用具名内存桩装配；其三是 `simulation/util` 的转发接收器（157 行 / 2 分支、26 干净文件）与 `rendersim` / `abilities/targeting` / `parsers/fdf` / `abilitybuilder/*` / `data` / `camera` / `unit` / `ui/dialog` / `util` / `casc/trash` 等零散小值对象与分派（约 900 行 / 300 分支）。深水残余 `json`（132/143）、`units/manager`（90/127）、`objectdata`（82/66）、`mpq/compression`（79/60）、`units`（79/90）按未覆盖行反查仍有 `JSONObject.write` / `populateMap` / `getAnnotationDepth`、`MutableObjectData*` 的 `getName` / `getFieldStringFromSLKs` / `copySelectedObjects`、`Compression.blockDecompress2` / `sector*` 等具名方法，记为第二梯队视实测决定深度。主选约 800–1000 行 / 200 分支。

其余模块与高成本包按既有口径复核仍不适合作为本批：`core` 的 `rms/parsers/mdlx` 958 行 / 3948 分支主要来自 `readMdl` 机械拆分遗留的 `throw new IllegalStateException("unreachable")` 死代码；`viewer5/handlers/mdx` 的 `SdSequence`（114/84）/ `AnimatedObject`（67/44）经 `Sd` 依赖 `MdxModel` 图形上下文；`parsers/jass`（733 行干净文件）为 `JassNative*` / `CommonEnvironmentInitPart3` 机械拆分零件，需 JASS 运行时与 CUnit/CSimulation；`parsers/jass/scope` 的 `CommonTriggerExecutionScope`（297/1）需 GameUI；`simulation` 的 `CUnitMethodsPart2`（153/574）需 `CUnit` 游戏状态；`mpq` 的 `MPQArchive`（145/80）/ `ArchivedFile`（61/52）与 `casc/vfs` 需真实文件路径与合法 TVFS 二进制根；`SequenceUtils.randomSequence`（89/64）需 `MdxComplexInstance` 模型实例；`behaviors/build` 两个 Visitor（155/6）依赖约 30 个能力类型；`CameraSetupField.applyAtRate` 走 `Gdx.graphics.getDeltaTime()`。`desktop` 剩余需音频设备、LWJGL / Swing 窗口或真实文件与 GUI；`server` 165 行 / 68 分支走 `users.db`、临时文件与真实端口；`shared` 236 行 / 56 分支主要是 protoc 生成源码与 `WarsmashServer` 的 UDP 端口；`jassparser` 手写剩余 2250 行中 `JassParser.java`（1700 行）为 ANTLR 生成源码，其余约 268 行 / 188 分支已由两批深挖；`fdfparser` 手写口径 98.56%。

## What Changes

- 在 `core/test/` 新增断言型回归单测，覆盖 38 个能力定义类的 `createAbilityType` 内存装配与等级数据/别名断言、`viewer5` 更新/场景回调的具名内存桩、`simulation/util` 转发接收器与零散小值对象/分派，视实测深度补深水残余具名方法；全部用固定内存 `GameObject`、内存字节表、具名记录器与固定输入，不启动窗口、OpenGL 上下文、音频设备、真实端口或 `CSimulation` 对局，不加载正版 War3 资产与真实文件。
- 复用 `core/build.gradle` 既有 JUnit 5 接线与 `core/test/` 内存装配基建（`Element` / `DataTable` / `MemoryDataSource` / `AbilityDefinitionHelpersContractTest` 手法），新增具名装配辅助类独立文件；不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 `coverageMinimums`、CI 步骤与 16 项门禁。
- 在 Debian 13 VM 实测 `./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `core-ability-definition-scene-dispatch-regression-tests`：用内存 GameObject、具名内存桩与固定输入验证 `core` 能力定义空壳、viewer5 更新/场景回调、转发接收器与零散分派类及深水残余具名方法的可观察结果和失败原因。

### Modified Capabilities

无。不改 `module-coverage-convergence`、`test-coverage-tracking` 与既有 `core-*-regression-tests` 的既有需求，六模块汇总口径、按模块下限与变更行门禁分母均不变。

## Impact

- 改动限于 `core/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
