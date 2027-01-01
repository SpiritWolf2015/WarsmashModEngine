# Proposal

## Why

总 change `2027-01-01-openwar3-melee-ai-module` 派生清单第 2 项是
「四族 AI 端口与不作弊策略表」。openwar3 只读取证：
`openwar3/src/ai/plus/races.ts:41` 给出 Computer+ 四族端口形态
（一族一张带权重的命名策略表，`PlusStrategy` 有 `tier`、
`weight`、`expandAt`、`expandAgainAt`）；`:52` 与 `:58` 明确
「AMAI 的形态是带权重的命名 build 表、每条自带扩张时钟，
数值是 openwar3 自己的 tuning」；`:794` 的
`rifles` 行给出 `weight: 26, expandAt: 240, expandAgainAt: 660`
的可核验示例。`openwar3/docs/melee-ai.md:53` 给出
「填表 → 一个循环按优先级读回」的 build array 分层形态。
本项目 `CRace`（`players/CRace.java`）以整数 id 承载四族，
`CRaceManager` 从资产装配；`AIDifficulty` 与
`CMeleeAIDifficultyProfile`（派生清单第 1 项）已给出档位，
但四族端口没有 Java 侧只读表达。
本批新增 `CMeleeAIRacePort` 顶层类型与契约单测，
把四族命名策略、权重、tier 与扩张时钟落为只读 Java 值对象，
不下命令、不改采集或结算、不引入随机源/墙钟/线程调度。

Milestone: 2027-01-01-openwar3-melee-ai-module（总 change，
进行中；本 change 沿用其派生契约与里程碑
2026-12-27-ability-completion-milestone 的 D1 台账口径、D4 验收链）。

## What Changes

- 新增 `CMeleeAIRacePort`（`core/src/.../simulation/ai/`）：
  静态 `forRace(CRace race)` 按 `race.ordinal()` 用 `if-else`
  返回四族端口；字段为 `CRace race` / `String strategyId` /
  `int tier` / `int weight` / `int expandAtTicks` /
  `int expandAgainTicks`，配 getter，无 setter、
  不持有 `CSimulation` / `CUnit` 引用。
- 新增 `CMeleeAIRacePortContractTest` 覆盖四族端口、
  权重 / tier / 扩张时钟换算、未知 ordinal 兜底与确定性。
- 同步两份中文文档，沿用 D4 验收链，完成后回写派生清单。
- 不改既有类的方法/字段/签名，不改 `abilityBehaviors` 配置、
  门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，
  不启用 `abilities_main`，不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `melee-ai-race-ports`: 四族命名策略端口与扩张时钟的
  只读 Java 档位契约与派生验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化。 -->

## Impact

- 新增只读值对象，不触及 `CSimulation` 与 20 Hz 主循环；
  随机数仍用 `simulation.getSeededRandom()`、游戏状态仍只在渲染线程访问。
- 权重 / tier / 扩张时钟按 20 Hz 固定步长换算（秒 × 20）
  并借鉴 `plus/races.ts:794` 的可核验示例，登记 `[待核]`，
  不声称与 War3 四族 AI 数值一致。
- openwar3 为 MIT 只读参考（`AGENTS.md:144`），不复制 TS 源码、
  不引入依赖、不引入 AMAI 源码；冻结边界与远端同步口径沿用总 change。
