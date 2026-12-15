# Proposal

## Why

排除 ANTLR / JFlex-Bison / protoc 生成源码后，手写源码行覆盖率仅 5.10%（4651/91240）、分支 2.82%（1027/36405），259 个手写包中有 214 个是 0% 覆盖，其 57487 条未覆盖行占全部手写未覆盖行的 66.4%；其中 166 个零覆盖包（18293 行）源码不含 `com.badlogic.gdx` / `org.lwjgl` / AWT / Swing 依赖，是可单测的纯逻辑洼地。`grow-unit-test-coverage` 已把总行从 3.57% 抬到 5.01%，但只覆盖了 `util`、JSON、变更集等少数类；以「生成源码之外的零覆盖包」为选点口径，可以下一轮把补测从零散试点推进到成片的纯逻辑包，并把「排除生成源码」的分母固化为可复现的诊断口径。

## What Changes

- 在 `tools/warsmash.py coverage` 增加可复现的「排除生成源码」诊断视图：按 JaCoCo XML 的 `<sourcefile>` 归属剔除 `fdfparser` 的 ANTLR 输出、`jassparser` 的 `SmashJassParser.java` / `SmashJassLexer.java` 与 `shared` 的 protoc 两个包，打印英文的逐模块与总行/分支的「手写源码」数值；既有含生成源码的汇总行、`COVERAGE_MIN` 门禁与 `build.gradle` 的 `coverageMinimums` 一律不改。
- 按「无平台依赖 + 零覆盖 + 可用内存数据驱动」排序，分批为纯逻辑零覆盖包补 JUnit 5 回归单测：先 `fdfparser` 的 FDF 字段/visitor 与 `jassparser` 的 AST 表达式/执行指令、`core` 的 w3x 对象数据解析，再 `mpq` / CASC vfs / storage / JASS scope，最后 `units/manager` 与 `shared` 的大厅状态等可单测子集；断言用边界值、空流/空集合默认值、序列化往返与等价类。
- 断言暴露的生产缺陷按「直接修 bug 并逐个提交」处理：只做结构等价改写，不增删方法/字段/类型、不改签名、不引入未播种 RNG / 墙钟时间 / 线程调度；每批过 `check_java_format.py --base origin/main`、`check_java_hotswap_shape.py`、`check_java_size.py`、`python tools/check_all.py`、`./gradlew build` 与 `python tools/warsmash.py coverage`。
- 实测两种分母下的覆盖率变化并给出保守 ratchet 下限建议值；**阈值调整待人拍板**，未拍板前不改 `build.gradle` / `tools/warsmash.py` 的版本化常量，不把门禁通过写成覆盖率达标。
- 同步中文 `docs/development/build-and-test.md` 的测试现状与覆盖率小节（新增覆盖模块、两套分母口径与实测变化）。

## Capabilities

### New Capabilities

- `zero-coverage-logic-regression-tests`: 零覆盖纯逻辑包的回归断言契约——以生成源码之外的零覆盖包为选点、按可单测性分批补测，让覆盖率增长在两套分母下都可度量且冻结面不破。

### Modified Capabilities

- `test-coverage-tracking`: 新增一条「排除生成源码的诊断视图」需求，使 ops 入口能复现手写源码口径的逐模块与总行/分支数值；既有 4 条需求与场景不改。

## Impact

- 代码范围：`<module>/test/` 下新增测试类、仅在断言暴露缺陷时改少量纯逻辑生产 `.java`、`tools/warsmash.py` 的 `coverage` 子命令、`docs/development/build-and-test.md`，以及本 change 的四件套；版本化阈值常量与 `build.gradle` 的 JaCoCo 配置不在默认改动范围。
- 测试只做只读断言与内存数据 / 固定种子构造，**不触及 simulation 逻辑与锁步确定性**：不改 20 Hz 锁步固定步长、不改 `getSeededRandom()`、不引入未播种 RNG / 墙钟时间 / 线程调度；游戏状态仍只在渲染线程访问，网络线程仍通过 `Gdx.app.postRunnable()` 回交。触及 simulation 相邻包时同样只断言已有行为。
- 支持的 War3 资产版本不变：仍为 1.22–1.32.10（1.27a 为 BLP/MPQ、1.32.10 为 DDS/CASC），不假设 1.33+ 模型格式或 Lua；ini 路径继续只用正斜杠。
- 规范约束：新增测试纳入 `java_source_files()`，须过 H1/H2/H3/H4、2000/200 有效行、中文注释与 `check_java_format.py` 增量 ratchet；不新增 `tools/checks/check_*.py`、不改 `tools/check_all.py` 自动发现、不改 CI 步骤、不改 AOT 冻结的 16 项检查数 / 8 维度 / 冻结门禁脚本与依赖版本线；不引入新框架或依赖，沿用 JUnit 5.10.2 与标准库。
