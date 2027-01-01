# Tasks

## 1. 前置只读复核

- [x] 1.1 按总 change 派生契约新建四件套（proposal 引用 Milestone，
  design 含 T2 对照，tasks 沿用 D4 验收链，spec delta 写 `## Purpose`）。
- [x] 1.2 在 VM 上以 1.27a 资产复核 `Amfl` 的 `mfl1`~`mfl6`
  语义与 `DataA1`~`DataF1` 取值，核对既有形状、
  `ChannelAbilitiesConfigurationTest` 断言与台账基线
  253 行 / 107 个 code。

## 2. 接线批次

- [ ] 2.1 把 `Amfl` 的 `delaySeconds` 换成 `getAbilityDataAsFloat E`
  接 `mfl5`，并把 `damageTarget` 改为 `isUnitHero` 分支的
  `fMin` 上限形式接 `mfl3` / `mfl4`。
- [ ] 2.2 同步 `ChannelAbilitiesConfigurationTest` 的 `damage`
  断言口径与形状断言。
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

- 派生清单一项为 `2027-01-01-dispatch-state-and-control-primitives`。
