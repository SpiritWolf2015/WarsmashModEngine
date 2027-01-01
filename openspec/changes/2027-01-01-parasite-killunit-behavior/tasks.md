# Tasks

## 1. 前置只读复核

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Poi1`~`Poi4` / `Npa5` 的 `useSpecific` / `data` / `type` 列、
  `ANpa` 的 `comments` / `DataA1`~`DataE1` / `UnitID1` / `BuffID1` /
  `Dur1` / `Cast1` / `targs1` 与 `WESTRING_UE_STACKFLAGS_*` 标签顺序，
  并核对 `createTimedTickingBuff` / `createDeathReplacementEffect` /
  `addDeathReplacementEffect` / `removeDeathReplacementEffect` /
  `getStoredDeathReplacementByKey` / `getDyingUnit` / `getAbilityUnitId` /
  `getPlayerId` / `getOwnerOfUnit` / `getBuffCastingUnit` /
  `createTimedLifeBuff` / `getSecondBuffId` 的已注册形状与既有先例，
  复算缺口清单基线 274 行 / 112 个 code。
- [x] 1.3 只读复算三分台账、`warsmash.py audit-abilities` 输出、
  表现绑定 id 数与 `complexSummons.json` 的语义行缺口清单，
  确认 `ComplexSummonsConfigurationTest` 的条目数 / id 集合断言形状
  与新增契约单测的可复算 localStore 形状。

## 2. 接线批次

- [ ] 2.1 按 D3 新增一个 `ABCondition` 顶层类型并注册
  `isStackingFlagSet`，不改既有仿真类字段与方法。
  验证：`AbilityBuilderGsonBuilder.create()` 解析成功，热更语法子集门禁通过。
- [ ] 2.2 按 D3 把 `complexSummons.json` 的 `ANpa` 条目改成
  ticking buff 毒伤害、成对 stat buff 与死亡替代监听器，
  以 `isStackingFlagSet(dataField D, KILLUNIT)` 门控召唤；
  其余条目不变。验证：配置经 `AbilityBuilderGsonBuilder.create()`
  解析成功，无 id 跨文件重复注册。
- [ ] 2.3 新增 `IsStackingFlagSetContractTest` 覆盖注册契约与
  位命中 / 未命中 / 组合位 / 标签位序分支，并同步
  `ComplexSummonsConfigurationTest` 的形状断言与时长口径。
  验证：VM 定向 `--rerun-tasks` 为真绿，真红注入失败、还原后真绿。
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
  `openspec validate 2027-01-01-parasite-killunit-behavior --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [ ] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率 / 变更行实测输出
  （重负载一律在 VM，不在 Windows 本机执行）。
- [ ] 3.3 执行地图加载冒烟：沿用既有产物与脚本化路径，
  用 `warsmash.py play` 断言地图加载标记，记录日志与截图实测结果；
  日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

（待实测后填写：本地提交 hash 与未推送声明、前置复核结论、新增形状与接线、
单测真红真绿、台账与进度尺、本机与 VM 门禁 / openspec / 覆盖率实测、
地图加载冒烟、剩余边界与越界发现。）

## Workflow follow-up

- 归档本 change 并同步 `openspec/specs/parasite-killunit-behavior/spec.md`，
  由程序员手动决定远端同步时机。
