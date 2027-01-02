# Design

## Context

openwar3 `src/ai/aiPlayer.ts:1410` (`siteFor`)、`:2299` (`resumeOrphans`)、
`:2373` (`spendSkillPoints`)、`src/ai/ids.ts` 的二本/三本与二英雄 fourcc。

## Decisions

### D1 攻击命令句柄

`CMeleeAIPlayer.runArmyPass` 查找目标单位的 `CAbilityAttack`，把其 handleId
交给 `CMeleeAICommandPort.issueTargetOrder`，不再使用 0；`isAlreadyAttacking`
通过 `CAbstractRangedBehavior.getTarget()` 避免重复刷命令。

### D2 中后期规划器

`CMeleeAIMidGamePlanner` 与 `CMeleeAIBuildPlanner` 分工：前者按资源与科技门
处理二/三本升级、分矿（螺旋选点 + `isBuildLocationObstructed`）、研发建筑、
英雄技能点、第二英雄与二本兵；`CMeleeAIBuildOrder` 缓存四族对应 fourcc。

### D3 木材韧性

`CMeleeAIWorkerManager` 管多主基地/多矿分配，至少 3 伐木工，木材低于 150 时
采金编制临时减 1，伐木选址不再受 1800 半径硬截断。

### D4 人族工地修复

`CAbilityHumanRepair.innerCheckCanTarget` 与 `CBehaviorHumanRepair.update`
允许满血但仍在暂停建造的孤儿工地被接手维修，且以正常速度补足剩余进度。

### D5 验收链

16 项门禁、`openspec validate --all --strict`、VM 定向单测 / `build` /
GUI 实测二本、三本、分矿、英雄技能与持续交战。
