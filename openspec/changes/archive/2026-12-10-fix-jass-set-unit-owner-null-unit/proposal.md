# Proposal

## Why

`fix-jass-set-unit-time-scale-null-render-peer` 实施并归档后（本地提交 `51ce42eb`、`0c3f26d7`），HotSpot 与 helper-free native 双路径冒烟越过 `SetUnitTimeScalePercent(Scripts\Blizzard.j:4433)` 阶段，随后被同一条 `com.etheller.interpreter.ast.debug.JassException: runThreads() encountered exception` 中断：`JassNative731_SetUnitOwner.call` 在 `whichUnit` 为空句柄时执行 `whichUnit.setPlayerIndex(outer.simulation, whichPlayer.getId(), changeColor)` 抛 `NullPointerException`。HotSpot 精确 `Caused by` 为 `Cannot invoke "com.etheller.warsmash.viewer5.handlers.w3x.simulation.CUnit.setPlayerIndex(com.etheller.warsmash.viewer5.handlers.w3x.simulation.CSimulation, int, boolean)" because "whichUnit" is null` at `JassNative731_SetUnitOwner.java:272`，栈链 `Trig_Init_02_Units_Actions(war3map.j:3053)` → `GlobalScope` / `CSimulation.update`；native 因隐式异常栈精简落在同源 `.call` 帧（不精确 `:268`）。两份日志 `/tmp/fix_jass728_hotspot_smoke.log` 与 `/tmp/fix_jass728_native_smoke.log` 均有 731 帧 2 次、`Trig_Init_02_Units_Actions(war3map.j:3053)` 2 次、`JassException` 3 次，OpenGL 3.3 / `Loaded` / `About to run loading file` 仍在，728 帧与 `SetUnitTimeScalePercent` 栈链归零，native 侧 `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` / `unsafeAllocated` 零新增。与上一变更不同，本缺陷回到**空单位句柄**类别：`HandleJassType.isNullable()` 与 `getNullValue()` 产生 `HandleJassValue(type, null)`，`ObjectJassValueVisitor` 取出 Java null；`SetUnitOwner` 是返回 nothing 的 native，正常路径已 `return null;`，因此按既有 nothing 语义提前返回即可，与 706 / 707 的守卫形态一致。本变更把该下游缺陷固化为可实施、可验证的独立 change，不虚构通过结论、不扩大前一变更范围。

**门禁现状（已只读核实）**：`check_java_format._check_text` 预检 731 文件得 **250 条**诊断（244 `FMT_UNUSED_IMPORT`、6 `FMT_IMPORT_ORDER`），**无 `FMT_NAMING`**；`MECHANICAL_SPLIT_TYPE`（已入库）与 `new <Type>(` 构造表达式窄豁免（`allow-jass-native-constructor-call-type-name`，已入库）覆盖机械拆分类名与构造表达式，因此不存在需人拍板的冻结规则冲突，无需门禁前置 change，250 条可在同一原子步收敛。当前 `origin/main` 为 `51ce42eb`，`check_java_format.py --base origin/main` 对未变更 Java 文件输出 `SKIP`。

## What Changes

- **最小修复方案**：在 `JassNative731_SetUnitOwner.call` 三个参数取值之后、`whichUnit.setPlayerIndex(...)` 之前增加 `if (whichUnit == null) { return null; }`，保留非 null 路径的 `setPlayerIndex(outer.simulation, whichPlayer.getId(), changeColor)` 调用顺序；不改签名、字段、类型、依赖、native 注册表、`ObjectJassValueVisitor` / `BooleanJassValueVisitor`、`CommonEnvironment.outer` 与 `CUnit.setPlayerIndex` 语义
- 在同一原子步收敛该文件 250 条格式诊断（删 244 个未使用 import、修 6 条 import 分组）；不设 `CHECK_JAVA_FORMAT_BASE`、不跳过 hooks、不改既有 15 项门禁脚本 / CI 检查步骤、`check_all.py` 自动发现、16 项检查数、8 维 GATE_DIMENSIONS 与三平台 CI job
- 核对 `docs/explanation/jass-runtime.md` 已有的「单位类 native 按各自返回类型对 null 句柄提前返回」说明，必要时补一句 `SetUnitOwner` 的 nothing 提前返回语义，保持 front matter 与四向 See also 不变
- 双路径冒烟（1.27a 资产 + 正斜杠临时 ini + `OrcX02.w3x`）复现，验证 731 帧归零或如实记录下一个下游缺陷为失败分支；`desktop:runtime`（jlink）仍为默认产物，PGO 数值阈值不虚构

## Capabilities

### New Capabilities

- `jass-unit-owner-native`: JASS 单位归属类 native 在空单位句柄时的提前返回语义、地图脚本推进、确定性 / 线程所有权与冻结门禁不被削弱的契约。

### Modified Capabilities

无。既有主规格（含 `jass-hero-skill-native`、`jass-hero-level-native`、`jass-unit-render-peer`、`java-source-format`、`java-hotswap-shape`）的 requirement 均不改动。

## Impact

- 源码：仅 `core/src/com/etheller/warsmash/parsers/jass/JassNative731_SetUnitOwner.java`（`call` 方法体 + import 收敛）；不改 `Jass2.java` 的 native 注册表、`CSimulation` / `CUnit` / `CPlayer`、`jassparser` 解释器 AST
- 门禁：改动文件进入 `check_java_format.py --base origin/main` 增量 ratchet，250 条诊断需在同一原子步处理；`check_java_hotswap_shape.py`（H1/H2/H3/H4）、`check_java_size.py`（2000/200 有效行）、`check_all.py`（16 项）保持冻结语义
- 文档：一页中文 explanation 文档核对 / 补说明；`check_doc_links.py` / `check_encoding.py` 需通过
- **模拟逻辑与锁步确定性**：本变更不触及模拟逻辑与锁步确定性。null 守卫只在空单位句柄时提前返回，不触发 `setPlayerIndex`、不推进 `CSimulation` 状态；不改 20 Hz 固定步长、`simulation.getSeededRandom()`、技能 / 行为 / 战斗 / 投射物 / 寻路语义与数值；JASS 解释器仍在 `LwjglApplication` 渲染线程执行，网络线程仍经 `Gdx.app.postRunnable()` 回交
- **War3 资产版本**：不影响支持的 1.22–1.32.10 范围，仍不支持 1.33+ 模型、不支持 Lua；临时 ini 用正斜杠路径、1.27a 资产与 `[Emulator] MaxPlayers=16`
- **AOT 产物**：不新增字段 / 类型，无需同步版本化 `META-INF/native-image/...` 元数据；不改 `--no-fallback`、`nativeCompile` 接线、版本常量、三平台 CI job 与第 16 项门禁标记；解阻冒烟但不把 native 设为默认。开源工具链（GraalVM CE / Mandrel / Liberica NIK）无 PGO，验收只报实测曲线与相对结论、不设数值阈值，峰值吞吐不是硬指标，不引入 Leyden AOT Cache / Oracle GraalVM
- 依赖、许可与版权：不新增依赖，不改动任何转写文件版权头；不执行任何远端同步动作
