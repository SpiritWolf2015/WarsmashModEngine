# Proposal

## Why

`fix-unit-type-instance-part-context` 解阻后暴露了下一个双路径共有阻断：2026-12-10 用本机 1.27a 资产 + 正斜杠临时 ini + `-loadfile OrcX02.w3x` 的 HotSpot 与 helper-free native 冒烟都在 `JassNative758_CreateUnitAtLoc.java:278`（`CreateUnitAtLocSaveLast(Scripts\Blizzard.j:2829)` → `Trig_Intro_Setup_Actions(war3map.j:7203)`）创建首个单位时，于 `CUnitData.create(CUnitData.java:248)` 抛 `NullPointerException: Cannot invoke "CUnitType.getMaxLife()" because "unitTypeInstance" is null`（HotSpot 精确栈；native 栈不精确但同链），进不了代表性对局。根因是 `CUnitData.getUnitTypeInstance(CUnitData.java:518-725)`：局部 `CUnitType unitTypeInstance = this.unitIdToUnitType.get(typeId)` 为 null 时进入构造分支，`part.run()` 只把新建的 `CUnitType` 写入 `CUnitDataGetUnitTypeInstancePart1.java:250` 的 `this.outer.unitIdToUnitType` 与 `:251` 的 `jassLegacyNameToUnitId`，局部变量未回写，`return unitTypeInstance;` 因此返回 null。这是机械拆分时的返回值遗漏，与编译方式无关；`graalvm-native-image` 的 2.1 首版 spike 与 5.3 帧时间 / 20 Hz 步进稳定性复测仍被该缺陷阻断，需另起变更解除。

## What Changes

- **原子步修复**：在 `CUnitData.getUnitTypeInstance` 构造分支的 `part.run();` 之后，把 `part` 的 public `unitTypeInstance` 字段回写到同方法的局部 `unitTypeInstance`（可与 `part.run();` 同一行以守住 200 有效行红线），使首次构造的单位类型由 `return unitTypeInstance;` 返回给 `create`
- 不改任何签名、字段、类型、依赖与 `CUnitDataGetUnitTypeInstancePart1.run()` / `CUnitData.create` 的其它逻辑，不重新计算数值、不引入默认值；改动文件当前 0 条格式诊断，落地后仍须为 0，`getUnitTypeInstance` 方法有效行保持 ≤200
- 在 `docs/explanation/simulation.md` 的单位数据段补一句构造结果回写说明，保持 front matter 与四向 See also 不变
- 用同一套 1.27a 资产、临时 ini 与地图做 HotSpot / helper-free native 双路径冒烟，检查该 NPE 栈归零、OpenGL 3.3 与 `Loaded` 仍在、AOT 元数据异常零新增，并复核冻结清单
- **不新增** capability 之外的行为、不改 20 Hz 锁步确定性、渲染线程状态所有权与 `Gdx.app.postRunnable()` 回交；不改任何 native-image 配置、版本常量、CI job 与第 16 项门禁标记

## Capabilities

### New Capabilities

- `unit-type-instance-return`: 首次构造的单位类型实例由 `getUnitTypeInstance` 返回给 `create`，地图加载推进过单位创建，且 Java 热更门禁 / 格式 ratchet / 确定性与 AOT 冻结清单不被削弱的契约。

### Modified Capabilities

无。既有主规格（含 `unit-type-instance-part-initialization` 的活动 delta、`terrain-part-initialization`、`ability-data-ui-initialization`、`native-image-*` 与 `java-hotswap-shape`）的 requirement 均不改动。

## Impact

- 源码：仅 `core/src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/data/CUnitData.java` 的一行回写；`part` 的 public 字段与 `outer.unitIdToUnitType` 缓存写入均沿用既有行为
- 门禁：`check_java_hotswap_shape.py`（H1 一文件一主体 / H1/H2/H3/H4）、`check_java_size.py`（2000/200 有效行，`getUnitTypeInstance` 现为 199）、`check_java_format.py --base origin/main`（增量 ratchet，改动文件全量诊断须保持 0）、`check_all.py`（16 项）保持冻结语义
- 文档：`docs/explanation/simulation.md` 一句说明；`check_doc_links.py` / `check_encoding.py` 需通过
- **模拟逻辑与锁步确定性**：不触及 `CSimulation`、技能 / 行为 / 战斗 / 投射物 / 寻路 / JASS 触发器的语义、数值与控制流；不改 20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权；单位类型构造与回写仍由渲染线程的地图加载路径驱动
- **War3 资产版本**：不影响，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）；临时 ini 仍用正斜杠路径、1.27a 资产与 `[Emulator] MaxPlayers=16`
- **AOT 产物**：只解阻冒烟，不改 `--no-fallback`、版本化 `META-INF/native-image/...` 元数据、三平台 CI job、既有 15 项门禁与 CI 检查步骤、16 项检查数与 8 维；`desktop:runtime`（jlink）仍为默认产物，native 提升为默认是后续编排层决策，ADR 0003 仍为 `proposed`
- 依赖、许可与版权：不新增依赖，不改动任何转写文件版权头
