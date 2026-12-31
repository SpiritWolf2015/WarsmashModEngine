# Tasks

## 1. 前置只读复核

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose` 与
  `## MODIFIED Requirements` 口径修正。
- [x] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Ssk1`~`Ssk5` 语义行与 `DataA1`~`DataE1` 取值（100 / 3 / 12 / 1 / 1），
  并核对 `ABDamageTakenModificationListener` / `DamageModResult` /
  既有内部动作与 `ability-ward-duration-shape` 补形状先例，
  复算缺口清单基线 294 行 / 118 个 code。
- [x] 1.3 只读复算三分台账、`warsmash.py audit-abilities` 输出、
  表现绑定 id 数与 `precisionAlignedBatch4.json` 的语义行缺口清单，
  确认 `PrecisionAlignedBatch4ConfigurationTest` 的条目数 / id 集合断言形状。

## 2. 形状与接线批次

- [x] 2.1 按 D3 新增 `ABActionDamageTakenModificationReduceDamage` 顶层类型
  并在 `AbilityBuilderGsonBuilder.registerActions` 注册 `reduceDamageTaken`。
  验证：`python tools/check_all.py` 的 Java 形状 / 规模 / 格式门禁通过。
- [x] 2.2 按 D3 把 `Assk` 命中动作改为
  `reduceDamageTaken(amount=getAbilityDataAsFloat C, minimum=getAbilityDataAsFloat B)`，
  保留 `Ssk1` 的 `f<` 播种随机门控。验证：配置经
  `AbilityBuilderGsonBuilder.create()` 解析成功。
- [x] 2.3 新增 `ReduceDamageTakenContractTest` 覆盖减少 / 下限分支，
  同步 `PrecisionAlignedBatch4ConfigurationTest` 的形状断言。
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
  `openspec validate 2026-12-31-hardened-skin-damage-shape --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行地图加载冒烟：Java 变化后由 Gradle 重编译，用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批（2026-12-31，本机与 VM 实测）

- 本地提交 `ef8c6000`（四件套、新动作类型、注册、配置接线、单测与文档），
  提交时**未推送**；VM 全量同步后最小 git 基线（VM 本地提交，
  不在宿主机历史中），VM 工作区干净。
- 前置只读复核（1.1–1.3）：在 VM 上以 1.27a 正版资产解析
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`：
  `Assk`（Hardened Skin）行的 `DataA1=100`（`Ssk1`，减少伤害几率 (%)）、
  `DataB1=3`（`Ssk2`，最小伤害）、`DataC1=12`（`Ssk3`，忽略伤害）、
  `DataD1=1` / `DataE1=1`（`Ssk4` / `Ssk5`）；
  确认 `ABDamageTakenModificationListener` 把 `DamageModResult` 放进
  `ABLocalStoreKeys.DAMAGEMODRESULT+castId`，结果有 `computeFinalDamage()` /
  `addBonusDamage(float)`，既有内部动作只有倍率型。按「已用 `dataField`」口径
  复算全量剩余 294 行 / 118 个 code。
- 新增形状（D3）：`ABActionDamageTakenModificationReduceDamage` 顶层类型
  只声明 `amount` / `minimum` 两个 `ABFloatCallback`，`runAction` 取
  `DAMAGEMODRESULT`，以 `max(minimum, computeFinalDamage() - amount)`
  求目标伤害并用既有 `addBonusDamage(reduced - damage)` 把差值补回
  `bonusDamage`；不写 `baseDamage` / `damageMultiplier`、
  不破坏其它 listener 的乘法链，不新增顶层类型以外的成员、
  不新增 lambda / 方法引用 / 匿名类 / switch，H1/H2/H3/H4 与
  2000/200 有效行红线不变。
  新文件放在全小写的 `behavior.action.unitlisteners` 包
  （既有 `internalActions` 包名含大写，新增文件会触发 `FMT_NAMING`），
  `AbilityBuilderGsonBuilder` 追加 1 行注册与 1 个具体 import，
  并按全限定名重排 import 以满足 `FMT_IMPORT_ORDER`。
- 接线与口径修正（D3）：`precisionAlignedBatch4.json` 的 `Assk`
  保留 `if` + `f<` 比较 `randomBoundedFloat(rawFloat 100)` 与
  `getAbilityDataAsFloat A`（`Ssk1`）及显式空 `elseActions`，
  把 `thenActions` 由 `setDamageTakenMultiplier(rawFloat 0)` 改为
  `reduceDamageTaken(amount=getAbilityDataAsFloat C, minimum=getAbilityDataAsFloat B)`：
  `Ssk3` 只作减少量、`Ssk2` 只作下限，不写成字面量、不发明资产数值。
  主规格 `damage-reduction-chance-threshold` 由 MODIFIED delta 同步口径修正；
  随机源仍为 `simulation.getSeededRandom()`，20 Hz 锁步确定性与
  渲染线程状态所有权不变。
- 单测：新增 `ReduceDamageTakenContractTest` 覆盖减少（20→8）
  与下限（5+2→3）两个分支；`PrecisionAlignedBatch4ConfigurationTest`
  把 `setDamageTakenMultiplier` 断言改为 `reduceDamageTaken`，
  补 `dataField B` / `C` 断言。VM 定向 `--rerun-tasks` 为
  `BUILD SUCCESSFUL in 27s`（含 Java 重编译）；
  真红把 `"reduceDamageTaken"` 注入为 `"reduceDamageTakenX"` →
  `BUILD FAILED in 2m 29s`（`:core:test` failing tests），
  从 VM 备份还原后 `--rerun-tasks` `BUILD SUCCESSFUL in 48s`。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变（骨架计数 90 不变），
  `audit-abilities` 仍为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定 51 / 302 不变；
  `Ssk2` / `Ssk3` 缺口闭合，全量清单由 294 行 / 118 个 code
  收敛到 292 行 / 118 个 code；`Assk` 仍剩 `Ssk4` / `Ssk5` 两条边界。
- 本机：`check_all.py` 16 checks / 0 issues（首次 1 issue 为新增文件包名
  含大写的 `FMT_NAMING`，改用全小写包后收敛；随后 3 issue 为
  `FMT_IMPORT_ORDER`，按全限定名重排后收敛）、
  `check_java_format.py --base origin/main` 4 个变更手写 Java 文件无诊断、
  `openspec validate <change> --strict` valid、`validate --all --strict`
  112 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 115 passed / 0 failed；
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`
  三步退出码均 0，覆盖率 TOTAL line 30919/119857（25.80%）
  `OK: coverage gate passed`，变更行门禁
  `ABActionDamageTakenModificationReduceDamage 8/8`、
  `AbilityBuilderGsonBuilder 35/35`、`TOTAL 74/77 (96.10%)`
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
- 剩余边界：`Ssk4` / `Ssk5` 需远程 / 近战目标分类，
  既有 `isTriggeringDamageRanged` + `bool` 只能近似，本批不接；
  其余共享条目与 205 个字段近似接线中无既有形状的语义字段仍未处理。
  用 `bonusDamage` 承载减少后的伤害值属本项目可表达口径，
  不声称与原版逐帧一致；不凭技能名猜列、不发明数值、
  不把字段近似接线冒充完整行为。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 归档本 change 并同步 `openspec/specs/hardened-skin-damage-shape/spec.md`
  与 `openspec/specs/damage-reduction-chance-threshold/spec.md`，
  由程序员手动决定远端同步时机。
