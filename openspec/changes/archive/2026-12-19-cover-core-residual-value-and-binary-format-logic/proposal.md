# Proposal

## Why

`cover-core-json-option-and-abilitybuilder-logic` 已归档并推送，本机 HEAD `fb06d7e4` 同步到 Debian 13 VM 后复核 VM 上最新 JaCoCo XML 与 `python tools/warsmash.py coverage` / `coverage --exclude-generated`，六模块含生成源码总行 22.64%（26845/118563）、总分支 16.74%（7987/47711），手写源码总行 22.26%（21410/96187）、总分支 16.86%（6531/38737）；`core` 在两套口径下行 16.89%（13921/82441）、分支 12.59%（4310/34222）。第十一批主要收口了 JSON option/注解、JASS 文本生成、abilitybuilder 配置与 `CGameplayConstants` 构造，剩余洼地按未覆盖行反查所属方法后仍有可装配的公开方法：`JSONObject.getAnnotationDepth`（10 行）/ `getAnnotation`（8）/ `write`（6）/ `populateMap`（3）、`Compression.blockDecompress2`（11）/ `blockDecompress`（10）/ `sector*`（约 18）、`HashedGameObject.getName`（22）、`MutableObjectDataMutableGameObject.getName`（14）/ `getFieldStringFromSLKs`（7）、`MutableObjectData.copySelectedObjects`（10）/ `get`（7）、`CGameplayConstants` 的 `getTableValue`（5）与剩余字段 getter（约 20）。

同时复核发现一批此前十一批从未选过、装配成本低的纯 Java 新面，按干净文件口径统计共 22 个包、211 个干净文件、2216 行 / 1460 分支：内存二进制格式链 `com/hiveworkshop/rms/util`（`BinaryWriter` 25/9，`BinaryReader` 已有对称装配手法）、`com/hiveworkshop/blizzard/casc/storage`（84/28，`IndexFile` 56/10 与 `BankStream` 24/14 接受 `ByteBuffer`）、`mpq/compression`（79/60）；静态工具与适配器 `com/google/gson/typeadapters`（38/22，`RuntimeTypeAdapterFactory` 9/8 与 `RuntimeTypeAdapterFactoryTypeAdapter` 29/14）、`com/etheller/warsmash/util`（73/41，`ListItemMapProperty` 19/8 与 `AbstractListItemProperty` 13/4）、`simulation/orders`（27/14）；零散值对象与分派 `simulation/state`（27/2）、`environment`（35/0）、`camera`（44/14）、`ui/dialog`（41/2）、`players`（114/7）、`abilities/targeting`（83/10）、`rendersim`（118/42）、`rendersim/ability`（77/4）、`combat/attacks/listeners`（72/1）、`parsers/fdf`（88/32）、`viewer5`（343/104，`Emitter` 37/12 与 `SimpleScene` 36/20）。这些文件均无 `com.badlogic` / `org.lwjgl` / `java.awt` / `javax.swing` / `Gdx` / `CSimulation` 依赖，`core/test/` 已有 `BinaryReaderContractTest`、`MemoryDataSource`、`MutableObjectDataFixture` 等成熟内存装配基建，可用固定字节数组与内存表补断言，不重复既有断言。主选约 900–1100 行 / 400 分支，是本轮边际收益/装配成本比最合理的下一批。

其余模块按既有口径复核仍不适合作为本批：`core` 的 `parsers/jass`（733 行干净文件）为 `JassNative*` / `CommonEnvironmentInitPart3` 机械拆分零件，需 JASS 运行时与 CUnit/CSimulation；`viewer5/handlers/mdx` 的 `SdSequence`（114/84）/ `AnimatedObject`（67/44）经 `Sd` 依赖 `MdxModel` 图形上下文；`simulation` 的 `CUnitMethodsPart2`（153/574）需 `CUnit` 游戏状态；`parsers/jass/scope` 的 `CommonTriggerExecutionScope`（297/1）需 GameUI；`com/hiveworkshop/rms/parsers/mdlx` 剩余 3948 个分支主要来自 `readMdl` 机械拆分遗留的 `throw new IllegalStateException("unreachable")` 死代码；`mpq` 的 `MPQArchive`（145/80）/ `ArchivedFile`（61/52）与 `casc/{trash,vfs}` 需真实文件路径、内存 `Storage` 桩与合法 TVFS 二进制根内容；`SequenceUtils.randomSequence`（25 行/7 组）需 `MdxComplexInstance` 模型实例。`desktop` 剩余 3597 行 / 1496 分支需音频设备、LWJGL / Swing 窗口或 `io/nayuki/flac/app` 的真实文件与 GUI，FLAC 高阶路径已由 `cover-desktop-flac-remaining-logic` 列为 Non-Goals；`server` 165 行 / 68 分支中 `InRAMUserManager`（76/28）走 `users.db` 文件副作用、`HostedGame`（40/24）走临时文件、main 与 bootstrap 走真实端口；`shared` 236 行 / 56 分支主要是 protoc 生成源码与 `WarsmashServer` 的 UDP 端口；`jassparser` 手写口径 60.77%，剩余 2250 行中 `JassParser.java`（1700 行）为 ANTLR 生成源码，其余约 550 行已由两批深挖；`fdfparser` 手写口径 98.56%。

## What Changes

- 在 `core/test/` 新增断言型回归单测，覆盖 `BinaryWriter` 的定长/数组/浮点写出与位置移动、CASC `IndexFile` / `BankStream` 的内存字节解析与英文失败原因、`Compression` 的严格模式与不支持掩码/大小失败原因、`RuntimeTypeAdapterFactory` 的子类型注册与 Gson 往返、`ListItemMapProperty` / `AbstractListItemProperty` 与 `OrderIdUtils` 的静态映射和比较，以及零散值对象/分派类与 `viewer5` 基础类的可观察结果；全部用固定内存字节数组、内存表与固定输入，不启动窗口、OpenGL 上下文、音频设备、真实端口或 `CSimulation` 对局，不加载正版 War3 资产与真实文件。
- 视实测深度补 `JSONObject` / `JSONArray` 的注解层级与写出剩余分支、`HashedGameObject.getName`、`MutableObjectData*` 的剩余分派、`CGameplayConstants` 剩余 getter 与 `Warcraft3MapObjectData` / `Warcraft3MapRuntimeObjectData` 的静态链；复用既有内存装配基建，新增具名装配辅助类独立文件。
- 复用 `core/build.gradle` 既有 JUnit 5 接线，不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 `coverageMinimums`、CI 步骤与 16 项门禁。
- 在 Debian 13 VM 实测 `./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `core-residual-value-binary-format-regression-tests`：用内存字节装配与固定输入验证 `core` 剩余二进制写出/解析、静态工具与适配器、零散值对象/分派类及深水残余具名方法的可观察结果和失败原因。

### Modified Capabilities

无。不改 `module-coverage-convergence`、`test-coverage-tracking` 与既有 `core-*-regression-tests` 的既有需求，六模块汇总口径、按模块下限与变更行门禁分母均不变。

## Impact

- 改动限于 `core/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
