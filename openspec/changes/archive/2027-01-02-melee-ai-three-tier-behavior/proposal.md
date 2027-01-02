# Proposal

## Why

总 change 派生清单第 4 项。派生清单第 3 项已让 AI 控制器被 20 Hz
驱动且命令经共用门；但 `CMeleeAIPlayer` 只累计 `decisions`，
不下任何命令，AI 不会行动也不会施法。
openwar3 `docs/melee-ai.md:243` 的三档分布、
`src/ai/casting.ts:44` 的 `CAST_PERIOD=0.5` 与
`src/sim/world.ts:22099` 的施法分派是参考形态。

## What Changes

- 新增 `CMeleeAIPlayer.tick(CSimulation, CMeleeAICommandPort, Random)`
  重载，按 `CMeleeAIDecision` 的 build / army / cast 周期门执行分层。
- army pass：己方非建筑单位对最近敌方单位下 `OrderIds.attack`，
  无敌人时下 `OrderIds.move` 到己方中心（确定性）。
- cast pass：遍历己方单位能力，对
  `CAbilityAbilityBuilderGenericActive` 且 `getBaseOrderId() != 0`
  （有 `castId` 取证结果）的能力，按有无敌人下目标或即时施法命令，
  由 `checkBeforeQueue` / `checkCanUse` 承担与人类相同的门。
- build pass 保持决策计数，训练 / 升级命令按数据纪律登记边界。
- 按 D4 验收链归档同步主规格。

## Capabilities

### New Capabilities

- `melee-ai-three-tier-behavior`: 三档周期门下的真实命令序列与
  技能施放契约。

### Modified Capabilities

<!-- 无。 -->

## Impact

- 全部命令经 `CMeleeAICommandPort` 共用门，不作弊；
  不引入独立随机流 / 墙钟 / 线程调度。
- `orderId=0` 的 98 个缺省能力不会被 AI 施放（它们本就无施法命令）。
