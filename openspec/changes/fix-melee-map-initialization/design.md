# Design

## Context

动机与证据见 `proposal.md` 的 Why，需求契约见 `specs/melee-map-initialization/spec.md`。当前已观察到的事实（2026-12-13 VM 实测日志 `/tmp/jni-section-smoke.log`）：

- `WarsmashGdxMapScreen.show()` 在 `loadAfterUI()` 后调用 `Jass2.loadCommon(..., WarsmashConstants.JASS_FILE_LIST)`，再 `commonEnv.main()`；`JASS_FILE_LIST` 为 `Scripts\common.j`、`Scripts\Blizzard.j`、`Scripts\war3map.j`。
- `CommonEnvironment.main()` 先 `createThread("abilities_main")` 再 `createThread("main")`；前者失败时抛 `IllegalStateException("Unable to spawn jass thread for function name: ...")`，被 catch 包装成 `JassException: Exception on Line -1` 并 `LOGGER.catching`，后者仍被排队。
- `GlobalScope.createThread` 在函数名未定义时走 `else` 分支直接抛该异常（无"函数是否存在"的预检）。
- `ConfigEnvironment.config()` 跑 `config` 线程；`loadConfig` 环境只注册 common.j 子集，其余 native 由 `DefaultNativeFunction` 返回声明类型零值，并有一条有界 WARN 差集报告（`82d1f265` 后为 WARN）。
- `War3MapViewer.loadDoodadsAndDestructibles` / `createNewDestructable` 加载预置物；日志里 `_.mdx` 等可选路径缺失时 `ModelViewer` 仍继续加载，`IOUtils.toByteArray(null)` 抛 NPE 或 `IllegalArgumentException: input == null!`，被 `MdxModel - Catching` 吞掉。
- 键盘 JNI 崩溃已由 `82d1f265`（`reachability-metadata.json` 的 `jni` 段）修复，本变更不碰 native 元数据与门禁。

根因**尚未确定**：可能是 `Blizzard.j` / `war3map.j` 未从 1.27a MPQ 正确加载（路径/大小写）、`InitBlizzard` / melee 起始单位脚本线程执行中断、预置 destructable 加载被可选模型异常带偏，或渲染侧相机/地形初始化问题。因此采用"先诊断、后最小修复"的顺序。

## Goals / Non-Goals

**Goals:**

- 用日志与截图把 melee 初始化链（脚本加载 → config/main 线程 → 起始单位/金矿 → doodad/destructable → 3D 场景）的中断点定位到具体文件与行。
- 修复已定位的中断点，使 1.27a `LostTemple.w3x` 出现 5 个农民、金矿与完整 3D 场景。
- 把"可选入口缺失"和"可选资源缺失"改为有界可观测降级，不打断后续初始化。
- 保持 20 Hz 锁步确定性与渲染线程状态所有权。

**Non-Goals:**

- 不改 native-image 元数据、Docker / 服务器产物线、16 项门禁 / 8 维度、CI 步骤或依赖版本（键盘 JNI 修复已完成）。
- 不做 LWJGL 3 后端迁移、不引入新框架、不改 FDF/UI 或 shader 逻辑。
- 不处理 1.33+ 模型格式、Lua 脚本或 CASC 前缀扩展。
- 不在根因未定位时重写 `CSimulation` 或 JASS 解释器语义。

## Decisions

### D1 诊断先于修复，且诊断本身可复现

先加"只观测"的临时验证：在 `loadCommon` / `config()` / `main()` 的线程装配点、脚本加载点、起始单位/预置物创建点记录有界英文诊断（函数名、脚本路径、对象数量），用 1.27a `LostTemple.w3x` 的日志与截图对照 `specs` 的场景断言，确认中断点后再改行为。备选：直接按"缺函数"猜一个修复。**不采纳**——当前三条线索互不隶属，猜测会引入无依据的 simulation 改动。

### D2 可选入口缺失用"存在性预检 + 有界诊断"处理

在 `CommonEnvironment.main()`（或 `GlobalScope.createThread` 的调用侧）先判断入口函数是否已声明，缺失时打一条有界英文 WARN 并继续排队 `main` 线程；不改变 `GlobalScope.createThread` 对真正错误的抛异常语义。备选：让 `createThread` 对任意缺失函数返回 null。**不采纳**——会放宽解释器契约，掩盖真实脚本错误。

### D3 起始单位与金矿按证据修，不做"补 5 个农民"的硬编码

若诊断表明是脚本未加载或线程中断，修加载/线程路径；若表明是预置 destructable 加载被可选模型异常带偏，修 `ModelViewer` / `MdxModel` 的缺失资源降级（与 `TexturePathResolver` 的有界诊断一致）；**不采纳**在 Java 里硬编码创建起始单位/金矿（破坏地图脚本驱动与确定性）。

### D4 锁步确定性与线程归属

任何新增单位/资源创建都走 `CSimulation` 与 20 Hz 固定步进，随机数用 `simulation.getSeededRandom()`，不读墙钟、不引入未播种 RNG、不跨线程写游戏状态；诊断输出只在渲染线程的加载调用链上产生，不缓存可变游戏状态。

## Risks / Trade-offs

- [诊断日志本身可能改变时序或淹没日志] → 诊断有界、英文、按路径/函数名去重，验收断言"特定诊断出现一次"而非"日志变多"。
- [1.27a MPQ 的脚本路径与大小写导致 `Blizzard.j` 未加载] → 复用既有数据源路径解析判据，不全局替换分隔符（MPQ 哈希按 `\` 建键），并在诊断里记录实际命中的脚本路径。
- [改动 `CommonEnvironment` / `GlobalScope` 等大文件触及 H1/H2/H3/H4 与 2000/200 有效行红线] → 只插入预检/诊断行，不新增方法体或嵌套类型；提交前跑 `check_java_hotswap_shape.py`、`check_java_size.py` 与 `check_java_format.py --base origin/main`。
- [3D 场景黑可能是渲染/相机问题而非初始化问题] → 诊断阶段用截图与 `glxinfo` 场景区分；若属渲染侧，按实际情况更新 artifacts 再修，不静默缩小范围。

## Migration Plan

无数据或配置迁移。实施顺序：诊断任务（1.x）→ 按证据修订 artifacts（若根因偏离假设，先更新 design/tasks）→ 最小修复（2.x）→ 双路径冒烟（HotSpot 与 native，1.27a `LostTemple.w3x`）→ `python tools/check_all.py`、`openspec validate --strict`、`./gradlew build` 与 `git diff --stat` 抽查收口，本地提交（不推送）后归档。回退策略：诊断与修复分层提交，可分别 revert。

## Architecture Principles Compliance

- **SRP**：诊断、线程装配降级、起始单位修复分别落在各自模块，不把日志与 simulation 状态混写，触及。
- **OCP**：新增诊断走既有 log4j2 与有界诊断约定，不改解释器扩展点，触及。
- **LSP**：不改 `DataSource` / `JassFunction` 接口契约，未触及。
- **DIP**：脚本加载依赖 `DataSource` 抽象，不依赖具体 MPQ 实现，触及。
- **ISP**：不新增或拆分接口，未触及。
- **LoD**：诊断点只与相邻加载/线程对象交互，不深入 `HashLookup`，触及。
- **CARP**：复用 `CSimulation`、`TexturePathResolver` 与既有加载器组合，不引入继承或新框架，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。
