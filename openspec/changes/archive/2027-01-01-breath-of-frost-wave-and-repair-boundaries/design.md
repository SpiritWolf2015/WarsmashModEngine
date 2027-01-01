# Design

## Context

见 proposal.md 的 Why：缺口清单剩余 265 行 / 110 个 code，
用户点名推进 `Aliq` 的 `liq4` 与 `ACbf` 的 `Ucs2`~`Ucs4` / `Nbf5`。
`2027-01-01-slow-factor-shared-entries` 给出「共享条目逐 code 分发」先例，
`2027-01-01-soul-burn-stat-buff-wiring` 与
`2026-12-31-poison-slow-stat-buff-wiring` 给出
`createTimedTickingBuff` + `periodicExecute` + `damageTarget` 的
每秒伤害先例，`undeadHeroUnitActives.json` 给出
`createLocationFromOffset` 的既有用法，
`areaWaveAbilities.json` 自身给出
`iterateUnitsInRangeOfLocationMatchingCondition` 的范围判定先例。

## Goals / Non-Goals

**Goals:**

- 用既有组合形状把 `Ucs3` / `Ucs4` / `Nbf5` 接成可复算声明式配置，
  数值一律经数据回调读取。
- 把 `Ucs2` 与 `liq4` 从笼统的「无既有形状」推进为
  带资产证据、既有接缝核查与所需新形状描述的精确边界。
- 同步解析契约单测断言，沿用里程碑 D4 验收链，报告三分计数、
  `audit-abilities` 口径、表现绑定计数、缺口清单与覆盖率 / 变更行门禁。
- 逐条登记剩余边界，不把字段近似接线冒充完整行为。

**Non-Goals:**

- 不新增生产 Java action / callback / condition / 模板类型，
  不改 `CUnit` / `CAbilityRepair` / `ABTimedTickingBuff` 的既有字段与方法，
  不改 `CAbilityData` 按 `code` 查表语义，不改共享行、
  不启用 `abilities_main`、不新增门禁脚本、不搬运 openwar3 的 TS 源码。
- 不改 414 台账口径、不改三分计数、不改骨架计数口径。
- 不设数值阈值、不虚构通过结论、不声称与原版行为逐帧一致。

## Decisions

### D1 code 集合与台账口径

沿用已归档里程碑 D1 的 414 个资产 code 与 `112 + 212 + 90 = 414` 三分口径。
本批 code 集合为 `ACbf`（`areaWaveAbilities.json`）与
`Aliq`（`dataDrivenPassives.json` 的边界复核），语义来源为 1.27a
`Units\AbilityMetaData.slk` 的 `useSpecific` / `data` / `type` 列、
`Units\AbilityData.slk` 的 `comments` / `DataA1`~`DataE1` /
`Area1` / `Rng1` / `Dur1` / `HeroDur1` / `BuffID1` / `targs1`
与 `UI\WorldEditStrings.txt` 标签：

- `ACbf`（Breath of Frost (Creep)）：`Ucs1`（`data=1`，伤害）、
  `Ucs2`（`data=2`，最大伤害）、`Ucs3`（`data=3`，距离）、
  `Ucs4`（`data=4`，最终区域）、`Nbf5`（`data=5`，每秒伤害）；
  `DataA1=50` / `DataB1=99999` / `DataC1=800` / `DataD1=150` /
  `DataE1=7`，`Area1=150`、`Rng1=700`、`Dur1=5` / `HeroDur1=5`、
  `BuffID1=BCbf`，`targs1=ground,air`。
- `Aliq`（Liquid Fire）：`liq4`（`data=4`，修理允许，`bool`）
  `DataD1=0`，`targs1=structure,enemy,neutral`。

本批不拆条目、不改 code 归属；每批复算 `behavior_ids=305`、`todo=0`
与表现绑定 id 数（本组可复算口径基线 52 / 302），骨架计数 90 不变。

### D2 文件集合：本 change 独占

| 类别 | 文件 |
|---|---|
| 配置（1） | `core/assets/abilityBehaviors/areaWaveAbilities.json` |
| 单测（1） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/parser/AreaWaveAbilitiesConfigurationTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

`dataDrivenPassives.json` 本批只读复核、不编辑文件。
该配置与单测不与任何已归档 change 的活动文件集合相交（已归档 change 不再编辑其
文件集合，仅本组按需刷新知识库结论）。共享行（`CODEBUDDY.md`、根 `build.gradle`、
`settings.gradle`、`.github/workflows/ci.yml`、`tools/check_all.py`）一律不动。

### D3 既有形状接线与两条精确边界

`areaWaveAbilities.json` 的 `['ACbf']` 条目保持
`NORMAL_POINTTARGET` 与既有第一段
`iterateUnitsInRangeOfLocationMatchingCondition(location=getTargetedLocation,
range=getAbilityArea, condition=isUnitValidTarget(getMatchingUnit))`；
两段 iterate 共用同样的 `iterationActions`：

1. `damageTarget(source=getCastingUnit, target=getEnumUnit,
   damageType=MAGIC, damage=getAbilityDataAsFloat A)`（既有 `Ucs1`）；
2. `createTimedTickingBuff(buffId=getFirstBuffId,
   duration=getAbilityDuration)` 与
   `addBuff(target=getEnumUnit, buff=getLastCreatedBuff)`，
   其 `onTickActions` 为
   `periodicExecute(delaySeconds=rawFloat 1,
   unique=rawString breathFrostDot)`，
   `periodicActions` 为
   `damageTarget(source=getBuffCastingUnit, target=getBuffedUnit,
   damageType=MAGIC, damage=getAbilityDataAsFloat E)`（`Nbf5`）。

第二段 iterate 追加到 `onEndCasting`：

- `location` = `createLocationFromOffset(origin=getTargetedLocation,
  dist=getAbilityDataAsFloat C, angle=getAngleBetweenLocations(
  origin=getUnitLocation(getCastingUnit), target=getTargetedLocation))`
  （`Ucs3` 距离与施法方向）；
- `range` = `getAbilityDataAsFloat D`（`Ucs4` 最终区域）；
- `condition` 与 `iterationActions` 与第一段相同。

`[取舍]` 用起点区域 + 偏移终点区域两段表达「波」，属本项目可表达口径，
不声称与原版 Breath of Frost 的逐帧锥形扩散一致；
`periodicExecute` 的每秒间隔是引擎固定 tick 口径，不是资产时长。

**边界 1：`Ucs2(B,最大伤害)`**。`DataB1=99999` 是技能总伤害上限；
既有 `getTotalDamageDealt` 位于
`behavior/action/unitlisteners/internalCallbacks/`，读
`ABLocalStoreKeys.TOTALDAMAGEDEALT+castId`，由
`ABAttackPreDamageListener` 在单次攻击伤害修改链中写入，
不是技能级累计量；`subtractTotalDamageDealt` 同样属该链。
所需新形状：一个技能级累计伤害上限动作 / 回调（按 `castId`
累计本次施法的 `damageTarget` 结算值并与 `getAbilityDataAsFloat B`
比较），或等价的 `fMin` 门控。本批不拿既有回调冒充。

**边界 2：`liq4(D,修理允许)`**。`DataD1=0` 且 `targs1` 含
`structure`，语义是被液体火焰影响的建筑不允许被修理。
既有 `disableWorkerAbilities` / `enableWorkerAbilities` 只遍历
单位自身的 `CAbilityAcolyteHarvest` / `CAbilityHarvest` /
`CAbilityWispHarvest` / `CAbilityHumanBuild` / `CAbilityHumanRepair` /
`CAbilityNagaBuild` / `CAbilityNeutralBuild` / `CAbilityNightElfBuild` /
`CAbilityOrcBuild` / `CAbilityRepair` / `CAbilityUndeadBuild`
并 `setDisabled(..., CAbilityDisableType.TRANSFORMATION)`，是变形语义；
`CAbilityRepair.innerCheckCanTarget` 只经
`target.canBeTargetedBy(game, unit, this.targetsAllowed, receiver)`
与 `targetUnit.isConstructing()` 判定，不读取任何「禁止被修理」状态；
`addTargetAllowed` / `removeTargetAllowed` 改的是
`CAbilityTypeAbilityBuilderLevelData` 的全局 `targetsAllowed` 枚举集。
所需新接缝：`CAbilityRepair` 目标检查可读取的
「禁止被修理」状态（例如状态 buff 或单位标记），以及
abilitybuilder 侧按 `getAbilityDataAsBoolean D` 成对挂 / 移除该状态的
动作形状。本批不冒充完整行为。

### D4 参考项目对照（矩阵 T2）

按 `docs/references/UPSTREAM.md` 矩阵 T2，逐条给出借鉴 / 不借鉴 / 许可理由与可核验锚：

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 逐 code 语义注册表与数值分离 | `openwar3/src/sim/spells.ts:1814`、`openwar3/src/data/abilities.ts:680` | 按 base `code` 查表、数值由等级数据提供的纪律 | 不复制约 200 个 handler 体；本项目按 `code` 查表分派 |
| 数据纪律 | `openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按 `useSpecific` 读 `Data` 列、不凭技能名猜列、不发明数值 | `AGENTS.md:144` 的「Warsmash: study, don't lift」划定只读边界；其 docs 结论标 `[待核]` |
| 范围与表现原语边界 | `openwar3/src/sim/spells.ts:212`、`openwar3/src/sim/spells.ts:38` | `emitEffect` 等属 `SpellApi` 表现组，与查询 / 效果分列 | 不把 `SpellApi` 原语搬成 Java 类，沿用既有 abilitybuilder 动作 |
| 统一分派入口 | `openwar3/src/sim/world.ts:22099` | 施法 / 投射物命中 / orb / 自动施法复用同一入口的分发形态 | 不改 `CAbilityData.getAbilityType()` 的按 `code` 查表语义 |

参考项目未提供 `Ucs2` 累计伤害上限与 `liq4` 修理接缝的现成答案，
按数据纪律登记「参考缺口」，不臆造。
结论落回 `docs/porting/comparison/01-技能完成度与openwar3对照.md` 的既有篇目
（就地刷新正文与锚、编号只增不重排），不新建 token、不改矩阵。

### D5 验收链沿用已归档里程碑 D4

本机 `python tools/checks/check_java_format.py --base origin/main` /
`python tools/checks/check_openspec.py` / `python tools/check_all.py` /
`openspec validate <change> --strict` / `openspec validate --all --strict` →
本地提交并报告 hash（明确**未推送**）→ 按 VM 同步口径全量同步到
Debian 13 XFCE VM → 定向单测真红真绿 →
`warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build` →
地图加载冒烟。纯配置变化沿用既有产物；日志与截图不入库，只报实测、不设数值阈值。

## Risks / Trade-offs

- [波的两段近似] → D3 明写起点 + 偏移终点的口径与取舍，
  不声称与原版逐帧一致。
- [tick buff 未成对移除] → ticking buff 由 `ABGenericTimedBuff.onTick`
  自行到期移除，`periodicExecute` 沿用既有每秒 tick 口径。
- [边界不闭合] → 两条边界给出资产证据、既有接缝核查与所需新形状，
  不把「仍为边界」伪装成接线完成。
- [验证链成本] → 纯配置变化沿用现有 native binary，耗时如实记录。

## Migration Plan

无数据或配置迁移。顺序：四件套与前置只读复核 → 形状接线、
单测与文档 → 里程碑 D4 验收链 → 验收记录与剩余边界 → 归档并同步主规格。

## Architecture Principles Compliance

- **SRP**：接线、边界诊断、单测、文档与验收记录各自独立成节，触及。
- **OCP**：以新增声明式动作扩展能力实现，不改 `CAbilityRepair` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：派生 change 只经既有 abilitybuilder 链路与既有验收命令生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
