# Proposal

## Why

`cover-core-mdx-static-dispatch-and-io-failure-logic` 已归档且已由程序员推送，本机 HEAD `620b3ac6` 同步到 Debian 13 VM 并重建 git 基线后复核最新 JaCoCo XML 与 `python tools/warsmash.py coverage`：六模块含生成源码总行 24.80%（29399/118563）、总分支 17.82%（8503/47711），`core` 行 19.98%（16475/82441）、分支 14.10%（4826/34222），手写源码口径同源复核一致。按「干净文件 + 未被既有 `core/test/` 文件引用 + 未覆盖行 ≥8」复核六模块，得 `core` 140 个文件 / 3592 行 / 1841 分支、`desktop` 12 个 / 658 行 / 325 分支、`shared` 8 个 / 88 行、`server` 1 个 / 15 行、`jassparser` 5 个 / 1192 行（其中 ANTLR 生成源码 1144 行）、`fdfparser` 0 个；其中 `desktop` 的 FLAC app 工具与 AbilityBuilder brainstorm 需真实文件/GUI，`shared` 的 `WarsmashServerAnon*` 需 UDP 端口，`jassparser` 的手写小类 `JassLog` 会创建 `Logs/` 目录，按既有口径排除。按未覆盖行反查所属方法，第二十批主选三组仍可装配的残余：其一是 `CommonTriggerExecutionScope`(297/1) —— 此前批次记为「需 GameUI」而排除，复核发现其 906 行全是纯 Java 的默认字段 getter、拷贝构造与约 40 个静态作用域工厂，构造只需内存 `Trigger` 与 `TriggerExecutionScope.EMPTY`，可用反射枚举默认值 getter 与工厂并逐个断言，是本批行增量主面；其二是 `MutableObjectData` 的 `copySelectedObjects` / `get` / `mergeChangset` 残余（约 38 行 / 10 分支），可用既有 `MutableObjectDataFixture` 往 `changeset.getOriginal()` / `getCustom()` 放 `ObjectDataChangeEntry` 触发 original/custom/未知父对象分支；其三是 `JSONObject` / `JSONArray` 的可选转换、查询、相似性与写出器异常回退分支（约 20 行 / 10 分支），可用内存文本、具名 `ThrowingEqualsObject` 与 `NamedJsonString` 装配。主选约 320 行 / 10 分支，以顺序代码与默认值契约为主。其余模块与高成本包按既有口径复核仍不适合作为本批：`core` 的 `LocalDataFiles`、`Storage`、`CascDataSource`、`MPQArchive`、`War3Map`、`SdSequence` / `AnimatedObject`、`CUnitMethodsPart2`、`CommonEnvironmentInitPart3`、`MdxModel` 图形上下文链、`parsers/jass` 的 `JassNative*` 拆分零件与 `behaviors/build` 两个 Visitor 需真实路径、TVFS 二进制根、图形上下文、`CSimulation` 状态、JASS 运行时或约 30 个能力类型；`desktop` 剩余需音频设备、LWJGL / Swing 窗口或真实文件；`server` 剩余走 `users.db`、临时文件与真实端口；`shared` 剩余主要是 protoc 生成源码与 UDP 端口；`fdfparser` 手写口径 98.56%。

## What Changes

- 在 `core/test/` 新增断言型回归单测，覆盖公共触发执行作用域的默认值 getter、拷贝构造与静态作用域工厂、可变对象数据的复制/查找/合并残余分支、JSON 可选转换/查询/相似性/写出器异常回退；全部用内存 `Trigger`、内存 SLK/元数据表、固定 JSON 文本与具名装配辅助类，不启动窗口、OpenGL 上下文、音频设备、真实端口或 `CSimulation` 对局，不加载正版 War3 资产与真实文件。
- 新增 1 个具名装配辅助类独立文件（`ThrowingEqualsObject`）以守 H1 一文件一主体；不改生产 Java、不改 `tools/warsmash.py` 的模块清单与阈值常量、不改 `coverageMinimums`、CI 步骤与 16 项门禁。
- 在 Debian 13 VM 实测 `./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`、`python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与两套分母的 covered/total 实测；只报实测值与相对结论，阈值抬升仍须人拍板，同步 `docs/development/build-and-test.md` 的测试现状与覆盖率小节。

## Capabilities

### New Capabilities

- `core-trigger-scope-residual-catch-regression-tests`：用内存触发器、内存数据表与固定文本验证 `core` 的触发执行作用域默认值/静态工厂、可变对象数据残余分派与 JSON 异常回退分支。

### Modified Capabilities

无。不改 `module-coverage-convergence`、`test-coverage-tracking` 与既有 `core-*-regression-tests` 的既有需求，六模块汇总总口径、按模块下限与变更行门禁分母均不变。

## Impact

- 改动限于 `core/test/`、中文测试文档与本变更制品；预期不改生产 Java、构建接线、依赖版本线、门禁脚本、CI 步骤、AOT 元数据与版本化覆盖率阈值。
- 不改变 20 Hz 锁步、随机数来源或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。新增测试源码同样纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与增量格式 ratchet。
