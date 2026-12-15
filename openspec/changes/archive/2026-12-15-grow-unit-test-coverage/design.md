# Design

## Context

动机见 `proposal.md` 的 Why，需求契约见 `specs/logic-layer-regression-tests/spec.md`。当前状态与约束：

- 覆盖率基线（JaCoCo 0.8.16 + Gradle `check` 门禁 + `tools/warsmash.py coverage`）：总行 3.57%（4061/113616）、总分支 1.78%、59 个 `@Test` / 36 个测试与辅助文件。按模块行覆盖率 core 2.70%、shared 5.93%、server 29.26%、jassparser 3.08%、fdfparser 1.32%；ratchet 下限为按模块 2.5% / 5.5% / 25% / 2.5% / 1.0% 与总行 3.0%，均低于实测（见 `add-jacoco-coverage-gate` 的 design D3，阈值数值待逐次人拍板）。
- core 中 0% 覆盖热点：`parsers/jass` 10176 行、`viewer5/handlers/mdx` 3330 行、`com/hiveworkshop/rms/parsers/mdlx` 2973 行、`parsers/fdf/frames` 2185 行、`com/hiveworkshop/json` 1363 行；单类候选 `util/RenderMathUtils`（enum，410 行）、`util/ParseUtils`（76 行，静态小端读取）、`util/Vector4`（180 行，链式 4D 向量）、`util/MappedData` / `IniFile` / `SlkFile`（49 / 35 / 37 行）、`units/custom/War3ObjectDataChangeset`（520 行）、`com/hiveworkshop/json/JSONObject`（676 行）。这些类无 `Gdx.input` / OpenGL 依赖，可直接实例化或调用静态方法。项目已有 `War3MapW3eTest`（空流默认值 + setter 往返）、`DataTableTest`、`FolderDataSourceTest`、`AutoPlayGameTest`（固定 seed 20 Hz 步进）与 `SplitPartContractTest`（源码级契约）等写法样例，以及 `MiscDataStubFactory` / `SimulationRenderControllerStub` / `CommandErrorListenerStub` 等 stub。
- 新增 `<module>/test/**/*.java` 会被 `java_source_files()` 纳入 H1/H2/H3/H4、2000/200 有效行、中文注释与 `check_java_format.py` 增量 ratchet；测试类统一一文件一主体、无 lambda 与匿名类、`assertThrows` 用 try/catch 替代、TAB 缩进、固定种子与内存字节数组，不触碰渲染线程与 `Gdx.input`。修生产 `.java` 时 ratchet 是「改动到哪个文件就收敛哪个文件」，存量违规多的文件（如 `MeleeUI.java` 429 条）不适合作为本变更的修复对象。
- 硬约束：可热更 Java 25 语法子集（禁 record / sealed / permits / 紧凑源文件 / 模块导入）、H1/H2/H3/H4、2000/200 有效行、中文注释与英文运行输出、UTF-8 无 BOM / LF；AOT 的 `--no-fallback`、版本化 reachability 元数据、三平台 CI job、冻结的 15 项检查与 16 项检查数 / 8 维度 / `check_all.py` 自动发现一律不动。
- 用户工作方式偏好：解阻类 bug 直接修、每个 bug 一个本地提交，连续推进；本变更按用户选择先起 OpenSpec change 规划、评审后再 apply。

## Goals / Non-Goals

**Goals:**

- 用纯逻辑层单测的边界 / 空流 / 往返 / 等价类断言暴露并定位缺陷，以结构等价改写修复。
- 让覆盖率提升可实测、可复现，并在人拍板后把 ratchet 下限抬到新的保守基线。
- 保持所有门禁与 AOT 冻结面不变，新增测试自身完全符合 Java 源码规范。

**Non-Goals:**

- 不为 UI / 渲染层写单测（强依赖 `Gdx.input` / OpenGL，由 `python tools/warsmash.py play` 双路径冒烟覆盖）。
- 不重写大文件的 UI 主流程、不做存量格式违规的追溯整改（只收敛本次改动触及的文件）。
- 不引入新框架 / 测试依赖（沿用 JUnit 5.10.2 与标准库）、不改 CI 步骤、不新增 `tools/checks/check_*.py`。
- 不在人拍板前擅自抬高阈值，也不把覆盖率提升写成「质量达标」结论。

## Decisions

### D1 选点按「无平台依赖 + 格式已收敛 + 高缺陷风险」三条件排序

第一批（试点）：`util/ParseUtils`（小端读取、无符号转换、边界长度）、`util/Vector4`（链式修改、插值/矩阵变换）、`util/RenderMathUtils`（410 行 0% 覆盖的数学工具）；第二批：`MappedData` / `IniFile` / `SlkFile`、`War3ObjectDataChangeset`、`JSONObject`、`com/hiveworkshop/rms/parsers/mdlx` 解析器中可用内存字节数组驱动的子集；第三批视实测提升与暴露的缺陷再定，优先「断言能覆盖分支」而非「行数多」。
- 备选：直接从 10176 行的 `parsers/jass` 入手。**不采纳**——该包大量类依赖 `Gdx` / 游戏状态与 JASS 运行时，单测构造成本高，容易把测试写成集成冒烟。
- 备选：优先改 `MeleeUI.java` 等大文件。**不采纳**——429 条存量格式违规会让增量 ratchet 无法收敛，与本变更 Non-Goals 冲突。

### D2 测试沿用既有模式，不引入新依赖

每个测试类一文件一主体、TAB 缩进、中文注释、英文断言消息（JUnit 默认），用内存字节数组 / 固定种子构造输入；`assertThrows` 用 try/catch 替代，无 lambda / 方法引用 / 匿名类 / switch；新增文件在 `<module>/test/` 下，随 `./gradlew build` 由 `useJUnitPlatform()` 执行。
- 备选：引入 AssertJ / Mockito 等。**不采纳**——违反「Prefer minimal dependencies」与「仅用标准库 / 既有依赖」口径，且 Mockito 生成的代理与 H1/H2 约束冲突。

### D3 「以测促修」按真红 → 等价改写 → 逐个提交

先写断言并跑 `./gradlew core:test --tests <类>` 得到真红；确认失败是生产缺陷而非测试写错后，做最小结构等价改写（不增删方法 / 字段 / 类型、不改签名、不引入未播种 RNG / 墙钟 / 线程调度），每个缺陷一个中文提交信息的本地提交（明确未推送）。每批重跑 `check_java_format.py --base origin/main`、`check_java_hotswap_shape.py`、`check_java_size.py`、`python tools/check_all.py`、`./gradlew build`、`python tools/warsmash.py coverage`，必要时双路径冒烟。
- 备选：先改生产代码再补测试。**不采纳**——失去「通过单测发现定位 bug」的目的，也无法证明断言确实能捕获该缺陷。
- 备选：把多个缺陷合进一个大提交。**不采纳**——与用户既有偏好及回退粒度冲突。

### D4 阈值提升待人拍板且三处同步

补测后用 `python tools/warsmash.py coverage` 实测新基线与逐模块数值，报出实测曲线与相对结论；只有人拍板后才把 `build.gradle` 的 `coverageMinimums` 与 `tools/warsmash.py` 的 `COVERAGE_MIN` 抬到低于新实测值的保守值，并同步 `docs/development/build-and-test.md` 的基线与阈值记录。未拍板前只报实测，不改阈值。
- 备选：按目标值（如 10%）设阈值。**不采纳**——会让 CI 立刻变红，且虚构达标。
- 备选：完全不调阈值。**不采纳**——覆盖率提升后 ratchet 下限过低，失去阻止倒退的意义；但保留为拍板前的默认状态。
- 规格一致性：抬升后下限高于首次实测基线 3.57%，与主规格 `test-coverage-tracking` 的「下限不高于首次实测基线」冲突。经人拍板在本 change 补该 capability 的 MODIFIED delta，把口径改为「不高于最新实测基线、抬升须人拍板并三处同步与重新实测」，归档时同步主规格；其余需求与场景不改。

### D5 文档与冻结面口径

`docs/development/build-and-test.md` 的「测试现状」补新增覆盖模块、「测试覆盖率」小节更新实测基线与阈值（含四向 See also 与 `last_updated`）；`git diff --stat` 不得含 `tools/checks/`、`.github/workflows/`、冻结脚本、AOT 元数据与依赖版本线。

## Risks / Trade-offs

- [新断言可能暴露的是「测试构造错误」而非生产缺陷 → 先核对被测类的契约与既有用法，确认为缺陷再修；真红基线留痕，不用放宽断言来换绿。
- [修生产 `.java` 触发增量 ratchet → 只选格式已收敛或 0 违规的文件；若必须触及存量违规文件，按项目模式收敛该文件的未使用 import / 大括号 / 长行后再提交。
- [分母含 ANTLR / protoc 生成源码，纯逻辑补测对总百分比的抬升有限 → 如实报逐模块与总行的实测变化，不把百分比当作唯一质量结论；`parsers/jass` 等 0% 大块仍在，明确披露。
- [补测可能触及 simulation 相邻类 → 断言只读、内存数据、固定 seed，不改 20 Hz 固定步长 / `getSeededRandom()` / 渲染线程状态所有权；网络线程仍走 `Gdx.app.postRunnable()`。
- [阈值调整需人拍板 → 未拍板前不改动 `build.gradle` / `warsmash.py` 常量，避免「先斩后奏」。

## Migration Plan

无数据或配置迁移。实施顺序：试点批（D1 第一批）→ 数据/解析批 → 以测促修逐个提交 → 实测覆盖率并报出相对结论 → 人拍板后同步阈值与文档 → 集成验收（`python tools/check_all.py`、`python tools/warsmash.py verify`、`./gradlew build`、`openspec validate --strict`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`）→ 本地提交（不推送）。回退策略：每批测试与每个缺陷修复都是独立本地提交，可分别 revert；阈值调整与文档同步需与实测基线一起回退，避免留下不一致记录。

## Architecture Principles Compliance

- **SRP**：每个测试类只覆盖一个被测类的行为契约，缺陷修复只改被测类本身，触及且方向正确。
- **OCP**：通过新增测试文件与等价改写扩展验证覆盖，不修改解释器 / 渲染 / 门禁扩展点，触及。
- **LSP**：不新增继承层次、不改 `DataSource` / `CUnit` 等接口契约，未触及。
- **DIP**：测试依赖内存字节数组与固定种子等抽象输入，不依赖具体资产路径或 OpenGL 上下文，触及且方向正确。
- **ISP**：不新增或拆分接口，未触及。
- **LoD**：断言只读取被测类公开行为，不深入其内部协作对象细节，触及。
- **CARP**：复用既有 JUnit 配置、stub 与测试写法样例，不引入继承或新框架，触及且方向正确。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。

## 实施留痕：真红清单与等价改写

按 D3 先把断言跑成真红，再逐条核对被测类契约，区分生产缺陷与测试构造错误；不放宽断言换绿。

**确认的生产缺陷（1 项）**：`core/src/com/etheller/warsmash/util/Vector4.java:116` 的 `scl(float vx, float vy, float vz, float vw)` 把 w 分量写成 `this.z * vw`，与同名等价形式 `scl(Vector4)` 不一致。真红断言为 `core/test/com/etheller/warsmash/util/Vector4Test.java:66` 的 `overloadedFormsAreEquivalent()`，英文诊断 `expected: <[2.0, 6.0, 12.0, 20.0]> but was: <[2.0, 6.0, 12.0, 15.0]>`。最小等价改写为 `this.w * vw`，不增删方法 / 字段 / 类型、不改签名、不引入未播种 RNG / 墙钟 / 线程调度；触及该文件后按增量 ratchet 同步收敛 `Zero` → `ZERO`、`tmpMat` → `TMP_MAT` 两处常量命名与末尾换行（该常量仅被新增测试引用，无其它调用点）。本地提交 `686554b6`（中文提交信息，未推送）。

**确认为测试构造错误（不改生产代码）**：`JSONObjectTest.emptyObjectKeepsDefaults()` 误把缺失键的 `isNull` 期望为 false，实际 `JSONObject.NULL.equals(null)` 返回 true，断言改为 true；`RenderMathUtilsTest` 的 hermite 中点期望值、`wrapPairs` 缓冲区容量与 LibGDX `Quaternion.equals` 用法三处初稿断言值有误，按被测类契约修正。以上均未放宽为宽松断言，仍按精确值或显式 delta 核对。

**覆盖行数变化**：`RenderMathUtils` 由 0/410 行提升到 358/410 行、55/90 分支、37/39 方法；`./gradlew core:test` 与 `./gradlew build` 全绿，`git diff --stat origin/main` 只含 `Vector4.java` 与新增测试文件，未触及 `tools/checks/`、`.github/workflows/`、AOT 元数据与依赖版本线。

**实测与阈值拍板（D4）**：最终实测总行 5.01%（5695/113616）、总分支 3.03%（1374/45379），相对首次基线 3.57% / 1.78% 为 +1.44 / +1.25 个百分点、多覆盖 1634 行；core 行 4.68%（3858/82441）、分支 2.59%（887/34222），其余四模块未变。调研口径：Netty 63.15% 行（Codecov 2025-07）、Apache Commons Lang 96.9% 行 / 93.5% 分支（官方 JaCoCo 0.8.16）、Guava 94% 等语句覆盖；Google 自愿分档 60% / 75% / 90% 且不做全局强制阈值；Fowler 明确覆盖率作为质量数值指标无用；Linux 内核只有 gcov/lcov 与 KCOV/syzkaller 工具链，不公布整体覆盖率百分比。本项目分母含生成源码、UI/渲染层不可单测，故取「约为实测值九折的保守棘轮」而非行业目标值：经人拍板把 `build.gradle` 的 core 下限 2.5% → 4.2%、`tools/warsmash.py` 的 `COVERAGE_MIN` 3.0% → 4.5%，其余模块阈值不动，并同步 `docs/development/build-and-test.md`；重新实测 `python tools/warsmash.py coverage`（minimum 4.50%）、`./gradlew core:jacocoTestCoverageVerification --rerun` 与 `./gradlew build` 均通过。门禁通过只说明未倒退，不构成质量达标结论。
