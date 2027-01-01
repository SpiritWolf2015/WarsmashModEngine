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

- [x] 2.1 按 D3 新增一个 `ABCondition` 顶层类型并注册
  `isStackingFlagSet`，不改既有仿真类字段与方法。
  验证：`AbilityBuilderGsonBuilder.create()` 解析成功，热更语法子集门禁通过。
- [x] 2.2 按 D3 把 `complexSummons.json` 的 `ANpa` 条目改成
  ticking buff 毒伤害、成对 stat buff 与死亡替代监听器，
  以 `isStackingFlagSet(dataField D, KILLUNIT)` 门控召唤；
  其余条目不变。验证：配置经 `AbilityBuilderGsonBuilder.create()`
  解析成功，无 id 跨文件重复注册。
- [x] 2.3 新增 `IsStackingFlagSetContractTest` 覆盖注册契约与
  位命中 / 未命中 / 组合位 / 标签位序分支，并同步
  `ComplexSummonsConfigurationTest` 的形状断言与时长口径。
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
  `openspec validate 2027-01-01-parasite-killunit-behavior --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率 / 变更行实测输出
  （重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行地图加载冒烟：沿用既有产物与脚本化路径，
  用 `warsmash.py play` 断言地图加载标记，记录日志与截图实测结果；
  日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批（2027-01-01，本机与 VM 实测）

- 本地提交 `ab0325df`（四件套、新条件形状、注册、配置接线、单测与文档），
  提交时**未推送**；VM 全量同步后最小 git 基线（VM 本地提交，
  不在宿主机历史中），VM 工作区干净。
- 前置只读复核（1.1–1.3）：在 VM 上以 1.27a 正版资产解析
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`：
  `ANpa` 的 `comments=Parasite`，`Poi1`（`data=1`，每秒伤害）、
  `Poi2`（`data=2`，攻击速度因素）、`Poi3`（`data=3`，移动速度因素）、
  `Poi4`（`data=4`，叠加类型，`type=stackFlags`，`useSpecific` 含 `ANpa`）、
  `Npa5`（`data=5`，召唤单位计算，既有配置已用 `dataField E`）；
  `DataA1=5` / `DataB1=0` / `DataC1=0` / `DataD1=8` / `DataE1=1`，
  `UnitID1=ncfs`，`BuffID1=BNpa,BNpm`，`Dur1=30`，`Cast1=90`，
  `targs1=air,ground,enemy,organic,neutral,nonhero`。
  `WESTRING_UE_STACKFLAGS_DAMAGE` / `MOVEMENT` / `ATTACKRATE` / `KILLUNIT`
  在 `UI\WorldEditStrings.txt` 的 5653–5656 行依次为伤害 / 移动 /
  攻击率 / 杀死单位，对应位序 1 / 2 / 4 / 8；`ANpa` 的 `DataD1=8`
  只有 `KILLUNIT` 位，与「宿主死亡后召唤寄生虫」一致。
  确认 `createTimedTickingBuff` / `periodicExecute` /
  `createDeathReplacementEffect` / `addDeathReplacementEffect` /
  `removeDeathReplacementEffect` / `getStoredDeathReplacementByKey` /
  `getDyingUnit` / `getAbilityUnitId` / `getPlayerId` / `getOwnerOfUnit` /
  `getBuffCastingUnit` / `createTimedLifeBuff` / `getSecondBuffId` /
  `for` / `if` / `getAbilityDataAsInteger` 均已注册，
  `generalPassives.json` / `RaiseDead.json` 给出死亡替代成对挂载先例，
  `dataDrivenPassives.json` 给出 `getBuffCastingUnit` 毒伤害来源先例。
  按「已用 `dataField`」口径复算全量剩余 274 行 / 112 个 code。
- 新增形状（D3）：`ABConditionIsStackingFlagSet` 一个 `ABCondition`
  顶层类型（独占 `.java` 文件），字段为 `ABIntegerCallback flags`
  与 `String flag`，在 `registerConditions` 注册 `isStackingFlagSet`。
  `evaluate` 只调用 `flags.callback(...)`（配置接
  `getAbilityDataAsInteger D`），按 `flag` 的位判定
  `(stackingFlags & bit) != 0`；位序 `DAMAGE=1` / `MOVEMENT=2` /
  `ATTACKRATE=4` / `KILLUNIT=8` 用 `if-else` 表达，
  未登记标志抛 `IllegalArgumentException`，无 `switch` / lambda /
  方法引用，不新增既有仿真类的字段或方法。
- 接线（D3）：`complexSummons.json` 的 `ANpa` 由「施法即召唤」改成
  `createTimedTickingBuff(buffId=getFirstBuffId,
  duration=getAbilityDuration)`：
  `onTickActions` 用 `periodicExecute(delaySeconds=rawFloat 1,
  unique=parasiteDot)` 配
  `damageTarget(source=getBuffCastingUnit, target=getBuffedUnit,
  damageType=MAGIC, damage=getAbilityDataAsFloat A)` 接 `Poi1`；
  `onAddActions` 用 `ATKSPD` + `negativeFloat(getAbilityDataAsFloat B)`
  与 `MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat C)` 接
  `Poi2` / `Poi3`，`stackingKey` 沿用
  `getStackingKeyFromAbilityData(dataField D, ATTACKRATE / MOVEMENT)`，
  并挂 `createDeathReplacementEffect` / `storeValueLocally(parasiteDre)` /
  `addDeathReplacementEffect(priority=rawPriority GENERALONDEATHACTIONS)`。
  死亡动作以 `if(isStackingFlagSet(flags=getAbilityDataAsInteger D,
  flag KILLUNIT))` 门控（`Poi4`），`thenActions` 先
  `createTimedLifeBuff(buffId=getSecondBuffId,
  duration=getAbilityCastTime, explode=rawBoolean false)`，
  再 `for(times=getAbilityDataAsInteger E)` 次
  `createUnit(id=getAbilityUnitId,
  playerIndex=getPlayerId(getOwnerOfUnit(getBuffCastingUnit)),
  loc=getUnitLocation(getDyingUnit))` 与
  `addBuff(target=getLastCreatedUnit, buff=getLastCreatedBuff)`；
  `elseActions` 显式为空表。`onRemoveActions` 配两个
  `removeNonStackingStatBuff` 与 `removeDeathReplacementEffect` 成对移除。
  末动作仍为 `addBuff(getAbilityTargetedUnit, getLastCreatedBuff)`。
  `[取舍]` 按 `BuffID1=BNpa,BNpm` 顺序把第一 buff 给寄生毒、
  第二 buff 给召唤单位定时生命；`createTimedLifeBuff` 的
  `explode` 槽补齐为 `rawBoolean false`；`periodicExecute` 的
  每秒间隔是引擎固定 tick 口径，不是资产时长；
  位序由四标签顺序与 `ANpa` 的 `DataD1=8` 推定，
  不声称与原版逐帧一致。
- 单测：新增 `IsStackingFlagSetContractTest` 覆盖注册契约、
  `KILLUNIT` 位命中（8 / 9）与未命中（1 / 0 / `-`）、
  四个标签各自位序、组合位与未登记标志分支；
  `ComplexSummonsConfigurationTest` 补
  `isStackingFlagSet` / `dataField D` / `KILLUNIT` /
  死亡替代形状 / `parasiteDot` / `getSecondBuffId` / `getDyingUnit`
  断言，并把「无硬编码时长」断言改为逐 `duration` 字段校验
  （允许 `periodicExecute` 的每秒 tick 字面量）。
  VM 定向 `--tests T1 --tests T2 --rerun-tasks` 为
  `BUILD SUCCESSFUL in 27s`；真红把
  `"type": "isStackingFlagSet"` 注入为 `"type": "isStackingFlagSetX"` →
  `BUILD FAILED in 24s`（`:core:test` failing tests），
  从 VM 备份还原后 `--rerun-tasks` `BUILD SUCCESSFUL in 24s`。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变（骨架计数 90 不变），
  `audit-abilities` 仍为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；
  表现绑定按里程碑口径（动作 type 含
  `Effect` / `Lightning` / `Splat` / `Sound` / `Art`）复算
  由 51 / 302 变为 **52 / 302**：原因是 `ANpa` 新增的
  `createDeathReplacementEffect` / `removeDeathReplacementEffect`
  的 type 名含 `Effect`，属宽口径文本命中，不是新增画面表现机制，
  不虚构对齐结论、不改动既有 51 个表现绑定 id。
  `Poi1`~`Poi4` 共 4 条缺口闭合，全量清单由
  274 行 / 112 个 code 收敛到 **270 行 / 111 个 code**，
  `ANpa` 从缺口清单消失；与前一批清单 diff 仅删除
  `complexSummons.json ANpa` 这一行。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 4 个变更手写 Java 文件无诊断、
  `check_openspec.py` 117 items validated、
  `openspec validate <change> --strict` valid、
  `validate --all --strict` 117 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 125 passed / 0 failed
  （VM 侧另有 8 个历史未归档 change 目录残留，按实测记录）；
  `warsmash.py test --lite` / `./gradlew build` /
  `warsmash.py verify --skip-build` 三步退出码均 0，
  `COVERAGE: TOTAL line 30974/119889 (25.84%)`、
  `OK: coverage gate passed`，新条件文件
  `COVERAGE: changed lines ABConditionIsStackingFlagSet.java 12/12 (100.00%)`、
  `COVERAGE: changed lines TOTAL 106/109 (97.25%), minimum 80.00%`
  与 `OK: changed-line gate passed`。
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
- 剩余边界：`stackFlags` 的「按攻击者叠加」、毒 dot 的「非致命」
  与不可驱散、`Iob5 允许攻击索引` 与其余无既有形状的语义字段
  仍未处理；`ANpa` 的死亡召唤由 `KILLUNIT` 位门控，
  不把 `createDeathReplacementEffect` 的宽口径表现计数命中
  冒充画面表现绑定升级，不声称与原版逐帧一致。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 归档本 change 并同步 `openspec/specs/parasite-killunit-behavior/spec.md`，
  由程序员手动决定远端同步时机。
