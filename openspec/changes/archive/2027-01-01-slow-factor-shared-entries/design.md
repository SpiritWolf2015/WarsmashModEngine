# Design

## Context

见 proposal.md 的 Why：缺口清单剩余 270 行 / 111 个 code，
`areaWaveAbilities.json` 的 `['ACbf','ACtc']` 与
`dataDrivenPassives.json` 的 `['Acor','Aliq']` 各是共享条目，
同字母 B/C/D 对组内两个 code 语义不同（后者甚至无对应字段），
不能在共享条目内按字母接线。
`2026-12-31-speed-stat-buff-wiring` 给出
`createNonStackingStatBuff` / `addNonStackingStatBuff` /
`removeNonStackingStatBuff` / `storeValueLocally` /
`getStoredNonStackingStatBuffByKey` / `negativeFloat` 的成对挂载先例；
`ABActionCreateTimedBuff` / `ABActionCreateTimedTickingBuff`
支持 `onAddActions` / `onRemoveActions`；
`f+` 已注册；`orb-spells` / `cloud-fog` /
`poison-slow-stat-buff-wiring` 给出「共享条目逐 code 分发」先例。

## Goals / Non-Goals

**Goals:**

- 按 code 分发两个共享条目，用既有非叠加属性 buff 与浮点加法形状
  接 `Ctc2` / `Ctc3` / `Ctc4` / `liq2` / `liq3`，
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
本批 code 集合为 `ACbf` / `ACtc`（`areaWaveAbilities.json`）与
`Acor` / `Aliq`（`dataDrivenPassives.json`），语义来源为 1.27a
`Units\AbilityMetaData.slk` 的 `useSpecific` / `data` 列、
`Units\AbilityData.slk` 的 `comments` / `DataA1`~`DataD1` /
`Area1` / `Dur1` / `HeroDur1` 与 `UI\WorldEditStrings.txt` 标签：

- `ACtc`（Thunder Clap (Creep)）：`Ctc1`（`data=1`，伤害）、
  `Ctc2`（`data=2`，对目标的额外伤害）、`Ctc3`（`data=3`，移动速度减少）、
  `Ctc4`（`data=4`，攻击速度减少）；`DataA1=70` / `DataB1=0` /
  `DataC1=0.25` / `DataD1=0.25`，`Area1=250`，`Dur1=4` / `HeroDur1=2`。
- `Aliq`（Liquid Fire）：`liq1`（`data=1`，额外每秒伤害）、
  `liq2`（`data=2`，移动速度减少）、`liq3`（`data=3`，攻击速度减少）、
  `liq4`（`data=4`，修理允许，`bool`）；`DataA1=8` / `DataB1=0` /
  `DataC1=0.8` / `DataD1=0`，`Dur1=3` / `HeroDur1=3`。
- `Acor`（Corrosive Breath）只有 `Cor1`（`data=1`，每秒伤害），
  `DataB1` / `DataC1` 为 `-`；`ACbf` 的专属字段为 `Ucs*` / `Nbf5`。

拆分只改条目归属，不改 code 归属；每批复算 `behavior_ids=305`、`todo=0`
与表现绑定 id 数（本组可复算口径基线 52 / 302），骨架计数 90 不变。

### D2 文件集合：本 change 独占

| 类别 | 文件 |
|---|---|
| 配置（2） | `core/assets/abilityBehaviors/areaWaveAbilities.json`、`core/assets/abilityBehaviors/dataDrivenPassives.json` |
| 单测（2） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/parser/AreaWaveAbilitiesConfigurationTest.java`、`DataDrivenPassivesConfigurationTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

该配置与单测不与任何已归档 change 的活动文件集合相交（已归档 change 不再编辑其
文件集合，仅本组按需刷新知识库结论）。共享行（`CODEBUDDY.md`、根 `build.gradle`、
`settings.gradle`、`.github/workflows/ci.yml`、`tools/check_all.py`）一律不动。

### D3 拆分与确定性接线形状

`areaWaveAbilities.json` 的 `['ACbf','ACtc']` 拆成 `['ACbf']` 与
`['ACtc']` 两个同文件 `NORMAL_POINTTARGET` 条目（共 7 个条目）。
`['ACbf']` 沿用原 `iterateUnitsInRangeOfLocationMatchingCondition`
+ `damageTarget(getAbilityDataAsFloat A)` 结构。
`['ACtc']` 沿用同一 iterate 结构，只把
`damageTarget.damage` 改为
`f+(getAbilityDataAsFloat A, getAbilityDataAsFloat B)`（`Ctc2`），
并在 `iterationActions` 追加 `createTimedBuff(buffId=getFirstBuffId,
duration=getAbilityDuration)` 与
`addBuff(target=getEnumUnit, buff=getLastCreatedBuff)`。
该 timed buff 的 `onAddActions` / `onRemoveActions` 为两组
`createNonStackingStatBuff` + `addNonStackingStatBuff(getBuffedUnit, ...)` +
`storeValueLocally` 与 `removeNonStackingStatBuff(getBuffedUnit,
getStoredNonStackingStatBuffByKey(...))`：
`MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat C)`（`Ctc3`）、
`ATKSPD` + `negativeFloat(getAbilityDataAsFloat D)`（`Ctc4`），
`stackingKey` 用既有 `getAllowStackingKey`。

`dataDrivenPassives.json` 的 `['Acor','Aliq']` 拆成 `['Acor']` 与
`['Aliq']` 两个同文件 `PASSIVE` 条目（共 13 个条目）。
`['Acor']` 保留原 `createAttackPostDamageListener` +
`createTimedTickingBuff` 毒伤害结构与 `onRemoveAbility`；
`['Aliq']` 沿用同结构，只给 `createTimedTickingBuff` 补
`onAddActions` / `onRemoveActions`：
`MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat B)`（`liq2`）、
`ATKSPD` + `negativeFloat(getAbilityDataAsFloat C)`（`liq3`），
同样 `getAllowStackingKey` 与成对移除。

`buffType` 字符串为既有 `NonStackingStatBuffType` 枚举名，
`negativeFloat` 表示减速因素，不是发明的资产数值；
全部资产数值经既有数据回调读取，不写成字面量。
stat buff 只经 buff 生命周期挂载与移除，游戏状态仍只在渲染线程访问，
20 Hz 固定步长不变。`liq4 修理允许`、`ACbf` 的 `Ucs*` / `Nbf5`
与其余无既有形状的语义字段按数据纪律登记为边界。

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

- [共享条目同字母不同义] → D3 按 code 分发并在 design 写明两组字段归属，
  不凭技能名猜列，前后复算台账三分。
- [stat buff 未成对移除] → 每个创建动作配 `storeValueLocally` 与
  `removeNonStackingStatBuff`，单测断言覆盖移除形状。
- [减速列近似] → `negativeFloat` 把因素取负后作为 `ATKSPD` / `MVSPDPCT`
  的 buff 值属本项目可表达口径，登记为取舍，不声称逐帧一致。
- [验证链成本] → 纯配置变化沿用现有 native binary，耗时如实记录。

## Migration Plan

无数据或配置迁移。顺序：四件套与前置只读复核 → 条目拆分与形状接线、
单测与文档 → 里程碑 D4 验收链 → 验收记录与剩余边界 → 归档并同步主规格。

## Architecture Principles Compliance

- **SRP**：拆分、接线、单测、文档与验收记录各自独立成节，触及。
- **OCP**：以新增声明式条目扩展能力实现，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：派生 change 只经既有 abilitybuilder 链路与既有验收命令生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
