# Design

## Context

见 proposal.md 的 Why：派生清单第 4 项把前三项只读类型
组合成 AI 玩家状态并接入既有电脑槽位启动链。
`JassAIEnvironment` 的 `startComputerPlayers()` / `startAI()`
与 `startedPlayers` 去重、`getAIDifficulty()` 难度映射，
`WarsmashGdxMapScreen` 的启动点，
`JassAIEnvironmentStartupTest` 的确定性序列契约先例，
以及 `CSimulation.getSeededRandom()` / `update()` 的 20 Hz 口径
共同构成本批底座。

## Goals / Non-Goals

**Goals:** 新增 AI 玩家控制器与真实启动链接线、契约单测；
沿用 D4 验收链。
**Non-Goals:** 不改 `CSimulation.update()` / 协议 / 门禁 / CI /
台账口径；不虚构通过结论、不声称与 openwar3 或原版玩法一致。

## Decisions

### D1 code 集合与台账口径

本批不接具体资产 code，只读复核全局台账：
三分台账 `112 + 205 + 97 = 414`、`behavior_ids=305`、
配置 id 302、表现绑定 52 / 302、骨架计数 90、
语义行缺口 245 行 / 107 个 code 不变。

### D2 文件集合

| 类别 | 文件 |
|---|---|
| 新增 Java（1） | `core/src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/ai/CMeleeAIPlayer.java` |
| 接线（1） | `core/src/com/etheller/warsmash/parsers/jass/JassAIEnvironment.java`（字段与 `startAI` 方法体） |
| 新增单测（1） | `core/test/com/etheller/warsmash/parsers/jass/CMeleeAIPlayerStartupContractTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

与派生清单其余子 change 分区不相交；共享行一律不动。

### D3 控制器与接线形状

`CMeleeAIPlayer` 为 `final` 顶层类，构造
`(int playerIndex, AIDifficulty difficulty)` 组装
`CMeleeAIDifficultyProfile` / `CMeleeAIRacePort`（按
`new CRace(1)` human 端口兜底）/ `CMeleeAIDecision`；
`onTick(final int gameTurnTick, final Random seededRandom)`
在任一 pass 周期门命中时累计 `decisions` 并返回 true，
**不调用 `seededRandom`**（守世界随机流口径，参数供后续
命令门接入使用），配只读 getter。

`JassAIEnvironment` 新增
`private final Map<Integer, CMeleeAIPlayer> meleeAIPlayers = new HashMap<>();`，
在 `startAI(...)` 的 `startedPlayers.add(playerIndex)` 成功后
`put(playerIndex, new CMeleeAIPlayer(playerIndex, getAIDifficulty(playerIndex)))`，
并提供 `getMeleeAIPlayers()` 返回
`Collections.unmodifiableMap(...)` 只读诊断；
JASS `InitAI` 线程排队、日志与 `getAIDifficulty` 兜底不变。

`[取舍]` Java 控制器与 JASS AI 线程共存、不下命令；
完整 `Command` 门接入与 `CSimulation.update()` 驱动
登记为后续边界。新增字段与方法属日常停服更新范围，
不改 `CSimulation` 类 schema 与热更语法子集。

### D4 参考项目对照（矩阵 T4）

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| authority 侧与不作弊 | `openwar3/docs/melee-ai.md:548` | 决策经共用命令门、不碰世界随机流 | 不复制独立 Park–Miller 流 |
| natives 库与共用门 | `openwar3/src/ai/aiPlayer.ts:246`、`:64` | `AiPlayer` + `AiHost.execute` 分层 | 不照搬 `RtsController` 线格式 |
| 20 Hz 决策时钟 | `openwar3/src/ai/casting.ts:44` | 独立 pass 时钟形态 | 不改本项目 `CSimulation.update()` |
| 槽位与难度 | `openwar3/docs/melee-ai.md:243` | 三档常量口径 | 不复制 `.ai` 脚本 |
| 数据纪律 | `openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按资产口径取语义、不猜列 | 「study, don't lift」只读边界 |

结论落回对照文档既有篇目，编号只增不重排。

### D5 验收链

沿用总 change 派生契约 / 里程碑 D4：本机门禁 → 本地提交 →
VM 全量同步 → 定向真红真绿 → `test --lite` / `build` /
`verify --skip-build` → 地图冒烟 → 验收记录 → 归档同步主规格 →
回写派生清单。含生产 Java 变化时按 VM 重编译与覆盖率 / 变更行
门禁实测；只报实测。

## Risks / Trade-offs

- [既有类新增字段] → 只改 `JassAIEnvironment` 字段与
  `startAI` 方法体，不改类 schema 之外内容，
  增量格式门禁按「改动到哪个文件就收敛哪个文件」处理。
- [随机流口径] → `onTick` 接受播种流但不抽取，
  契约单测断言随机流未被推进。

## Migration Plan

四件套 → 新增 Java / 接线 / 单测 / 文档 →
D4 验收链 → 验收记录 → 归档回写。

## Architecture Principles Compliance

- **SRP** 触及（控制器与启动链分离）；**OCP** 以新增顶层类型
  与既有方法体接线扩展，触及；**LSP** / **DIP** / **ISP** 未触及；
  **LoD** / **CARP** 触及。
- 原则不用于放宽 Java 门禁、20 Hz 锁步确定性、
  渲染线程状态所有权或版权头。
