# Tasks

## 1. 实测

- [x] 1.1 VM GUI 登录 / 自定义游戏 / 创建面板链路。
- [x] 1.2 `LobbyEndToEndTest` 观战者端到端用例。
- [x] 1.3 `EchoIslesSmoke.w3x` 内容冒烟。
- [x] 1.4 AI 命令门与周期门契约单测。

## 2. 文档与归档

- [x] 2.1 刷新能力注册与 openwar3 对照结论。
- [x] 2.2 按 D4 验收链归档并同步主规格。

## 3. 验收记录

### 首批（2027-01-02，本机与 VM 实测）

- VM GUI：重启游戏后实证 `WarsmashGdxMenuScreen - Loaded`、
  Battle.net 登录界面、`aihost` / `aipass` `loginOk()`、
  `CustomGameButton`（卷轴图标）触发 `queriedGamesList()`、
  创建游戏面板与游戏名 `AITEST` 输入。
- `MapListContainer` 的滚动条既有 UI 限制（点击箭头 / 滑块 /
  滚轮均只选中列表项，`ListBoxFrame.touchUp` 误调
  `scrollBarFrame.touchDown`）导致 GUI 未能在地图列表滚到
  `(2)EchoIsles.w3x`；不虚构 GUI 槽位设置通过结论。
- 协议层：`LobbyEndToEndTest` 扩展用例实证房主
  `OBSERVER`、两槽 `COMPUTER_INSANE` 与观战者
  `gameLobbyStartGame(-1)`；`RecordingLobbyListener` 记录
  `startGameSlot`。
- 地图内容：`EchoIslesSmoke.w3x`（`(2)EchoIsles.w3x` 内容副本）
  冒烟 `OK: playtest log assertions passed`，截图显示地形、
  树林、单位、建筑与 UI 正常渲染（FPS 18）；上一轮
  `orderIdString` NPE 已由 castId 取证批次消除。
- AI：`CMeleeAICommandPortContractTest` 覆盖命令门
  `isOwnUnit` 拒绝、三档周期门（0 / 1 / 10 / 20）与空世界
  helper；`changed-line` 覆盖率见总 change 验收记录。
- 文档：`docs/explanation/ability-registration.md` 追加第四十一节，
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`
  就地刷新 openwar3 裁判位 / AI 命令门结论。
- 越界发现：无；日志与截图不入库。
