# Design

## Context

见 proposal.md 的 Why：派生清单第 4 项把 `SpellApi` 的
`applyBuff` / stun / `unitsInArea` 原语映射到本项目 abilitybuilder 词汇。
`2027-01-01-slow-factor-shared-entries` 与
`2027-01-01-poison-slow-stat-buff-wiring` 给出「共享条目逐 code 分发」先例，
`areaWaveAbilities.json` 的 `AOeq` 给出
`storeValueLocally(targetLoc)` + `getStoredLocationByKey` 先例，
`ABActionCreateTimedBuff` 支持 `onExpireActions`，
`addStunBuff` 与 `createTimedLifeBuff` 已注册。

## Goals / Non-Goals

**Goals:** 用既有形状接 `Sta1` / `Sta3` / `Sta4`；沿用 D4 验收链。
**Non-Goals:** 不改生产 Java / 门禁 / CI / 台账口径；不虚构通过结论。

## Decisions

### D1 code 集合与台账口径

`Asta`（`summonedWards.json`）；1.27a
`DataA1=10` / `DataB1=250` / `DataC1=400` / `DataD1=6`，
`Dur1=150` / `HeroDur1=2.5`、`Rng1=500`、`UnitID1=otot`、
`BuffID1=Bsta`；同条目另三个 code 为 `Aeye` / `Ahwd` / `ANto`。
三分台账 `112 + 205 + 97 = 414`、`behavior_ids=305`、
表现绑定 52 / 302、骨架计数 90 不变；缺口清单基线
250 行 / 107 个 code。

### D2 文件集合

| 类别 | 文件 |
|---|---|
| 配置（1） | `core/assets/abilityBehaviors/summonedWards.json` |
| 单测（1） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/parser/SummonedWardsConfigurationTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

与派生清单其余子 change 分区不相交；共享行一律不动。

### D3 拆分与接线形状

`summonedWards.json` 的 `['Aeye','Ahwd','Asta','ANto']` 拆成
`['Aeye','Ahwd','ANto']` 与 `['Asta']`（共 3 个条目），
前者保留 `createTimedLifeBuff` / `createUnit` / `addBuff`。
`['Asta']` 的 `onEndCasting`：

1. `storeValueLocally(trapLoc, getTargetedLocation)`；
2. `createTimedBuff(buffId=getFirstBuffId,
   duration=getAbilityDataAsFloat A)`（`Sta1`）
   带 `onExpireActions`；
3. `addBuff(getCastingUnit, getLastCreatedBuff)`。

`onExpireActions` 保留既有三个动作，并追加
`iterateUnitsInRangeOfLocationMatchingCondition(
location=getStoredLocationByKey(trapLoc),
range=getAbilityDataAsFloat C,
condition=isUnitValidTarget(getMatchingUnit))`（`Sta3`），
其 `iterationActions` 为
`addStunBuff(target=getEnumUnit, buffId=getFirstBuffId,
duration=getAbilityDataAsFloat D)`（`Sta4`）。

`[取舍]` 以施法者身上的 timed buff 到期触发陷阱激活、
`Bsta` 同时用于延迟与眩晕标记，属本项目可表达口径；
`Sta2(B,侦察范围)` 需视野修饰形状，登记边界，
不声称与原版逐帧一致。

### D4 参考项目对照（矩阵 T2）

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 状态 / 控制原语 | `openwar3/src/sim/spells.ts:38` | `applyBuff` 等状态施加形态 | 不把 `SpellApi` 搬成 Java 类 |
| 范围查询原语 | `openwar3/src/sim/spells.ts:212` | `unitsInArea` 分组形态 | 沿用 `iterateUnitsInRangeOfLocationMatchingCondition` |
| 统一分派入口 | `openwar3/src/sim/world.ts:22099` | 同一入口的分发形态 | 不改 `CAbilityData.getAbilityType()` 按 `code` 查表 |
| 数据纪律 | `openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按 `useSpecific` 读 `Data` 列、不猜列 | 「study, don't lift」只读边界；docs 结论标 `[待核]` |

结论落回对照文档既有篇目，编号只增不重排。

### D5 验收链

沿用总 change 派生契约 / 里程碑 D4：本机门禁 → 本地提交 →
VM 全量同步 → 定向真红真绿 → `test --lite` / `build` /
`verify --skip-build` → 地图冒烟 → 验收记录 → 归档同步主规格 →
回写派生清单。只报实测。

## Risks / Trade-offs

- [共享条目拆分] → 按 code 分发，id 不重复、不跨文件注册。
- [到期触发近似] → 登记取舍，不改 `ABTimedBuff` 既有行为。

## Migration Plan

四件套 → 拆分、接线、单测与文档 → D4 验收链 → 验收记录 → 归档回写。

## Architecture Principles Compliance

- **SRP** 触及；**OCP** 以声明式条目扩展，不改仿真流程，触及；
  **LSP** / **DIP** / **ISP** 未触及；**LoD** / **CARP** 触及。
- 原则不用于放宽 Java 门禁、20 Hz 锁步确定性、
  渲染线程状态所有权或版权头。
