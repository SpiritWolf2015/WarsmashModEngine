# Proposal

## Why

总 change 派生清单第 3 项。openwar3 `src/ai/aiPlayer.ts:40-75` 的
`AiHost.execute` 让每个 AI 决策经 `RtsController.execute` 走与人类点击
相同的 ownership / cost / tech / food 门，`docs/melee-ai.md:548` 明确
不作弊、`RtsController.tick` 在 authority 侧驱动。
本项目本轮 `CMeleeAIPlayer` 只在 `JassAIEnvironment` 登记，
`CSimulation.update()` 不驱动，三档分层只读不产生命令。

## What Changes

- 新增 `CMeleeAICommandPort` 顶层类型，把即时 / 目标 / 点命令收敛到
  `CPlayerUnitOrderExecutor`（与人类点击同一门），并做己方单位判定。
- `CSimulation` 增 `meleeAIPlayers` / `meleeAICommandPorts` 与
  `addMeleeAIPlayer`，在 `update()` 的 20 Hz 固定步长内按
  `gameTurnTick` 与 `seededRandom` 驱动 `CMeleeAIPlayer.tick`。
- `WarsmashGdxMapScreen` 在 `startComputerPlayers()` 后把控制器交给
  `viewer.simulation`；同时修复派生清单第 2 项收敛 import 后的
  两处缺失类型（`GamingNetworkClientConnectionContext` /
  `ChannelServerMessageType`）。
- 按 D4 验收链归档同步主规格。

## Capabilities

### New Capabilities

- `melee-ai-command-port`: authority 侧 20 Hz 驱动与共用命令门的
  确定性契约。

### Modified Capabilities

<!-- 无。 -->

## Impact

- AI 只在 `CSimulation.update()` 内运行，随机用 `getSeededRandom()`，
  不引入独立随机流 / 墙钟 / 线程调度。
- 不改 20 Hz 回合协议、门禁 / CI / AOT 元数据 / 共享行。
