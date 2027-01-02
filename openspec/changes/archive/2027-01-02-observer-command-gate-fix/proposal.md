# Proposal

## Why

2027-01-02 的 GUI 验收中，房主在房间把两槽设为 `OBSERVER`
后又在开局前设为 `COMPUTER_INSANE`，但客户端
`MenuUIAnon906` 只传 `null` 主机地址却仍以
`localPlayerIndex=0` 创建本地人类命令门
（`CPlayerUnitOrderExecutor` + `MenuUIGameTurnManager`），
导致房主仍以人族玩家身份操作单位。
同时 `CSimulation.update()` 无条件驱动登记的
`CMeleeAIPlayer`，AI 与人类共同控制同一玩家槽：
AI 周期门每隔若干 tick 对己方单位下 `move` /
`attack`，覆盖玩家右键移动，造成「农民只走一步就停」，
且 `CSimulation` 构造未传播 `CBasePlayer.isObserver()`。

## What Changes

- `BeginGameInformation` / `MenuUIAnon906` / `MenuUIAnon1103`
  贯通显式 `observer` 标记；观战者用空命令门
  `CPlayerUnitOrderListenerObserver`，不下任何单位命令。
- `CSimulation` 构造传播 `configPlayer.isObserver()` 到
  `CPlayerState.OBSERVER`；`update()` 的 AI 驱动加
  `CMapControl.COMPUTER` 门控，AI 绝不控制 USER 槽。
- 新增契约单测覆盖观战命令门与门控形状；
  按 D4 验收链验收并归档同步主规格。

## Capabilities

### New Capabilities

- `observer-command-gate-fix`: 观战者身份、空命令门与
  AI 仅控制 COMPUTER 槽的可复算契约。

### Modified Capabilities

<!-- 无。 -->

## Impact

- 观战者不占玩家槽、不下命令；20 Hz 锁步与
  播种随机流不变，不改大厅协议 / FDF / 门禁 / CI / AOT 元数据。
