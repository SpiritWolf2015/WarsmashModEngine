# Tasks

## 1. 实现

- [x] 1.1 `CMeleeAIPlayer.runArmyPass` 改用 `CAbilityAttack` 句柄，覆盖野怪并避免重复刷命令。
- [x] 1.2 `CMeleeAIMidGamePlanner` 二/三本升级、分矿、研发建筑、英雄技能、二英雄与二本兵。
- [x] 1.3 `CMeleeAIBuildOrder` 四族中后期 fourcc 与人口上限。
- [x] 1.4 `CMeleeAIWorkerManager` 多矿分配、至少 3 伐木工与全局树木回退。
- [x] 1.5 修复 `CAbilityHumanRepair` / `CBehaviorHumanRepair` 满血工地死锁。
- [x] 1.6 `CMeleeAIBuildOrderContractTest` 扩展契约断言。

## 2. 集成验收

- [x] 2.1 本机门禁与本地提交（明确**未推送**）。
- [x] 2.2 VM 同步、定向单测与完整验收链。
- [x] 2.3 VM GUI 实测升级、分矿、英雄技能与持续交战。

## 3. 验收记录

- 根因取证：
  - `runArmyPass` 用 `abilityHandleId=0` 发 `OrderIds.attack`，被 `COrderTargetWidget` 拒绝；
  - `CAbilityHumanRepair` / `CBehaviorHumanRepair` 对满血但未完工的暂停工地报
    `RepairHPmaxed` 并提前退出，人族兵营进度停在 29.999828/30；
  - `countMineCrew` 误用中立金矿 playerIndex、`isOriginalBuilderActive` 漏判
    `CBehaviorHumanBuild`，以及 1800 伐木半径硬截断导致木材耗尽。
- VM GUI 实测（`/tmp/mid_final.log`、`/tmp/mid8.png`、`/tmp/mid_final.png`）：
  - 人族 `hkee=1`（Keep）+ `htow*` 分矿建造 + `hrif=6` 二本步枪兵 + `hhou=3`；
  - 兽族 `ostr=1`（Stronghold）+ `ogre=3` 主矿与两座分矿（food cap 30→70）+ `ogru=6` +
    `Obla=1` / `Ofar=1` 双英雄（技能栏已学习技能）；
  - 双方木材恢复至 200–500，`attacking=1..4` 持续交战，无 `JassException` / `NullPointerException`。
- 本机门禁：`python tools/check_all.py` 16 项全通过；`openspec validate --all --strict` 145 项通过。
- VM：`CMeleeAIBuildOrderContractTest` + `CMeleeAICommandPortContractTest` 与 `./gradlew build` 通过。
- 变更行覆盖率门禁：`COVERAGE: changed lines TOTAL 362/515 (70.29%), minimum 80.00%`，未达 80%，如实记录未通过。
