# Design

## Context

见 proposal.md 的 Why：openwar3 T4 参考检出可只读打开，
`docs/melee-ai.md` 与 `src/ai/` 给出三档难度、natives 库、
不作弊命令门、施法决策分层与四族策略表的形态；
本项目 `AIDifficulty` / `CBasePlayer` / `JassAIEnvironment` /
`Jass2.loadAI` 给出槽位与 JASS 线程底座。
`2026-12-27-ability-completion-milestone` 给出里程碑与派生契约先例，
`2027-01-01-openwar3-ability-dispatch-module`（已归档）给出
「总 change + 派生子 change + 统一验收链」的落地先例。

## Goals / Non-Goals

**Goals:** 固化 AI 模块总纲与派生契约，登记 5 个子 change；
规定引用形态、文件分区、验收链、回写与归档条件。
**Non-Goals:** 不新增生产 Java / 配置 / 门禁；不虚构通过结论、
不声称与 openwar3 或原版逐帧一致。

## Decisions

### D1 参考项目对照（矩阵 T4）

按 `docs/references/UPSTREAM.md` 矩阵 T4，逐条给出借鉴 / 不借鉴 /
许可理由与可核验锚：

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 三档难度分布 | `openwar3/docs/melee-ai.md:243`、`openwar3/src/ai/ids.ts` | Easy 脚本守卫 / Insane 引擎项 / Normal 缺席的分布形态与 `MELEE_NEWBIE=1`/`NORMAL=2`/`INSANE=3` 常量口径 | 不复制 Blizzard `.ai` 脚本；其脚本从玩家安装运行，openwar3 亦不转写 |
| natives 库与 build array | `openwar3/src/ai/aiPlayer.ts:246`、`openwar3/docs/melee-ai.md:53` | 「填表 → 一个循环按优先级读回」的分层形态 | 不复制 TS 源码；本项目按 abilitybuilder/JASS 底座实现 |
| 不作弊与共用命令门 | `openwar3/docs/melee-ai.md:548`、`openwar3/src/ai/aiPlayer.ts:64` | authority 侧驱动、决策经与人类同一 ownership/cost/tech/food 判定门 | 不照搬 `RtsController.execute` 线格式；`shared`/`server` 协议为准 |
| 决策分层与周期门 | `openwar3/src/ai/casting.ts:44`、`openwar3/src/ai/plus/profile.ts` | build/army/cast 三个 pass 与 `CAST_PERIOD=0.5` 的时钟形态 | profile 数值自述为 tuning 而非参考数据，按本项目可表达口径登记 `[待核]` |
| 四族端口与策略表 | `openwar3/src/ai/plus/races.ts` | 一族一张带权重的命名策略表形态 | 不复制其单位清单与权重；不引入 AMAI 源码 |
| 数据纪律 | `openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按资产/脚本口径取语义、不猜列、不发明数值 | 「study, don't lift」只读边界；README/docs 结论标 `[待核]` |

参考口径差：本机检出 HEAD `9eea70c3` 与 `UPSTREAM.md` 登记的
`2c779812` / 同级项目 `f66d2830` 不一致，按 `[待核]` 登记，
不据任一提交声称已全量对齐；本机路径不写进仓库文件。
`docs/porting/openwar3/00-索引.md` 的 03 篇目保持「待补」编号，
不臆造篇目内容。

### D2 分派层映射口径

| openwar3 | 本项目对应 | 口径 |
|---|---|---|
| `MELEE_NEWBIE/NORMAL/INSANE` | `AIDifficulty`（`core/.../simulation/ai/AIDifficulty.java`）与 `CBasePlayer.aiDifficulty` | 三档枚举已存在，档位语义由派生 change 落地 |
| `AiPlayer` + `AiHost.execute` | 新增 Java 顶层类型 + 既有 `CPlayer`/`CSimulation` 命令路径 | AI 与玩家共用可用性门，不改协议 |
| `ScriptAi`/`common.ai` | `JassAIEnvironment` / `Jass2.loadAI` / `WarsmashGdxMapScreen` 启动点 | JASS AI 线程底座保留，Java 决策层与其共存口径登记为取舍 |
| `CAST_PERIOD` / `buildPeriod` / `armyPeriod` | 20 Hz 步进的 tick 门（派生 change 落地） | 不引入独立随机流/墙钟/线程调度，随机数仍用 `simulation.getSeededRandom()` |
| Park–Miller 独立流 | 不复制 | 守本项目硬约束，登记取舍 |

三分台账 `112 + 205 + 97 = 414`、`behavior_ids=305`、
`todo=0`、表现绑定 52 / 302、骨架计数 90、
语义行缺口 245 行 / 107 个 code 为本轮基线，派生 change 不改这些口径。

### D3 派生契约与文件分区

每个子 change MUST：

1. proposal 显式写 `Milestone: 2027-01-01-openwar3-melee-ai-module`；
2. design 声明本批 Java 顶层类型、独占文件集合、语义来源、
   矩阵 T4 的「参考项目对照」小节与热更 Java 25 语法子集确认；
3. tasks 沿用里程碑 D4 验收链（本机门禁 → 本地提交 → VM 全量同步
   → 定向真红真绿 → `test --lite` / `build` / `verify --skip-build`
   → 地图冒烟 → 验收记录 → 归档同步主规格）；
4. 新增 Java 行必须有契约单测覆盖，通过覆盖率与变更行门禁；
5. 完成后回写本总 change `tasks.md` 的派生清单状态；
6. 不修改共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
   热更语法子集与 2000/200 有效行红线。

串行顺序与不相交分区：

| # | 子 change | 机制层 | 分区 |
|---|---|---|---|
| 1 | `2027-01-01-melee-ai-difficulty-profile` | 三档难度档位 | 新增 `CMeleeAIDifficultyProfile` 与契约单测 |
| 2 | `2027-01-01-melee-ai-race-ports` | 四族端口 | 新增端口类型与契约单测 |
| 3 | `2027-01-01-melee-ai-decision-layers` | 决策分层 / 周期门 | 新增决策类型与契约单测 |
| 4 | `2027-01-01-melee-ai-player-state` | AI 玩家状态 / 20 Hz 接线 | 新增 `CMeleeAIPlayer`、`JassAIEnvironment` 方法体与契约单测 |
| 5 | `2027-01-01-melee-ai-lan-slots` | 联机槽位 / 共用可用性门 | 新增槽位契约与契约单测 |

文档由各子 change 串行就地刷新，编号只增不重排；
共享行（`CODEBUDDY.md`、根 `build.gradle`、`settings.gradle`、
`.github/workflows/ci.yml`、`tools/check_all.py`）一律不动。

### D4 验收链与归档条件

沿用里程碑 D4：本机 `check_java_format.py --base origin/main` /
`check_openspec.py` / `check_all.py` /
`openspec validate <change> --strict` / `validate --all --strict` →
本地提交并报告 hash（明确**未推送**）→ VM 全量同步 →
定向单测真红真绿 → `test --lite` / `./gradlew build` /
`verify --skip-build` → 地图冒烟。含生产 Java 变化时按 VM 重编译
与覆盖率 / 变更行门禁实测。

**完成判据（分派层对齐口径）**：派生清单 5 个子 change 全部完成、
各自归档并同步主规格；派生清单状态全部回写；总纲规格与主规格一致；
16 项门禁与 `openspec validate --all --strict` 通过。
语义行缺口清单与完整 melee AI 玩法等价性按数据纪律登记为后续边界，
不以行数清零或「与 War3 三档电脑逐帧一致」作为归档条件。

## Risks / Trade-offs

- [参考检出与登记口径差] → D1 按 `[待核]` 登记，不臆造。
- [独立随机流冲突] → openwar3 AI 自带 Park–Miller 流是为避免推进
  其 `SimWorld.random()`；本项目守 `simulation.getSeededRandom()`、
  20 Hz 锁步与渲染线程状态所有权，不复制该独立流，登记取舍。
- [JASS 脚本 AI 与 Java 决策层共存] → 底座保留，接线形态由子 change 4
  明确登记，不改 `WarsmashConstants.AI_FILE_LIST` 与协议。
- [验证链成本] → 含生产 Java 变化，VM 重编译与门禁耗时如实记录。

## Migration Plan

无数据或配置迁移。顺序：总 change 四件套 → 5 个子 change 串行实现
与归档 → 派生清单状态回写 → 门禁与校验 → 归档总 change 并同步主规格。

## Architecture Principles Compliance

- **SRP**：总纲、派生契约、验收记录与归档条件各自独立成节，触及。
- **OCP**：以新增顶层类型扩展能力实现，不改 `CSimulation` 架构流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：派生 change 只经既有仿真链路与既有验收命令生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、
  渲染线程状态所有权或各文件版权头。
