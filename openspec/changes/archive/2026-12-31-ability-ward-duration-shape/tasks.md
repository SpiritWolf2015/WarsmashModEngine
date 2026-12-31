# Tasks

## 1. 前置只读复核

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Apl1`~`Apl3`、`Aplu` 语义行与 `data` 列，并核对
  `AbilityBuilderGsonBuilder` 已注册形状与 `summonedWards.json` 的既有先例，
  确认唯一缺口为 AURA 模板的一次性动作槽。
- [x] 1.3 只读复算三分台账、`warsmash.py audit-abilities --asset-codes` 输出、
  表现绑定 id 数与 `hostileDotAuras.json` 的语义行缺口清单，
  确认目标 Java 文件的存量格式缺陷与增量 ratchet 收敛范围。

## 2. 形状与接线批次

- [x] 2.1 按 D3 给 AURA 模板补 `onAddActions` 声明、构造传递与 `onAdd()`
  中执行，结构等价排版整改触及的既有 Java 文件，不改其它模板类型与动作槽行为。
- [x] 2.2 按 D3 在 `hostileDotAuras.json` 的 `Aapl` 条目用既有
  `createTimedLifeBuff` / `createUnit` / `addBuff` 形状接 `Apl3`，
  数值一律经 `getAbilityDataAsFloat` 读取。
- [x] 2.3 同步解析契约单测断言，新增 AURA 模板 `onAddActions` 执行契约单测
  与具名辅助类（H1 一文件一主体），覆盖形状构造传递与执行路径。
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
  `openspec validate 2026-12-31-ability-ward-duration-shape --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec、覆盖率与变更行门禁实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行地图加载冒烟：Java 变化需重编译，用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批（2026-12-31，本机与 VM 实测）

- 本地提交 `fe9533f3`（四件套、Java 形状、配置接线、单测与文档）与
  `d8d4f9e8`（补其它模板分支契约单测），提交时均**未推送**；
  VM 全量同步后最小 git 基线 `a5cb2dff`（VM 本地提交，不在宿主机历史中），
  VM 工作区干净。
- 前置只读复核（1.1–1.3）：在 VM 上以 1.27a 正版资产抽取并解析
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`：
  `Apl1`（`data=1`，光环持续时间）、`Apl2`（`data=2`，每秒伤害）、
  `Apl3`（`data=3`，灾祸守卫持续时间）、`Aplu`（`field=UnitID`，灾祸守卫单位类型）；
  `Aura - Plague (Abomination)` 行 `Area1=176` / `Data11=120` / `Data12=1` / `Data13=10`。
  `summonedWards.json` 的 `Aeye` / `Ahwd` / `Asta` / `ANto` 给出
  `createTimedLifeBuff` → `createUnit` → `addBuff` 先例，
  确认唯一形状缺口是 AURA 模板的一次性动作槽；
  目标 Java 文件的存量格式缺陷由增量 ratchet 收敛（`CAbilityTypeAbilityTemplateBuilder`
  的 11 项与 `AbilityBuilderParser` 的 1 项），只做结构等价排版整改。
- 形状与接线（D3）：四个 abilitybuilder Java 文件增 `onAddActions` 声明、
  构造传递与 `onAdd()` 中按既有 `ABAction` 顺序执行一次（沿用既有槽的
  `castId=0` 口径）；`Aapl` 的 `onAddActions` 用
  `createTimedLifeBuff(getFirstBuffId, getAbilityDataAsFloat C, rawBoolean false)` →
  `createUnit(getAbilityUnitId, getUnitLocation(getCastingUnit))` →
  `addBuff(getLastCreatedUnit, getLastCreatedBuff)` 接 `Apl3`，
  数值一律经数据回调读取，不新增枚举值 / 顶层类型 / lambda / switch。
- 单测：`HostileDotAuraConfigurationTest` 补 4 条形状与 `dataField C` 断言及
  `getOnAddActions().size()==3`；新增 `AuraOnAddActionsContractTest`
  （3 个测试）与具名辅助类 `RecordingABAction`（H1 一文件一主体），
  覆盖形状构造传递、一次性执行、缺席时行为不变与另外三种模板构造分支。
  VM 定向 `--rerun-tasks` 为 `3 tests / 0 failures`；
  真红把 `"createTimedLifeBuff"` 注入为 `"createTimedLifeBuffX"` →
  `BUILD FAILED`（44s，`:core:test FAILED`），从 VM 备份还原后
  `--rerun-tasks` `BUILD SUCCESSFUL`（1m1s）。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变；
  `audit-abilities` 仍为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定 51 / 302 不变；
  `hostileDotAuras.json` 语义行缺口由 1 条（`Apl3`）收敛到 **0 条**，
  按同一只读脚本的全量清单由 451 行 / 181 个 code 收敛到 450 行 / 180 个 code
  （该全量口径与已归档续作的 124 / 313 清单范围不同，不据此对齐两者）。
- 本机：`check_all.py` 16 checks / 0 issues（其中 `check_java_format.py --base origin/main`
  检查 7 个变更手写 Java 文件通过）、
  `openspec validate <change> --strict` valid、`validate --all --strict` 102 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 102 passed / 0 failed；
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`
  三步退出码均 0，覆盖率 TOTAL line 30848/119841（25.74%）
  `OK: coverage gate passed`；变更行门禁逐文件 5/5、3/3、3/3、14/17，
  `COVERAGE: changed lines TOTAL 25/28 (89.29%)` → `OK: changed-line gate passed`。
- 地图加载冒烟（Java 变化后重编译并执行）：沿用本 VM 已记录的
  GraalVM CE 25、`native-run-lib/libjawt.so` 临时替换（跑完还原）与
  安全文件名地图 / 绝对路径 ini 口径，
  `play --mode hotspot --window --nolog --ini <临时 ini> --loadfile Legends.w3m
  --wait 240 --steps 8` 命中 `WarsmashGdxMapScreen - Loaded`，
  但仍是既有 `war3map.j:1993` → `OrderIdUtils.getOrderId` 的
  `orderIdString` 空值引发 `JassException` / `NullPointerException`，
  `warsmash.py play` 报 unexpected log marker；
  已归档 `2026-12-30-ability-range-band-precision` 用基线 `fe094059` 配置复跑
  确认该异常非配置变更引入，本批 Java 形状未引入新异常。
  `WARN: screenshot not captured` 与既有批次一致；**不虚构通过结论**。
  临时 ini、地图副本、日志与截图均不入库。
- 剩余边界：`onAdd()` 生成守卫是本项目能力生命周期内可表达的一次性挂钩，
  不是对原版瘟疫云触发时机的逐帧复刻；不凭技能名猜列、不发明数值、
  不把字段近似接线冒充完整行为，也不声称与原版逐帧一致。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。
