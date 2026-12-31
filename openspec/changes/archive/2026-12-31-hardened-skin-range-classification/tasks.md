# Tasks

## 1. 前置只读复核

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Ssk4` / `Ssk5` 语义行与 `DataD1=1` / `DataE1=1` 取值，
  并核对 `AbilityBuilderGsonBuilder` 已注册形状、
  `ABDamageTakenModificationListener` 的 `DAMAGEISRANGED` 键、
  `ABCallbackIsTriggeringDamageRanged` / `ABCallbackGetAbilityDataAsBoolean` /
  `ABConditionBool` 实现，复算缺口清单基线 292 行 / 118 个 code。
- [x] 1.3 只读复算三分台账、`warsmash.py audit-abilities` 输出、
  表现绑定 id 数与 `precisionAlignedBatch4.json` 的语义行缺口清单，
  确认 `PrecisionAlignedBatch4ConfigurationTest` 的条目数 / id 集合断言形状。

## 2. 接线批次

- [x] 2.1 按 D3 把 `Assk` 的 `if` 条件改为
  `and(f<(...), or(and(bool(...), bool(...)), and(not(bool(...)), bool(...))))`，
  命中动作与 `elseActions` 不变。验证：配置经
  `AbilityBuilderGsonBuilder.create()` 解析成功。
- [x] 2.2 同步 `PrecisionAlignedBatch4ConfigurationTest` 的布尔分类形状断言。
  验证：VM 定向 `--rerun-tasks` 为真绿，真红注入失败、还原后真绿。
- [x] 2.3 只读复算三分计数、表现绑定 id 数与本文件缺口清单前后变化，
  跑 `python tools/warsmash.py audit-abilities` 确认
  `behavior_ids` 与 `todo` 口径不变。验证：前后计数写入验收记录。
- [x] 2.4 行为变化时同步 `docs/explanation/ability-registration.md`，
  并把对照结论就地刷新到
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`
  （编号只增不重排），保持四向 See also 与链接有效。验证：文档链接门禁通过。

## 3. 集成验收

- [x] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2026-12-31-hardened-skin-range-classification --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行地图加载冒烟：纯配置变化沿用既有产物，用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批（2026-12-31，本机与 VM 实测）

- 本地提交 `dc74d504`（四件套、条件接线、单测与文档），提交时**未推送**；
  VM 全量同步后最小 git 基线（VM 本地提交，不在宿主机历史中），VM 工作区干净。
- 前置只读复核（1.1–1.3）：在 VM 上以 1.27a 正版资产解析
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`：
  `Assk`（Hardened Skin）的 `Ssk4`（`data=4`，包括远程伤害，`DataD1=1`）与
  `Ssk5`（`data=5`，包括近战伤害，`DataE1=1`）；
  确认 `ABDamageTakenModificationListener.onDamage` 把
  `ABLocalStoreKeys.DAMAGEISRANGED+castId` 放进 localStore，
  `ABCallbackIsTriggeringDamageRanged` 读该键，
  `ABCallbackGetAbilityDataAsBoolean` 以 `dataField` 读等级数据
  （`Integer.parseInt(data) == 1`），`bool` / `and` / `or` / `not`
  条件均已注册。按「已用 `dataField`」口径复算全量剩余
  292 行 / 118 个 code。
- 接线（D3）：`precisionAlignedBatch4.json` 的 `Assk` 命中条件由单一
  `f<` 改为 `and`：`condition1` 保持
  `f<(randomBoundedFloat(rawFloat 100), getAbilityDataAsFloat A)`（`Ssk1`），
  `condition2` 为 `or` 组合
  `and(bool(isTriggeringDamageRanged), bool(getAbilityDataAsBoolean D))`
  与 `and(not(bool(isTriggeringDamageRanged)), bool(getAbilityDataAsBoolean E))`；
  `thenActions` 仍为
  `reduceDamageTaken(amount=getAbilityDataAsFloat C, minimum=getAbilityDataAsFloat B)`，
  `elseActions` 显式为空表。不新增 Java 类型，
  `Ssk4` / `Ssk5` 经 `dataField D` / `E` 的布尔回调读取，不写成字面量；
  随机源仍为 `simulation.getSeededRandom()`，20 Hz 锁步确定性与
  渲染线程状态所有权不变。
- 单测：`PrecisionAlignedBatch4ConfigurationTest` 补 6 条布尔分类形状、
  `dataField D` / `E` 与 `or` 组合断言；VM 定向
  `--rerun-tasks` 为 `BUILD SUCCESSFUL in 28s`；
  真红把 `"getAbilityDataAsBoolean"` 注入为
  `"getAbilityDataAsBooleanX"` → `BUILD FAILED in 47s`
  （`:core:test` failing tests），从 VM 备份还原后
  `--rerun-tasks` `BUILD SUCCESSFUL in 26s`。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变（骨架计数 90 不变），
  `audit-abilities` 仍为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定 51 / 302 不变；
  `Ssk4` / `Ssk5` 缺口闭合，全量清单由 292 行 / 118 个 code
  收敛到 290 行 / 117 个 code（`Assk` 整行从清单消失）。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 1 个变更手写 Java 文件无诊断、
  `openspec validate <change> --strict` valid、`validate --all --strict`
  113 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 117 passed / 0 failed；
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`
  三步退出码均 0，覆盖率门 `OK: coverage gate passed`、
  变更行门禁 `TOTAL 74/77 (96.10%)` `OK: changed-line gate passed`
  （承接更早 change 的 Java 变更行）。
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
- 剩余边界：其余共享条目与 205 个字段近似接线中无既有形状的语义字段
  仍未处理；用 `isTriggeringDamageRanged` 表达两类伤害属本项目可表达口径，
  不声称与原版逐帧一致。不凭技能名猜列、不发明数值、
  不把字段近似接线冒充完整行为。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 归档本 change 并同步 `openspec/specs/hardened-skin-range-classification/spec.md`，
  由程序员手动决定远端同步时机。
