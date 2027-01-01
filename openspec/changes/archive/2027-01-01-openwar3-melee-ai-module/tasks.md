# Tasks

## 1. 总纲与派生契约

- [x] 1.1 新建本总 change 四件套：proposal 引用已归档里程碑
  `2026-12-27-ability-completion-milestone`，design 声明分派层映射、
  派生契约、不相交文件分区与矩阵 T4 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 只读复核 openwar3 T4 参考检出（`docs/melee-ai.md`、
  `docs/computer-plus.md`、`src/ai/`、`src/ai/plus/`）、
  `warsmash.py audit-abilities` 口径、三分台账、
  配置 id / 表现绑定计数与剩余语义行缺口清单，
  核对 `CAbilityData` 三路装配、`AIDifficulty` 三档、
  `CBasePlayer` / `JassAIEnvironment` / `Jass2.loadAI` 底座。
- [x] 1.3 登记 5 个按机制层划分的派生子 change、
  串行顺序、不相交文件分区、完成判据与归档条件。

## 2. 派生清单（串行，完成后回写状态）

- [x] 2.1 `2027-01-01-melee-ai-difficulty-profile`
  —— 三档难度档位与槽位注册表契约。
  分区：新增 `CMeleeAIDifficultyProfile` 与契约单测。
  状态：已完成并归档同步主规格；本地提交 hash：`c2f7df57` /
  `dbcddf4b`，均未推送；新 Java 文件变更行覆盖 34/34 (100%)。
- [x] 2.2 `2027-01-01-melee-ai-race-ports`
  —— 四族 AI 端口与不作弊策略表。
  分区：新增 `CMeleeAIRacePort` 与契约单测。
  状态：已完成并归档同步主规格；本地提交 hash：`38d6fa72` /
  `28f21abd`，均未推送；新 Java 文件变更行覆盖 24/24 (100%)。
- [x] 2.3 `2027-01-01-melee-ai-decision-layers`
  —— 施法目标决策分层与周期门。
  分区：新增 `CMeleeAIDecision` 与契约单测。
  状态：已完成并归档同步主规格；本地提交 hash：`a307d0e8` /
  `acf2da67`，均未推送；新 Java 文件变更行覆盖 15/15 (100%)。
- [x] 2.4 `2027-01-01-melee-ai-player-state`
  —— AI 玩家状态与 20 Hz 步进接线。
  分区：新增 `CMeleeAIPlayer`、`JassAIEnvironment` 方法体与契约单测。
  状态：已完成并归档同步主规格；本地提交 hash：`eb068c43` /
  `7aae5e7d`，均未推送；新 Java 文件变更行覆盖 18/18 (100%)。
- [x] 2.5 `2027-01-01-melee-ai-lan-slots`
  —— 联机槽位与共用可用性门契约。
  分区：新增 `CMeleeAILanSlot` 与契约单测。
  状态：已完成并归档同步主规格；本地提交 hash：`fce12e9e` /
  `de405211`，均未推送；新 Java 文件变更行覆盖 14/14 (100%)。

## 3. 归档条件

- [x] 3.1 派生清单 5 个子 change 全部完成、各自归档并同步主规格，
  状态与本地提交 hash 全部回写。
- [x] 3.2 跑 `python tools/check_all.py`（16 项门禁 0 issues）、
  `openspec validate --all --strict` 与
  `openspec validate 2027-01-01-openwar3-melee-ai-module --strict`。
- [x] 3.3 归档本总 change 并同步
  `openspec/specs/openwar3-melee-ai-module/spec.md`，
  做本地提交并报告 hash（明确**未推送**）。

## 4. 验收记录

### 派生清单完成情况（2027-01-01，本机与 VM 实测）

| # | 子 change | 机制层 | 新增 Java 顶层类型 | 覆盖率 | 归档 |
|---|---|---|---|---|---|
| 1 | `melee-ai-difficulty-profile` | 三档难度档位 | `CMeleeAIDifficultyProfile` | 34/34 (100%) | 已同步主规格 |
| 2 | `melee-ai-race-ports` | 四族端口 | `CMeleeAIRacePort` | 24/24 (100%) | 已同步主规格 |
| 3 | `melee-ai-decision-layers` | 决策分层 / 周期门 | `CMeleeAIDecision` | 15/15 (100%) | 已同步主规格 |
| 4 | `melee-ai-player-state` | AI 玩家状态 / 启动链接线 | `CMeleeAIPlayer` + `JassAIEnvironment` 接线 | 18/18 (100%) | 已同步主规格 |
| 5 | `melee-ai-lan-slots` | 联机槽位 / 共用可用性门 | `CMeleeAILanSlot` | 14/14 (100%) | 已同步主规格 |

五个子 change 串行完成，各自独立走完总 change 派生契约 /
里程碑 D4 验收链：本机 16 项门禁 0 issues、
增量 Java 格式与热更形状门禁通过、
`openspec validate --all --strict` 通过；
VM 全量同步、定向单测真红真绿（真红注入均造成
`:core:test` failing tests、还原后真绿）、
`warsmash.py test --lite` / `./gradlew build` /
`warsmash.py verify --skip-build` 三步退出码均 0，
最终变更行门禁 `TOTAL 214/217 (98.62%)`、
`OK: changed-line gate passed`、
`audit-abilities` 口径不变；
地图加载冒烟命中 `WarsmashGdxMapScreen - Loaded`，
其中两批 `OK: playtest log assertions passed`（`PLAY_EXIT=0`），
个别批次复现既有 `orderIdString` 空值 `JassException`，
一次 GraalVM native 超时后同配置复跑命中 `Loaded`，
全部如实记录、不虚构通过结论。
`CMeleeAIPlayerStartupContractTest` 另以
`new Random(42).nextInt()` 比对断言 AI 决策不抽取播种随机流。

### 参考项目对照与口径差

- T4 参考检出（本机只读检出 HEAD `9eea70c3`）给出可核验锚：
  `docs/melee-ai.md:243` 三档分布、`:398` 地图发牌、
  `:548` 不作弊与随机流口径；`src/ai/aiPlayer.ts:246`、
  `:64` natives 库与共用命令门；`src/ai/casting.ts:44`
  `CAST_PERIOD=0.5`；`src/ai/plus/races.ts:41`、`:175`、`:794`
  四族策略表；`src/ai/plus/profile.ts` / `targeting.ts`
  决策分层与 tuning 纪律。
- 与 `UPSTREAM.md` 登记的 `2c779812` / 同级项目
  `f66d2830` 口径差按 `[待核]` 登记，
  `docs/porting/openwar3/00-索引.md` 的 03 篇目保持「待补」，
  不臆造篇目内容，不复制 TS 源码、不引入依赖。
- 未复制 openwar3 的独立 Park–Miller 流：本项目守
  `simulation.getSeededRandom()`、20 Hz 锁步与渲染线程状态所有权。

### 台账与进度尺

三分台账 `112 / 212 / 90 = 414`、`behavior_ids=305`、
`todo=0`、表现绑定 52 / 302、骨架计数 90、
语义行缺口 245 行 / 107 个 code 全程不变；
`abilityBehaviors` 配置、`shared` / `server` 协议、
`CSimulation.update()` 主循环与门禁 / CI 未改。

### 剩余边界（不作为本总 change 归档条件）

- 完整 `Command` 门接入与 `CSimulation.update()` 主循环驱动；
  Blizzard `.ai` 四族脚本策略、`CAST_RULES` 施法规则表与
  Computer+ tuning 数值；采集双倍与迷雾门结算改动。
- 245 行 / 107 个 code 的语义行缺口与
  「与 War3 三档电脑逐帧一致」的玩法等价性，
  按数据纪律登记为后续边界，不冒充完整实现。

### 越界发现

无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
热更语法子集与 2000/200 有效行红线均未改，
未新增 `tools/checks/check_*.py`，未执行任何远端同步命令。

## Workflow follow-up

- 完整 melee AI 玩法等价性、Blizzard `.ai` 脚本策略与
  Computer+ tuning 数值按数据纪律登记为后续边界，
  由程序员手动决定远端同步时机。
