# Design

## Context

见 proposal.md 的 Why。补充只读核实结论：

- `GeometryEmitterFuncs.renderEmitter` 先取 `final int emitterType = emitterObject.getGeometryEmitterType();`，常量为 `EMITTER_PARTICLE2 = 0`、`EMITTER_RIBBON = 1`、`EMITTER_SPLAT = 2`、`EMITTER_SPN = 4`。`EMITTER_SPN` 与其它前置判断已按整数比较，唯独 `buffer.reserve(size)` 之后的分派块误用了转写代码里的 Enum 模板：`final Object _sw39 = emitterType;` 加 `((Enum<?>) _sw39).name().equals("EMITTER_PARTICLE2")` 等三个分支，`else` 兜底绑定 UBR 发射器。
- HotSpot 精确栈为 `GeometryEmitterFuncs.java:513`；native 栈不精确显示 `:485`，同链 `EmitterGroup.render` → `MdxComplexInstance.renderTranslucent` → `Scene.renderTranslucent` → `ModelViewer.updateAndRender` → `WarsmashGdxMenuScreen.render:526` → `LwjglApplication.mainLoop`。两份日志的 `ClassCastException` 均为 `Integer cannot be cast to Enum`，且 `WarsmashGdxMenuScreen - Loaded`、OpenGL 3.3、`Wasting memory` 与 TOC 加载行都在，说明异常发生在菜单 render 阶段而非帧定义或 AOT 元数据阶段。
- 同类「整数 / byte 误套 Enum 模板」存量缺陷已由 `pkware-compression-mode`、`mpq-sector-compression-mask` 等 capability 归档修复；本变更处理几何发射器分派这一处，不改其它 `((Enum<?>) _sw...)` 模板（它们确有 Enum 入参）。
- `check_java_format.py` 是相对 `origin/main` 的增量 ratchet，改动 `GeometryEmitterFuncs.java` 会触发该文件全量格式诊断收敛；`check_java_hotswap_shape.py` / `check_java_size.py` / `check_comment_language.py` 是全量硬门禁。
- AOT 产物线：`--no-fallback` 在 GraalVM 25 已废弃，封闭世界由 `fallback = false` + 版本化 `META-INF/native-image/...` + 冒烟 / 第 16 项门禁暴露缺失；三平台 CI job、`metadataRepository` 1.0.24 与 `graalvmNative.agent` 采集口径不变。本变更不引入新的反射 / JNI / 资源目标，因此不扩元数据、不改 16 项门禁计数 / 8 维度 / `check_all.py` 自动发现，也不动 `java-hotswap-shape` 主规格、ADR 0002 修订段与既有 15 项门禁 / CI 检查步骤。

## Goals / Non-Goals

**Goals:**

- 把几何发射器分派还原为等价的整数常量比较，让 HotSpot 与 native 双路径菜单 render 不再以 `Integer → Enum` 的 `ClassCastException` 中断，且四类发射器的绑定目标与顺序不变。
- 保持可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行红线与增量格式 ratchet 全绿。
- 为 `graalvm-native-image` 的冒烟与 PGO 验收解除最后阻断，不改变其默认产物结论。

**Non-Goals:**

- 不改 `EMITTER_*` 常量、`getGeometryEmitterType()`、四个 `bind*Buffer` / `bind*Shader` 对、shader 源码、`MdxShaders.java` 与任何方法 / 字段 / 类签名；不新增类型或依赖。
- 不批量整改其它文件的 Enum 模板，不改 FDF/TOC、ini、War3 资产、构建文件与 CI；`docs/` 仅在 `docs/explanation/rendering-pipeline.md` 补一句分派口径说明，按 `writing-docs.md` 保持四向 See also 与链接有效。
- 不触及 20 Hz 锁步确定性、`simulation.getSeededRandom()`、渲染线程状态所有权与 `Gdx.app.postRunnable()` 回交；不引入墙钟时间或线程调度。

## Decisions

**D1 三处判断改为整数常量比较并删除占位变量。** `if (emitterType == EMITTER_PARTICLE2)` / `else if (emitterType == EMITTER_RIBBON)` / `else if (emitterType == EMITTER_SPLAT)` 加原 `else` 兜底，删掉 `final Object _sw39 = emitterType;`。依据：常量与 `shader.setUniformf("u_emitter", emitterType)` 都是 int，前置的 `emitterType == EMITTER_PARTICLE2` 已是整数比较，原意图明确；这是结构等价改写，不改分派顺序与兜底语义。备选：把 `_sw39` 换成真 Enum 或新建枚举类型（新增类型 / 改变 schema，且 `getGeometryEmitterType()` 返回 int，已否决）、把 `emitterType` 改成 Enum（改签名与着色器 uniform，已否决）。

**D2 只改一个 Java 文件并原子收敛格式。** 分派块内使用显式 `if / else if`，不引入 switch、lambda、方法引用、嵌套 / 匿名类型、record / sealed / `import module`；改动即触发该文件全量格式诊断，先用 `check_java_format._check_text` 预检，再与代码修复同一落地收敛到 0 诊断，落地后立即跑 `python tools/check_all.py`、`./gradlew build`、`openspec validate --strict`。依据：H1/H2/H3/H4 与增量 ratchet 冻结，门禁脚本本身不得削弱。备选：只改三行并放任门禁转红（违反统一入口，已否决）。

**D3 双路径冒烟验收，不动 AOT 配置。** 用本机 1.27a 资产 + 正斜杠临时 ini 复现 HotSpot（`desktop:runGame`）与 native exe，检查 `ClassCastException` 计数为 0、OpenGL 3.3 / `Loaded` / `Wasting memory` 正向行仍在、AOT 元数据异常计数仍为 0；随后回到 `graalvm-native-image` 继续 2.1 / 5.3。依据：本变更不引入新反射 / JNI / 资源目标，版本化元数据与三平台 CI 无需改动；按制品沿用，`desktop:runtime`（jlink）仍是默认产物。备选：为分派分支登记反射元数据（纯静态整数比较，无意义，已否决）。

**D4 渲染线程不变。** 分派与 `buffer` / `shader` 绑定仍在 LwjglApplication 的渲染线程（原栈 `LwjglApplication.mainLoop` → `WarsmashGdxMenuScreen.render`）执行；不把状态或绑定移到网络线程，不新增 `postRunnable` 回调。依据：渲染线程状态所有权是项目硬约束，且此修复只替换判断表达式。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | 只负责按发射器类型选择绑定对，不承载着色器 / 光照 / 模拟逻辑 |
| OCP | 是 | 以既有整数常量扩展分派判断，不改常量、签名或着色器接口 |
| LSP | 否 | 不引入类型层次 |
| DIP | 否 | 不新增抽象依赖 |
| ISP | 是 | 只依赖既有的缓冲与着色器绑定接口 |
| LoD | 是 | 只与 `emitterType` 与既有绑定函数交互 |
| CARP | 是 | 不继承、不新增工具类，只做等价语句改写 |

以上原则**不放宽** H1 一文件一主体、H1/H2/H3/H4、2000/200 有效行红线、Java 格式门禁、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头。

## Risks / Trade-offs

- [格式收敛牵动多行布局] → 只做结构等价改写，预检与落地两次校验 0 诊断，`git diff` 复核无签名 / 常量 / 绑定顺序变化
- [HotSpot 与 native 行为差异] → 双路径同一 ini 与同一资产集冒烟，各自检查 `ClassCastException` 与 AOT 元数据异常计数；native 栈行号不精确，以异常类型与链为准
- [误改冻结清单] → 落地后 `git diff --name-only origin/main -- <冻结文件>` 为空，第 16 项门禁仍报 161 项、16 checks / 0 issues
- [同类模板在别处仍存在] → 只核实确有 Enum 入参的模板不受影响；若后续冒烟暴露新的整数误套点，按「下游存量问题各自另起变更」口径另起变更

## Migration Plan

无数据或 API 迁移。上线顺序：四件套与规格门 → 原子步修复 + 格式收敛 → 全量门禁 / 构建 / strict → 双路径冒烟 → 回到 `graalvm-native-image` 继续验收。回滚只需还原 `GeometryEmitterFuncs.java` 的分派表达式；两条既有产物线与 16 项门禁不受影响；本变更不执行任何远端同步动作。
