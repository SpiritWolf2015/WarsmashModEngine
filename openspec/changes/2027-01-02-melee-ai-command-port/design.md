# Design

## Context

见 proposal.md 的 Why 与总 change design 的矩阵 T4 对照表。

## Goals / Non-Goals

**Goals:** 电脑槽位的 Java AI 控制器被 20 Hz 驱动，所有命令经共用门。

**Non-Goals:** 本批只建驱动与门，三档具体命令由派生清单第 4 项承接。

## Decisions

### D1 驱动点

`CSimulation.update()` 末尾 `globalScope.runThreads()` 之后驱动，
使用 `gameTurnTick` 与 `seededRandom`，保证锁步确定性；
`CMeleeAICommandPort` 在 `addMeleeAIPlayer` 时构造一次。

### D2 独占文件集合

| 类别 | 文件 |
|---|---|
| 新增 | `CMeleeAICommandPort.java` |
| 修改 | `CSimulation.java`、`WarsmashGdxMapScreen.java`、`HostedGame.java`（import 修复） |

### D3 参考项目对照（矩阵 T4）

借鉴 `AiHost.execute` 的共用门与 `RtsController.tick` 的 authority 驱动，
不复制 2836 行 `AiPlayer`；本项目 `CSimulation` 每台机器各跑一份
锁步模拟，用播种随机流保证一致。

### D4 验收链

沿用里程碑 D4。

## Risks / Trade-offs

- `CSimulation` / `WarsmashGdxMapScreen` 既有格式已合规（0 诊断），
  改动限字段、方法与装配点。
