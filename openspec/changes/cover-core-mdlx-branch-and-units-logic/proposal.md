# Proposal

## Why

`cover-jassparser-ast-remaining-logic` 已归档，`jassparser` 行覆盖 50.66%（3485/6879）、分支 33.24%；六模块含生成源码总行 18.18%（21554/118563）、总分支 12.26%，手写源码总行 16.76%（16119/96187）、总分支 11.34%。按 VM 上各模块 JaCoCo XML 复核剩余洼地：`desktop` 的 3642 未覆盖行集中在 `OpenALAudio` / `OggInputStream` / `OpenALMusic`（需音频设备）、`LwjglApplication` / `LwjglCanvas`（需窗口与显示上下文）、Swing 编辑器与 `io/nayuki/flac/app`（需真实文件与 GUI）；`shared` 15773 未覆盖行中绝大多数是 protoc 生成的 `proto` / `proto/lobby` 包（手写口径已 82.31%）；`server` 165 行、`fdfparser` 269 行分别需 `users.db` 文件副作用、真实端口与 ANTLR 生成源码；`jassparser` 剩余约 590 手写未覆盖行中主导类 `InstructionAppendingJassStatementVisitor`（99 行 / 71 分支）、`GlobalScope`（53 行 / 33 分支）与 `StructJassType`（46 行 / 27 分支）在上批已深挖，剩余路径需高成本装配。

`core` 内部仍是唯一有集中平台无关、低装配成本洼地的模块：排除 `parsers/jass`（10176 行）、`viewer5/handlers/w3x/ui`（6763 行）、`simulation`（6451 行）等按 `module-coverage-convergence` 主规格记为「高成本模块留待后续批次」的包后，`com/hiveworkshop/rms/parsers/mdlx`（63 文件、1803 未覆盖行 / 4370 未覆盖分支）、`com/etheller/warsmash/units`（11 文件、855 行 / 507 分支）、`com/hiveworkshop/json`（13 文件、540 行 / 439 分支）、`com/etheller/warsmash/util`（37 文件、476 行 / 282 分支）四包共 124 个纯 Java 文件、3674 行 / 5598 个分支未覆盖，无 `com.badlogic` / `org.lwjgl` / `java.awt` / `javax.swing` 导入，且 `core/test/` 已建立 `MdlxBlockDescriptor` + `BinaryWriter` / `BinaryReader` 内存往返、`MdlTokenInputStream` 内存文本流、`DataTable` / `Element`、`JSONObject` / `JSONArray` 与 `RenderMathUtils` 等断言型装配基建。前三批 `cover-core-*-logic-packages` 已覆盖低装配成本值对象与虚拟文件系统，但 `MdlxParticleEmitter2`（2286 未覆盖分支）、`MdlxLayer`（655）、`MdlxGeoset`（466）、`MdlxParticleEmitter`（240）等块的 `readMdx` / `writeMdx` 版本分派与 `readMdl` token 分派，以及 `units` 根包数据表、`JSONObject` 剩余分支尚未系统断言，是本轮可观察结果最明确、边际收益最高的下一批。

## What Changes

- 在 `core/test/` 新增断言型回归单测，覆盖 MDLX 各块在 800/1000 版本下的字段往返、默认值、写出字节数与 `readMdl` token 分派／失败原因，`DataTable` / `Element` / `HashedGameObject` / `StringKey` 等数据表与对象值的内存流往返与失败等价类，`JSONObject` / `JSONArray` 剩余的值转换、作用域与失败原因，以及 `util` 剩余洼地的边界；全部用内存字节数组、内存文本流与固定输入，不启动窗口、OpenGL 上下文、音频设备、真实端口或 `CSimulation` 对局，不加载正版 War3 资产与真实文件。
- 复用 `core/build.gradle` 既有 JUnit 5 接线与 `core/test/` 内存装配基建，新增具名装配辅助类独立文件；不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 `coverageMinimums`、CI 步骤与 16 项门禁。
- 在 Debian 13 VM 实测 `./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `core-mdlx-branch-regression-tests`：用内存字节流与文本流验证 MDLX 块版本分派、MDL token 分派、单位数据表与 JSON 值对象剩余分支的可观察结果和失败原因。

### Modified Capabilities

无。不改 `module-coverage-convergence`、`test-coverage-tracking` 与既有 `core-*-logic-regression-tests` 的既有需求，六模块汇总口径、按模块下限与变更行门禁分母均不变。

## Impact

- 改动限于 `core/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
