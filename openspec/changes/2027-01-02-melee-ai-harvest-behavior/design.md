# Design

## Context

见 proposal.md 的 Why 与 openwar3 `src/ai/aiPlayer.ts:2117`
的 harvest 命令形态。

## Decisions

### D1 农民与金矿识别

`CAbilityHarvest` 标识农民，`getCarriedResourceAmount()` 与
`getBaseOrderId()` 决定采集 / 交资源；`CAbilityGoldMine`
且 `getGold() > 0` 标识可采金矿，选距己方中心最近者。

### D2 不重置行为

仅当 `unit.getCurrentBehavior()` 不是
`CBehaviorHarvest` / `CBehaviorReturnResources` 时才下命令，
避免 20 Hz 周期门反复重置采集进度。

### D3 独占文件集合

`CMeleeAIPlayer.java`、新增契约单测与 change 四件套。

### D4 验收链

沿用里程碑 D4，并在 VM GUI 实测农民走向金矿与交资源。
