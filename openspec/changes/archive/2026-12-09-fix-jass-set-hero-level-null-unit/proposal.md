# Proposal

## Why

`fix-jass-trigger-register-unit-event-null-widget` 归档后，HotSpot 与 helper-free native 双路径冒烟都从 `CreateNeutralPassiveBuildings(war3map.j:2346)` 推进到 `CreateNeutralHostile(war3map.j:2252)`，随后被同一条 `com.etheller.interpreter.ast.debug.JassException: runThreads() encountered exception` 中断：`JassNative707_SetHeroLevel.call` 的 `whichUnit` 为 null，执行 `whichUnit.getHeroData()` 抛 `NullPointerException`。这是 `graalvm-native-image` 2.1 / 5.3 验收（音频、帧时间与 20 Hz 步进稳定性）当前的最后阻断项。WC3 JASS 的 null 句柄由 `HandleJassType.getNullValue()` 表示为 `HandleJassValue(type, null)`，`ObjectJassValueVisitor` 会返回 null；`SetHeroLevel` 是返回 nothing 的 native，正常路径 `return null;`，因此空单位只需按既有惯例提前返回、不再解引用。同包 `JassNative570_GetUnitUserData`、`595_UnitItemInSlot`、`710_GetUnitState`、`939_IssueImmediateOrder` 等已按各自返回类型做 `if (whichUnit == null) { ... }` 守卫，707 是漏掉的一处。本变更把该下游缺陷固化为可实施、可验证的独立 change，不虚构通过结论、不扩大前一变更范围。

**与前一变更的门禁差异（已只读核实）**：`allow-jass-native-underscore-type-names` 已归档并推送，`check_java_format.py` 的 `MECHANICAL_SPLIT_TYPE` 形态白名单使 `JassNative707_SetHeroLevel` 类名不再产生 `FMT_NAMING` 诊断；用 `check_java_format._check_text` 预检目标文件得 249 条诊断（243 `FMT_UNUSED_IMPORT`、6 `FMT_IMPORT_ORDER`），无任何不可收敛项。因此不需要人拍板的门禁冲突检查点，只需在同一原子步收敛该文件全量格式诊断。

## What Changes

- **最小修复方案**：在 `JassNative707_SetHeroLevel.call` 读入 `whichUnit` 后增加 `if (whichUnit == null) { return null; }`，保留非 null 路径的 `getHeroData()` 判空与 `heroData.setHeroLevel(outer.simulation, whichUnit, level, fx)` 调用顺序；不改签名、字段、类型、依赖、native 注册表与 `CAbilityHero.setHeroLevel` 语义
- 收敛该文件 249 条格式诊断（删 243 个未使用 import、修 6 条 import 分组），复用已生效的机械拆分类名豁免；**不改** `check_all.py` 自动发现、16 项检查数、8 维 GATE_DIMENSIONS、三平台 CI job 与既有 15 项门禁脚本 / CI 检查步骤
- 在 `docs/explanation/jass-runtime.md` 补一句 JASS 单位类 native 对 null 句柄的提前返回语义，保持 front matter 与四向 See also 不变
- 双路径冒烟（1.27a 资产 + 正斜杠临时 ini + `OrcX02.w3x`）复现，验证 `Exception in thread` / `JassException` 与 `whichUnit is null` 归零或如实记录下一个下游缺陷为失败分支；`desktop:runtime`（jlink）仍为默认产物，PGO 数值阈值不虚构

## Capabilities

### New Capabilities

- `jass-hero-level-native`: JASS 英雄等级类 native 对 null 单位句柄的提前返回语义、地图脚本推进、确定性 / 线程所有权与冻结门禁不被削弱的契约。

### Modified Capabilities

无。既有主规格（含 `jass-trigger-registration`、`ability-data-ui-initialization`、`java-source-format`、`java-hotswap-shape`）的 requirement 均不改动。

## Impact

- 源码：仅 `core/src/com/etheller/warsmash/parsers/jass/JassNative707_SetHeroLevel.java`（`call` 方法体 + import 收敛）；不改 `Jass2.java` 的 native 注册表、`CUnit` / `CAbilityHero` 与 `jassparser` 解释器 AST
- 门禁：改动文件进入 `check_java_format.py --base origin/main` 增量 ratchet，249 条诊断需在同一原子步处理；`check_java_hotswap_shape.py`（H1/H2/H3/H4）、`check_java_size.py`（2000/200 有效行）、`check_all.py`（16 项）保持冻结语义；类名形态豁免来自已推送的 `236f8b26`，不在本变更 diff 内
- 文档：一页中文 explanation 文档补说明；`check_doc_links.py` / `check_encoding.py` 需通过
- **模拟逻辑与锁步确定性**：null 守卫只在句柄为 null 时提前返回，不触发 `getHeroData()` / `setHeroLevel`；不改 `CSimulation` 的 20 Hz 固定步长、`simulation.getSeededRandom()`、技能 / 行为 / 战斗 / 投射物 / 寻路语义与数值；JASS 解释器仍在 `LwjglApplication` 渲染线程执行，网络线程仍经 `Gdx.app.postRunnable()` 回交
- **War3 资产版本**：不影响，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）；临时 ini 用正斜杠路径、1.27a 资产与 `[Emulator] MaxPlayers=16`
- **AOT 产物**：不新增字段 / 类型，无需同步版本化 `META-INF/native-image/...` 元数据；不改 `--no-fallback`、`nativeCompile` 接线、版本常量、三平台 CI job 与第 16 项门禁标记；解阻冒烟但不把 native 设为默认
- 依赖、许可与版权：不新增依赖，不改动任何转写文件版权头
