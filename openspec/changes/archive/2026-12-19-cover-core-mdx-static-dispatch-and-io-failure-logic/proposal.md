# Proposal

## Why

`cover-core-json-syntax-and-objectdata-variants-logic` 已归档且已由程序员推送，本机 HEAD `418e5b53` 同步到 Debian 13 VM 并重建 git 基线后复核最新 JaCoCo XML 与 `python tools/warsmash.py coverage`：六模块含生成源码总行 24.71%（29294/118563）、总分支 17.73%（8460/47711），`core` 行 19.86%（16370/82441）、分支 13.98%（4783/34222），手写源码口径同源复核一致。按「干净文件 + 未被既有 `core/test/` 文件引用 + 平台无关」反查，仍有 175 个干净文件、3816 行 / 1868 个分支从未被任何测试引用，其中 `LocalDataFiles`、`Storage`、`CascDataSource`、`MPQArchive`、`War3Map`、`SdSequence` / `AnimatedObject`、`CUnitMethodsPart2`、`CommonEnvironmentInitPart3`、`MakeMeTFTBeROC`、`parsers/jass` 的 `JassNative*` 拆分零件与 `behaviors/build` 两个 Visitor 按既有口径需真实文件路径、TVFS 二进制根、图形上下文、`CSimulation` 状态、JASS 运行时或约 30 个能力类型，明确排除。按未覆盖行反查所属方法，第十九批改选五组仍可装配的纯静态/内存分派与 IO 失败分支：其一是 `viewer5/handlers/mdx` 的 `FilterMode`(30/20) 两个静态分派方法与 `MdlxLayerFilterMode2` / `MdlxParticleEmitter2FilterMode2` 枚举工具，全部返回编译期确定的 OpenGL 混合常量数组，无需图形上下文；其二是 `IntersectableBox` / `IntersectableSphere`(25/4) 的射线相交，仅需内存 `Ray` / `Vector3` 与 `MdxNode` 的 LibGDX 矩阵（纯数学）；其三是 `MdxShaders`(16/0) 的着色器源拼接静态方法与静态字段，调用即触发类初始化与三个分段方法；其四是 `DataTable` 的 `readTXT` / `readSLK` 文件与流入口共 17 行 `catch (IOException)` 包装分支，可用具名 `FailingInputStream` 与不存在的 `File` 装配；其五是 `Compression` 的 `blockDecompress` / `blockDecompress2` 组合掩码链（83/60 中的可装配部分），可用固定掩码扇区与内存缓冲断言英文失败原因。主选约 105 行 / 45 分支。其余模块与高成本包按既有口径复核仍不适合作为本批：`desktop` 剩余需音频设备、LWJGL / Swing 窗口或真实文件；`server` 165 行 / 68 分支走 `users.db`、临时文件与真实端口；`shared` 236 行 / 56 分支主要是 protoc 生成源码与 UDP 端口；`jassparser` 手写剩余主导为 ANTLR 生成源码；`fdfparser` 手写口径 98.56%。

## What Changes

- 在 `core/test/` 新增断言型回归单测，覆盖 MDX 过滤模式静态分派与枚举工具、盒体/球体射线相交、着色器源拼接、数据表 IO 失败包装与压缩组合掩码链的失败原因；全部用固定枚举、内存字节缓冲、内存射线与矩阵、具名 `FailingInputStream` 与不存在的 `File`，不启动窗口、OpenGL 上下文、音频设备、真实端口或 `CSimulation` 对局，不加载正版 War3 资产与真实文件。
- 新增 1 个具名装配辅助类独立文件（`FailingInputStream`）以守 H1 一文件一主体；不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 `coverageMinimums`、CI 步骤与 16 项门禁。
- 在 Debian 13 VM 实测 `./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `core-mdx-static-dispatch-io-failure-regression-tests`：用固定枚举、内存几何与内存字节缓冲验证 `core` 的 MDX 静态分派、射线相交、着色器源拼接、数据表 IO 失败包装与压缩掩码链失败原因。

### Modified Capabilities

无。不改 `module-coverage-convergence`、`test-coverage-tracking` 与既有 `core-*-regression-tests` 的既有需求，六模块汇总总口径、按模块下限与变更行门禁分母均不变。

## Impact

- 改动限于 `core/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
