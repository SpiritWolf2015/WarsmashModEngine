# Design

## Context

动机见 `proposal.md` 的 Why，需求契约见 `specs/replaceable-texture-path-resolution/spec.md` 与 `specs/jass-native-registration/spec.md`。当前状态与约束：

- `ModelViewer.load()` 在 `pathSolver` 解析后先用 `dataSource.has(finalSrc)` 判断，不存在时才尝试把扩展名换成 `.dds`，仍不存在就逐条打 `Attempting to load non-existant file:` 并继续加载；**日志里的 `LordaeronSnowTree_diffuse.dds` / `_normal.dds` / `_orm.dds` 来自 `MdxComplexInstance.java:707-712`**，不是 `MdxModel`；`MdxModel` 在 `texture.reforged || reforged` 时把 `.blp` 换 `.dds` 并探测两种分隔符，`RenderWidgetTypeData.getShadowTexture()`、`Terrain`、`ParticleEmitter2Object` 也各有一处 BLP 路径拼接。
- 数据源侧 `FolderDataSource` 会把 `\` 与 `/` 都换成平台分隔符，`MpqDataSource` 用 `HashLookup(filepath)` 按 MPQ 哈希查表，`CompoundDataSource` 依次委托；`CascDataSource` 统一小写并转成 `\` 再查 `filealiases.json`。分隔符/大小写处理分散，路径解析缺少单一收敛点。
- **JASS 真实缺口**：`CreateTimer` 已在 `CommonEnvironmentInitPart1.java:539` 注册（实现是机械拆分错配名的 `JassNative961_GetUnitName`，其 `call()` 返回 timerType 的 `CTimerJass`）；`CreateGroup` 的实现 `Jass2Anon703` 已存在，但 `CommonEnvironmentInitPart2.java` 的注册行被 `//` 注释掉；`Jass2.java` 不是这些 native 的注册入口。`Jass2.loadConfig(..., WarsmashConstants.JASS_FILE_LIST)` 会解析 common.j / Blizzard.j / war3map.j，而 `ConfigEnvironment` 只注册 config 子集，于是配置脚本调用 `CreateTimer` / `CreateGroup` 时 `NativeJassFunction.checkNativeExists()` 打 `Call to native function that was declared but had no native implementation:` 并返回零值；`JassNativeManager.checkUnregisteredNatives()` 为空 TODO，三处调用点（Jass2.java:311/377/405）拿不到报告。
- 约束：可热更 Java 25 语法子集与 H1/H2/H3/H4、2000/200 有效行红线为硬门禁；任何触及 JASS / `CSimulation` 的改动必须保持 20 Hz 锁步确定性，游戏状态只在渲染线程访问；支持 1.22–1.32.10 资产（1.27a 为 BLP/MPQ，1.32.10 为 DDS/CASC），不得引入 1.33+ 或 Lua；native 产物线（`--no-fallback`、版本化 reachability 元数据、三平台 CI、冻结的 JVM 热更源码规则与 16 项门禁 / 8 维度）不改；注释用中文、运行输出用英文、转写文件保留前 30 行版权头。

## Goals / Non-Goals

**Goals:**

- 让 1.27a 与 1.32.10 两条资产线的可替换纹理 / 阴影 / 模型路径都解析到数据源中真实存在的资源，缺失的可选资源只产生有界诊断。
- 让 `common.j` 声明的 native 都有注册实现，未注册状态有可观测的英文报告，且不再静默走零值回退。
- 给出可用日志断言复现的验收口径（HotSpot 与 native 双路径）。

**Non-Goals:**

- 不修改 native-image 元数据、Docker / 服务器产物线、门禁脚本、CI 步骤或依赖版本。
- 不做渲染后端迁移（LWJGL 3）、不引入新框架/依赖、不改 FDF/UI 或 shader 逻辑。
- 不改 `logging` 现有 capability 的需求，不改 `NativeJassFunction` 的零值回退语义本身。
- 不处理 1.33+ 模型格式、Lua 脚本或 CASC 前缀扩展。

## Decisions

### D1 在数据源查找边界收敛路径解析，而不是逐处硬编码 HD 后缀

把"分隔符归一 + 大小写 + 扩展名候选（BLP 优先，DDS 仅当数据源确认存在）"收敛到一处路径解析辅助逻辑，供 `ModelViewer.load`、`MdxComplexInstance`（HD 派生名）、`MdxModel`、`RenderWidgetTypeData.getShadowTexture`、`Terrain` 与 `ParticleEmitter2Object` 复用；`ReplaceableIds` 仍只提供基名，HD 派生名改为"数据源里存在才请求"，1.27a 上不再产生 `_diffuse` / `_normal` / `_orm` 的加载尝试。这样 1.27a 的 BLP 与 1.32.10 的 DDS 都在同一判据下成立。

- 备选：全局把 `\` 替换成 `/`。**不采纳**——MPQ 的 `HashLookup` 与 CASC 的 `filealiases.json` 都按 `\` 形式建键，全局替换会破坏 1.27a 查找。
- 备选：只把日志级别从 ERROR 降为 DEBUG 掩盖现象。**不采纳**——缺失仍在，且丢失可观测性，与两条 spec 的验收场景冲突。

### D2 缺失可选资源用有界去重诊断

`ModelViewer.load` 的"不存在"分支改为：先做 DDS 候选探测，仍缺失时按路径去重记录一次有界英文诊断（同一会话同一路径不再重复），然后继续走既有的资源构造与加载流程，不抛异常、不改变必需资源的失败行为。诊断文本保持英文，注释用中文。

- 备选：完全静默。**不采纳**——日志是本次验收的唯一可复现证据，且需要能发现真正拼错的路径。
- 备选：改 log4j2 配置屏蔽整类日志。**不采纳**——会改到 `logging` capability 与冻结的门禁口径。

### D3 补齐 JASS native 注册并让缺口可观测

`CreateTimer`（`CommonEnvironmentInitPart1.java:539`）与 `CreateGroup`（`CommonEnvironmentInitPart2.java:279`）在 `CommonEnvironment` 里**都已注册**；报错来自 `Jass2.loadConfig(..., JASS_FILE_LIST)` 的 `ConfigEnvironment`（以及同类轻量环境）：它解析 common.j / Blizzard.j / war3map.j 声明了全部 native，却只注册 config 子集。这些大文件各有 200+ 存量 `check_java_format.py` 违规，改动会触发无法收敛的全量 ratchet，因此修复下沉到 `jassparser` 模块：新增 `DefaultNativeFunction`（返回声明类型零值），`JassNativeManager.registerNativeCode()` 在 `nativeCode == null` 时把名字记入未实现集合并改用默认实现，`checkUnregisteredNatives()` 按名称排序打印有界英文诊断（不改变现有调用点 311 / 377 / 405 的时机）。这样不再出现 `Call to native function that was declared but had no native implementation:` 的逐次 ERROR，缺口仍由一次有界报告可见；`CommonEnvironment` 的完整 timer/group 语义、`CSimulation` 的 handle id 分配与 20 Hz 步进都不变，不引入墙钟或未播种 RNG。

- 备选：在 `NativeJassFunction` 里把零值回退改为抛异常。**不采纳**——改变既有地图脚本行为与兼容性，且会放大到所有未注册 native。
- 备选：用反射 / ServiceLoader 自动发现 native 实现。**不采纳**——封闭世界 native image 需要额外元数据，且与"不改 native 元数据"及冻结门禁冲突。
- 备选：只实现 `checkUnregisteredNatives()` 报告、不补实现。**不采纳**——`CreateTimer` / `CreateGroup` 仍会让配置脚本静默失效，不满足 spec 的首条需求。
- 备选：在 `ConfigEnvironment` / `Jass2` 里逐环境补注册。**不采纳**——这些文件有 200+ 存量格式违规，改动会触发全量 ratchet 收敛，且是逐环境打补丁而非收敛缺口。
- 备选：为 `CreateTimer` / `CreateGroup` 各新建一个 `JassNative<数字>_<PascalCase>` 文件并在 `Jass2` 注册。**不采纳**——实现已存在且注册入口不在这里，会重复造轮子且治不了轻量环境的缺口。

### D4 锁步确定性与线程归属

`CreateTimer` 一类 native 只通过 `CSimulation` 的 20 Hz 固定步进与 `getSeededRandom()` 推进，不读墙钟、不引入未播种 RNG、不跨线程写游戏状态；贴图路径解析只在渲染线程的 `load` 调用链上执行，数据源查找不缓存可变游戏状态。

## Risks / Trade-offs

- [收敛路径解析可能改变 1.32.10 DDS/CASC 的命中顺序] → 候选顺序固定为"原路径 → 数据源确认存在的 DDS"，并用 1.27a 与 1.32.10 两套资产各跑一次加载冒烟，断言日志与画面。
- [有界去重诊断可能掩盖真实缺失] → 诊断仍保留英文文本与路径集合，验收断言"特定路径的 ERROR 消失"而非"所有 ERROR 消失"；必需资源失败行为不变。
- [改动 `CommonEnvironmentInitPart2` / `ConfigEnvironment` 触及 H1/H2/H3/H4 与 2000/200 有效行红线] → 只取消注释/插入注册行，不新增方法体或嵌套类型；提交前跑 `check_java_hotswap_shape.py` / `check_java_size.py` 与 `check_java_format.py --base origin/main`。
- [`ConfigEnvironment` 的轻量实现可能偏离 `CommonEnvironment` 的完整语义] → 只覆盖配置脚本实际调用的两个 native，返回合法 handle 值；完整 timer/group 语义仍由 `CommonEnvironment` 负责，冒烟断言两条路径日志一致。
- [注册顺序影响 `checkUnregisteredNatives()` 的差集结果] → 检查点仍在既有三处调用之后执行，报告按名称排序输出，保证可复现。

## Migration Plan

无数据或配置迁移。实施顺序：先收敛路径解析与有界诊断并跑 `./gradlew build` + 1.27a 加载冒烟；再补 JASS native 注册与报告并跑同一套双路径冒烟（HotSpot `desktop:runGame` 与 `nativeCompile` 产物）；最后以 `python tools/check_all.py`、`openspec validate --strict` 与 `git diff --stat` 抽查收口，按项目流程本地提交（不推送）再归档 change。回退策略：两组修改彼此独立，可分别 revert 对应的本地提交；native 产物线本身不受影响。

## Architecture Principles Compliance

- **SRP**：路径解析收敛到一处辅助逻辑、每个 native 一个顶层类型文件，触及；避免把 HD 后缀拼接与数据源查找混在每个调用点。
- **OCP**：新增 native 通过既有 `createNative` 序列扩展，不修改解释器执行语义，触及但保持对扩展开放、对修改封闭。
- **LSP**：不新增继承层次、不改 `DataSource` / `NativeJassFunction` 接口契约，未触及。
- **DIP**：路径解析依赖 `DataSource.has` / `getResourceAsStream` 抽象，不依赖具体 MPQ/CASC 实现，触及且方向正确。
- **ISP**：不新增或拆分接口，未触及。
- **LoD**：调用方只与路径解析辅助逻辑和 `dataSource` 交互，不深入 `HashLookup` 细节，触及。
- **CARP**：复用 `CTimerNativeEvent`、unit group 与 `ReplaceableIds` 等既有组合，不引入继承或新框架，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。
