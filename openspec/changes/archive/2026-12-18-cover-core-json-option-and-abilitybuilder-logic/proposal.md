# Proposal

## Why

`cover-core-player-trigger-and-residual-value-logic` 已归档，复核 VM 上最新 JaCoCo XML 与 `python tools/warsmash.py coverage` / `coverage --exclude-generated` 后，六模块含生成源码总行 22.35%（26494/118563）、总分支 16.55%（7897/47711），手写源码总行 21.89%（21059/96187）、总分支 16.63%（6441/38737）；`core` 在两套口径下行 16.46%（13570/82441）、分支 12.33%（4220/34222）。第十批收口 13 包后，按干净文件口径残余约 1000 行 / 550 分支，其中 `com/hiveworkshop/json` 153/153、`units/manager` 144/166、`mpq/compression` 79/60、`parsers/w3x/objectdata` 82/66、`units` 85/93 主导。按未覆盖行反查所属方法后发现，这些「残余深水」里其实有一批**具名可装配的公开方法**尚未被任何断言覆盖：`JSONObject` 的 `getAnnotation` / `getAnnotationDepth` / `write` / `optEnum` / `optNumber` / `optQuery` / `toMap` / `populateMap` 与 `JSONArray` 的 `optEnum` / `optNumber` / `similar` / `toString` / `optBoolean` / `optJSONArray` / `optJSONObject`，`MutableObjectDataMutableGameObject` 的 `readSLKTag` / `readSLKTagInt` / `readSLKTagFloat` / `readSLKTagBoolean` 的 Data*/useSpecific 分派（约 57 行）、`getName` 与 `getFieldStringFromSLKs` 剩余分支，以及 `MutableObjectData.copySelectedObjects` / `get` / `mergeChangset`。`core/test/` 已有 `JSONObjectOptContractTest` / `JsonArrayRemainingContractTest` / `JsonSerializationContractTest` / `JsonRemainingHelpersContractTest`、`MutableObjectDataFixture` / `RecordingMutableObjectDataChangeListener` / `MutableGameObjectFieldContractTest` / `MutableGameObjectNameContractTest` 等成熟的内存装配与断言基建，可在既有断言之外补不同等价类，不重复既有断言。

同时还有一组此前十批从未选过、装配成本低的新面：`parsers/jass` 的纯 Java 文本生成器 `JassTextGeneratorImpl1`（61 行 / 10 分支，14 个公开方法均为确定性字符串生成）与 `JassTextGeneratorType`，`abilitybuilder/parser` 的 `AbilityBuilderConfiguration`（68/0）/`AbilityBuilderParser`（25/0）配置值对象，`abilitybuilder/types/definitions/impl` 的 `CAbilityTypeDefinitionAbilityTemplateBuilder`（47/26）与 `CAbilityTypeDefinitionAbilityBuilder`（44/28），`abilitybuilder/parser/template` 的 `StatBuffFromDataField`（68/20），以及 `simulation/CGameplayConstants`（89/24，可用内存 DataTable 装配）。两者合计主选约 600–700 行 / 300 个分支，且分支价值高于第十批以值对象为主的选点（第十批 +439 行但仅 +75 分支），是本轮装配成本最低、行与分支增量最均衡的下一批。另有 `rendersim`、`combat/attacks/listeners`、`abilities/targeting`、`util`、`ui/dialog`、`camera` 剩余小值对象约 700 行 / 130 分支可作备选凑数面，视实测决定深度。

其余模块按既有口径复核仍不适合作为本批：`core` 的 `parsers/jass`（10176 行）、`viewer5/handlers/w3x/ui`（6754 行）、`simulation`（6120 行）、`parsers/fdf`（1424 行）需图形上下文或 `CSimulation` 状态；`parsers/jass` 其余 36 个干净文件为 `JassNative*` / `CommonEnvironmentInitPart3` 机械拆分零件，需 JASS 运行时与 CUnit/CSimulation；`viewer5/handlers/mdx` 的 `SdSequence` / `AnimatedObject` 经 `Sd` 依赖 `MdxModel` 图形上下文；`CUnitMethodsPart2`（153/574）需 `CUnit` 游戏状态；`parsers/jass/scope` 的 `CommonTriggerExecutionScope`（297/1）需 GameUI；`com/hiveworkshop/rms/parsers/mdlx` 剩余 3948 个分支主要来自 `readMdl` 机械拆分遗留的 `throw new IllegalStateException("unreachable")` 死代码；`casc/{trash,storage,vfs}`、`MPQArchive` / `MpqDataSource` / `CascDataSource` 需真实文件路径、内存 `Storage` 桩与合法 TVFS 二进制根内容。`desktop` 剩余 3597 行 / 1496 分支需音频设备、LWJGL / Swing 窗口或 `io/nayuki/flac/app` 的真实文件与 GUI；`server` 165 行 / 68 分支中 `InRAMUserManager` 走 `users.db` 文件副作用、`HostedGame` 走临时文件、main 与 bootstrap 走真实端口；`shared` 236 行 / 56 分支主要是 protoc 生成源码与 `WarsmashServer` 的 UDP 端口；`jassparser` 手写口径 60.77%，剩余 2250 行中 `JassParser.java`（1700 行）为 ANTLR 生成源码，其余约 550 行已由两批深挖；`fdfparser` 手写口径 98.56%。

## What Changes

- 在 `core/test/` 新增断言型回归单测，覆盖 `JSONObject` / `JSONArray` 的注解、缩进写出、类型化 option、查询、Map 视图与 bean 装配剩余分支，`MutableObjectDataMutableGameObject` 的 `readSLKTag*` Data*/useSpecific 分派、`getFieldStringFromSLKs` 与 `getCode` 剩余分支，`MutableObjectData.copySelectedObjects` / `get` / `mergeChangset`，`JassTextGeneratorImpl1` 的确定性文本生成与匿名函数构造，以及 abilitybuilder 配置/模板/定义类与 `CGameplayConstants` 的字段往返、默认值与英文失败原因；全部用固定内存字节数组、内存文本流与固定输入，不启动窗口、OpenGL 上下文、音频设备、真实端口或 `CSimulation` 对局，不加载正版 War3 资产与真实文件。
- 复用 `core/build.gradle` 既有 JUnit 5 接线与 `core/test/` 内存装配基建，新增具名装配辅助类独立文件；不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 `coverageMinimums`、CI 步骤与 16 项门禁。
- 在 Debian 13 VM 实测 `./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `core-json-option-abilitybuilder-regression-tests`：用内存装配与固定输入验证 `core` 剩余 JSON option/注解/写出方法、可变对象数据 SLK 标签分派、JASS 文本生成与 abilitybuilder 配置/模板值对象的可观察结果和失败原因。

### Modified Capabilities

无。不改 `module-coverage-convergence`、`test-coverage-tracking` 与既有 `core-*-regression-tests` 的既有需求，六模块汇总口径、按模块下限与变更行门禁分母均不变。

## Impact

- 改动限于 `core/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
