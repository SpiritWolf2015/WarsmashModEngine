# Tasks

## 1. 前置只读复核

- [x] 1.1 复核 `CMeleeAIDecision` 周期门、
  `CAbilityAbilityBuilderGenericActive.getBaseOrderId()` 与
  `CUnit.order` 的共用门判定。

## 2. 实现

- [x] 2.1 `tick` 重载与三档周期门。
- [x] 2.2 army / cast pass 真实命令。
- [x] 2.3 build pass 边界登记与 K&R 格式收敛。

## 3. 集成验收

- [x] 3.1 本机 `check_all.py` / 格式门禁 / 本地提交 `df04e838`
  （明确**未推送**）。
- [x] 3.2 VM 同步与编译；完整验收链见总 change 验收记录。

## 4. 验收记录

### 首批（2027-01-02，本机与 VM 实测）

- 实现：`tick(CSimulation, CMeleeAICommandPort, Random)` 按
  `shouldRunBuildPass` / `shouldRunArmyPass` / `shouldRunCastPass`
  累计 `decisions` 并只执行 army / cast pass；
  `runArmyPass` 遍历 `game.getUnits()` 对己方非建筑单位下
  `OrderIds.attack`（有最近敌人）或 `OrderIds.move`（无敌人，
  目标为己方单位坐标均值）；
  `runCastPass` 遍历 `unit.getAbilities()`，对
  `CAbilityAbilityBuilderGenericActive` 且 `getBaseOrderId() != 0`
  的能力下 `issueTargetOrder` / `issueImmediateOrder`。
  两个 pass 全部经 `CMeleeAICommandPort`，
  由 `CUnitMethodsPart11.checkBeforeQueue` 承担与人类相同的判定。
- 确定性：`nearestEnemy` / `ownCenterX` / `ownCenterY` 只遍历有序
  `game.getUnits()`，不抽取 `seededRandom`；
  既有 `onTick(int, Random)` 与「播种随机流未被推进」契约不变。
- 边界：build pass 保持决策计数，训练 / 升级命令不发明数值；
  `orderId=0` 的 98 个缺省能力不会被施放；
  不声称与 openwar3 `AiPlayer` 或原版 `.ai` 脚本逐帧一致。
- 越界发现：无。

## Workflow follow-up

- 归档并同步 `openspec/specs/melee-ai-three-tier-behavior/spec.md`。
