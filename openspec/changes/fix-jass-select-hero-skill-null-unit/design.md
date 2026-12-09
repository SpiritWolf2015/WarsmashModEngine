# Design

## Context

见 proposal.md 的 Why。补充现状约束与只读核实结论：

- 双路径日志 `/tmp/fix_jass707_hotspot_smoke.log` 与 `/tmp/fix_jass707_native_smoke.log`：`Exception in thread "LWJGL Application" com.etheller.interpreter.ast.debug.JassException: runThreads() encountered exception`，栈链 `CreateNeutralHostile(war3map.j:2253)` → `CreateAllUnits(war3map.j:2386)` → `main(war3map.j:15838)` → `GlobalScope.runOneThreadLooop(GlobalScope.java:660)` → `GlobalScope.runThreads(GlobalScope.java:587)` → `CSimulation.update(CSimulation.java:598)` → `War3MapViewer.update(War3MapViewer.java:1172)`。HotSpot 的 `Caused by` 为 `java.lang.NullPointerException: Cannot invoke "com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit.getHeroData()" because "whichUnit" is null` at `JassNative706_SelectHeroSkill.call(JassNative706_SelectHeroSkill.java:270)`；native 因隐式异常栈精简落在同源 `.call` 帧（不精确 `:268`）。两路均有 OpenGL 3.3 / `Loaded` / `About to run loading file`，706 帧各 2 次，707 帧归零，native 侧 `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` / `unsafeAllocated` 零新增。
- `JassNative706_SelectHeroSkill.call` 现为两行取值（`ObjectJassValueVisitor` 取 `CUnit`、`IntegerJassValueVisitor` 取 `skill`）→ `final CAbilityHero heroData = whichUnit.getHeroData();` → `if (heroData != null) { heroData.selectHeroSkill(outer.simulation, whichUnit, new War3ID(skill)); }` → `return null;`。NPE 发生在 `getHeroData()` 前，与 `heroData != null` 的下游判空无关。
- `HandleJassType.isNullable()` 为 true，`getNullValue()` 返回 `new HandleJassValue(this, null)`；空句柄是 JASS 语义内的合法值，不是参数缺失。`Jass2.nullable(arguments, index, visitor)` 只判 `arguments.get(index) == null`，不能替代对取出后 Java 引用的判空。
- 同包既有守卫惯例（按各自返回类型）：`JassNative553_GetOwningPlayer` 返回 `playerType.getNullValue()`、`570_GetUnitUserData` 返回 `IntegerJassValue.ZERO`、`595_UnitItemInSlot` 返回 `new HandleJassValue(itemType, null)`、`710_GetUnitState` 返回 `RealJassValue.ZERO`、`939_IssueImmediateOrder` 返回 `BooleanJassValue.FALSE`。`SelectHeroSkill` 的 JASS 签名返回 nothing，正常路径已 `return null;`，故守卫应为 `if (whichUnit == null) { return null; }`。
- `check_java_format._check_text` 预检 706 文件：250 条诊断（243 `FMT_UNUSED_IMPORT`、6 `FMT_IMPORT_ORDER`、1 `FMT_NAMING: method name must be camelCase: War3ID` 于第 272 行 `new War3ID(skill)`）。`METHOD_DECL = re.compile(r"\b([A-Za-z_$][\w$<>\[\],.?]*)\s+([A-Za-z_$][\w$]*)\s*\(")` 把 `new War3ID(` 当作「返回类型 + 方法名」，`_naming_issues` 遂判定首字母大写的方法名违规。类名 `JassNative706_SelectHeroSkill` 已被 `MECHANICAL_SPLIT_TYPE = ^(?:JassNative\d+_[A-Z][A-Za-z0-9]*|Jass2Anon\d+)$`（已推送 `236f8b26`）豁免，无类型名诊断。`War3ID` 只有 `public War3ID(int)` 构造器与 `fromString(String)` 静态工厂，`CAbilityHero.selectHeroSkill(CSimulation, CUnit, War3ID)` 需要 `War3ID` 实例，等价改写无法避开 `new War3ID(` 形态。
- `check_java_format.py` 是 `--base origin/main` 增量 ratchet，改动该文件即全量检查；`check_native_image_config.py` 的 `FROZEN_CHECKS` 含 `check_java_format.py`，AOT 权威小节冻结既有 15 项门禁脚本与 CI 检查步骤，CODEBUDDY.md 的「冻结口径的窄例外（人拍板）」要求逐次人拍板，不允许本变更擅自加豁免。
- 基线门禁状态：`openspec validate --all --strict --no-interactive` 31 passed / 0 failed，`python tools/check_all.py` 16 / 0，第 16 项门禁 161 native image items / 29 self-test cases；活动 change 仅 `graalvm-native-image` 11/13。

## Goals / Non-Goals

**Goals:**

- 让 `SelectHeroSkill` 对 null 单位句柄按 JASS nothing 语义提前返回，解除双路径地图脚本中断，使 `graalvm-native-image` 5.3 的实测验收不再被该缺陷阻断。
- 在同一原子步收敛 249 条可收敛格式诊断，如实记录第 250 条不可收敛命名诊断为待人拍板的冻结规则冲突检查点，保持冻结门禁语义与机械拆分类名豁免口径不变。

**Non-Goals:**

- 不改 `Jass2.java` 的 native 注册表、`ObjectJassValueVisitor`、`HandleJassType` / `HandleJassValue`、`CUnit.getHeroData()`、`CAbilityHero.selectHeroSkill`、`War3ID` 与 `GlobalScope` 执行语义。
- 不批量修复未在本次观测栈内的 `703` / `704` / `705` / `708` 等同类 native；不改 20 Hz 锁步确定性、渲染线程状态所有权、`Gdx.app.postRunnable()` 回交。
- 不引入新依赖、不改 `nativeCompile` 接线 / 元数据 / CI / 第 16 项门禁标记，不把 native 产物设为默认；不处理 PGO 工具链选择（开源 CE 无 `--pgo-instrument`，验收只报实测曲线与相对结论、不设数值阈值，峰值吞吐不是硬指标，不引入 Leyden AOT Cache / Oracle GraalVM）。
- 不擅自修改 `check_java_format.py` 加窄豁免；该决定留待人拍板或另起门禁前置 change。

## Decisions

**D1 复用同包按返回类型守卫的惯例，只改一个 `call` 方法体。** 在 `whichUnit` 取值后加 `if (whichUnit == null) { return null; }`，再保留原有 `heroData` 判空与 `selectHeroSkill` 返回。依据：`SelectHeroSkill` 返回 nothing，正常路径已 `return null;`；`553` / `570` / `595` / `710` / `939` 已按各自返回类型使用同一形态，且 `HandleJassType.isNullable()` 表明空句柄是合法 JASS 值；改动最小、不改签名与注册表，对非 null 路径零影响。备选：用 `Jass2.nullable`（只判参数是否为 Java null，对 `HandleJassValue(type, null)` 无效，已否决）、在 `CUnit.getHeroData()` 内兜底（NPE 发生在方法调用前，已否决）、改地图脚本或资产（仓库外资产，且属掩盖，已否决）、返回 `IntegerJassValue.ZERO` 之类（与 nothing 路径的 `return null;` 不一致，已否决）。

**D2 修复范围限定为观测栈内的 706，其它同类 native 记为后续开放项。** 依据：`703` / `704` / `705` / `708` 有相同的未判空调用，但本次双路径日志只在 706 崩溃；一次批量改动会把多个 250 诊断级文件拉进格式 ratchet，风险与范围失控。备选：一次性给所有英雄类 native 加守卫（范围过大、无本次证据，已否决）。

**D3 249 条可收敛诊断在同一原子步处理，1 条不可收敛诊断设人拍板检查点。** 前 249 条全部可由删未使用 import 与修 import 分组收敛；第 250 条 `FMT_NAMING: method name must be camelCase: War3ID` 源于 `METHOD_DECL` 对 `new War3ID(` 的误判，不能通过等价改写源码避开，也不能靠已生效的 `MECHANICAL_SPLIT_TYPE` 类型名豁免覆盖。按项目「冻结口径的窄例外须逐次人拍板」惯例，tasks 把「只读核实诊断分布与豁免生效」列为 1.2，并设显式检查点记录该冲突；apply 到检查点时由人决定是另起门禁前置 change 加 `new Type(` 形态豁免并同步内嵌自测，还是直接拍板本次豁免口径。依据：与前一变更不同，本次确实存在不可收敛项，静默绕过等于破坏已拍板的窄豁免口径。备选：不设 `CHECK_JAVA_FORMAT_BASE`、不跳过 hooks、不改 `check_all.py` 自动发现；把冲突写成「已收敛」或擅自放宽 `PASCAL_CASE`（口径失真且违反冻结约束，已否决）、沿用前一变更的「本次无冲突直接实施」（本次有冲突，属误用，已否决）。

**D4 验收沿用双路径冒烟与冻结清单复核。** 用 1.27a 资产 + 正斜杠临时 ini + `-loadfile OrcX02.w3x` 跑 `desktop:runGame`（HotSpot）与经 `D:/soft/green/jdk/native_build.bat` 重建的 helper-free native exe，检查 OpenGL 3.3 / `Loaded` 仍在、706 同源 `.call` 帧归零、AOT 元数据异常零新增；再按 CI 顺序跑 16 项门禁、`openspec validate --all --strict --no-interactive` 与 `./gradlew build`。依据：缺陷由双路径冒烟暴露，须用同一套工具链与资产证明解除；native exe 需重建才能包含新字节码。备选：只跑 HotSpot 或只跑静态门禁（证据不足，已否决）。

**D5 AOT 冻结清单只复核不改写。** 本变更不新增字段 / 类型，无需同步可达性元数据；161 项被检项与 29 组自测、`check_all.py` 16 项自动发现、`GATE_DIMENSIONS` 8 维、三平台 CI job 与既有 15 项门禁脚本 / CI 检查步骤保持原样；`desktop:runtime`（jlink）仍为默认产物，ADR 0003 仍 `proposed`。依据：proposal 与 `graalvm-native-image` 的「源码规范与既有 CI 检查冻结」单一权威。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | 706 只负责一次英雄技能选择，null 句柄分支与既有 heroData 路径职责不混淆 |
| OCP | 是 | 复用既有 `return null;` 的 nothing 契约，不改注册表与解释器扩展点 |
| LSP | 否 | 不引入类型层次 |
| DIP | 否 | 不引入新抽象 |
| ISP | 否 | 不新增接口 |
| LoD | 是 | 只与取出的单位句柄和 `CAbilityHero` 交互，不深入解释器内部结构 |
| CARP | 是 | 复用同包既有守卫写法与 `HandleJassType` 空值，不继承、不新增工具类 |

以上原则**不放宽、不改写** Java 热更结构门禁（H1 一文件一主体与 H1/H2/H3/H4）、源码规模门禁、Java 格式增量 ratchet、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头。Java 源码仍限于可热更 Java 25 语法子集，不使用 record / sealed / permits / import module / 紧凑源文件与预览特性；null 守卫只是方法体内的提前返回，不增删方法 / 字段 / 类型、不改类 schema。

**确定性 / UI 线程说明**：JASS 解释器在 `LwjglApplication` 渲染线程执行，null 守卫只在句柄为空时提前返回，不触发 `getHeroData()` / `selectHeroSkill`、不推进 `CSimulation` 状态、不引入墙钟时间 / 随机数 / 线程调度；20 Hz 固定步长与 `simulation.getSeededRandom()` 不变，网络线程仍经 `Gdx.app.postRunnable()` 回交。

## Risks / Trade-offs

- [格式增量 ratchet 的 250 条诊断涉及 243 个 import 删除] → 只删真正未使用的 import，保留 `CUnit`、`CAbilityHero`、`War3ID`、`ObjectJassValueVisitor`、`IntegerJassValueVisitor`、`JassFunction` 等实际引用，收敛后用 `./gradlew build` 与 `check_java_format.py --base origin/main` 双验证
- [第 250 条 `FMT_NAMING` 不可收敛导致门禁 FAIL] → D3 的人拍板检查点；如实记录冲突，不静默绕过、不擅自改门禁脚本
- [null 守卫掩盖上游单位创建失败] → 只按 WC3 null 句柄语义提前返回，不改 `CreateUnit` 等上游；双路径冒烟观察脚本是否继续推进，若暴露下一个缺陷按失败分支另起变更
- [其它英雄类 native 存在同类未判空调用] → D2 限定范围并记为后续开放项，不虚构通过结论
- [native exe 未包含新字节码导致误判] → 用 `D:/soft/green/jdk/native_build.bat` 重建后冒烟，构建日志与 exe 时间戳可检索
- [native 栈帧不精确] → 以 HotSpot 的精确 `Caused by` 为根因判据，native 只核对同源 `.call` 帧与 `CreateNeutralHostile` 栈链，不改 `-H:-ReduceImplicitExceptionStackTraceInformation` 冻结构建参数
- [PGO 仍不可跑] → 明确记录开源 CE 无 PGO，验收只报实测曲线与相对结论、不设数值阈值，默认产物不切换

## Migration Plan

无数据、API 或存档格式迁移。上线顺序：只读基线留痕 → 门禁诊断分布与豁免生效核实（含 FMT_NAMING 冲突检查点）→ 人拍板冲突处理（如需）→ 最小修复与必要格式收敛 + 文档同步 → 门禁 / 构建 / 冻结清单复核 → 双路径冒烟与场景对照。回滚只需还原一个 Java 文件与一页文档；本变更不执行任何远端同步动作，归档与 delta 同步按项目工作流由人确认后进行。

## Open Questions

- 第 250 条 `FMT_NAMING: method name must be camelCase: War3ID` 的处理口径需人拍板：另起门禁前置 change 给 `check_java_format.py` 增加 `new Type(` 形态窄豁免并同步内嵌自测，或直接拍板本次豁免口径；两者都须保持 16 项检查数、8 维与既有 15 项门禁冻结。该问题会改变 tasks 的门禁处理方式，故在 apply 到检查点时暂停等待。
- 代表性对局的具体采集方式（仅影响 `graalvm-native-image` 5.3 复测）与是否换 Liberica NIK 属可延后项，不改变本变更的规格与任务拆分。
