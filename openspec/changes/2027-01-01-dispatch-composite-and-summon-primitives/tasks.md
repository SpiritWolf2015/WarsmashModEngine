# Tasks

## 1. 前置只读复核

- [x] 1.1 按总 change 派生契约新建四件套（proposal 引用 Milestone，
  design 含 T2 对照，tasks 沿用 D4 验收链，spec delta 写 `## Purpose`）。
- [x] 1.2 在 VM 上以 1.27a 资产复核 `ANin` / `AUin` 的
  `Uin1` 语义与 `DataA1` / `Area1` 取值，核对既有形状与
  `ComplexSummonsConfigurationTest` 断言、台账基线
  247 行 / 107 个 code。

## 2. 接线批次

- [ ] 2.1 给 `['ANin','AUin']` 的 `onEndCasting` 追加
  `iterateUnitsInRangeOfLocationMatchingCondition` 与
  `damageTarget(getAbilityDataAsFloat A)`，接两 code 的 `Uin1`。
- [ ] 2.2 同步 `ComplexSummonsConfigurationTest` 的形状与
  `dataField A` 断言，同步两份中文文档（编号只增不重排）。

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

- 派生清单 5 项全部完成后归档总 change。
