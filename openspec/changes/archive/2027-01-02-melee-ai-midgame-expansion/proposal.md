# Proposal

## Why

AI 在采完主矿后英雄与步兵原地不动，没有主基地升级、开分矿、打野、英雄技能与二本兵。
取证发现 `CMeleeAIPlayer.runArmyPass` 用 `abilityHandleId=0` 下发 `OrderIds.attack`，
被 `COrderTargetWidget` 判为无效能力拒绝；同时 `CAbilityHumanRepair` 对满血但进度未满的
暂停工地误报 `RepairHPmaxed`，`CBehaviorHumanRepair` 满血提前退出，导致人族工地永久停滞，
木材与二本资源链断裂。

## What Changes

- 新增 `CMeleeAIMidGamePlanner`：二本/三本主基地升级、分矿选址与建造、研发建筑、
  英雄技能点消费、第二英雄与二本兵生产。
- `CMeleeAIBuildOrder` 扩展四族二本/三本基地、二英雄、二本兵、研发建筑与人口上限。
- `CMeleeAIPlayer.runArmyPass` 改用 `CAbilityAttack` 句柄下发攻击命令，覆盖敌方单位与
  中立野怪，并避免对同一目标重复刷命令。
- `CMeleeAIWorkerManager` 支持多主基地/多金矿的采集分配、至少 3 伐木工与低木材时
  优先伐木，伐木选址不受 1800 半径硬截断。
- 修复 `CAbilityHumanRepair` / `CBehaviorHumanRepair` 的孤儿工地满血死锁与维修进度。

## Capabilities

### New Capabilities

- `melee-ai-midgame-expansion`: 电脑 AI 的中后期升级、扩张、英雄与部队持续作战契约。

### Modified Capabilities

- `melee-ai-full-development`: 建筑梯队扩展至二本/三本与扩张。

## Impact

- 全部单位命令仍经 `CMeleeAICommandPort` 共用门；英雄技能经 `CAbilityHero.selectHeroSkill`
  权威入口；不引入独立随机流 / 墙钟 / 线程调度；20 Hz 锁步确定性不变。
