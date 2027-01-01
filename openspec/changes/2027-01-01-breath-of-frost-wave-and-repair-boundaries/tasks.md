# Tasks

## 1. 前置只读复核

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Ucs1`~`Ucs4` / `Nbf5` / `liq4` 语义行与 `useSpecific` / `data` / `type` 列、
  `ACbf` / `Aliq` 的 `comments` / `DataA1`~`DataE1` / `Area1` / `Rng1` /
  `Dur1` / `HeroDur1` / `BuffID1` / `targs1` 取值，
  并核对 `createLocationFromOffset` / `getAngleBetweenLocations` /
  `getUnitLocation` / `iterateUnitsInRangeOfLocationMatchingCondition` /
  `createTimedTickingBuff` / `periodicExecute` / `damageTarget` /
  `getTotalDamageDealt` / `disableWorkerAbilities` /
  `addTargetAllowed` 的实现语义与 `CAbilityRepair.innerCheckCanTarget` 接缝，
  复算缺口清单基线 265 行 / 110 个 code。
- [x] 1.3 只读复算三分台账、`warsmash.py audit-abilities` 输出、
  表现绑定 id 数与 `areaWaveAbilities.json` / `dataDrivenPassives.json`
  的语义行缺口清单，确认 `AreaWaveAbilitiesConfigurationTest` 的
  `range` / `damage` / `duration` 断言形状。

## 2. 接线批次

- [ ] 2.1 按 D3 给 `areaWaveAbilities.json` 的 `['ACbf']` 条目补
  第二段范围迭代，用 `createLocationFromOffset` + `getAbilityDataAsFloat C`
  接 `Ucs3`、`getAbilityDataAsFloat D` 接 `Ucs4`。
  验证：配置经 `AbilityBuilderGsonBuilder.create()` 解析成功，
  无 id 跨文件重复注册。
- [ ] 2.2 按 D3 给两段 iterate 的 `iterationActions` 追加
  `createTimedTickingBuff` + `addBuff`，用 `periodicExecute` +
  `damageTarget(getAbilityDataAsFloat E)` 接 `Nbf5`。
  验证：定向解析契约单测通过，形状断言覆盖数据字段与两段结构。
- [ ] 2.3 同步 `AreaWaveAbilitiesConfigurationTest` 的 `range` 断言口径
  与形状断言。验证：VM 定向 `--rerun-tasks` 为真绿，
  真红注入失败、还原后真绿。
- [ ] 2.4 只读复算三分计数、表现绑定 id 数与本文件缺口清单前后变化，
  跑 `python tools/warsmash.py audit-abilities` 确认
  `behavior_ids` 与 `todo` 口径不变。验证：前后计数写入验收记录。
- [ ] 2.5 行为变化时同步 `docs/explanation/ability-registration.md`，
  并把对照结论就地刷新到
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`
  （编号只增不重排），保持四向 See also 与链接有效。验证：文档链接门禁通过。

## 3. 集成验收

- [ ] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2027-01-01-breath-of-frost-wave-and-repair-boundaries --strict`
  与 `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [ ] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [ ] 3.3 执行地图加载冒烟：纯配置变化沿用既有产物，用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

（待实测后填写：本地提交 hash 与未推送声明、前置复核结论、接线形状与边界诊断、
单测真红真绿、台账与进度尺、本机与 VM 门禁 / openspec / 覆盖率实测、
地图加载冒烟、剩余边界与越界发现。）

## Workflow follow-up

- 归档本 change 并同步
  `openspec/specs/breath-of-frost-wave-and-repair-boundaries/spec.md`，
  由程序员手动决定远端同步时机。
