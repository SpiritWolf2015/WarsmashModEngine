# Design

## Context

见 proposal.md 的 Why 与总 change design 的矩阵 T2 / T4 对照表。
本子 change 只交付「槽位类型」这一层，不触碰 `HostedGame` 开局链
（派生清单第 2 项）。

## Goals / Non-Goals

**Goals:** 枚举、proto、状态机、配置玩家与房间 UI 都能表达
`OBSERVER`，且契约单测可复算。

**Non-Goals:** 不实现观战者 bench 与开局消息；不实现观战 HUD。

## Decisions

### D1 编号纪律

`OBSERVER` 追加在 `LobbyPlayerType` / `UserSlotSetting` 末尾，
`ordinal() == 6` 与 proto `OBSERVER = 6` 一致；
`LobbyServerHandler` / `LobbyClientHandler` 既有
`VALUES[message.getPlayerType().getNumber()]` 与
`LobbyPlayerType.forNumber(playerType.ordinal())` 无需改动。

### D2 独占文件集合

| 类别 | 文件 |
|---|---|
| 协议 | `shared/proto/lobby_common.proto`、`shared/src/net/warsmash/uberserver/LobbyPlayerType.java`、`UserSlotSetting.java` |
| core | `CPlayerJass.java`、`CBasePlayer.java`、`PlayerSlotPane.java`、`PlayerSlotPaneAnon202.java`、`menu/BattleNetUI.java` |
| 单测 | `shared/test/.../ObserverSlotTypeContractTest.java`、`core/test/.../ObserverSlotUiContractTest.java` |

### D3 参考项目对照（矩阵 T2 / T4）

见总 change design 的对照表；本批借鉴 openwar3 Observers bench 的
「离开玩家槽」语义，不复制 TS 的 `LobbySetup` 类型。

### D4 验收链

沿用里程碑 D4；纯协议 / UI 类型变化以契约单测与源码形状断言为主。

## Risks / Trade-offs

- 增量 ratchet 要求收敛 4 个既有紧凑风格文件的格式，
  本批做了结构等价改写（K&R、unused import、do-while 改 if/else 链），
  不改行为。
- `PlayerSlotPaneListenerImplementation`（非联网 team setup）本批不动，
  联网房间分发由 `BattleNetUI` 承接。
