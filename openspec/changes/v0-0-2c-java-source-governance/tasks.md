# Tasks

## 1. 规范层级与产物注入

- [x] 1.1 在 `CODEBUDDY.md` 增补「Java 源码与架构原则」小节（H1/H2/H3、2000/200 有效行且只剔注释与空行、生成源码不纳入检查、SOLID 七原则、等价改写与锁步确定性约束），验证 `python tools/check_all.py` 仍通过且与「仓库校验与工具脚本约定」无冲突
- [x] 1.2 更新 `openspec/config.yaml`：context 补 H1/H2/H3、有效行口径与生成源码排除范围、七原则与 `docs/development/architecture-principles.md` 指引；`design` rules 要求逐条写架构原则合规声明，`tasks` rules 禁止安排违反原则的拆分，验证 `openspec instructions create --json` 能读到新 context
- [x] 1.3 新增 `docs/development/architecture-principles.md`（七原则的定义、实践要求、违反信号、评审检查表与优先级），含 front matter 与四向 `See also`，验证 `check_doc_links.py` 通过
- [x] 1.4 更新 `docs/development/code-style.md` 硬性规则：写入 H1/H2/H3、2000/200 有效行与原则层指引，验证 `check_doc_links.py` 通过且四向页脚有效
- [x] 1.5 更新 `docs/development/contributing.md` 的改动流程与「已知未落地事项」，加入两个新检查、提交前 SOLID 自查与整改期 CI 阻断说明，验证文中命令可直接执行
- [x] 1.6 更新 `docs/development/writing-docs.md` 的「校验脚本」与「治理 / 已落地」清单，验证 `check_doc_links.py` 通过且文档给出的命令可直接执行

## 2. Java 热更形态全量门禁

- [x] 2.1 新增 `tools/checks/check_java_hotswap_shape.py`：移植词法清理（等长空格保留换行）、大括号深度与行号判定，扫描 `<module>/src/**/*.java` 并排除构建产物目录（`build/generated-src`）、带生成器头的入库文件（`SmashJassParser.java`、`SmashJassLexer.java`）与 protobuf 等生成器输出，实现 H1a/H1b/H1c/H2/H3，诊断英文、docstring 与注释中文、仅用标准库、`run(root)` 返回 `(errors, notes)` 并报告扫描文件数
- [x] 2.2 给 `check_java_hotswap_shape.py` 增加真红自测（多顶层类型、嵌套类型、匿名类、lambda、方法引用、冒号/箭头 switch、字符串与注释不误报、if-else 等价通过、生成文件跳过、手写文件含 auto-generated 注释仍被检查），由 `check_all.py` 每次运行前调用
- [x] 2.3 在整改前的存量基线上验证门禁确实报出 278 个手写文件 / 1878 处违规（H2 1108、H1c 377、H1b 210、H3 183），且 2 个生成文件与 8 个 `build/generated-src` 文件被排除、逐规则统计与实测基线一致；临时注入单个缺陷使检查真红后恢复，确认诊断含文件名与行号

## 3. Java 源规模全量门禁

- [x] 3.1 新增 `tools/checks/check_java_size.py`：**有效行只剔除注释（`//`、`/* */`、Javadoc）与空行**，字符串/字符/文本块内容按代码计入，类行数按整个文件（含 import/package），方法行数按签名行到配对右括号（含首尾），方法识别覆盖构造器与包级私有、支持制表符与 4 空格缩进且不误判控制语句/字段初始化，阈值严格大于 2000/200；排除生成源码与构建产物，`run(root)` 报告扫描文件数
- [x] 3.2 给 `check_java_size.py` 增加口径真红自测（2000/200 边界、行/块注释与 Javadoc 不计、空行不计、字符串与文本块花括号不截断方法体、字段初始化不误判为方法、import 计入类行数、生成文件跳过、手写文件含 auto-generated 注释仍被检查）
- [x] 3.3 验证门禁在存量基线上精确报出 5 个超规模类（`Jass2.java` 10081、`CUnit.java` 4988、`MeleeUI.java` 4945、`War3MapViewer.java` 3071、`MenuUI.java` 2445）与 25 个超 200 有效行的方法（17 个文件，最大 `GameUI.inflate` 1076），排除 `SmashJassParser.java`（Bison 生成）；临时构造 2001 有效行类与 201 有效行方法使检查真红后恢复

## 4. 存量整改（每批 `./gradlew build` + `python tools/check_all.py`）

- [x] 4.1 批次 H3：把 183 处 switch 改写为 if-else / 等值比较 / 命名策略类，覆盖 91 个手写文件；保持分支求值顺序与 fall-through 语义，编译并检查通过后记录剩余违规数
- [x] 4.2 批次 H2：把 1108 处 lambda 与方法引用改写为显式循环或具名顶层类，覆盖 30 个文件；编译并检查通过后记录剩余违规数。剩余 71 处按函数式接口分组整改（`JassFunction`、`CUnitEnumFunction`/`CItemEnumFunction`/`CDestructableEnumFunction`/`QuadtreeIntersector`、`Runnable`/`LoadMapTask`、`ScopeTreeHandler`、各类 ScopeBuilder、`AbilityConstructor`、`AbilityBuilderFileListener`、`UiSoundLookup`、`Comparator`、`Iterable`、`Predicate`），共新增具名顶层类并用显式插入排序替代局部类比较器；`./gradlew build` 与 `./gradlew :core:compileJava --rerun-tasks` 通过，`check_java_hotswap_shape.py` 中 H2 违规数由 71 降为 0
- [x] 4.3 批次 H1c：把 377 处匿名内部类改写为具名顶层类并各自独立 `.java`，就近放原包、按用途具名；编译并检查通过后记录剩余违规数。实际基线 376 处（先前批次已消掉 1 处），分多轮按目标类型/捕获形态分组整改：`PathSolver`、`Runnable`/`LoadMapTask`、`JassFunction`、各类 XxxListener/Visitor/Comparator/Consumer/EnumFunction、`TypeAdapter<R>` 泛型类、带构造参数的 `extends` 类等；必要时以包级可见性与显式构造参数保持原访问语义，静态上下文去掉多余的 outer 引用，捕获变量改作具名类字段；`./gradlew build` 通过，`check_java_hotswap_shape.py` 中 H1c 违规数由 376 降为 0
- [x] 4.4 批次 H1b：把 210 处嵌套类型拆为独立顶层类型文件，必要时用包级可见性与显式构造参数保持原访问语义；编译并检查通过后记录剩余违规数。先按 155 处 static 嵌套类/接口/枚举生成同包顶层文件，再处理剩余 56 处（非静态内层类、接口内隐式静态类、depth 2 局部类）；同包重名时以 `Outer` 前缀具名，外层静态成员用 `import static Outer.*` 承接，外层实例成员以 `outer` 字段与 `this.outer.` 显式限定，必要时把 private 放宽为包级可见、补齐 import 与构造参数；`./gradlew build`、`./gradlew :core:compileJava --rerun-tasks` 与 `openspec validate --strict` 均通过，`check_java_hotswap_shape.py` 中 H1b 违规数由 210 降为 0，H1a/H1b/H1c/H2/H3 全部为 0
- [x] 4.5 批次规模：把超规模类拆至全部 ≤2000 有效行（`SmashJassParser.java` 为 Bison 生成源码，不在范围内），原类保留对外 API 作 facade 委托；再把超 200 有效行的方法按分支/阶段拆为具名方法，保持求值顺序不变；编译并检查通过后确认无类或方法超阈值。启动 4.5 时的实测基线：3 个超规模类（`CommonEnvironment.java` 2284、`CUnit.java` 4705、`MeleeUI.java` 3845）与 22 个超方法（16 个文件，最大 `GameUI.inflate` 1080）；3.3 记录的 5 个类中 `Jass2.java`/`War3MapViewer.java`/`MenuUI.java` 已在 H2/H1c/H1b 批次降到阈值内，`CommonEnvironment.java` 是拆分后新增的超规模类。整改以同包顶层 helper 类承接顺序语句段（方法对象）与整体方法迁移，原类与原方法保留对外 API 作 facade 委托，捕获变量作显式构造参数或 `outer` 字段，跨段局部变量作输出字段回写，必要时放宽 private 为包级可见；巨型 shader 字符串方法按字面量拆为多个 `private static` 方法；`./gradlew build`、`./gradlew :core:compileJava --rerun-tasks`、`openspec validate --strict` 与 `python tools/check_all.py` 均通过，`check_java_size.py` 的 CLASS_SIZE / METHOD_SIZE 违规数降为 0，`check_java_hotswap_shape.py` 仍全为 0
- [x] 4.6 逐文件核对 97 个 `simulation/` 文件与 16 个 jass 相关文件的等价性：20 Hz 固定步长不变、随机数仍走 `simulation.getSeededRandom()`、无墙钟时间/线程调度；UI 状态变更仍由渲染线程发起，网络线程仍用 `Gdx.app.postRunnable()`。从整改前基线复现 283 文件并集（278 形态违规 + 18 规模违规、形态违规数 H2 1108/H1c 377/H1b 210/H3 183 一致），确认范围为 97 个 `simulation/` 文件与 16 个 jass 相关文件（共 113 个，交集 `CAbilityOrderButtonJass.java` 只计一次）及 359 个派生 helper；全局 18 项静态模式计数整改前后一致（`getSeededRandom` 15、`SIMULATION_STEP_TIME` 113、`getGameTurnTick` 91、`postRunnable` 42、`Math.random` 22、`currentTimeMillis` 15 等），`ThreadLocalRandom`/`java.time`/`Executor`/`volatile`/`nanoTime` 始终为 0，`new Thread` 8→7 由匿名 Thread 拆为等价的 `LwjglApplicationThread`（`super("LWJGL Application")` 与 `run()` 逐句一致）解释；`WarsmashConstants.SIMULATION_STEP_TIME = 1/20f` 未改，`postRunnable` 仍分布在同 6 个文件共 42 处。逐文件做语句行保留率与调用名多重集对比，全部差异归因于 import 改写、H3 的 switch→if/else、H2 具名类/共用具名类、H1c 具名类、private 放宽、4.5 语句段与整体方法迁移；`distance`/`evaluate`/`filterScope` 各少 1 由 `JassGroupEnumUnitDistanceFilter` 被两个 JassNative 复用解释；抽查整体方法迁移的 facade 委托与 `run()` 签名一致，未发现语句丢失或求值顺序改变
- [x] 4.7 核对 18 个 `check_copyright.py` 基线文件及拆分出的新文件保留前 30 行内的原版权头，且新增 Java 文件符合 UTF-8 无 BOM / LF / 末尾换行 / 无行尾空格。以整改前 283 文件并集与 `EXPECTED` 50 项求交复现 18 个基线文件，版权关键词均在前 30 行内（最远第 13 行），`check_copyright.py` 通过；识别出从这 18 个文件拆分出的 26 个新文件原本没有版权头，已逐一复制父文件的原注释块（15/20/23 行）置顶，补后前 30 行内均含版权关键词。另全量核对整改后 2028 个新增 Java 文件的编码基线，发现并清理 1001 个文件的行尾空格，复核 BOM/CRLF/末尾换行/行尾空格问题数均为 0；`python tools/check_all.py`、`./gradlew build`、`openspec validate --all --strict`、`check_java_size.py`、`check_java_hotswap_shape.py` 与 `check_copyright.py` 均通过

## 5. 集成验证

- [ ] 5.1 在整改完成的干净工作区执行 `python tools/check_all.py`、`./gradlew build`、`openspec validate "v0-0-2c-java-source-governance" --strict`，验证全绿且无新增未跟踪产物（除预期的拆分文件）
- [ ] 5.2 按 `conventions` job 顺序本地复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`python tools/checks/check_commit_messages.py --base origin/main`，并核对 `verify-windows` 的检查入口在新脚本下仍无平台专属写法
- [ ] 5.3 对照四份 delta spec 逐条复现场景（嵌套/匿名类型、lambda、方法引用、switch、if-else 等价、2000/200 边界值与超限、注释与空行不计、方法计数范围、生成源码排除与手写文件不误排、全量覆盖、原则合规声明、模拟代码等价），验证每个场景有对应检查或可观察结果
