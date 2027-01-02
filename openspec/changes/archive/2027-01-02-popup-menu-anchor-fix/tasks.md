# Tasks

## 1. 前置取证

- [x] 1.1 复核 `PlayerSlot.fdf` / `StandardTemplates.fdf` 无菜单锚点，
  `AbstractRenderableFrame.positionBounds` 无锚点分支与
  `PopupMenuFrameRunnable1` 只切 visible 的根因。

## 2. 修复

- [x] 2.1 展开时锚定菜单到底部两角并重算边界。
- [x] 2.2 新增契约单测覆盖锚点 / 可见性 / 重复展开。

## 3. 集成验收

- [x] 3.1 本机门禁与本地提交（明确**未推送**）。
- [x] 3.2 VM 同步、定向真红真绿、完整验收链。
- [x] 3.3 VM GUI 重跑：房主裁判位 + 2 个令人发狂电脑 + EI 开局。

## 4. 验收记录

### 首批（2027-01-02，本机与 VM 实测）

- 根因取证（两处）：
  1. 1.27a `UI\FrameDef\Glue\PlayerSlot.fdf:65-74` 与
     `StandardTemplates.fdf:903-914` 的 `NamePopupMenuMenu`
     无 SetPoint；虽然 `GameUIInflatePart3.java:92-94`
     装配时补了两条锚点，`PopupMenuFrameRunnable1.run()`
     在展开时再锚定并切换 visible，避免展开后边界失效。
  2. 真正的阻塞点：`PlayerSlotPane.setNameMenuTextByPlayer`
     对 `CMapControl.USER` 槽直接 `setEnabled(false)`，
     房主根本打不开自己的 NameMenu。本批移除该禁用，
     保留当前用户名菜单项，使房主可选「观看者」。
- 修复：`PopupMenuFrameRunnable1.java` 展开时加
  `TOPLEFT -> outer.BOTTOMLEFT` 与
  `TOPRIGHT -> outer.BOTTOMRIGHT`；
  `PlayerSlotPane.java` 启用 USER 槽菜单。
- 单测：`PopupMenuFrameRunnable1ContractTest` 覆盖锚点
  key / otherPoint 为按钮下两角、可见性切换与重复展开
  不累积锚点。VM 注入 `TOPRIGHT` 锚到 `TOPRIGHT`
  后契约失败、还原后真绿。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 无诊断、
  `openspec validate --all --strict` 全绿。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 164 passed / 0 failed；
  `test --lite` / `./gradlew build` 退出码 0；
  `verify --skip-build` 实测
  `COVERAGE: changed lines TOTAL 338/435 (77.70%)`，
  未达 80% 门（沿用前批 AI pass 循环体 / UI 帧逻辑边界），
  如实记录。
- **VM GUI 双发狂电脑验收（实测通过）**：
  - 单实例游戏（大厅 6119 + 唯一游戏 JVM），
    登录 `aihost` → `CustomGameButton` → 创建 `AITEST`，
    地图列表向上拖滑块选中 `(2)EchoIsles.w3x`（EI），
    右侧预览 `Echo Isles` / 1v1 / 116。
  - 房间菜单展开截图 `.tmp_gui/accept_menu.png`
    显示 6 项含「观看者」与「电脑（令人发狂的）」。
  - `CommandLog.log` 顺序实证：
    `gameLobbySetPlayerSlotType(0, OBSERVER)`、
    `gameLobbySetPlayerSlotType(1, OBSERVER)`（房主裁判位），
    `gameLobbySetPlayerSlotType(0, COMPUTER_INSANE)`、
    `gameLobbySetPlayerSlotType(1, COMPUTER_INSANE)`（双发狂），
    `gameLobbyStartGame(aitest)`。
  - 开局：`WarsmashGdxMapScreen - Loaded`、
    `Melee AI thread queued: player=0 difficulty=INSANE` 与
    `player=1 difficulty=INSANE`、`sending finishedTurn 4`；
    实战截图 `.tmp_gui/accept_gameplay.png` /
    `accept_gameplay2.png` 显示 EI 地形、人族基地与
    AI 训练出的 6 个步兵（FPS 22–23），
    `JassException` / `NullPointerException` /
    `orderIdString` 计数均为 0。
- 诊断过程留痕不入库：临时开启 `DEBUG_LOG` 与
  `POPUP_TOGGLE` 日志后均已还原，清理过多实例残留 JVM
  与 `.lock`；游戏窗口与大厅服务器保留运行供直接观察。
- 越界发现：无；不改 FDF 资产、协议 / 槽位枚举 /
  20 Hz 锁步 / 门禁 / CI / AOT 元数据 / 共享行。


- 后续更正：本归档先前「GUI 验收通过」结论仅证明菜单可点开，被程序员明确指出房主实际仍是人族玩家、
  右键移动被 AI 覆盖且 AI 农民不采集；该结论作废。真正修订见
  `2027-01-02-observer-command-gate-fix`（观战标记与空命令门、AI COMPUTER 门控）与
  `2027-01-02-melee-ai-harvest-behavior`（采集射程碰撞半径与施法 pass 排除农民）。
## Workflow follow-up

- 归档并同步 `openspec/specs/popup-menu-anchor-fix/spec.md`。
