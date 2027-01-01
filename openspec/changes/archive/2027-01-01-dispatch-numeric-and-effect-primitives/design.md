# Design

## Context

见 proposal.md 的 Why：派生清单第 2 项把 `SpellApi` 的
辅助数值 / 效果原语映射到本项目 abilitybuilder 词汇。
`reactions.json` 的 `AIdd` 给出
`createDamageTakenModificationListener` + `isAttackTypeEqual` +
`multiplyDamageTakenMultiplier` 的先例，
`generalPassives.json` 自身的 `Aeth` 给出
`createStateModBuff` + `getAbilityDataAsBoolean` 门控先例。

## Goals / Non-Goals

**Goals:** 用既有形状接 `mim1` / `Eth1`；沿用 D4 验收链并回写派生清单。
**Non-Goals:** 不改生产 Java / 门禁 / CI / 台账口径；不虚构通过结论。

## Decisions

### D1 code 集合与台账口径

`Amim` / `Aeth`（`generalPassives.json`）；1.27a
`DataA1=0`（魔法伤害因素）/ `DataA1=1`（变形免疫，`bool`）。
三分台账 `112 + 205 + 97 = 414`、`behavior_ids=305`、
表现绑定 52 / 302、骨架计数 90 不变；缺口清单基线
255 行 / 109 个 code。

### D2 文件集合

| 类别 | 文件 |
|---|---|
| 配置（1） | `core/assets/abilityBehaviors/generalPassives.json` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

与派生清单其余子 change 分区不相交；共享行一律不动。

### D3 接线形状

`Amim`：`onAddAbility` 追加 `createDamageTakenModificationListener`
（`actions` 为 `if(or(isAttackTypeEqual(MAGIC),
isAttackTypeEqual(SPELLS))) then
multiplyDamageTakenMultiplier(getAbilityDataAsFloat A)`）、
`storeValueLocally(amimMod)` 与
`addDamageTakenModificationListener(getCastingUnit, ...)`；
`onRemoveAbility` 追加
`removeDamageTakenModificationListener(getCastingUnit,
getStoredDamageTakenModificationListenerByKey(amimMod))`。
`Aeth`：`MORPH_IMMUNE` 的挂载条件改为
`and(bool(getAbilityDataAsBoolean A), bool(getAbilityDataAsBoolean B))`。
数值一律经数据回调读取；`[取舍]` `and` 组合保留既有 `Eth2`
口径并把 `Eth1` 作为共同门控，属本项目可表达口径，
不声称与原版逐帧一致。

### D4 参考项目对照（矩阵 T2）

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 等级数值助手 | `openwar3/src/sim/spells.ts:38` | `d(lvl,i,def)` 把数值与行为分离 | 不复制 TS 源码，沿用 `getAbilityDataAsFloat` |
| 效果原语 | `openwar3/src/sim/spells.ts:212` | `spellDamage` 等效果施加形态 | 不把 `SpellApi` 搬成 Java 类 |
| 统一分派入口 | `openwar3/src/sim/world.ts:22099` | 同一入口的分发形态 | 不改 `CAbilityData.getAbilityType()` 按 `code` 查表 |
| 数据纪律 | `openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按 `useSpecific` 读 `Data` 列、不猜列 | 「study, don't lift」只读边界；docs 结论标 `[待核]` |

结论落回对照文档既有篇目，编号只增不重排。

### D5 验收链

沿用总 change 派生契约 / 里程碑 D4：本机门禁 → 本地提交 →
VM 全量同步 → 定向真红真绿 → `test --lite` / `build` /
`verify --skip-build` → 地图冒烟 → 验收记录 → 归档同步主规格 →
回写派生清单。只报实测。

## Risks / Trade-offs

- [and 组合改变门控] → 保留 `Eth2` 既有口径，登记取舍。
- [验证链成本] → 纯配置变化沿用既有产物。

## Migration Plan

四件套 → 接线与文档 → D4 验收链 → 验收记录 → 归档回写。

## Architecture Principles Compliance

- **SRP** 触及；**OCP** 以声明式动作扩展，不改仿真流程，触及；
  **LSP** / **DIP** / **ISP** 未触及；**LoD** / **CARP** 触及。
- 原则不用于放宽 Java 门禁、20 Hz 锁步确定性、
  渲染线程状态所有权或版权头。
