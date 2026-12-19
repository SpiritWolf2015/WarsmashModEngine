# Proposal

## Why

`cover-core-trigger-scope-and-residual-catch-logic` 已归档且已由程序员推送，本机 HEAD `38502fbb` 同步到 Debian 13 VM 并重建 git 基线后复核最新 JaCoCo XML 与 `python tools/warsmash.py coverage`：六模块含生成源码总行 25.06%（29715/118563）、总分支 17.84%（8512/47711），`core` 行 20.37%（16791/82441）、分支 14.13%（4835/34222），手写源码口径同源复核一致。按「干净文件 + 未被既有测试引用 + 未覆盖行 ≥8」复核六模块，未引用大面仍以 `core` 140 个文件 / 3592 行 / 1841 分支为主，`desktop` 12 / 658 / 325、`shared` 8 / 88 / 0、`server` 1 / 15 / 0、`jassparser` 5 / 1192 / 826（ANTLR 生成源码主导）、`fdfparser` 0；其中 `desktop` 的 FLAC app 工具与 brainstorm、`shared` 的 `WarsmashServerAnon*`、`jassparser` 的 `JassLog`、生成源码与 `core` 的高成本包按既有口径排除。第二十批通过误判复核找到 `CommonTriggerExecutionScope` 这一纯 Java 顺序大面，第二十一批沿用「未覆盖行多、未覆盖分支少」反查，主选三组可装配的顺序/值对象契约：其一是 `CUnitType`(174/4) —— 85 参数构造加约 70 个 getter 的纯值对象，含 `java.awt.image.BufferedImage` 字段但构造可传 null，可用反射按参数类型生成固定输入并反射枚举全部 getter 断言字段往返；其二是 `behaviors/build` 的 `AbilityDisableWhileUpgradingVisitor` / `AbilityDisableWhileUnderConstructionVisitor`（合计 155/6，此前批次按「依赖约 30 个能力类型」排除），可用反射枚举全部 `accept` 重载并传 null 参数，断言平凡重载返回 null、读取能力的重载按公开契约抛 `NullPointerException`；其三是 `MdlxParticleEmitter`(82/230) 的 7 个 setter/getter 值对象残余（约 20 行 / 0 分支），`readMdl` 机械拆分死代码仍排除。主选约 200 行 / 0 分支，以字段契约为主。其余模块与高成本包按既有口径复核仍不适合作为本批：`core` 的 `CommonEnvironment` / `CommonEnvironmentInitPart*` / `ConfigEnvironment` / `JassAIEnvironment`（JASS 运行时注册）、`MeleeUIMainPart*` 与 `GameUI` 链、`WarsmashTestGame*`（演示程序需 GL）、`CUnitMethodsPart*` / `CUnit` / `CSimulation`（游戏状态）、`MdlxParticleEmitter2` / `MdlxLayer` / `MdlxGeoset`（拆分死代码）、`VirtualFileSystem` / `LocalDataFiles`（真实路径/TVFS 二进制根）；`shared` 的 protoc 生成源码与 UDP 端口；`server` 的 `users.db` 与真实端口；`fdfparser` 手写口径 98.56%。

## What Changes

- 在 `core/test/` 新增断言型回归单测，覆盖 `CUnitType` 全字段构造/读取契约、两个建造能力禁用访问器的 `accept` 重载分派、`MdlxParticleEmitter` 可变字段默认值与往返；全部用反射生成的固定构造参数、内存 null 目标与固定浮点/字符串，不启动窗口、OpenGL 上下文、音频设备、真实端口或 `CSimulation` 对局，不加载正版 War3 资产与真实文件。
- 不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 `coverageMinimums`、CI 步骤与 16 项门禁；新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
- 在 Debian 13 VM 实测 `./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `core-unit-type-value-object-contracts-regression-tests`：用反射生成的固定构造参数与内存目标验证 `core` 单位类型值对象、建造能力访问器分派与 MDLX 粒子发射器值对象的可观察结果。

### Modified Capabilities

无。不改 `module-coverage-convergence`、`test-coverage-tracking` 与既有 `core-*-regression-tests` 的既有需求，六模块汇总总口径、按模块下限与变更行门禁分母均不变。

## Impact

- 改动限于 `core/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。
