# Proposal

## Why

覆盖率变成可追踪指标后，首次实测基线仅总行 3.57%（4061/113616）、总分支 1.78%，59 个 `@Test` 分散在 36 个测试/辅助文件中；core 里 `parsers/jass` 10176 行、`viewer5/handlers/mdx` 3330 行、`com/hiveworkshop/rms/parsers/mdlx` 2973 行等纯逻辑代码仍是 0% 覆盖。项目历史上反复出现的缺陷形态（构造自赋值、字段遮蔽、空值未处理、空流默认值）多靠进游戏冒烟或源码级契约扫描才被发现。补足纯逻辑层单测可以用边界、空流、往返与等价类断言提前暴露并定位缺陷，把「可追踪覆盖率」转化为实际的代码质量提升。

## What Changes

- 为不依赖 `Gdx.input` / OpenGL 的纯逻辑类分批补 JUnit 5 单测：先试点 `util/ParseUtils`、`util/Vector4`、`util/RenderMathUtils`，再覆盖 `util/MappedData` / `IniFile` / `SlkFile`、`units/custom/War3ObjectDataChangeset`、`com/hiveworkshop/json/JSONObject`、`com/hiveworkshop/rms/parsers/mdlx` 解析器子集，以及 JASS / 数据源中可直接实例化的纯逻辑子集。
- 断言采用边界值、空流/空集合默认值、序列化往返与等价类对照；测试随 `./gradlew build` 与 CI 自动执行，覆盖率变化用 `python tools/warsmash.py coverage` 复现。
- 断言暴露的生产缺陷按「直接修 bug 并逐个本地提交」方式处理：只做结构等价改写，不改类 schema、不引入未播种 RNG / 墙钟时间 / 线程调度；每批过 `check_java_format.py --base origin/main` 增量 ratchet、`python tools/check_all.py`、`./gradlew build`、`python tools/warsmash.py coverage`，必要时双路径冒烟。
- 覆盖率提升后**按人拍板**调整 ratchet 下限（根 `build.gradle` 的 `coverageMinimums`、`tools/warsmash.py` 的 `COVERAGE_MIN`、`docs/development/build-and-test.md` 的基线与阈值记录），并重新实测；不虚构达标、不把门禁通过写成覆盖率达标。
- 同步中文 `docs/development/build-and-test.md` 的测试现状与覆盖率小节（新增测试覆盖的模块、实测提升与口径）。

## Capabilities

### New Capabilities

- `logic-layer-regression-tests`: 纯逻辑层回归断言契约——用可单测的行为断言暴露缺陷、以等价改写修复缺陷，并让覆盖率增长可度量。

### Modified Capabilities

- `test-coverage-tracking`: 下限从「不高于首次实测基线」放宽为「不高于最新实测基线，且抬升须人拍板并三处同步、重新实测」，使补测后按实测抬升 ratchet 下限与既有需求一致；其余需求与场景不改。

## Impact

- 代码范围：`<module>/test/` 下新增测试类、少量纯逻辑生产代码（仅在断言暴露缺陷时）、`docs/development/build-and-test.md`，以及本 change 的四件套；可能触及根 `build.gradle` 与 `tools/warsmash.py` 的阈值常量（待人拍板后）。
- 触及 simulation 子集的测试时只做只读断言与内存数据，不改 20 Hz 锁步固定步长、不改 `getSeededRandom()`、不引入未播种 RNG / 墙钟时间 / 线程调度，游戏状态仍只在渲染线程访问，网络线程仍通过 `Gdx.app.postRunnable()` 回交。
- 支持的 War3 资产版本不变：仍为 1.22–1.32.10（1.27a 为 BLP/MPQ、1.32.10 为 DDS/CASC），不假设 1.33+ 模型格式或 Lua；ini 路径继续只用正斜杠。
- 规范约束：新增测试文件纳入 `java_source_files()`，须过 H1/H2/H3/H4、2000/200 有效行、中文注释与 `check_java_format.py` 增量 ratchet；不新增 `tools/checks/check_*.py`、不改 `tools/check_all.py` 自动发现、不改 CI 步骤、不改 AOT 冻结的 16 项检查数 / 8 维度 / 冻结门禁脚本与依赖版本线；不引入新框架或依赖。
