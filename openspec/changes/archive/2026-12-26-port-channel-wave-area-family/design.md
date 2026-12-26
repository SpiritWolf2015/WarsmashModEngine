# Design

## Context

`warsmash.py audit-abilities --asset-codes /tmp/alias_code.tsv` 在上一族归档后给出 92 个 todo code。按
1.27a `Units\AbilityMetaData.csv` 的 `useSpecific` 语义列、`Units\AbilityData.csv` 的 `Area1` / `Cast1` / `Dur1`
数值列、`UI\WorldEditStrings.txt` 的本地化名，并交叉 openwar3 `SPELL_HANDLERS` 的
channel / wave / `launchWave` / `fireSalvo` / `tickDrains` 关键词，「引导 / 波次 / 区域」族占 33 个：

| 子族 | 判据 | 本项目等价物 | 现状 |
|---|---|---|---|
| 区域 | `Area1` 非空 | `iterateUnitsInRangeOfLocationMatchingCondition` + `getAbilityArea`，`humanHeroActives.json` 已用 | 26 个 todo |
| 波次 | handler 含 wave / `launchWave` / `fireSalvo` / `registerRepeatingArea` | `createTimedTickingBuff` + `periodicExecute` + `for`，`hostileDotAuras.json` 已用 | 11 个 todo（与区域重叠） |
| 引导 | `Cast1>0` 或 handler 含 channel / `tickDrains` | `beginChanneling` / `finishChanneling`，`complexSummons.json` 已用 | 3 个 `Cast1>0` code |

`AbilityBuilderParserUtil.loadAbilityBuilderFiles()` 遍历 `new File("abilityBehaviors")` 下所有文件并交给
`CAbilityDataAbilityBuilderFileListener` 注册 `codeToAbilityTypeDefinition`，因此新增配置无需改 Java 注册代码。

## Goals / Non-Goals

**Goals:**

- 用现有 abilitybuilder 模板按 `AbilityMetaData` 确认的字段语义，为区域 / 波次 / 引导子族接上由 SLK 数值驱动的行为。
- 建立本族的可观测进度：每批 `audit-abilities` 记录 todo 下降，单测断言配置可解析。
- 沿用 VM 全量同步 + 真红/真绿 + 整链 + native 冒烟的验收链。

**Non-Goals:**

- 不重造区域 / 引导 / 波次系统，不改 `CSimulation` 核心；不改 `CAbilityData.getAbilityType()` 语义。
- 不在本 change 一次做完 33 个 code；按子族（区域/波次 → 引导 → 精度对齐）分批。
- 不做近似接线冒充完整行为；字段语义未确认的 code 留到后续批次，不凭技能名猜 Data 列。
- 不新增 `tools/checks/check_*.py`、不改冻结门禁数量。

## Decisions

### D1 字段语义以 AbilityMetaData + WorldEditStrings 为准

沿用上两族的语义表口径：`AbilityMetaData.csv` 的 `useSpecific` 给出字段行适用的 code 列表，
`data` 给出 Data 列索引（1 = DataA），`displayName` 经 `WorldEditStrings.txt` 得到本地化名，
`field` 区分 `Data` / `UnitID` / `Cast`；再交叉 `AbilityData.csv` 的 `Area1` / `Cast1` / `Dur1` / `DataA1` 实际数值。
例如 `Ucs1` = 伤害（DataA）、`Ctc1` = 伤害（DataA）、`Oeq2` = 每秒对建筑的伤害（DataB）、
`Lsh1` = 每秒伤害（DataA）、`Esf1` = 施加伤害（DataA）、`spl1` = 分布式伤害因素（DataA）。
接线只使用能确认语义的字段。

### D2 区域子族复用范围迭代模板

`itemAbilityActives.json` 与 `humanHeroActives.json` 已证明
`iterateUnitsInRangeOfLocationMatchingCondition(location=getTargetedLocation, range=getAbilityArea,
condition=isUnitValidTarget(getMatchingUnit))` + `iterationActions` 能精确表达「按 `Area1` 结算范围内单位」。
区域子族把伤害数值取 `getAbilityDataAsFloat <确认列>`、范围取 `getAbilityArea`，全部数据驱动、无硬编码数值。

### D3 波次子族复用周期结算模板

`hostileDotAuras.json` 已证明 `createTimedTickingBuff(duration=getAbilityDuration)` +
`onTickActions: periodicExecute(delaySeconds=rawFloat 1, periodicActions=[...])` 能表达按间隔重复的波次。
波次子族的间隔与伤害取已确认的 Data 列，次数取 `getAbilityDataAsInteger`，不用墙钟时间与未播种 RNG。

### D4 引导子族沿用 channel 动作

`complexSummons.json` 的 `Aps2` 条目已挂 `beginChanneling` / `finishChanneling`，并配
`createTimedBuff(duration=getAbilityDuration)`；引导子族沿用该形状，时长取 `getAbilityDuration` 或
`getAbilityCastTime`（`Cast1>0` 的 `Amfl` / `Apos` / `Arpb`），buff 取 `getFirstBuffId`。

### D5 分批与验收

每批：新增/扩展 `abilityBehaviors` 配置 → 单测断言解析与 id 集合 → 本机门禁与提交 → VM 全量同步 →
`:core:test` 定向单测 + 真红/真绿 + `test --lite` / `build` / `verify --skip-build` →
必要时重编译 native binary 并跑 `play --mode native --loadfile`（临时 ini 指向 1.27a 资产）→ 记录实测。
纯配置变化沿用现有 native binary 并在验收记录里说明。

### D6 第一批区域/波次子族的语义表与边界

按 D1 口径从 1.27a 元数据得到第一批候选 code 的字段（实际落地范围在 apply 时按语义表逐条确认）：

| code | 元数据行 / 语义 | `Area1` / `Dur1` / 拟用形状 |
|---|---|---|
| `ACbf` | `Ucs1` 伤害(A)、`Ucs2` 最大伤害(B)、`Ucs3` 距离(C)、`Ucs4` 最终区域(D)、`Nbf5` 每秒伤害(E) | 150 / 5 / 范围迭代 + `damageTarget(A)` |
| `ACtc` | `Ctc1` 伤害(A)、`Ctc2` 额外伤害(B)、`Ctc3` 移速减少(C)、`Ctc4` 攻速减少(D) | 250 / 4 / 范围迭代 + `damageTarget(A)` |
| `AOeq` | `Oeq1` 效果延迟(A)、`Oeq2` 每秒对建筑的伤害(B)、`Oeq3` 单位降速(C)、`Oeq4` 最终区域(D) | 250 / 25 / ticking buff + `periodicExecute` |
| `AOhw` | `Ocl1` 每个目标的伤害(A)、`Ocl2` 目标攻击数量(B)、`Ocl3` 每个目标伤害减少(C) | 500 / 0 / 范围迭代 + `for(B)` |
| `Alsh` | `Lsh1` 每秒伤害(A) | 160 / 20 / ticking buff + `periodicExecute` |
| `ANmo` | `Esf1` 施加伤害(A)、`Esf2` 伤害间隔(B)、`Esf3` 建筑时间减少(C) | 300 / 12 / ticking buff + `periodicExecute` |
| `Adtn` | `Dtn1` 魔法损失(每单位)(A)、`Dtn2` 对召唤单位的伤害(B) | 300 / 0 / 范围迭代 + `damageTarget(B)` |
| `Advm` | `dvm1`～`dvm6`，其中 `dvm5` 召唤单位伤害(E) | 200 / 0 / 范围迭代 + `damageTarget(E)` |

第一批实际落地 7 个 code（`ACbf` / `ACtc` / `Adtn` / `Advm` 用范围迭代 + `damageTarget`，
`AOeq` / `Alsh` / `ANmo` 用 `createTimedTickingBuff` + `periodicExecute`）：
`AOhw` 的 `Ocl1` 语义名是「每个目标的伤害」而能力是治疗波，`Ocl2` 目标数量与 `Ocl3` 伤害衰减
需要跳跃链，逐条确认后留第二批引导/波次批次，不凭技能名猜 `heal` 形状。
周期条目在 `onBeginCasting` 用 `storeValueLocally` 存 `getTargetedLocation`，tick 内用
`getStoredLocationByKey` 定位，使波次围绕目标点而非施法者；`AOeq` / `Alsh` 的间隔按元数据
「每秒」取 `rawFloat 1`，`ANmo` 的间隔取 `Esf2`（DataB）确认列。

**已知边界（不冒充完整实现）**：波次的美术/投射物、`launchWave` 的行进命中判定、`fireSalvo` 的燃烧地面、
引导的打断与闪电束、目标上限与伤害衰减、建筑专用伤害判据、按地形/单位的过滤以及 `targs1` 精细校验
均未复刻；召唤特效、`Area1` 之外的范围列与英雄/召唤物判据同样留精度批次。
`periodicExecute` 的间隔在语义未确认时用已确认的间隔列，不用字面量猜秒数。

### D7 第二批引导子族的语义表与边界

按 D1/D4 口径核对 9 个引导 code 的字段：

| code 组 | 元数据行 / 语义 | `Cast1` / `Dur1` / `Area1` / 接线形状 |
|---|---|---|
| `Apos` | `Pos1` 最大野生生物等级(A)、`Pos3`/`Pos4` 无敌/魔免判据 | 1 / 0 / 空 / `NORMAL_UNITTARGET` + `beginChanneling`/`finishChanneling` + `createTimedBuff(getAbilityCastTime)` |
| `Arpb` | `Rej1` 生命值取得(A)、`Rej2` 魔法点取得(B)、`Rpb5`/`Rpb6` 单位上限 | 6 / 1 / 700 / `NORMAL_POINTTARGET` + 引导动作 + `iterate` + `heal(A)` + `addMp(B)` |
| `Amfl` | `mfl1` 单位-每点魔法值伤害(A)、`mfl5` 伤害魔法施放时间间隔(E) | 0.75 / 30 / 750 / `NORMAL_NOTARGET` + `createTimedTickingBuff(getAbilityDuration)` + `periodicExecute(getAbilityCastTime)` |
| `ANrc` / `Aclf` | `Nrc1` 创造单位技能(A)、`Nrc2` 创建单位数量(B)、`Nsi1`～`Nsi4` 云雾调整 | 0 / 1、30 / 900、300 / `NORMAL_POINTTARGET` + 引导动作 + `createTimedBuff(getAbilityDuration)` |
| `ANsu` / `Aams` / `Apsh` / `Auhf` | `Ams1`～`Ams4` 护盾、`Uhf1`/`Uhf2` 攻速与每秒伤害 | 0 / 0.67、90、1.5、45 / 空 / `NORMAL_NOTARGET` + 引导动作 + `createTimedBuff(getAbilityDuration)` |

`Cast1>0` 的 `Apos` / `Arpb` 用 `getAbilityCastTime`，其余用 `getAbilityDuration`；范围与伤害仍取
`getAbilityArea` / `getAbilityDataAsFloat`，无硬编码半径或伤害值。

**已知边界（不冒充完整实现）**：`Amfl` 的 `mfl1`「每点魔法值伤害」被近似成固定 DataA 伤害，
`mfl3`/`mfl4` 最大伤害与 `mfl5` 间隔未复刻；`Apos` 的占据单位、`Arpb` 的 `Rpb5`/`Rpb6` 单位上限、
`ANrc` 的 `Nrc1` 技能 id 列表与 `Nrc2` 数量、`Aclf` 的云雾攻速/失误调整、`ANsu` 的潜没变形、
`Aams` 的护盾吸收与 `Auhf` 的攻速奖励均未复刻；引导中断时的闪电束/特效清理同样留精度批次。

### D8 第三批收尾：数据驱动与占位注册的分界

按 D1 口径核对最后 17 个 code。能纯配置接线且语义已确认的 2 个：

| code | 元数据行 / 语义 | 接线形状 |
|---|---|---|
| `AOhw` | `Ocl1` 每个目标的伤害(A)、`Ocl2` 目标攻击数量(B)、`Ocl3` 每个目标伤害减少(C)、`Area1=500` | `NORMAL_POINTTARGET` + `iterate(getAbilityArea)` + `heal(getAbilityDataAsFloat A)` |
| `Advc` | `Dev2` 每秒伤害(B)、`Dev3` 最大野生生物等级(C)、`Area1=250` | `createTimedTickingBuff(getAbilityDuration)` + `periodicExecute` + `iterate(getAbilityArea)` + `damageTarget(B)` |

其余 15 个虽有语义行但缺可用的 abilitybuilder 形状，按第十批与物品族既有口径做**无动作
`PASSIVE` 占位注册**，不读取任何 Data 列、不冒充行为实现：

| code 组 | 已确认语义行 | 缺失的形状 |
|---|---|---|
| `ANdp` | `Ndp1` 产出单位(A 为逗号分隔列表)、`Ndp2`/`Ndp3` 最小/最大单位数 | 列表拆分与随机产出 |
| `ANht` | `Roa1`～`Roa7` 攻防与恢复调整 | 敌对光环的属性结算 |
| `AUds` | `Uds1` 最大单位、`Uds2` 魔法施放延迟、`Hmt3` 使用传送群 | 友军单位传送链 |
| `Ablp` | `Bli1` 扩张数量、`Bli2` 建造荒芜之地 | 地形/荒芜之地写入 |
| `Absk` | `bsk1`～`bsk3` 攻速/移速/受伤加成 | 自身狂暴状态机 |
| `Adch` / `Adis` | `Adm1` 魔法损失、`Adm2` 召唤单位伤害 | 驱散与召唤物判据 |
| `Afla` | `Fla1` 侦察类型、`Fla2` 效果延迟、`Fla3` 闪耀计算 | 视野修改器与延迟特效 |
| `Amec` | `mec1` 创建单位数量 | 无 `UnitID1` 的机械小动物 |
| `Andt` | `Ndt1`/`Ndt2` 金木消耗、`Ndt3` 侦察类型 | 收费与侦察链 |
| `Aspl` | `spl1` 分布式伤害因素、`spl2` 最大目标数 | 灵魂链伤害分摊 |
| `Atau` | `Tau1`～`Tau3` 挑衅判据 | 嘲讽 AI 行为 |
| `Amel` / `Asps` / `Atwa` | 无 `useSpecific` 语义行 | 形状完全未确认 |

**已知边界（不冒充完整实现）**：`AOhw` 的 `Ocl2` 跳跃次数与 `Ocl3` 伤害衰减未复刻（改为范围内
一次性恢复，且语义名「每个目标的伤害」按治疗波取 `heal`）；`Advc` 的 `Dev3` 野怪等级上限、
装载/运输状态与波次美术未复刻；15 个占位 code 只保证 `code` 有定义、命令卡不再是空壳，
不声称其行为已实现。全部留 D5 的「建筑/单位能力」与「精度对齐收尾」族。

## Risks / Trade-offs

- [JSON 配置语法错误在运行时才暴露] → 用 `AbilityBuilderParserUtil` 的解析器契约单测覆盖新增文件，并在 native 冒烟里观察启动日志。
- [字段语义误读导致数值错误] → 只接 `useSpecific` 已确认的字段行，其余子族逐批核对。
- [native 重编译耗时] → 仅在 Java 源码变化时重编译；纯 JSON 配置变化沿用现有 binary。

## Migration Plan

无数据或配置迁移。顺序：本族第一批（区域/波次）→ 引导子族 → 精度对齐批次 →
归档本 change 并同步知识库文档，之后进入 D5 的下一族（建筑/单位能力）。

## Architecture Principles Compliance

- **SRP**：配置、解析契约单测、文档各自独立，触及。
- **OCP**：以新增 `abilityBehaviors` 配置扩展注册，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：配置只经既有 abilitybuilder 链路生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
