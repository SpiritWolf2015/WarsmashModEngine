# Design

## Context

见 proposal.md 的 Why：缺口清单剩余 259 行 / 109 个 code，
`areaWaveAbilities.json` 的 `AOeq` 与 `reactions.json` 的 `AIdd`
各有速度因素 / 单位降速列未接。
`2027-01-01-soul-burn-stat-buff-wiring` 给出
`periodicExecute.delaySeconds` 由字面量换成
`getAbilityDataAsFloat B` 的先例，
`2027-01-01-slow-factor-shared-entries` 给出 `createTimedBuff`
内成对 stat buff 挂载先例，
`generalPassives.json` 的 `AUts` 给出 `PASSIVE` 条目在
`onAddAbility` / `onRemoveAbility` 直接成对挂载 / 移除 stat buff 的先例，
`2026-12-31-speed-stat-buff-wiring` 与
`2026-12-31-poison-slow-stat-buff-wiring` 给出 `MVSPDPCT` /
`ATKSPD` 数值口径先例。

## Goals / Non-Goals

**Goals:**

- 用既有周期执行与非叠加属性 buff 形状接
  `Oeq1` / `Oeq3` / `Def3` / `Def4`，数值一律经数据回调读取。
- 同步解析契约单测断言并补 `reactions.json` 的解析契约单测，
  沿用里程碑 D4 验收链，报告三分计数、`audit-abilities` 口径、
  表现绑定计数、缺口清单与覆盖率 / 变更行门禁。
- 逐条登记剩余边界，不把字段近似接线冒充完整行为。

**Non-Goals:**

- 不新增生产 Java action / callback / condition / 模板类型，
  不改 `CAbilityData` 按 `code` 查表语义，不改共享行、
  不启用 `abilities_main`、不新增门禁脚本、不搬运 openwar3 的 TS 源码。
- 不改 414 台账口径、不改三分计数、不改骨架计数口径。
- 不设数值阈值、不虚构通过结论、不声称与原版行为逐帧一致。

## Decisions

### D1 code 集合与台账口径

沿用已归档里程碑 D1 的 414 个资产 code 与 `112 + 212 + 90 = 414` 三分口径。
本批 code 集合为 `AOeq`（`areaWaveAbilities.json`）与
`AIdd`（`reactions.json`），语义来源为 1.27a
`Units\AbilityMetaData.slk` 的 `useSpecific` / `data` 列、
`Units\AbilityData.slk` 的 `comments` / `DataA1`~`DataD1` /
`Area1` / `Dur1` / `HeroDur1` / `BuffID1` / `EfctID1` / `targs1`
与 `UI\WorldEditStrings.txt` 标签：

- `AOeq`（Farseer - Earthquake）：`Oeq1`（`data=1`，效果延迟）、
  `Oeq2`（`data=2`，每秒对建筑的伤害，已用）、
  `Oeq3`（`data=3`，单位降速 (%)）、`Oeq4`（`data=4`，最终区域）；
  `DataA1=0.5` / `DataB1=50` / `DataC1=0.75` / `DataD1=250`，
  `Area1=250`，`Rng1=1000`，`Dur1=25` / `HeroDur1=20`，
  `BuffID1=BOeq,BOea`，`EfctID1=XOeq`，
  `targs1=ground,structure,debris,tree`。
- `AIdd`（Defend (Item)）：`Def1`（`data=1`，所受伤害 (%)）、
  `Def2`（`data=2`，施加伤害 (%)）、`Def3`（`data=3`，移动速度因素）、
  `Def4`（`data=4`，攻击速度因素）、`Def5`（`data=5`，魔法伤害减少）
  / `Def6` / `Def7` / `Def8`；
  `DataA1=0.7` / `DataB1=1` / `DataC1=0` / `DataD1=0` / `DataE1=1`，
  `targs1=vuln,invu`。

本批不拆条目、不改 code 归属；每批复算 `behavior_ids=305`、`todo=0`
与表现绑定 id 数（本组可复算口径基线 52 / 302），骨架计数 90 不变。

### D2 文件集合：本 change 独占

| 类别 | 文件 |
|---|---|
| 配置（2） | `core/assets/abilityBehaviors/areaWaveAbilities.json`、`core/assets/abilityBehaviors/reactions.json` |
| 单测（2） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/parser/AreaWaveAbilitiesConfigurationTest.java`、`ReactionsConfigurationTest.java`（新增） |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

该配置与单测不与任何已归档 change 的活动文件集合相交（已归档 change 不再编辑其
文件集合，仅本组按需刷新知识库结论）。共享行（`CODEBUDDY.md`、根 `build.gradle`、
`settings.gradle`、`.github/workflows/ci.yml`、`tools/check_all.py`）一律不动。

### D3 确定性接线形状

`areaWaveAbilities.json` 的 `AOeq` 条目保持
`NORMAL_POINTTARGET`、`onBeginCasting` 的 `storeValueLocally(targetLoc)`、
`createTimedTickingBuff(getFirstBuffId, getAbilityDuration)` +
`addBuff` + `createTemporarySpellEffectOnUnit` 结构，
以及 `periodicExecute(unique=earthquakeWave)` 内
`iterateUnitsInRangeOfLocationMatchingCondition(
location=getStoredLocationByKey(targetLoc), range=getAbilityArea,
condition=isUnitValidTarget(getMatchingUnit))` 与
`damageTarget(getAbilityDataAsFloat B)`：

- 只把 `delaySeconds` 由 `rawFloat 1` 换成
  `getAbilityDataAsFloat A`（`Oeq1`，`DataA1=0.5`）；
- 在 `iterationActions` 追加
  `createTimedBuff(buffId=getFirstBuffId, duration=getAbilityDuration)` +
  `addBuff(target=getEnumUnit, buff=getLastCreatedBuff)`，
  其 `onAddActions` / `onRemoveActions` 为一组
  `createNonStackingStatBuff` + `addNonStackingStatBuff(getBuffedUnit, ...)` +
  `storeValueLocally` 与 `removeNonStackingStatBuff(getBuffedUnit,
  getStoredNonStackingStatBuffByKey(...))`：
  `MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat C)`（`Oeq3`）。

`reactions.json` 的 `AIdd` 保持 `PASSIVE`、三个伤害修改 / 偏转监听器
及 `onRemoveAbility` 的既有移除动作；在 `onAddAbility` 追加两组
`createNonStackingStatBuff` + `addNonStackingStatBuff(getCastingUnit, ...)` +
`storeValueLocally`，在 `onRemoveAbility` 追加两个
`removeNonStackingStatBuff(getCastingUnit,
getStoredNonStackingStatBuffByKey(...))`：
`MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat C)`（`Def3`）、
`ATKSPD` + `negativeFloat(getAbilityDataAsFloat D)`（`Def4`），
沿用 `generalPassives.json` 的 `AUts` 先例。

`stackingKey` 用既有 `getAllowStackingKey`，`buffType` 为
`NonStackingStatBuffType` 枚举名，`negativeFloat` 表示减速因素，
不是发明的资产数值；全部资产数值经数据回调读取。
`[取舍]` `AIdd` 的 `DataC1` / `DataD1` 均为 0，接线后该资产版本下
无数值变化；`AOeq` 减速 buff 用 `getAbilityDuration` 作为时长、
`negativeFloat` 把降速百分比取负后作为 `MVSPDPCT` 的值
属本项目可表达口径，不声称与原版逐帧一致。
stat buff 只经 buff 生命周期挂载与移除，游戏状态仍只在渲染线程访问，
20 Hz 固定步长不变。`Oeq4(D,最终区域)` 缺少对应「距离」列、
需波机制接缝，`Ncr5` / `Ncr6` 标注「仅限信息面板」，
`liq4` / `Ucs2` 的形状缺口与其余无既有形状的语义字段
按数据纪律登记为边界。

### D4 参考项目对照（矩阵 T2）

按 `docs/references/UPSTREAM.md` 矩阵 T2，逐条给出借鉴 / 不借鉴 / 许可理由与可核验锚：

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 逐 code 语义注册表与数值分离 | `openwar3/src/sim/spells.ts:1814`、`openwar3/src/data/abilities.ts:680` | 按 base `code` 查表、数值由等级数据提供的纪律 | 不复制约 200 个 handler 体；本项目按 `code` 查表分派 |
| 数据纪律 | `openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按 `useSpecific` 读 `Data` 列、不凭技能名猜列、不发明数值 | `AGENTS.md:144` 的「Warsmash: study, don't lift」划定只读边界；其 docs 结论标 `[待核]` |
| 表现原语与逻辑层边界 | `openwar3/src/sim/spells.ts:212`、`openwar3/src/sim/spells.ts:38` | `emitEffect` 等属 `SpellApi` 表现组，与查询 / 效果分列 | 不把 `SpellApi` 原语搬成 Java 类，沿用既有 abilitybuilder 动作 |
| 统一分派入口 | `openwar3/src/sim/world.ts:22099` | 施法 / 投射物命中 / orb / 自动施法复用同一入口的分发形态 | 不改 `CAbilityData.getAbilityType()` 的按 `code` 查表语义 |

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

- [效果延迟口径] → `DataA1=0.5` 与既有 `rawFloat 1` 不同值，
  按资产值读取，不把巧合或字面量当语义依据。
- [stat buff 未成对移除] → 每个创建动作配 `storeValueLocally` 与
  `removeNonStackingStatBuff`，单测断言覆盖移除形状。
- [减速列近似] → `negativeFloat` 把因素取负后作为 `ATKSPD` / `MVSPDPCT`
  的 buff 值属本项目可表达口径，登记为取舍，不声称逐帧一致。
- [验证链成本] → 纯配置变化沿用现有 native binary，耗时如实记录。

## Migration Plan

无数据或配置迁移。顺序：四件套与前置只读复核 → 形状接线、
单测与文档 → 里程碑 D4 验收链 → 验收记录与剩余边界 → 归档并同步主规格。

## Architecture Principles Compliance

- **SRP**：接线、单测、文档与验收记录各自独立成节，触及。
- **OCP**：以新增声明式动作槽扩展能力实现，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：派生 change 只经既有 abilitybuilder 链路与既有验收命令生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
