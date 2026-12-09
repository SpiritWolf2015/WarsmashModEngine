# Proposal

## Why

`graalvm-native-image` 的 2.1 首版 spike 与 5.3 验收在当前唯一阻断项上停住：用 1.27a 资产 + 临时 ini + `-loadfile OrcX02.w3x` 时，HotSpot 与 helper-free native **双路径**都在 `AbilityDataUIAbilityDataUIPart1.run` 的 `getHotkey` 调用上抛 `NullPointerException`（`StringKey.hashCode` 因 `this.string` 为 null），地图 UI 构造失败，音频与帧时间 / 20 Hz 步进稳定性无可观察输出。根因是该拆分部分构造函数约 30 处 `this.X = X` 自赋值，令 `ABILITY_HOTKEY_NORMAL` 等字段全为 null；与 `fix-terrain-part-context` 属同一类机械拆分遗留缺陷，与本变更同批的 `AbilityBuilderFile` 元数据缺口已补齐。

## What Changes

- **原子步修复**：删除 `AbilityDataUIAbilityDataUIPart1` 构造函数中的全部自赋值，改由 `AbilityDataUI` 构造期在调用 `run()` 前用 public 字段注入 `AbilityDataUI` 中已有的 `private static final` 字段键名常量与 `allObjectData` / `alias` 运行期值
- 同一步内收敛两个 Java 文件全量格式诊断（预检 34 + 26 条），不改签名、字段、import 语义、类型、依赖与 `run()` 内的调用顺序
- 在 `docs/explanation/rendering-pipeline.md` 补一句技能数据 UI 拆分部分上下文注入说明，保持 front matter 与四向 See also 不变
- **不新增** capability 之外的行为、不改 20 Hz 锁步确定性、渲染线程状态所有权与 `Gdx.app.postRunnable()` 回交；不改任何 native-image 配置、版本常量、CI job 与第 16 项门禁标记

## Capabilities

### New Capabilities

- `ability-data-ui-initialization`: 技能数据 UI 拆分部分在 `run()` 前获得非空字段键名与运行期上下文，地图加载推进过技能 UI 构造，且 Java 热更门禁 / 格式 ratchet / 确定性与 AOT 冻结清单不被削弱的契约。

### Modified Capabilities

无。既有主规格（含 `terrain-part-initialization`、`native-image-*` 与 `java-hotswap-shape`）的 requirement 均不改动。

## Impact

- 源码：仅 `core/src/com/etheller/warsmash/viewer5/handlers/w3x/rendersim/ability/AbilityDataUI.java` 与 `AbilityDataUIAbilityDataUIPart1.java`；`run()` 内的字段读取、图标 / 提示文本 / 热键解析顺序不变
- 门禁：`check_java_hotswap_shape.py`（H1 一文件一主体 / H1/H2/H3/H4）、`check_java_size.py`（2000/200 有效行）、`check_java_format.py --base origin/main`（增量 ratchet，改动文件全量诊断须收敛为 0）、`check_all.py`（16 项）保持冻结语义
- 文档：`docs/explanation/rendering-pipeline.md` 一句说明；`check_doc_links.py` / `check_encoding.py` 需通过
- **模拟逻辑与锁步确定性**：不触及 `CSimulation`、技能 / 行为 / 战斗 / 投射物 / 寻路 / JASS 触发器的语义、数值与控制流；不改 20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权；技能数据 UI 构造仍在 `LwjglApplication` 渲染线程
- **War3 资产版本**：不影响，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）；临时 ini 仍用正斜杠路径、1.27a 资产与 `[Emulator] MaxPlayers=16`
- **AOT 产物**：只解阻冒烟，不改 `--no-fallback`、版本化 `META-INF/native-image/...` 元数据、三平台 CI job、既有 15 项门禁与 CI 检查步骤；`desktop:runtime`（jlink）仍为默认产物，native 提升为默认是后续编排层决策
- 依赖、许可与版权：不新增依赖，不改动任何转写文件版权头
