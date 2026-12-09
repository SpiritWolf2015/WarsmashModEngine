# Proposal

## Why

`fix-ability-data-ui-hotkey-context` 解阻后，HotSpot 与 helper-free native 双路径冒烟都推进到 `CreateNeutralPassiveBuildings(war3map.j:2346)` 时被同一条 `JassException: runThreads() encountered exception` 中断：`JassNative642_TriggerRegisterUnitEvent.call` 的 `whichWidget` 为 null，调用 `whichWidget.addEvent(...)` 抛 `NullPointerException`。这是 `graalvm-native-image` 2.1 / 5.3 验收（音频、帧时间与 20 Hz 步进稳定性）当前的最后阻断项。WC3 JASS 的 null 句柄由 `HandleJassType.getNullValue()` 表示为 `HandleJassValue(type, null)`，`ObjectJassValueVisitor` 会返回 null；同包的 `JassNative862_TriggerRegisterDialogButtonEvent`、`843`、`863`、`870` 已用 `if (handle == null) { return eventType.getNullValue(); }` 处理，642 是漏掉的一处。本变更把该下游缺陷固化为可实施、可验证的独立 change。

**已确认的实施约束冲突**：目标文件属于 `check_java_format.py --base origin/main` 的增量 ratchet 范围，任何改动都会触发 250 条全文件格式诊断（242 未使用 import、6 import 分组、2 命名），其中 `FMT_NAMING: type name must be PascalCase: JassNative642_TriggerRegisterUnitEvent` 因类名含下划线，在不改类名（改类名违反可热更语法子集与 H1 一文件一主体）也不改冻结门禁脚本的前提下无法收敛；而 `check_native_image_config.py` 的 `FROZEN_CHECKS` 含 `check_java_format.py`、AOT 权威小节冻结既有 15 项门禁与 CI 检查步骤。按用户拍板，本变更**如实建提案**：design 记录冲突与可选路径，tasks 把「格式门禁冲突需人拍板」列为前置任务，不虚构通过结论、不绕过门禁。

## What Changes

- **最小修复方案（待人拍板后实施）**：在 `JassNative642_TriggerRegisterUnitEvent.call` 读入 `whichWidget` 后增加 null 守卫，返回 `eventType.getNullValue()`；不改签名、字段、类型、依赖与 `CUnit.addEvent` 语义
- 若人拍板允许，收敛该文件的 250 条格式诊断（删未使用 import、import 分组、全限定构造名），并处理类名下划线命名诊断的门禁口径；**不改** `check_all.py` 自动发现、16 项检查数、8 维 GATE_DIMENSIONS、三平台 CI job 与既有 15 项门禁脚本 / CI 检查步骤之外的配置
- 在 `docs/explanation/` 对应中文页补一句 JASS null 句柄注册语义说明，保持 front matter 与四向 See also 不变
- 双路径冒烟（1.27a 资产 + 临时 ini + `OrcX02.w3x`）复现，验证 `Exception in thread` / `JassException` 归零或如实记录下一个下游缺陷为失败分支；`desktop:runtime`（jlink）仍为默认产物，PGO 数值阈值不虚构

## Capabilities

### New Capabilities

- `jass-trigger-registration`: JASS 触发器注册类 native 对 null 句柄的返回语义、地图脚本推进、确定性 / 线程所有权与冻结门禁不被削弱的契约。

### Modified Capabilities

无。既有主规格（含 `ability-data-ui-initialization`、`terrain-part-initialization`、`java-hotswap-shape`）的 requirement 均不改动。

## Impact

- 源码：仅 `core/src/com/etheller/warsmash/parsers/jass/JassNative642_TriggerRegisterUnitEvent.java`（`call` 方法体 + 必要时的 import 收敛）；不改 `Jass2.java` 的 native 注册表、`CUnit` / `CWidget` 与 `jassparser` 解释器 AST
- 门禁：改动文件进入 `check_java_format.py` 增量 ratchet，250 条诊断需在同一原子步处理；`check_java_hotswap_shape.py`（H1/H2/H3/H4）、`check_java_size.py`（2000/200 有效行）、`check_all.py`（16 项）保持冻结语义；类名下划线诊断的处理口径须人拍板，不靠设 `CHECK_JAVA_FORMAT_BASE` 或 `--no-verify` 绕过
- 文档：一页中文 explanation 文档补说明；`check_doc_links.py` / `check_encoding.py` 需通过
- **模拟逻辑与锁步确定性**：null 守卫只在句柄为 null 时提前返回，不触发 `addEvent`；不改 `CSimulation` 的 20 Hz 固定步长、`simulation.getSeededRandom()`、技能 / 行为 / 战斗 / 投射物 / 寻路语义与数值；JASS 解释器仍在 `LwjglApplication` 渲染线程执行，网络线程仍经 `Gdx.app.postRunnable()` 回交
- **War3 资产版本**：不影响，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）；临时 ini 用正斜杠路径、1.27a 资产与 `[Emulator] MaxPlayers=16`
- **AOT 产物**：不新增字段 / 类型，无需同步版本化 `META-INF/native-image/...` 元数据；不改 `--no-fallback`、`nativeCompile` 接线、版本常量、三平台 CI job 与第 16 项门禁标记；解阻冒烟但不把 native 设为默认
- 依赖、许可与版权：不新增依赖，不改动任何转写文件版权头
