# Proposal

## Why

`cover-core-deep-water-branch-and-mdlx-chain-logic` 已归档，本机 HEAD `8256ffb8` 同步到 Debian 13 VM 并重建 git 基线后复核最新 JaCoCo XML 与 `python tools/warsmash.py coverage`：六模块含生成源码总行 24.61%（29180/118563）、总分支 17.57%（8382/47711），`core` 行 19.72%（16256/82441）、分支 13.75%（4705/34222），手写源码口径同源复核一致。按「干净文件 + 未被既有 `core/test/` 文件引用 + 平台无关」反查，仍有 175 个干净文件、3816 行 / 1868 个分支从未被任何测试引用，其中 `LocalDataFiles`、`Storage`、`CascDataSource`、`MPQArchive`、`War3Map`、`SdSequence` / `AnimatedObject`、`CUnitMethodsPart2`、`CommonEnvironmentInitPart3`、`MakeMeTFTBeROC`、`parsers/jass` 的 `JassNative*` 拆分零件与 `behaviors/build` 两个 Visitor 按既有口径需真实文件路径、TVFS 二进制根、图形上下文、`CSimulation` 状态、JASS 运行时或约 30 个能力类型，明确排除。低垂果实耗尽后按未覆盖行反查所属方法，第十八批改选四组仍可装配的深水残余：其一是 `JSONObject` 的 `JSONTokener` 构造语法失败原因、`writeValue` 的 Map/Collection/数组/Enum/Number/JSONString 分派与 Map 构造 null 键（约 35 行 / 10 分支）；其二是 `StandardObjectData` 16 个 `getStandard*` 入口共 32 行全是 `catch (IOException)` 包装分支，可用只对世界编辑字符串放行的具名 `FailingDataSource` 逐个断言 `RuntimeException` 与 IOException 原因；其三是 `MutableObjectDataMutableGameObject.getName` 的 7 种 `MutableObjectDataWorldEditorDataType` 分派、BUFF 回退与 WESTRING_UNKNOWN（约 30 行 / 20 分支），可用不同 `expectedKind` 的 `War3ObjectDataChangeset` 与内存 SLK/元数据表装配；其四是两个 `Warcraft3Map*ObjectData.load` 的约 21 个 `dataSource.has("war3map*.w3*")` 地图变更集文件分支（各 41 行 / 33 分支），可用既有标准数据内存装配加上按扩展名构造的空 changeset 二进制逐项断言请求路径。主选约 115 行 / 80 分支。其余模块与高成本包按既有口径复核仍不适合作为本批：`desktop` 剩余需音频设备、LWJGL / Swing 窗口或真实文件；`server` 165 行 / 68 分支走 `users.db`、临时文件与真实端口；`shared` 236 行 / 56 分支主要是 protoc 生成源码与 UDP 端口；`jassparser` 手写剩余主导为 ANTLR 生成源码；`fdfparser` 手写口径 98.56%。

## What Changes

- 在 `core/test/` 新增断言型回归单测，覆盖 JSON 构造语法失败与写出值分派、标准对象数据 IO 失败包装、可变游戏对象名称的编辑器类别分派、两个地图对象数据 load 的全部变更集文件分支；全部用固定内存文本、内存字节表、具名 `FailingDataSource`、内存 SLK/元数据表与空 changeset 二进制，不启动窗口、OpenGL 上下文、音频设备、真实端口或 `CSimulation` 对局，不加载正版 War3 资产与真实文件。
- 新增 1 个具名装配辅助类独立文件（`FailingDataSource`）以守 H1 一文件一主体；不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 `coverageMinimums`、CI 步骤与 16 项门禁。
- 在 Debian 13 VM 实测 `./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `core-json-syntax-objectdata-variants-regression-tests`：用内存文本、内存字节缓冲与具名数据源验证 `core` 的 JSON 语法/写出分派、标准对象数据 IO 失败包装、编辑器类别名称分派与地图变更集文件分派的可观察结果与失败原因。

### Modified Capabilities

无。不改 `module-coverage-convergence`、`test-coverage-tracking` 与既有 `core-*-regression-tests` 的既有需求，六模块汇总总口径、按模块下限与变更行门禁分母均不变。

## Impact

- 改动限于 `core/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
