# Proposal

## Why

`cover-core-mdx-sequence-and-dispatch-logic` 已归档，六模块含生成源码总行 21.98%（26055/118563）、总分支 16.39%（7822/47711），手写源码总行 21.44%（20620/96187）、总分支 16.43%（6366/38737）；`core` 在两套口径下行 15.93%（13131/82441）、分支 12.11%（4145/34222）。按 VM 上最新 JaCoCo XML 复核，上批收口的 MDX 序列链与分派链共 +683 行 / +268 分支，但 `core` 内仍有两组低装配成本洼地：其一是此前九批从未选过的纯 Java 玩家/触发器/单位值对象小包，其二是上批 12 个包深挖后剩余的更隐蔽等价类。

第一组按「源码无 `com.badlogic` / `org.lwjgl` / `java.awt` / `javax.swing` 导入与 `Gdx` / `CSimulation` 引用」筛出的干净文件口径：`simulation/players` 224 行 / 32 分支（25 个干净文件，`CPlayerColor` 30/4、`CRaceManager` 28/22）、`simulation/abilities/types/definitions/impl` 205/4（38 个干净文件）、`simulation/behaviors/build` 155/6（2 个干净文件）、`simulation/abilities` 128/24（`GetAbilityByRawcodeVisitor` 56/24、`COrderButton` 40/0）、`simulation/unit` 105/8（`CUnitTypeJass` 30/0、`NonStackingStatBuff` 15/0）、`parsers/jass/triggers` 81/12（`StringList` 14/4、`TriggerCondition` 8/0）、`simulation/config` 44/8（`War3MapConfig` 34/8），以及剩余 27 个 `CAbilityType*LevelData` 值对象 227/0，共约 1169 行 / 94 分支，多为枚举、值对象与内存管理器，可直接用固定输入断言。

第二组为上批 12 包的残余深水：`units/manager` 172/194（`MutableObjectDataMutableGameObject` 112/135、`MutableObjectData` 59/59）、`com/hiveworkshop/json` 153/153（`JSONObject` 109/114、`JSONArray` 25/21）、`units` 85/94（`HashedGameObject` 50/67）、`parsers/w3x/objectdata` 82/66、`mpq/compression` 80/61（`Compression` 80/61），共约 572 行 / 568 分支，且 `core/test/` 已有 `MutableObjectDataFixture` / `RecordingMutableObjectDataChangeListener`、`JSONObjectOptContractTest` / `JsonSerializationContractTest`、`CompressionContractTest` / `CompressionRemainingContractTest`、`HashedGameObjectContractTest`、`ObjectDataContainersContractTest` 等成熟的内存装配与断言基建。两组合计 13 个包、161 个干净文件、1741 行 / 662 个分支未覆盖，是本轮装配成本最低、覆盖增量最明显的下一批。

其余模块按既有口径复核仍不适合作为本批：`core` 的 `parsers/jass`（10176 行）、`viewer5/handlers/w3x/ui`（6754 行）、`simulation`（6120 行）、`parsers/fdf`（1424 行）需图形上下文或 `CSimulation` 状态；`casc/{trash,storage,vfs}`、`MPQArchive` / `MpqDataSource` / `CascDataSource` 需真实文件路径、内存 `Storage` 桩与合法 TVFS 二进制根内容；`com/hiveworkshop/rms/parsers/mdlx` 剩余分支主要来自 `readMdl` 机械拆分遗留的 `throw new IllegalStateException("unreachable")` 死代码；`viewer5/handlers/mdx` 的 `SdSequence` / `AnimatedObject` / `GenericObject` 经 `Sd` 依赖 `MdxModel` 图形上下文。`desktop` 剩余 3597 行 / 1496 分支需音频设备、LWJGL / Swing 窗口或 `io/nayuki/flac/app` 的真实文件与 GUI；`server` 165 行 / 68 分支中 `InRAMUserManager` 走 `users.db` 文件副作用、`HostedGame` 走临时文件、main 与 bootstrap 走真实端口；`shared` 236 行 / 56 分支主要是 protoc 生成源码与 `WarsmashServer` 的 UDP 端口；`jassparser` 手写口径 60.77%，剩余 2250 行中 `JassParser.java`（1700 行）为 ANTLR 生成源码，其余约 550 行已由 `converge-jassparser-coverage` 与 `cover-jassparser-ast-remaining-logic` 两批深挖；`fdfparser` 手写口径 98.56%。

## What Changes

- 在 `core/test/` 新增断言型回归单测，覆盖玩家枚举与 `CRaceManager` 分派、JASS 触发器与单位值对象、技能定义与 LevelData 值对象、`GetAbilityByRawcodeVisitor` / `COrderButton`、地图配置剩余分支，以及 `MutableObjectData` / `JSONObject` / `JSONArray` / `HashedGameObject` / `Compression` / 对象数据容器的残余等价类与英文失败原因；全部用固定内存字节数组、内存文本流与固定输入，不启动窗口、OpenGL 上下文、音频设备、真实端口或 `CSimulation` 对局，不加载正版 War3 资产与真实文件。
- 复用 `core/build.gradle` 既有 JUnit 5 接线与 `core/test/` 内存装配基建，新增具名装配辅助类独立文件；不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 `coverageMinimums`、CI 步骤与 16 项门禁。
- 在 Debian 13 VM 实测 `./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `core-player-trigger-value-regression-tests`：用内存装配与固定输入验证 `core` 的玩家/触发器/技能值对象小包与上批残余深水等价类的可观察结果和失败原因。

### Modified Capabilities

无。不改 `module-coverage-convergence`、`test-coverage-tracking` 与既有 `core-*-regression-tests` 的既有需求，六模块汇总口径、按模块下限与变更行门禁分母均不变。

## Impact

- 改动限于 `core/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
