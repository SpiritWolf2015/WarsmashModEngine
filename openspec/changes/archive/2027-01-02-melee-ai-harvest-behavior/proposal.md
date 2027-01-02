# Proposal

## Why

GUI 实测中电脑槽 5 个农民原地不动、连金矿都不去采集：
`CMeleeAIPlayer.runArmyPass` 把所有非建筑己方单位
（含农民）下 `attack` 或 `move` 到己方中心，既没有
采集命令，又周期覆盖采集行为；`runBuildPass` 仅计数。

## What Changes

- `CMeleeAIPlayer` 新增 `runHarvestPass`：识别带
  `CAbilityHarvest` 的农民与带 `CAbilityGoldMine` 的金矿，
  经 `CMeleeAICommandPort` 发 `harvest` 目标命令；
  携带资源时发 `returnresources` 即时命令。
  用 `getCurrentBehavior()` 判断是否已在采集/返回，
  避免周期重发重置采集进度。
- `runArmyPass` 跳过农民与建筑，只给战斗单位对敌对
  单位下 `attack`；`nearestEnemy` 排除金矿与农民。
- 契约单测覆盖农民/金矿识别与空世界边界；按 D4
  验收链验收并归档同步主规格。

## Capabilities

### New Capabilities

- `melee-ai-harvest-behavior`: 三档 AI 的采集与
  战斗单位分派契约。

### Modified Capabilities

<!-- 无。 -->

## Impact

- 全部命令经 `CMeleeAICommandPort` 共用门，
  不引入独立随机流 / 墙钟 / 线程调度；20 Hz 锁步不变。
