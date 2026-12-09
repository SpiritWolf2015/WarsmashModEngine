# Proposal

## Why

`fix-jass-set-hero-level-null-unit` 归档后（707 的 null 守卫生效），HotSpot 与 helper-free native 双路径冒烟从 `CreateNeutralHostile(war3map.j:2252)` 推进到 `:2253`，随后被同一条 `com.etheller.interpreter.ast.debug.JassException: runThreads() encountered exception` 中断：`JassNative706_SelectHeroSkill.call` 的 `whichUnit` 为 null，执行 `whichUnit.getHeroData()` 抛 `NullPointerException`。HotSpot 精确 `Caused by` 落在 `JassNative706_SelectHeroSkill.java:270`，native 因隐式异常栈精简落在同源 `.call` 帧（不精确 `:268`），两份日志 `/tmp/fix_jass707_hotspot_smoke.log` 与 `/tmp/fix_jass707_native_smoke.log` 均有 706 帧 2 次、OpenGL 3.3 / `Loaded` / `About to run loading file` 仍在，且 native 侧 `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` / `unsafeAllocated` 零新增。这是 `graalvm-native-image` 5.3 验收（帧时间与 20 Hz 步进稳定性实测）当前的最后阻断项。WC3 JASS 的 null 句柄由 `HandleJassType.getNullValue()` 表示为 `HandleJassValue(type, null)`，`ObjectJassValueVisitor` 返回 null；`SelectHeroSkill` 是返回 nothing 的 native，正常路径 `return null;`，同包 `553` / `570` / `595` / `710` / `939` 已按各自返回类型守卫，706 是漏掉的一处。本变更把该下游缺陷固化为可实施、可验证的独立 change，不虚构通过结论、不扩大前一变更范围。

**与前一变更的门禁差异（已只读核实）**：`check_java_format._check_text` 预检 706 文件得 **250 条**诊断：243 `FMT_UNUSED_IMPORT`、6 `FMT_IMPORT_ORDER`、**1 条 `FMT_NAMING: method name must be camelCase: War3ID`**（第 272 行 `new War3ID(skill)` 被 `METHOD_DECL` 正则误判为方法声明）。前 249 条可由删未使用 import 与修 import 分组收敛；`MECHANICAL_SPLIT_TYPE` 形态白名单（已推送 `236f8b26`）使类名 `JassNative706_SelectHeroSkill` 不产生类型名诊断，但覆盖不了这条方法名误判。`War3ID` 只有 `public War3ID(int)` 构造器与 `fromString(String)` 静态工厂，`selectHeroSkill` 需要 `War3ID`，等价改写无法避开 `new War3ID(` 形态。因此本变更**存在需人拍板的冻结规则冲突**，按项目「冻结口径的窄例外须逐次人拍板」惯例在 tasks 中设检查点，不设 `CHECK_JAVA_FORMAT_BASE`、不跳过 hooks、不擅自改 `check_java_format.py`。

## What Changes

- **最小修复方案**：在 `JassNative706_SelectHeroSkill.call` 读入 `whichUnit` 后增加 `if (whichUnit == null) { return null; }`，保留非 null 路径的 `getHeroData()` 判空与 `heroData.selectHeroSkill(outer.simulation, whichUnit, new War3ID(skill))` 调用顺序；不改签名、字段、类型、依赖、native 注册表与 `CAbilityHero.selectHeroSkill` 语义
- 在同一原子步收敛该文件 **249 条可收敛**格式诊断（删 243 个未使用 import、修 6 条 import 分组）；如实记录第 250 条 `FMT_NAMING` 为待人拍板的冻结规则冲突检查点，不改写既有 15 项门禁脚本 / CI 检查步骤、不改 `check_all.py` 自动发现、16 项检查数、8 维 GATE_DIMENSIONS 与三平台 CI job
- 核对 `docs/explanation/jass-runtime.md` 已有的「单位类 native 按各自返回类型对 null 句柄提前返回」说明是否需补充 706 的 nothing 返回类型，保持 front matter 与四向 See also 不变
- 双路径冒烟（1.27a 资产 + 正斜杠临时 ini + `OrcX02.w3x`）复现，验证 706 帧归零或如实记录下一个下游缺陷为失败分支；`desktop:runtime`（jlink）仍为默认产物，PGO 数值阈值不虚构

## Capabilities

### New Capabilities

- `jass-hero-skill-native`: JASS 英雄技能选择类 native 对 null 单位句柄的提前返回语义、地图脚本推进、确定性 / 线程所有权与冻结门禁不被削弱的契约。

### Modified Capabilities

无。既有主规格（含 `jass-hero-level-native`、`jass-trigger-registration`、`java-source-format`、`java-hotswap-shape`）的 requirement 均不改动。

## Impact

- 源码：仅 `core/src/com/etheller/warsmash/parsers/jass/JassNative706_SelectHeroSkill.java`（`call` 方法体 + import 收敛）；不改 `Jass2.java` 的 native 注册表、`CUnit` / `CAbilityHero` / `War3ID` 与 `jassparser` 解释器 AST
- 门禁：改动文件进入 `check_java_format.py --base origin/main` 增量 ratchet，249 条可收敛诊断需在同一原子步处理；剩余 1 条 `FMT_NAMING` 误判按冻结规则冲突检查点由人拍板（可选路径：另起门禁前置 change 加 `new Type(` 形态窄豁免并同步内嵌自测，或直接拍板本次豁免口径），不擅自放宽 `PASCAL_CASE` 或 `MECHANICAL_SPLIT_TYPE`；`check_java_hotswap_shape.py`（H1/H2/H3/H4）、`check_java_size.py`（2000/200 有效行）、`check_all.py`（16 项）保持冻结语义
- 文档：一页中文 explanation 文档核对 / 补说明；`check_doc_links.py` / `check_encoding.py` 需通过
- **模拟逻辑与锁步确定性**：null 守卫只在句柄为 null 时提前返回，不触发 `getHeroData()` / `selectHeroSkill`；不改 `CSimulation` 的 20 Hz 固定步长、`simulation.getSeededRandom()`、技能 / 行为 / 战斗 / 投射物 / 寻路语义与数值；JASS 解释器仍在 `LwjglApplication` 渲染线程执行，网络线程仍经 `Gdx.app.postRunnable()` 回交
- **War3 资产版本**：不影响，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）；临时 ini 用正斜杠路径、1.27a 资产与 `[Emulator] MaxPlayers=16`
- **AOT 产物**：不新增字段 / 类型，无需同步版本化 `META-INF/native-image/...` 元数据；不改 `--no-fallback`、`nativeCompile` 接线、版本常量、三平台 CI job 与第 16 项门禁标记；解阻冒烟但不把 native 设为默认。开源工具链（GraalVM CE / Mandrel / Liberica NIK）无 PGO，验收只报实测曲线与相对结论、不设数值阈值，峰值吞吐不是硬指标，不引入 Leyden AOT Cache / Oracle GraalVM
- 依赖、许可与版权：不新增依赖，不改动任何转写文件版权头；不执行任何远端同步动作
