# Design

## Context

见 proposal.md 的 Why 与用户实测现象。

## Decisions

### D1 观战命令门

新增 `CPlayerUnitOrderListenerObserver`（一顶层类型、
所有命令方法空实现）。`MenuUIUpdatePart1` 在
`beginGameInformation.observer` 为真时使用该门，
观战者通过 `MenuUIGameTurnManager` 本地推进 20 Hz，
但不产生任何单位命令。

### D2 AI 归属门控

`CSimulation.update()` 在调用
`CMeleeAIPlayer.tick` 前检查
`getPlayer(aiPlayer.getPlayerIndex()).getController() == CMapControl.COMPUTER`，
双重保证 AI 不抢人类玩家命令。

### D3 独占文件集合

`BeginGameInformation.java`、`MenuUIAnon906.java`、
`MenuUIAnon1103.java`、`MenuUIUpdatePart1.java`、
新增 `CPlayerUnitOrderListenerObserver.java`、
`CSimulation.java` 与对应契约单测。

### D4 验收链

沿用里程碑 D4，并在 VM GUI 实测「观战者无法操作单位、
右键移动不再被覆盖」。
