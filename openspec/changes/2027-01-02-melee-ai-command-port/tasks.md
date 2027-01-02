# Tasks

## 1. 前置只读复核

- [x] 1.1 复核 openwar3 `AiHost.execute` / `RtsController.tick` 锚与
  本项目 `CSimulation.update()` / `CPlayerUnitOrderExecutor` 链路。

## 2. 实现

- [x] 2.1 新增 `CMeleeAICommandPort`。
- [x] 2.2 `CSimulation` 登记与 20 Hz 驱动。
- [x] 2.3 `WarsmashGdxMapScreen` 装配；`HostedGame` import 修复。

## 3. 集成验收

- [x] 3.1 本机 `check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 17 个变更手写 Java 无诊断、
  本地提交 `df04e838`（明确**未推送**）。
- [x] 3.2 VM `git am` 同步后 `./gradlew core:compileJava server:compileJava`
  `BUILD SUCCESSFUL`；完整验收链见总 change 验收记录。

## 4. 验收记录

### 首批（2027-01-02，本机与 VM 实测）

- 前置复核：openwar3 `src/ai/aiPlayer.ts:40-75` 与
  `docs/melee-ai.md:548` 的共用命令门 / 不作弊纪律；
  本项目 `CSimulation.update()` 在 `gameTurnTick++` 后
  `globalScope.runThreads()`，`CPlayerUnitOrderExecutor` 的
  `issueTargetOrder` 经 `unit.order` → `CUnitMethodsPart11` 的
  `checkBeforeQueue` 承担与人类相同的门。
- 实现：`CMeleeAICommandPort` 三个命令方法经
  `CPlayerUnitOrderExecutor` 下发并做 `isOwnUnit` 判定；
  `CSimulation` 增两个列表、`addMeleeAIPlayer` 与
  `getMeleeAIPlayers`，`update()` 末尾按索引驱动
  `tick(this, port, this.seededRandom)`；
  `WarsmashGdxMapScreen` 在 `startComputerPlayers()` 后遍历
  `getMeleeAIPlayers().values()` 登记。
  `HostedGame` 收敛 import 后补
  `GamingNetworkClientConnectionContext` /
  `ChannelServerMessageType`，VM 编译实测通过后定稿。
- 越界发现：无；不改门禁 / CI / AOT 元数据 / 共享行。

## Workflow follow-up

- 归档并同步 `openspec/specs/melee-ai-command-port/spec.md`。
