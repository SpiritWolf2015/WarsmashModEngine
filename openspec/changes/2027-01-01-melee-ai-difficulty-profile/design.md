# Design

## Context

见 proposal.md 的 Why：派生清单第 1 项把 openwar3 三档难度分布
落为本项目 Java 只读档位。
`core/src/.../simulation/ai/AIDifficulty.java` 已有三档枚举，
`JassAIEnvironmentStartupTest` 给出「难度映射 + 确定性序列」的
契约单测先例，`WarsmashConstants.SIMULATION_STEP_TIME`（0.05 秒）
给出 20 Hz 固定步长换算基准。

## Goals / Non-Goals

**Goals:** 新增只读档位与契约单测；沿用 D4 验收链。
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
| 新增 Java（1） | `core/src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/ai/CMeleeAIDifficultyProfile.java` |
| 新增单测（1） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/ai/CMeleeAIDifficultyProfileContractTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

与派生清单其余子 change 分区不相交；共享行一律不动。

### D3 档位形状

`CMeleeAIDifficultyProfile` 为 `final` 顶层类，构造参数
`AIDifficulty difficulty`，私有 `final` 字段：
`buildPeriodTicks` / `armyPeriodTicks` / `castPeriodTicks` /
`maxUpgradeRank` / `maxHeroCount` / `defendDelayTicks` /
`bypassFog` / `harvestBonus`，配 getter，不写 setter、
不持有 `CSimulation` / `CUnit` 引用。

按 20 Hz 固定步长（1 秒 = 20 tick）换算：
`castPeriodTicks=10`（`CAST_PERIOD=0.5`）、
`armyPeriodTicks=20`（1s attack pass）、
`buildPeriodTicks=40`（2s build pass）为三档共用；
Newbie 另把 `buildPeriodTicks` 放大到 `Sleep(60)` 波间
对应的 1200 tick、开局 `Sleep(240)` 由 `defendDelayTicks` 承载。

三档差异（`if-else`，不用 switch）：

| 档 | maxUpgradeRank | maxHeroCount | bypassFog | harvestBonus | defendDelayTicks |
|---|---|---|---|---|---|
| NEWBIE | 1 | 1 | false | 1 | 4800（240 秒） |
| NORMAL | 3 | 3 | false | 1 | 40 |
| INSANE | 3 | 3 | true | 2 | 40 |

`[取舍]` 除 `CAST_PERIOD=0.5` 与 common.ai 的 `Sleep(240)` /
`Sleep(60)` 形态外，档位数值均按本项目 20 Hz 口径与设计推断
得出，登记 `[待核]`，借鉴 `openwar3/src/ai/plus/profile.ts`
自述「数值是 tuning 而非参考数据」的纪律；
`bypassFog` / `harvestBonus` 只作为档位读数，
不在本批改采集或迷雾结算。

### D4 参考项目对照（矩阵 T4）

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 三档难度分布 | `openwar3/docs/melee-ai.md:243`、`openwar3/src/ai/ids.ts` | Easy 脚本守卫 / Insane 引擎项 / Normal 缺席形态 | 不复制 Blizzard `.ai` 脚本 |
| 周期门 | `openwar3/src/ai/casting.ts:44`、`openwar3/src/ai/plus/profile.ts` | `CAST_PERIOD=0.5` 与 build/army/cast 分层 | tuning 数值标 `[待核]`，不冒充参考数据 |
| 不作弊 / 迷雾门 | `openwar3/src/ai/aiPlayer.ts:326`、`openwar3/docs/melee-ai.md:548` | `bypassFog` 与共用命令门口径 | 不照搬 `RtsController` 线格式 |
| 数据纪律 | `openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按资产/脚本口径取语义、不猜列 | 「study, don't lift」只读边界 |

结论落回对照文档既有篇目，编号只增不重排。

### D5 验收链

沿用总 change 派生契约 / 里程碑 D4：本机门禁 → 本地提交 →
VM 全量同步 → 定向真红真绿 → `test --lite` / `build` /
`verify --skip-build` → 地图冒烟 → 验收记录 → 归档同步主规格 →
回写派生清单。含生产 Java 变化时按 VM 重编译与覆盖率 / 变更行
门禁实测；只报实测。

## Risks / Trade-offs

- [档位数值推断] → D3 明确标 `[待核]`，不改仿真结算。
- [Java 门禁] → 一文件一顶层类型、TAB 缩进、中文注释、
  无 lambda / 方法引用 / switch / 嵌套类型，
  H1/H2/H3/H4 与 2000/200 有效行红线不变。

## Migration Plan

四件套 → 新增 Java 与契约单测、文档 → D4 验收链 → 验收记录 → 归档回写。

## Architecture Principles Compliance

- **SRP** 触及（只读档位）；**OCP** 以新增顶层类型扩展，不改既有类，触及；
  **LSP** / **DIP** / **ISP** 未触及；**LoD** / **CARP** 触及。
- 原则不用于放宽 Java 门禁、20 Hz 锁步确定性、
  渲染线程状态所有权或版权头。
