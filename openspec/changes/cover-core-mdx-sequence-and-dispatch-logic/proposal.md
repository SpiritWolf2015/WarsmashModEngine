# Proposal

## Why

`cover-core-unitdata-and-static-utility-logic` 已归档，六模块含生成源码总行 21.40%（25372/118563）、总分支 15.83%（7554/47711），手写源码总行 20.73%（19937/96187）、总分支 15.74%（6098/38737）；`core` 在两套口径下行 15.10%（12448/82441）、分支 11.33%（3877/34222）。按 VM 上最新 JaCoCo XML 复核，上批 12 个包已收口 632 行 / 122 分支，但仍有 1127 行 / 936 分支的深水残余（`units` 234/229、`util` 243/157、`units/manager` 172/194、`com/hiveworkshop/json` 153/153、`parsers/w3x/objectdata` 128/104、`mpq/compression` 80/61 及其余 7 包约 117/30），主导是 `JSONObject`（109/114）、`MutableObjectDataMutableGameObject`（112/135）、`Compression`（80/61）更隐蔽的等价类与 `objectdata` 的 `load` 静态链（需 `StandardObjectData` 与大量内存 SLK 表），边际装配成本已明显上升。

按「平台无关、无设备、断言型」判据重新筛选后，`core` 内仍有一批此前八批从未选过的纯 Java 静态数据/值对象链：`com/etheller/warsmash/viewer5/handlers/mdx` 干净文件 973 行 / 386 分支（47/82 文件，主导 `SdSequence` 114/84、`Sd` 78/22、`SetupGroups` 75/50、`AnimatedObject` 67/44、`GenericObject` 66/40、`Sequence` 44/14）、`com/etheller/warsmash/viewer5/handlers/w3x` 干净文件 329/154（`SequenceUtils` 173/102）、`simulation/combat` 129/122（`CTargetType` 80/110、`CWeaponType` 20/4）、`camera` 干净文件 154/60（`CameraSetup` 73/44）、`simulation/data` 干净文件 141/56（`CUpgradeData` 110/46）、`mpq` 中排除 `MPQArchive`（145/80，需真实文件）后的 146/94（`ArchivedFile` 61/52）。主选 6 包约 1872 行 / 872 个分支未覆盖，全部无 `com.badlogic` / `org.lwjgl` / `java.awt` / `javax.swing` 导入与 `Gdx` / `CSimulation` 引用，且 `Sequence` 可由内存 `MdlxSequence` + `Bounds` 装配、`Sd` 静态表与 `CTargetType.parseTargetType` / `parseTargetTypeSet` 为纯静态确定性入口，`core/test/` 已有 `MdlxBinaryRoundTripTest`、`CompressionContractTest` / `CompressionRemainingContractTest`、`MemoryDataSource`、`MutableObjectDataFixture` 与固定内存字节/小端流装配基建。另有 `simulation/util`（214/8）与 `simulation/abilities/types/impl`（282/0）的转发类与 LevelData 值对象可作备选凑数面，视实测决定深度。

其余模块按既有口径复核仍不适合作为本批：`core` 的 `parsers/jass`（10176 行）、`viewer5/handlers/w3x/ui`（6754 行）、`simulation`（6120 行）、`parsers/fdf`（1424 行）需图形上下文或 `CSimulation` 状态；`casc/{trash,storage,vfs}`、`MPQArchive` / `MpqDataSource` / `CascDataSource` 需真实文件路径、内存 `Storage` 桩与合法 TVFS 二进制根内容；`com/hiveworkshop/rms/parsers/mdlx` 剩余 3948 个分支主要来自 `readMdl` 机械拆分遗留的 `throw new IllegalStateException("unreachable")` 死代码；`viewer5` 与 `simulation` 的 dirty 文件需 `ModelViewer` / `ModelInstance`（OpenGL 上下文）。`desktop` 剩余 3597 行 / 1496 分支需音频设备、LWJGL / Swing 窗口或 `io/nayuki/flac/app` 的真实文件与 GUI；`server` 165 行 / 68 分支中 `InRAMUserManager` 走 `users.db` 文件副作用、`HostedGame` 走临时文件、main 与 bootstrap 走真实端口；`shared` 236 行 / 56 分支主要是 protoc 生成源码与 `WarsmashServer` 的 UDP 端口；`jassparser` 2250 行 / 672 分支中 `JassParser.java`（1700 行）为 ANTLR 生成源码，其余约 550 行已深挖；`fdfparser` 手写口径 98.56%。用固定内存输入逐项断言 MDX 动画序列静态表与标签分派、目标类型解析、相机/升级/存档值对象，是本轮装配成本最低、覆盖增量最明显的下一批。

## What Changes

- 在 `core/test/` 新增断言型回归单测，覆盖 `Sd` / `SdSequence` / `Sequence` / `AnimatedObject` / `GenericObject` / `SetupGroups` 的静态表、动画序列构造与取值分支，`SequenceUtils.filterSequences` / `selectSequence` / `matchCount` 的标签分派，`CTargetType.parseTargetType` / `parseTargetTypeSet` 与各战斗枚举的确定结果，`CameraSetup` / `CameraPreset` / `CUpgradeData` / `ArchivedFile` 等内存值对象与失败原因；全部用固定内存字节数组、内存小端流与固定输入，不启动窗口、OpenGL 上下文、音频设备、真实端口或 `CSimulation` 对局，不加载正版 War3 资产与真实文件。
- 复用 `core/build.gradle` 既有 JUnit 5 接线与 `core/test/` 内存装配基建，新增具名装配辅助类独立文件；不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 `coverageMinimums`、CI 步骤与 16 项门禁。
- 在 Debian 13 VM 实测 `./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `core-mdx-sequence-dispatch-regression-tests`：用内存字节数组与固定输入验证 `core` 的 MDX 动画序列静态表与标签分派、目标类型解析、相机/升级/存档值对象的可观察结果和失败原因。

### Modified Capabilities

无。不改 `module-coverage-convergence`、`test-coverage-tracking` 与既有 `core-*-regression-tests` 的既有需求，六模块汇总口径、按模块下限与变更行门禁分母均不变。

## Impact

- 改动限于 `core/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
