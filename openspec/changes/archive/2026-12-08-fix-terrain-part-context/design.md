# Design

## Context

见 proposal.md 的 Why。补充只读核实结论：

- `TerrainTerrainPart1` 是 H1 拆分出的独立顶层类，字段全为 public：`w3iFile`、`viewer`、`terrainPathing`、`w3eFile`、`LOGGER`、`webGL`、`waterInfo`、`texturesExt`、`dataSource`、`height`、`width`、`outer`。构造函数签名为 `(final Terrain outer, final int height, final int width)`，但 9 处 `this.X = X` 中右侧 `X` 不是参数，解析为字段自身（初始 null），是拆分转写时的漏传值；`height` / `width` / `outer` 才是正确赋值。
- `run()` 大量使用未加 `this.` 的字段引用，故上述 9 个字段在 `run()` 中恒为 null；首个崩点是着色器构建 `webGL.createShaderProgram(TerrainShadersTerrain.vert(), ...)`（`TerrainTerrainPart1.java:224`）。`Terrain` 构造函数（`:155-158`）已把这些值作为参数 / 局部变量持有（`webGL`、`w3eFile`、`terrainPathing`、`w3iFile`、`dataSource`、`viewer`、`texturesExt` 等），且 `Terrain.this.webGL` 已正确赋值，只是没有传给拆分部分。
- HotSpot 精确栈为 `TerrainTerrainPart1.java:224`；native 栈不精确显示 `:97`，链为 `Terrain.<init>:290` → `War3MapViewerMapLoader.runTask8` → `War3MapViewerMapLoader.process` → `MenuUI.update` → `WarsmashGdxMenuScreen.render:519`。两份日志的 `Loaded` / OpenGL 3.3 / TOC / 模型加载行都在，说明异常发生在地图加载的地形构建阶段，而非 FDF 帧或 AOT 元数据阶段；native 侧 `Class cannot be created` 与 `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` 计数均为 0。
- 与已归档 `fdf-popupmenu-viewport` 的「单行漏传值」同类，属拆分转写遗留；同类修复口径是等价补齐传值，不改签名或结构。
- `check_java_format.py` 是相对 `origin/main` 的增量 ratchet，改动两个 Java 文件会触发它们全量格式诊断收敛；`check_java_hotswap_shape.py` / `check_java_size.py` / `check_comment_language.py` 是全量硬门禁。
- AOT 产物线：`--no-fallback` 在 GraalVM 25 已废弃，封闭世界由 `fallback = false` + 版本化 `META-INF/native-image/...` + 冒烟 / 第 16 项门禁暴露缺失；三平台 CI job、`metadataRepository` 1.0.24 与 `graalvmNative.agent` 采集口径不变。本变更不引入新的反射 / JNI / 资源目标，因此不扩元数据、不改 16 项门禁计数 / 8 维度 / `check_all.py` 自动发现，也不动 `java-hotswap-shape` 主规格、ADR 0002 修订段与既有 15 项门禁 / CI 检查步骤。

## Goals / Non-Goals

**Goals:**

- 让地形拆分部分在 `run()` 前拿到非 null 的渲染上下文，使 HotSpot 与 native 双路径的 `-loadfile` 地图加载不再以 `this.webGL is null` 中断，且地形着色器与纹理构建逻辑不变。
- 保持可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行红线与增量格式 ratchet 全绿。
- 为 `graalvm-native-image` 的冒烟与 PGO 验收解除最后阻断，不改变其默认产物结论。

**Non-Goals:**

- 不改 `TerrainTerrainPart1` 构造函数签名、`run()` 签名、字段声明、着色器创建调用顺序与 shader 源码；不新增类型、方法、字段或依赖。
- 不批量整改其它拆分类的自赋值，不改 FDF/TOC、ini、War3 资产、构建文件与 CI；`docs/` 仅在 `docs/explanation/rendering-pipeline.md` 补一句上下文注入口径说明，按 `writing-docs.md` 保持四向 See also 与链接有效。
- 不触及 20 Hz 锁步确定性、`simulation.getSeededRandom()`、渲染线程状态所有权与 `Gdx.app.postRunnable()` 回交；不引入墙钟时间或线程调度。

## Decisions

**D1 在调用方通过 public 字段注入上下文。** `Terrain` 构造函数中把 `new TerrainTerrainPart1(this, height, width).run()` 改为先构造、再逐个给 part 的 public 字段赋构造期已有的值、最后 `run()`；同时删除 `TerrainTerrainPart1` 构造函数里的 9 处 `this.X = X` 自赋值。依据：part 字段是 public，调用方持有全部上下文，且改动只发生在方法体，不改任何签名（热更规范禁止签名变更与字段 / 方法增删）；`Terrain` 的对应字段为 private，不能从 part 侧反向读取。备选：扩展 `TerrainTerrainPart1` 构造函数参数（改签名，已否决）、给 `Terrain` 加 getter（新增方法 / 改类 schema，已否决）、把字段改成静态（改字段 schema，已否决）。

**D2 两个 Java 文件与格式收敛同一原子步。** 只用等价语句与显式赋值，不引入 switch、lambda、方法引用、嵌套 / 匿名类型、record / sealed / `import module`；改动即触发两文件全量格式诊断，先用 `check_java_format._check_text` 预检，再与代码修复同一落地收敛到 0 诊断，落地后立即跑 `python tools/check_all.py`、`./gradlew build`、`openspec validate --strict`。依据：H1/H2/H3/H4 与增量 ratchet 冻结，门禁脚本本身不得削弱。备选：只改调用点并放任门禁转红（违反统一入口，已否决）。

**D3 双路径带地图冒烟验收，不动 AOT 配置。** 用本机 1.27a 资产 + 正斜杠临时 ini + `OrcX02.w3x` 复现 HotSpot（`desktop:runGame -Pargs="-loadfile ..."`）与重建后的 native exe，检查 `this.webGL is null` / `Exception in thread` 计数为 0、OpenGL 3.3 / `Loaded` / 地形与着色器构建正向行仍在、AOT 元数据异常计数仍为 0；随后回到 `graalvm-native-image` 继续 2.1 / 5.3。依据：本变更不引入新反射 / JNI / 资源目标，版本化元数据与三平台 CI 无需改动；按制品沿用，`desktop:runtime`（jlink）仍是默认产物。备选：为地形类登记反射元数据（纯字段注入，无意义，已否决）。

**D4 渲染线程不变。** 地形与着色器构建仍在 LwjglApplication 的渲染线程（原栈 `LwjglApplication.mainLoop` → `WarsmashGdxMenuScreen.render` → `MenuUI.update`）执行；不把状态或绑定移到网络线程，不新增 `postRunnable` 回调。依据：渲染线程状态所有权是项目硬约束，且此修复只补齐构造期上下文。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | 调用方负责注入上下文，拆分部分只负责地形构建，职责不混 |
| OCP | 是 | 以既有 public 字段扩展初始化，不改签名、常量或着色器接口 |
| LSP | 否 | 不引入类型层次 |
| DIP | 否 | 不新增抽象依赖 |
| ISP | 是 | 只依赖既有的地形构建接口与 public 字段 |
| LoD | 是 | 只与构造期已持有的上下文值和 part 的既有接口交互 |
| CARP | 是 | 不继承、不新增工具类，只做等价语句改写 |

以上原则**不放宽** H1 一文件一主体、H1/H2/H3/H4、2000/200 有效行红线、Java 格式门禁、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头。

## Risks / Trade-offs

- [注入字段时某个上下文值在 `Terrain` 构造期不可见] → 实施前逐个核实局部变量 / 参数名与可见性，只注入确实存在的值；`LOGGER` 用既有静态 logger，`waterInfo` / `texturesExt` 用构造期局部变量
- [格式收敛牵动多行布局] → 只做结构等价改写，预检与落地两次校验 0 诊断，`git diff` 复核无签名 / 常量 / 调用顺序变化
- [HotSpot 与 native 行为差异] → 双路径同一 ini、同一资产集与同一地图冒烟，各自检查 NPE 与 AOT 元数据异常计数；native 栈行号不精确，以异常类型与链为准
- [误改冻结清单] → 落地后 `git diff --name-only origin/main -- <冻结文件>` 为空，第 16 项门禁仍报 161 项、16 checks / 0 issues
- [地形构建后续还有其它存量缺口] → 只修复已定位的自赋值；若冒烟暴露新的下游问题，按「下游存量问题各自另起变更」口径另起变更

## Migration Plan

无数据或 API 迁移。上线顺序：四件套与规格门 → 原子步修复 + 格式收敛 → 全量门禁 / 构建 / strict → 双路径带地图冒烟 → 回到 `graalvm-native-image` 继续验收。回滚只需还原两个 Java 文件的调用点与构造函数体；两条既有产物线与 16 项门禁不受影响；本变更不执行任何远端同步动作。
