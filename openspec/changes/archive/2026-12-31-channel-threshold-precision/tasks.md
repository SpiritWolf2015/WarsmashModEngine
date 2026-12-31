# Tasks

## 1. 前置只读复核

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Rej1` / `Rej2` / `Rpb3`~`Rpb5` 语义行与 `data` 列，并核对
  `AbilityBuilderGsonBuilder` 已注册 `if` / `f>=` / `getUnitCurrentHp` /
  `getUnitCurrentMana` 等形状，按更准确的「已用 dataField 口径」复算缺口清单。
- [x] 1.3 只读复算三分台账、`warsmash.py audit-abilities --asset-codes` 输出、
  表现绑定 id 数与 `channelAbilities.json` 的语义行缺口清单，
  确认 `ChannelAbilitiesConfigurationTest` 的断言形状（含 `collectFieldTypes`）。

## 2. 接线批次

- [x] 2.1 按 D3 在 `channelAbilities.json` 内用既有 `if` / `f>=` /
  `getUnitCurrentHp` / `getUnitCurrentMana` 形状给 `Arpb` 接 `Rpb3` / `Rpb4`，
  数值一律经 `getAbilityDataAsFloat` 读取。
- [x] 2.2 同步 `ChannelAbilitiesConfigurationTest` 的解析契约断言。
- [x] 2.3 只读复算三分计数、表现绑定 id 数与本文件缺口清单前后变化，
  跑 `python tools/warsmash.py audit-abilities --asset-codes <清单>` 确认
  `behavior_ids` 与 `todo` 口径不变。
- [x] 2.4 行为变化时同步 `docs/explanation/ability-registration.md`，
  并把对照结论就地刷新到
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`
  （编号只增不重排），保持四向 See also 与链接有效。

## 3. 集成验收

- [x] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2026-12-31-channel-threshold-precision --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行地图加载冒烟：纯配置变化沿用既有产物，用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批（2026-12-31，本机与 VM 实测）

- 本地提交 `418f151b`（四件套、配置接线、单测与文档），提交时**未推送**；
  VM 全量同步后最小 git 基线（VM 本地提交，不在宿主机历史中），VM 工作区干净。
- 前置只读复核（1.1–1.3）：在 VM 上以 1.27a 正版资产解析
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`：
  `Arpb`（Replenish (Life & Mana)）的 `Rej1`（`data=1`，生命值取得）、
  `Rej2`（`data=2`，魔法点取得）、`Rpb3`（`data=3`，最小生命要求）、
  `Rpb4`（`data=4`，最小魔法要求）、`Rpb5`（`data=5`，施法者所控制的最多单位数量）；
  `Units\AbilityData.slk` 行 `Area1=700` / `Rng1=250` / `DataA1=25` /
  `DataB1=25` / `DataC1=0` / `DataD1=0` / `DataE1=5`。
  按更准确的「已用 `dataField`」口径（`dataField` /
  `percentageBooleanField` / `flatBooleanField` / `targetMeleeField` /
  `targetRangeField` 均计入已用列）复算全量剩余 309 行 / 122 个 code，
  确认 `if` / `f>=` / `getUnitCurrentHp` / `getUnitCurrentMana` /
  `getAbilityDataAsFloat` 均已注册，无需新增生产 Java。
- 接线形状（D3）：`Arpb` 的两个 `iterationActions` 由平铺 `heal(A)` / `addMp(B)`
  改为 `if` + `f>=`：分别以 `getUnitCurrentHp(getEnumUnit)` 与
  `getAbilityDataAsFloat C`、`getUnitCurrentMana(getEnumUnit)` 与
  `getAbilityDataAsFloat D` 比较后命中才执行；每个 `if` 显式给出
  `thenActions` 与空 `elseActions`。资产数据下 `DataC` / `DataD` 均为 0，
  即不设门槛；数值一律经数据回调读取。
- 单测：`ChannelAbilitiesConfigurationTest` 补 5 条既有形状与
  `dataField C/D` 断言；VM 定向 `--rerun-tasks` 为 `1 test / 0 failures`；
  真红把 `"f>="` 注入为 `"f>=X"` → `BUILD FAILED`（34s，`:core:test FAILED`），
  从 VM 备份还原后 `--rerun-tasks` `BUILD SUCCESSFUL`（41s）。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变；
  `audit-abilities` 仍为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定 51 / 302 不变；
  `channelAbilities.json` 的 `Arpb` 缺口由 3 行（`Rpb3` / `Rpb4` / `Rpb5`）
  收敛到 1 行（仅 `Rpb5`），全量清单由 309 行 / 122 个 code
  收敛到 307 行 / 122 个 code。
- 本机：`check_all.py` 16 checks / 0 issues、
  `openspec validate <change> --strict` valid、`validate --all --strict` 103 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 103 passed / 0 failed；
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`
  三步退出码均 0，覆盖率 TOTAL line 30849/119841（25.74%）
  `OK: coverage gate passed`，变更行门禁 `TOTAL 25/28 (89.29%)`
  `OK: changed-line gate passed`（承接上一 change 的 Java 变更行）。
- 地图加载冒烟：沿用本 VM 已记录的 GraalVM CE 25、
  `native-run-lib/libjawt.so` 临时替换（跑完还原）与安全文件名地图 / 绝对路径 ini 口径，
  `play --mode hotspot --window --nolog --ini <临时 ini> --loadfile Legends.w3m
  --wait 240 --steps 8` 命中 `WarsmashGdxMapScreen - Loaded`，
  但仍是既有 `war3map.j:1993` → `OrderIdUtils.getOrderId` 的
  `orderIdString` 空值引发 `JassException` / `NullPointerException`，
  `warsmash.py play` 报 unexpected log marker；已归档
  `2026-12-30-ability-range-band-precision` 用基线 `fe094059` 配置复跑
  确认该异常非配置变更引入，本批未引入新异常。
  `WARN: screenshot not captured` 与既有批次一致；**不虚构通过结论**。
  临时 ini、地图副本、日志与截图均不入库。
- 剩余边界：`Rpb5 施法者所控制的最多单位数量` 无对应既有计数 / 上限形状；
  `channelAbilities.json` 其它条目多为共享 id 条目或需新增形状者，
  按数据纪律登记边界，不凭技能名猜列、不发明数值、
  不把字段近似接线冒充完整行为，也不声称与原版逐帧一致。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。
