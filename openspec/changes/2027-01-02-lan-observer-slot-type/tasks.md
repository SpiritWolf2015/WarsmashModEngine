# Tasks

## 1. 前置只读复核

- [x] 1.1 复核 openwar3 Observers bench / Full Observers 锚与本项目
  `LobbyPlayerType` / `UserSlotSetting` / `PlayerSlotPane` 现状，
  确认 proto enum 通过 `ordinal()` 与 `forNumber()` 双向映射。

## 2. 实现

- [x] 2.1 追加 `OBSERVER` 枚举与 proto 编号。
- [x] 2.2 NameMenu 第 6 项、显示、点击分发与联网房间分发，
  `CPlayerJass` / `CBasePlayer` 观战者标记。
- [x] 2.3 新增两个契约单测并按增量 ratchet 收敛既有文件格式。

## 3. 集成验收

- [x] 3.1 本机门禁与本地提交（明确**未推送**）。
- [x] 3.2 VM 全量同步、`test --lite` / `./gradlew build` /
  `verify --skip-build` 与定向真红真绿。

## 4. 验收记录

### 首批（2027-01-02，本机与 VM 实测）

- 本地提交 `fdc1f0f3`（派生清单第 1 项实现、总 change 四件套）、
  `350c3796`（UserSlotSetting 序数断言修正）、
  `2640116c`（BattleNetUI 多余花括号编译修复）、
  `1eae3286`（UberserverConstantsTest 枚举顺序同步），
  提交时**未推送**；经 `git format-patch` / `git am` 同步 VM。
- 前置复核：openwar3 `src/net/lobbySetup.ts:92-97` / `:450` /
  `src/net/protocol.ts:42` 的 Observers bench 与 Full Observers；
  本项目 proto 枚举经 `LobbyPlayerType.forNumber(ordinal())` 与
  `VALUES[getNumber()]` 双向映射，追加末位编号不改既有编号。
- 实现：`OBSERVER = 6` 追加到 proto 与 `LobbyPlayerType`，
  `UserSlotSetting.OBSERVER` 为第 6 项；`PlayerSlotPane` 的
  NameMenu 第 6 项、`setNameMenuTextByPlayer` 读 `isObserver()`、
  `PlayerSlotPaneAnon202` 分发 `intValue() == 5`、
  `BattleNetUI` 联网房间把该槽设为 `CMapControl.NONE` /
  `CPlayerSlotState.EMPTY` 并 `setObserver(true)`；
  `CPlayerJass` / `CBasePlayer` 增加观战者标记。
  按增量 ratchet 收敛 4 个既有紧凑风格文件的格式，
  其中 `PlayerSlotPane` 的 `do { ... } while (false)` switch 模拟块
  做结构等价改写为 `if / else if` 链。
- 单测：新增 `ObserverSlotTypeContractTest`（枚举 / proto 编号 /
  状态机接受）与 `ObserverSlotUiContractTest`（第 6 项 / 点击分发 /
  联网分发 / 配置标记）。VM 定向首次因 `UserSlotSetting.OBSERVER`
  序数期望 6 实为 5 失败；修正后 `BUILD SUCCESSFUL`。
  注入 `intValue() == 6` 后 `menuClickDispatchesTheObserverType`
  失败（`4 tests completed, 1 failed`），还原后真绿。
  `UberserverConstantsTest` 两处稳定顺序断言随枚举扩展同步。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 10 个变更手写 Java 文件无诊断、
  `openspec validate <change> --strict` valid。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 159 passed / 0 failed；
  `warsmash.py test --lite` / `./gradlew build` /
  `warsmash.py verify --skip-build` 退出码均 0，
  `COVERAGE: changed lines TOTAL 229/270 (84.81%)`、
  `OK: changed-line gate passed`。
  首次全量链因 `UberserverConstantsTest` 既有枚举顺序断言失败
  （`shared:test` 2 failed），同步断言后复跑全绿。
- 剩余边界：观战者 bench 与开局消息、房主上 bench 后两槽
  `COMPUTER_INSANE`、AI 命令门与三档行为由派生清单第 2–4 项承接；
  本批不改 20 Hz 回合协议、不改门禁 / CI / AOT 元数据 / 共享行。
- 越界发现：无。


## Workflow follow-up

- 归档本 change 并同步 `openspec/specs/lan-observer-slot-type/spec.md`。
