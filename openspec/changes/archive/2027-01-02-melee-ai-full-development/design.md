# Design

## Context

openwar3 `src/ai/aiPlayer.ts:639` (`initBuildArray`)、`:819` (`runBuildLoop`)、
`:1842`/`:1858` (`harvestGold` / `applyHarvest`)、`:2219` (`applyRepairs`)、
`:2299` (`resumeOrphans`) 与 `src/ai/ids.ts` 给出四族开局梯队与共用命令门形态。

## Decisions

### D1 四族数据表

`CMeleeAIBuildOrder.forRace(raceId)` 由 `CMeleeAIPlayer` 按
`CPlayer.getRace().getId()` 缓存一次，fourcc 与 openwar3 `ids.ts` 一致，
训练/建造订单的 `orderId` 直接取 `War3ID.getValue()`。

### D2 经济与建造分离

`CMeleeAIWorkerManager` 管 5 金 + 至少 2 木的分配与工人空闲判定；
`CMeleeAIBuildPlanner` 管螺旋选点、人口/兵营/祭坛梯队、人族维修、
英雄/士兵/农民训练与 3 单位进攻阈值。全部命令经 `CMeleeAICommandPort`。

### D3 人族维修与原建造工人保护

`CBehaviorHumanBuild` 以 `constructingPaused(true)` 起手，工人转入
`CBehaviorHumanRepair` 后按 `getWorker() == this.unit` 正常进度完工；
维修 pass 只接管原建造工人已失联的工地，避免 powerbuild 慢速与
`RepairHPmaxed` 死锁。

### D4 引擎缺陷修复

`COrderNoTarget.begin` 补 `targetReceiver.reset()`，与
`COrderTargetWidget` 对齐，避免共享接收器残留错误键阻断训练命令。

### D5 验收链

16 项门禁、`openspec validate --all --strict`、VM 定向单测 / `build` /
GUI 实测（房主裁判位 + 双发狂 + EI，观察建筑、英雄、部队与交战）。
