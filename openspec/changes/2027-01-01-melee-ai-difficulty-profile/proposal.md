# Proposal

## Why

总 change `2027-01-01-openwar3-melee-ai-module` 派生清单第 1 项是
「三档难度档位与槽位注册表契约」。openwar3 的只读取证给出
`openwar3/docs/melee-ai.md:243`「The difficulty spread」：
三档标签 `COMPUTER_NEWBIE` / `NORMAL` / `INSANE`（Easy/Normal/Insane），
common.ai 常量 `MELEE_NEWBIE=1` / `NORMAL=2` / `INSANE=3`；
Easy 全在脚本（`!= MELEE_NEWBIE` 守卫 40 处、rank>1 升级、第二/第三英雄、
塔、tier-2/3 生产、开局 `Sleep(240)` 与波间 `Sleep(60)`），
Insane 全在引擎（双倍采集在 deposit 结算、`AiPlayer.knows` 无视迷雾），
Normal 是两者缺席。
`openwar3/src/ai/casting.ts:44` 的 `CAST_PERIOD=0.5` 与
`openwar3/src/ai/plus/profile.ts` 的 `buildPeriod` / `armyPeriod` /
`castPeriod` / `defendDelay` 给出周期门形态，后者明确声明这些数值是
openwar3 自己的 tuning 而非参考数据。

本项目已有 `AIDifficulty`（NEWBIE/NORMAL/INSANE）与
`CBasePlayer.aiDifficulty`，但没有把三档差异落为只读档位。
本批新增 `CMeleeAIDifficultyProfile` 顶层类型与契约单测，
把「Easy 放弃项 / Insane 引擎项 / Normal 缺席」的分布形态
与 20 Hz tick 周期门落为可复算 Java 值对象，不持有仿真状态、
不引入随机源/墙钟/线程调度。

Milestone: 2027-01-01-openwar3-melee-ai-module（总 change，
进行中；本 change 沿用其派生契约与里程碑
2026-12-27-ability-completion-milestone 的 D1 台账口径、D4 验收链）。

## What Changes

- 新增 `CMeleeAIDifficultyProfile`（`core/src/.../simulation/ai/`）：
  按 `AIDifficulty` 给出只读档位（build/army/cast 周期 tick、
  升级上限、英雄上限、防御延迟、迷雾门、采集倍率），
  用 `if-else` 表达三档差异，不用 switch/lambda/嵌套类型。
- 新增 `CMeleeAIDifficultyProfileContractTest` 覆盖三档 getter、
  20 Hz 周期换算、确定性与「不作弊」口径。
- 同步两份中文文档，沿用 D4 验收链，完成后回写派生清单。
- 不改既有类的方法/字段/签名，不改 `abilityBehaviors` 配置、
  门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，
  不启用 `abilities_main`，不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `melee-ai-difficulty-profile`: 三档难度分布与 20 Hz 周期门的
  只读 Java 档位契约与派生验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化。 -->

## Impact

- 新增只读值对象，不触及 `CSimulation` 与 20 Hz 主循环；
  随机数仍用 `simulation.getSeededRandom()`、游戏状态仍只在渲染线程访问，
  不引入独立随机流、墙钟时间或线程调度。
- 档位数值按 20 Hz 固定步长换算与设计推断登记 `[待核]`，
  借鉴 `plus/profile.ts`「tuning 不是参考数据」的纪律，
  不声称与 War3 三档电脑数值一致。
- openwar3 为 MIT 只读参考（`AGENTS.md:144`），不复制 TS 源码、
  不引入依赖；冻结边界与远端同步口径沿用总 change。
