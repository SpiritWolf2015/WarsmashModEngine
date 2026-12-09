# Design

## Context

见 proposal.md 的 Why。补充现状约束与只读核实结论：

- 双路径日志 `/tmp/jass_fix_hotspot_smoke.log` 与 `/tmp/jass_fix_native_smoke.log`：`Exception in thread "LWJGL Application" com.etheller.interpreter.ast.debug.JassException: runThreads() encountered exception`，栈链 `CreateNeutralHostile(war3map.j:2252)` → `CreateAllUnits(war3map.j:2386)` → `main(war3map.j:15838)` → `GlobalScope.runOneThreadLooop(GlobalScope.java:660)` → `GlobalScope.runThreads(GlobalScope.java:587)` → `CSimulation.update(CSimulation.java:598)` → `War3MapViewer.update(War3MapViewer.java:1172)`。HotSpot 的 `Caused by` 为 `java.lang.NullPointerException: Cannot invoke "com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit.getHeroData()" because "whichUnit" is null` at `JassNative707_SetHeroLevel.call(JassNative707_SetHeroLevel.java:271)`；native 因 `-H:-ReduceImplicitExceptionStackTraceInformation` 缺失报「Stack trace is imprecise」，落在 `.call:268` 的同源帧。两路均有 OpenGL 3.3 / `Loaded` / `About to run loading file`。
- `JassNative707_SetHeroLevel.call` 现为三行取值（`ObjectJassValueVisitor` 取 `CUnit`、`IntegerJassValueVisitor` 取 `level`、`BooleanJassValueVisitor` 取 `fx`）→ `final CAbilityHero heroData = whichUnit.getHeroData();` → `if (heroData != null) { heroData.setHeroLevel(outer.simulation, whichUnit, level, fx); }` → `return null;`。NPE 发生在 `getHeroData()` 前，与 `heroData != null` 的下游判空无关。
- `HandleJassType.isNullable()` 为 true，`getNullValue()` 返回 `new HandleJassValue(this, null)`；空句柄是 JASS 语义内的合法值，不是参数缺失。`Jass2.nullable(arguments, index, visitor)` 只判 `arguments.get(index) == null`，不能替代对取出后 Java 引用的判空。
- 同包既有守卫惯例（按各自返回类型）：`JassNative553_GetOwningPlayer` 返回 `playerType.getNullValue()`、`570_GetUnitUserData` 返回 `IntegerJassValue.ZERO`、`595_UnitItemInSlot` 返回 `new HandleJassValue(itemType, null)`、`710_GetUnitState` 返回 `RealJassValue.ZERO`、`939_IssueImmediateOrder` 返回 `BooleanJassValue.FALSE`。`SetHeroLevel` 的 JASS 签名返回 nothing，正常路径已 `return null;`，故守卫应为 `if (whichUnit == null) { return null; }`。
- 同包 `JassNative703_SetHeroInt` / `704_SetHeroAgi` / `705_SetHeroStr` / `708_SetHeroXP` 有相同的 `whichUnit.getHeroData()` 未判空调用，但本次双路径日志只在 707 崩溃，属后续开放项。
- `check_java_format._check_text` 预检目标文件：249 条诊断（243 `FMT_UNUSED_IMPORT`、6 `FMT_IMPORT_ORDER`），无 `FMT_NAMING`；原因是 `allow-jass-native-underscore-type-names`（已推送 `236f8b26`）加入的 `MECHANICAL_SPLIT_TYPE = ^(?:JassNative\d+_[A-Z][A-Za-z0-9]*|Jass2Anon\d+)$` 覆盖了类名形态。与前一变更的 250 条（含 2 条不可收敛命名诊断）不同，本次不存在需人拍板的门禁冲突。
- `check_java_format.py` 是 `--base origin/main` 增量 ratchet，改动该文件即全量检查；`check_native_image_config.py` 的 `FROZEN_CHECKS` 含 `check_java_format.py`，AOT 权威小节冻结既有 15 项门禁脚本与 CI 检查步骤，`CODEBUDDY.md` 的「Java 源码与架构原则」禁止 patch/hotfix 的类 schema（含类型增删）变更。
- AOT 冻结清单：`--no-fallback`、`fallback = false`、版本化 `META-INF/native-image/...` 元数据、三平台 CI job、16 项检查数与 8 维、`java-hotswap-shape` 主规格与 ADR 0002 修订段。
- 基线门禁状态：`openspec validate --all --strict --no-interactive` 29 passed / 0 failed，`python tools/check_all.py` 16 / 0，活动 change 仅 `graalvm-native-image` 11/13。

## Goals / Non-Goals

**Goals:**

- 让 `SetHeroLevel` 对 null 单位句柄按 JASS nothing 语义提前返回，解除双路径地图脚本中断，使 `graalvm-native-image` 验收不再被该缺陷阻断。
- 在同一原子步收敛目标文件的 249 条格式诊断，保持冻结门禁语义与机械拆分类名豁免口径不变，如实记录下一个下游缺陷（若暴露）。

**Non-Goals:**

- 不改 `Jass2.java` 的 native 注册表、`ObjectJassValueVisitor`、`HandleJassType` / `HandleJassValue`、`CUnit.getHeroData()`、`CAbilityHero.setHeroLevel` 与 `GlobalScope` 执行语义。
- 不批量修复未在本次观测栈内的 `703` / `704` / `705` / `708` 等同类 native；不改 20 Hz 锁步确定性、渲染线程状态所有权、`Gdx.app.postRunnable()` 回交。
- 不引入新依赖、不改 `nativeCompile` 接线 / 元数据 / CI / 第 16 项门禁标记，不把 native 产物设为默认；不处理 PGO 工具链选择（CE 无 `--pgo-instrument`，属 Oracle GraalVM GFTC 与 ADR 0003 复核事项）。

## Decisions

**D1 复用同包按返回类型守卫的惯例，只改一个 `call` 方法体。** 在 `whichUnit` 取值后加 `if (whichUnit == null) { return null; }`，再保留原有 `heroData` 判空与 `setHeroLevel` 返回。依据：`SetHeroLevel` 返回 nothing，正常路径已 `return null;`；`553` / `570` / `595` / `710` / `939` 已按各自返回类型使用同一形态，且 `HandleJassType.isNullable()` 表明空句柄是合法 JASS 值；改动最小、不改签名与注册表，对非 null 路径零影响。备选：用 `Jass2.nullable`（只判参数是否为 Java null，对 `HandleJassValue(type, null)` 无效，已否决）、在 `CUnit.getHeroData()` 内兜底（NPE 发生在方法调用前，已否决）、改地图脚本或资产（仓库外资产，且属掩盖，已否决）、返回 `IntegerJassValue.ZERO` 之类（与 nothing 路径的 `return null;` 不一致，已否决）。

**D2 修复范围限定为观测栈内的 707，其它同类 native 记为后续开放项。** 依据：`703` / `704` / `705` / `708` 有相同的未判空调用，但本次双路径日志只在 707 崩溃；一次批量改动会把多个 249 诊断级文件拉进格式 ratchet，风险与范围失控。备选：一次性给所有英雄类 native 加守卫（范围过大、无本次证据，已否决）。

**D3 格式诊断在同一原子步收敛，门禁冲突如实记录但不停下待人拍板。** 249 条诊断全部可由删未使用 import 与修 import 分组收敛，且 `FMT_NAMING` 已由 `236f8b26` 的形态白名单覆盖；tasks 把「只读基线核实诊断分布与豁免生效」列为 1.2，确认无不可收敛项后直接实施，不设 `CHECK_JAVA_FORMAT_BASE`、不跳过 hooks、不改 `check_all.py` 自动发现。依据：`check_java_format.py` 增量 ratchet 的语义是「改动到哪个文件就收敛哪个文件」；此时不存在需要人拍板的冻结规则冲突，强行制造检查点只会阻塞已授权的实施。备选：沿用前一变更的「待人拍板」检查点（本次无冲突，属误用，已否决）、改 `check_java_format.py` 放宽 `PASCAL_CASE`（破坏已拍板窄豁免口径，已否决）。

**D4 验收沿用双路径冒烟与冻结清单复核。** 用 1.27a 资产 + 正斜杠临时 ini + `-loadfile OrcX02.w3x` 跑 `desktop:runGame`（HotSpot）与经 `D:/soft/green/jdk/native_build.bat` 重建的 helper-free native exe，检查 OpenGL 3.3 / `Loaded` 仍在、null-unit `JassException` 与 `Caused by ... whichUnit is null` 归零、AOT 元数据异常零新增；再按 CI 顺序跑 16 项门禁、`openspec validate --all --strict --no-interactive` 与 `./gradlew build`。依据：缺陷由双路径冒烟暴露，须用同一套工具链与资产证明解除；native exe 需重建才能包含新字节码。备选：只跑 HotSpot 或只跑静态门禁（证据不足，已否决）。

**D5 AOT 冻结清单只复核不改写。** 本变更不新增字段 / 类型，无需同步可达性元数据；161 项被检项与 29 组自测、`check_all.py` 16 项自动发现、`GATE_DIMENSIONS` 8 维、三平台 CI job 与既有 15 项门禁脚本 / CI 检查步骤保持原样；`desktop:runtime`（jlink）仍为默认产物。依据：proposal 与 `graalvm-native-image` 的「源码规范与既有 CI 检查冻结」单一权威。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | 707 只负责一次英雄等级设置，null 句柄分支与既有 heroData 路径职责不混淆 |
| OCP | 是 | 复用既有 `return null;` 的 nothing 契约，不改注册表与解释器扩展点 |
| LSP | 否 | 不引入类型层次 |
| DIP | 否 | 不引入新抽象 |
| ISP | 否 | 不新增接口 |
| LoD | 是 | 只与取出的单位句柄和 `CAbilityHero` 交互，不深入解释器内部结构 |
| CARP | 是 | 复用同包既有守卫写法与 `HandleJassType` 空值，不继承、不新增工具类 |

以上原则**不放宽、不改写** Java 热更结构门禁（H1 一文件一主体与 H1/H2/H3/H4）、源码规模门禁、Java 格式增量 ratchet、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头。Java 源码仍限于可热更 Java 25 语法子集，不使用 record / sealed / permits / import module / 紧凑源文件与预览特性；null 守卫只是方法体内的提前返回，不增删方法 / 字段 / 类型、不改类 schema。

**确定性 / UI 线程说明**：JASS 解释器在 `LwjglApplication` 渲染线程执行，null 守卫只在句柄为空时提前返回，不触发 `getHeroData()` / `setHeroLevel`、不推进 `CSimulation` 状态、不引入墙钟时间 / 随机数 / 线程调度；20 Hz 固定步长与 `simulation.getSeededRandom()` 不变，网络线程仍经 `Gdx.app.postRunnable()` 回交。

## Risks / Trade-offs

- [格式增量 ratchet 的 249 条诊断涉及 243 个 import 删除] → 只删真正未使用的 import，保留 `CUnit`、`CAbilityHero`、`ObjectJassValueVisitor`、`IntegerJassValueVisitor`、`BooleanJassValueVisitor`、`JassException` 等实际引用，收敛后用 `./gradlew build` 与 `check_java_format.py --base origin/main` 双验证
- [null 守卫掩盖上游单位创建失败] → 只按 WC3 null 句柄语义提前返回，不改 `CreateUnit` 等上游；双路径冒烟观察脚本是否继续推进，若暴露下一个缺陷按失败分支另起变更
- [其它英雄类 native 存在同类未判空调用] → D2 限定范围并记为后续开放项，不虚构通过结论
- [native exe 未包含新字节码导致误判] → 用 `D:/soft/green/jdk/native_build.bat` 重建后冒烟，构建日志与 exe 时间戳可检索
- [native 栈帧不精确] → 以 HotSpot 的精确 `Caused by` 为根因判据，native 只核对同源 `.call` 帧与 `CreateNeutralHostile` 栈链，不改 `-H:-ReduceImplicitExceptionStackTraceInformation` 冻结构建参数
- [PGO 仍不可跑] → 明确记录 CE 无 `--pgo-instrument`，数值阈值待人拍板或后续独立变更定义，默认产物不切换

## Migration Plan

无数据、API 或存档格式迁移。上线顺序：只读基线留痕 → 门禁诊断分布与豁免生效核实 → 最小修复与必要格式收敛 + 文档同步 → 门禁 / 构建 / 冻结清单复核 → 双路径冒烟与场景对照。回滚只需还原一个 Java 文件与一页文档；本变更不执行任何远端同步动作，归档与 delta 同步按项目工作流由人确认后进行。
