# Tasks

## 1. 前置只读复核

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Idam` / `Iob2`~`Iob5` / `Idic` / `fak1`~`fak5` 语义行与 `useSpecific` / `data` 列，
  并核对 `AbilityBuilderGsonBuilder` 已注册形状与既有几率阈值先例，复算缺口清单。
- [x] 1.3 只读复算三分台账、`warsmash.py audit-abilities --asset-codes` 输出、
  表现绑定 id 数与 `unitAttackModifiers.json` 的语义行缺口清单，
  确认 `UnitAttackModifierConfigurationTest` 的条目数 / id 集合断言形状。

## 2. 接线批次

- [x] 2.1 按 D3 把 `['AIpb','AIsb','Afak']` 拆成 `['AIpb','Afak']` 与
  `['AIsb']` 两个同文件条目，前者动作不变。
- [x] 2.2 按 D3 给 `AIsb` 用既有 `if` / `f<` / `randomBoundedFloat` /
  `getAbilityDataAsFloat B` 形状接 `Iob2`。
- [x] 2.3 同步 `UnitAttackModifierConfigurationTest` 的条目数 / id 集合与形状断言。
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
  `openspec validate 2026-12-31-orb-spells-chance-threshold --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行地图加载冒烟：纯配置变化沿用既有产物，用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批（2026-12-31，本机与 VM 实测）

- 本地提交 `50b0d059`（四件套、条目拆分、配置接线、单测与文档），提交时**未推送**；
  VM 全量同步后最小 git 基线（VM 本地提交，不在宿主机历史中），VM 工作区干净。
- 前置只读复核（1.1–1.3）：在 VM 上以 1.27a 正版资产解析
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`：
  `AIsb`（Orb of Spells）的 `Idam`（`data=1`，伤害奖励）、
  `Iob2`（`data=2`，击中单位的几率(%)）、`Iob3`（`data=3`，击中英雄的几率(%)）、
  `Iob4`（`data=4`，击中召唤物的几率 (%)）、`Iob5`（`data=5`，允许攻击索引），
  `Iob2`~`Iob4` 的 `useSpecific=AIdf,AIll,AIsb`；
  `Units\AbilityData.slk` 行 `DataA1=6` / `DataB1=15` / `DataC1=5` /
  `DataD1=35` / `DataE1=2`。`AIpb` 的 `Idic(A,伤害奖励率)` 与
  `Afak` 的 `fak1`~`fak5` 同字母不同义。
  确认 `if` / `f<` / `randomBoundedFloat` / `rawFloat` / `getAbilityDataAsFloat` /
  `addBonusDamageDealt` 均已注册，`generalPassives.json` /
  `dataDrivenPassives.json` 给出同口径几率阈值先例；条件形状中没有
  英雄 / 召唤物目标分类，故 `Iob3` / `Iob4` 不可表达。
  按更准确的「已用 `dataField`」口径复算全量剩余 301 行 / 119 个 code。
- 拆分与接线（D3）：`unitAttackModifiers.json` 的 `['AIpb','AIsb','Afak']`
  拆为 `['AIpb','Afak']` 与 `['AIsb']` 两个同文件 `PASSIVE` 条目（共 5 个条目），
  前者动作不变；`AIsb` 的 `createAttackPreDamageListener.actions` 由平铺
  `addBonusDamageDealt(getAbilityDataAsFloat A)` 改为 `if` + `f<` 比较
  `randomBoundedFloat(rawFloat 100)` 与 `getAbilityDataAsFloat B`
  （`Iob2 击中单位的几率(%)`，资产取值 15），命中才 `addBonusDamageDealt(A)`；
  `elseActions` 显式为空表。随机源为 `simulation.getSeededRandom()`，
  20 Hz 锁步确定性不变。
- 单测：`UnitAttackModifierConfigurationTest` 条目数 4→5、id 集合断言更新，
  补 3 条几率形状与 `dataField B` 断言；VM 定向 `--rerun-tasks` 为
  `1 test / 0 failures`；真红把 `"f<"` 注入为 `"f<X"` →
  `BUILD FAILED`（2m40s，`:core:test FAILED`），从 VM 备份还原后
  `--rerun-tasks` `BUILD SUCCESSFUL`（49s）。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变（骨架计数 90 不变），
  拆分只改条目归属不改 code 归属；
  `audit-abilities` 仍为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定 51 / 302 不变；
  `AIsb Iob2` 缺口闭合，全量清单由 301 行 / 119 个 code
  收敛到 300 行 / 119 个 code；`AIsb` 仍剩 `Iob3` / `Iob4` / `Iob5` 三条边界。
- 本机：`check_all.py` 16 checks / 0 issues、
  `openspec validate <change> --strict` valid、`validate --all --strict` 108 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 108 passed / 0 failed；
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`
  三步退出码均 0，覆盖率 TOTAL line 30890/119841（25.78%）
  `OK: coverage gate passed`，变更行门禁 `TOTAL 25/28 (89.29%)`
  `OK: changed-line gate passed`（承接更早 change 的 Java 变更行）。
- 地图加载冒烟：沿用本 VM 已记录的 GraalVM CE 25、
  `native-run-lib/libjawt.so` 临时替换（跑完还原）与安全文件名地图 / 绝对路径 ini 口径，
  `play --mode hotspot --window --nolog --ini <临时 ini> --loadfile Legends.w3m
  --wait 240 --steps 8` 命中 `WarsmashGdxMapScreen - Loaded`，
  但仍是既有 `war3map.j:1993` → `OrderIdUtils.getOrderId` 的
  `orderIdString` 空值引发 `JassException` / `NullPointerException`，
  `warsmash.py play` 报 unexpected log marker；已归档
  `2026-12-30-ability-range-band-precision` 用基线 `fe094059` 配置复跑
  确认该异常非配置变更引入，上一批曾通过而本批复现，属既有 VM / 地图问题，
  只报实测、不虚构通过结论。临时 ini、地图副本、日志与截图均不入库。
- 剩余边界：`AIsb` 的 `Iob3` / `Iob4` 需英雄 / 召唤物目标分类条件、
  `Iob5` 无对应既有形状；`Assk` 所在的骨架文件与其余共享条目仍未处理。
  不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为，
  也不声称与原版逐帧一致。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。
