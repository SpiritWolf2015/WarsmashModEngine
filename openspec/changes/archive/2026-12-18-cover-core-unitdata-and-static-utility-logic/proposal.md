# Proposal

## Why

`cover-core-json-util-and-codec-logic` 已归档，六模块含生成源码总行 20.87%（24740/118563）、总分支 15.58%（7432/47711），手写源码总行 20.07%（19305/96187）、总分支 15.43%（5976/38737）；`core` 在两套口径下行 14.33%（11816/82441）、分支 10.97%（3755/34222）。按 VM 上最新 JaCoCo XML 逐包复核，上批 design 列出的 16 个低装配成本纯 Java 包中，JSON / util 值对象 / 压缩算法 / w3x 小格式共 11 个包已由上批 7 个测试文件覆盖（854 行 / 477 分支），但 `com/etheller/warsmash/units`（244 行 / 239 分支）、`units/manager`（195 / 215）、`parsers/w3x/objectdata`（128 / 104）、`parsers/w3x/unitsdoo`（97 / 43）、`parsers/w3x/doo`（39 / 17）五个包的未覆盖数与上批 design 表格逐项一致，即上批 tasks 3.2 描述的「`units` / `units/manager` / `units/collapsed` 剩余值对象断言回归」实际只落到 `units/collapsed`，这五个包共 703 行 / 618 个分支仍是零增量洼地。

同口径下还有一批此前未选的纯 Java 静态工具与配置/枚举值对象包：`com/hiveworkshop/rms/util`（63 / 23，主导为 `BinaryReader`）、`mpq/util`（36 / 8，主导为 `Cryption`）、`viewer5/handlers/w3x/simulation/config`（78 / 11，`War3MapConfig` / `CBasePlayer`）、`viewer5/handlers/w3x/simulation/trigger/enumtypes`（187 / 12，18 个小枚举），以及 `viewer5/handlers/w3x` 内的 `Variations`（140 / 4）与 `SecondaryTag`（68 / 10）等纯静态常量/枚举类。连同前述五个遗留包与 `com/hiveworkshop/json`（153 / 153）、`com/etheller/warsmash/util`（243 / 157）、`mpq/compression`（80 / 61）的上批残余分支，共 12 个包、110 个源码文件、1543 行 / 1043 个分支未覆盖，全部无 `com.badlogic` / `org.lwjgl` / `java.awt` / `javax.swing` 导入与 `Gdx` / `CSimulation` 引用。`core/test/` 已有 `MutableObjectDataTest`、`DataTableTest` / `ElementTest`、`War3MapDooTest` / `War3MapUnitsDooTest`、`Warcraft3MapRuntimeObjectDataTest`、`War3MapConfigTest`、`CompressionContractTest` 与 `JSONObjectOptContractTest` 等成熟的内存字节数组、内存文本流与具名装配辅助基建。

其余模块按既有口径复核仍不适合作为本批：`core` 的 `parsers/jass`（10176 行）、`viewer5/handlers/w3x/ui`（6754 行）、`simulation`（6120 行）、`parsers/fdf`（1424 行）需图形上下文或 `CSimulation` 状态；`casc/{trash,storage,vfs}`、`mpq` / `datasources` 需真实文件路径、内存 `Storage` 桩与合法 TVFS 二进制根内容；`com/hiveworkshop/rms/parsers/mdlx` 剩余分支主要来自 `readMdl` 机械拆分遗留死代码；`desktop` 剩余 `io/nayuki/flac/app` CLI/GUI 入口、`AdvancedFlacEncoder` / `SeekableFileFlacInput` 高阶路径与音频/LWJGL 包需真实文件、GUI 或设备；`server` 剩余 165 行中 `InRAMUserManager` 走 `users.db` 文件副作用、`HostedGame` 走临时文件与真实端口；`shared` 手写口径 82.31%，剩余主要是 protoc 生成源码与 `WarsmashServer` 的 UDP 端口；`jassparser` 主导剩余是 ANTLR 生成的 `JassParser.java`（1700 行），其余约 550 行上批已深挖；`fdfparser` 手写口径 98.56%。用固定内存输入逐项断言单位数据容器、可变对象数据、地图对象数据变更集、小端解析剩余字段与静态工具/枚举的确定结果，是本轮装配成本最低、覆盖增量最明显的下一批。

## What Changes

- 在 `core/test/` 新增断言型回归单测，覆盖 `DataTable` / `Element` / `HashedGameObject` / `MutableObjectData` / `MutableObjectDataMutableGameObject` 的剩余值对象与变更通知分支，`Warcraft3MapObjectData` / `Warcraft3MapRuntimeObjectData` 的变更集分派，`Unit` / `War3MapDoo` 等 w3x 小格式剩余字段往返与默认值，`BinaryReader` / `Cryption` / `Compression` 的静态工具与分派剩余分支，以及 `War3MapConfig` / `CBasePlayer`、trigger 枚举与 `Variations` / `SecondaryTag` 等纯静态常量/枚举的确定值；全部用固定内存字节数组、内存文本流与固定输入，不启动窗口、OpenGL 上下文、音频设备、真实端口或 `CSimulation` 对局，不加载正版 War3 资产与真实文件。
- 复用 `core/build.gradle` 既有 JUnit 5 接线与 `core/test/` 内存装配基建，新增具名装配辅助类独立文件；不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 `coverageMinimums`、CI 步骤与 16 项门禁。
- 在 Debian 13 VM 实测 `./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `core-unitdata-static-utility-regression-tests`：用内存字节数组与固定输入验证 `core` 上批遗留的单位数据/对象数据容器、w3x 小格式剩余字段、静态工具与配置/枚举值对象的可观察结果和失败原因。

### Modified Capabilities

无。不改 `module-coverage-convergence`、`test-coverage-tracking` 与既有 `core-*-regression-tests` 的既有需求，六模块汇总口径、按模块下限与变更行门禁分母均不变。

## Impact

- 改动限于 `core/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
