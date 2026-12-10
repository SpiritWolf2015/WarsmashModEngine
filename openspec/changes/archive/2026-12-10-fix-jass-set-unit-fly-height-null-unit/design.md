# Design

## Context

见 proposal.md 的 Why。补充现状约束与只读核实结论：

- 双路径日志 `/tmp/fix_jass731_hotspot_smoke.log` 与 `/tmp/fix_jass731_native_smoke.log`：`Exception in thread "LWJGL Application" com.etheller.interpreter.ast.debug.JassException: runThreads() encountered exception`，栈链 `SetUnitFlyHeightBJ(Scripts\Blizzard.j:3242)` → `Trig_Intro_Cinematic_Q_Actions(war3map.j:6914)` → `GlobalScope.runOneThreadLooop(GlobalScope.java:660)` → `GlobalScope.runThreads(GlobalScope.java:587)` → `CSimulation.update(CSimulation.java:598)` → `War3MapViewer.update(War3MapViewer.java:1172)`。HotSpot 的 `Caused by` 为 `java.lang.NullPointerException: Cannot invoke "com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit.setFlyHeight(float)" because "whichUnit" is null` at `JassNative743_SetUnitFlyHeight.call(JassNative743_SetUnitFlyHeight.java:270)`；native 因隐式异常栈精简落在同源 `.call` 帧（不精确 `:266`）。两路均有 OpenGL 3.3 / `Loaded` / `About to run loading file`，743 帧各 2 次，731 帧、`Trig_Init_02_Units_Actions(war3map.j:3053)`、728 帧与 `SetUnitTimeScalePercent` 栈链归零，native 侧 `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` / `unsafeAllocated` 零新增。
- `JassNative743_SetUnitFlyHeight.call` 现为三行取值（`ObjectJassValueVisitor` 取 `CUnit whichUnit`、`RealJassValueVisitor` 取 `float newHeight` 与 `double rate`，后者带 `// 待办：速率` 注释）→ `whichUnit.setFlyHeight(newHeight);` → `return null;`。NPE 发生在 `setFlyHeight` 调用前，与飞行高度 / 速率逻辑无关；`rate` 目前未参与赋值。
- 这是**空单位句柄**，不是渲染对等体缺失：`HandleJassType.isNullable()` 与 `getNullValue()` 产生 `HandleJassValue(type, null)`，`ObjectJassValueVisitor` 取出 Java null；`War3MapViewer.getRenderPeer` 与 `unitToRenderPeer` 映射不在本缺陷链上，因此 `renderPeer == null` 守卫不能替代 `whichUnit == null` 守卫。同形态守卫已见于 `JassNative706_SelectHeroSkill.java:28`、`JassNative707_SetHeroLevel.java:29` 与已归档的 `JassNative731_SetUnitOwner`；均在全部参数取值之后、首次解引用之前提前返回。
- `check_java_format._check_text` 预检 743 文件：251 条诊断（245 `FMT_UNUSED_IMPORT`、6 `FMT_IMPORT_ORDER`），无 `FMT_NAMING`；实际使用的 import 仅 8 个（`List`、`JassFunction`、`GlobalScope`、`TriggerExecutionScope`、`JassValue`、`ObjectJassValueVisitor`、`RealJassValueVisitor`、`CUnit`），`import static ... Jass2.nullable` 未使用需删除。`MECHANICAL_SPLIT_TYPE` 覆盖机械拆分类名，`new <Type>(` 构造表达式窄豁免已生效；`check_java_format.py` 是 `--base origin/main` 增量 ratchet（当前 `origin/main` 为 `f0f624b5`），改动该文件即全量检查，且 ratchet 内的 731 文件已收敛为 0 诊断。与 706 变更不同，本次不存在需人拍板的冻结规则冲突，无需门禁前置 change。
- 743 是机械拆分产物：类体与 `call` 方法体压在文件末部的单行 / 少行内，缩进不规则；收敛方式沿用 731 的原子步做法（删未使用 import、修分组、展开 `call` 方法体并插入守卫），不引入新类型或新语法。
- `docs/explanation/jass-runtime.md` 已有「单位类 native 同样按各自返回类型对 null 句柄提前返回、不再解引用（nothing 返回 `null`…）」说明，覆盖本缺陷的语义；必要时补一句 `SetUnitFlyHeight` 的 nothing 提前返回，保持 front matter 与四向 See also 不变。
- AOT 冻结清单：`--no-fallback`、`fallback = false`、版本化 `META-INF/native-image/...` 元数据、三平台 CI job、16 项检查数与 8 维、`java-hotswap-shape` 主规格与 ADR 0002 修订段。
- 基线门禁状态：`python tools/check_all.py` 16 / 0，`openspec validate --all --strict --no-interactive` 35 passed / 0 failed（归档 731 后；新 change 计入且四件套完成后为 36），第 16 项门禁 161 native image items / 29 self-test cases；活动 change 有 `allow-jass-native-constructor-call-type-name`（7/7）与 `graalvm-native-image`（11/13）。

## Goals / Non-Goals

**Goals:**

- 让 `SetUnitFlyHeight` 在空单位句柄时按 JASS nothing 语义提前返回，解除双路径地图脚本中断，使 `graalvm-native-image` 5.3 的直接实测验收不再被该缺陷阻断。
- 在同一原子步收敛 251 条格式诊断，保持冻结门禁语义与机械拆分类名 / 构造表达式豁免口径不变，如实记录下一个下游缺陷（若暴露）。

**Non-Goals:**

- 不改 `Jass2.java` 的 native 注册表、`ObjectJassValueVisitor` / `RealJassValueVisitor`、`CUnit.setFlyHeight`、`RealJassValueVisitor` 的浮点取值与 `GlobalScope` 执行语义；不实现 `// 待办：速率` 的速率逻辑。
- 不批量修复未在本次观测栈内的其它空句柄未判空 native；不改 20 Hz 锁步确定性、渲染线程状态所有权、`Gdx.app.postRunnable()` 回交。
- 不引入新依赖、不改 `nativeCompile` 接线 / 元数据 / CI / 第 16 项门禁标记，不把 native 产物设为默认；不处理 PGO 工具链选择（开源 CE 无 `--pgo-instrument`，验收只报实测曲线与相对结论、不设数值阈值，峰值吞吐不是硬指标，不引入 Leyden AOT Cache / Oracle GraalVM）。

## Decisions

**D1 复用 nothing 返回契约，只改一个 `call` 方法体。** 在三个参数取值之后加 `if (whichUnit == null) { return null; }`，再保留原有 `whichUnit.setFlyHeight(newHeight)`、`// 待办：速率` 注释与 `return null;`。依据：`SetUnitFlyHeight` 返回 nothing，正常路径已 `return null;`；空句柄时不设置飞行高度是合理的模拟层语义；改动最小、不改签名与注册表，对非 null 路径零影响，且与 706 / 707 / 731 的守卫位置一致（全部参数取值后、首次解引用前）。备选：守卫放在首个参数取值后（会改变 `newHeight` / `rate` 的 visitor 求值顺序，已否决）、用 `renderPeer == null` 守卫（本缺陷是空句柄而非渲染对等体缺失，已否决）、改 `ObjectJassValueVisitor` 返回占位单位（影响所有调用方与模拟状态，已否决）、改地图脚本或资产（仓库外资产且属掩盖，已否决）。

**D2 修复范围限定为观测栈内的 743，其它同类 native 记为后续开放项。** 依据：同包其它 native 可能有相同的未判空用法，但本次双路径日志只在 743 崩溃；一次批量改动会把多个 250 诊断级文件拉进格式 ratchet，风险与范围失控。备选：一次性给所有空句柄类 native 加守卫（范围过大、无本次证据，已否决）。

**D3 251 条诊断在同一原子步收敛，不制造检查点。** 全部可由删未使用 import 与修 import 分组收敛，且无 `FMT_NAMING` 不可收敛项；不设 `CHECK_JAVA_FORMAT_BASE`、不跳过 hooks、不改 `check_all.py` 自动发现。依据：`check_java_format.py` 增量 ratchet 的语义是「改动到哪个文件就收敛哪个文件」；此时不存在需要人拍板的冻结规则冲突，强行制造检查点只会阻塞已授权的实施。备选：沿用 706 变更的「待人拍板」检查点（本次无冲突，属误用，已否决）、改 `check_java_format.py` 放宽规则（破坏已拍板的两次窄豁免口径，已否决）。

**D4 验收沿用双路径冒烟与冻结清单复核。** 用 1.27a 资产 + 正斜杠临时 ini + `-loadfile OrcX02.w3x` 跑 `desktop:runGame`（HotSpot）与经 `D:/soft/green/jdk/native_build.bat` 重建的 helper-free native exe，检查 OpenGL 3.3 / `Loaded` 仍在、743 同源 `.call` 帧归零、AOT 元数据异常零新增；再按 CI 顺序跑 16 项门禁、`openspec validate --all --strict --no-interactive` 与 `./gradlew build`。依据：缺陷由双路径冒烟暴露，须用同一套工具链与资产证明解除；native exe 需重建才能包含新字节码。备选：只跑 HotSpot 或只跑静态门禁（证据不足，已否决）。

**D5 AOT 冻结清单只复核不改写。** 本变更不新增字段 / 类型，无需同步可达性元数据；161 项被检项与 29 组自测、`check_all.py` 16 项自动发现、`GATE_DIMENSIONS` 8 维、三平台 CI job 与既有 15 项门禁脚本 / CI 检查步骤保持原样；`desktop:runtime`（jlink）仍为默认产物，ADR 0003 仍 `proposed`。依据：proposal 与 `graalvm-native-image` 的「源码规范与既有 CI 检查冻结」单一权威。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | 743 只负责一次单位飞行高度设置，空句柄分支与既有 `setFlyHeight` 路径职责不混淆 |
| OCP | 是 | 复用既有 `return null;` 的 nothing 契约，不改注册表与解释器扩展点 |
| LSP | 否 | 不引入类型层次 |
| DIP | 否 | 不引入新抽象 |
| ISP | 否 | 不新增接口 |
| LoD | 是 | 只与取出的单位与浮点参数交互，不深入解释器内部结构 |
| CARP | 是 | 复用同包既有守卫写法与 nothing 返回值，不继承、不新增工具类 |

以上原则**不放宽、不改写** Java 热更结构门禁（H1 一文件一主体与 H1/H2/H3/H4）、源码规模门禁、Java 格式增量 ratchet、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头。Java 源码仍限于可热更 Java 25 语法子集，不使用 record / sealed / permits / import module / 紧凑源文件与预览特性；null 守卫只是方法体内的提前返回，不增删方法 / 字段 / 类型、不改类 schema；Java 源码仍严格符合 JVM 热更规范，一个 `.java` 只允许声明一个语法主体。

**确定性 / UI 线程说明**：JASS 解释器在 `LwjglApplication` 渲染线程执行，null 守卫只在空单位句柄时提前返回，不触发 `setFlyHeight`、不推进 `CSimulation` 状态、不引入墙钟时间 / 随机数 / 线程调度；20 Hz 固定步长与 `simulation.getSeededRandom()` 不变，网络线程仍经 `Gdx.app.postRunnable()` 回交。这属于「不触及模拟逻辑与锁步确定性」的改动，不是模拟层行为变更。

**AOT 与冻结门禁说明**：`--no-fallback`、版本化 `META-INF/native-image/...` 元数据、三平台 CI job、16 项检查数与 8 维、既有 15 项门禁脚本与 CI 检查步骤保持冻结；`--no-fallback` 不作「失效参数」改写，第 16 项门禁标记 / 自测不扩展，`check_all.py` 自动发现不变。

## Risks / Trade-offs

- [格式增量 ratchet 的 251 条诊断涉及 245 个 import 删除] → 只删真正未使用的 import，保留 `List`、`JassFunction`、`GlobalScope`、`TriggerExecutionScope`、`JassValue`、`ObjectJassValueVisitor`、`RealJassValueVisitor`、`CUnit` 等实际引用，收敛后用 `./gradlew build` 与 `check_java_format.py --base origin/main` 双验证
- [机械拆分产物的方法体压在单行内，展开时可能触碰 `// 待办：速率` 注释] → 保留注释与 `rate` 取值的形态，只新增守卫，不改求值顺序
- [null 守卫掩盖上游单位创建失败] → 只按模拟层语义提前返回，不改句柄类型与 `ObjectJassValueVisitor`；双路径冒烟观察脚本是否继续推进，若暴露下一个缺陷按失败分支另起变更
- [其它空句柄类 native 存在同类未判空调用] → D2 限定范围并记为后续开放项，不虚构通过结论
- [native exe 未包含新字节码导致误判] → 用 `D:/soft/green/jdk/native_build.bat` 重建后冒烟，构建日志与 exe 时间戳可检索
- [native 栈帧不精确] → 以 HotSpot 的精确 `Caused by` 为根因判据，native 只核对同源 `.call` 帧，不改 `-H:-ReduceImplicitExceptionStackTraceInformation` 冻结构建参数
- [PGO 仍不可跑] → 明确记录开源 CE 无 PGO，验收只报实测曲线与相对结论、不设数值阈值，默认产物不切换

## Migration Plan

无数据、API 或存档格式迁移。上线顺序：只读基线留痕 → 门禁诊断分布与豁免生效核实 → 最小修复与必要格式收敛 + 文档同步 → 门禁 / 构建 / 冻结清单复核 → 双路径冒烟与场景对照。回滚只需还原一个 Java 文件与一页文档；本变更不执行任何远端同步动作，归档与 delta 同步按项目工作流由人确认后进行。

## Open Questions

- 代表性对局的具体采集方式（仅影响 `graalvm-native-image` 5.3 复测）与是否换 Liberica NIK 属可延后项，不改变本变更的规格与任务拆分。
