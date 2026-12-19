# Proposal

## Why

`cover-core-casc-config-and-scattered-value-logic` 已归档，本机 HEAD `f803197b` 同步到 Debian 13 VM 并重建 git 基线后复核最新 JaCoCo XML 与 `python tools/warsmash.py coverage`：六模块含生成源码总行 24.50%（29043/118563）、总分支 17.27%（8242/47711），`core` 行 19.55%（16119/82441）、分支 13.34%（4565/34222），手写源码口径同源复核一致。按「干净文件 + 未被既有 `core/test/` 文件引用 + 平台无关」反查，仍有 177 个干净文件、3915 行 / 1972 个分支从未被任何测试引用，其中 `LocalDataFiles`、`Storage`、`CascDataSource`、`MPQArchive`、`War3Map`、`SdSequence` / `AnimatedObject`、`CUnitMethodsPart2`、`CommonEnvironmentInitPart3`、`MakeMeTFTBeROC`、`parsers/jass` 的 `JassNative*` 拆分零件与 `behaviors/build` 两个 Visitor 按既有口径需真实文件路径、TVFS 二进制根、图形上下文、`CSimulation` 状态、JASS 运行时或约 30 个能力类型，明确排除。低垂果实逐渐耗尽后，第十七批转向**深水类的具名方法与分派分支**：按未覆盖行反查所属方法，发现 `HashedGameObject`(50/58) 的 `getName` 回退链、`getFieldWithDefaultValue` 边界与 `toString` 完全未被覆盖——既有 `HashedGameObjectNameContractTest` 测的是覆盖 `getName` 的 `Element` 子类，机械拆分留下两份平行实现；`WarcraftObject`(42/20) 的名称回退链亦有同构残余；`DataTable`(78/85) 的 `readTXT` / `readSLK` 仍有 BOM、注释、引号、列表、flipMode 与 skip 分支；`MdlxGenericObject`(25/15)、`MdlxAnimatedObject`(20/5) 与 `WrappedMdlTokenIterator`(40/88) 可通过内存字节缓冲、内存 MDL token 流与一个具名 `MdlxGenericObject` 子类装配，覆盖头部标志、时间线分派、token 属性写入与未知 token 返回。主选约 140 行 / 140 分支，以分支深挖为主。其余模块与高成本包按既有口径复核仍不适合作为本批：`desktop` 剩余需音频设备、LWJGL / Swing 窗口或真实文件；`server` 165 行 / 68 分支走 `users.db`、临时文件与真实端口；`shared` 236 行 / 56 分支主要是 protoc 生成源码与 UDP 端口；`jassparser` 手写剩余主导为 ANTLR 生成源码；`fdfparser` 手写口径 98.56%。

## What Changes

- 在 `core/test/` 新增断言型回归单测，覆盖哈希游戏对象本体与 `WarcraftObject` 的名称回退链/本地化/后缀/数值边界、`DataTable` 的内存 TXT/SLK 解析等价类、MDLX 泛型对象头部标志/时间线分派/二进制往返与 token 迭代器；全部用固定内存字节、内存文本流、内存 `DataTable` / `Element`、既有 `FixedLocalizedStringBundle` 与具名装配辅助类，不启动窗口、OpenGL 上下文、音频设备、真实端口或 `CSimulation` 对局，不加载正版 War3 资产与真实文件。
- 新增 3 个具名装配辅助类独立文件（`FixedHashedGameObject`、`FixedObjectData`、`FixedMdlxGenericObject`）以守 H1 一文件一主体；不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 `coverageMinimums`、CI 步骤与 16 项门禁。
- 在 Debian 13 VM 实测 `./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `core-deep-water-branch-mdlx-chain-regression-tests`：用内存字节缓冲、内存文本流与具名装配辅助类验证 `core` 深水类的名称回退链、文本解析等价类与 MDLX 时间线/token 分派的可观察结果与失败原因。

### Modified Capabilities

无。不改 `module-coverage-convergence`、`test-coverage-tracking` 与既有 `core-*-regression-tests` 的既有需求，六模块汇总总口径、按模块下限与变更行门禁分母均不变。

## Impact

- 改动限于 `core/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
