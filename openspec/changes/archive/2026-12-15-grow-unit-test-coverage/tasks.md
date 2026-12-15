# Tasks

## 1. 试点批：纯算法工具

- [x] 1.1 在 `core/test/com/etheller/warsmash/util/` 新增 `ParseUtilsTest`：用内存字节数组断言 `readUInt32` / `readUInt16` / `readUInt8` 的无符号边界、`readFloatArray` 与定长数组读取的往返一致性；验证 `./gradlew core:test --tests com.etheller.warsmash.util.ParseUtilsTest`、`./gradlew build` 通过，且新文件过 `check_java_format.py --base origin/main`、`check_java_hotswap_shape.py`、`check_java_size.py`。
- [x] 1.2 新增 `Vector4Test`：断言默认构造、按分量构造、链式修改方法返回自身、与零向量/单位向量的等价类；验证 `./gradlew build` 与 `python tools/warsmash.py coverage` 通过并记下相对基线的变化。
- [x] 1.3 新增 `RenderMathUtilsTest`：为 410 行、当前 0% 覆盖的数学工具选边界与等价类断言，记录该类的覆盖行数变化；验证 `./gradlew build`、`python tools/check_all.py` 通过。

## 2. 数据 / 解析批

- [x] 2.1 新增 `MappedDataTest`、`IniFileTest`、`SlkFileTest`：用内存字节数组断言空流默认值、键值往返与集合初值，参照 `War3MapW3eTest` 与 `DataTableTest` 写法；验证 `./gradlew core:test`、`./gradlew build` 通过。
- [x] 2.2 新增 `War3ObjectDataChangesetTest`：为 520 行、当前 0% 覆盖的变更集类补空集合、字段往返与边界断言；验证 `./gradlew build` 与 `python tools/warsmash.py coverage` 通过，并确认未引入 `Gdx.input` / OpenGL 依赖。
- [x] 2.3 为 `com/hiveworkshop/json/JSONObject` 与 `com/hiveworkshop/rms/parsers/mdlx` 中可用内存字节数组驱动的解析子集各补一组断言（可用两个独立测试类），验证 `./gradlew build`、`check_comment_language.py`、`check_java_format.py --base origin/main` 通过。

## 3. 以测促修：发现、定位与逐个提交

- [x] 3.1 汇总试点与数据/解析批的真红断言，逐条核对被测类契约，区分「生产缺陷」与「测试构造错误」，列出确认为缺陷的清单（含文件、行号、失败断言与英文诊断），不通过放宽断言换绿。
- [x] 3.2 对确认的每个缺陷做最小结构等价改写（不增删方法 / 字段 / 类型、不改签名、不引入未播种 RNG / 墙钟时间 / 线程调度、不改 20 Hz 固定步长与 `getSeededRandom()`），**每个缺陷一个中文提交信息的本地提交（明确未推送）**；每次提交前跑 `check_java_format.py --base origin/main`、`check_java_hotswap_shape.py`、`check_java_size.py`、`python tools/check_all.py`、`./gradlew build`，必要时双路径冒烟。
- [x] 3.3 全部缺陷修复后跑 `./gradlew core:test` 与 `./gradlew build`，确认此前真红断言转绿且无新失败；核对 `git diff --stat` 不含 `tools/checks/`、`.github/workflows/`、AOT 元数据与依赖版本线的改动。

## 4. 覆盖率实测、阈值拍板与文档

- [x] 4.1 运行 `python tools/warsmash.py coverage`，记录逐模块与总行/分支的实测数值、相对首次基线 3.57% 的变化，给出保守 ratchet 下限建议值；只报实测曲线与相对结论，不虚构达标。
- [x] 4.2 若阈值数值当次经人拍板，则同步抬升根 `build.gradle` 的 `coverageMinimums`、`tools/warsmash.py` 的 `COVERAGE_MIN` 与 `docs/development/build-and-test.md` 的基线/阈值记录，重新实测并记录；未拍板则保持阈值不变并在文档中如实说明。
- [x] 4.3 更新 `docs/development/build-and-test.md`「测试现状」与「测试覆盖率」小节（新增覆盖模块、实测变化、口径含生成源码、四向 See also 与 `last_updated`），验证 `python tools/checks/check_doc_links.py`、`python tools/checks/check_encoding.py` 与 `python tools/check_all.py` 通过。

## 5. 集成验收与本地提交

- [x] 5.1 运行 `python tools/check_all.py`、`python tools/warsmash.py check`、`python tools/warsmash.py verify`、`./gradlew build`、`openspec validate --strict grow-unit-test-coverage`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`，验证 16 checks 0 issues、build 成功、增量 ratchet 与提交信息门禁通过。
- [x] 5.2 按项目流程做本地提交并报告本地提交 hash（明确未推送），验证 `git status --short` 干净；归档前复核本 change 的 delta 与主 specs 的一致性。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
