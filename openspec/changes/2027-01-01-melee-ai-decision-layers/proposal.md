# Proposal

## Why

总 change `2027-01-01-openwar3-melee-ai-module` 派生清单第 3 项是
「施法目标决策分层与周期门」。openwar3 只读取证：
`openwar3/src/ai/casting.ts:44` 的 `CAST_PERIOD=0.5` 给出
施法 chooser 的独立半秒时钟（旁有 2s build pass 与 1s attack pass）；
`:75` 的 `NEAR_DEATH=0.5` 与 AoE「至少 2 到 3 单位」给出
目标选择门槛；`openwar3/src/ai/plus/targeting.ts` 给出
「一条 kill-priority ladder 两个 caller（casting 与 army）、
难度决定瞄准质量、不追健康英雄」的分层形态；
`openwar3/src/ai/plus/profile.ts` 的 `castTargeting`
（naive/sound/expert）、`castMistake`、`heroFocus`
给出难度到瞄准层级的映射。
本项目已有 `CMeleeAIDifficultyProfile`（派生清单第 1 项）
的 build / army / cast 周期 tick 与 `CMeleeAIRacePort`
（第 2 项）的只读端口，但没有决策分层类型。
本批新增 `CMeleeAIDecision` 顶层类型与契约单测，
把三个 pass 的确定性 tick 门、瞄准层级与 AoE 门槛
落为只读 Java 值对象；不持有仿真状态、
不引入独立随机流/墙钟/线程调度。

Milestone: 2027-01-01-openwar3-melee-ai-module（总 change，
进行中；本 change 沿用其派生契约与里程碑
2026-12-27-ability-completion-milestone 的 D1 台账口径、D4 验收链）。

## What Changes

- 新增 `CMeleeAIDecision`（`core/src/.../simulation/ai/`）：
  持有 `CMeleeAIDifficultyProfile`，提供
  `shouldRunBuildPass(int gameTurnTick)` /
  `shouldRunArmyPass(int gameTurnTick)` /
  `shouldRunCastPass(int gameTurnTick)` 的模运算周期门，
  `getTargetingTier()` 按难度返回 naive/sound/expert 层级，
  `getAreaSpellMinTargets()` 返回 AoE 门槛。
- 新增 `CMeleeAIDecisionContractTest` 覆盖三 pass 周期门、
  层级映射、AoE 门槛、确定性与 20 Hz 换算。
- 同步两份中文文档，沿用 D4 验收链，完成后回写派生清单。
- 不改既有类的方法/字段/签名，不改 `abilityBehaviors` 配置、
  门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，
  不启用 `abilities_main`，不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `melee-ai-decision-layers`: 三 pass 周期门与瞄准层级的
  只读 Java 决策分层契约与派生验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化。 -->

## Impact

- 新增只读值对象，不触及 `CSimulation.update()` 与 20 Hz 主循环；
  随机数仍用 `simulation.getSeededRandom()`、游戏状态仍只在渲染线程访问，
  周期门用整数模运算，不引入独立随机流、墙钟或线程调度。
- 层级与门槛按 `casting.ts` / `targeting.ts` 形态登记 `[待核]`，
  tuning 数值不冒充参考数据。
- openwar3 为 MIT 只读参考（`AGENTS.md:144`），不复制 TS 源码、
  不引入依赖；冻结边界与远端同步口径沿用总 change。
