# Tasks

## 1. 前置只读复核

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Icfd` / `Icfm` / `Icfx` 语义行与 `data` 列，并核对
  `AbilityBuilderGsonBuilder` 已注册 `createTimedTickingBuff` /
  `periodicExecute` / `if` / `f>=` / `getUnitCurrentMana` / `subtractMp` 等形状，
  复算缺口清单与骨架计数口径。
- [x] 1.3 只读复算三分台账、`warsmash.py audit-abilities --asset-codes` 输出、
  表现绑定 id 数与 `precisionAlignedSkeletonClearance.json` 的语义行缺口清单，
  确认 `PrecisionAlignedSkeletonClearanceConfigurationTest` 的既有断言形状。

## 2. 接线批次

- [x] 2.1 按 D3 在 `precisionAlignedSkeletonClearance.json` 内用既有
  `createTimedTickingBuff` / `periodicExecute` / `if` / `f>=` /
  `getUnitCurrentMana` / `subtractMp` 形状给 `AIcf` 接 `Icfx` 与 `Icfm`，
  数值一律经 `getAbilityDataAsFloat` 读取。
- [x] 2.2 同步 `PrecisionAlignedSkeletonClearanceConfigurationTest` 的解析契约断言。
- [x] 2.3 只读复算三分计数、表现绑定 id 数、骨架 id 集合与本文件缺口清单前后变化，
  跑 `python tools/warsmash.py audit-abilities --asset-codes <清单>` 确认
  `behavior_ids` 与 `todo` 口径不变。
- [x] 2.4 行为变化时同步 `docs/explanation/ability-registration.md`，
  并把对照结论就地刷新到
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`
  （编号只增不重排），保持四向 See also 与链接有效。

## 3. 集成验收

- [x] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2026-12-31-cloak-flames-threshold-precision --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行地图加载冒烟：纯配置变化沿用既有产物，用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批（2026-12-31，本机与 VM 实测）

- 本地提交 `53962aae`（四件套、配置接线、单测与文档），提交时**未推送**；
  VM 全量同步后最小 git 基线（VM 本地提交，不在宿主机历史中），VM 工作区干净。
- 前置只读复核（1.1–1.3）：在 VM 上以 1.27a 正版资产解析
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`：
  `AIcf`（ItemCloakOfFlames）的 `Icfd`（`data=1`，每个持续时间的伤害）、
  `Icfm`（`data=2`，每秒消耗魔法）、`Icfx`（`data=3`，额外魔法要求）；
  `Units\AbilityData.slk` 行 `Area1=160` / `DataA1=10` / `DataB1=0` / `DataC1=0`。
  确认 `createTimedTickingBuff` / `periodicExecute` / `if` / `f>=` /
  `getUnitCurrentMana` / `getBuffCastingUnit` / `subtractMp` / `addBuff` 均已注册，
  `hostileDotAuras.json` 与 `summonedWards.json` 给出同名形状先例；
  按更准确的「已用 `dataField`」口径复算全量剩余 305 行 / 120 个 code。
- 接线形状（D3）：`AIcf` 的 `onEndCasting` 由一次性范围 `damageTarget(A)` 改为
  `createTimedTickingBuff` + `periodicExecute(delaySeconds=rawFloat 1)`，
  内层 `if` + `f>=` 比较 `getUnitCurrentMana(getBuffCastingUnit)` 与
  `getAbilityDataAsFloat C`（`Icfx 额外魔法要求`），命中才执行范围
  `damageTarget(getAbilityDataAsFloat A)`（`Icfd 每个持续时间的伤害`）与
  `subtractMp(getBuffCastingUnit, getAbilityDataAsFloat B)`（`Icfm 每秒消耗魔法`），
  末尾 `addBuff(getCastingUnit, getLastCreatedBuff)`；`elseActions` 显式为空表。
  资产数据下 `DataB=0` / `DataC=0` 即不设门槛也不扣魔。
- 单测：`PrecisionAlignedSkeletonClearanceConfigurationTest` 补 6 条周期 / 阈值形状
  与 `dataField B/C` 断言；VM 定向 `--rerun-tasks` 为 `1 test / 0 failures`；
  真红把 `"f>="` 注入为 `"f>=X"` → `BUILD FAILED`（44s，`:core:test FAILED`），
  从 VM 备份还原后 `--rerun-tasks` `BUILD SUCCESSFUL`（48s）。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变（骨架计数 90 与
  P1 已迁出的 7 个 id 集合不变，定向单测复核其不在两个批次文件中）；
  `audit-abilities` 仍为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定 51 / 302 不变；
  `AIcf` 的 2 条缺口（`Icfm` / `Icfx`）清零，全量清单由 305 行 / 120 个 code
  收敛到 303 行 / 119 个 code。同文件 `ANht` 的 `Roa5` / `Roa6` / `Roa7`
  仍为边界（`Roa7` 的 `data=7` 超出 `DataFieldLetter` A~F 可表达范围），
  规格 scenario 已就地更正为「`AIcf` 缺口行闭合」而非「该文件清单为空」。
- 本机：`check_all.py` 16 checks / 0 issues、
  `openspec validate <change> --strict` valid、`validate --all --strict` 105 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 105 passed / 0 failed；
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`
  三步退出码均 0，覆盖率 TOTAL line 30889/119841（25.77%）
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
  确认该异常非配置变更引入，本批未引入新异常。
  `WARN: screenshot not captured` 与既有批次一致；**不虚构通过结论**。
  临时 ini、地图副本、日志与截图均不入库。
- 剩余边界：`ANht` 的 `Roa5` / `Roa6` / `Roa7` 无对应既有形状；
  其余文件缺口仍多为共享 id 条目或需新增形状者。
  不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为，
  也不声称与原版逐帧一致。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。
