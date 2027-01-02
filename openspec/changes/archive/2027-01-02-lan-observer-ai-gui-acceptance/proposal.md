# Proposal

## Why

总 change 派生清单第 5 项，也是完成判据的验收批。
前 4 项已让裁判位、观战 bench、两槽 `COMPUTER_INSANE`、
AI 共用命令门与三档行为可用，需要 VM 实测与机械证据收口。

## What Changes

- VM GUI 走到 Battle.net 自定义游戏创建面板，实证登录、
  `CustomGameButton` 与游戏名输入链路。
- 用 `LobbyEndToEndTest.observerHostStartsAnAllInsaneComputerGame`
  端到端实证房主 `OBSERVER`、两槽 `COMPUTER_INSANE` 与
  观战者 `gameLobbyStartGame(-1)`。
- 用 `EchoIslesSmoke.w3x`（`(2)EchoIsles.w3x` 内容副本）
  做地图加载冒烟，实证地形 / 单位 / 建筑 / UI 渲染。
- 刷新 `docs/explanation/ability-registration.md` 与
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`，
  按 D4 验收链归档同步主规格。

## Capabilities

### New Capabilities

- `lan-observer-ai-gui-acceptance`: 局域网房间与 AI 行为的
  实测判据、证据路径与既有 UI 限制登记。

### Modified Capabilities

<!-- 无。 -->

## Impact

- 不改门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行；
  日志与截图不入库，远端同步仍归程序员手动。
