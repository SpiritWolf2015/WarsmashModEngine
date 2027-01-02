# Tasks

## 1. 前置只读复核

- [x] 1.1 复核 `LobbySlotType` / `LobbyStateImpl` /
  `LobbyGameLobbyStartGameNotice` / listener 链与 proto 基线口径。

## 2. 实现

- [x] 2.1 槽位枚举与状态机。
- [x] 2.2 proto 显式字段、基线与全链路参数贯通。
- [x] 2.3 契约单测与端到端同步。

## 3. 集成验收

- [x] 3.1 本机门禁与本地提交（明确**未推送**）。
- [x] 3.2 VM 同步、定向真红真绿、完整验收链。

## 4. 验收记录

### 首批（2027-01-02，本机与 VM 实测）

- 本地提交 `09ec38e4`..`154a8e86` 共 5 个提交（含 4 处编译 / 契约同步修复），
  提交时**未推送**；经 `git format-patch` / `git am` 同步 VM，
  VM `core:compileJava server:compileJava shared:compileJava`
  `BUILD SUCCESSFUL`。
- 前置复核：`LobbySlotType` 只有 `USER, COMPUTER`；
  `LobbyGameLobbyStartGameNotice` 三字段，观战者靠
  `your_server_player_slot = -1` 哨兵；`HostedGame` 给 bench
  发 `-1`，`MenuUIAnon1103` 判 `== -1`；
  openwar3 `src/net/protocol.ts:159-161` 用显式 observers 字段。
- 实现：`LobbySlotType` 追加末位 `OBSERVER`，
  `LobbyStateImpl.setUserSlotSetting` 允许观战槽设
  `OBSERVER` / `OPEN` 并拒绝电脑设置；proto 追加
  `bool observer = 4`，`proto_baseline.json` 同步为
  224 published fields；listener / adapter / notifier /
  writer / handler / `HostedGame` / `MenuUIAnon1103`
  全链路贯通，观战者用
  `observerBase = userSessionSlotsGameData.length` 与
  `observer=true`，玩家用 `false`，去掉 `-1` 哨兵。
  按增量 ratchet 收敛 6 个协议文件的既有格式
  （`LobbyClientHandler` 的 26 处 K&R `else`、import 分组、
  unused / wildcard import）。
- 单测：扩展 `ObserverSlotTypeContractTest`
  （`LobbySlotType` 末位、proto 字段描述符 4/BOOL、
  观战槽接受 / 拒绝设置）、`UberserverConstantsTest`、
  `LobbyPlayerSlotTest`、`ObserverStartGameContractTest`、
  `RecordingLobbyListener`、`LobbyEndToEndTest`
  （断言 `observerBase=2` 与 `isStartGameObserver()`）、
  `ServerToClientWriterTest`、`GamingNetworkServerToClientNotifierTest`、
  `RecordingClientConnectionContext`、
  `RecordingServerToClientListener`。
- 定向真红真绿：把 proto `observer = 4` 注入为 `= 5` 后
  `startGameNoticeHasAnExplicitObserverFlag` 失败
  （`6 tests completed, 1 failed`），还原后真绿；
  定向 4 个测试类 `--rerun-tasks` `BUILD SUCCESSFUL`。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 32 个变更手写 Java
  无诊断、`openspec validate <change> --strict` valid、
  `validate --all --strict` 141 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 163 passed / 0 failed；
  `warsmash.py test --lite` / `./gradlew build` 退出码 0；
  `warsmash.py verify --skip-build` 实测
  `OK: coverage gate passed`、
  `COVERAGE: changed lines TOTAL 331/428 (77.34%)`，
  未达 `minimum 80.00%`，`changed-line gate` 返回 2。
  未覆盖行沿用前几批登记：需真实 `CSimulation` / `CUnit`
  实例的 AI pass 循环体与 UI 帧逻辑；本批已用契约测试、
  端到端测试与 proto 描述符断言补足可覆盖部分，
  如实记录不虚构通过结论。
- 越界发现：无；envelope oneof 不变、
  `check_protocol.py` 四个消息表不受影响；
  共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，
  未新增 `tools/checks/check_*.py`，远端同步仍归程序员手动。

## Workflow follow-up

- 归档并同步
  `openspec/specs/lobby-observer-protocol-completion/spec.md`。
