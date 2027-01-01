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

- [x] 2.1 按 D3 给 `areaWaveAbilities.json` 的 `['ACbf']` 条目补
  第二段范围迭代，用 `createLocationFromOffset` + `getAbilityDataAsFloat C`
  接 `Ucs3`、`getAbilityDataAsFloat D` 接 `Ucs4`。
  验证：配置经 `AbilityBuilderGsonBuilder.create()` 解析成功，
  无 id 跨文件重复注册。
- [x] 2.2 按 D3 给两段 iterate 的 `iterationActions` 追加
  `createTimedTickingBuff` + `addBuff`，用 `periodicExecute` +
  `damageTarget(getAbilityDataAsFloat E)` 接 `Nbf5`。
  验证：定向解析契约单测通过，形状断言覆盖数据字段与两段结构。
- [x] 2.3 同步 `AreaWaveAbilitiesConfigurationTest` 的 `range` 断言口径
  与形状断言。验证：VM 定向 `--rerun-tasks` 为真绿，
  真红注入失败、还原后真绿。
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
  `openspec validate 2027-01-01-breath-of-frost-wave-and-repair-boundaries --strict`
  与 `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行地图加载冒烟：纯配置变化沿用既有产物，用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批（2027-01-01，本机与 VM 实测）

- 本地提交 `40ec5a05`（四件套、配置接线、单测与文档），
  提交时**未推送**；VM 全量同步后最小 git 基线（VM 本地提交，
  不在宿主机历史中），VM 工作区干净。
- 前置只读复核（1.1–1.3）：在 VM 上以 1.27a 正版资产解析
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`：
  `ACbf`（Breath of Frost (Creep)）的 `Ucs1`（`data=1`，伤害）、
  `Ucs2`（`data=2`，最大伤害）、`Ucs3`（`data=3`，距离）、
  `Ucs4`（`data=4`，最终区域）、`Nbf5`（`data=5`，每秒伤害）；
  `DataA1=50` / `DataB1=99999` / `DataC1=800` / `DataD1=150` /
  `DataE1=7`，`Area1=150`、`Rng1=700`、`Dur1=5` / `HeroDur1=5`、
  `BuffID1=BCbf`，`targs1=ground,air`；
  `Aliq`（Liquid Fire）的 `liq4`（`data=4`，修理允许，`bool`）
  `DataD1=0`，`targs1=structure,enemy,neutral`。
  确认 `createLocationFromOffset` / `getAngleBetweenLocations` /
  `getUnitLocation` / `iterateUnitsInRangeOfLocationMatchingCondition` /
  `createTimedTickingBuff` / `periodicExecute` / `damageTarget` /
  `getAbilityDataAsFloat` / `getAbilityArea` 均已注册；
  `getTotalDamageDealt` 位于
  `behavior/action/unitlisteners/internalCallbacks/`，读
  `ABLocalStoreKeys.TOTALDAMAGEDEALT+castId`，由
  `ABAttackPreDamageListener` 在单次攻击伤害修改链写入，
  不是技能级累计伤害；`disableWorkerAbilities` /
  `enableWorkerAbilities` 遍历单位自身采集 / 建造 / 修理能力并
  `setDisabled(..., CAbilityDisableType.TRANSFORMATION)`；
  `CAbilityRepair.innerCheckCanTarget` 经
  `target.canBeTargetedBy(...)` 与 `targetUnit.isConstructing()` 判定；
  `addTargetAllowed` / `removeTargetAllowed` 改
  `CAbilityTypeAbilityBuilderLevelData` 的全局 `targetsAllowed` 枚举集。
  按「已用 `dataField`」口径复算全量剩余 265 行 / 110 个 code。
- 接线（D3）：`areaWaveAbilities.json` 的 `['ACbf']` 保留
  `NORMAL_POINTTARGET` 与第一段
  `iterateUnitsInRangeOfLocationMatchingCondition(
  getTargetedLocation, getAbilityArea, isUnitValidTarget(getMatchingUnit))`，
  并追加第二段：`location` 为
  `createLocationFromOffset(origin=getTargetedLocation,
  dist=getAbilityDataAsFloat C, angle=getAngleBetweenLocations(
  origin=getUnitLocation(getCastingUnit), target=getTargetedLocation))`
  （`Ucs3`），`range` 为 `getAbilityDataAsFloat D`（`Ucs4`）。
  两段 `iterationActions` 都在既有
  `damageTarget(getCastingUnit, getEnumUnit, MAGIC,
  getAbilityDataAsFloat A)` 之后追加
  `createTimedTickingBuff(getFirstBuffId, getAbilityDuration)` +
  `addBuff(getEnumUnit, getLastCreatedBuff)`，其 `onTickActions`
  为 `periodicExecute(delaySeconds=rawFloat 1,
  unique=breathFrostDot)`，
  `periodicActions` 为
  `damageTarget(getBuffCastingUnit, getBuffedUnit, MAGIC,
  getAbilityDataAsFloat E)`（`Nbf5`）。
  数值一律经数据回调读取，不写成字面量；ticking buff
  由 `ABGenericTimedBuff.onTick` 到期自行移除，
  20 Hz 锁步确定性与渲染线程状态所有权不变。
- 边界诊断（D3）：`Ucs2(B,最大伤害)` 的 99999 是技能总伤害上限，
  既有 `getTotalDamageDealt` 是单次攻击伤害结果，不能冒充累计量，
  所需新形状为「按 `castId` 累计本次施法 `damageTarget` 结算值并与
  `getAbilityDataAsFloat B` 比较」的技能级累计伤害上限动作 / 回调；
  `liq4(D,修理允许)` 需要让被燃烧建筑不可被修理，既有
  `disableWorkerAbilities` 是变形语义、`addTargetAllowed` 改
  level data，所需新接缝为 `CAbilityRepair` 目标检查可读取的
  「禁止被修理」状态与 abilitybuilder 侧按
  `getAbilityDataAsBoolean D` 成对挂 / 移除该状态的动作形状。
  两条仍留在缺口清单，不把「仍为边界」伪装成接线完成；
  `[取舍]` 两段范围表达「波」属本项目可表达口径，
  不声称与原版锥形扩散逐帧一致。
- 单测：`AreaWaveAbilitiesConfigurationTest` 补
  `createLocationFromOffset` / `getAngleBetweenLocations` /
  `getUnitLocation` / `createTimedTickingBuff` / `breathFrostDot` /
  `dataField C` / `dataField E` / `getBuffCastingUnit` 断言，
  并把 `range` 类型断言放宽为 `getAbilityArea` 或
  `getAbilityDataAsFloat`（终段区域来自 `DataD`），
  `damage` / `duration` / `f+` 操作数断言口径不变。
  VM 定向 `--rerun-tasks` 为 `BUILD SUCCESSFUL in 3m 11s`
  （含 VM 重编译）；真红把
  `"type": "createLocationFromOffset"` 注入为
  `"type": "createLocationFromOffsetX"` →
  `BUILD FAILED in 5m 18s`（`:core:test` failing tests），
  从 VM 备份还原后 `--rerun-tasks` `BUILD SUCCESSFUL in 24s`。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变
  （骨架计数 90 不变），`audit-abilities` 仍为
  `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定按里程碑
  口径复算仍为 52 / 302；`Ucs3` / `Ucs4` / `Nbf5` 共 3 条缺口闭合，
  全量清单由 265 行 / 110 个 code 收敛到 **262 行 / 110 个 code**；
  与前一批清单 diff 仅把 `areaWaveAbilities.json ACbf` 由
  四行收敛为 `Ucs2(B,最大伤害)` 一行，`Aliq liq4` 保持。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 1 个变更手写 Java 文件无诊断、
  `check_openspec.py` 119 items validated、
  `openspec validate <change> --strict` valid、
  `validate --all --strict` 119 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 129 passed / 0 failed
  （VM 侧另有 10 个历史未归档 change 目录残留，按实测记录）；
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
- 剩余边界：`Ucs2(B,最大伤害)` 与 `liq4(D,修理允许)` 连同上述
  所需新形状 / 接缝精确登记；其余无既有形状的语义字段仍未处理；
  不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 归档本 change 并同步
  `openspec/specs/breath-of-frost-wave-and-repair-boundaries/spec.md`，
  由程序员手动决定远端同步时机。
