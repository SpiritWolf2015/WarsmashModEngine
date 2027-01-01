# Design

## Context

见 proposal.md 的 Why：派生清单第 3 项把 `SpellApi` 的
效果原语映射到本项目 abilitybuilder 词汇。
`2027-01-01-soul-burn-stat-buff-wiring` 给出
`delaySeconds` 由字面量 / 既有回调换成 `getAbilityDataAsFloat`
的先例，`2026-12-31-unit-classification-condition-shape`
给出 `isUnitHero` 分类条件，`fMin` 浮点上限回调已注册，
`channelAbilities.json` 自身的 `Amfl` 给出
`createTimedTickingBuff` + `periodicExecute` +
`iterateUnitsInRangeOfUnitMatchingCondition` 的范围伤害先例。

## Goals / Non-Goals

**Goals:** 用既有形状接 `mfl5` / `mfl3` / `mfl4`；沿用 D4 验收链。
**Non-Goals:** 不改生产 Java / 门禁 / CI / 台账口径；不虚构通过结论。

## Decisions

### D1 code 集合与台账口径

`Amfl`（`channelAbilities.json`）；1.27a
`DataA1=3` / `DataB1=1` / `DataC1=90` / `DataD1=50` /
`DataE1=12` / `DataF1=1`，`Dur1=30` / `HeroDur1=30`、
`Area1=750`、`Rng1=200`、`BuffID1=Bmfl,Bmfa`。
三分台账 `112 + 205 + 97 = 414`、`behavior_ids=305`、
表现绑定 52 / 302、骨架计数 90 不变；缺口清单基线
253 行 / 107 个 code。

### D2 文件集合

| 类别 | 文件 |
|---|---|
| 配置（1） | `core/assets/abilityBehaviors/channelAbilities.json` |
| 单测（1） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/parser/ChannelAbilitiesConfigurationTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

与派生清单其余子 change 分区不相交；共享行一律不动。

### D3 接线形状

`Amfl` 保持 `NORMAL_NOTARGET`、
`beginChanneling` / `finishChanneling`、
`createTimedTickingBuff(getFirstBuffId, getAbilityDuration)` +
`addBuff` 与 `periodicExecute(unique=manaFlare)` 内
`iterateUnitsInRangeOfUnitMatchingCondition(
originUnit=getBuffedUnit, range=getAbilityArea,
condition=isUnitValidTarget(getMatchingUnit))`：

- `delaySeconds` 改为 `getAbilityDataAsFloat E`（`mfl5`）；
- `iterationActions` 改为一个 `if(isUnitHero(getEnumUnit))`：
  `thenActions` 为 `damageTarget(damage=fMin(DataA, DataD))`（`mfl4`）、
  `elseActions` 为 `damageTarget(damage=fMin(DataA, DataC))`（`mfl3`），
  两个分支的 `source=getBuffCastingUnit` / `target=getEnumUnit` /
  `damageType=MAGIC` 保持。

`[取舍]` `fMin` 把最大伤害上限夹到既有 `mfl1` 伤害值上，
`isUnitHero` 沿用既有分类条件，属本项目可表达口径；
`mfl2(B,英雄-每点魔法值伤害)` 与 `mfl6(F,施法者仅限溅射)`
按数据纪律登记边界，不声称与原版逐帧一致。

### D4 参考项目对照（矩阵 T2）

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 效果原语 | `openwar3/src/sim/spells.ts:38`、`openwar3/src/sim/spells.ts:212` | `spellDamage` 等效果施加形态 | 不把 `SpellApi` 搬成 Java 类 |
| 等级数值助手 | `openwar3/src/sim/spells.ts:1814` | `d(lvl,i,def)` 把数值与行为分离 | 不复制 TS 源码，沿用 `getAbilityDataAsFloat` |
| 统一分派入口 | `openwar3/src/sim/world.ts:22099` | 同一入口的分发形态 | 不改 `CAbilityData.getAbilityType()` 按 `code` 查表 |
| 数据纪律 | `openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按 `useSpecific` 读 `Data` 列、不猜列 | 「study, don't lift」只读边界；docs 结论标 `[待核]` |

结论落回对照文档既有篇目，编号只增不重排。

### D5 验收链

沿用总 change 派生契约 / 里程碑 D4：本机门禁 → 本地提交 →
VM 全量同步 → 定向真红真绿 → `test --lite` / `build` /
`verify --skip-build` → 地图冒烟 → 验收记录 → 归档同步主规格 →
回写派生清单。只报实测。

## Risks / Trade-offs

- [damage 断言放宽] → 单测允许 `fMin` 并加 `isUnitHero` / 数据字段断言。
- [周期值变化] → `DataE1=12` 与既有 `getAbilityCastTime` 不同值，
  按资产值读取，不把巧合当语义依据。

## Migration Plan

四件套 → 接线、单测与文档 → D4 验收链 → 验收记录 → 归档回写。

## Architecture Principles Compliance

- **SRP** 触及；**OCP** 以声明式动作扩展，不改仿真流程，触及；
  **LSP** / **DIP** / **ISP** 未触及；**LoD** / **CARP** 触及。
- 原则不用于放宽 Java 门禁、20 Hz 锁步确定性、
  渲染线程状态所有权或版权头。
