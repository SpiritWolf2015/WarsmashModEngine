# Design

## Context

见 proposal.md 的 Why。补充现状约束与只读核实结论：

- 双路径日志 `/tmp/fix_jass706_hotspot_smoke.log` 与 `/tmp/fix_jass706_native_smoke.log`：`Exception in thread "LWJGL Application" com.etheller.interpreter.ast.debug.JassException: runThreads() encountered exception`，栈链 `SetUnitTimeScalePercent(Scripts\Blizzard.j:4433)` → `Trig_Init_02_Units_Actions(war3map.j:3037)` → `GlobalScope.runOneThreadLooop(GlobalScope.java:660)` → `GlobalScope.runThreads(GlobalScope.java:587)` → `CSimulation.update(CSimulation.java:598)` → `War3MapViewer.update(War3MapViewer.java:1172)`。HotSpot 的 `Caused by` 为 `java.lang.NullPointerException: Cannot read field "instance" because "renderPeer" is null` at `JassNative728_SetUnitTimeScale.call(JassNative728_SetUnitTimeScale.java:271)`；native 因隐式异常栈精简落在同源 `.call` 帧（不精确 `:268`）。两路均有 OpenGL 3.3 / `Loaded` / `About to run loading file`，728 帧各 2 次，706 帧与 `CreateNeutralHostile` 栈链归零，native 侧 `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` / `unsafeAllocated` 零新增。
- `JassNative728_SetUnitTimeScale.call` 现为两行取值（`ObjectJassValueVisitor` 取 `CUnit`、`RealJassValueVisitor` 取 `float timeScale`）→ `final RenderUnit renderPeer = war3MapViewer.getRenderPeer(whichUnit);` → `renderPeer.instance.setAnimationSpeed(timeScale);` → `return null;`。NPE 发生在 `instance` 字段访问前，与下游动画速度设置无关。
- `War3MapViewer.getRenderPeer(final CUnit unit)`（`War3MapViewer.java:1746`）实现为 `return this.unitToRenderPeer.get(unit);`，Map.get 在单位尚无渲染对等体时返回 null；这是**渲染对等体缺失**而非 null 单位句柄，与 `HandleJassType.isNullable()` / `HandleJassValue(type, null)` 的空句柄语义不同，不能用 `Jass2.nullable` 或 `whichUnit == null` 守卫替代。
- 同包既有 `getRenderPeer` 用法（`605_BlzSetUnitFacingEx`、`565_SetDestructableAnimation`、`564_DestructableRestoreLife` 等）多数未判空，但本次双路径日志只在 728 崩溃，属后续开放项。
- `check_java_format._check_text` 预检 728 文件：249 条诊断（243 `FMT_UNUSED_IMPORT`、6 `FMT_IMPORT_ORDER`），无 `FMT_NAMING`。`MECHANICAL_SPLIT_TYPE = ^(?:JassNative\d+_[A-Z][A-Za-z0-9]*|Jass2Anon\d+)$`（已推送 `236f8b26`）覆盖类名，`allow-jass-native-constructor-call-type-name`（已推送 `717a1d29`）的 `new <Type>(` 构造表达式窄豁免已生效；`check_java_format.py` 是 `--base origin/main` 增量 ratchet，改动该文件即全量检查。与 706 变更不同，本次不存在需人拍板的冻结规则冲突，无需门禁前置 change。
- AOT 冻结清单：`--no-fallback`、`fallback = false`、版本化 `META-INF/native-image/...` 元数据、三平台 CI job、16 项检查数与 8 维、`java-hotswap-shape` 主规格与 ADR 0002 修订段。
- 基线门禁状态：`openspec validate --all --strict --no-interactive` 33 passed / 0 failed（新 change 计入后为 34），`python tools/check_all.py` 16 / 0，第 16 项门禁 161 native image items / 29 self-test cases；活动 change 有 `allow-jass-native-constructor-call-type-name`（7/7）与 `graalvm-native-image`（11/13）。

## Goals / Non-Goals

**Goals:**

- 让 `SetUnitTimeScale` 在渲染对等体缺失时按 JASS nothing 语义提前返回，解除双路径地图脚本中断，使 `graalvm-native-image` 5.3 的直接实测验收不再被该缺陷阻断。
- 在同一原子步收敛 249 条格式诊断，保持冻结门禁语义与机械拆分类名 / 构造表达式豁免口径不变，如实记录下一个下游缺陷（若暴露）。

**Non-Goals:**

- 不改 `Jass2.java` 的 native 注册表、`ObjectJassValueVisitor` / `RealJassValueVisitor`、`War3MapViewer.getRenderPeer`、`RenderUnit.instance`、`unitToRenderPeer` 映射与 `GlobalScope` 执行语义。
- 不批量修复未在本次观测栈内的 `605` / `565` / `564` 等同类 `getRenderPeer` 未判空 native；不改 20 Hz 锁步确定性、渲染线程状态所有权、`Gdx.app.postRunnable()` 回交。
- 不引入新依赖、不改 `nativeCompile` 接线 / 元数据 / CI / 第 16 项门禁标记，不把 native 产物设为默认；不处理 PGO 工具链选择（开源 CE 无 `--pgo-instrument`，验收只报实测曲线与相对结论、不设数值阈值，峰值吞吐不是硬指标，不引入 Leyden AOT Cache / Oracle GraalVM）。

## Decisions

**D1 复用 nothing 返回契约，只改一个 `call` 方法体。** 在 `getRenderPeer(whichUnit)` 取值后加 `if (renderPeer == null) { return null; }`，再保留原有 `renderPeer.instance.setAnimationSpeed(timeScale)` 与 `return null;`。依据：`SetUnitTimeScale` 返回 nothing，正常路径已 `return null;`；`unitToRenderPeer.get(unit)` 返回 null 表示渲染对等体尚未建立，此时不做动画速度设置是合理的渲染层语义；改动最小、不改签名与注册表，对非 null 路径零影响，且 `renderPeer == null` 也覆盖 `whichUnit` 为空句柄时 Map.get(null) 返回 null 的情形。备选：用 `whichUnit == null` 守卫（本缺陷是 renderPeer 缺失，单位句柄可能非 null，无法覆盖，已否决）、改 `War3MapViewer.getRenderPeer` 返回占位对象（影响所有调用方与渲染状态，已否决）、改地图脚本或资产（仓库外资产且属掩盖，已否决）、用 `Jass2.nullable`（只判参数是否为 Java null，与渲染对等体无关，已否决）。

**D2 修复范围限定为观测栈内的 728，其它同类 native 记为后续开放项。** 依据：`605` / `565` / `564` 等有相同的未判空 `getRenderPeer` 用法，但本次双路径日志只在 728 崩溃；一次批量改动会把多个 249 诊断级文件拉进格式 ratchet，风险与范围失控。备选：一次性给所有 renderPeer 类 native 加守卫（范围过大、无本次证据，已否决）。

**D3 249 条诊断在同一原子步收敛，不制造检查点。** 全部可由删未使用 import 与修 import 分组收敛，且无 `FMT_NAMING` 不可收敛项；不设 `CHECK_JAVA_FORMAT_BASE`、不跳过 hooks、不改 `check_all.py` 自动发现。依据：`check_java_format.py` 增量 ratchet 的语义是「改动到哪个文件就收敛哪个文件」；此时不存在需要人拍板的冻结规则冲突，强行制造检查点只会阻塞已授权的实施。备选：沿用 706 变更的「待人拍板」检查点（本次无冲突，属误用，已否决）、改 `check_java_format.py` 放宽规则（破坏已拍板的两次窄豁免口径，已否决）。

**D4 验收沿用双路径冒烟与冻结清单复核。** 用 1.27a 资产 + 正斜杠临时 ini + `-loadfile OrcX02.w3x` 跑 `desktop:runGame`（HotSpot）与经 `D:/soft/green/jdk/native_build.bat` 重建的 helper-free native exe，检查 OpenGL 3.3 / `Loaded` 仍在、728 同源 `.call` 帧归零、AOT 元数据异常零新增；再按 CI 顺序跑 16 项门禁、`openspec validate --all --strict --no-interactive` 与 `./gradlew build`。依据：缺陷由双路径冒烟暴露，须用同一套工具链与资产证明解除；native exe 需重建才能包含新字节码。备选：只跑 HotSpot 或只跑静态门禁（证据不足，已否决）。

**D5 AOT 冻结清单只复核不改写。** 本变更不新增字段 / 类型，无需同步可达性元数据；161 项被检项与 29 组自测、`check_all.py` 16 项自动发现、`GATE_DIMENSIONS` 8 维、三平台 CI job 与既有 15 项门禁脚本 / CI 检查步骤保持原样；`desktop:runtime`（jlink）仍为默认产物，ADR 0003 仍 `proposed`。依据：proposal 与 `graalvm-native-image` 的「源码规范与既有 CI 检查冻结」单一权威。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | 728 只负责一次单位动画速度设置，null renderPeer 分支与既有 instance 路径职责不混淆 |
| OCP | 是 | 复用既有 `return null;` 的 nothing 契约，不改注册表与解释器扩展点 |
| LSP | 否 | 不引入类型层次 |
| DIP | 否 | 不引入新抽象 |
| ISP | 否 | 不新增接口 |
| LoD | 是 | 只与取出的渲染对等体和 `RenderUnit.instance` 交互，不深入解释器内部结构 |
| CARP | 是 | 复用同包既有守卫写法与 nothing 返回值，不继承、不新增工具类 |

以上原则**不放宽、不改写** Java 热更结构门禁（H1 一文件一主体与 H1/H2/H3/H4）、源码规模门禁、Java 格式增量 ratchet、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头。Java 源码仍限于可热更 Java 25 语法子集，不使用 record / sealed / permits / import module / 紧凑源文件与预览特性；null 守卫只是方法体内的提前返回，不增删方法 / 字段 / 类型、不改类 schema。

**确定性 / UI 线程说明**：JASS 解释器在 `LwjglApplication` 渲染线程执行，null 守卫只在渲染对等体缺失时提前返回，不触发 `setAnimationSpeed`、不推进 `CSimulation` 状态、不引入墙钟时间 / 随机数 / 线程调度；20 Hz 固定步长与 `simulation.getSeededRandom()` 不变，网络线程仍经 `Gdx.app.postRunnable()` 回交。

## Risks / Trade-offs

- [格式增量 ratchet 的 249 条诊断涉及 243 个 import 删除] → 只删真正未使用的 import，保留 `CUnit`、`RenderUnit`、`War3MapViewer`、`ObjectJassValueVisitor`、`RealJassValueVisitor`、`JassFunction` 等实际引用，收敛后用 `./gradlew build` 与 `check_java_format.py --base origin/main` 双验证
- [null 守卫掩盖上游渲染对等体创建失败] → 只按渲染层语义提前返回，不改 `unitToRenderPeer` 映射；双路径冒烟观察脚本是否继续推进，若暴露下一个缺陷按失败分支另起变更
- [其它 getRenderPeer 类 native 存在同类未判空调用] → D2 限定范围并记为后续开放项，不虚构通过结论
- [native exe 未包含新字节码导致误判] → 用 `D:/soft/green/jdk/native_build.bat` 重建后冒烟，构建日志与 exe 时间戳可检索
- [native 栈帧不精确] → 以 HotSpot 的精确 `Caused by` 为根因判据，native 只核对同源 `.call` 帧，不改 `-H:-ReduceImplicitExceptionStackTraceInformation` 冻结构建参数
- [PGO 仍不可跑] → 明确记录开源 CE 无 PGO，验收只报实测曲线与相对结论、不设数值阈值，默认产物不切换

## Migration Plan

无数据、API 或存档格式迁移。上线顺序：只读基线留痕 → 门禁诊断分布与豁免生效核实 → 最小修复与必要格式收敛 + 文档同步 → 门禁 / 构建 / 冻结清单复核 → 双路径冒烟与场景对照。回滚只需还原一个 Java 文件与一页文档；本变更不执行任何远端同步动作，归档与 delta 同步按项目工作流由人确认后进行。

## Open Questions

- 代表性对局的具体采集方式（仅影响 `graalvm-native-image` 5.3 复测）与是否换 Liberica NIK 属可延后项，不改变本变更的规格与任务拆分。
