# Tasks

## 1. 前置只读复核

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Oeq1`~`Oeq4` / `Def1`~`Def8` 语义行与 `useSpecific` / `data` 列、
  `AOeq` / `AIdd` 的 `comments` / `DataA1`~`DataD1` / `Area1` / `Rng1` /
  `Dur1` / `HeroDur1` / `BuffID1` / `EfctID1` / `targs1` 取值，
  并核对 `AbilityBuilderGsonBuilder` 已注册形状、
  `ABActionCreateTimedBuff` 的动作槽、`generalPassives.json` 的
  `AUts` PASSIVE stat buff 先例与 `soul-burn-stat-buff-wiring` /
  `slow-factor-shared-entries` 先例，
  复算缺口清单基线 259 行 / 109 个 code。
- [x] 1.3 只读复算三分台账、`warsmash.py audit-abilities` 输出、
  表现绑定 id 数与两个文件的语义行缺口清单，
  确认 `AreaWaveAbilitiesConfigurationTest` 的条目数 / id 集合与
  `range` / `damage` / `duration` 断言形状，并确认
  `reactions.json` 尚无解析契约单测、需新增
  `ReactionsConfigurationTest`。

## 2. 接线批次

- [x] 2.1 按 D3 把 `areaWaveAbilities.json` 的 `AOeq`
  `periodicExecute.delaySeconds` 换成 `getAbilityDataAsFloat A` 接 `Oeq1`，
  并在 `iterationActions` 追加 `createTimedBuff` + `addBuff` 与
  一组 `MVSPDPCT` stat buff 接 `Oeq3`。
  验证：配置经 `AbilityBuilderGsonBuilder.create()` 解析成功，
  无 id 跨文件重复注册。
- [x] 2.2 按 D3 给 `reactions.json` 的 `AIdd` `onAddAbility` /
  `onRemoveAbility` 补两组 stat buff 接 `Def3` / `Def4`。
  验证：定向解析契约单测通过，形状断言覆盖数据字段与成对移除。
- [x] 2.3 同步 `AreaWaveAbilitiesConfigurationTest` 的形状断言并新增
  `ReactionsConfigurationTest`。验证：VM 定向 `--rerun-tasks`
  为真绿，真红注入失败、还原后真绿。
- [x] 2.4 只读复算三分计数、表现绑定 id 数与两个文件缺口清单前后变化，
  跑 `python tools/warsmash.py audit-abilities` 确认
  `behavior_ids` 与 `todo` 口径不变。验证：前后计数写入验收记录。
- [x] 2.5 行为变化时同步 `docs/explanation/ability-registration.md`，
  并把对照结论就地刷新到
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`
  （编号只增不重排），保持四向 See also 与链接有效。验证：文档链接门禁通过。

## 3. 集成验收

- [x] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2027-01-01-earthquake-and-defend-speed-factors --strict`
  与 `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行地图加载冒烟：纯配置变化沿用既有产物，用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批（2027-01-01，本机与 VM 实测）

- 本地提交 `22f37993`（四件套、配置接线、单测与文档），
  提交时**未推送**；VM 全量同步后最小 git 基线（VM 本地提交，
  不在宿主机历史中），VM 工作区干净。
- 前置只读复核（1.1–1.3）：在 VM 上以 1.27a 正版资产解析
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`：
  `AOeq`（Farseer - Earthquake）的 `Oeq1`（`data=1`，效果延迟）、
  `Oeq2`（`data=2`，每秒对建筑的伤害，既有配置已用）、
  `Oeq3`（`data=3`，单位降速 (%)）、`Oeq4`（`data=4`，最终区域）；
  `DataA1=0.5` / `DataB1=50` / `DataC1=0.75` / `DataD1=250`，
  `Area1=250`、`Rng1=1000`、`Dur1=25` / `HeroDur1=20`、
  `BuffID1=BOeq,BOea`、`EfctID1=XOeq`，
  `targs1=ground,structure,debris,tree`；
  `AIdd`（Defend (Item)）的 `Def3`（`data=3`，移动速度因素）、
  `Def4`（`data=4`，攻击速度因素），`DataC1=0` / `DataD1=0`，
  `targs1=vuln,invu`。确认 `getAbilityDataAsFloat` /
  `negativeFloat` / `getAllowStackingKey` /
  `createNonStackingStatBuff` / `addNonStackingStatBuff` /
  `removeNonStackingStatBuff` / `getStoredNonStackingStatBuffByKey` /
  `storeValueLocally` / `createTimedBuff` / `addBuff` /
  `periodicExecute` 均已注册，`ABActionCreateTimedBuff` 支持
  `onAddActions` / `onRemoveActions`，`generalPassives.json` 的
  `AUts` 给出 PASSIVE 条目在 `onAddAbility` / `onRemoveAbility`
  直接成对挂载 / 移除 stat buff 先例；`soul-burn-stat-buff-wiring`
  给出 `delaySeconds` 由字面量换成数据回调先例，
  `slow-factor-shared-entries` 给出同族成对挂载先例。
  `reactions.json` 此前无解析契约单测，本批新增
  `ReactionsConfigurationTest`。按「已用 `dataField`」口径复算
  全量剩余 259 行 / 109 个 code。
- 接线（D3）：`areaWaveAbilities.json` 的 `AOeq` 保持
  `createTimedTickingBuff` + `periodicExecute(earthquakeWave)` +
  `iterateUnitsInRangeOfLocationMatchingCondition` 结构，
  只把 `delaySeconds` 由 `rawFloat 1` 换成
  `getAbilityDataAsFloat A`（`Oeq1`），并在 `iterationActions`
  的 `damageTarget(getAbilityDataAsFloat B)` 之后追加
  `createTimedBuff(getFirstBuffId, getAbilityDuration)` +
  `addBuff(getEnumUnit, getLastCreatedBuff)`，其
  `onAddActions` / `onRemoveActions` 为一组 `MVSPDPCT` +
  `negativeFloat(getAbilityDataAsFloat C)`（`Oeq3`）配
  `addNonStackingStatBuff(getBuffedUnit, ...)` + `storeValueLocally`
  与 `removeNonStackingStatBuff` 成对动作。
  `reactions.json` 的 `AIdd` 保持三个伤害修改 / 偏转监听器与
  `onRemoveAbility` 既有移除动作，在 `onAddAbility` 追加两组
  `createNonStackingStatBuff` + `addNonStackingStatBuff(getCastingUnit, ...)` +
  `storeValueLocally`，在 `onRemoveAbility` 追加两个
  `removeNonStackingStatBuff(getCastingUnit,
  getStoredNonStackingStatBuffByKey(...))`：
  `MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat C)`（`Def3`）、
  `ATKSPD` + `negativeFloat(getAbilityDataAsFloat D)`（`Def4`）。
  `stackingKey` 用 `getAllowStackingKey`，数值一律经数据回调读取。
  `reactions.json` 由紧凑格式统一为 2 空格缩进（结构等价排版）：
  与 `origin/main` 版本逐条目比较，只有 `AIdd` 的
  `onAddAbility` 10→16、`onRemoveAbility` 4→6 发生变化，
  其余条目语义完全一致。
  `[取舍]` `AIdd` 的 `DataC1` / `DataD1` 均为 0，接线后该资产
  版本下无数值变化；`AOeq` 减速 buff 用 `getAbilityDuration`
  作为时长、`negativeFloat` 把降速百分比取负后作为 `MVSPDPCT`
  的值属本项目可表达口径，不声称与原版逐帧一致。
  stat buff 只经 buff 生命周期挂载与移除，20 Hz 锁步确定性
  与渲染线程状态所有权不变。
- 单测：`AreaWaveAbilitiesConfigurationTest` 补
  `earthquakeWave` / `createTimedBuff` / `oeqMvspd` /
  `dataField A` 断言；新增 `ReactionsConfigurationTest`
  覆盖 5 个条目 id 集合、`dataField C` / `D`、
  stat buff 与成对移除形状、`AIdd` 的 `onAddAbility` /
  `onRemoveAbility` 非空及 id 不重复。VM 定向
  `--tests T1 --tests T2 --rerun-tasks` 为
  `BUILD SUCCESSFUL in 29s`；真红把 `reactions.json` 首个
  `"type": "createNonStackingStatBuff"` 注入为
  `"type": "createNonStackingStatBuffX"` →
  `BUILD FAILED in 30s`（`:core:test` failing tests），
  从 VM 备份还原后 `--rerun-tasks` `BUILD SUCCESSFUL in 2m 42s`。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变
  （骨架计数 90 不变），`audit-abilities` 仍为
  `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定按里程碑
  口径复算仍为 52 / 302；`Oeq1` / `Oeq3` / `Def3` / `Def4`
  共 4 条缺口闭合，全量清单由 259 行 / 109 个 code 收敛到
  **255 行 / 109 个 code**；与前一批清单 diff 为把
  `areaWaveAbilities.json AOeq` 由三行收敛为 `Oeq4` 一行、
  把 `reactions.json AIdd` 由四行收敛为 `Def7` / `Def8` 两行。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 2 个变更手写 Java 文件无诊断、
  `check_openspec.py` 121 items validated、
  `openspec validate <change> --strict` valid、
  `validate --all --strict` 121 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 133 passed / 0 failed
  （VM 侧另有 12 个历史未归档 change 目录残留，按实测记录）；
  `warsmash.py test --lite` / `./gradlew build` /
  `warsmash.py verify --skip-build` 三步退出码均 0，
  变更行门禁 `COVERAGE: changed lines TOTAL 106/109 (97.25%), minimum 80.00%`
  与 `OK: changed-line gate passed`（承接更早 change 的 Java 变更行）。
- 地图加载冒烟：沿用本 VM 已记录的 GraalVM CE 25、
  `native-run-lib/libjawt.so` 临时替换（跑完还原）、`DISPLAY=:0` /
  `XAUTHORITY`、安全文件名地图与绝对路径 ini 口径，
  `play --mode hotspot --window --nolog --ini <临时 ini> --loadfile Legends.w3m
  --wait 180 --steps 8 --out /tmp/factors-smoke` 首次报
  `ERROR: timed out waiting for map load`（退出码 2，日志止于
  `20:24:09` 的 `CAbilityData - Starting to load ability builder`，
  另有 `core/assets/hs_err_pid373592.log` 的 GraalVM native
  `SIGSEGV`）；用同一配置原样复跑 `--out /tmp/factors-smoke2`
  命中 `WarsmashGdxMapScreen - Loaded`，并复现既有
  `war3map.j` → `OrderIdUtils.getOrderId` 的 `orderIdString` 空值引发
  `JassException` / `NullPointerException`，`warsmash.py play`
  报 unexpected log marker（退出码 2）。两次实测一并记录：
  首次超时属 VM / GraalVM native 偶发，复跑证明能力配置已正常加载，
  不虚构通过结论；已归档批次用基线配置复跑确认该 `orderIdString`
  异常非配置变更引入。截图因 X11 工具不可用未捕获，
  临时 ini、日志与截图均不入库。
- 剩余边界：`Oeq4(D,最终区域)` 缺对应「距离」列、需波机制接缝；
  `AIdd` 的 `Def7` / `Def8` 偏转攻击伤害；`Ncr5` / `Ncr6`
  标注「仅限信息面板」；`liq4` / `Ucs2` 的形状缺口
  与其余无既有形状的语义字段仍未处理；
  不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 归档本 change 并同步
  `openspec/specs/earthquake-and-defend-speed-factors/spec.md`，
  由程序员手动决定远端同步时机。
