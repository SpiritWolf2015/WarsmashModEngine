# Tasks

## 1. 前置只读复核

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Tdg1`~`Tdg5`、`Eim1`~`Eim3` 语义行与 `data` 列，并核对
  `AbilityBuilderGsonBuilder` 已注册形状清单，确认 7 条缺口无需新增生产 Java。
- [x] 1.3 只读复算三分台账、`warsmash.py audit-abilities --asset-codes` 输出、
  表现绑定 id 数与 `hostileDotAuras.json` 的语义行缺口清单，确认解析契约单测断言形状。

## 2. 接线批次

- [x] 2.1 按 D3 在 `hostileDotAuras.json` 内用既有 `if` / `f<=` /
  `getDistanceBetweenLocations` / `getUnitLocation` 形状给 `Atdg` 接
  `Tdg2`~`Tdg5` 距离分级周期伤害，数值一律经 `getAbilityDataAsFloat` 读取。
- [x] 2.2 按 D3 用既有 `if` / `f>=` / `getUnitCurrentMana` 形状给
  `ANpi` / `Apig` 的 `subtractMp` 加 `Eim3 魔法缓冲要求` 门槛。
- [x] 2.3 同步 `HostileDotAuraConfigurationTest` 的解析契约断言，
  并只读复算三分计数、表现绑定 id 数与本文件缺口清单前后变化，
  跑 `python tools/warsmash.py audit-abilities --asset-codes <清单>` 确认
  `behavior_ids` 与 `todo` 口径不变。
- [x] 2.4 行为变化时同步 `docs/explanation/ability-registration.md`，
  并把对照结论就地刷新到
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`
  （编号只增不重排），保持四向 See also 与链接有效。

## 3. 集成验收

- [x] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2026-12-30-ability-range-band-precision --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行地图加载冒烟：纯配置变化沿用既有产物，用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批（2026-12-30，本机与 VM 实测）

- 本地提交 `81ec18b2`（四件套、配置接线、单测与文档），提交时**未推送**；
  VM 全量同步（`git -c core.autocrlf=false archive HEAD` + `git add -A` 刷新索引）
  后最小 git 基线 `9f9015ac`（VM 本地提交，不在宿主机历史中）；VM 工作区干净。
- 前置只读复核（1.1–1.3）：在 VM 上以 1.27a 正版资产抽取并解析
  `Units\AbilityMetaData.slk`（表头 X1=`ID`、X6=`data`、X8=`displayName`、X23=`useSpecific`）、
  `Units\AbilityData.slk` 与 `UI\WorldEditStrings.txt`：
  `Tdg1`~`Tdg5` 的 `data` 列依次为 1~5（`DataA`~`DataE`），语义为每秒伤害、
  中等伤害范围、中等的每秒伤害值、小伤害范围、较小的每秒伤害值；
  `Atdg` 行 `Area1=650` / `DataA1=7` / `DataB1=125` / `DataC1=50` / `DataD1=0` / `DataE1=0`；
  `Eim2`=每秒魔法消耗（`DataB`）、`Eim3`=魔法缓冲要求（`DataC`），
  `ANpi` / `Apig` 行 `DataA1=10` / `DataB1=0` / `DataC1=0`。
  `AbilityBuilderGsonBuilder` 已注册 `if` / `f<=` / `f>=` /
  `getDistanceBetweenLocations` / `getUnitLocation` / `getUnitCurrentMana` /
  `getAbilityDataAsFloat` / `damageTarget` / `subtractMp`，无需新增生产 Java。
- 接线形状（D3）：`Atdg` 的 `periodicActions` 用 `if` + `f<=` + 距离回调按
  `DataB`（中等伤害范围）取 `DataC`（中等的每秒伤害值）、按 `DataD`（小伤害范围）
  取 `DataE`（较小的每秒伤害值），其余取 `DataA`（每秒伤害）；
  `ANpi` / `Apig` 的 `subtractMp(DataB)` 由 `if` + `f>=` +
  `getUnitCurrentMana(getBuffCastingUnit)` 与 `DataC` 门槛控制，数值一律经数据回调读取。
  每个 `if` 均显式给出 `thenActions` 与 `elseActions`（`ABActionIf.runAction` 不判空）。
- 单测：`HostileDotAuraConfigurationTest` 补 9 条既有形状与 `dataField` C/D/E 断言；
  VM 定向 `--rerun-tasks` 为 `1 test / 0 failures`；真红把 `"f<="` 注入为 `"f<=X"`
  → `1 test completed, 1 failed` / `BUILD FAILED`（36s，断言行 31），
  从 VM 备份还原后 `--rerun-tasks` `BUILD SUCCESSFUL`（46s）。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变；
  `audit-abilities` 仍为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定 51 / 302 不变；
  `hostileDotAuras.json` 语义行缺口由 8 条收敛到 1 条（仅 `Apl3 灾祸守卫持续时间`），
  按同一只读脚本的全量清单由 457 行 / 184 个 code 收敛到 451 行 / 181 个 code
  （该全量口径与已归档续作的 124 / 313 清单范围不同，不据此对齐两者）。
- 本机：`check_java_format.py --base origin/main` 检查 1 个变更 Java 文件通过、
  `check_all.py` 16 checks / 0 issues、
  `openspec validate <change> --strict` valid、`validate --all --strict` 101 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 101 passed / 0 failed；
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`
  三步退出码均 0，覆盖率 TOTAL line 30741/119823（25.66%），
  `OK: coverage gate passed`，changed-line 门 0/0 SKIP。
- 剩余边界：`Aapl` 的 `Apl3 灾祸守卫持续时间` 无对应既有形状，按数据纪律登记；
  距离分级读法只按已确认字段名与 1.27a 数值接线，公开效果描述仅作旁证，
  不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为，
  也不声称与原版逐帧一致。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。

### 地图加载冒烟（2026-12-30 VM 实测，如实记录多次尝试）

VM 原先只有 OpenJDK 25 与 Gradle 缓存，`desktop:runGame` 因 native-image-agent
固定插桩而报 `native-image was not found`；补装 GraalVM CE 25.6.5.1 到 `/opt/graalvm`
后先遇到 `liblwjgl64.so` 对 `/opt/graalvm/lib/libjawt.so` 的
`SUNWprivate_1.1` 版本缺失（`LD_LIBRARY_PATH` / `LD_PRELOAD` 均无效），
临时用仓库 `native-run-lib/libjawt.so` 覆盖并跑完还原后游戏可启动。
`-Pargs` token 只允许 `[A-Za-z0-9._/\-=:]+`，`(4)Legends.w3m` 被拒，
故复制为安全文件名并用绝对路径 ini 加入 `[DataSources]`。

`play --mode hotspot --window --nolog --ini <临时 ini> --loadfile Legends.w3m
--wait 240 --steps 8` 实测：日志命中
`WarsmashGdxMapScreen - Loaded`，但 `warsmash.py play` 报
`ERROR: unexpected log marker: Exception in thread` / `JassException` /
`NullPointerException`，堆栈为 `war3map.j:1993 CreateNeutralPassiveBuildings`
→ `OrderIdUtils.getOrderId` 的 `orderIdString` 空值，与本批配置无关。
把 `hostileDotAuras.json` 还原到基线 `fe094059` 后以同一命令复跑，
日志行号与异常完全一致，确认非本变更引入；X11 自动化工具缺失的
`WARN: screenshot not captured` 与既有批次一致。
**不虚构通过结论**：地图加载标记命中，脚本断言因既有 VM / 地图 JASS 问题失败。
临时 ini、地图副本、日志与截图均不入库。

