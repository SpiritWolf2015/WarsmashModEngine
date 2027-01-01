# Tasks

## 1. 前置只读复核

- [x] 1.1 按总 change 派生契约新建四件套（proposal 引用 Milestone，
  design 含 T4 对照，tasks 沿用 D4 验收链，spec delta 写 `## Purpose`）。
- [x] 1.2 只读复核 `JassAIEnvironment` / `WarsmashGdxMapScreen`
  启动链、`CSimulation.getSeededRandom()` 与 20 Hz `update()`、
  `JassAIEnvironmentStartupTest` 与台账基线
  245 行 / 107 个 code。

## 2. 实现

- [ ] 2.1 新增 `CMeleeAIPlayer` 控制器与 tick 周期门决策计数。
- [ ] 2.2 在 `JassAIEnvironment.startAI(...)` 按槽位登记控制器
  并提供只读诊断 getter。
- [ ] 2.3 新增 `CMeleeAIPlayerStartupContractTest` 覆盖电脑槽位、
  档位 / 端口 / 决策、去重、确定性与「不抽取播种随机流」。
- [ ] 2.4 同步两份中文文档（编号只增不重排）。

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

- 派生清单一项为 `2027-01-01-melee-ai-lan-slots`。
