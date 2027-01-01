# Design

## Context

见 proposal.md 的 Why：缺口清单剩余 262 行 / 110 个 code，
`channelAbilities.json` 的 `Auhf` 只剩 `Uhf2`、`Aclf` 只剩
`Nsi3` / `Nsi4`。
`2026-12-31-speed-stat-buff-wiring` 给出 `Auhf` 的 `ATKSPD` stat buff
与成对 stat buff 挂载先例，`2026-12-31-cloud-fog-chance-threshold`
给出 `Aclf` 的失误几率监听器与 `createTimedBuff` 的
`onAddActions` / `onRemoveActions` 先例，
`2027-01-01-soul-burn-stat-buff-wiring` 与
`2027-01-01-breath-of-frost-wave-and-repair-boundaries` 给出
`createTimedTickingBuff` + `periodicExecute` + `damageTarget` 的
每秒伤害先例。

## Goals / Non-Goals

**Goals:**

- 用既有 ticking buff 与非叠加属性 buff 形状接 `Uhf2` / `Nsi3` / `Nsi4`，
  数值一律经数据回调读取。
- 同步解析契约单测断言，沿用里程碑 D4 验收链，报告三分计数、
  `audit-abilities` 口径、表现绑定计数、缺口清单与覆盖率 / 变更行门禁。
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
本批 code 集合为 `Auhf` / `Aclf`（`channelAbilities.json`），
语义来源为 1.27a `Units\AbilityMetaData.slk` 的 `useSpecific` / `data` 列、
`Units\AbilityData.slk` 的 `comments` / `DataA1`~`DataD1` /
`Dur1` / `HeroDur1` / `BuffID1` / `targs1` 与 `UI\WorldEditStrings.txt` 标签：

- `Auhf`（Unholy Frenzy）：`Uhf1`（`data=1`，攻击速度奖励 (%)，已接）、
  `Uhf2`（`data=2`，每秒伤害）；`DataA1=0.75` / `DataB1=4`，
  `Dur1=45` / `HeroDur1=45`，`BuffID1=BUhf`，`targs1=air,ground,organic`。
- `Aclf`（Cloud of Fog）：`Nsi1`（`data=1`，攻击防止）、
  `Nsi2`（`data=2`，失误几率 (%)，已接）、
  `Nsi3`（`data=3`，移动速度调整）、`Nsi4`（`data=4`，攻击速度调整）；
  `DataC1=0` / `DataD1=0`，`Dur1=30` / `HeroDur1=30`，`BuffID1=Bclf`。

本批不拆条目、不改 code 归属；每批复算 `behavior_ids=305`、`todo=0`
与表现绑定 id 数（本组可复算口径基线 52 / 302），骨架计数 90 不变。

### D2 文件集合：本 change 独占

| 类别 | 文件 |
|---|---|
| 配置（1） | `core/assets/abilityBehaviors/channelAbilities.json` |
| 单测（1） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/parser/ChannelAbilitiesConfigurationTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

该配置与单测不与任何已归档 change 的活动文件集合相交（已归档 change 不再编辑其
文件集合，仅本组按需刷新知识库结论）。共享行（`CODEBUDDY.md`、根 `build.gradle`、
`settings.gradle`、`.github/workflows/ci.yml`、`tools/check_all.py`）一律不动。

### D3 确定性接线形状

`Auhf` 条目保持 `NORMAL_NOTARGET` 与
`onBeginCasting` / `onEndChannel` / `onEndCasting` 结构；
把 `createTimedBuff(buffId=getFirstBuffId, duration=getAbilityDuration)` 换成
`createTimedTickingBuff`，原 `onAddActions`（`ATKSPD` +
`getAbilityDataAsFloat A` 的 stat buff 组）与 `onRemoveActions` 原样保留，
只补 `onTickActions`：

- `periodicExecute(delaySeconds=rawFloat 1, unique=rawString unholyFrenzyDot)`，
  `periodicActions` 为
  `damageTarget(source=getBuffCastingUnit, target=getBuffedUnit,
  damageType=getDamageTypeFromString(MAGIC),
  damage=getAbilityDataAsFloat B)`（`Uhf2`）。

`Aclf` 条目保持 `NORMAL_POINTTARGET`、`beginChanneling` /
`finishChanneling`、`createTimedBuff` 的失误几率
`createAttackPreDamageListener` / `addAttackPreDamageListener` 与
`onRemoveActions` 的 `removeAttackPreDamageListener`；
在 `onAddActions` 追加两组
`createNonStackingStatBuff` + `addNonStackingStatBuff(getBuffedUnit, ...)` +
`storeValueLocally`，在 `onRemoveActions` 追加两个
`removeNonStackingStatBuff(getBuffedUnit,
getStoredNonStackingStatBuffByKey(...))`：

- `MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat C)`（`Nsi3`）；
- `ATKSPD` + `negativeFloat(getAbilityDataAsFloat D)`（`Nsi4`）。

`stackingKey` 用既有 `getAllowStackingKey`，`buffType` 为
`NonStackingStatBuffType` 枚举名，`negativeFloat` 表示调整因素，
不是发明的资产数值；全部资产数值经数据回调读取，不写成字面量。
`periodicExecute.delaySeconds` 的 `rawFloat 1` 是引擎固定的
每秒 tick 口径，不是资产时长。`[取舍]` `Aclf` 的
`DataC1` / `DataD1` 均为 0，接线后该资产版本下无数值变化；
`negativeFloat` 把调整值取负后作为 `ATKSPD` / `MVSPDPCT` 的值
属本项目可表达口径，不声称与原版逐帧一致。
stat buff 只经 buff 生命周期挂载与移除，游戏状态仍只在渲染线程访问，
20 Hz 固定步长不变。`liq4` / `Ucs2` 的形状缺口与其余无既有形状的
语义字段按数据纪律登记为边界。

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

- [timed buff 换成 ticking buff] → D3 保留原有 `onAddActions` /
  `onRemoveActions` 槽与 `buffId` / `duration`，只增 `onTickActions`，
  单测断言覆盖 `ATKSPD` 组仍在。
- [stat buff 未成对移除] → 每个创建动作配 `storeValueLocally` 与
  `removeNonStackingStatBuff`，单测断言覆盖移除形状。
- [调整列零值] → `DataC1` / `DataD1` 均为 0，接线后该资产版本下
  无数值变化，登记为取值口径，不声称逐帧一致。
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
