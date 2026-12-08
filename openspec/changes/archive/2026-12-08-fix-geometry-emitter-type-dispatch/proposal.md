# Proposal

## Why

`GeometryEmitterFuncs.renderEmitter` 把 `int` 型的 `emitterType` 赋给 `final Object _sw39`，却按 Enum 模板用 `((Enum<?>) _sw39).name().equals("EMITTER_PARTICLE2")` 分派，导致 HotSpot 与 helper-free native 双路径在菜单 `render` 阶段抛 `ClassCastException: class java.lang.Integer cannot be cast to class java.lang.Enum`（HotSpot 精确栈 `GeometryEmitterFuncs.java:513`，链为 `EmitterGroup.render` → `MdxComplexInstance.renderTranslucent` → `Scene.renderTranslucent` → `WarsmashGdxMenuScreen.render:526`）。这是与已归档 `pkware-compression-mode` / `mpq-sector-compression-mask` 同类的「整数误套 Enum 模板」存量缺陷，也是 `graalvm-native-image` 2.1 首版 spike 的音频 / `.w3x` 验收与 5.3 代表性对局 / PGO 验收的最后阻断项，按「下游存量问题各自另起变更」口径单独修复。

## What Changes

- 把三个 `((Enum<?>) _sw39).name().equals("EMITTER_XXX")` 判断改为 `emitterType == EMITTER_XXX`（`EMITTER_PARTICLE2 = 0`、`EMITTER_RIBBON = 1`、`EMITTER_SPLAT = 2`），删除不再使用的 `_sw39` 声明，保留原 `else` 兜底的 UBR 发射器绑定。
- 不改 `EMITTER_*` 常量、`getGeometryEmitterType()` 契约、`bind*Buffer` / `bind*Shader` 函数、shader 源码与方法 / 字段 / 类签名，不新增类型与依赖。
- 修复保持可热更 Java 25 语法子集与 H1/H2/H3/H4、2000/200 有效行红线；因改动该文件会触发 `check_java_format.py` 增量 ratchet，需在同一原子步收敛全文件格式诊断。
- **BREAKING**：无。仅把错误的分派还原为等价的整数常量比较，四类发射器的分派语义不变。

## Capabilities

### New Capabilities

- `geometry-emitter-type-dispatch`: 几何发射器按整数类型常量分派缓冲与着色器绑定的可观察契约，覆盖 HotSpot 与 helper-free native 双路径的菜单渲染不中断。

### Modified Capabilities

- 无。既有 `mdx-particle-lighting` / `mdx-hd-fragment-shader` 约束着色器与光照，不涉及发射器类型分派。

## Impact

- 源码：仅 `core/src/com/etheller/warsmash/viewer5/handlers/mdx/GeometryEmitterFuncs.java`；`docs/explanation/rendering-pipeline.md` 补一句分派口径说明。
- **不触及模拟逻辑与 20 Hz 锁步确定性**：不碰 `CSimulation`、技能、行为、战斗、投射物、寻路、JASS 触发器，不改固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与 `Gdx.app.postRunnable()` 回交；状态变更与绑定仍发生在 LwjglApplication 的渲染线程。
- 资产：不改 War3 资产版本范围，仍支持 1.22–1.32.10（不引入 1.33+ 模型、不引入 Lua）；ini 路径仍用正斜杠。
- 构建与门禁：不改 `desktop/build.gradle`、根 `build.gradle`、版本化 `META-INF/native-image/...`、CI、第 16 项门禁标记与自测、`openspec/config.yaml`、CODEBUDDY.md、15 项既有门禁脚本与 CI 检查步骤；无需新增 native 可达性元数据。
- 验收：修复后以本机 1.27a 资产 + 临时 ini 复现 HotSpot 与 native 双路径菜单渲染，检查 `ClassCastException` 计数为 0 且 OpenGL 3.3 / `Loaded` / `Wasting memory` 等正向行仍在，随后回到 `graalvm-native-image` 继续 2.1 / 5.3；按既有口径 `desktop:runtime`（jlink）仍是默认产物，是否切回 native 属后续编排层决策。
