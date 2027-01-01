# Tasks

## 1. 前置只读复核

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Poi4` / `Spo4` 的 `type=stackFlags` / `useSpecific` / `data` 列、
  `DataD1` 取值与四个 `WESTRING_UE_STACKFLAGS_*` 标签顺序，
  并核对 `NonStackingStatBuff` 的叠加键语义、
  `ABCallbackGetAbilityDataAsInteger` 的 `LEVELDATA` 读取先例、
  `AbilityBuilderGsonBuilder.registerStringCallbacks` 注册点，
  复算缺口清单基线 278 行 / 116 个 code。
- [x] 1.3 只读复算三分台账、`warsmash.py audit-abilities` 输出、
  表现绑定 id 数与 `unitAttackModifiers.json` 的语义行缺口清单，
  确认 `UnitAttackModifierConfigurationTest` 的条目数 / id 集合断言形状
  与新增契约单测的可复算 localStore 形状。

## 2. 接线批次

- [x] 2.1 按 D3 新增一个 `ABStringCallback` 顶层类型并注册
  `getStackingKeyFromAbilityData`，不改既有仿真类字段与方法。
  验证：`AbilityBuilderGsonBuilder.create()` 解析成功，热更语法子集门禁通过。
- [x] 2.2 按 D3 把 `unitAttackModifiers.json` 两个毒球条目的四处
  `stackingKey(getAllowStackingKey)` 换成新形状，带 `dataField D`
  与 `MOVEMENT` / `ATTACKRATE` 标志；其余结构不变。
  验证：配置经 `AbilityBuilderGsonBuilder.create()` 解析成功，
  无 id 跨文件重复注册。
- [x] 2.3 新增 `StackingKeyFromAbilityDataContractTest` 覆盖注册契约与
  位命中 / 未命中 / 标签位序分支，并同步
  `UnitAttackModifierConfigurationTest` 的形状断言。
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
  `openspec validate 2027-01-01-poison-stacking-key-shape --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率 / 变更行实测输出
  （重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行地图加载冒烟：沿用既有产物与脚本化路径，
  用 `warsmash.py play` 断言地图加载标记，记录日志与截图实测结果；
  日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批（2027-01-01，本机与 VM 实测）

- 本地提交 `0de4b21e`（四件套、新回调形状、注册、配置接线、单测与文档），
  提交时**未推送**；VM 全量同步后最小 git 基线（VM 本地提交，
  不在宿主机历史中），VM 工作区干净。
- 前置只读复核（1.1–1.3）：在 VM 上以 1.27a 正版资产解析
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`：
  `Poi4` / `Spo4` 的 `type=stackFlags`、`data=4`、标签「叠加类型」，
  `Poi4` 的 `useSpecific` 为 `Apoi,Apo2,Aven,ACvs,ANpa`，
  `Spo4` 为 `Aspo`；四个目标 code 的 `DataD1=1`，`ANpa` 的 `DataD1=8`。
  `WESTRING_UE_STACKFLAGS_DAMAGE` / `MOVEMENT` / `ATTACKRATE` / `KILLUNIT`
  在 `UI\WorldEditStrings.txt` 的 5653–5656 行依次为伤害 / 移动 /
  攻击率 / 杀死单位，对应位序 1 / 2 / 4 / 8。
  确认 `NonStackingStatBuff.ALLOW_STACKING_KEY` 允许叠加、
  固定键让同类属性按既有 `CUnit` 合并口径不叠加；
  `ABCallbackGetAbilityDataAsInteger` 从 `LEVELDATA` / `CURRENTLEVEL`
  读 `dataField` 整数且 `-` 视作 0；`registerStringCallbacks`
  是字符串回调的注册点。按「已用 `dataField`」口径复算全量剩余
  278 行 / 116 个 code。
- 新增形状（D3）：`ABCallbackGetStackingKeyFromAbilityData` 一个
  `ABStringCallback` 顶层类型（独占 `.java` 文件），字段为
  `DataFieldLetter dataField` / `String flag` /
  `ABStringCallback nonStackingKey`，在
  `AbilityBuilderGsonBuilder.registerStringCallbacks` 注册
  `getStackingKeyFromAbilityData`。`callback` 只读 `LEVELDATA` /
  `CURRENTLEVEL`，命中 `flag` 对应的位返回
  `NonStackingStatBuff.ALLOW_STACKING_KEY`，否则返回
  `nonStackingKey.callback(...)`；位序用 `if-else` 表达，
  未登记标志抛 `IllegalArgumentException`，无 `switch` / lambda /
  方法引用，不新增既有仿真类的字段或方法。
  触及的 `AbilityBuilderGsonBuilder.java` 按增量 ratchet
  把 `registerStringCallbacks` 段落的空格缩进收敛为 TAB（结构等价排版）。
- 接线（D3）：`unitAttackModifiers.json` 两个毒球条目的四处
  `stackingKey(getAllowStackingKey)` 换成
  `stackingKey(getStackingKeyFromAbilityData, dataField D,
  flag MOVEMENT / ATTACKRATE, nonStackingKey rawString ...)`：
  `MVSPDPCT` 用 `MOVEMENT` / `poisonMovement`，
  `ATKSPD` 用 `ATTACKRATE` / `poisonAttackRate`。
  毒伤害结构、`negativeFloat(getAbilityDataAsFloat B / C)` 数值回调
  与 `onRemoveActions` 的成对移除动作不变。
  四个 code 的 `DataD1=1` 只有伤害位，因此减速属性改用固定键，
  伤害 dot 仍由既有 ticking buff 每层独立结算；
  `[取舍]` 位序由四标签顺序与 `ANpa` 的 `DataD1=8` 推定，
  属本项目可表达口径，不声称与原版逐帧一致。
- 单测：新增 `StackingKeyFromAbilityDataContractTest` 覆盖注册契约、
  位命中 / 未命中、`-` 视作 0、四个标签各自位序与未登记标志分支；
  `UnitAttackModifierConfigurationTest` 补
  `getStackingKeyFromAbilityData` / `dataField D` /
  `MOVEMENT` / `ATTACKRATE` / `poisonMovement` 形状断言。
  VM 定向 `--tests T1 --tests T2 --rerun-tasks` 为
  `BUILD SUCCESSFUL in 3m 24s`（含 VM 重编译）；
  真红把首个 `"type": "getStackingKeyFromAbilityData"` 注入为
  `"type": "getStackingKeyFromAbilityDataX"` →
  `BUILD FAILED in 30s`（`:core:test` failing tests），
  从 VM 备份还原后 `--rerun-tasks` `BUILD SUCCESSFUL in 59s`。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变（骨架计数 90 不变），
  `audit-abilities` 仍为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定按里程碑口径
  （动作 type 含 `Effect` / `Lightning` / `Splat` / `Sound` / `Art`）
  复算仍为 51 / 302；`Poi4` / `Spo4` 共 4 条缺口闭合，
  全量清单由 278 行 / 116 个 code 收敛到 **274 行 / 112 个 code**；
  与前一批清单 diff 仅删除
  `unitAttackModifiers.json` 的 `Apoi` / `Apo2` / `Aven` / `Aspo` 四行。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 4 个变更手写 Java 文件无诊断、
  `check_openspec.py` 116 items validated、
  `openspec validate <change> --strict` valid、
  `validate --all --strict` 116 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 123 passed / 0 failed
  （VM 侧另有 7 个历史未归档 change 目录残留，按实测记录）；
  `warsmash.py test --lite` / `./gradlew build` /
  `warsmash.py verify --skip-build` 三步退出码均 0，
  `OK: coverage gate passed`，新回调文件
  `COVERAGE: changed lines ABCallbackGetStackingKeyFromAbilityData.java 18/18 (100.00%)`、
  `COVERAGE: changed lines TOTAL 93/96 (96.88%), minimum 80.00%`
  与 `OK: changed-line gate passed`。
- 地图加载冒烟：沿用本 VM 已记录的 GraalVM CE 25、
  `native-run-lib/libjawt.so` 临时替换（跑完还原）、`DISPLAY=:0` /
  `XAUTHORITY`、安全文件名地图与绝对路径 ini 口径，
  `play --mode hotspot --window --nolog --ini <临时 ini> --loadfile Legends.w3m
  --wait 180 --steps 8` 命中 `WarsmashGdxMapScreen - Loaded`，
  但仍是既有 `war3map.j` → `OrderIdUtils.getOrderId` 的
  `orderIdString` 空值引发 `JassException` / `NullPointerException`，
  `warsmash.py play` 报 unexpected log marker（退出码 2）；
  已归档批次用基线配置复跑确认该异常非配置变更引入，属既有 VM / 地图问题，
  只报实测、不虚构通过结论。截图因 X11 工具不可用未捕获，
  临时 ini、日志与截图均不入库。
- 剩余边界：`ANpa` 的 `Poi4` 叠加类型、`stackFlags` 的
  「按攻击者叠加」完整行为、`Iob5 允许攻击索引` 与其余无既有形状的
  语义字段仍未处理；`DataD1=1` 只有伤害位，本批不把
  ticking buff 的伤害叠加形状改动冒充完整行为。
  `[取舍]` 1 / 2 / 4 / 8 位序由本地化标签顺序与 `ANpa` 的
  `DataD1=8` 推定，不凭技能名猜列、不发明数值、
  不声称与原版逐帧一致。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 归档本 change 并同步 `openspec/specs/poison-stacking-key-shape/spec.md`，
  由程序员手动决定远端同步时机。
