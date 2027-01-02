# Design

## Context

见 proposal.md 的 Why；总 change 的矩阵 T2 / T4 对照表沿用
`2027-01-02-openwar3-lan-observer-melee-ai-module/design.md`。

## Goals / Non-Goals

**Goals:** 槽位枚举与大厅协议都能显式表达观战席位，
去掉 `-1` 哨兵值；契约测试机械可复算。

**Non-Goals:** 不改 `MapListContainer` 滚动条既有 UI 限制，
不实现观战 HUD，不复制 openwar3 的 `LobbySetup` 类型。

## Decisions

### D1 编号纪律

`LobbySlotType.OBSERVER` 追加末位（`ordinal() == 2`）；
proto `observer = 4` 追加到 `LobbyGameLobbyStartGameNotice`
末位，不改 1/2/3；`proto_baseline.json` 只追加新字段条目。

### D2 独占文件集合

| 类别 | 文件 |
|---|---|
| proto / 基线 | `shared/proto/lobby_protocol.proto`、`tools/checks/proto_baseline.json` |
| shared | `LobbySlotType.java`、`LobbyStateImpl.java`、`GamingNetworkServerToClientListener.java`、`GamingNetworkServerToClientListenerAdapter.java`、`GamingNetworkServerToClientNotifier.java`、`LobbyClientHandler.java` |
| server | `GamingNetworkServerToClientWriter.java`、`HostedGame.java` |
| core | `MenuUIAnon1103.java` |
| 单测 | `ObserverSlotTypeContractTest`、`ObserverStartGameContractTest`、`RecordingLobbyListener`、`LobbyEndToEndTest`、`UberserverConstantsTest` |

### D3 参考项目对照（矩阵 T4）

借鉴 openwar3 `src/net/protocol.ts:159-161` 的显式 observers
字段形态，不复制 TS 的 `LobbySetup` 类型与 observer HUD。

### D4 验收链

沿用里程碑 D4；`check_proto.py` 与 `check_protocol.py`
在统一门禁中一并校验。

## Risks / Trade-offs

- 给 `GamingNetworkServerToClientListener.gameLobbyStartGame`
  增加参数会影响 6 处实现 / 调用点，逐个同步并由编译门禁验证。
- `observerBase` 用玩家槽数作为观战者槽号，仅用于
  `your_server_player_slot` 字段的可诊断取值，
  不再承担身份判定；身份由新布尔字段表达。
