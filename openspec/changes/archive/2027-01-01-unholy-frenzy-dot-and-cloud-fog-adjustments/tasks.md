# Tasks

## 1. 前置只读复核

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Uhf1` / `Uhf2` / `Nsi1`~`Nsi4` 语义行与 `useSpecific` / `data` 列、
  `Auhf` / `Aclf` 的 `comments` / `DataA1`~`DataD1` / `Dur1` /
  `HeroDur1` / `BuffID1` / `targs1` 取值，
  并核对 `AbilityBuilderGsonBuilder` 已注册形状、
  `ABActionCreateTimedTickingBuff` / `ABActionCreateTimedBuff` 动作槽、
  `ABActionCreateNonStackingStatBuff` 与
  `speed-stat-buff-wiring` / `soul-burn-stat-buff-wiring` /
  `breath-of-frost-wave-and-repair-boundaries` 先例，
  复算缺口清单基线 262 行 / 110 个 code。
- [x] 1.3 只读复算三分台账、`warsmash.py audit-abilities` 输出、
  表现绑定 id 数与 `channelAbilities.json` 语义行缺口清单，
  确认 `ChannelAbilitiesConfigurationTest` 的条目数 / id 集合与
  `duration` / `range` / `damage` 断言形状。

## 2. 接线批次

- [x] 2.1 按 D3 把 `Auhf` 的 `createTimedBuff` 换成
  `createTimedTickingBuff` 并补 `onTickActions` 接 `Uhf2`，
  其余动作槽不变。验证：配置经 `AbilityBuilderGsonBuilder.create()`
  解析成功，无 id 跨文件重复注册。
- [x] 2.2 按 D3 给 `Aclf` 的 `createTimedBuff` 补两组 stat buff
  接 `Nsi3` / `Nsi4`，失误几率监听器与移除动作不变。
  验证：定向解析契约单测通过，形状断言覆盖数据字段与成对移除。
- [x] 2.3 同步 `ChannelAbilitiesConfigurationTest` 的形状与
  `dataField B` / `C` / `D` 断言。验证：VM 定向 `--rerun-tasks`
  为真绿，真红注入失败、还原后真绿。
- [x] 2.4 只读复算三分计数、表现绑定 id 数与本文件缺口清单前后变化，
  跑 `python tools/warsmash.py audit-abilities` 确认
  `behavior_ids` 与 `todo` 口径不变。验证：前后计数写入验收记录。
- [x] 2.5 行为变化时同步 `docs/explanation/ability-registration.md`，
  并把对照结论就地刷新到
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`
  （编号只增不重排），保持四向 See also 与链接有效。验证：文档链接门禁通过。

## 3. 集成验收

- [x] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2027-01-01-unholy-frenzy-dot-and-cloud-fog-adjustments --strict`
  与 `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行地图加载冒烟：纯配置变化沿用既有产物，用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批（2027-01-01，本机与 VM 实测）

- 本地提交 `7ebb52f5`（四件套、配置接线、单测与文档），
  提交时**未推送**；VM 全量同步后最小 git 基线（VM 本地提交，
  不在宿主机历史中），VM 工作区干净。
- 前置只读复核（1.1–1.3）：在 VM 上以 1.27a 正版资产解析
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`：
  `Auhf`（Unholy Frenzy）的 `Uhf1`（`data=1`，攻击速度奖励 (%)）、
  `Uhf2`（`data=2`，每秒伤害），`DataA1=0.75` / `DataB1=4`，
  `Dur1=45` / `HeroDur1=45`，`BuffID1=BUhf`，`targs1=air,ground,organic`；
  `Aclf`（Cloud of Fog）的 `Nsi1`（`data=1`，攻击防止）、
  `Nsi2`（`data=2`，失误几率 (%)）、`Nsi3`（`data=3`，移动速度调整）、
  `Nsi4`（`data=4`，攻击速度调整），`DataC1=0` / `DataD1=0`，
  `Dur1=30` / `HeroDur1=30`，`BuffID1=Bclf`。
  确认 `createTimedTickingBuff` / `createTimedBuff` 都支持
  `onAddActions` / `onRemoveActions`，前者另支持 `onTickActions`；
  `periodicExecute` / `damageTarget` / `getBuffCastingUnit` /
  `createNonStackingStatBuff` / `addNonStackingStatBuff` /
  `removeNonStackingStatBuff` / `getStoredNonStackingStatBuffByKey` /
  `negativeFloat` / `getAllowStackingKey` / `getAbilityDataAsFloat`
  均已注册；`speed-stat-buff-wiring` / `cloud-fog-chance-threshold` /
  `soul-burn-stat-buff-wiring` /
  `breath-of-frost-wave-and-repair-boundaries` 给出同族先例。
  按「已用 `dataField`」口径复算全量剩余 262 行 / 110 个 code。
- 接线（D3）：`channelAbilities.json` 的 `Auhf` 把
  `createTimedBuff(getFirstBuffId, getAbilityDuration)` 换成
  `createTimedTickingBuff`，保留 `onAddActions` 的 `ATKSPD` +
  `getAbilityDataAsFloat A` stat buff 组与 `onRemoveActions`，
  只补 `onTickActions`：`periodicExecute(delaySeconds=rawFloat 1,
  unique=rawString unholyFrenzyDot)` 配
  `damageTarget(source=getBuffCastingUnit, target=getBuffedUnit,
  damageType=MAGIC, damage=getAbilityDataAsFloat B)`（`Uhf2`）。
  `Aclf` 的失误几率 `createAttackPreDamageListener` /
  `addAttackPreDamageListener` 与 `onRemoveActions` 的
  `removeAttackPreDamageListener` 不变，在 `onAddActions` /
  `onRemoveActions` 补两组 `createNonStackingStatBuff` +
  `addNonStackingStatBuff(getBuffedUnit, ...)` + `storeValueLocally`
  与 `removeNonStackingStatBuff(getBuffedUnit,
  getStoredNonStackingStatBuffByKey(...))`：
  `MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat C)`（`Nsi3`）、
  `ATKSPD` + `negativeFloat(getAbilityDataAsFloat D)`（`Nsi4`），
  `stackingKey` 用 `getAllowStackingKey`。数值一律经数据回调读取，
  不写成字面量；`periodicExecute` 的每秒间隔是引擎固定 tick 口径，
  不是资产时长。`[取舍]` `Aclf` 的 `DataC1` / `DataD1` 均为 0，
  接线后该资产版本下无数值变化；`negativeFloat` 把调整值取负后
  作为 `ATKSPD` / `MVSPDPCT` 的值属本项目可表达口径，
  不声称与原版逐帧一致。stat buff 只经 buff 生命周期挂载与移除，
  20 Hz 锁步确定性与渲染线程状态所有权不变。
- 单测：`ChannelAbilitiesConfigurationTest` 补
  `createTimedTickingBuff` / `periodicExecute` / `unholyFrenzyDot` /
  `getBuffCastingUnit` / `clfMvspd` / `clfAtkspd` 断言，
  条目数 8 与 id 集合、`duration` / `range` / `damage` 断言口径不变；
  VM 定向 `--rerun-tasks` 为 `BUILD SUCCESSFUL in 30s`；
  真红把首个 `"type": "createTimedTickingBuff"` 注入为
  `"type": "createTimedTickingBuffX"` →
  `BUILD FAILED in 34s`（`:core:test` failing tests），
  从 VM 备份还原后 `--rerun-tasks` `BUILD SUCCESSFUL in 1m 27s`。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变
  （骨架计数 90 不变），`audit-abilities` 仍为
  `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定按里程碑
  口径复算仍为 52 / 302；`Uhf2` / `Nsi3` / `Nsi4` 共 3 条缺口闭合，
  全量清单由 262 行 / 110 个 code 收敛到 **259 行 / 109 个 code**；
  与前一批清单 diff 为删除 `channelAbilities.json Auhf` 一行、
  把 `channelAbilities.json Aclf` 由三行收敛为 `Nsi1` 一行。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 1 个变更手写 Java 文件无诊断、
  `check_openspec.py` 120 items validated、
  `openspec validate <change> --strict` valid、
  `validate --all --strict` 120 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 131 passed / 0 failed
  （VM 侧另有 11 个历史未归档 change 目录残留，按实测记录）；
  `warsmash.py test --lite` / `./gradlew build` /
  `warsmash.py verify --skip-build` 三步退出码均 0，
  变更行门禁 `COVERAGE: changed lines TOTAL 106/109 (97.25%), minimum 80.00%`
  与 `OK: changed-line gate passed`（承接更早 change 的 Java 变更行）。
- 地图加载冒烟：沿用本 VM 已记录的 GraalVM CE 25、
  `native-run-lib/libjawt.so` 临时替换（跑完还原）、`DISPLAY=:0` /
  `XAUTHORITY`、安全文件名地图与绝对路径 ini 口径，
  `play --mode hotspot --window --nolog --ini <临时 ini> --loadfile Legends.w3m
  --wait 180 --steps 8` 命中 `WarsmashGdxMapScreen - Loaded`，
  但仍复现既有 `war3map.j` → `OrderIdUtils.getOrderId` 的
  `orderIdString` 空值引发 `JassException` / `NullPointerException`，
  `warsmash.py play` 报 unexpected log marker（退出码 2）；
  已归档批次用基线配置复跑确认该异常非配置变更引入，属既有 VM / 地图问题，
  只报实测、不虚构通过结论。截图因 X11 工具不可用未捕获，
  临时 ini、日志与截图均不入库。
- 剩余边界：`Aclf` 的 `Nsi1(A,攻击防止)`、`liq4` / `Ucs2` 的
  形状缺口、`AIdd` 的 `Def3` / `Def4` 与其余无既有形状的语义字段
  仍未处理；不凭技能名猜列、不发明数值、
  不把字段近似接线冒充完整行为。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 归档本 change 并同步
  `openspec/specs/unholy-frenzy-dot-and-cloud-fog-adjustments/spec.md`，
  由程序员手动决定远端同步时机。
