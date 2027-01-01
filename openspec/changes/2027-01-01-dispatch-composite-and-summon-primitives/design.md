# Design

## Context

见 proposal.md 的 Why：派生清单第 5 项把 `SpellApi` 的
复合机制（`requestSummon` / `unitsInArea` / `spellDamage`）映射到
本项目 abilitybuilder 词汇。
`areaWaveAbilities.json` 给出
`iterateUnitsInRangeOfLocationMatchingCondition` +
`damageTarget(getAbilityDataAsFloat ...)` 的范围伤害先例，
`complexSummons.json` 自身的 `['ANin','AUin']` 给出
`createTimedLifeBuff` + `createUnit` + `addBuff` 的召唤链先例。

## Goals / Non-Goals

**Goals:** 用既有形状接 `ANin` / `AUin` 的 `Uin1`；沿用 D4 验收链。
**Non-Goals:** 不改生产 Java / 门禁 / CI / 台账口径；不虚构通过结论。

## Decisions

### D1 code 集合与台账口径

`ANin` / `AUin`（`complexSummons.json` 共享条目）；1.27a
`DataA1=50`、`Area1=250`、`Rng1=900`、`UnitID1=ninf`、
`BuffID1=BNin`；`ANdo`（Pit Lord - Doom）`Ndo1(A,每秒伤害)=40`
登记边界。三分台账 `112 + 205 + 97 = 414`、
`behavior_ids=305`、表现绑定 52 / 302、骨架计数 90 不变；
缺口清单基线 247 行 / 107 个 code（子 change 4 后）。

### D2 文件集合

| 类别 | 文件 |
|---|---|
| 配置（1） | `core/assets/abilityBehaviors/complexSummons.json` |
| 单测（1） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/parser/ComplexSummonsConfigurationTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

与派生清单其余子 change 分区不相交；共享行一律不动。

### D3 接线形状

`['ANin','AUin']` 保持 `NORMAL_POINTTARGET` 与既有
`createTimedLifeBuff(duration=getAbilityDataAsFloat B)` /
`createUnit(id=getAbilityUnitId, loc=getTargetedLocation)` /
`addBuff` 三动作；在 `onEndCasting` 追加
`iterateUnitsInRangeOfLocationMatchingCondition(
location=getTargetedLocation, range=getAbilityArea,
condition=isUnitValidTarget(getMatchingUnit))`，
`iterationActions` 为
`damageTarget(source=getCastingUnit, target=getEnumUnit,
damageType=getDamageTypeFromString(MAGIC),
damage=getAbilityDataAsFloat A)`。
数值一律经数据回调读取；`[取舍]` 以落地点范围伤害
表达 `Uin1`、不引入碰撞延迟与召唤额外数值，
属本项目可表达口径，不声称与原版逐帧一致。
`ANdo Ndo1` 需持续伤害 tick 形状与单测口径放宽，登记边界。

### D4 参考项目对照（矩阵 T2）

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 复合机制原语 | `openwar3/src/sim/spells.ts:38` | `requestSummon` / `unitsInArea` 分组形态 | 不把 `SpellApi` 搬成 Java 类 |
| 效果原语 | `openwar3/src/sim/spells.ts:212` | `spellDamage` 形态 | 沿用 `damageTarget` |
| 统一分派入口 | `openwar3/src/sim/world.ts:22099` | 同一入口的分发形态 | 不改 `CAbilityData.getAbilityType()` 按 `code` 查表 |
| 数据纪律 | `openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按 `useSpecific` 读 `Data` 列、不猜列 | 「study, don't lift」只读边界；docs 结论标 `[待核]` |

结论落回对照文档既有篇目，编号只增不重排。

### D5 验收链

沿用总 change 派生契约 / 里程碑 D4：本机门禁 → 本地提交 →
VM 全量同步 → 定向真红真绿 → `test --lite` / `build` /
`verify --skip-build` → 地图冒烟 → 验收记录 → 归档同步主规格 →
回写派生清单。只报实测。

## Risks / Trade-offs

- [共享条目同字母同义] → 两个 code 的 `Uin1` 都是 A 列伤害，
  可在共享条目内按字母接线，不拆条目。
- [验证链成本] → 纯配置变化沿用既有产物。

## Migration Plan

四件套 → 接线、单测与文档 → D4 验收链 → 验收记录 → 归档回写。

## Architecture Principles Compliance

- **SRP** 触及；**OCP** 以声明式动作扩展，不改仿真流程，触及；
  **LSP** / **DIP** / **ISP** 未触及；**LoD** / **CARP** 触及。
- 原则不用于放宽 Java 门禁、20 Hz 锁步确定性、
  渲染线程状态所有权或版权头。
