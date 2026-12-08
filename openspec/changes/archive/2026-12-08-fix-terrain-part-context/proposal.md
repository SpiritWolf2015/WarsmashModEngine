# Proposal

## Why

`TerrainTerrainPart1` 的构造函数只接收 `(Terrain outer, int height, int width)`，却把 9 个上下文字段写成 `this.X = X` 的自赋值（右侧标识符解析为尚未初始化的字段自身，恒为 null）：`viewer`、`terrainPathing`、`w3iFile`、`w3eFile`、`LOGGER`、`webGL`、`waterInfo`、`texturesExt`、`dataSource`。因此 `run()` 在地形着色器构建处 `webGL.createShaderProgram(...)` 抛 `NullPointerException: this.webGL is null`，HotSpot 精确栈 `TerrainTerrainPart1.java:224`、helper-free native 栈不精确显示 `:97`，同链 `Terrain.<init>:290` → `War3MapViewerMapLoader.runTask8` → `MenuUI.update` → `WarsmashGdxMenuScreen.render`。双路径加载 `-loadfile` 地图都被阻断，是 `graalvm-native-image` 2.1 的「能出声 / 能加载 `.w3x`」与 5.3 代表性对局 / PGO 验收的最后阻断项，按「下游存量问题各自另起变更」口径单独修复。

## What Changes

- 在 `Terrain` 构造函数调用 `TerrainTerrainPart1` 的位置，用该拆分类的 public 字段注入构造期已有的上下文（`w3eFile`、`w3iFile`、`terrainPathing`、`viewer`、`webGL`、`dataSource`、`texturesExt`、`waterInfo`、`LOGGER`），再调用 `run()`；不改 `TerrainTerrainPart1` 构造函数签名、不改任何方法 / 字段 / 类签名，不新增类型与依赖。
- 清理 `TerrainTerrainPart1` 构造函数中的 9 处 `this.X = X` 自赋值（等价删除，字段值改由调用方注入）。
- 修复保持可热更 Java 25 语法子集与 H1/H2/H3/H4、2000/200 有效行红线；改动涉及的 Java 文件需在同一原子步收敛 `check_java_format.py` 增量诊断。
- **BREAKING**：无。仅补齐本应为非 null 的上下文，地形着色器与纹理构建流程不变。

## Capabilities

### New Capabilities

- `terrain-part-initialization`: 地形构建拆分部分的上下文注入契约，覆盖 HotSpot 与 helper-free native 双路径的地图加载不中断。

### Modified Capabilities

- 无。既有主规格不涉及地形拆分部分的上下文传递。

## Impact

- 源码：`core/src/com/etheller/warsmash/viewer5/handlers/w3x/environment/Terrain.java` 与 `TerrainTerrainPart1.java`；`docs/explanation/rendering-pipeline.md` 补一句地形拆分部分上下文注入口径。
- **不触及模拟逻辑与 20 Hz 锁步确定性**：不碰 `CSimulation`、技能、行为、战斗、投射物、寻路、JASS 触发器，不改固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与 `Gdx.app.postRunnable()` 回交；地形与着色器构建仍在 LwjglApplication 的渲染线程。
- 资产：不改 War3 资产版本范围，仍支持 1.22–1.32.10（不引入 1.33+ 模型、不引入 Lua）；ini 路径仍用正斜杠。
- 构建与门禁：不改 `desktop/build.gradle`、根 `build.gradle`、版本化 `META-INF/native-image/...`、CI、第 16 项门禁标记与自测、`openspec/config.yaml`、CODEBUDDY.md、15 项既有门禁脚本与 CI 检查步骤；无需新增 native 可达性元数据。
- 验收：修复后以本机 1.27a 资产 + 临时 ini + `OrcX02.w3x` 复现 HotSpot 与 native 双路径地图加载，检查 `this.webGL is null` NPE 计数为 0 且 OpenGL 3.3 / `Loaded` / 地形与着色器构建正向行仍在，随后回到 `graalvm-native-image` 继续 2.1 / 5.3；按既有口径 `desktop:runtime`（jlink）仍是默认产物，是否切回 native 属后续编排层决策。
