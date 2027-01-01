# Design

## Context

见 proposal.md 的 Why：缺口清单剩余 274 行 / 112 个 code，
`complexSummons.json` 的 `ANpa` 只剩 `Poi1`~`Poi4` 四条语义行，
既有条目是「施法即召唤」的近似。
`2026-12-31-poison-slow-stat-buff-wiring` 给出 ticking buff 内
`periodicExecute` 毒伤害与成对 stat buff 先例，
`2027-01-01-poison-stacking-key-shape` 给出 `stackFlags` 位序与
`getStackingKeyFromAbilityData(dataField D)` 先例，
`generalPassives.json` / `RaiseDead.json` 给出
`createDeathReplacementEffect` + `addDeathReplacementEffect` +
`removeDeathReplacementEffect` 的成对挂载先例，
`dataDrivenPassives.json` 给出 `getBuffCastingUnit` 作为毒伤害来源的先例，
`2026-12-31-unit-classification-condition-shape` 与
`2026-12-31-hardened-skin-damage-shape` 给出「补最小 Java 形状 +
契约单测 + 变更行覆盖率门禁」的既有先例。

## Goals / Non-Goals

**Goals:**

- 新增一个最小 `ABCondition` 顶层类型与注册行，用 `dataField D`
  的 `KILLUNIT` 位门控宿主死亡召唤，数值一律经等级数据读取。
- 用既有 ticking buff / 非叠加属性 buff 形状接 `Poi1`~`Poi3`，
  使 `ANpa` 四条语义行一起闭合、该 code 从缺口清单消失。
- 同步解析契约单测与新增条件的分支契约单测，沿用里程碑 D4 验收链，
  报告三分计数、`audit-abilities` 口径、表现绑定计数、缺口清单与
  覆盖率 / 变更行门禁。
- 逐条登记剩余边界，不把字段近似接线冒充完整行为。

**Non-Goals:**

- 不新增其它生产 Java action / callback / 模板类型，
  不改 `CUnit` / `NonStackingStatBuff` / `ABTimedTickingBuff` /
  `ABDeathReplacementEffect` 的既有字段与方法，
  不改 `CAbilityData` 按 `code` 查表语义，不改共享行、
  不启用 `abilities_main`、不新增门禁脚本、不搬运 openwar3 的 TS 源码。
- 不改 414 台账口径、不改三分计数、不改骨架计数口径。
- 不设数值阈值、不虚构通过结论、不声称与原版行为逐帧一致。

## Decisions

### D1 code 集合与台账口径

沿用已归档里程碑 D1 的 414 个资产 code 与 `112 + 212 + 90 = 414` 三分口径。
本批 code 集合为 `ANpa`（`complexSummons.json`），语义来源为 1.27a
`Units\AbilityMetaData.slk` 的 `useSpecific` / `data` / `type` 列、
`Units\AbilityData.slk` 的 `comments` / `DataA1`~`DataE1` /
`UnitID1` / `BuffID1` / `Dur1` / `Cast1` / `targs1`
与 `UI\WorldEditStrings.txt` 标签：
`Poi1`（`data=1`，每秒伤害）、`Poi2`（`data=2`，攻击速度因素）、
`Poi3`（`data=3`，移动速度因素）、`Poi4`（`data=4`，叠加类型，
`type=stackFlags`，`useSpecific` 含 `ANpa`）、
`Npa5`（`data=5`，召唤单位计算，既有配置已用 `dataField E`）。
`comments=Parasite`，`DataA1=5` / `DataB1=0` / `DataC1=0` /
`DataD1=8` / `DataE1=1`，`UnitID1=ncfs`，`BuffID1=BNpa,BNpm`，
`Dur1=30`，`Cast1=90`，
`targs1=air,ground,enemy,organic,neutral,nonhero`。
`WESTRING_UE_STACKFLAGS_DAMAGE` / `MOVEMENT` / `ATTACKRATE` / `KILLUNIT`
在 `UI\WorldEditStrings.txt` 的 5653–5656 行依次为伤害 / 移动 /
攻击率 / 杀死单位，对应位序 1 / 2 / 4 / 8；`ANpa` 的 `DataD1=8`
只有 `KILLUNIT` 位，与「宿主死亡后召唤寄生虫」语义一致。
本批不拆条目、不改 code 归属；每批复算 `behavior_ids=305`、`todo=0`
与表现绑定 id 数（本组可复算口径基线 51 / 302），骨架计数 90 不变。

### D2 文件集合：本 change 独占

| 类别 | 文件 |
|---|---|
| 新增 Java（1） | `core/src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/behavior/condition/ABConditionIsStackingFlagSet.java` |
| 注册（1） | `core/src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/core/AbilityBuilderGsonBuilder.java` |
| 配置（1） | `core/assets/abilityBehaviors/complexSummons.json` |
| 单测（2） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/parser/IsStackingFlagSetContractTest.java`、`ComplexSummonsConfigurationTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

该配置与单测不与任何已归档 change 的活动文件集合相交（已归档 change 不再编辑其
文件集合，仅本组按需刷新知识库结论）。`AbilityBuilderGsonBuilder.java`
只增一条 import 与一条 `registerSubtype` 调用，
按增量 ratchet「改动到哪个文件就收敛哪个文件」处理。
共享行（`CODEBUDDY.md`、根 `build.gradle`、`settings.gradle`、
`.github/workflows/ci.yml`、`tools/check_all.py`）一律不动。

### D3 最小位条件形状与完整接线

新增 `ABConditionIsStackingFlagSet implements ABCondition`，字段为
`ABIntegerCallback flags` 与 `String flag`：`evaluate` 只调用
`flags.callback(...)`（配置为 `getAbilityDataAsInteger D`），
按 `flag` 的位判定 `(stackingFlags & bit) != 0`。
位序只在形状内按 `DAMAGE=1` / `MOVEMENT=2` / `ATTACKRATE=4` /
`KILLUNIT=8` 用 `if-else` 表达，未登记标志抛
`IllegalArgumentException`，不用 `switch`、lambda 与方法引用，
不读系统时间、不引入随机源。

`complexSummons.json` 的 `ANpa` 条目改为：

- `createTimedTickingBuff(buffId=getFirstBuffId, duration=getAbilityDuration)`，
  `onTickActions` 为 `periodicExecute(delaySeconds=rawFloat 1,
  unique=rawString parasiteDot)`，其 `periodicActions` 用
  `damageTarget(source=getBuffCastingUnit, target=getBuffedUnit,
  damageType=MAGIC, damage=getAbilityDataAsFloat A)` 接 `Poi1`。
- `onAddActions`：两组 `createNonStackingStatBuff` 用
  `ATKSPD` + `negativeFloat(getAbilityDataAsFloat B)`（`Poi2`）与
  `MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat C)`（`Poi3`），
  `stackingKey` 沿用 `getStackingKeyFromAbilityData` 带 `dataField D`
  与 `ATTACKRATE` / `MOVEMENT` 标志；每个 stat buff 配
  `addNonStackingStatBuff(getBuffedUnit, ...)` 与 `storeValueLocally`。
  随后 `createDeathReplacementEffect`、`storeValueLocally(parasiteDre)`、
  `addDeathReplacementEffect(target=getBuffedUnit,
  priority=rawPriority GENERALONDEATHACTIONS)`。
  死亡动作的 `actions` 为 `if(isStackingFlagSet(flags=getAbilityDataAsInteger D,
  flag KILLUNIT))`，`thenActions` 先
  `createTimedLifeBuff(buffId=getSecondBuffId,
  duration=getAbilityCastTime, explode=rawBoolean false)`，
  再 `for(times=getAbilityDataAsInteger E)`：
  `createUnit(id=getAbilityUnitId,
  playerIndex=getPlayerId(getOwnerOfUnit(getBuffCastingUnit)),
  loc=getUnitLocation(getDyingUnit))` 与
  `addBuff(target=getLastCreatedUnit, buff=getLastCreatedBuff)`；
  `elseActions` 显式为空表。
- `onRemoveActions`：两组 `removeNonStackingStatBuff(getBuffedUnit,
  getStoredNonStackingStatBuffByKey(...))` 与
  `removeDeathReplacementEffect(target=getBuffedUnit,
  priority=rawPriority GENERALONDEATHACTIONS,
  listener=getStoredDeathReplacementByKey(parasiteDre))`。
- 末动作仍为 `addBuff(target=getAbilityTargetedUnit,
  buff=getLastCreatedBuff)`。

`periodicExecute.delaySeconds` 的 `rawFloat 1` 是引擎固定的
每秒 tick 口径，不是资产时长；`ComplexSummonsConfigurationTest`
的「无硬编码时长」断言因此改为逐 `duration` 字段校验，
不改 `getAbilityDuration` / `getAbilityCastTime` 口径。
`[取舍]` 按 `BuffID1=BNpa,BNpm` 顺序把第一 buff 给寄生毒、
第二 buff 给召唤单位定时生命；`createTimedLifeBuff` 的
`explode` 槽补齐为 `rawBoolean false`；位序由四个本地化标签顺序
与 `ANpa` 的 `DataD1=8` 推定，属本项目可表达口径，
不声称与原版逐帧一致。`stackFlags` 的「按攻击者叠加」、
毒 dot 的「非致命」与不可驱散仍登记为边界。

### D4 参考项目对照（矩阵 T2）

按 `docs/references/UPSTREAM.md` 矩阵 T2，逐条给出借鉴 / 不借鉴 / 许可理由与可核验锚：

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 逐 code 语义注册表与数值分离 | `openwar3/src/sim/spells.ts:1814`、`openwar3/src/data/abilities.ts:680` | 按 base `code` 查表、数值由等级数据提供的纪律 | 不复制约 200 个 handler 体；本项目按 `code` 查表分派 |
| 数据纪律 | `openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按 `useSpecific` 读 `Data` 列、不凭技能名猜列、不发明数值 | `AGENTS.md:144` 的「Warsmash: study, don't lift」划定只读边界；其 docs 结论标 `[待核]` |
| orb / 毒与召唤语义 | `openwar3/src/sim/orbs.ts:38`、`openwar3/docs/abilities-audit.md:1` | `runOrbPart` / `applyPoison` 的毒族字段分派与召唤形态 | 不复制 TS 源码；`stackFlags` 位序仍以本项目 1.27a 资产标签为准 |
| 统一分派入口 | `openwar3/src/sim/world.ts:22099` | 施法 / 投射物命中 / orb / 自动施法复用同一入口的分发形态 | 不改 `CAbilityData.getAbilityType()` 的按 `code` 查表语义 |

结论落回 `docs/porting/comparison/01-技能完成度与openwar3对照.md` 的既有篇目
（就地刷新正文与锚、编号只增不重排），不新建 token、不改矩阵。

### D5 验收链沿用已归档里程碑 D4

本机 `python tools/checks/check_java_format.py --base origin/main` /
`python tools/checks/check_openspec.py` / `python tools/check_all.py` /
`openspec validate <change> --strict` / `openspec validate --all --strict` →
本地提交并报告 hash（明确**未推送**）→ 按 VM 同步口径全量同步到
Debian 13 XFCE VM → 定向单测与新增契约单测真红真绿 →
`warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build` →
地图加载冒烟。含生产 Java 变化时按 VM 重编译与覆盖率 / 变更行门禁实测；
日志与截图不入库，只报实测、不设数值阈值。

## Risks / Trade-offs

- [stackFlags 位序推定] → 位序只在形状内以 `if-else` 表达，
  由 1.27a 四个 `WESTRING_UE_STACKFLAGS_*` 标签顺序与 `ANpa` 的
  `DataD1=8` 印证，登记为取舍，不声称与原版逐帧一致。
- [新增形状未覆盖] → 新增契约单测覆盖注册与位命中 / 未命中 /
  组合位 / 各标签分支，变更行门禁按实测记录。
- [死亡替代监听器未成对移除] → `onRemoveActions` 配
  `removeDeathReplacementEffect` 与 `getStoredDeathReplacementByKey`，
  单测断言覆盖移除形状。
- [近似冒充完整行为] → 毒 dot 的「非致命」、不可驱散与
  `stackFlags` 的按攻击者叠加仍登记为边界。
- [验证链成本] → 含生产 Java 变化，VM 重编译与覆盖率门禁耗时如实记录。

## Migration Plan

无数据或配置迁移。顺序：四件套与前置只读复核 → 新增形状、注册、
配置接线、单测与文档 → 里程碑 D4 验收链 → 验收记录与剩余边界 →
归档并同步主规格。

## Architecture Principles Compliance

- **SRP**：形状、注册、接线、单测、文档与验收记录各自独立成节，触及。
- **OCP**：以新增只读条件扩展位判定表达，不改 `CUnit` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：派生 change 只经既有 abilitybuilder 链路与既有验收命令生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
