# Proposal

## Why

`docs/references/UPSTREAM.md` 的 T4（电脑 AI / melee AI）矩阵把 openwar3
列为后续主参考，路径为 `docs/melee-ai.md`、`docs/computer-plus.md`、
`src/ai/`、`src/ai/plus/`、`src/ai/casting.ts`。本轮在其本机只读检出上
完成取证（HEAD `9eea70c3`，与 `UPSTREAM.md` 登记的固定提交存在口径差，
按 `[待核]` 登记，不据任一提交声称已全量对齐）：

- `openwar3/docs/melee-ai.md:243`「The difficulty spread」给出
  War3 三档电脑的**难度分布**：`COMPUTER_NEWBIE` / `NORMAL` / `INSANE`
  即 Easy / Normal / Insane，common.ai 常量 `MELEE_NEWBIE=1` /
  `MELEE_NORMAL=2` / `MELEE_INSANE=3`；Easy 全在脚本（40 处
  `MeleeDifficulty() != MELEE_NEWBIE` 守卫、升级/英雄/塔/开局
  `Sleep(240)`、波间 `Sleep(60)`），Insane 全在引擎（双倍采集在
  deposit 结算、无视战争迷雾），Normal 是两者的缺席。
- `openwar3/src/ai/aiPlayer.ts:246` 的 `AiPlayer` 是 natives 库与
  build array 引擎，`AiHost.execute(player, Command)`（`:64`）是
  AI 与人类点击共用的命令门；`bypassFog`（`:326`）、`knows`（`:365`）
  与 `setBuildAll` 的 Newbie 守卫（`:724`）是难度落地接缝。
- `openwar3/docs/melee-ai.md:548`「Where it runs, and why it cannot
  cheat」给出不作弊口径：authority 侧驱动，决策作为 `Command` 经
  同一 ownership/cost/tech/food 判定门；AI 不碰 `SimWorld.random()`。
- `openwar3/src/ai/casting.ts:44` 的 `CAST_PERIOD=0.5` 与
  `openwar3/src/ai/plus/profile.ts` 的 `buildPeriod` / `armyPeriod` /
  `castPeriod` / `defendDelay` 给出决策分层与周期门形态，
  后者明确声明这些数值是 openwar3 自己的 tuning 而非参考数据。
- `openwar3/src/ai/plus/races.ts` 给出四族端口与「一族一张带权重的
  命名策略表」形态。

本项目已有三档枚举 `AIDifficulty`（NEWBIE/NORMAL/INSANE）、
`CBasePlayer.aiDifficulty`、`JassAIEnvironment.startComputerPlayers()`
与 `Jass2.loadAI` 的 JASS 脚本 AI 线程底座，但**没有 Java 侧的
AI 决策逻辑**。因此需要新建一个**总 change**：把 openwar3 的
「三档难度分布 + 四族端口 + 不作弊共用命令门 + 施法决策分层」
映射为本项目的 Java 顶层类型与派生契约，并派生一组按原语/机制
划分的子 change，用 Java 重写实现局域网联机对战里的
简单/中等/令人发狂电脑 AI。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、
D2 派生契约形态与 D4 验收链，不回写已归档里程碑）。

## What Changes

- 固化总纲规格：三档难度档位、四族 AI 端口、AI 与玩家共用可用性门、
  施法目标决策分层、确定性随机与 20 Hz 步进边界。
- 给出派生契约：每个子 change 在 proposal 显式引用本总 change 的
  `Milestone`，在 design 声明本批 Java 顶层类型、独占文件集合、
  语义来源与矩阵 T4 的「参考项目对照」小节，在 tasks 沿用
  里程碑 D4 验收链，完成后回写本总 change 的派生清单状态。
- 登记 5 个按机制分层划分的子 change 与顺序依赖、不相交文件分区、
  完成判据与归档条件。
- 本 change 本身只交付四件套、派生契约与知识库结论，
  **不改生产 Java、不改 `abilityBehaviors` 配置、不改门禁与 CI**。
- 归档条件：派生清单 5 个子 change 全部完成并同步主规格、
  派生清单状态回写完毕、16 项门禁与 `openspec validate --all --strict`
  通过，才同步 `openspec/specs/openwar3-melee-ai-module/spec.md`
  并归档本总 change。

## Capabilities

### New Capabilities

- `openwar3-melee-ai-module`: openwar3 T4 形态到本项目三档
  melee AI 的 Java 顶层类型分层、派生契约、不相交分组与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载总纲契约。 -->

## Impact

- 触及 simulation / 锁步确定性：派生 change 新增 Java 顶层类型时
  必须保持 20 Hz 固定步长、随机数仍用 `simulation.getSeededRandom()`、
  游戏状态仍只在渲染线程访问；不引入独立随机流、墙钟时间或线程调度。
  openwar3 的 AI 自带 Park–Miller 流（`docs/melee-ai.md:548`）是为避免
  推进其 `SimWorld.random()` 流，本项目按自身硬约束不复制该独立流，
  登记为取舍而非对齐结论。
- 局域网联机：`shared` / `server` 自有协议为准，不照搬 openwar3
  的 `RtsController` 线格式，不改 CI 与权限配置。
- 支持的 War3 资产版本：难度标签与常量来自 1.27a 资产与
  `common.ai` 脚本口径，不假设 1.33+ 模型格式或 Lua。
- 许可与来源边界：openwar3 为 MIT 只读参考（`AGENTS.md:144` 的
  "Warsmash: study, don't lift"），本项目 AGPL-3.0 下只借鉴行为描述、
  分层与数据纪律，**不复制 TS 源码、不引入依赖、不作子模块**。
- 冻结边界：不新增 `tools/checks/check_*.py`、不改 `check_all.py`
  自动发现与 16 项门禁数量 / 8 评审维度 / CI 步骤 / AOT 元数据 /
  依赖版本线 / 热更语法子集与 2000/200 有效行红线；不启用
  `abilities_main`；资产脚本、临时 ini 与运行日志不入库；
  远端同步仍归程序员手动。
