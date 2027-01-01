# Design

## Context

见 proposal.md 的 Why：派生清单第 3 项把 openwar3 决策分层
落为本项目 Java 只读值对象。
`CMeleeAIDifficultyProfile` 给出 20 Hz 周期 tick，
`openwar3/src/ai/plus/targeting.ts` 与 `casting.ts` 给出
瞄准层级与 AoE 门槛形态，
`JassAIEnvironmentStartupTest` 给出确定性契约单测先例。

## Goals / Non-Goals

**Goals:** 新增决策分层与契约单测；沿用 D4 验收链。
**Non-Goals:** 不改既有类签名 / 门禁 / CI / 台账口径；
不虚构通过结论、不声称与 openwar3 或原版数值一致。

## Decisions

### D1 code 集合与台账口径

本批不接具体资产 code，只读复核全局台账：
三分台账 `112 + 205 + 97 = 414`、`behavior_ids=305`、
配置 id 302、表现绑定 52 / 302、骨架计数 90、
语义行缺口 245 行 / 107 个 code 不变。

### D2 文件集合

| 类别 | 文件 |
|---|---|
| 新增 Java（1） | `core/src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/ai/CMeleeAIDecision.java` |
| 新增单测（1） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/ai/CMeleeAIDecisionContractTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

与派生清单其余子 change 分区不相交；共享行一律不动。

### D3 决策形状

`CMeleeAIDecision` 为 `final` 顶层类，构造参数
`CMeleeAIDifficultyProfile profile`，私有 `final` 字段
`getProfile()` / `shouldRunBuildPass` / `shouldRunArmyPass` /
`shouldRunCastPass` / `getTargetingTier` /
`getAreaSpellMinTargets`，不用 switch / lambda / 嵌套类型。

- 三 pass 周期门：`gameTurnTick % profile.getBuildPeriodTicks() == 0`
  （army / cast 同理），整数模运算、无独立随机流。
- 瞄准层级 `getTargetingTier()`：NEWBIE → 0（naive）、
  NORMAL → 1（sound）、INSANE → 2（expert），用 `if-else`；
  与 `plus/profile.ts` 的 `castTargeting` 形态对应。
- `getAreaSpellMinTargets()` 返回 2，取自 `casting.ts`
  「至少 2 到 3 单位」门槛的保守端，登记 `[待核]`。

`[取舍]` 本批只做周期门与层级读数，不下命令、
不改 `CSimulation.update()`；`CAST_PERIOD=0.5` 由
`CMeleeAIDifficultyProfile` 的 10 tick 承载，
随机数仍用 `simulation.getSeededRandom()`（由后续子 change
传入），不复制 openwar3 的独立 Park–Miller 流。

### D4 参考项目对照（矩阵 T4）

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 施法周期门 | `openwar3/src/ai/casting.ts:44` | `CAST_PERIOD=0.5` 与独立 cast pass 时钟 | 不复制 `CAST_RULES` 规则表 |
| 瞄准分层 | `openwar3/src/ai/plus/targeting.ts`、`openwar3/src/ai/plus/profile.ts` | 一条 ladder 两个 caller、naive/sound/expert 层级形态 | tuning 数值标 `[待核]` |
| AoE 门槛 | `openwar3/src/ai/casting.ts:75` | 至少 2 到 3 单位的群体门槛 | 取保守端，登记取舍 |
| 不作弊 / 确定性 | `openwar3/docs/melee-ai.md:548` | 决策经共用命令门、不碰世界随机流 | 不复制独立 Park–Miller 流 |
| 数据纪律 | `openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按资产口径取语义、不猜列 | 「study, don't lift」只读边界 |

结论落回对照文档既有篇目，编号只增不重排。

### D5 验收链

沿用总 change 派生契约 / 里程碑 D4：本机门禁 → 本地提交 →
VM 全量同步 → 定向真红真绿 → `test --lite` / `build` /
`verify --skip-build` → 地图冒烟 → 验收记录 → 归档同步主规格 →
回写派生清单。含生产 Java 变化时按 VM 重编译与覆盖率 / 变更行
门禁实测；只报实测。

## Risks / Trade-offs

- [层级与门槛推断] → D3 标 `[待核]`，不下命令、不改结算。
- [周期模运算] → 用整数 tick 与既有档位，不改 20 Hz 步进。

## Migration Plan

四件套 → 新增 Java 与契约单测、文档 → D4 验收链 → 验收记录 → 归档回写。

## Architecture Principles Compliance

- **SRP** 触及（只读决策分层）；**OCP** 以新增顶层类型扩展，触及；
  **LSP** / **DIP** / **ISP** 未触及；**LoD** / **CARP** 触及。
- 原则不用于放宽 Java 门禁、20 Hz 锁步确定性、
  渲染线程状态所有权或版权头。
