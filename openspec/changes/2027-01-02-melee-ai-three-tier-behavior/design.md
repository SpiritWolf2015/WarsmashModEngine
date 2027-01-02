# Design

## Context

见 proposal.md 的 Why 与总 change design 的矩阵 T4 对照表。

## Goals / Non-Goals

**Goals:** AI 在 army / cast 周期门下产生真实、经共用门的命令，
能施放有 `castId` 的技能；守 20 Hz 锁步确定性。

**Non-Goals:** 不复制 openwar3 `AiPlayer` 的 build array 与 `.ai` 脚本；
训练 / 升级命令登记为边界，不发明数值。

## Decisions

### D1 周期门与确定性

`shouldRunBuildPass` / `shouldRunArmyPass` / `shouldRunCastPass`
是既有整数模运算，按 `gameTurnTick` 判定；
`nearestEnemy` 与己方中心只遍历 `game.getUnits()`（有序），
不抽取 `seededRandom`，与既有「播种随机流未被推进」纪律一致。

### D2 独占文件集合

| 类别 | 文件 |
|---|---|
| 修改 | `core/src/.../simulation/ai/CMeleeAIPlayer.java` |

### D3 参考项目对照（矩阵 T4）

借鉴三档分布与 `CAST_PERIOD` 的施法分层，
不复制 TS 的 `AiCaster` / `targeting.ts`。

### D4 验收链

沿用里程碑 D4。

## Risks / Trade-offs

- cast pass 用 `instanceof` 识别 abilitybuilder 主动能力并读
  `getBaseOrderId()`；不合适的目标由既有 `checkBeforeQueue` 拒绝。
- 不声称与 openwar3 `AiPlayer` 或原版 `.ai` 脚本逐帧一致。
