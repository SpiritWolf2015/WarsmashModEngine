# Design

## Context

见 `proposal.md` 的 Why：`cover-desktop-flac-codec-logic` 归档后六模块含生成源码总行 17.51%（20762/118563）、总分支 11.66%（5561/47711），手写源码总行 15.93%（15327/96187）、总分支 10.60%（4105/38737）。`jassparser` 含生成源码 2693/6879 行（39.15%）、454/2235 分支（20.31%），手写口径 2693/5735 行（46.96%）、454/1415 分支（32.08%）；`coverageMinimums` 对 jassparser 为 35%（分母 6879 行含 `SmashJassParser.java` / `SmashJassLexer.java` 的 1144 行），手写诊断分母 5735 行仍含 `com/etheller/interpreter` 的 1812 行 ANTLR 生成源码，两套分母都不改排除清单。

在 VM 的 `jassparser/build/reports/jacoco/test/jacocoTestReport.xml` 上按包与 `sourcefile` 复核，排除两个生成源码包后仍有 1169 行未覆盖，前五个手写类占 801 行、405 个分支：`.../ast/execution/instruction/InstructionAppendingJassStatementVisitor.java`（256 行 / 110 分支）、`.../ast/scope/GlobalScope.java`（166 / 81）、`.../ast/expression/ArithmeticSigns.java`（144 / 85）、`.../ast/expression/visitor/ReplaceNewExpressionVisitor.java`（140 / 73）、`.../ast/value/StructJassType.java`（95 / 56）；其余为 20–30 行级的值对象、visitor 与工具类洼地。`jassparser/src` 236 个文件无 `com.badlogic` / `org.lwjgl` / `java.awt` / `javax.swing` 导入，`jassparser/test/` 已有 27 个文件与 `GlobalScopeTest` / `ScopeContractTest` / `JassExpressionDispatchTest` / `InstructionRunTest` 等装配手法。

`desktop` 剩余洼地需音频设备、窗口或真实文件；`shared` / `server` / `fdfparser` 手写口径已 82.31% / 85.07% / 98.56%，剩余行需真实端口或文件副作用；`core` 主导洼地 `parsers/jass` 与 `viewer5/handlers/w3x/ui` 按 `module-coverage-convergence` 主规格记为「高成本模块留待后续批次」。重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写、只读 git 查看与 `openspec validate` / `warsmash.py check` 等轻量门禁。

## Goals / Non-Goals

**Goals:**

- 在 `jassparser/test/` 新增一批断言型、无设备、无窗口、无资产、无真实文件、无真实端口的 AST 剩余逻辑回归单测，覆盖算术符号重载、表达式/语句重写、结构体方法表、作用域解析、语句指令追加与若干小洼地。
- 让 `jassparser` 的覆盖数在六模块汇总与手写源码诊断视图下如实增长，两套分母同时实测并只报相对结论。
- 保持 16 项门禁、8 维度、CI 步骤、`COVERAGE_MIN`、`coverageMinimums`、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不给 `jassparser` 抬升按模块行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `SmashJassParser` / `SmashJassLexer` / `JassParser` 等 ANTLR 生成源码，也不从 `Jass.g4` 走完整解析链做集成测试。
- 不改 `core` 剩余高成本洼地，不改生产 Java 源码，不加载正版 War3 资产与地图，不启动 `CSimulation` 对局。

## Decisions

### D1：选 `jassparser` 手写 AST 剩余逻辑作为下一批，而非设备/显示依赖洼地或已收敛模块

排除生成源码包后 `jassparser` 仍有 1169 行 / 961 个分支未覆盖，68% 的行集中在五个纯 Java 类，且这些类都有公开构造与 `accept` / `apply` / `visit` / `buildMethodTable` 等可观察入口；`jassparser/test/` 已建立 `GlobalScope` / `LiteralJassTypeToken` / 具名记录器的内存装配手法，装配成本最低。替代方案：续做 `desktop` 第三批（剩余包需音频设备、窗口、真实文件与 GUI）；重复收敛 `shared` / `server` / `fdfparser`（剩余行需真实端口或文件副作用）；`core` 第四批按包补测（前三批已选完低装配成本包，主导洼地需图形上下文或高成本装配）。`jassparser` 的 `converge-jassparser-coverage` 已覆盖值与表达式、作用域与定义、执行指令三批的基础契约，本轮是针对剩余大类的第二遍深挖，不重复既有测试断言。

### D2：只新增 `jassparser/test/` 源码，复用既有测试接线与六模块汇总

`jassparser/build.gradle` 已有 JUnit 5.10.2 的 `sourceSets.test.java.srcDirs` 与 `useJUnitPlatform()`；根 `build.gradle` 的 `allprojects` 已给 jassparser 应用 jacoco，`coverageMinimums` 取 35%；`tools/warsmash.py` 的 `COVERAGE_MODULES` 已含 jassparser。替代方案：改接线、改模块清单、改生成源码排除清单或改阈值常量——都会改动版本化口径并需人拍板，本轮不做。

### D3：用内存 AST 装配 + 失败等价类断言，而不是只触达行或走完整解析链

算术符号侧：用 `IntegerJassValue` / `RealJassValue` / `StringJassValue` / `BooleanJassValue` / `HandleJassValue` / `CodeJassValue` / `StructJassValue` 的固定组合逐项调用 `ArithmeticSigns` 各常量的重载 `apply` 与 `predictType`，断言返回值类型、数值、布尔真值表、短路值与 `UnsupportedOperationException` 的英文失败原因，覆盖 `isEqual` 的 null / 句柄 / struct 边界。重写侧：为每个表达式与语句节点构造含 `JassNewExpression` 与不含的固定子树，断言 `ReplaceNewExpressionVisitor.visit` 在「无变化返回同一实例」与「有变化返回新实例且保留字段」两条路径上的结果，并核对子节点列表与新结构体类型。作用域与结构体侧：沿用 `GlobalScope` / `DefaultScope` / `ScopedScope` / `StructScope` 具名记录器断言函数、变量、类型与方法的解析顺序、覆盖/继承分派、失败原因与回调次数；`StructJassType` 用固定 `JassMethodDefinitionBlock` / `JassStructMemberType` 装配断言方法表索引、成员继承、默认 `allocate` / `create` / `destroy` / `onDestroy` / `deallocate` 方法与 `visit` 分派。指令追加侧：对各类 `JassStatement` 节点调用 `InstructionAppendingJassStatementVisitor`，断言追加指令序列的类型、顺序、局部/全局变量槽与循环/分支跳转目标。替代方案：用 Mockito 等新框架生成记录器——需新增依赖与许可复核；从 `Jass.g4` 走完整 ANTLR 链——断言的是生成代码行为且装配成本高；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：两套分母实测，阈值常量全部不动

在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`jassparser` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都保持不变、总行百分比变化只来自新增测试覆盖的行；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 jassparser 仍取 35%，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。替代方案：按实测约九折抬升 jassparser 下限——需人拍板，本轮不做；也不把门禁通过写成整体覆盖率达标。

### D5：不引入新依赖、新脚本与新门禁

JUnit 5.10.2 已是仓库版本化稳定线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内既有子命令上跑。新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写，具名装配辅助类独立文件以守 H1。

## Risks / Trade-offs

- [五个目标类为机械拆分/转写产物，装配面较宽] → 用固定 AST 节点与具名记录器分三批推进，单类 ≤2000 / 单方法 ≤200 有效行仍适用于测试源码，视实测决定补测深度，不强行覆盖每个分支。
- [等价类真红可能来自测试构造错误] → 逐条核对被测类公开契约与既有 `converge-jassparser-coverage` 的断言口径，属构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按本轮「只新增测试源码」口径不改生产 Java。
- [ANTLR 生成源码稀释抬升] → 按模块门禁分母含 1144 行生成源码、手写诊断分母含 1812 行生成源码，如实记录两套数值，不改排除清单、不预设 80% 之类数值目标。
- [本机 Windows 上的重负载会拖到无响应] → Gradle 构建、单测、覆盖率与 `check_all.py` 一律在 Debian 13 VM 上执行；本机只编辑四件套、测试源码与文档，并做只读查看与轻量门禁。
- [同步到 VM 的副本需保持 LF 与最小 git 基线] → 沿用既有 `git archive` + 行尾归一化 + `git init` 基线的同步口径，单文件改动用 `scp`；`openspec validate --strict` 在本机跑。
- [增量格式 ratchet、注释语言与 H1/H2/H3/H4 门禁覆盖 `jassparser/test/`] → 新增测试源码按 D5 的排版与语法约束编写，用 `check_java_format.py --base` 与 `python tools/check_all.py` 验证。

## Migration Plan

无运行时迁移：改动只涉及测试源码、中文文档与本变更制品。回退路径是撤掉本批新增的 `jassparser/test/` 文件，回退后 `jassparser` 覆盖率恢复上一批 2693/6879 行、454/2235 分支，六模块汇总口径与生产产物（`desktop:runtime` / `desktop:dist` / `nativeCompile`）不受影响。

## Architecture Principles Compliance

- **SRP**：每个测试类只覆盖一个被测关注面（算术符号重载、表达式/语句重写、结构体方法表、作用域解析、语句指令追加），装配工具集中在独立具名辅助类；不触及生产类职责。
- **OCP**：通过新增 `jassparser/test/` 源码扩展，不修改既有判定逻辑、门禁脚本与汇总口径。
- **LSP**：不新增继承层次、不替换既有实现，无替换型风险。
- **DIP**：测试依赖 JDK 集合 API 与既有类的公开/包级构造与方法，不引入容器、注入框架或新抽象层。
- **ISP**：只使用被测类的实际接口，不通过反射访问私有成员。
- **LoD**：测试直接调用被测类的公开方法，不穿透到内部结构；ops 脚本仍只按模块名读取 XML。
- **CARP**：用内存 AST 节点与具名记录器组合完成装配，不用继承或克隆生产类构造夹具。
- 上述原则均不凌驾于 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态归属与各文件版权头；本轮不改生产源码，故不涉及这些硬约束的宽限。
