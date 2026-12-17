# Proposal

## Why

`cover-desktop-flac-codec-logic` 已归档，`desktop` 行覆盖 26.36%（1304/4946）、分支 810/2332；六模块含生成源码总行 17.51%（20762/118563）、总分支 11.66%，手写源码总行 15.93%（15327/96187）、总分支 10.60%。按 VM 上各模块 JaCoCo XML 复核剩余洼地：`desktop` 的 3642 未覆盖行集中在 `com/etheller/warsmash/audio`（需音频设备）、Swing 编辑器与 `com/badlogic/gdx/backends/lwjgl`（需窗口/显示上下文）、`io/nayuki/flac/app`（需真实文件与 GUI），按既有「无设备、无窗口、无真实文件」口径不补；`shared` 82.31%、`server` 85.07%、`fdfparser` 98.56%（手写口径）剩余行分别需真实 UDP 端口、`users.db` 文件副作用与真实 FDF 文件；`core` 前三批按包补测已选完低装配成本包，主导洼地 `parsers/jass`（10176 行）与 `viewer5/handlers/w3x/ui`（6763 行）按 `module-coverage-convergence` 主规格记为「高成本模块留待后续批次」。

`jassparser` 是剩余可行面最集中的模块：手写口径 2693/5735 行（46.96%）、454/1415 分支（32.08%），仍有 1169 行 / 961 个分支未覆盖，且 `jassparser/src` 的 236 个文件无 `com.badlogic` / `org.lwjgl` / `java.awt` / `javax.swing` 导入，已有 27 个测试文件与 `GlobalScope` / `LiteralJassTypeToken` / 具名记录器的成熟内存装配基建。剩余未覆盖行中前五个手写类占 801 行、405 个分支（68% / 42%）：`InstructionAppendingJassStatementVisitor`（256 行 / 110 分支）、`GlobalScope`（166 / 81）、`ArithmeticSigns`（144 / 85）、`ReplaceNewExpressionVisitor`（140 / 73）、`StructJassType`（95 / 56），都可用固定内存 AST 节点、具名记录器与 try/catch 失败等价类逐项断言，无需图形上下文、显示、音频设备、真实端口、正版资产或 `CSimulation` 状态，是本轮装配成本最低、可观察结果最明确的下一批。

## What Changes

- 在 `jassparser/test/` 新增断言型回归单测，覆盖算术符号各重载的等价类与英文失败原因、`ReplaceNewExpressionVisitor` 的表达式/语句重写与同一性保持、`StructJassType` 的方法表与成员/默认方法装配、`GlobalScope` 与作用域/函数/定义块的解析与失败原因、`InstructionAppendingJassStatementVisitor` 的语句分派与指令追加，以及若干剩余值对象/visitor/工具类的边界；全部用内存装配与具名记录器，不加载真实文件、不打开端口、不启动窗口或模拟对局。
- 复用 `jassparser/build.gradle` 既有 JUnit 5 接线与 `jassparser/test/` 装配基建，新增具名装配辅助类独立文件；不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 `coverageMinimums`、CI 步骤与 16 项门禁。
- 在 Debian 13 VM 实测 `./gradlew jassparser:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `jass-ast-remaining-regression-tests`：用内存 AST 装配与具名记录器验证算术符号重载、表达式/语句重写、结构体方法表、作用域解析与执行指令追加的可观察结果和失败原因。

### Modified Capabilities

无。不改 `module-coverage-convergence`、`test-coverage-tracking` 与 `jass-interpreter-ast-regression-tests` 的既有需求，六模块汇总口径、按模块下限与变更行门禁分母均不变。

## Impact

- 改动限于 `jassparser/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
