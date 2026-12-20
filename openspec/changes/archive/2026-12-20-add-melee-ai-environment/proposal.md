# Proposal

## Why

联机对战中把槽位设为 `COMPUTER_INSANE` 等电脑玩家后，大厅与对局服务器正常推进（实测 8755 个 `finishedTurn` tick），但电脑玩家没有任何 AI 决策动作。排查确认这不是报错也不是回归：`JassAIEnvironment` 全仓库无调用点、`WarsmashConstants.JASS_FILE_LIST` 只含 `Scripts\common.j` / `Blizzard.j` / `war3map.j`（不含 `common.ai`）、`StartMeleeAI` 等 AI 启动 native 未注册。AI 脚本环境从未接入游戏启动流程，属功能缺失。

## What Changes

- 让游戏启动时从 `DataSource` 加载 melee AI 脚本（`Scripts\common.ai`，含路径/基名回退），并装配 `JassAIEnvironment`（其 `main()` 已实现 `createThread("main")` 与线程排队）。
- 在 `CommonEnvironment` 侧注册 melee AI 启动所需的最小 native 集合（`StartMeleeAI` / `MeleeStartingAI` 一类），把 `AIDifficulty` 与电脑槽位映射到 AI 脚本线程；`JassAIEnvironment` 已有的 `StartThread` / `Sleep` 复用。
- 在 melee 初始化（`config()` / `main()` 之后、地图进入对战状态前）为 `COMPUTER_*` 槽位启动 AI，AI 决策只在模拟侧执行，沿用 `simulation.getSeededRandom()` 与 20 Hz 固定步进，不引入墙钟时间、未播种 RNG 或线程调度。
- 中文文档同步记录 AI 覆盖边界（哪些原生由 `DefaultNativeFunction` 兜底、哪些电脑难度可用）。

**不做**：不重做 JASS 解释器、不改网络协议与大厅消息、不改 20 Hz 锁步与渲染线程状态所有权、不改 AOT 元数据与 CI 步骤、不虚构"AI 完全等价于原版"的验收结论。

## Capabilities

### New Capabilities

- `melee-ai-environment`: 电脑玩家 AI 脚本的加载、装配、启动与确定性约束，使 `COMPUTER_*` 槽位在 melee 对局中真正执行 AI 线程。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；jass-native-registration 等既有规格不改，本能力以新增 capability 承载。 -->

## Impact

- 代码范围：`core/src/com/etheller/warsmash/parsers/jass/`（`Jass2.java`、`JassAIEnvironment.java`、`CommonEnvironment*`）、`core/src/com/etheller/warsmash/util/WarsmashConstants.java`、地图装载/melee 初始化相关类、`core/test/` 下的装配与确定性断言测试、`docs/` 中文说明。
- 依赖 / 系统：复用现有 JASS AST、Netty 锁步、DataSource 虚拟文件系统；AI 脚本来自正版 War3 资产，不改变支持版本口径（1.22–1.32.10，1.33+ 模型不支持）。
- 明确不触及：不修改 `CSimulation` 的固定步长、随机数来源与状态线程所有权；网络线程仍通过 `Gdx.app.postRunnable()` 回交；Java 源码仍符合可热更 Java 25 语法子集与 H1/H2/H3/H4。
