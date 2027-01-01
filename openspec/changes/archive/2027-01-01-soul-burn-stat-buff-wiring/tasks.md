# Tasks

## 1. 前置只读复核

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Nso1`~`Nso5` 语义行与 `useSpecific` / `data` 列、
  `DataA1`~`DataE1` 与 `DataB2`~`DataB4` 取值，
  并核对 `AbilityBuilderGsonBuilder` 已注册形状、
  `ABActionCreateTimedTickingBuff` 的动作槽、
  `NonStackingStatBuffType` 枚举名与 `speed-stat-buff-wiring` /
  `poison-slow-stat-buff-wiring` 先例，复算缺口清单基线 282 行 / 117 个 code。
- [x] 1.3 只读复算三分台账、`warsmash.py audit-abilities` 输出、
  表现绑定 id 数与 `heroAbilityCompletion.json` 的语义行缺口清单，
  确认 `HeroAbilityCompletionConfigurationTest` 的条目数 / id 集合断言形状。

## 2. 接线批次

- [x] 2.1 按 D3 把 `ANso` 条目的 `periodicExecute.delaySeconds` 由
  `rawFloat 1` 改成 `getAbilityDataAsFloat B`，其余 ticking 结构不变。
  验证：配置经 `AbilityBuilderGsonBuilder.create()` 解析成功，
  无 id 跨文件重复注册。
- [x] 2.2 按 D3 给该条目的 `createTimedTickingBuff` 补
  `onAddActions` / `onRemoveActions`，用既有 stat buff 形状接
  `Nso3` / `Nso4` / `Nso5`。验证：定向解析契约单测通过，
  形状断言覆盖数据字段与成对移除。
- [x] 2.3 同步 `HeroAbilityCompletionConfigurationTest` 的间隔来源与形状断言。
  验证：VM 定向 `--rerun-tasks` 为真绿，真红注入失败、还原后真绿。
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
  `openspec validate 2027-01-01-soul-burn-stat-buff-wiring --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行地图加载冒烟：纯配置变化沿用既有产物，用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批（2027-01-01，本机与 VM 实测）

- 本地提交 `3fd30532`（四件套、配置接线、单测与文档），
  提交时**未推送**；VM 全量同步后最小 git 基线（VM 本地提交，
  不在宿主机历史中），VM 工作区干净。
- 前置只读复核（1.1–1.3）：在 VM 上以 1.27a 正版资产解析
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`：
  `ANso` 的 `comments` 为 `Firelord - Soul Burn`，`Nso1`（`data=1`，攻击数量）
  已由 `periodicActions` 的 `damageTarget` 使用；`Nso2`（`data=2`，攻击持续时间）、
  `Nso3`（`data=3`，攻击减少）、`Nso4`（`data=4`，移动速度减少 (%)）、
  `Nso5`（`data=5`，攻击速度减少 (%)）；`DataB1=1` / `DataC1=0.5` /
  `DataD1=0` / `DataE1=0`，`DataB2`~`DataB4` 同为 1。确认
  `createNonStackingStatBuff` / `addNonStackingStatBuff` /
  `removeNonStackingStatBuff` / `getNonStackingStatBuffTypeFromString` /
  `getAllowStackingKey` / `getLastCreatedNonStackingStatBuff` /
  `getStoredNonStackingStatBuffByKey` / `storeValueLocally` / `negativeFloat` /
  `getAbilityDataAsFloat` / `rawString` 均已注册，
  `ABActionCreateTimedTickingBuff` 支持 `onAddActions` / `onRemoveActions`，
  `NonStackingStatBuffType` 含 `ALLATKPCT` / `MVSPDPCT` / `ATKSPD`，
  `speed-stat-buff-wiring` / `poison-slow-stat-buff-wiring` 给出成对挂载先例，
  `humanUnitActives.json` 的 Inner Fire 给出 `ALLATKPCT` 先例。
  按「已用 `dataField`」口径复算全量剩余 282 行 / 117 个 code。
- 接线（D3）：`heroAbilityCompletion.json` 的 `ANso` 条目保持
  `NORMAL_UNITTARGET` 与 `onEndCasting` 的两个动作，
  `createTimedTickingBuff` 的 `buffId(getFirstBuffId)` /
  `duration(getAbilityDuration)`、`periodicExecute.unique(rawString soulBurn)`
  与 `damageTarget(getAbilityDataAsFloat A)` 结构不变；
  `delaySeconds` 由 `rawFloat 1` 改为 `getAbilityDataAsFloat B`（`Nso2`）。
  同一 ticking buff 补 `onAddActions`（9 个动作）/`onRemoveActions`（3 个动作）：
  `ALLATKPCT` + `negativeFloat(getAbilityDataAsFloat C)`（`Nso3`）、
  `MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat D)`（`Nso4`）、
  `ATKSPD` + `negativeFloat(getAbilityDataAsFloat E)`（`Nso5`）。
  每个 stat buff 经 `addNonStackingStatBuff(getBuffedUnit, ...)` 挂载、
  `storeValueLocally(rawString soulBurnAtk / soulBurnMspd / soulBurnAspd)` 保存，
  并由 `removeNonStackingStatBuff` 配 `getStoredNonStackingStatBuffByKey`
  成对移除；数值一律经数据回调读取，不写成字面量。`DataB` 与既有
  `rawFloat 1` 同值只是巧合，不把巧合当作语义依据。
  stat buff 只经 buff 生命周期挂载与移除，20 Hz 锁步确定性与
  渲染线程状态所有权不变。
- 单测：`HeroAbilityCompletionConfigurationTest` 补
  `createNonStackingStatBuff` / `removeNonStackingStatBuff` /
  `getStoredNonStackingStatBuffByKey` / `negativeFloat` / 三种 `buffType`
  与 `dataField B`~`E` 的形状断言，并以 `collectFieldTypes` 断言唯一
  `delaySeconds` 必须是 `getAbilityDataAsFloat`；VM 定向
  `--rerun-tasks` 为 `BUILD SUCCESSFUL in 1m 38s`；
  真红把 `"value": "ALLATKPCT"` 注入为 `"value": "ALLATKPCTX"` →
  `BUILD FAILED in 25s`（`:core:test` failing tests），
  从 VM 备份还原后 `--rerun-tasks` `BUILD SUCCESSFUL in 2m 4s`。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变（骨架计数 90 不变），
  `audit-abilities` 仍为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定按里程碑口径
  （动作 type 含 `Effect` / `Lightning` / `Splat` / `Sound` / `Art`）
  复算仍为 51 / 302；`Nso2`~`Nso5` 共 4 条缺口闭合，
  全量清单由 282 行 / 117 个 code 收敛到 **278 行 / 116 个 code**，
  `ANso` 从缺口清单消失；与前一批清单 diff 仅删除
  `heroAbilityCompletion.json ANso` 这一行。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 1 个变更手写 Java 文件无诊断、
  `check_openspec.py` 115 items validated、
  `openspec validate <change> --strict` valid、
  `validate --all --strict` 115 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 121 passed / 0 failed
  （VM 侧另有 6 个历史未归档 change 目录残留，按实测记录）；
  `warsmash.py test --lite` / `./gradlew build` /
  `warsmash.py verify --skip-build` 三步退出码均 0；
  变更行门禁 `COVERAGE: changed lines TOTAL 74/77 (96.10%), minimum 80.00%`
  与 `OK: changed-line gate passed`（承接更早 change 的 Java 变更行）。
- 地图加载冒烟：沿用本 VM 已记录的 GraalVM CE 25、
  `native-run-lib/libjawt.so` 临时替换（跑完还原）、`DISPLAY=:0` /
  `XAUTHORITY`、安全文件名地图与绝对路径 ini 口径，
  `play --mode hotspot --window --nolog --ini <临时 ini> --loadfile Legends.w3m
  --wait 180 --steps 8` 命中 `WarsmashGdxMapScreen - Loaded`，
  但仍是既有 `war3map.j` → `OrderIdUtils.getOrderId` 的
  `orderIdString` 空值引发 `JassException` / `NullPointerException`，
  `warsmash.py play` 报 unexpected log marker（退出码 2）；
  已归档批次用基线配置复跑确认该异常非配置变更引入，属既有 VM / 地图问题，
  只报实测、不虚构通过结论。截图因 X11 工具不可用未捕获，
  临时 ini、日志与截图均不入库。
- 剩余边界：`Poi4` / `Spo4` 的「叠加类型」无对应既有形状，
  `Iob5 允许攻击索引` 与其余 205 个字段近似接线中无既有形状的语义字段
  仍未处理；`negativeFloat` 把削减值取负后作为
  `ALLATKPCT` / `MVSPDPCT` / `ATKSPD` 的值属本项目可表达口径，
  不声称与原版 Soul Burn 逐帧一致；
  不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 归档本 change 并同步 `openspec/specs/soul-burn-stat-buff-wiring/spec.md`，
  由程序员手动决定远端同步时机。
