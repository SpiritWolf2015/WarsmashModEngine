# Tasks

## 1. 前置只读复核

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Nrc1` / `Nrc2` 与 `Nsi1`~`Nsi4` 语义行与 `useSpecific` / `data` 列，
  并核对 `AbilityBuilderGsonBuilder` 已注册形状与 `generalPassives.json` 先例，
  复算缺口清单。
- [x] 1.3 只读复算三分台账、`warsmash.py audit-abilities --asset-codes` 输出、
  表现绑定 id 数与 `channelAbilities.json` 的语义行缺口清单，
  确认 `ChannelAbilitiesConfigurationTest` 的条目数 / id 集合断言形状。

## 2. 接线批次

- [x] 2.1 按 D3 把 `['ANrc','Aclf']` 拆成两个同文件条目，`ANrc` 动作不变。
- [x] 2.2 按 D3 给 `Aclf` 的 `createTimedBuff` 用既有
  `if` / `f<` / `randomBoundedFloat` / `getAbilityDataAsFloat B` /
  `preDamageListenerSetMiss` 形状接 `Nsi2`，并挂 / 摘 pre-damage listener。
- [x] 2.3 同步 `ChannelAbilitiesConfigurationTest` 的条目数 / id 集合与形状断言。
- [x] 2.4 只读复算三分计数、表现绑定 id 数与本文件缺口清单前后变化，
  跑 `python tools/warsmash.py audit-abilities --asset-codes <清单>` 确认
  `behavior_ids` 与 `todo` 口径不变。
- [x] 2.5 行为变化时同步 `docs/explanation/ability-registration.md`，
  并把对照结论就地刷新到
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`
  （编号只增不重排），保持四向 See also 与链接有效。

## 3. 集成验收

- [x] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2026-12-31-cloud-fog-chance-threshold --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行地图加载冒烟：纯配置变化沿用既有产物，用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批（2026-12-31，本机与 VM 实测）

- 本地提交 `c284096e`（四件套、条目拆分、配置接线、单测与文档），提交时**未推送**；
  VM 全量同步后最小 git 基线（VM 本地提交，不在宿主机历史中），VM 工作区干净。
- 前置只读复核（1.1–1.3）：在 VM 上以 1.27a 正版资产解析
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`：
  `ANrc`（Rain of Chaos）的 `Nrc1`（`data=1`，创造单位技能）/ `Nrc2`（`data=2`，创建单位数量），
  `Units\AbilityData.slk` 行 `DataA1=ANin` / `DataB1=2`；
  `Aclf`（Cloud of Fog）的 `Nsi1`（`data=1`，攻击防止）/ `Nsi2`（`data=2`，失误几率 (%)）/
  `Nsi3`（`data=3`，移动速度调整）/ `Nsi4`（`data=4`，攻击速度调整），
  `useSpecific=ANsi,ACsi,ANdh,Aclf,AIse,AIfg`，
  `Units\AbilityData.slk` 行 `Dur1=30` / `Area1=300` / `DataA1=2` /
  `DataB1=0` / `DataC1=0` / `DataD1=0`。
  确认 `createTimedBuff` 的 `onAddActions` / `onRemoveActions`、
  `createAttackPreDamageListener` / `addAttackPreDamageListener` /
  `removeAttackPreDamageListener` / `preDamageListenerSetMiss` / `if` / `f<` /
  `randomBoundedFloat` / `rawFloat` / `getBuffedUnit` / `rawPriority` 均已注册，
  `generalPassives.json` 给出同口径几率阈值与 `preDamageListenerSetMiss` 先例；
  `ABTimedBuff.onBuffAdd()` 以 `unit` 为 `caster` 执行 `onAddActions`。
  按更准确的「已用 `dataField`」口径复算全量剩余 302 行 / 119 个 code。
- 拆分与接线（D3）：`channelAbilities.json` 的 `['ANrc','Aclf']` 拆为
  两个同文件 `NORMAL_POINTTARGET` 条目（共 6 个条目），`ANrc` 动作不变；
  `Aclf` 的 `createTimedBuff` 增 `onAddActions`：`createAttackPreDamageListener`
  内 `if` + `f<` 比较 `randomBoundedFloat(rawFloat 100)` 与
  `getAbilityDataAsFloat B`（`Nsi2 失误几率 (%)`），命中才
  `preDamageListenerSetMiss(miss=rawBoolean true)`，再
  `addAttackPreDamageListener(targetUnit=getBuffedUnit, priority=STACKING)`；
  `onRemoveActions` 用 `removeAttackPreDamageListener` 同参摘除。
  `elseActions` 显式为空表；`DataB1=0` 即 0% 失误，资产数据下不改变既有行为。
  随机源为 `simulation.getSeededRandom()`，20 Hz 锁步确定性不变。
- 单测：`ChannelAbilitiesConfigurationTest` 条目数 5→6、id 集合断言更新，
  补 4 条几率 / 监听器形状断言；VM 定向 `--rerun-tasks` 为 `1 test / 0 failures`；
  真红把 `"f<"` 注入为 `"f<X"` → `BUILD FAILED`（1m28s，`:core:test FAILED`），
  从 VM 备份还原后 `--rerun-tasks` `BUILD SUCCESSFUL`（44s）。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变（骨架计数 90 不变），
  拆分只改条目归属不改 code 归属；
  `audit-abilities` 仍为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定 51 / 302 不变；
  `Aclf Nsi2` 缺口闭合，全量清单由 302 行 / 119 个 code
  收敛到 301 行 / 119 个 code；`ANrc Nrc1/Nrc2` 与
  `Aclf Nsi1/Nsi3/Nsi4` 仍为边界。
- 本机：`check_all.py` 16 checks / 0 issues、
  `openspec validate <change> --strict` valid、`validate --all --strict` 107 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 107 passed / 0 failed；
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`
  三步退出码均 0，覆盖率 TOTAL line 30890/119841（25.78%）
  `OK: coverage gate passed`，变更行门禁 `TOTAL 25/28 (89.29%)`
  `OK: changed-line gate passed`（承接更早 change 的 Java 变更行）。
- 地图加载冒烟：沿用本 VM 已记录的 GraalVM CE 25、
  `native-run-lib/libjawt.so` 临时替换（跑完还原）与安全文件名地图 / 绝对路径 ini 口径，
  `play --mode hotspot --window --nolog --ini <临时 ini> --loadfile Legends.w3m
  --wait 240 --steps 8` 命中 `WarsmashGdxMapScreen - Loaded` 且
  `OK: playtest log assertions passed`，两条
  `WARN: screenshot not captured` / `WARN: scripted input skipped` 与既有批次一致；
  此前基线 `orderIdString` 空值 `JassException` 在本批未复现，
  只报实测、不据此宣称已修复该既有问题。日志与截图不入库。
- 剩余边界：`ANrc` 的 `Nrc1` / `Nrc2`、`Aclf` 的 `Nsi1` / `Nsi3` / `Nsi4`
  无对应既有形状；失误挂到 buff 持有者的 pre-damage listener 属本项目可表达口径，
  不声称与原版作用对象与触发时机逐帧一致；不凭技能名猜列、不发明数值、
  不把字段近似接线冒充完整行为。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。
