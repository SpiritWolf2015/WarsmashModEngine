# Tasks

## 1. 前置只读复核

- [x] 1.1 按总 change 派生契约新建四件套（proposal 引用 Milestone，
  design 含 T4 对照，tasks 沿用 D4 验收链，spec delta 写 `## Purpose`）。
- [x] 1.2 只读复核 `openwar3/src/ai/casting.ts`、
  `src/ai/plus/targeting.ts` / `profile.ts` 的决策分层形态、
  `CMeleeAIDifficultyProfile` 周期 tick 与台账基线
  245 行 / 107 个 code。

## 2. 实现

- [ ] 2.1 新增 `CMeleeAIDecision` 三 pass 周期门与瞄准层级。
- [ ] 2.2 新增 `CMeleeAIDecisionContractTest` 覆盖周期门、
  层级映射、AoE 门槛与确定性。
- [ ] 2.3 同步两份中文文档（编号只增不重排）。

## 3. 集成验收

- [ ] 3.1 本机跑 `check_java_format.py --base origin/main` /
  `check_openspec.py` / `check_all.py` /
  `openspec validate <change> --strict` / `validate --all --strict`，
  做本地提交并报告 hash（明确**未推送**）。
- [ ] 3.2 VM 全量同步、定向单测真红真绿、
  `test --lite` / `build` / `verify --skip-build`、地图冒烟，
  报告实测输出（重负载一律在 VM）。
- [ ] 3.3 补齐验收记录，归档并同步主规格，
  回写总 change 派生清单，做本地提交并报告 hash（未推送）。

## 4. 验收记录

（待实测后填写。）

## Workflow follow-up

- 派生清单一项为 `2027-01-01-melee-ai-player-state`。
