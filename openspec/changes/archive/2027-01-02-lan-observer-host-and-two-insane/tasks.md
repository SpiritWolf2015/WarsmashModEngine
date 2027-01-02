# Tasks

## 1. 前置只读复核

- [x] 1.1 复核 `HostedGame.setPlayerSlotType` / `onStartGame` /
  `WarsmashServer.joinGame` / `MenuUIAnon906` / `MenuUIAnon1103` 链路。

## 2. 实现

- [x] 2.1 `observerSessions` bench 与迁移 / 广播 / 移除。
- [x] 2.2 观战者开局消息、空玩家会话直接开局。
- [x] 2.3 `-1` 观战标记本地推进与契约单测。

## 3. 集成验收

- [x] 3.1 本机门禁与本地提交（明确**未推送**）。
- [x] 3.2 VM 同步、编译、定向单测与完整验收链。

## 4. 验收记录

### 首批（2027-01-02，本机与 VM 实测）

- 本地提交 `876fe9b4` 等（明确**未推送**），VM 同步后
  `core:test --tests ObserverStartGameContractTest` `BUILD SUCCESSFUL`；
  完整验收链与覆盖率见总 change 验收记录。
- 首次全量 `test --lite` / `build` / `verify` 因收敛
  `HostedGame` import 后遗漏
  `GamingNetworkClientConnectionContext` / `ChannelServerMessageType`
  报 `server:compileJava FAILED`；补齐并按字典序重排后
  VM `core:compileJava server:compileJava` `BUILD SUCCESSFUL`。
- `LobbyEndToEndTest.observerHostStartsAnAllInsaneComputerGame`
  端到端实证：房主 `OBSERVER` → 槽 0 / 1 `COMPUTER_INSANE` →
  `gameLobbyStartGame` 观战者收到 `-1` 标记。
- 越界发现：无。

## Workflow follow-up

- 归档并同步 `openspec/specs/lan-observer-host-and-two-insane/spec.md`。
