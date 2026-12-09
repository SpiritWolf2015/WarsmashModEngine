# Design

## Context

见 proposal.md 的 Why。补充现状约束与只读核实结论：

- 双路径日志 `/tmp/fix_ability_hotspot_smoke.log` 与 `/tmp/fix_ability_native_smoke.log`：`Exception in thread "LWJGL Application" com.etheller.interpreter.ast.debug.JassException: runThreads() encountered exception`，栈链 `CreateNeutralPassiveBuildings(war3map.j:2346)` → `CreateAllUnits(war3map.j:2384)` → `main(war3map.j:15838)` → `GlobalScope.runOneThreadLooop` → `CSimulation.update`，`Caused by: java.lang.NullPointerException: ... because "whichWidget" is null` at `JassNative642_TriggerRegisterUnitEvent.call:273`。两路均有 OpenGL 3.3 / `Loaded` / `About to run loading file`。
- `JassNative642_TriggerRegisterUnitEvent.call` 现为三行取值 + `return new HandleJassValue(eventType, whichWidget.addEvent(globalScope, whichTrigger, whichPlayerEvent));`，`whichWidget` 由 `ObjectJassValueVisitor` 从 `HandleJassValue` 取出。
- `HandleJassType.getNullValue()` 返回 `new HandleJassValue(this, null)`，且 `isNullable()` 为 true；空句柄是 JASS 语义内的合法值，不是参数缺失。`Jass2.nullable(arguments, index, visitor)` 只判 `arguments.get(index) == null`，不能替代对取出后 Java 引用的判空。
- 同包既有惯例：`JassNative862_TriggerRegisterDialogButtonEvent`、`JassNative843_TriggerRegisterPlayerEvent`、`JassNative863_TriggerRegisterDialogEvent`、`JassNative870_TriggerRegisterUnitStateEvent` 用 `if (handle == null) { return eventType.getNullValue(); }`；`JassNative855_TriggerRegisterLeaveRegion` / `858` / `JassNative643_TriggerRegisterDeathEvent` 未加守卫，属可能的后续同类缺口，但不在本次观测栈内。
- `check_java_format._check_text` 预检目标文件：250 条诊断（242 `FMT_UNUSED_IMPORT`、6 `FMT_IMPORT_ORDER`、2 `FMT_NAMING`）。其中 `FMT_NAMING: type name must be PascalCase: JassNative642_TriggerRegisterUnitEvent`（`PASCAL_CASE = ^[A-Z][A-Za-z0-9]*$`）因类名含下划线，在不改类名或不改 `check_java_format.py` 的前提下无法收敛；另一条 `method name must be camelCase: HandleJassValue` 可用全限定构造名解决。
- `check_java_format.py` 是 `--base origin/main` 增量 ratchet，改动该文件即全量检查；`check_native_image_config.py` 的 `FROZEN_CHECKS` 含 `check_java_format.py`，AOT 权威小节冻结既有 15 项门禁脚本与 CI 检查步骤，`CODEBUDDY.md` 的「Java 源码与架构原则」禁止 patch/hotfix 的类 schema（含类型增删）变更。
- AOT 冻结清单：`--no-fallback`、`fallback = false`、版本化 `META-INF/native-image/...` 元数据、三平台 CI job、16 项检查数与 8 维、`java-hotswap-shape` 主规格与 ADR 0002 修订段。

## Goals / Non-Goals

**Goals:**

- 让 JASS 触发器注册 native 对 null 句柄按既有同包惯例返回空事件句柄，解除双路径地图脚本中断，使 `graalvm-native-image` 验收不再被该缺陷阻断。
- 如实暴露格式增量 ratchet 与冻结门禁的冲突，给出待人拍板的路径，不绕过门禁、不虚构通过结论。

**Non-Goals:**

- 不改 `Jass2.java` 的 native 注册表、`ObjectJassValueVisitor`、`HandleJassType` / `HandleJassValue`、`CUnit.addEvent` 与 `GlobalScope` 执行语义。
- 不批量修复未在本次观测栈内的其它 `JassNative*TriggerRegister*` native；不改 20 Hz 锁步确定性、渲染线程状态所有权、`Gdx.app.postRunnable()` 回交。
- 不引入新依赖、不改 `nativeCompile` 接线 / 元数据 / CI / 第 16 项门禁标记，不把 native 产物设为默认；不处理 PGO 工具链选择（CE 无 `--pgo-instrument`，属 Oracle GraalVM GFTC 与 ADR 0003 复核事项）。

## Decisions

**D1 复用同包 null 句柄守卫惯例，只改一个 `call` 方法体。** 在 `whichWidget` 取值后加 `if (whichWidget == null) { return eventType.getNullValue(); }`，再保留原有 `addEvent` 返回。依据：`JassNative862_...` 等四个 native 已用同一形态，且 `HandleJassType.isNullable()` / `getNullValue()` 表明空句柄是合法 JASS 值；改动最小、不改签名与注册表，对非 null 路径零影响。备选：用 `Jass2.nullable`（只判参数是否为 Java null，对 `HandleJassValue(type, null)` 无效，已否决）、在 `CUnit.addEvent` 内兜底（NPE 发生在方法调用前，已否决）、改地图脚本或资产（仓库外资产，且属掩盖，已否决）。

**D2 修复范围限定为观测栈内的 642，其它同类 native 记为后续开放项。** 依据：`855` / `858` / `643` / `323` 有相似的未判空调用，但本次双路径日志只在 642 崩溃；一次批量改动会把多个 250 诊断文件拉进格式 ratchet，风险与范围失控。备选：一次性给所有 register native 加守卫（范围过大、无本次证据，已否决）。

**D3 门禁冲突按用户拍板如实记入提案，不绕过。** 用户已明确选择「按实情建提案」：design 记录 250 条诊断与不可收敛的类型名诊断，tasks 把「格式门禁冲突需人拍板」列为前置任务；apply 时先在该检查点停下，等待人决定路径（允许改类名 / 允许改格式门禁 / 先另起门禁前置 change），不设 `CHECK_JAVA_FORMAT_BASE`、不跳过 hooks、不改 `check_all.py` 自动发现。依据：`check_java_format.py` 是冻结的 15 项门禁之一，`check_native_image_config.py` 的 `FROZEN_CHECKS` 与 AOT 权威小节同口径；`check_java_format.py` 增量 ratchet 的语义是「改动到哪个文件就收敛哪个文件」，不能靠缩小 diff 或伪造基线规避。备选：直接改 `check_java_format.py` 豁免下划线类名（需先另起变更解除冻结约束并同步门禁自测，已否决）、删除全部未使用 import 后忽略单条类型名诊断（门禁仍 FAIL，已否决）。

**D4 验收沿用双路径冒烟与冻结清单复核。** 用 1.27a 资产 + 正斜杠临时 ini + `-loadfile OrcX02.w3x` 跑 `desktop:runGame`（HotSpot）与经 `D:/soft/green/jdk/native_build.bat` 重建的 helper-free native exe，检查 OpenGL 3.3 / `Loaded` 仍在、null-widget `JassException` 与 `Caused by ... whichWidget is null` 归零、AOT 元数据异常零新增；再按 CI 顺序跑 16 项门禁、`openspec validate --all --strict --no-interactive` 与 `./gradlew build`。依据：缺陷由双路径冒烟暴露，须用同一套工具链与资产证明解除；native exe 需重建才能包含新字节码。备选：只跑 HotSpot 或只跑静态门禁（证据不足，已否决）。

**D5 AOT 冻结清单只复核不改写。** 本变更不新增字段 / 类型，无需同步可达性元数据；161 项被检项与 29 组自测、`check_all.py` 16 项自动发现、`GATE_DIMENSIONS` 8 维、三平台 CI job 与既有 15 项门禁脚本 / CI 检查步骤保持原样；`desktop:runtime`（jlink）仍为默认产物。依据：proposal 与 `graalvm-native-image` 的「源码规范与既有 CI 检查冻结」单一权威。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | 642 只负责一次事件注册，null 句柄分支与既有注册路径职责不混淆 |
| OCP | 是 | 复用既有 `eventType.getNullValue()` 契约，不改注册表与解释器扩展点 |
| LSP | 否 | 不引入类型层次 |
| DIP | 否 | 不引入新抽象 |
| ISP | 否 | 不新增接口 |
| LoD | 是 | 只与取出的句柄和事件类型交互，不深入解释器内部结构 |
| CARP | 是 | 复用同包既有守卫写法与 `HandleJassType` 空值，不继承、不新增工具类 |

以上原则**不放宽、不改写** Java 热更结构门禁（H1 一文件一主体与 H1/H2/H3/H4）、源码规模门禁、Java 格式增量 ratchet、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头。

**确定性 / UI 线程说明**：JASS 解释器在 `LwjglApplication` 渲染线程执行，null 守卫只在句柄为空时提前返回空事件句柄，不触发 `addEvent`、不推进 `CSimulation` 状态、不引入墙钟时间 / 随机数 / 线程调度；20 Hz 固定步长与 `simulation.getSeededRandom()` 不变，网络线程仍经 `Gdx.app.postRunnable()` 回交。Java 源码仍限于可热更 Java 25 语法子集，不使用 record / sealed / permits / import module / 紧凑源文件与预览特性。

## Risks / Trade-offs

- [格式增量 ratchet 的 250 条诊断无法在不改冻结门禁的前提下全量收敛] → D3 的检查点如实停下并待人拍板，不设环境变量 / 不跳 hooks / 不改自动发现
- [null 守卫掩盖上游单位创建失败] → 只按 WC3 null 句柄语义返回空事件句柄，不改 `CreateUnit` 等上游；双路径冒烟观察脚本是否继续推进，若暴露下一个缺陷按失败分支另起变更
- [其它 `JassNative*TriggerRegister*` 存在同类未判空调用] → D2 限定范围并记为后续开放项，不虚构通过结论
- [native exe 未包含新字节码导致误判] → 用 `D:/soft/green/jdk/native_build.bat` 重建后冒烟，构建日志与 exe 时间戳可检索
- [PGO 仍不可跑] → 明确记录 CE 无 `--pgo-instrument`，数值阈值待人拍板或后续独立变更定义，默认产物不切换

## Migration Plan

无数据、API 或存档格式迁移。上线顺序：只读基线留痕 → 格式门禁冲突检查点（待人拍板）→ 按拍板结果做最小修复与必要的格式收敛 + 文档同步 → 门禁 / 构建 / 冻结清单复核 → 双路径冒烟与场景对照。回滚只需还原一个 Java 文件与一页文档；本变更不执行任何远端同步动作，归档与 delta 同步按项目工作流由人确认后进行。
