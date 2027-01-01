# Proposal

## Why

总 change `2027-01-01-openwar3-melee-ai-module` 派生清单第 5 项是
「联机槽位与共用可用性门契约」。openwar3 只读取证：
`openwar3/docs/melee-ai.md:398`「Who seats a computer: the MAP
does」给出槽位由地图 `MeleeStartingAI` 发牌，只保留
`PLAYER_SLOT_STATE_PLAYING` **且** `MAP_CONTROL_COMPUTER`，
大厅拥有难度与 match seed；`openwar3/docs/melee-ai.md:243`
给出三档标签与 `MELEE_NEWBIE/NORMAL/INSANE` 常量；
`openwar3/docs/melee-ai.md:548` 给出 AI 与人类共用
ownership/cost/tech/food 判定门、不碰世界随机流。
本项目 `CMapControl`（USER/COMPUTER/...）、
`CPlayerSlotState`（EMPTY/PLAYING/LEFT）、
`CBasePlayer.aiDifficulty` 与 `War3MapConfig` 已给出
局域网联机槽位底座，`JassAIEnvironment.startComputerPlayers()`
正是用 `COMPUTER && PLAYING` 判定发牌。
本批新增 `CMeleeAILanSlot` 只读顶层类型与契约单测，
把「三档难度 × 联机槽位」与「AI 与玩家共用可用性门」
的判定形态落为可复算 Java 值对象；不改 `shared` / `server`
协议、不引入独立随机流/墙钟/线程调度。

Milestone: 2027-01-01-openwar3-melee-ai-module（总 change，
进行中；本 change 沿用其派生契约与里程碑
2026-12-27-ability-completion-milestone 的 D1 台账口径、D4 验收链）。

## What Changes

- 新增 `CMeleeAILanSlot`（`core/src/.../simulation/ai/`）：
  静态 `fromConfig(War3MapConfig, int)` 读取 `CBasePlayer`
  的 `getController()` / `getSlotState()` / `getAIDifficulty()`，
  提供只读 getter 与 `isEligible()`
  （`COMPUTER && PLAYING`），难度未配置时按 NORMAL 兜底。
- 新增 `CMeleeAILanSlotContractTest` 覆盖三档 × 槽位矩阵、
  兜底、确定性序列与「USER / 非 PLAYING 槽位不可用」。
- 同步两份中文文档，沿用 D4 验收链，完成后回写派生清单。
- 不改既有类的方法/字段/签名，不改 `abilityBehaviors` 配置、
  `shared` / `server` 协议、门禁 / CI / AOT 元数据 /
  依赖版本线 / 共享行，不启用 `abilities_main`，
  不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `melee-ai-lan-slots`: 局域网联机电脑槽位三档难度与
  共用可用性门的只读 Java 契约与派生验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化。 -->

## Impact

- 新增只读值对象，不触及 `CSimulation` 与 20 Hz 主循环；
  随机数仍用 `simulation.getSeededRandom()`、游戏状态仍只在渲染线程访问。
- `shared` / `server` 自有协议为准（T3 边界），
  不照搬 openwar3 的 `RtsController` 线格式；
  完整 `Command` 门接入与 `CSimulation.update()` 驱动
  按总 change 判据登记为后续边界。
- openwar3 为 MIT 只读参考（`AGENTS.md:144`），不复制 TS 源码、
  不引入依赖；冻结边界与远端同步口径沿用总 change。
