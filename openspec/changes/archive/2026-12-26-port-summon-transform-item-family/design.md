# Design

## Context

`warsmash.py audit-abilities --asset-codes /tmp/alias_code.tsv` 给出 149 个 todo code。按
1.27a `Units\AbilityMetaData.csv` 的 `useSpecific` 语义列与 `UI\WorldEditStrings.txt` 的本地化名分类，
「召唤 / 变形 / 物品」族占 55 个，本项目已有的对应基建：

| 子族 | 判据 | 本项目等价物 | 现状 |
|---|---|---|---|
| 召唤 | 元数据有 `UnitID` 语义列（`hwdu` / `Stau` / `Ntou` / `Osf1` / `Uin4`） | `RaiseDead.json` 的 `NORMAL_AUTOTARGET` + `createUnit` + `createTimedLifeBuff` + `for` | 4 个 id，18 个 todo |
| 变形 | `Emeu` / `Eme1` / `morphFlags`，或 Hex / Polymorph 类 | `Transformations.json` 的 `NORMAL_NOTARGET` + `alternateUnitId` | 9 个 id，4 个 todo |
| 物品 | `AI*` 开头的物品能力 code | `itemSimple.json` 与各 `*Actives.json` | 39 个 todo |

`AbilityBuilderParserUtil.loadAbilityBuilderFiles()` 遍历 `new File("abilityBehaviors")` 下所有文件并交给
`CAbilityDataAbilityBuilderFileListener` 注册 `codeToAbilityTypeDefinition`，因此新增配置无需改 Java 注册代码。

## Goals / Non-Goals

**Goals:**

- 用现有 abilitybuilder 模板按 `AbilityMetaData` 确认的字段语义，为召唤/变形/物品子族接上由 SLK 数值驱动的行为。
- 建立本族的可观测进度：每批 `audit-abilities` 记录 todo 下降，单测断言配置可解析。
- 沿用 VM 全量同步 + 真红/真绿 + 整链 + native 冒烟的验收链。

**Non-Goals:**

- 不重造召唤/变形系统，不改 `CSimulation` 核心；不改 `CAbilityData.getAbilityType()` 语义。
- 不在本 change 一次做完 55 个 code；按子族（守卫/召唤 → 变形 → 物品 → 引导/复活等）分批。
- 不做近似接线冒充完整行为；字段语义未确认的 code 留到后续批次，不凭技能名猜 Data 列。
- 不新增 `tools/checks/check_*.py`、不改冻结门禁数量。

## Decisions

### D1 字段语义以 AbilityMetaData + WorldEditStrings 为准

沿用上族的语义表口径：`AbilityMetaData.csv` 的 `useSpecific` 给出字段行适用的 code 列表，
`data` 给出 Data 列索引（1 = DataA），`displayName` 经 `WorldEditStrings.txt` 得到本地化名，
`field` 区分 `Data` / `UnitID`；再交叉 `AbilityData.csv` 的 `UnitID1` / `Dur1` / `DataA1` 实际数值。
例如 `hwdu` = 守卫单位类型、`Stau` = 守卫单位类型、`Ntou` = 召唤单位类型、
`Osf2` = 召唤单位数量（DataB）、`Uin4` = 召唤单位。接线只使用能确认语义的字段。

### D2 召唤子族复用 RaiseDead 的数据驱动模板

`RaiseDead.json` 已证明 `createTimedLifeBuff(buffId=getFirstBuffId, duration=getAbilityDuration)` +
`for(times=getAbilityDataAsInteger A)` + `createUnit(id=getAbilityDataAsID C, loc=...)` +
`addBuff(target=getLastCreatedUnit, buff=getLastCreatedBuff)` 能精确表达「按数量召唤限时单位」。
守卫/召唤子族改用 `NORMAL_POINTTARGET` + `getTargetedLocation`，单位类型取 `getAbilityUnitId`
（`UnitID1` 列），数量取 `getAbilityDataAsInteger`，限时生命取 `getAbilityDuration`（自动区分
`Dur1` / `HeroDur1`），全部数据驱动、无硬编码数值。

### D3 变形子族沿用 Transformations 模板

`Transformations.json` 的 `displayFields.alternateUnitId = getAbilityUnitId` 与
`NORMAL_NOTARGET` + `onBeginCasting` 已覆盖 9 个变形 code；待变样子族核对
`Emeu` / `Eme1` / `morphFlags` 语义后再决定是否可纯配置接线，需要新基建的单列批次。

### D4 物品子族按能力形状分批

39 个 `AI*` todo 横跨点目标 / 单位目标 / 无目标 / 被动，机制包括消耗品、卷轴、法球、光环与变身，
不能用一个模板批量接线；按 `KNOWN_ABILITIES` 的 target 与元数据语义逐子族处理。

### D5 分批与验收

每批：新增/扩展 `abilityBehaviors` 配置 → 单测断言解析与 id 集合 → 本机门禁与提交 → VM 全量同步 →
`:core:test` 定向单测 + 真红/真绿 + `test --lite` / `build` / `verify --skip-build` →
必要时重编译 native binary 并跑 `play --mode native --loadfile`（临时 ini 指向 1.27a 资产）→ 记录实测。
纯配置变化沿用现有 native binary 并在验收记录里说明。

### D6 第一批守卫/召唤子族的语义表与边界

按 D1 口径从 1.27a `AbilityMetaData.csv` / `AbilityData.csv` 得到第一批五个 code 的字段：

| code | 元数据行 / 语义 | `UnitID1` / `Dur1` / 数量 |
|---|---|---|
| `Aeye` | `hwdu` 守卫单位类型 | `oeye` / 600s / 无数量列 |
| `Ahwd` | `hwdu` 守卫单位类型 | `ohwd` / 30s / 无数量列 |
| `Asta` | `Stau` 守卫单位类型，`Sta1` 激活延迟、`Sta2` 侦察范围、`Sta3` 爆炸范围、`Sta4` 眩晕持续时间 | `otot` / 150s / 无数量列 |
| `ANto` | `Ntou` 召唤单位类型 | `ntor` / 40s / 无数量列 |
| `AIsh` | `Osf1` 召唤单位、`Osf2` 召唤单位数量（DataB） | `otbk` / 60s / `DataB1=2` |

前四个共用一个 `NORMAL_POINTTARGET` 条目，`AIsh` 用 `for(times=getAbilityDataAsInteger B)` 表达数量；
`createUnit` 的位置取 `getTargetedLocation`、单位类型取 `getAbilityUnitId`（逐等级读 `UnitID1`），
`createTimedLifeBuff` 的时长取 `getAbilityDuration`（英雄自动走 `HeroDur1`）、buff id 取 `getFirstBuffId`。

**已知边界（不冒充完整实现）**：`Asta` 的激活延迟/侦察/爆炸/眩晕、`ANto` 龙卷风的移动与建筑伤害光环、
`Aeye` 的视野与反隐、`Ahwd` 的治疗光环均未复刻；召唤特效、`targs1` 目标校验与守卫触发 AI 也未复刻。
`createUnit` 的 `playerIndex` 省略，归属施法者玩家；`explode` 固定为 false。这些留后续精度批次。

### D7 第二批变形子族的语义表与边界

按 D1 口径核对 1.27a `AbilityMetaData.csv` 与 `AbilityData.csv`，变形子族 4 个 todo 的字段：

| code | 元数据行 / 语义 | `UnitID1` / `DataA1` / `DataB1` / `Dur1` / `HeroDur1` |
|---|---|---|
| `ANcr` | `Emeu` 交替形态单位、`Eme1` 普通形态单位、`Eme2` 变形旗帜、`Eme3`/`Eme4` 高度/着陆时长 | `Nalm` / `Nalc` / `1` / `0.35` / `15` |
| `ANrg` | 同上 | `Nrob` / `Ntin` / `1` / `1.5` / `0` |
| `Aply` | `Ply1` 最大野生生物等级、`Ply2` 变形单位-地面、`Ply3`/`Ply4`/`Ply5` 空中/两栖/水中 | 空 / `5` / `nshe` / `60` / `60` |
| `AOhx` | 同 `Ply*` 行 | 空 / `99` / `npig,nsea,...` 候选列表 / `15` / `4` |

`ANcr` / `ANrg` 用 `NORMAL_NOTARGET` + `transformUnitInstant`：交替形态取 `getAbilityUnitId`（`Emeu`），
普通形态取 `getAbilityDataAsID A`（`Eme1`），`permanent` / `requiresPayment` 由 `Eme2` 的位标志
（`i&` 8 / 16）驱动，变形时间取 `getAbilityDuration`、强制变回时间取 `getAbilityHeroDuration`、
buff 取 `getFirstBuffId`；再用 `isTransformingToAlternate` 切开关状态。`Aply` 用 `NORMAL_UNITTARGET`
+ `transformUnitInstant`，地面形态取 `getAbilityDataAsID B`（`Ply2` 确认为 `nshe`），时长取
`getAbilityDuration`。

**已知边界（不冒充完整实现）**：`AOhx` 的 `Ply2`/`Ply3`/`Ply4`/`Ply5` 都是逗号分隔的候选单位列表，
现有 abilitybuilder 没有字符串拆分回调，`getAbilityDataAsID` 对非 4 字符串会抛
`IllegalArgumentException`；因此该 code 只按 `BOhx` + `Dur1`/`HeroDur1` 挂限时 buff 作占位接线，
不读取候选列表。`ANcr` 的移动/攻速奖励、`ANrg` 的力量/防御奖励（信息面板列）、变形特效、
`Eme3`/`Eme4` 高度与着陆插值、金币/木材/人口费用显示字段均未复刻；留精度批次。

### D8 第三批物品子族的语义表与边界

按 D1 口径核对 38 个剩余 `AI*` todo 的 `useSpecific` / `data` / `displayName` 与 `AbilityData.csv` 数值，
能纯配置接线且语义已确认的 12 个 code 分组如下：

| code 组 | 元数据行 / 语义 | 接线形状 |
|---|---|---|
| `AIhe` | `Ihpg` 生命值取得（DataA） | `NORMAL_NOTARGET` + `heal(getAbilityDataAsFloat A)` |
| `AIre` | `Ihps` 生命值回复（DataA）、`Imps` 魔法点回复（DataB） | 同上 + `addMp(B)` |
| `AIha` | `Ihpg` 生命值取得（DataA） | `NORMAL_POINTTARGET` + `iterateUnitsInRangeOfLocationMatchingCondition`（`getAbilityArea`）+ `heal(A)` |
| `AImr` | `Impg` 魔法点取得（DataA） | 同范围迭代 + `addMp(A)` |
| `AIra` | `Ihps` / `Imps`（DataA / DataB） | 同范围迭代 + `heal(A)` + `addMp(B)` |
| `AIlu` | `Ilum` 获得木材（DataA） | `NORMAL_NOTARGET` + `giveResourcesToPlayer(lumber=getAbilityDataAsInteger A)` |
| `AIsa` / `AIsp` | `Ispi` 移动速度增加（DataA） | `TEMPLATE` `PASSIVE_STATS` + `MVSPD(A)` |
| `AIda` | `Idef` 防御奖励（DataA） | `TEMPLATE` `PASSIVE_STATS` + `DEF(A)` |
| `AIpv` | `ipv1` 伤害奖励（DataA）、`ipv2` 生命偷取数量（DataB） | `TEMPLATE` `PASSIVE_STATS` + `ATK(A)` + `HPSTEAL(B)` |
| `AIpm` | `ipmu` 单位类型（`UnitID1=nglm`） | `NORMAL_POINTTARGET` + `createUnit(getAbilityUnitId, getTargetedLocation)` |
| `AImo` | `imou` 引诱单位类型（`UnitID1=nlur`）、`imo1` 诱惑数量（DataA）、`Dur1=60` | `createTimedLifeBuff(getAbilityDuration)` + `for(getAbilityDataAsInteger A)` + `createUnit` |

其余 24 个 `AI*` code 的字段语义与能力形状尚未确认（`AIbl` 的 `Ibl1` 是「每个玩家种族」的
逗号分隔 `UnitID1` 列表，现有 `getAbilityUnitId` 只能取 4 字符串、会退化成 `War3ID.NONE`），
按第十批的既有口径做**无动作 `PASSIVE` 占位注册**，不读取任何 Data 列、不冒充行为实现。
`AIan` / `AIrs` 属于「复活/尸体」形状，需 `resurrect` 与尸体筛选链，刻意留到第四批。

**已知边界（不冒充完整实现）**：`PASSIVE_STATS` 把限时消耗品接成常驻数值 buff（`AIsp` 的
`Dur1=45`、`AIsa` 的 AoE 范围、`AIpv` 的 `ipv3` 原始值判定未复刻）；`AImo` 的 `imo2` 激活延迟、
`imo3` 引诱间隔与 `Area1` 引诱范围未复刻；`AIpm` 无 `Dur1`，因此不挂限时生命。
`Icfd`/`Icfm`（`AIcf` 火焰披风）、`Idim`/`Idid`（`AIdi`）、`idc1`～`idc3`（`AIdc`）、
`Idet`（`AIta`）、`Det1`（`AIrv`）、`Ifa1`/`Idel`（`AIfa`）、`Ens1`～`Ens3`（`AIwb`）、
`Irec`/`Itpm`/`Itp2`（`AIrt`/`AItp`）等虽有语义行，但对应的范围/驱散/传送/引导链缺可用
abilitybuilder 形状，全部留精度批次。

### D9 第四批引导/复活等复杂召唤的语义表与边界

按 D1 口径核对剩余 10 个本族 todo 与 2 个相邻形状 code 的字段，新建 `complexSummons.json`：

| code 组 | 元数据行 / 语义 | 接线形状 |
|---|---|---|
| `AIan` / `AIrs` / `ACad` | `Cad1` / `Hre1` 召唤尸体数量（DataA）、`Area1=900`、`Hre2` 复活单位无敌 | `NORMAL_NOTARGET` + `matchingCorpseExistsInRangeOfUnit` 守卫 + `for(getAbilityDataAsInteger A)` + `resurrect(getNearestCorpseInRangeOfUnit)` |
| `Aps2` | `Dur1`/`HeroDur1=4.5`、`Bpos`/`Bpoc`，Possession (Channeling) | `NORMAL_UNITTARGET` + `beginChanneling` / `finishChanneling` + `createTimedBuff(getAbilityDuration, getFirstBuffId)` |
| `ANdo` | `Ndou` 召唤单位类型（`nba2`）、`Ndo2` 召唤单位数量（DataB）、`Ndo3` 召唤单位持续时间（DataC=120） | `createTimedLifeBuff(getAbilityDataAsFloat C)` + `for(B)` + `createUnit(getAbilityUnitId)` |
| `ANin` / `AUin` | `Uin4` 召唤单位（`ninf`）、`Uin2` 持续时间（DataB） | `createTimedLifeBuff(getAbilityDataAsFloat B)` + `createUnit(getAbilityUnitId, getTargetedLocation)` |
| `ANpa` | `ipmu` 单位类型（`ncfs`）、`Npa5` 召唤单位计算（DataE）、`Npa6` 召唤单位的持续时间（Cast1=90） | `createTimedLifeBuff(getAbilityCastTime)` + `for(E)` + `createUnit` |
| `ANsl` | `Nsl1` 单位保护（`nzom`）、`Dur1=3` | `createTimedLifeBuff(getAbilityDuration)` + `createUnit` |
| `ANwm` | `Hwe1` 召唤单位类型（`ncfs`）、`Hwe2` 召唤单位计算（DataA=2）、`Dur1=60` | `createTimedLifeBuff(getAbilityDuration)` + `for(A)` + `createUnit` |
| `Abtl` | `Btl1` 允许单位类型（`opeo`）、`Btl2` 临时占有单位（DataB） | `createUnit(getAbilityUnitId, getUnitLocation(getCastingUnit))` |
| `Agyd` | `Gydu` 尸体单位类型（`ugho`）、`Gyd1` 最大尸体数（DataA=5） | `for(A)` + `createUnit` |

**已知边界（不冒充完整实现）**：`resurrect` 的 `getNearestCorpseInRangeOfUnit` 在同一批循环里
会重复命中最近尸体，实际复活数量不等于 `DataA`；`Hre2` 无敌、`Uan3` 继承升级、`BUan`
限时单位、`targs1` 尸体校验与复活特效均未复刻。`Aps2` 只接引导开关与限时 buff，
占据单位（Possession）本身未复刻；`ANdo` 的 `Ndo1` 每秒伤害、`ANpa` 的 `Poi1` 寄生伤害、
`ANin`/`AUin` 的 `Uin1` 伤害与 `Uin3` 碰撞延迟、`Abtl` 的运输装载与 `Agyd` 的
`Gyd2`/`Gyd3` 范围同样留精度批次。全部数值来自已确认的 `useSpecific` 字段行，不凭技能名猜 Data 列。

## Risks / Trade-offs

- [JSON 配置语法错误在运行时才暴露] → 用 `AbilityBuilderParserUtil` 的解析器契约单测覆盖新增文件，并在 native 冒烟里观察启动日志。
- [字段语义误读导致数值错误] → 只接 `useSpecific` 已确认的字段行，其余子族逐批核对。
- [native 重编译耗时] → 仅在 Java 源码变化时重编译；纯 JSON 配置变化沿用现有 binary。

## Migration Plan

无数据或配置迁移。顺序：本族第一批（守卫/召唤）→ 变形 → 物品 → 更复杂的召唤/复活子族 →
归档本 change 并同步知识库文档，之后进入 D5 的下一族（引导/波次/区域）。

## Architecture Principles Compliance

- **SRP**：配置、解析契约单测、文档各自独立，触及。
- **OCP**：以新增 `abilityBehaviors` 配置扩展注册，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：配置只经既有 abilitybuilder 链路生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
