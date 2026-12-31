# Tasks

## 1. 前置只读复核

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Ssk1`~`Ssk5` 语义行与 `useSpecific` / `data` 列，
  并核对 `AbilityBuilderGsonBuilder` 已注册形状与既有几率阈值、
  伤害修改监听器先例，复算缺口清单基线 300 行 / 119 个 code。
- [x] 1.3 只读复算三分台账、`warsmash.py audit-abilities --asset-codes` 输出、
  表现绑定 id 数与 `precisionAlignedBatch4.json` 的语义行缺口清单，
  确认 `PrecisionAlignedBatch4ConfigurationTest` 的条目数 / id 集合断言形状。

## 2. 接线批次

- [x] 2.1 按 D3 把 9 id 共享条目拆成 `['Assk']` 与其余 8 个 id 两个同文件条目，
  后者动作不变。验证：配置经 `AbilityBuilderGsonBuilder.create()` 解析成功，
  无 id 在两个文件重复注册。
- [x] 2.2 按 D3 给 `Assk` 用既有 `if` / `f<` / `randomBoundedFloat` /
  `getAbilityDataAsFloat A` / `createDamageTakenModificationListener` /
  `addDamageTakenModificationListener` / `removeDamageTakenModificationListener` /
  `setDamageTakenMultiplier` 形状接 `Ssk1`。验证：定向解析契约单测通过，
  形状断言覆盖几率条件与 `dataField A`。
- [x] 2.3 同步 `PrecisionAlignedBatch4ConfigurationTest` 的条目数 / id 集合与形状断言。
  验证：VM 定向 `--rerun-tasks` 为 `1 test / 0 failures`，真红注入失败、还原后真绿。
- [x] 2.4 只读复算三分计数、表现绑定 id 数与本文件缺口清单前后变化，
  跑 `python tools/warsmash.py audit-abilities --asset-codes <清单>` 确认
  `behavior_ids` 与 `todo` 口径不变。验证：前后计数写入验收记录。
- [x] 2.5 行为变化时同步 `docs/explanation/ability-registration.md`，
  并把对照结论就地刷新到
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`
  （编号只增不重排），保持四向 See also 与链接有效。验证：文档链接门禁通过。

## 3. 集成验收

- [x] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2026-12-31-damage-reduction-chance-threshold --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行地图加载冒烟：纯配置变化沿用既有产物，用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批（2026-12-31，本机与 VM 实测）

- 本地提交 `69d3d96a`（四件套、条目拆分、配置接线、单测与文档），提交时**未推送**；
  VM 全量同步后最小 git 基线（VM 本地提交，不在宿主机历史中），VM 工作区干净。
- 前置只读复核（1.1–1.3）：在 VM 上以 1.27a 正版资产解析
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`：
  `Assk` 的 `Ssk1`（`data=1`，减少伤害几率 (%)）、`Ssk2`（`data=2`，最小伤害）、
  `Ssk3`（`data=3`，忽略伤害）、`Ssk4`（`data=4`，包括远程伤害）、
  `Ssk5`（`data=5`，包括近战伤害）；确认 `if` / `f<` /
  `randomBoundedFloat` / `rawFloat` / `getAbilityDataAsFloat` /
  `createDamageTakenModificationListener` / `addDamageTakenModificationListener` /
  `removeDamageTakenModificationListener` / `setDamageTakenMultiplier` /
  `createTimedBuff` 的 `onAddActions` / `onRemoveActions` 均已注册，
  `cloud-fog` 的 `Aclf` 与 `generalPassives.json` 给出同族先例；
  条件形状中没有远程 / 近战目标分类，也没有「最小伤害 / 忽略伤害数量」动作，
  故 `Ssk2`~`Ssk5` 不可完整表达。按更准确的「已用 `dataField`」口径
  复算全量剩余 300 行 / 119 个 code。
- 拆分与接线（D3）：`precisionAlignedBatch4.json` 的 9 id 共享条目
  拆为 `['Assk']` 与其余 8 个 id 两个同文件 `NORMAL_UNITTARGET` 条目
  （共 3 个条目），后者动作不变；`['Assk']` 的 `createTimedBuff` 补
  `onAddActions` / `onRemoveActions`：`createDamageTakenModificationListener`
  内以 `if` + `f<` 比较 `randomBoundedFloat(rawFloat 100)` 与
  `getAbilityDataAsFloat A`（`Ssk1 减少伤害几率 (%)`），命中才
  `setDamageTakenMultiplier(rawFloat 0)`（形状常量，表示忽略本次伤害），
  `elseActions` 显式为空表；监听器经
  `addDamageTakenModificationListener` / `removeDamageTakenModificationListener`
  挂到 `getBuffedUnit` 并随 buff 生命周期移除。随机源为
  `simulation.getSeededRandom()`，20 Hz 锁步确定性不变。
- 单测：`PrecisionAlignedBatch4ConfigurationTest` 条目数 2→3、
  id 集合断言更新，补 6 条几率形状与 `dataField A` 断言；VM 定向
  `--rerun-tasks` 为 `BUILD SUCCESSFUL`（45s）；真红把 `"f<"` 注入为
  `"f<X"` → `BUILD FAILED in 28s`（`1 test, 1 failed`），
  从 VM 备份还原后 `--rerun-tasks` `BUILD SUCCESSFUL in 25s`。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变（骨架计数 90 不变），
  拆分只改条目归属不改 code 归属；
  `audit-abilities` 仍为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定 51 / 302 不变；
  `Assk Ssk1` 缺口闭合，全量清单由 300 行 / 119 个 code
  收敛到 299 行 / 119 个 code；`Assk` 仍剩 `Ssk2` / `Ssk3` / `Ssk4` / `Ssk5`
  四条边界。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 1 个变更手写 Java 文件无诊断、
  `openspec validate <change> --strict` valid、`validate --all --strict`
  109 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 109 passed / 0 failed；
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`
  三步退出码均 0，覆盖率 TOTAL line 30896/119841（25.78%）
  `OK: coverage gate passed`，变更行门禁 `TOTAL 25/28 (89.29%)`
  `OK: changed-line gate passed`（承接更早 change 的 Java 变更行）。
- 地图加载冒烟：沿用本 VM 已记录的 GraalVM CE 25、
  `native-run-lib/libjawt.so` 临时替换（跑完还原）、`DISPLAY=:0` /
  `XAUTHORITY`、安全文件名地图与绝对路径 ini 口径，
  `play --mode hotspot --window --nolog --ini <临时 ini> --loadfile Legends.w3m
  --wait 180 --steps 8` 命中 `WarsmashGdxMapScreen - Loaded`，
  但仍是既有 `war3map.j` → `OrderIdUtils.getOrderId` 的
  `orderIdString` 空值引发 `JassException` / `NullPointerException`，
  `warsmash.py play` 报 unexpected log marker（退出码 2）；
  已归档批次用基线配置复跑确认该异常非配置变更引入，属既有 VM / 地图问题，
  只报实测、不虚构通过结论。临时 ini、日志与截图均不入库。
- 剩余边界：`Ssk2` / `Ssk3` 缺「最小伤害 / 忽略伤害数量」既有形状，
  `Ssk4` / `Ssk5` 需远程 / 近战目标分类条件；同条目其余 8 个 id 的语义缺口、
  `Assk` 以外的共享骨架条目与其余 205 个字段近似接线中无既有形状的语义字段
  仍未处理。不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为，
  也不声称与原版逐帧一致。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 归档本 change 并同步 `openspec/specs/damage-reduction-chance-threshold/spec.md`，
  由程序员手动决定远端同步时机。
