# Proposal

## Why

`2027-01-01-openwar3-melee-ai-module` 归档后，VM 局域网建房间实测
（AITEST / `(2)EchoIsles.w3x` / `COMPUTER_INSANE`）暴露出三个功能缺口，
而 openwar3 参考项目均已实现对应形态：

- **裁判位 / 观战位**：openwar3 `src/net/lobbySetup.ts:92-97` 的
  `ObserverSlot` / Observers bench、`:450` 的 `moveToObservers`、
  `src/rules/hosted.ts:60` 的 `observerBase`、
  `src/game/observerView.ts` 的观战 HUD、
  `src/net/protocol.ts:42` 的 Full Observers。
  本项目 `LobbyPlayerType` / `UserSlotSetting` 只有
  `OPEN/CLOSED/COMPUTER_EASY/COMPUTER_NORMAL/COMPUTER_INSANE/USER`，
  `PlayerSlotPane.java:63-68` 的 NameMenu 只有 5 项；
  `CPlayer.isObserver()` 与 `IsPlayerObserver` native 已有，但无 UI 或
  大厅协议接线。2 人地图房主占 1 槽，只剩 1 槽可设电脑，
  无法满足「房主裁判位 + 2 个令人发狂电脑」。
- **AI 不下命令**：openwar3 `src/ai/aiPlayer.ts:40-75` 的 `AiHost.execute`
  经 `RtsController.execute` 让每个 AI 决策走与人类点击相同的
  ownership / cost / tech / food 门，`docs/melee-ai.md:548` 明确不作弊、
  共用命令门、世界随机流；`RtsController.tick` 在 authority 侧驱动。
  本项目本轮新增的 `CMeleeAIPlayer` 只在 `JassAIEnvironment` 登记并
  提供 getter，`CSimulation.update()` 完全不驱动它，
  三档难度 / 四族端口 / 决策周期门只读不产生任何命令。
- **AI 用技能**：openwar3 `src/ai/casting.ts` 的 `CAST_PERIOD=0.5`
  与 `AiCaster` 从 `AbilityRegistry` 读 reach / area / targets / buffs。
  本项目 `castId` 取证批次已让 119 个主动技能可实例化，
  但 AI 的 cast pass 尚未接入命令门，技能只能由人类点击触发。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、
D2 派生契约与 D4 验收链）。

## What Changes

- 建立总 change 与 5 个串行派生子 change，按
  `docs/references/UPSTREAM.md` 矩阵 T2 / T4 逐条带可核验锚，
  中途不停直到全部子 change 验收归档、总 change 同步主规格。
- 子 change 1：大厅协议、proto、服务端槽位状态机与 core UI 的
  NameMenu 增加 `OBSERVER`（裁判 / 观战）槽位类型，
  对齐 openwar3 Observers bench 的「离开玩家槽、不占玩家槽」语义。
- 子 change 2：房主到观战位后两个玩家槽均可设 `COMPUTER_INSANE`，
  `HostedGame.onStartGame` 给观战者发开局消息且不入
  `sessionTokenToSlot`，core 侧以观战者身份进图。
- 子 change 3：把 `CMeleeAIPlayer` 交给 `CSimulation.update()` 在
  20 Hz 周期门驱动，新增 `CMeleeAICommandPort` 经
  `CPlayerUnitOrderExecutor` 共用命令门下命令。
- 子 change 4：三档 build / army / cast 分层落地真实命令
  （建造、训练、移动 / 攻击、施法），守 openwar3 的不作弊纪律、
  播种随机流与 20 Hz 锁步确定性。
- 子 change 5：VM GUI 建房间实测（房主裁判位 + 2 个令人发狂电脑 +
  `(2)EchoIsles.w3x`），观察 AI 与技能行为，刷新文档与对照结论。
- 每批沿用里程碑 D4 验收链：本机门禁 → 本地提交（明确**未推送**）
  → VM 全量同步 → 定向真红真绿 → `warsmash.py test --lite` /
  `./gradlew build` / `warsmash.py verify --skip-build` → 冒烟与验收记录
  → 归档同步主规格。

## Capabilities

### New Capabilities

- `openwar3-lan-observer-melee-ai-module`: 总 change 的派生契约、
  完成判据（功能可用而非缺口行数）与 5 个子 change 的串行顺序。
- 各子 change 各自的新 capability（在对应 delta spec 中声明）。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载总纲。 -->

## Impact

- 触及 simulation / 锁步确定性：AI 只在 `CSimulation.update()` 的
  20 Hz 固定步长内驱动，随机用 `simulation.getSeededRandom()`，
  所有命令经 `CPlayerUnitOrderExecutor` 共用门，不下作弊命令；
  游戏状态仍只在渲染线程访问，网络线程仍通过
  `Gdx.app.postRunnable()` 回交。
- 触及网络 / 大厅协议：proto 枚举新增值、`HostedGame` 观战者 bench、
  core 侧观战者身份；不改既有字段编号与 20 Hz 回合协议。
- 支持的 War3 资产版本：1.27a 正版资产；裁判位与 AI 难度沿用
  既有 `CMapControl` / `AIDifficulty` / `CPlayerSlotState`。
- 许可与来源边界：openwar3 为 MIT 只读参考（`AGENTS.md:144` 的
  "Warsmash: study, don't lift"），本项目 AGPL-3.0 下不搬运 TS 源码、
  不引入新依赖；其 docs 结论标 `[待核]`。
- 冻结边界：不新增 `tools/checks/check_*.py`、不改 `check_all.py`
  自动发现与 16 项门禁数量 / 8 评审维度 / CI 步骤 / AOT 元数据 /
  依赖版本线 / 热更语法子集与 2000/200 有效行红线；
  资产与运行日志不入库；远端同步仍归程序员手动。
