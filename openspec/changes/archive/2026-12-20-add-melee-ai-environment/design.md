# Design

## Context

动机与现状证据见 `proposal.md` 的 Why。关键事实：

- `JassAIEnvironment.java` 只有类定义与自身 `main()`，全仓库无调用点；`main()` 已实现 `createThread("main")` + `queueThread`，构造里已注册 typing/config/random natives 与 `StartThread` / `Sleep`。
- `WarsmashConstants.JASS_FILE_LIST` = `{ "Scripts\\common.j", "Scripts\\Blizzard.j", "Scripts\\war3map.j" }`，不含 AI 脚本；`Jass2.loadCommon` / `loadConfig` / `loadJUI` 按此列表与 `getResourceAsStream` 装载（含基名回退路径）。
- `common.j` 声明的 `StartMeleeAI` 等 melee AI 启动 native 在 `CommonEnvironment*` 中没有注册，现状由 `DefaultNativeFunction` 兜底为零值；`Declared natives without implementation` 诊断会点名这些缺口。
- 电脑槽位难度由 `AIDifficulty`（`config.CBasePlayer`）承载，大厅只把 `COMPUTER_*` 槽位映射成玩家，服务器（`WarsmashServer`）只转发回合与心跳，不执行 AI。
- 项目硬约束：20 Hz 锁步确定性、渲染线程状态所有权、可热更 Java 25 语法子集、H1/H2/H3/H4、中文注释/英文运行输出、16 项门禁与 8 维度不变。

## Goals / Non-Goals

**Goals:** 加载 AI 脚本、装配 `JassAIEnvironment`、注册最小启动 native 集、为电脑槽位启动 AI 线程，并保证决策确定性可复现。

**Non-Goals:** 重写 JASS 解释器；实现 `common.j` 里全部未实现 native；改动网络协议、大厅消息、AOT 元数据或 CI；声称 AI 行为与 War3 原版完全一致。

## Decisions

### D1 复用 `JassAIEnvironment`，不新写解释器

`JassAIEnvironment` 已具备类型注册、`registerTypingNatives` / `registerConfigNatives` / `registerRandomNatives`、`StartThread` / `Sleep` 与 `main()` 线程排队，接入成本远低于新写一套。备选「新建并行 AI 解释器」会重复 JASS 装载与作用域逻辑，已排除。

### D2 AI 脚本路径按 DataSource 解析并复用基名回退

新增独立的 AI 脚本清单常量（例如 `AI_FILE_LIST`），通过同一 `DataSource` 与 `War3Map.getResourceAsStream()` / `has()` 解析，沿用现有 `JASS_FILE_LIST` 的路径与基名回退口径；缺脚本时给英文诊断且不阻断进入对局。把 `common.ai` 塞进 `JASS_FILE_LIST` 会让 `loadCommon` 把 AI 脚本当普通 JASS 装载，语义混淆，不采用。

### D3 启动时机放在 melee 初始化之后

在 `WarsmashGdxMapScreen` / `War3MapViewer` 完成 JASS `config()` 与 `main()` 装配、且 `War3MapConfig` 的电脑槽位已知之后装配 AI 环境并启动线程；`StartMeleeAI` 一类 native 由 `CommonEnvironment` 注册并委托到该环境。理由：melee 脚本本身负责 `MeleeStartingAI` 一类调用，过早装配拿不到槽位难度。备选「在大厅建房时装配」离模拟状态太远，已排除。

### D4 确定性由模拟侧保证

AI 线程走既有 `GlobalScope.queueThread` / 20 Hz 步进路径，随机源沿用 `simulation.getSeededRandom()`；不引入 `System.currentTimeMillis()`、新 `Random` 或额外线程。网络对局中所有客户端跑同一 AI 脚本与同一 seed，服务器仍只做指令广播。

### D5 最小 native 集与如实披露缺口

只补 melee AI 启动链路直接依赖的 native；`Declared natives without implementation` 的其余条目继续由 `DefaultNativeFunction` 兜底，并在中文 docs 记录覆盖边界，不把"门禁通过"写成"AI 完整"。

## Risks / Trade-offs

- [AI 脚本依赖大量未实现 native] → 先以最小集让 `main` 线程跑起来，逐条记录诊断；按实际冒烟结果再决定后续补齐范围，不在本变更一次性实现全部 native。
- [装配时机影响 melee 初始化序列] → `config()` / `main()` 之后再装配，并保留现有 `InitializationDiagnostics` 的有界英文诊断做对照。
- [确定性回归] → 用同 seed 两次冒烟断言 AI 决策序列一致，并纳入 `check_java_hotswap_shape.py` / `check_java_size.py` 全量门禁与 `./gradlew build`。
- [资产版本差异] → 1.22–1.28 的 MPQ 与 1.32.10+ 的 CASC 路径解析共用 DataSource 抽象，不新增版本假设。

## Migration Plan

无数据迁移。按 D2 → D1/D3 → D5 → 文档顺序实施，每步单独本地提交并报告 hash 未推送；每步跑 `python tools/check_all.py`、`openspec validate --strict`、`./gradlew build`，重负载只在 Debian 13 VM 上执行。回滚：逐提交 revert AI 装配与 native 注册即可恢复现状，不影响三类产物线与锁步协议。

## Architecture Principles Compliance

- **SRP**：AI 脚本装配归 `JassAIEnvironment`，startup native 注册归 `CommonEnvironment`，槽位映射归 melee 初始化，职责不混杂。
- **OCP**：通过新增清单常量与注册项扩展，不改 `loadCommon` 的既有流程与 `JASS_FILE_LIST` 语义。
- **LSP / DIP / ISP**：AI 环境依赖 `DataSource` / `CSimulation` 抽象，不新增具体平台耦合；不改动既有接口。
- **LoD**：AI 线程通过 `GlobalScope` 排队，不进入渲染或网络线程内部状态。
- **CARP**：复用既有 JASS AST、线程与随机数设施，不复制一套解释器。
- 本变更不触及 Java 源码之外的冻结口径；原则不得覆盖 H1/H2/H3/H4、2000/200 有效行红线、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头。
