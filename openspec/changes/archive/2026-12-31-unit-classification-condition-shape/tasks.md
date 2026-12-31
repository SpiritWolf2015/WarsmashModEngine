# Tasks

## 1. 前置只读复核

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Idam` / `Iob2`~`Iob5` 语义行与 `useSpecific` / `data` 列，
  并核对 `AbilityBuilderGsonBuilder` 已注册形状、`ABCondition` 接口、
  `CUnit.isHero()` / `getClassifications()` 与
  `2026-12-31-ability-ward-duration-shape` 的补形状先例，
  复算缺口清单基线 296 行 / 118 个 code。
- [x] 1.3 只读复算三分台账、`warsmash.py audit-abilities` 输出、
  表现绑定 id 数与 `unitAttackModifiers.json` 的语义行缺口清单，
  确认 `UnitAttackModifierConfigurationTest` 的条目数 / id 集合断言形状。

## 2. 形状与接线批次

- [x] 2.1 按 D3 新增 `ABConditionIsUnitHero` / `ABConditionIsUnitSummoned`
  两个顶层类型并在 `AbilityBuilderGsonBuilder.registerConditions` 注册
  `isUnitHero` / `isUnitSummoned`。验证：`python tools/check_all.py` 的
  Java 形状 / 规模 / 格式门禁通过。
- [x] 2.2 按 D3 给 `AIsb` 用既有 `storeValueLocally` / `randomBoundedFloat` /
  `getStoredFloatByKey` / `and` / `not` / `f<` / `getAbilityDataAsFloat` /
  `addBonusDamageDealt` / `getAttackedUnit` 与新条件形状接 `Iob3` / `Iob4`。
  验证：配置经 `AbilityBuilderGsonBuilder.create()` 解析成功。
- [x] 2.3 新增 `UnitClassificationConditionContractTest` 覆盖新增条件类型与注册形状，
  同步 `UnitAttackModifierConfigurationTest` 的形状断言。
  验证：VM 定向 `--rerun-tasks` 为真绿，真红注入失败、还原后真绿；
  `warsmash.py verify --skip-build` 的覆盖率与变更行门禁通过。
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
  `openspec validate 2026-12-31-unit-classification-condition-shape --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行地图加载冒烟：Java 变化后由 Gradle 重编译，用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批（2026-12-31，本机与 VM 实测）

- 本地提交 `90ccfdcf`（四件套、两个新条件类型、注册、配置接线、单测与文档）
  与 `10eab9c7`（收敛契约单测行宽格式），提交时**未推送**；
  VM 全量同步后最小 git 基线（VM 本地提交，不在宿主机历史中），VM 工作区干净。
- 前置只读复核（1.1–1.3）：在 VM 上以 1.27a 正版资产解析
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`：
  `AIsb` 的 `Idam`（`data=1`，伤害奖励）、`Iob2`（`data=2`，击中单位的几率 (%)）、
  `Iob3`（`data=3`，击中英雄的几率 (%)）、`Iob4`（`data=4`，击中召唤物的几率 (%)）、
  `Iob5`（`data=5`，允许攻击索引）；确认 `ABCondition` 接口只有一个 `evaluate`，
  `CUnit.isHero()` 与 `CUnit.getClassifications()` 已存在，
  `CUnitClassification.SUMMONED` 由既有召唤类能力写入，
  `2026-12-31-ability-ward-duration-shape` 给出「补最小 Java 形状 +
  契约单测 + 变更行覆盖率门禁」先例。按「已用 `dataField`」口径
  复算全量剩余 296 行 / 118 个 code。
- 新增形状（D3）：`ABConditionIsUnitHero` / `ABConditionIsUnitSummoned`
  两个顶层类型各只声明一个 `ABUnitCallback unit`，`evaluate` 取回调单位，
  `null` 返回 `false`，否则分别返回 `theUnit.isHero()` 与
  `theUnit.getClassifications().contains(CUnitClassification.SUMMONED)`；
  `AbilityBuilderGsonBuilder.registerConditions` 追加 `isUnitHero` /
  `isUnitSummoned` 两个 `registerSubtype`。不新增顶层类型以外的成员、
  不新增 lambda / 方法引用 / 匿名类 / switch，H1/H2/H3/H4 与
  2000/200 有效行红线不变。
- 结构等价排版整改：触及的 `AbilityBuilderGsonBuilder.java` 按增量 ratchet
  「改动到哪个文件就收敛哪个文件」把 60 个通配符 import 展开为 479 个
  具体 import（无重复简单名、无未使用 import）、空格缩进改 TAB、
  行尾空白 / 连续空行 / 行宽收敛，行数 865 → 1243；
  注册链语义与类型结构不变，VM Java 重编译 BUILD SUCCESSFUL 验证无歧义。
- 接线（D3）：`unitAttackModifiers.json` 的 `AIsb` 先
  `storeValueLocally(rawString orbRoll, randomBoundedFloat(rawFloat 100))`
  只取一次播种随机数，再三个 `if` + `and` / `not` / `f<` 组合按目标分类
  比较 `getStoredFloatByKey(orbRoll)` 与 `getAbilityDataAsFloat B` / `C` / `D`，
  命中才 `addBonusDamageDealt(getAbilityDataAsFloat A)`，
  `elseActions` 显式为空表。三条分类互斥且共用一次随机数，
  随机源仍为 `simulation.getSeededRandom()`，条件只读单位属性，
  20 Hz 锁步确定性与渲染线程状态所有权不变。
- 单测：新增 `UnitClassificationConditionContractTest` 验证两个条件的
  Gson 注册契约与空单位分支；`UnitAttackModifierConfigurationTest`
  补 5 条分类形状 / 共享骰 / `dataField C` / `D` 断言。VM 定向
  `--rerun-tasks` 为 `BUILD SUCCESSFUL in 28s`（含 Java 重编译）；
  真红把 `"isUnitHero"` 注入为 `"isUnitHeroX"` → `BUILD FAILED in 50s`
  （`:core:test` failing tests），从 VM 备份还原后
  `--rerun-tasks` `BUILD SUCCESSFUL in 24s`。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变（骨架计数 90 不变），
  `audit-abilities` 仍为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定 51 / 302 不变；
  `AIsb Iob3` / `Iob4` 缺口闭合，全量清单由 296 行 / 118 个 code
  收敛到 294 行 / 118 个 code；`AIsb` 仍剩 `Iob5` 一条边界。
- 本机：`check_all.py` 16 checks / 0 issues（首次 1 issue 为契约单测
  行宽 121 字符，由 `10eab9c7` 收敛）、
  `check_java_format.py --base origin/main` 3 个变更手写 Java 文件无诊断、
  `openspec validate <change> --strict` valid、`validate --all --strict`
  111 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 113 passed / 0 failed；
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`
  三步退出码均 0，覆盖率 TOTAL line 30911/119849（25.79%）
  `OK: coverage gate passed`，变更行门禁
  `ABConditionIsUnitHero 3/3`、`ABConditionIsUnitSummoned 3/3`、
  `AbilityBuilderGsonBuilder 34/34`、`TOTAL 65/68 (95.59%)`
  `OK: changed-line gate passed`。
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
- 剩余边界：`Iob5 允许攻击索引` 无对应既有形状，
  其余共享条目与 205 个字段近似接线中无既有形状的语义字段仍未处理；
  一次播种随机数 + 三类互斥比较属本项目可表达口径，
  不声称与原版逐帧一致。不凭技能名猜列、不发明数值、
  不把字段近似接线冒充完整行为。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 归档本 change 并同步 `openspec/specs/unit-classification-condition-shape/spec.md`，
  由程序员手动决定远端同步时机。
