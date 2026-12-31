# Tasks

## 1. 前置只读复核

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Hbn1` / `Hbn2` / `Uhf1` / `Uhf2` 语义行与 `useSpecific` / `data` 列，
  并核对 `AbilityBuilderGsonBuilder` 已注册形状与 `generalPassives.json` 的
  成对 stat buff 先例，复算缺口清单基线 299 行 / 119 个 code。
- [x] 1.3 只读复算三分台账、`warsmash.py audit-abilities` 输出、
  表现绑定 id 数与 `channelAbilities.json` 的语义行缺口清单，
  确认 `ChannelAbilitiesConfigurationTest` 的条目数 / id 集合断言形状。

## 2. 接线批次

- [x] 2.1 按 D3 把 `['ANsu','Aams','Apsh','Auhf']` 拆成 `['ANsu','Aams']`、
  `['Apsh']` 与 `['Auhf']` 三个同文件条目，前者动作不变。
  验证：配置经 `AbilityBuilderGsonBuilder.create()` 解析成功，无 id 跨文件重复注册。
- [x] 2.2 按 D3 给 `Apsh` / `Auhf` 用既有 `createNonStackingStatBuff` /
  `addNonStackingStatBuff` / `removeNonStackingStatBuff` /
  `getNonStackingStatBuffTypeFromString` / `negativeFloat` /
  `getAbilityDataAsFloat` / `storeValueLocally` 形状接 `Hbn1` / `Hbn2` / `Uhf1`。
  验证：定向解析契约单测通过，形状断言覆盖字段与成对移除。
- [x] 2.3 同步 `ChannelAbilitiesConfigurationTest` 的条目数 / id 集合与形状断言。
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
  `openspec validate 2026-12-31-speed-stat-buff-wiring --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行地图加载冒烟：纯配置变化沿用既有产物，用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批（2026-12-31，本机与 VM 实测）

- 本地提交 `08d24f4b`（四件套、条目拆分、配置接线、单测与文档），提交时**未推送**；
  VM 全量同步后最小 git 基线（VM 本地提交，不在宿主机历史中），VM 工作区干净。
- 前置只读复核（1.1–1.3）：在 VM 上以 1.27a 正版资产解析
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`：
  `Apsh` 的 `Hbn1`（`data=1`，移动速度减少 (%)）/ `Hbn2`（`data=2`，攻击速度减少 (%)），
  `Auhf` 的 `Uhf1`（`data=1`，攻击速度奖励 (%)）/ `Uhf2`（`data=2`，每秒伤害）；
  确认 `createNonStackingStatBuff` / `addNonStackingStatBuff` /
  `removeNonStackingStatBuff` / `getNonStackingStatBuffTypeFromString` /
  `getAllowStackingKey` / `getLastCreatedNonStackingStatBuff` /
  `getStoredNonStackingStatBuffByKey` / `storeValueLocally` /
  `negativeFloat` / `getAbilityDataAsFloat` 均已注册，
  `generalPassives.json` 给出成对创建 / 保存 / 移除先例、
  `cloud-fog` 给出 buff 生命周期内挂载先例。按更准确的「已用 `dataField`」口径
  复算全量剩余 299 行 / 119 个 code。
- 拆分与接线（D3）：`channelAbilities.json` 的 `['ANsu','Aams','Apsh','Auhf']`
  拆为 `['ANsu','Aams']`（动作不变）、`['Apsh']`、`['Auhf']` 三个同文件
  `NORMAL_NOTARGET` 条目（共 8 个条目）。后两者的 `createTimedBuff` 补
  `onAddActions` / `onRemoveActions`：`Apsh` 用
  `MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat A)` 接 `Hbn1`、
  `ATKSPD` + `negativeFloat(getAbilityDataAsFloat B)` 接 `Hbn2`，
  `Auhf` 用 `ATKSPD` + `getAbilityDataAsFloat A` 接 `Uhf1`；
  每个创建动作经 `addNonStackingStatBuff(getBuffedUnit, ...)` 挂载、
  `storeValueLocally` 保存，并由 `removeNonStackingStatBuff` 配
  `getStoredNonStackingStatBuffByKey` 成对移除。
  `buffType` 字符串是既有 `NonStackingStatBuffType` 枚举名，
  `negativeFloat` 表示减少，不是发明的资产数值；不新增枚举值、不改生产 Java，
  20 Hz 锁步确定性与渲染线程状态所有权不变。
- 单测：`ChannelAbilitiesConfigurationTest` 条目数 6→8、id 集合断言更新，
  补 6 条 stat buff 形状与 `dataField A` / `B` 断言；VM 定向
  `--rerun-tasks` 为 `BUILD SUCCESSFUL in 29s`；
  首次真红尝试注入 `"ATKSPDX"` 枚举名未使测试失败（`rawString` 在解析契约
  单测中不求值），改用动作类型注入 `"createNonStackingStatBuffX"` 后
  `BUILD FAILED in 25s`（RED_EXIT=1），从 VM 备份还原后
  `--rerun-tasks` `BUILD SUCCESSFUL in 24s`。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变（骨架计数 90 不变），
  拆分只改条目归属不改 code 归属；
  `audit-abilities` 仍为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定 51 / 302 不变；
  `Hbn1` / `Hbn2` / `Uhf1` 三条缺口闭合，全量清单由 299 行 / 119 个 code
  收敛到 296 行 / 118 个 code（`Apsh` 从清单消失，`Auhf` 仍剩 `Uhf2`）。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 1 个变更手写 Java 文件无诊断、
  `openspec validate <change> --strict` valid、`validate --all --strict`
  110 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 111 passed / 0 failed；
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`
  三步退出码均 0，覆盖率 TOTAL line 30897/119841（25.78%）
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
- 剩余边界：`Uhf2 每秒伤害` 需周期伤害与作用域判定，
  `Aams` / `ANsu` 的既有缺口、其余共享条目与
  205 个字段近似接线中无既有形状的语义字段仍未处理。
  不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为，
  也不声称与原版逐帧一致。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 归档本 change 并同步 `openspec/specs/speed-stat-buff-wiring/spec.md`，
  由程序员手动决定远端同步时机。
