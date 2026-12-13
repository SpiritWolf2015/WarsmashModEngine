# Proposal

## Why

2026-12-13 在 Debian 13 VM 上用 1.27a 资产 + native 二进制加载 `LostTemple.w3x` 实测：键盘 JNI 崩溃（`java.nio.ByteBuffer.position(I)Ljava/nio/Buffer;`）已由 `82d1f265` 修复，但进入地图后只有人族主城、没有 5 个农民与金矿，3D 场景大面积黑，仍无法真正打一局。日志给出三条线索：`JassException: Exception on Line -1` → `Unable to spawn jass thread for function name: abilities_main`（`CommonEnvironment.main()` catch）、可选模型 `_.mdx` 缺失导致 `IllegalArgumentException: input == null!` / NPE 被 `MdxModel - Catching` 吞掉、以及 `loadConfig` 环境对 common.j 声明的 native 只注册子集（`Declared natives without implementation` 有界 WARN）。本变更先定位 melee 初始化链的真实中断点，再按证据修复。

## What Changes

- 排查 `CommonEnvironment.main()` 的 `abilities_main` / `main` 线程装配与 `GlobalScope.createThread` 在入口函数缺失时的行为：把它从"抛 `IllegalStateException` 被 catch、只留一条 `JassException` 日志"改成可观测、不中断后续初始化的处理。
- 排查并修复 melee 起始单位（5 农民）、预置金矿（doodad/destructable 加载）与 3D 场景渲染的初始化链：以 `LostTemple.w3x` 日志与截图为验收证据，定位中断点后做最小修复。
- 排查 `WarsmashConstants.JASS_FILE_LIST`（`Scripts\common.j`、`Scripts\Blizzard.j`、`Scripts\war3map.j`）在 1.27a MPQ 与 Linux 上的加载/路径容错，确认 `InitBlizzard` / melee 起始单位脚本确实进入 `CommonEnvironment`。
- 明确区分"观察到的现象"与"待验证假设"：诊断任务先于修复任务，未定位到根因时不擅自改 simulation 语义。
- 不改 native-image 元数据、jlink / fat jar 回退产物、16 项门禁数量、8 个评审维度、既有 CI 步骤与依赖版本；不引入新框架。

## Capabilities

### New Capabilities

- `melee-map-initialization`: melee 地图加载后起始单位、起始资源（金矿）、预置物与场景初始化的可观测行为契约，含 JASS 线程装配失败时的降级行为。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载行为契约。 -->

## Impact

- 触及 simulation / 锁步确定性：起始单位与 destructable 创建走 `CSimulation` 与 20 Hz 固定步进，任何修复必须保持确定性（不引入未播种 RNG、墙钟时间或线程调度），随机数仍用 `simulation.getSeededRandom()`，游戏状态仍只在渲染线程访问。
- 支持的 War3 资产版本：验收覆盖 1.27a（BLP/MPQ，1.22–1.28 的 `MaxPlayers=16`），并须保持 1.32.10（DDS/CASC）路径不回归；不得假设 1.33+ 模型格式或 Lua，ini 路径继续只用正斜杠。
- 代码范围（诊断后可能收敛）：`core/src/com/etheller/warsmash/parsers/jass/CommonEnvironment.java`、`jassparser/src/com/etheller/interpreter/ast/scope/GlobalScope.java`、`core/src/com/etheller/warsmash/WarsmashGdxMapScreen.java`、`core/src/com/etheller/warsmash/viewer5/handlers/w3x/War3MapViewer.java` 及其 `War3MapViewerMapLoader*`、`core/src/com/etheller/warsmash/util/WarsmashConstants.java`、菜单/配置脚本加载路径（`MenuUI`、`Jass2.loadConfig` / `loadCommon`）。
- 规范约束：可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行红线、中文注释与英文运行输出、转写文件版权头、`python tools/check_all.py`、`./gradlew build` 与双路径冒烟；新增 `.java` 文件一律一文件一主体。
