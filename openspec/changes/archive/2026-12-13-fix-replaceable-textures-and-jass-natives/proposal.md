# Proposal

## Why

2026-12-12 在 Debian 13 VM 上以 1.27a 资产 + Linux native 二进制加载 `LostTemple.w3x` 实测，画面与游戏循环已正常（SVGA3D、FPS 38），但运行日志仍持续出现两类 ERROR：大量 `Attempting to load non-existant file: ReplaceableTextures\...`（含 `LordaeronSnowTree_diffuse.dds`、`_.mdx` 与 `ReplaceableTextures\.blp`），以及 `Call to native function that was declared but had no native implementation: CreateTimer / CreateGroup`。前者表明可替换纹理路径求解在 1.27a 资产上生成了不存在的 HD 风格 DDS 名称并把可选资源缺失打成洪泛错误；后者表明 `Scripts\common.j` 声明的 native 在 `Jass2` 没有注册实现，`NativeJassFunction.checkNativeExists()` 返回类型零值使相关 JASS 逻辑静默失效。二者都是跨平台源码缺陷而非 native 元数据缺口，需要分别修复并固化可观测验收口径。

## What Changes

- 修正可替换纹理 / 阴影 / 模型路径求解：按资产版本与数据源实际内容选择 BLP 或 DDS，避免对 1.27a 资产拼出 `_diffuse.dds` 等 HD 名称；把"合法可选资源缺失"从逐条 ERROR 改为可观测但不洪泛的降级处理，同时保留 1.32+ 的 DDS 路径行为。
- 补齐 JASS native 注册：在 `jassparser` 层为"声明但环境未注册"的 native（含 `ConfigEnvironment` 路径上的 `CreateTimer` / `CreateGroup`）提供 `DefaultNativeFunction` 默认实现，并让 `JassNativeManager.checkUnregisteredNatives()` 产生可观测的差集报告，避免继续逐次打 ERROR 且静默走零值回退。
- 不改动 native-image 元数据、jlink / fat jar 回退产物、16 项门禁数量、8 个评审维度与既有 CI 步骤；不引入新依赖。

## Capabilities

### New Capabilities

- `replaceable-texture-path-resolution`: 可替换纹理与阴影资源的路径求解、BLP/DDS 版本适配，以及缺失资源时的可观测降级行为。
- `jass-native-registration`: `common.j` 声明的 native 与 `Jass2` 注册实现之间的完整性约束及未注册状态的可观测报告。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载行为契约。 -->

## Impact

- 代码范围：`core/src/com/etheller/warsmash/viewer5/ModelViewer.java`、`viewer5/handlers/mdx/MdxComplexInstance.java`、`viewer5/handlers/mdx/MdxModel.java`、`viewer5/handlers/mdx/ReplaceableIds.java`、`viewer5/handlers/w3x/rendersim/RenderWidgetTypeData.java`、`viewer5/handlers/w3x/environment/Terrain.java`、`core/src/com/etheller/warsmash/parsers/jass/CommonEnvironmentInitPart2.java`、`ConfigEnvironment.java`、`jassparser/src/com/etheller/interpreter/ast/function/JassNativeManager.java`；不改 `Jass2.java` 注册序列与 `NativeJassFunction.java` 的零值回退语义。
- 触及 simulation / 锁步确定性：`CreateTimer` 一类 native 的实现接入 `CSimulation` 定时器（`CTimerNativeEvent`），**必须保持 20 Hz 锁步确定性**，不得引入未播种 RNG、墙钟时间或线程调度；贴图路径求解不触及 simulation 状态，仍只在渲染线程访问游戏状态。
- 支持的 War3 资产版本：修复必须同时覆盖 1.22–1.28 的 BLP/MPQ 路径与 1.32.10 的 DDS/CASC 路径，不得假设 1.33+ 模型格式或 Lua；ini 路径继续只用正斜杠。
- 规范约束：可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行红线、中文注释与英文运行输出、转写文件版权头、`python tools/check_all.py`、`./gradlew build` 与双路径冒烟；新增 `.java` 文件一律一文件一主体。
