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
- [ ] 2.5 `2027-01-01-melee-ai-lan-slots`
  —— 联机槽位与共用可用性门契约。
  分区：新增槽位契约与契约单测。状态：待完成；本地提交 hash：待填。

## 3. 归档条件

- [ ] 3.1 派生清单 5 个子 change 全部完成、各自归档并同步主规格，
  状态与本地提交 hash 全部回写。
- [ ] 3.2 跑 `python tools/check_all.py`（16 项门禁 0 issues）、
  `openspec validate --all --strict` 与
  `openspec validate 2027-01-01-openwar3-melee-ai-module --strict`。
- [ ] 3.3 归档本总 change 并同步
  `openspec/specs/openwar3-melee-ai-module/spec.md`，
  做本地提交并报告 hash（明确**未推送**）。

## 4. 验收记录

（派生清单完成后填写：各子 change 的收敛与验收实测摘要、
剩余边界与越界发现。）

## Workflow follow-up

- 完整 melee AI 玩法等价性、Blizzard `.ai` 脚本策略与
  Computer+ tuning 数值按数据纪律登记为后续边界，
  由程序员手动决定远端同步时机。
