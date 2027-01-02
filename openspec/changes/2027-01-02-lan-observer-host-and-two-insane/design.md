# Design

## Context

见 proposal.md 的 Why 与总 change design 的矩阵对照表。
本子 change 承接派生清单第 1 项的 `OBSERVER` 槽位类型，
只交付服务端 bench 与开局消息链；AI 命令门与三档行为由第 3、4 项承接。

## Goals / Non-Goals

**Goals:** 房主选裁判位后两槽均可设 `COMPUTER_INSANE`，开局消息
到达观战者，观战者本地 20 Hz 推进能看到后续 AI 行为。

**Non-Goals:** 不实现观战 HUD；不改 `WarsmashServer` 回合协议。

## Decisions

### D1 bench 与开局

`observerSessions` 保存离开玩家槽的会话；`setPlayerSlotType(slot, OBSERVER)`
迁移并广播。`onStartGame` 用 `-1` 作为观战者开局标记
（`MenuUIAnon1103` 据此不连回合服务器），`sessionTokenToSlot` 为空时
直接启动 `WarsmashServer`，避免全电脑房间无人 join 的死锁。

### D2 独占文件集合

| 类别 | 文件 |
|---|---|
| 服务端 | `server/src/com/etheller/warsmash/networking/uberserver/HostedGame.java` |
| core | `core/src/com/etheller/warsmash/viewer5/handlers/w3x/ui/MenuUIAnon1103.java` |
| 单测 | `core/test/.../ObserverStartGameContractTest.java` |

### D3 参考项目对照（矩阵 T4）

借鉴 openwar3 `moveToObservers` / `observerBase` 的「bench + 玩家槽之后
的身份」形态，不复制 TS 的 `LobbySetup` 类型与观战 HUD。

### D4 验收链

沿用里程碑 D4；`HostedGame.java` 按增量 ratchet 收敛 import 分组与
unused / wildcard import。

## Risks / Trade-offs

- 观战者用 `localPlayerIndex = 0` 供 UI 皮肤与配置索引，
  身份由 `CPlayer.isObserver()` 与不连回合服务器表达；
  不声称与 1.27a 客户端观战视图逐帧一致。
