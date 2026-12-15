# Design

## Context

动机见 `proposal.md` 的 Why，需求契约见两个 delta spec。现状与约束（均由本机 JaCoCo 0.8.16 XML 实测，`python tools/warsmash.py coverage` 触发）：

- 生成源码：`fdfparser/build/generated-src` 的 ANTLR 四个文件（`FDFParser.java` 892 行、`FDFLexer.java` 38、`FDFBaseVisitor.java` 33、`FDFVisitor.java`）、`jassparser/src/net/warsmash/parsers/jass` 的 JFlex/Bison 两个文件（`SmashJassParser.java` 739、`SmashJassLexer.java` 405）、`shared/build/generated/sources/proto/main/java` 的 `com/etheller/warsmash/networking/proto` 与 `.../proto/lobby` 共 151 个 protoc 文件。合计 22376 行（1044 覆盖、4.67%）、8974 分支（347 覆盖、3.87%）。含生成源码总行 5.01%（5695/113616）、分支 3.03%（1374/45379）；**排除生成源码**后手写源码行 5.10%（4651/91240）、分支 2.82%（1027/36405）。
- 零覆盖分布：排除生成源码后有 259 个包、214 个 0% 覆盖包，其 57487 条未覆盖行占全部手写未覆盖行 86589 的 66.4%；其中 166 个零覆盖包（18293 行）源码不含 `com.badlogic.gdx` / `org.lwjgl` / `java.awt` / `javax.swing` 导入。按模块（排除生成源码）：core 4.68%（3858/82441，零覆盖包 53046 行）、shared 17.77%（237/1334，491）、server 29.26%（323/1104，0）、jassparser 3.70%（212/5735，3562）、fdfparser 3.35%（21/626，388）。最大零覆盖热点 `core/parsers/jass` 10176 行、`viewer5/handlers/mdx` 3330、`viewer5/handlers/w3x` 3107、`parsers/fdf/frames` 2185、`com/etheller/warsmash` 2121 多为 UI / 渲染 / JASS 运行时依赖，成本高。
- 现有测试基建：五模块 `sourceSets.test.java.srcDirs = ["test/"]`、JUnit 5.10.2、`useJUnitPlatform()`，当前 108 个 `@Test` / 39 个含测试文件；`War3MapW3eTest`（空流默认值 + setter 往返）、`DataTableTest`、`SplitPartContractTest`（源码级契约）、`AutoPlayGameTest`（固定 seed 20 Hz 步进）、上一变更的 `ParseUtilsTest` / `RenderMathUtilsTest` / `MdlxBinaryRoundTripTest` 等是可复用写法。ratchet 下限为 `build.gradle` 的 core 4.2% 与 `tools/warsmash.py` 的 `COVERAGE_MIN = 0.045`，抬升须人拍板。
- 硬约束：可热更 Java 25 语法子集（禁 record / sealed / permits / 紧凑源文件 / 模块导入）、H1/H2/H3/H4、2000/200 有效行、中文注释与英文运行输出、UTF-8 无 BOM / LF；新增 `<module>/test/**/*.java` 会被 `java_source_files()` 纳入上述门禁与 `check_java_format.py` 增量 ratchet；AOT 的 `--no-fallback`、版本化 reachability 元数据、三平台 CI job、冻结的 15 项检查与 16 项检查数 / 8 维度 / `check_all.py` 自动发现一律不动。
- 用户工作方式偏好：解阻类 bug 直接修、每个 bug 一个本地提交；运维能力一律收敛到 `tools/warsmash.py`；阈值数值逐次人拍板；本轮按用户选择先起 OpenSpec change 规划、评审后再 apply。

## Goals / Non-Goals

**Goals:**

- 把「排除 ANTLR / protoc 生成源码」固化为可复现的诊断口径，用英文输出两套分母的逐模块与总行/分支数值。
- 以零覆盖手写包清单为选点，分批为无平台依赖的纯逻辑包补边界 / 空流 / 往返 / 等价类断言，以测促修并逐个本地提交。
- 让覆盖率提升在两套分母下都可实测，且所有冻结面与源码规范不变。

**Non-Goals:**

- 不为 UI / 渲染 / `Gdx.input` / OpenGL 依赖包写单测（由 `python tools/warsmash.py play` 双路径冒烟覆盖），不追 `parsers/jass` 10176 行这种高构造成本热点。
- 不改 `jacocoTestReport` 的 classDirectories、不改 CI 步骤、不新增 `tools/checks/check_*.py`、不引入新框架或依赖。
- 不追溯整改存量格式违规文件，只收敛本次改动触及的文件；未拍板前不抬 ratchet 下限，也不把门禁通过写成覆盖率达标。

## Decisions

### D1 选点用三层过滤，不按行数拍脑袋

顺序为「排除生成源码 → 只取 covered=0 的包 → 源码无 Gdx/LWJGL/AWT/Swing 导入且可用内存数据驱动」，再按未覆盖行数排序。这样 214 个零覆盖包收敛到 166 个候选、18293 行，避免把测试写成集成冒烟。
- 备选：直接从 `core/parsers/jass` 10176 行入手。**不采纳**——该包大量类依赖 `Gdx` / 游戏状态与 JASS 运行时，单测构造成本高。
- 备选：按未覆盖行绝对值优先（含 UI/渲染大包）。**不采纳**——与本变更 Non-Goals 及「无图形上下文」需求冲突。

### D2 诊断视图只加 `coverage` 子命令选项，不动门禁分母

在 `tools/warsmash.py` 的 `coverage` 子命令加 `--exclude-generated`（默认关闭），复用 `xml.etree.ElementTree` 按 `<package>/<sourcefile>` 聚合 LINE / BRANCH 计数器，用静态排除清单剔除 D1 列出的生成源码，额外打印英文的逐模块与总行/分支「手写源码」数值；既有 `COVERAGE:` 汇总行、`COVERAGE_MIN` 校验、`verify` 链与 `build.gradle` 的 `coverageMinimums` 全部保持原样。仅用 Python 标准库、外部命令列表形式调用、注释与 docstring 中文、运行输出英文。
- 备选：在 Gradle `jacocoTestReport` 用 `classDirectories.setFrom(... excludes ...)` 改报告分母。**不采纳**——会同时改变 `jacocoTestCoverageVerification` 的分母与 CI 行为，且让已拍板的 4.2% / 4.5% 下限失去可比口径。
- 备选：另写独立脚本或新增 `tools/checks/check_*.py`。**不采纳**——违反「运维功能一律收敛到 warsmash.py」与冻结面。

### D3 分批实施，每批以「可覆盖分支」为先

- 批 1（解析 / 数据模型）：`fdfparser` 的 `parsers/fdf/datamodel/fields` 与 `fields/visitor`、`jassparser` 的 `com/etheller/interpreter/ast/expression` 与 `ast/execution/instruction`、`core` 的 `parsers/w3x/objectdata` 与 `parsers/w3x/unitsdoo`。
- 批 2（编解码 / 文件系统 / 作用域）：`core` 的 `mpq`、`com/hiveworkshop/blizzard/casc/vfs` 与 `casc/storage`、`parsers/jass/scope`，以及 `shared` 的 `net/warsmash/uberserver/lobby/state` 等可内存数据驱动子集。
- 批 3（视实测提升与暴露缺陷再定）：`units/manager` 等较大的纯逻辑包；优先能覆盖分支的断言而非单纯行数。
每批结束跑 `./gradlew build`、`python tools/check_all.py` 与 `python tools/warsmash.py coverage`（含与不含 `--exclude-generated`），记录两套分母变化。

### D4 「以测促修」按真红 → 等价改写 → 逐个提交

先写断言并跑 `./gradlew <module>:test --tests <类>` 得到真红；确认失败是生产缺陷而非测试构造错误后，做最小结构等价改写（不增删方法 / 字段 / 类型、不改签名、不引入未播种 RNG / 墙钟时间 / 线程调度、不改 20 Hz 固定步长与 `getSeededRandom()`），**每个缺陷一个中文提交信息的本地提交（明确未推送）**。每批重跑 `check_java_format.py --base origin/main`、`check_java_hotswap_shape.py`、`check_java_size.py`、`python tools/check_all.py`、`./gradlew build` 与覆盖率命令，必要时双路径冒烟。

### D5 阈值提升待人拍板且三处同步

补测后同时报含生成源码与手写源码两套实测曲线与相对结论，给出保守 ratchet 建议值；只有人拍板后才同步 `build.gradle` 的 `coverageMinimums`、`tools/warsmash.py` 的 `COVERAGE_MIN` 与 `docs/development/build-and-test.md` 的基线/阈值记录并重新实测。未拍板前保持常量不变，不虚构达标。

### D6 文档与冻结面口径

`docs/development/build-and-test.md` 的「测试现状」补新增覆盖模块，「测试覆盖率」补两套分母口径、实测变化与「门禁通过不代表覆盖率达标」；四向 See also 与 `last_updated` 按要求维护。`git diff --stat` 不得含 `tools/checks/`、`.github/workflows/`、冻结脚本、AOT 元数据与依赖版本线的改动。

## Risks / Trade-offs

- 无平台依赖导入的判定是启发式（可能传递依赖游戏状态）→ 每批先核对被测类契约与既有用法，确认为缺陷再修；真红基线留痕，不用放宽断言换绿。
- 修生产 `.java` 触发增量 ratchet → 只选格式已收敛或 0 违规的文件；必须触及存量违规文件时按项目模式收敛该文件后再提交。
- 排除生成源码后总行仅从 5.01% 微升到 5.10%、分支反而降到 2.82% → 如实报两套分母，说明口径差异来自生成源码自身 4.67% 行 / 3.87% 分支覆盖，不把分母变化宣称成质量提升。
- 补测可能触及 simulation 相邻包 → 断言只读、内存数据、固定 seed，不改 20 Hz 固定步长 / `getSeededRandom()` / 渲染线程状态所有权；网络线程仍走 `Gdx.app.postRunnable()`。
- 阈值调整需人拍板 → 未拍板前不改 `build.gradle` / `warsmash.py` 常量，避免「先斩后奏」。

## Migration Plan

无数据或配置迁移。实施顺序：诊断视图（D2）→ 批 1 → 批 2 → 批 3 → 以测促修逐个提交（D4）→ 两套分母实测并报相对结论 → 人拍板后同步阈值与文档 → 集成验收（`python tools/check_all.py`、`python tools/warsmash.py check` / `verify`、`./gradlew build`、`openspec validate --strict`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`）→ 本地提交（不推送）。回退策略：每批测试、诊断视图与每个缺陷修复都是独立本地提交，可分别 revert；阈值调整与文档同步需与实测基线一起回退。

## Architecture Principles Compliance

- **SRP**：诊断视图只扩展 `coverage` 子命令，每个测试类只覆盖一个被测类的行为契约，缺陷修复只改被测类本身，触及且方向正确。
- **OCP**：通过新增测试文件、`--exclude-generated` 选项与等价改写扩展验证覆盖，不修改解释器 / 渲染 / 门禁扩展点，触及。
- **LSP**：不新增继承层次、不改 `DataSource` / `CUnit` 等接口契约，未触及。
- **DIP**：测试依赖内存字节数组与固定种子等抽象输入，诊断视图依赖 XML 报告的结构而非具体资产路径，触及且方向正确。
- **ISP**：不新增或拆分接口，未触及。
- **LoD**：断言只读取被测类公开行为，诊断视图只读 `<sourcefile>` 计数器，不深入内部协作对象，触及。
- **CARP**：复用既有 JUnit 配置、stub 与测试写法样例，不引入继承或新框架，触及且方向正确。
- 以上原则均不用于放宽 Java 源码门禁（可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行）、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。

## 实施留痕：诊断视图与零覆盖清单

`tools/warsmash.py coverage --exclude-generated` 实测（与 `python tools/warsmash.py coverage` 同一批 XML）：core 3858/82441 行（4.68%）、887/34222 分支（2.59%）；shared 237/1334 行（17.77%）、46/366 分支（12.57%）；server 323/1104 行（29.26%）、74/330 分支（22.42%）；jassparser 212/5735 行（3.70%）、20/1415 分支（1.41%）；fdfparser 21/626 行（3.35%）、0/72 分支（0.00%）；总行 4651/91240（5.10%）、总分支 1027/36405（2.82%）。生成源码部分为 22376 行（1044 覆盖）、8974 分支（347 覆盖）。默认输出、`COVERAGE_MIN`、`verify` 链与 `build.gradle` 均未改动。

**真红清单与以测促修**：本轮新增 10 个测试类、57 个 `@Test`，按 D4 先跑真红再核对契约，**未确认任何生产缺陷**，故 4.2 没有需要逐个提交的等价改写、也没有提交信息门禁之外的缺陷提交。全部真红均为测试构造错误，已按被测类契约修正且未放宽断言：
- `core/test/.../w3x/objectdata/Warcraft3MapRuntimeObjectDataTest.java:9` 把 `StringBundle` 误放在 `com.etheller.warsmash.units` 包，编译诊断 `cannot find symbol: class StringBundle`；实际位于 `com.etheller.warsmash.util`，修正 import 后再修 `FMT_IMPORT_ORDER`。
- `core/test/com/hiveworkshop/blizzard/casc/vfs/StorageReferenceTest.java` 的 `keyKeepsBytesAndComparesByCommonLength()` 期望 `0001ff03`，英文诊断 `expected: <0001ff03> but was: <0001FF03>`；`Hex.stringBufferAppendHex` 输出大写十六进制，断言改为 `0001FF03`。
- `core/test/com/etheller/warsmash/units/manager/MutableObjectDataTest.java` 的 `editorMetaDataDisplayKeyCoversLevelAndRepeatBranches()` 期望 `unam02`，英文诊断 `expected: <unam02> but was: <unam>`；`appendIndex="0"` 会让 `repeats` 为 false，改为 "" 后覆盖 `repeatCount >= 10` 补零分支。
- `fdfparser/test/.../FrameDefinitionFieldTest.java` 初稿 `} else {` 换行触发 `FMT_BRACES`，按 K&R 收敛到同一行。
全绿复核：`./gradlew core:test`、`fdfparser:test`、`jassparser:test`、`shared:test` 与 `./gradlew build` 均 BUILD SUCCESSFUL；`git diff --stat` 只含 `tools/warsmash.py` 与新增测试文件，未触及 `tools/checks/`、`.github/workflows/`、AOT 元数据与依赖版本线。

零覆盖包清单（排除生成源码）：259 个包中 214 个 covered=0，共 57487 条未覆盖行，占全部手写未覆盖行 86589 的 66.4%；按未覆盖行排序的头部为 `core/com/etheller/warsmash/parsers/jass` 10176、`core/viewer5/handlers/mdx` 3330、`core/viewer5/handlers/w3x` 3107、`core/parsers/fdf/frames` 2185、`core/com/etheller/warsmash` 2121、`core/.../abilitybuilder/ability` 1833、`jassparser/com/etheller/interpreter` 1812、`core/viewer5` 1496、`core/parsers/fdf` 1424、`core/.../w3x/rendersim` 1288。无 Gdx/LWJGL/AWT/Swing 导入的零覆盖候选包 166 个、18293 行，按行排序的头部为 `core/.../abilitybuilder/behavior/action/unit` 752、`jassparser/.../ast/execution/instruction` 740、`core/.../abilities/types/impl` 701、`core/units/manager` 670、`core/.../action/projectile` 586、`core/.../abilities/jass` 490、`core/com/hiveworkshop/blizzard/casc/vfs` 436、`core/parsers/jass/scope` 411、`core/com/hiveworkshop/blizzard/casc/storage` 395、`core/mpq` 364。按模块汇总零覆盖包未覆盖行：core 53046、jassparser 3562、shared 491、fdfparser 388、server 0。
