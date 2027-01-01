# Proposal

## Why

总 change `2027-01-01-openwar3-melee-ai-module` 派生清单第 4 项是
「AI 玩家状态与 20 Hz 步进接线」。openwar3 只读取证：
`openwar3/docs/melee-ai.md:548`「Where it runs, and why it cannot
cheat」给出 authority 侧驱动、决策经与人类同一
ownership/cost/tech/food 判定门、AI 不碰 `SimWorld.random()`
（其自带 Park–Miller 流是为避免推进世界随机流）；
`openwar3/src/ai/aiPlayer.ts:246` 的 `AiPlayer` 与
`AiHost.execute(player, Command)`（`:64`）给出 natives 库 +
共用命令门形态。
本项目已有 `JassAIEnvironment`（`startComputerPlayers()` /
`startAI()` 按电脑槽位排队 JASS AI 线程、按槽位去重）、
`WarsmashGdxMapScreen` 启动点、`CSimulation.getSeededRandom()`
（`:679`）与 20 Hz `update()`（`:509`），以及派生清单前三项
的 `CMeleeAIDifficultyProfile` / `CMeleeAIRacePort` /
`CMeleeAIDecision` 只读类型。
本批新增 `CMeleeAIPlayer` 顶层类型并在
`JassAIEnvironment.startAI(...)` 接线：每个电脑槽位构造
Java AI 控制器并登记，与既有 JASS AI 线程共存、按槽位去重；
控制器按 20 Hz tick 周期门累计决策计数，
接受传入的播种随机流但不抽取（守世界随机流口径）。
不引入独立随机流/墙钟/线程调度，不改 `CSimulation.update()`
主循环与 `shared` / `server` 协议。

Milestone: 2027-01-01-openwar3-melee-ai-module（总 change，
进行中；本 change 沿用其派生契约与里程碑
2026-12-27-ability-completion-milestone 的 D1 台账口径、D4 验收链）。

## What Changes

- 新增 `CMeleeAIPlayer`（`core/src/.../simulation/ai/`）：
  组合三档档位、四族端口与决策分层，
  提供 `onTick(int gameTurnTick, Random seededRandom)` 的
  周期门决策计数与只读 getter；不抽取随机数。
- 在 `JassAIEnvironment` 内新增按槽位的
  `Map<Integer, CMeleeAIPlayer>`，在 `startAI(...)` 去重成功后
  构造并登记控制器，提供只读诊断 getter；
  JASS 线程排队与既有 native 装配不变。
- 新增 `CMeleeAIPlayerStartupContractTest`（`core/test/.../parsers/jass/`）
  覆盖电脑槽位登记、档位 / 端口 / 决策读数、去重、
  确定性序列与「不抽取播种随机流」断言。
- 同步两份中文文档，沿用 D4 验收链，完成后回写派生清单。
- 不改 `CSimulation` 方法体、不改 `abilityBehaviors` 配置、
  门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，
  不启用 `abilities_main`，不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `melee-ai-player-state`: AI 玩家状态与电脑槽位启动链的
  Java 控制器接线、确定性 tick 决策契约与派生验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化。 -->

## Impact

- 新增顶层类型并只改 `JassAIEnvironment` 既有方法体与字段；
  20 Hz 固定步长、随机数仍用 `simulation.getSeededRandom()`、
  游戏状态仍只在渲染线程访问不变，
  不引入独立随机流、墙钟时间或线程调度。
- `[取舍]` 槽位种族由资产装配，本批按 human 端口兜底；
  Java 控制器与 JASS AI 线程共存、不下命令，
  完整命令门接入与 `CSimulation.update()` 驱动登记为后续边界。
- 语义来源为 1.27a 资产与 openwar3 T4 只读取证，
  不假设 1.33+ 模型格式或 Lua。
- openwar3 为 MIT 只读参考（`AGENTS.md:144`），不复制 TS 源码、
  不引入依赖；冻结边界与远端同步口径沿用总 change。
