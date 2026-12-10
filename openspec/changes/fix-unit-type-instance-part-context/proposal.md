# Proposal

## Why

`graalvm-native-image` 的 5.3 验收与 2.1 首版 spike 在当前唯一前置阻断上停住：2026-12-10 用本机 1.27a 资产 + 正斜杠临时 ini + `-loadfile OrcX02.w3x` 做 HotSpot 与 helper-free native 双路径冒烟，两条路径都进入 `WarsmashGdxMapScreen - Loaded` 后，在 `JassNative758_CreateUnitAtLoc.java:278`（`CreateUnitAtLocSaveLast(Scripts\Blizzard.j:2829)` → `Trig_Intro_Setup_Actions(war3map.j:7203)`）经 `CSimulation.internalCreateUnit(CSimulation.java:295)`、`CUnitData.create(CUnitData.java:256)`、`CUnitDataGetUnitTypeInstancePart1.run(CUnitDataGetUnitTypeInstancePart1.java:262)` 抛 `StringKey.hashCode` 空指针（HotSpot 精确为 `StringKey.java:19` 的 `String.toLowerCase()` 因 `this.string` 为 null，native 栈不精确为 `StringKey.java:17`）。根因是 `CUnitDataGetUnitTypeInstancePart1` 构造函数 72 处 `this.X = X` 自赋值：`FOOD_MADE` 等字段键名与 `typeId`、`attacks` 等运行期上下文恒为 null，与已归档的 `fix-terrain-part-context`、`fix-ability-data-ui-hotkey-context` 是同一类机械拆分遗留缺陷。双路径进不了代表性对局，帧时间 / 20 Hz 步进稳定性与音频无可观察输出，已按失败分支留痕并保留 jlink 为默认产物；需另起变更解除该阻断后再按原口径复测。

## What Changes

- **原子步修复**：删除 `CUnitDataGetUnitTypeInstancePart1` 构造函数中的 72 处自赋值（保留 `this.outer = outer` 与 13 个真实参数赋值），改由 `CUnitData.getUnitTypeInstance` 在构造拆分部分后、`run()` 前用 public 字段逐项注入调用点作用域已有的 `private static final` 字段键名常量 / `private static final String[]` 常量与方法参数、局部变量；`unitTypeInstance` 由 `run()` 自身构建，不注入
- 同一步内收敛两个 Java 文件全量格式诊断（预检 46 + 40 = 86 条），不改构造函数签名、字段、类型、依赖、`run()` 内的字段读取与 `CUnitType` 构造顺序
- 在 `docs/explanation/simulation.md` 的单位数据段补一句上下文注入说明，保持 front matter 与四向 See also 不变
- 用同一套 1.27a 资产、临时 ini 与地图做 HotSpot / helper-free native 双路径冒烟，检查该 NPE 栈与 `Exception in thread` 归零、OpenGL 3.3 与 `Loaded` 仍在、AOT 元数据异常零新增，并复核冻结清单
- **不新增** capability 之外的行为、不改 `StringKey.hashCode` 空值防御与 `WarcraftObject` / `HashedGameObject` 字段查找语义；不改 20 Hz 锁步确定性、渲染线程状态所有权与 `Gdx.app.postRunnable()` 回交；不改任何 native-image 配置、版本常量、CI job 与第 16 项门禁标记

## Capabilities

### New Capabilities

- `unit-type-instance-part-initialization`: 单位类型实例拆分部分在 `run()` 前获得非空字段键名与运行期上下文，地图加载推进过单位类型构造，且 Java 热更门禁 / 格式 ratchet / 确定性与 AOT 冻结清单不被削弱的契约。

### Modified Capabilities

无。既有主规格（含 `terrain-part-initialization`、`ability-data-ui-initialization`、`native-image-*` 与 `java-hotswap-shape`）的 requirement 均不改动。

## Impact

- 源码：仅 `core/src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/data/CUnitDataGetUnitTypeInstancePart1.java` 与 `CUnitData.java`；注入值只来自调用点当前作用域，不重新计算、不引入默认值、不改大小写
- 门禁：`check_java_hotswap_shape.py`（H1 一文件一主体 / H1/H2/H3/H4）、`check_java_size.py`（2000/200 有效行）、`check_java_format.py --base origin/main`（增量 ratchet，改动文件全量诊断须收敛为 0）、`check_all.py`（16 项）保持冻结语义
- 文档：`docs/explanation/simulation.md` 一句说明；`check_doc_links.py` / `check_encoding.py` 需通过
- **模拟逻辑与锁步确定性**：不触及 `CSimulation`、技能 / 行为 / 战斗 / 投射物 / 寻路 / JASS 触发器的语义、数值与控制流；不改 20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权；单位类型构造仍由渲染线程的地图加载路径驱动
- **War3 资产版本**：不影响，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）；临时 ini 仍用正斜杠路径、1.27a 资产与 `[Emulator] MaxPlayers=16`
- **AOT 产物**：只解阻冒烟，不改 `--no-fallback`、版本化 `META-INF/native-image/...` 元数据、三平台 CI job、既有 15 项门禁与 CI 检查步骤、16 项检查数与 8 维；`desktop:runtime`（jlink）仍为默认产物，native 提升为默认是后续编排层决策，ADR 0003 仍为 `proposed`
- 依赖、许可与版权：不新增依赖，不改动任何转写文件版权头
