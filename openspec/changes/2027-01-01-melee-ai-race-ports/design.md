# Design

## Context

见 proposal.md 的 Why：派生清单第 2 项把 openwar3 四族端口形态
落为本项目 Java 只读值对象。
`core/src/.../players/CRace.java` 给出整数 id 与 `ordinal()`，
`CRaceManager` 从资产装配；`CMeleeAIDifficultyProfile` 给出
20 Hz tick 换算与只读值对象的先例，
`JassAIEnvironmentStartupTest` 给出确定性契约单测先例。

## Goals / Non-Goals

**Goals:** 新增四族只读端口与契约单测；沿用 D4 验收链。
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
| 新增 Java（1） | `core/src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/ai/CMeleeAIRacePort.java` |
| 新增单测（1） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/ai/CMeleeAIRacePortContractTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

与派生清单其余子 change 分区不相交；共享行一律不动。

### D3 端口形状

`CMeleeAIRacePort` 为 `final` 顶层类，私有 `final` 字段与
getter，`forRace(final CRace race)` 用 `if-else` 按
`race.ordinal()`（0..3）构造端口，未知 ordinal 兜底为
human 端口并登记为取舍；不用 switch / lambda / 嵌套类型。

扩张时钟按 20 Hz（秒 × 20）换算：

| ordinal | 族 | strategyId | tier | weight | expandAt 秒 | expandAgain 秒 |
|---|---|---|---|---|---|---|
| 0 | human | `rifles` | 2 | 26 | 240 | 660 |
| 1 | orc | `raiders` | 2 | 24 | 600 | 900 |
| 2 | undead | `fiends` | 2 | 22 | 300 | 720 |
| 3 | nightelf | `lore` | 2 | 20 | 150 | 600 |

`rifles` 行取自 `openwar3/src/ai/plus/races.ts:794` 的可核验
示例；orc 10 分钟与 nightelf 2.5 分钟扩张取自
`plus/races.ts:52` 的 AMAI 形态叙述；其余权重与时钟为
本项目 tuning，登记 `[待核]`。端口只读、不下命令，
「AI 与玩家共用可用性门」由派生清单后续子 change 承接。

### D4 参考项目对照（矩阵 T4）

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 四族端口与策略表 | `openwar3/src/ai/plus/races.ts:41`、`:175` | 一族一张带权重命名策略表、`PlusStrategy` 字段形态 | 不复制单位清单与权重集合 |
| 扩张时钟形态 | `openwar3/src/ai/plus/races.ts:52`、`:794` | 每条策略自带扩张时钟、可核验示例数值 | 自述为 tuning，标 `[待核]` |
| build array 分层 | `openwar3/docs/melee-ai.md:53` | 填表 → 一个循环优先级读回 | 不复制 Blizzard `.ai` 脚本 |
| 不作弊命令门 | `openwar3/docs/melee-ai.md:548` | AI 与人类共用 ownership/cost/tech/food 判定门 | 不照搬 `RtsController.execute` 线格式 |
| 数据纪律 | `openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按资产口径取语义、不猜列 | 「study, don't lift」只读边界 |

结论落回对照文档既有篇目，编号只增不重排。

### D5 验收链

沿用总 change 派生契约 / 里程碑 D4：本机门禁 → 本地提交 →
VM 全量同步 → 定向真红真绿 → `test --lite` / `build` /
`verify --skip-build` → 地图冒烟 → 验收记录 → 归档同步主规格 →
回写派生清单。含生产 Java 变化时按 VM 重编译与覆盖率 / 变更行
门禁实测；只报实测。

## Risks / Trade-offs

- [权重与时钟推断] → D3 标 `[待核]`，不下命令、不改结算。
- [CRace ordinal 口径] → 用既有 `CRace.ordinal()`，
  未知 ordinal 兜底登记取舍。

## Migration Plan

四件套 → 新增 Java 与契约单测、文档 → D4 验收链 → 验收记录 → 归档回写。

## Architecture Principles Compliance

- **SRP** 触及（只读端口）；**OCP** 以新增顶层类型扩展，触及；
  **LSP** / **DIP** / **ISP** 未触及；**LoD** / **CARP** 触及。
- 原则不用于放宽 Java 门禁、20 Hz 锁步确定性、
  渲染线程状态所有权或版权头。
