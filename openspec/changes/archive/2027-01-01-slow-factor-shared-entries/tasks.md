# Tasks

## 1. 前置只读复核

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Ctc1`~`Ctc4` / `liq1`~`liq4` / `Cor1` / `Ucs*` / `Nbf5` 语义行与
  `useSpecific` / `data` 列，`ACtc` / `Aliq` / `Acor` 的 `comments` /
  `DataA1`~`DataD1` / `Area1` / `Dur1` / `HeroDur1` 取值，
  并核对 `AbilityBuilderGsonBuilder` 已注册形状、
  `ABActionCreateTimedBuff` / `ABActionCreateTimedTickingBuff` 的动作槽、
  `f+` 回调与 `speed-stat-buff-wiring` / `poison-slow-stat-buff-wiring` 先例，
  复算缺口清单基线 270 行 / 111 个 code。
- [x] 1.3 只读复算三分台账、`warsmash.py audit-abilities` 输出、
  表现绑定 id 数与两个文件的语义行缺口清单，
  确认 `AreaWaveAbilitiesConfigurationTest` /
  `DataDrivenPassivesConfigurationTest` 的条目数 / id 集合断言形状。

## 2. 接线批次

- [x] 2.1 按 D3 把 `areaWaveAbilities.json` 的 `['ACbf','ACtc']` 拆成
  `['ACbf']` 与 `['ACtc']`，用 `f+` 接 `Ctc2`、用既有 stat buff 形状接
  `Ctc3` / `Ctc4`。验证：配置经 `AbilityBuilderGsonBuilder.create()`
  解析成功，无 id 跨文件重复注册。
- [x] 2.2 按 D3 把 `dataDrivenPassives.json` 的 `['Acor','Aliq']` 拆成
  `['Acor']` 与 `['Aliq']`，用既有 stat buff 形状接 `liq2` / `liq3`。
  验证：定向解析契约单测通过，形状断言覆盖数据字段与成对移除。
- [x] 2.3 同步 `AreaWaveAbilitiesConfigurationTest` /
  `DataDrivenPassivesConfigurationTest` 的条目数 / id 集合、
  `f+` 操作数与形状断言。验证：VM 定向 `--rerun-tasks` 为真绿，
  真红注入失败、还原后真绿。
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
  `openspec validate 2027-01-01-slow-factor-shared-entries --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行地图加载冒烟：纯配置变化沿用既有产物，用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批（2027-01-01，本机与 VM 实测）

- 本地提交 `612dd754`（四件套、条目拆分、配置接线、单测与文档），
  提交时**未推送**；VM 全量同步后最小 git 基线（VM 本地提交，
  不在宿主机历史中），VM 工作区干净。
- 前置只读复核（1.1–1.3）：在 VM 上以 1.27a 正版资产解析
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`：
  `ACtc`（Thunder Clap (Creep)）的 `Ctc1`（`data=1`，伤害）、
  `Ctc2`（`data=2`，对目标的额外伤害）、`Ctc3`（`data=3`，移动速度减少）、
  `Ctc4`（`data=4`，攻击速度减少），`DataA1=70` / `DataB1=0` /
  `DataC1=0.25` / `DataD1=0.25`，`Area1=250`，`BuffID1=BCtc`，
  `Dur1=4` / `HeroDur1=2`；
  `Aliq`（Liquid Fire）的 `liq1`（`data=1`，额外每秒伤害）、
  `liq2`（`data=2`，移动速度减少）、`liq3`（`data=3`，攻击速度减少）、
  `liq4`（`data=4`，修理允许，`bool`），`DataA1=8` / `DataB1=0` /
  `DataC1=0.8` / `DataD1=0`，`BuffID1=Bliq`，`Dur1=3` / `HeroDur1=3`；
  `Acor`（Corrosive Breath）只有 `Cor1`（`data=1`，每秒伤害），
  其 `DataB1` / `DataC1` 为 `-`，`ACbf` 专属字段为 `Ucs*` / `Nbf5`，
  因此不能在共享条目内按字母接线。确认 `f+` /
  `createNonStackingStatBuff` / `addNonStackingStatBuff` /
  `removeNonStackingStatBuff` / `getNonStackingStatBuffTypeFromString` /
  `getAllowStackingKey` / `getLastCreatedNonStackingStatBuff` /
  `getStoredNonStackingStatBuffByKey` / `storeValueLocally` /
  `negativeFloat` / `getAbilityDataAsFloat` / `createTimedBuff` /
  `createTimedTickingBuff` / `addBuff` / `getEnumUnit` 均已注册，
  `speed-stat-buff-wiring` / `poison-slow-stat-buff-wiring`
  给出成对挂载与逐 code 分发先例。按「已用 `dataField`」口径
  复算全量剩余 270 行 / 111 个 code。
- 拆分与接线（D3）：`areaWaveAbilities.json` 的 `['ACbf','ACtc']`
  拆为 `['ACbf']` 与 `['ACtc']`（共 7 个条目），
  `dataDrivenPassives.json` 的 `['Acor','Aliq']` 拆为
  `['Acor']` 与 `['Aliq']`（共 13 个条目），拆分只改条目归属。
  `['ACtc']` 保留 `iterateUnitsInRangeOfLocationMatchingCondition` 结构，
  把 `damageTarget.damage` 由 `getAbilityDataAsFloat A` 改为
  `f+(getAbilityDataAsFloat A, getAbilityDataAsFloat B)`（`Ctc2`），
  并在 `iterationActions` 追加
  `createTimedBuff(getFirstBuffId, getAbilityDuration)` 与
  `addBuff(target=getEnumUnit, buff=getLastCreatedBuff)`：
  其 `onAddActions` / `onRemoveActions` 用 `MVSPDPCT` +
  `negativeFloat(getAbilityDataAsFloat C)`（`Ctc3`）、
  `ATKSPD` + `negativeFloat(getAbilityDataAsFloat D)`（`Ctc4`）。
  `['Aliq']` 的 `createTimedTickingBuff` 补 `onAddActions` /
  `onRemoveActions`，用 `MVSPDPCT` +
  `negativeFloat(getAbilityDataAsFloat B)`（`liq2`）、
  `ATKSPD` + `negativeFloat(getAbilityDataAsFloat C)`（`liq3`）。
  每个 stat buff 经 `addNonStackingStatBuff(getBuffedUnit, ...)` 挂载、
  `storeValueLocally` 保存，并由 `removeNonStackingStatBuff` 配
  `getStoredNonStackingStatBuffByKey` 成对移除；`stackingKey` 为
  `getAllowStackingKey`，`buffType` 为既有枚举名，
  数值一律经数据回调读取，不写成字面量。
  stat buff 只经 buff 生命周期挂载与移除，20 Hz 锁步确定性
  与渲染线程状态所有权不变。
- 单测：`AreaWaveAbilitiesConfigurationTest` 条目数 6→7、
  id 集合断言重排，补 `f+` / stat buff / 移除 / `negativeFloat` /
  `dataField B`~`D` 断言，并把 `damage` 类型断言放宽为
  `getAbilityDataAsFloat` 或 `f+`、另以
  `collectAddFloatOperandTypes` 断言 `f+` 两个操作数都是数据回调；
  `DataDrivenPassivesConfigurationTest` 条目数 12→13、
  id 集合与索引断言重排，补 stat buff 与 `dataField B`/`C` 断言。
  VM 定向 `--tests T1 --tests T2 --rerun-tasks` 为
  `BUILD SUCCESSFUL in 28s`；真红把 `areaWaveAbilities.json` 首个
  `"type": "createNonStackingStatBuff"` 注入为
  `"type": "createNonStackingStatBuffX"` →
  `BUILD FAILED in 22s`（`:core:test` failing tests），
  从 VM 备份还原后 `--rerun-tasks` `BUILD SUCCESSFUL in 23s`。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变（骨架计数 90 不变），
  `audit-abilities` 仍为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定按里程碑口径
  （动作 type 含 `Effect` / `Lightning` / `Splat` / `Sound` / `Art`）
  复算仍为 52 / 302；`Ctc2` / `Ctc3` / `Ctc4` / `liq2` / `liq3`
  共 5 条缺口闭合，全量清单由 270 行 / 111 个 code 收敛到
  **265 行 / 110 个 code**；与前一批清单 diff 为删除
  `areaWaveAbilities.json ACtc` 一行、把
  `dataDrivenPassives.json Aliq` 由三行收敛到 `liq4` 一行。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 2 个变更手写 Java 文件无诊断、
  `check_openspec.py` 118 items validated、
  `openspec validate <change> --strict` valid、
  `validate --all --strict` 118 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 127 passed / 0 failed
  （VM 侧另有 9 个历史未归档 change 目录残留，按实测记录）；
  `warsmash.py test --lite` / `./gradlew build` /
  `warsmash.py verify --skip-build` 三步退出码均 0，
  变更行门禁 `COVERAGE: changed lines TOTAL 106/109 (97.25%), minimum 80.00%`
  与 `OK: changed-line gate passed`（承接更早 change 的 Java 变更行）。
- 地图加载冒烟：沿用本 VM 已记录的 GraalVM CE 25、
  `native-run-lib/libjawt.so` 临时替换（跑完还原）、`DISPLAY=:0` /
  `XAUTHORITY`、安全文件名地图与绝对路径 ini 口径，
  `play --mode hotspot --window --nolog --ini <临时 ini> --loadfile Legends.w3m
  --wait 180 --steps 8 --out /tmp/slow-smoke` 首次报
  `ERROR: timed out waiting for map load`（退出码 2，日志止于
  `17:57:11` 的 doodads / MdxModel 加载，另有
  `core/assets/hs_err_pid367566.log` 的 GraalVM native `SIGSEGV`）；
  用同一配置原样复跑 `--out /tmp/slow-smoke2` 命中
  `WarsmashGdxMapScreen - Loaded`，并复现既有
  `war3map.j` → `OrderIdUtils.getOrderId` 的 `orderIdString` 空值引发
  `JassException` / `NullPointerException`，`warsmash.py play`
  报 unexpected log marker（退出码 2）。两次实测一并记录：
  首次超时属 VM / GraalVM native 偶发，复跑证明能力配置已在
  `CAbilityData - registered abilities` 后正常加载，不虚构通过结论；
  已归档批次用基线配置复跑确认该 `orderIdString` 异常非配置变更引入。
  截图因 X11 工具不可用未捕获，临时 ini、日志与截图均不入库。
- 剩余边界：`liq4 修理允许`、`ACbf` 的 `Ucs*` / `Nbf5`、
  `Aclf` 的 `Nsi3` / `Nsi4`、`AIdd` 的 `Def3` / `Def4`
  与其余 205 个字段近似接线中无既有形状的语义字段仍未处理；
  `negativeFloat` 把因素取负后作为 `ATKSPD` / `MVSPDPCT` 的
  值属本项目可表达口径，同一施法对多个单位 iterate 时
  `storeValueLocally` 键按 `castId` 组合沿用既有批次口径，
  不声称与原版逐帧一致；不凭技能名猜列、不发明数值、
  不把字段近似接线冒充完整行为。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 归档本 change 并同步 `openspec/specs/slow-factor-shared-entries/spec.md`，
  由程序员手动决定远端同步时机。
