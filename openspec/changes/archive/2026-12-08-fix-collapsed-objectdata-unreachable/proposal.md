# Proposal

## Why

`CollapsedObjectData.applyChange` 是 H3 禁 switch 约束下把 `switch` 转写为 `do { ... } while (false)` + `if` 链的实现，但末尾的 `throw new IllegalStateException("unreachable")` 哨兵被错放在循环体外（`CollapsedObjectData.java:218`）：任何一次命中分派分支并 `break` 之后都会落到该行抛异常，使「成功应用一条 Object Editor 变更」这条正常路径必然中断。HotSpot 与 helper-free native 双路径用本机 1.27a 资产 + 临时 ini 加载 `OrcX02.w3x` 时，均在 `War3MapViewerMapLoader.runTask11` → `War3Map.readModifications` → `Warcraft3MapRuntimeObjectData.load` → `CollapsedObjectData.apply` → `applyChange` 同一栈链抛 `IllegalStateException: unreachable`，地图加载无法进入对局。这是 `graalvm-native-image` 2.1 首版 spike 的「能出声 / 能加载 `.w3x`」与 5.3 代表性对局 / PGO 验收的最后阻断项，按「下游存量问题各自另起变更」口径单独修复。

## What Changes

- 修正 `applyChange` 的终止控制流：命中分派分支后不再落到 unreachable 哨兵、可继续处理下一条变更；未命中分支仍由既有 `Unsupported type` 诊断报告；保留 5 个 `VAR_TYPE_*` 分支的判定顺序、取值表达式与 `setField` 调用顺序。
- 不改任何方法 / 字段 / 类签名、不新增类型与依赖；改动只发生在方法体，保持可热更 Java 25 语法子集与 H1/H2/H3/H4、2000/200 有效行红线。
- 改动即触发 `check_java_format.py` 对该文件的全量增量 ratchet（基线 26 项诊断），在**同一原子步**收敛到 0 诊断。
- **不批量整改**其它 6 处 `IllegalStateException("unreachable")` 哨兵（`CAbilityAttack.java` 与 5 个 `Mdlx*` 转写文件）；不碰 FDF/TOC、ini、War3 资产、构建文件、CI 与 AOT 元数据。
- **BREAKING**：无。仅恢复本应成功的变更应用路径，不改变对外行为契约与数据结构。

## Capabilities

### New Capabilities

- `object-data-change-application`: 地图 Object Editor 变更集应用到折叠单位数据时的分派与终止契约，覆盖 HotSpot 与 helper-free native 双路径的地图加载不中断。

### Modified Capabilities

- 无。既有主规格不涉及变更集应用的转写控制流。

## Impact

- 源码：仅 `core/src/com/etheller/warsmash/units/collapsed/CollapsedObjectData.java`；文档按需在 `docs/` 下补一句现状说明（保持 front matter 与四向 See also 不变）。
- **不触及模拟逻辑与 20 Hz 锁步确定性**：不碰 `CSimulation`、技能、行为、战斗、投射物、寻路、JASS 触发器，不改固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与 `Gdx.app.postRunnable()` 回交；变更集应用仍在 LwjglApplication 渲染线程的地图加载链上。
- **不影响支持的 War3 资产版本**：仍为 1.22–1.32.10，不引入 1.33+ 模型、不引入 Lua；ini 路径仍用正斜杠。
- 构建与门禁：不改 `desktop/build.gradle`、根 `build.gradle`、版本化 `META-INF/native-image/...`、CI、第 16 项门禁标记与自测、`openspec/config.yaml`、CODEBUDDY.md、15 项既有门禁脚本与 CI 检查步骤；无需新增 native 可达性元数据。
- 验收：修复后以本机 1.27a 资产 + 临时 ini + `OrcX02.w3x` 复现 HotSpot 与 native 双路径地图加载，检查 `IllegalStateException: unreachable` 计数为 0、OpenGL 3.3 / `Loaded` / 地形之后的正向行仍在；随后回到 `graalvm-native-image` 继续 2.1 / 5.3。按既有口径 `desktop:runtime`（jlink）仍是默认产物，是否切回 native 属后续编排层决策。
