# Proposal

## Why

总 change `2027-01-02-openwar3-lan-observer-melee-ai-module` 派生清单第 1 项。
openwar3 `src/net/lobbySetup.ts:92-97` 的 `ObserverSlot` / Observers bench
与 `src/net/protocol.ts:42` 的 Full Observers 已实现裁判 / 观战位；
本项目 `LobbyPlayerType` / `UserSlotSetting` / `PlayerSlotPane` 的
NameMenu 均无此类型，房主无法离开玩家槽。

## What Changes

- `shared/proto/lobby_common.proto` 与两侧 Java 枚举追加 `OBSERVER`
  （编号 6，不改动既有编号）。
- `PlayerSlotPane` 的 NameMenu 加第 6 项、显示逻辑读 `isObserver()`；
  `PlayerSlotPaneAnon202` 分发第 6 项；`BattleNetUI` 的
  联网房间分发把该槽标为观战者并腾出玩家槽。
- `CPlayerJass` / `CBasePlayer` 增加 `observer` 标记与访问器。
- 新增 `ObserverSlotTypeContractTest` 与 `ObserverSlotUiContractTest`
  钉住枚举编号、proto 编号、状态机接受、UI 第 6 项与分发形状。
- 按里程碑 D4 验收链验收并归档同步主规格。

## Capabilities

### New Capabilities

- `lan-observer-slot-type`: 裁判 / 观战槽位类型在协议、状态机、
  配置玩家与房间 UI 中的可复算契约。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化。 -->

## Impact

- 不占玩家槽、不下命令；`CPlayer.isObserver()` 与 `IsPlayerObserver`
  native 已有，观战者开局身份由派生清单第 2 项承接。
- 不改 20 Hz 回合协议、不改门禁 / CI / AOT 元数据 / 依赖版本线 /
  共享行；远端同步仍归程序员手动。
