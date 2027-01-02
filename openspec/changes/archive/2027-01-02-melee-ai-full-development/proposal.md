# Proposal

## Why

GUI 实测中两个「令人发狂」电脑只让 5 个农民采金，金币涨到 6000 多仍没有任何
后续发展：无新农民、无伐木、无兵营/祭坛、无英雄与部队。根因是 `CMeleeAIPlayer`
只有采集与攻击 pass，没有 openwar3 `src/ai/aiPlayer.ts` 的建造梯队、维修与
英雄预算；此外 `COrderNoTarget.begin` 漏调 `targetReceiver.reset()`，复用共享
接收器导致训练订单被残留错误键拦死，`War3ID` 身份比较与建造/维修抢工人也
先后阻断建造与人口。

## What Changes

- 新增 `CMeleeAIBuildOrder`：按 openwar3 `src/ai/ids.ts` 取证的四族 fourcc 梯队
  （农民、主基地、兵营、祭坛、人口建筑、英雄、基础战斗单位）。
- 新增 `CMeleeAIWorkerManager`：按 `harvestGold` / `harvestWood` 规划分配
  5 采金 + 至少 2 伐木，保护建造/维修中工人不被采集覆盖。
- 新增 `CMeleeAIBuildPlanner`：螺旋选点 + `AbstractCAbilityBuild.isBuildLocationObstructed`
  校验后下单人口/兵营/祭坛，人族 `CBehaviorHumanRepair` 维修未完工建筑且
  不抢原建造工人；按英雄预算优先级训练英雄、士兵与农民；`runArmyPass`
  在部队达 3 个后进攻。
- 修复 `COrderNoTarget.begin` 的 `targetReceiver.reset()`，解除训练命令被
  共享接收器残留状态拦截的引擎缺陷。
- 契约单测覆盖四族 fourcc、最小伐木班组、英雄预算、维修保护与订单接收器重置。

## Capabilities

### New Capabilities

- `melee-ai-full-development`: 三档电脑 AI 的开局建造、经济分配、维修、英雄与
  部队发展契约。

### Modified Capabilities

- `melee-ai-harvest-behavior`: 采集分配纳入最小伐木班组与建造工人保护。

## Impact

- 全部命令经 `CMeleeAICommandPort` 与人类共用门；不引入独立随机流 /
  墙钟 / 线程调度；20 Hz 锁步确定性不变。
