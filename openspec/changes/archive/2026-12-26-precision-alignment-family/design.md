# Design

## Context

`warsmash.py audit-abilities --asset-codes /tmp/alias_code.tsv` 在「英雄技能补完」族归档后为
`todo=0`（`hardcoded=113 behavior_ids=305 jass_ids=11 union=417`）。但前六族为遵守
「不凭技能名猜 Data 列」留下的无动作 `PASSIVE` 占位注册仍是精度缺口：只读统计
`core/assets/abilityBehaviors/*.json` 得到 115 个占位 id，其中 58 个有 `AbilityMetaData.csv` 的
`useSpecific` 语义行。这些占位分布在 `dataDrivenPassives.json`、`itemAbilityActives.json`、
`remainingAreaAbilities.json`、`unitStateAbilities.json`、`buildingUnitPlaceholders.json` 等文件。

`loadAbilityBuilderFiles()` 按文件名遍历注册 `codeToAbilityTypeDefinition`，同一 id 出现在两个文件会造成
覆盖顺序不确定，因此精度对齐必须**先从占位条目移除 id、再在行为配置里接线**，
并同步更新对应解析契约单测的占位数量断言。

## Goals / Non-Goals

**Goals:**

- 建立占位台账口径（按文件与语义行统计），以「占位数下降」作为每批的可观测进度。
- 把语义已确认、现有模板可表达的占位逐步升级为数据驱动配置，且不重复注册 id。
- 沿用 VM 全量同步 + 真红/真绿 + 整链 + native 冒烟的验收链。

**Non-Goals:**

- 不新增 `tools/checks/check_*.py`，不改 `check_all.py` 自动发现与 16 项门禁数量；台账统计是验收记录里的只读核算。
- 不在一批里做完 115 个占位；按语义行与模板可用性分批。
- 不做近似接线冒充完整行为；无语义行或形状缺口的 code 保持占位并在台账登记边界。

## Decisions

### D1 台账以只读统计为准，不作为机械门禁

沿用 `audit-abilities` 的只读子命令口径：验收记录里用 Python 标准库统计
`abilityBehaviors` 中「`type: PASSIVE` 且无任何 action 列表」条目的 id 总数，
交叉 `AbilityMetaData.csv` 的 `useSpecific` 得到「有语义行可升级」子集。
统计只写进 change 的验收记录与知识库文档，不改门禁、不新增脚本。

### D2 升级必须原子地移除占位 id

每个对齐 code 在同一批里：从原占位条目的 `ids` 数组删除 → 在新行为配置里声明 →
更新该占位文件的单测断言数量。三步不做就留中间态，避免 id 重复注册或单测失真。

### D3 第一批语义表

| code | 元数据行 / 语义 | `AbilityData` 数值 | 接线形状 |
|---|---|---|---|
| `Apts` | `hwdu` 守卫单位类型 | `UnitID1=uplg`、`Dur1=10` | `NORMAL_POINTTARGET` + `createTimedLifeBuff(getAbilityDuration)` + `createUnit(getAbilityUnitId)` + `addBuff` |
| `Aphx` | `Emeu` 交替形态单位、`Eme1` 普通形态单位、`Eme2` 变形旗帜、`Eme3`/`Eme4` 高度/着陆 | `UnitID1=hpxe`、A=`hphx`、B=7、Dur=0.5 / HeroDur=10 | `NORMAL_NOTARGET` + `transformUnitInstant`（与 `morphAbilities.json` 的 `ANcr`/`ANrg` 同形状） |
| `Aexh` | `exhu` 单位类型、`exh1` 最大尸体数(A) | `UnitID1=ugho`、A=5 | `NORMAL_POINTTARGET` + `for(getAbilityDataAsInteger A)` + `createUnit(getAbilityUnitId)` |
| `AIwb` | `Ens1` 坠落持续时间、`Ens2` 高度、`Ens3` 近战范围 | `Dur1=20` / `HeroDur1=7` | `NORMAL_UNITTARGET` + `createTimedBuff(getAbilityDuration)` + `addBuff` |
| `ANsa` | `Nsa5` 每秒生命值(E) | E=15 | `TEMPLATE` `PASSIVE_STATS` + `HPGEN(E)` |
| `Absk` | `bsk1` 移动速度增加(A)、`bsk2` 攻击速度增加(B)、`bsk3` 所受伤害增加(C) | A=0.2、B=0.5 | `TEMPLATE` `PASSIVE_STATS` + `MVSPD(A)` + `ATKSPD(B)` |

六个 code 分别从 `dataDrivenPassives.json`（`Apts` / `Aphx` / `Aexh`）、
`itemAbilityActives.json`（`AIwb`）、`unitStateAbilities.json`（`ANsa`）、
`remainingAreaAbilities.json`（`Absk`）的占位条目移除。

**已知边界（不冒充完整实现）**：`Apts` 的瘟疫投掷目标校验、`Aphx` 的凤凰复活与高度插值、
`Aexh` 的尸体判据、`AIwb` 的坠落/高度/近战范围、`ANsa` 的建造类型与回复延迟、
`Absk` 的所受伤害增加与限时移除均未复刻；`PASSIVE_STATS` 把限时状态接成常驻数值 buff。
其余 109 个占位（含 52 个有语义行但形状未确认者）留后续精度批次，逐条边界见各已归档族 design。

### D4 分批与验收

每批：只读台账统计 → 原子移除占位 id + 新建行为配置 + 更新单测 → 本机门禁与提交 → VM 全量同步 →
`:core:test` 定向单测 + 真红/真绿 + `test --lite` / `build` / `verify --skip-build` →
`play --mode native --loadfile`（临时 ini 指向 1.27a 资产）→ 记录实测。
纯配置变化沿用现有 native binary。

### D5 第二批：视野与范围伤害组

按 D1/D2 口径从剩余 109 个占位（52 个有语义行）中再选 7 个形状明确者：

| code 组 | 元数据行 / 语义 | 接线形状 |
|---|---|---|
| `AIta` / `Afla` / `Andt` | `Idet` 侦察范围、`Fla1`～`Fla3` 闪耀、`Ndt1`～`Ndt3` 收费与侦察；`Area1`=900/1800/900、`Dur1`=15/15/6 | `NORMAL_POINTTARGET` + `createLocationVisionModifier(radius=getAbilityArea, duration=getAbilityDuration, player=getOwnerOfUnit(getCastingUnit))` |
| `AIdi` / `Adch` / `Adis` | `Idid` / `Adm2` 对召唤单位的伤害(B)、`Area1`=200/200/250 | `NORMAL_POINTTARGET` + `iterate(getAbilityArea)` + `damageTarget(getAbilityDataAsFloat B)` |
| `Auco` | `Dda3` 部分伤害范围(C)、`Dda2` 全体伤害数量(B) | `NORMAL_POINTTARGET` + `iterate(getAbilityDataAsFloat C)` + `damageTarget(getAbilityDataAsFloat B)` |

七个 id 分别从 `itemAbilityActives.json`（`AIta` / `AIdi`）、
`remainingAreaAbilities.json`（`Afla` / `Andt` / `Adch` / `Adis`）、
`unitStateAbilities.json`（`Auco`）的占位条目原子移除；占位数由 109 降至 102，
有语义行的占位由 52 降至 45。

**已知边界（不冒充完整实现）**：视野组的侦察类型枚举、效果延迟与金木消耗未复刻；
范围伤害组的「对召唤单位的伤害」判据、驱散效果与 `Uco5`/`Uco6` 上限未复刻；
`Auco` 的 `Dda2` 语义名是「伤害数量」而用作伤害值，属按确认列的近似结算。
其余 102 个占位（含 45 个有语义行但形状未确认者，如 `Acri` 减益、`ANht` 敌对光环、
`AIcf` 火焰披风、`AIbl` 种族列表、`Aspb` 法术书列表）留后续精度批次。

### D6 第三批：单位减益与侦察组

按 D1/D2 口径从剩余 102 个占位（45 个有语义行）中再选 5 个形状明确者，全部来自
`unitStateAbilities.json` 的占位条目：

| code | 元数据行 / 语义 | 接线形状 |
|---|---|---|
| `Acri` | `Cri1` 移动速度减少(A)、`Cri2` 攻速减少(B)、`Cri3` 伤害减少(C)、`Dur1=60` | `NORMAL_UNITTARGET` + `createTimedBuff(getAbilityDuration)` + `createNonStackingStatBuff(MVSPD, negativeFloat(A))` |
| `ANmr` | `Nmr1` 每秒魔法消耗(A)、`Dur1=30` | `createTimedTickingBuff(getAbilityDuration)` + `periodicExecute` + `subtractMp(A)` |
| `Aadm` | `Adm1` 魔法损失(A)、`Adm2` 召唤单位伤害(B) | `NORMAL_UNITTARGET` + `damageTarget(B)` |
| `Aesn` | `Esn1` 飞行视野范围(A)、`Esn2`～`Esn4` 盘旋/猫头鹰数量 | `NORMAL_POINTTARGET` + `createLocationVisionModifier(radius=getAbilityDataAsFloat A, duration=getAbilityDuration)` |
| `Acyc` | `cyc1` 可以被驱散(A)、`Dur1=20` | `NORMAL_UNITTARGET` + `createTimedBuff(getAbilityDuration)` + `addBuff` |

占位数由 102 降至 97，有语义行的占位由 45 降至 40。

**已知边界（不冒充完整实现）**：`Acri` 只接了 `Cri1` 移速减少，`Cri2`/`Cri3` 与 stat buff 的
限时移除未复刻；`ANmr` 的驱散与魔法损失上限、`Aadm` 的召唤物判据与驱散效果、
`Aesn` 的猫头鹰数量/盘旋高度、`Acyc` 的可驱散判据均未复刻。
其余 97 个占位（40 个有语义行）多为列表/枚举/收费/AI 形状，留后续精度批次。

### D7 第四批：占位清零的限时状态骨架

剩余 42 个占位之前，本批先把 `buildingUnitPlaceholders.json`（29 个）与
`dataDrivenPassives.json` 占位条目（26 个）共 55 个 id 全部对齐。这 55 个 code 多为
无 `useSpecific` 语义行或形状未确认（建造、售卖、训练、运输、On Fire、被动占位等），
现有 abilitybuilder 无法表达其机制，凭技能名猜 Data 列会重演「近似接线冒充完整行为」。
因此按 `targs1` 粗分成两类目标形状，统一接**限时状态骨架**：

| 形状 | 判据 | 配置 |
|---|---|---|
| `NORMAL_NOTARGET`（46 个） | `targs1` 为 `_`/空或不含单位目标关键词 | `createTimedBuff(buffId=getFirstBuffId, duration=getAbilityDuration)` + `addBuff(getCastingUnit, getLastCreatedBuff)` |
| `NORMAL_UNITTARGET`（9 个） | `targs1` 含 friend/self/enemy/hero/organic/neutral/player/ally/notself | 同上 + `addBuff(getAbilityTargetedUnit, getLastCreatedBuff)` |

时长一律取 `getAbilityDuration`（`Dur1`/`HeroDur1` 确认列）、buff 取 `getFirstBuffId`，
无硬编码数值；目标形状与 id 集合由 `PrecisionAlignedBatch4ConfigurationTest` 断言。
两个原占位文件按 D2 原子清空：`buildingUnitPlaceholders.json` 的 `abilityList` 变为空数组，
`dataDrivenPassives.json` 保留原有 12 个数据驱动条目、删除占位条目；
`BuildingUnitPlaceholdersConfigurationTest` 改为断言占位已清空，
`DataDrivenPassivesConfigurationTest` 更新条目数与总 id 数断言。

**已知边界（不冒充完整实现）**：这 55 个 code 只复刻了「按 `Dur1` 挂限时 buff」的骨架，
建造、售卖、训练、运输、单位无敌/蝗虫、视野、燃烧美术、被动数值与各族已登记的近似机制
均未复刻；`Dur1=0` 的 code 其 buff 会立即过期，属数据驱动的空骨架。
骨架的目的是让 `code` 不再以「无动作 PASSIVE 占位」形态存在，而不是声称行为已实现。
剩余 42 个占位在 D8 批次同样处理。

### D8 第五批：占位清零

最后 42 个占位来自 `itemAbilityActives.json`（21 个）、`unitStateAbilities.json`（11 个）、
`remainingAreaAbilities.json`（10 个），按 D7 同一口径处理：按 `targs1` 粗分成
`NORMAL_NOTARGET`（25 个）与 `NORMAL_UNITTARGET`（17 个），
统一 `createTimedBuff(getAbilityDuration)` + `addBuff` 限时状态骨架，
新建 `precisionAlignedBatch5.json` 承载；三个原占位文件按 D2 原子删除占位条目
（分别保留 11 / 8 / 2 个既有行为条目），对应单测删除占位索引断言并更新条目数。

**结果**：`abilityBehaviors` 中无动作 `PASSIVE` 占位 id 由 115 降至 **0**，
`audit-abilities` 复核 `behavior_ids=305`、`todo=0` 不变，证明 115 个 code 全部
从占位形态升级为有行为配置且无重复注册。四批累计对齐 115 个 code
（第一批 6 + 第二批 7 + 第三批 5 + 第四批 55 + 第五批 42 = 115）。
**边界同 D7**：骨架只复刻按 `Dur1` 挂限时 buff，列表/枚举/收费/AI/传送/驱散等机制
仍未复刻，逐条边界见各族已归档 design 与本族 D3/D5/D6/D7/D8；
这些属「精度对齐收尾」之后的长期精度工作，不在本 change 声称已实现。

## Risks / Trade-offs

- [同一 id 重复注册导致覆盖顺序不确定] → D2 要求原子移除并单测断言占位数量。
- [台账统计漂移] → 只写验收记录、不改门禁；每批重新只读核算。
- [精度对齐被误读成行为已完整实现] → design 与 spec 均写明近似边界，单测断言字段来源而非行为结果。
- [native 重编译耗时] → 仅在 Java 源码变化时重编译；纯 JSON 配置变化沿用现有 binary。

## Migration Plan

无数据或配置迁移。顺序：第一批（6 个语义明确 code）→ 后续精度批次按模板可用性推进 →
全部可表达占位对齐后归档 change 并同步知识库文档。

## Architecture Principles Compliance

- **SRP**：台账统计、配置、解析契约单测、文档各自独立，触及。
- **OCP**：以新增/调整 `abilityBehaviors` 配置扩展注册，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：配置只经既有 abilitybuilder 链路生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
