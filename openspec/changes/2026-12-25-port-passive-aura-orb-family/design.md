# Design

## Context

`warsmash.py audit-abilities --asset-codes /tmp/alias_code.tsv` 给出 221 个 todo code。按 openwar3 的机制分类，
「被动 / 光环 / orb」族占 66 个。本项目已有的对应基建：

| openwar3 机制 | 本项目等价物 | 现状 |
|---|---|---|
| `AURA_BUFFS` 14 键 | `auras.json` 的 `AURA_STATS` 模板 + `CAbilityAbilityBuilderStatAuraTemplate` / `CBuffAuraBase` | 16 个 id，覆盖 13/14 键，仅缺 `Aapl`（敌对 dot 光环） |
| `ORB_ABILITIES` 24 键 | `CAbilityColdArrows`（`AHca` 已注册）、`CUnitAttackPreDamageListener` / `ABAttackPreDamageListener` | 仅 `AHca` 接线，其余 22 个在 todo |
| 被动路径 | `generalPassives.json` 的 `PASSIVE` 配置（`createAttackPreDamageListener`、`createEvasionListener`、`createDamageTakenModificationListener`）、`NonStackingStatBuff` | 21 个 id，仍有 43 个被动在 todo |

`AbilityBuilderParserUtil.loadAbilityBuilderFiles()` 遍历 `new File("abilityBehaviors")` 下所有文件并交给
`CAbilityDataAbilityBuilderFileListener` 注册 `codeToAbilityTypeDefinition`，因此新增配置无需改 Java 注册代码。

## Goals / Non-Goals

**Goals:**

- 用现有 `PASSIVE` 模板按 `AbilityMetaData.slk` 的字段语义，为一批攻击附带类 code 接上由 SLK 数值驱动的完整行为。
- 建立本族的可观测进度：每批 `audit-abilities` 记录 todo 下降，单测断言配置可解析。
- 沿用 VM 全量同步 + 真红/真绿 + 整链 + native 冒烟的验收链。

**Non-Goals:**

- 不重造光环/被动系统，不改 `CSimulation` 核心；`CUnit` 只增加攻击替换的优先级挂载入口，不改既有仿真流程。
- 不在本 change 一次做完 66 个 code；按子族（物品法球 → 箭类 → 单位攻击附带 → 被动 → `Aapl` dot 光环）分批。
- 不做近似接线冒充完整行为；字段语义未确认的 code 留到后续批次，不凭技能名猜 Data 列。
- 不新增 `tools/checks/check_*.py`、不改冻结门禁数量。

## Decisions

### D1 数据驱动优先于具名 Java 类

`generalPassives.json` 的 `AHbh` / `AOcr` / `ANdb` 已经证明 `PASSIVE` + `addAttackPreDamageListener` 能按
`getAbilityDataAsFloat` 精确表达暴击 / 重击 / 闪避，且由仿真种子随机驱动。照此模板接线比每个 code 写一个 Java 类
更贴近 openwar3 的「数值全部由数据驱动」，也符合本项目 H1/H2 与一文件一主体约束。

### D2 字段语义以 AbilityMetaData.slk 为准

1.27a `Units\AbilityMetaData.slk` 的 `Idam` 行给出 `field=Data`、`data=1`、`repeat=4`、`type=unreal`，
`useSpecific` 含 `AIfb,AIzb,AIob,AIll,AIlb,AIsb,AIpb` 等物品法球，即 DataA 是「攻击附带伤害量」。
`Idic` 行 `useSpecific=AIcb,AIlb,AIpb` 是另一列。接线只使用能确认语义的字段，避免 openwar3 文档里
「读错 Data 列导致 0.25 伤害」那类问题。

### D3 分批与验收

每批：新增/扩展 `abilityBehaviors` 配置 → 单测断言解析与 id 集合 → 本机门禁与提交 → VM 全量同步 →
`:core:test` 定向单测 + 真红/真绿 + `test --lite` / `build` / `verify --skip-build` →
必要时重编译 native binary 并跑 `play --mode native --loadfile`（临时 ini 指向 1.27a 资产）→ 记录实测。

### D4 自动施法箭的完整行为分两步

`CAbilityColdArrows`（`AHca` 已注册）目前只承载命令卡上的自动施法开关，`isAutoCastActive()` 未被仿真攻击链读取；
`CUnitAttack` 的 `ATTACKREPLACEMENT` 与 `CUnit.addPreDamageListener` 是现成的接入点。本族前两批按 `AbilityMetaData`
已确认的 DataA 语义接上「攻击附带伤害」，属于完整行为中的数值部分；自动施法开关键、每箭法力消耗与投射物美术替换
已在第三批（D4）落地：新增 `CAutocastArrowDamageListener` 并接入 `CUnit.addPreDamageListener(STACKING)`，
`CAbilityTypeColdArrowsLevelData` / `CAbilityTypeDefinitionColdArrows` / `CAbilityTypeColdArrows.setLevel` 把
DataA 伤害与 Cost 法力按等级传入能力。该批改了生产 Java，单独重编译 native binary 并冒烟。
第四批已完成指令 id 泛化：三个类的构造接收自动施法开关与带目标攻击的指令 id，
`AHfa`(flamingarrows 组) 与 `AEpa`(poisonarrows 组) 各用一组 id 登记；两者从 `orbDamageBonuses.json` 移除以避免
JSON 后加载覆盖 Java definition。因新增注册让 `registerCodes()` 到 205 有效行，抽出 `registerAutocastArrowCodes()`。
第五批已从 1.27a `Units\NeutralAbilityFunc.txt` 的 `[ANba]` 段确认 blackarrow 指令组并接线；`[ANbs]` 只有
`Order=blackarrow` 且 openwar3 归为 item tier 的「击杀召唤黑暗之奴」效果，因此从上批的伤害模板中移除、回归 todo，
待其专属机制处理（这是纠正不精确接线，todo 由 213 升至 214）。投射物美术替换的数据源已确认
（`[AHfa]` / `[ANba]` 的 `Missileart` / `Missilespeed` / `MissileHoming`），但
`CUnitAttackReplacementEffect` 仍是自动生成存根、`CUnitAttack` 也没有挂载入口，需改核心类，单列后续核心批次。

### D5 Data 列语义以 WorldEditStrings 为准，投射物替换分两步

从 1.27a `UI\WorldEditStrings.txt`（UTF-8）查到的本地化语义：`HFA1`/`NBA1`/`IDAM` = 伤害奖励，
`HCA1`/`POA1` = 额外伤害，`NBA2` = 召唤单位数量，`NBA3` = 召唤单位持续时间(秒)，`Nbau` = 召唤单位 UnitID；
而 `FLK1` = 中等伤害范围、`LIT1` = 图像延迟、`SAL1` = 营救费用、`WAR1` = 践踏几率(%)、
`SSK1` = 减少伤害几率(%)、`POI1` = 每秒伤害、`SPA1` = 蜘蛛容量、`EFK1` = 每个目标的伤害。
这直接证明「单位攻击附带」族不能沿用第一批的 `addBonusDamageDealt(DataA)` 模板批量接线，
必须逐个子族按语义选模板，是「不凭技能名猜 Data 列」的客观依据。

投射物美术替换的渲染与判定基建本来就在（`CUnitAttackMissile` 的四个取值方法在 `attackReplacement != null`
时委托、`War3MapViewerSimulationRenderController` 从 `unitAttack.getProjectileArt()` 取美术）。
第六批把 `CUnitAttackReplacementEffect` 从存根实现为值对象并给 `CUnitAttack` 加了挂载入口，
收敛了 10 条存量格式诊断；第七批补齐余下两步：资产字段通路与 `CUnit` 侧优先级挂载（见 D6）。

### D6 投射物字段通路与优先级挂载的接缝

`StandardObjectData.getStandardAbilities()` 把 `Units\*AbilityFunc.txt` 读成 `Profile` 表，与 `AbilityData.slk`
一起并入 `WarcraftData`；`WarcraftObject` 按表顺序解析字段，`CollapsedObjectData.apply` 的 `inheritFrom` 让自定义
alias 继承基 code 的 Profile 字段。因此 `CAbilityTypeDefinitionColdArrows` 可以像 abilitybuilder 的
`ABActionCreateLocationTargetedProjectile` 读 `AbilityFields.PROJECTILE_SPEED` 那样，直接从
`abilityEditorData` 读 `Missileart` / `Missilearc` / `Missilespeed` / `MissileHoming` 装配替换值对象。
1.27a 资产实测：`[AHca]` 有 `Missilearc=0.15`，`[AHfa]` / `[AEpa]` / `[ANba]` 有 `MissileHoming=1`，四个箭 code
都有 `Missileart` 与 `Missilespeed`；四个箭 code 均无投射物字段缺失，因此不做空字符串美术的额外兜底。

`CUnit` 侧的优先级映射放在新建的 `CUnitAttackReplacementState`，按枚举声明顺序裁决唯一生效效果，
不依赖 `CUnitAttackReplacementPriority.getPriority()` 这个可变数值，保证 20 Hz 锁步确定性；
`CUnit.addAttackReplacement` / `removeAttackReplacement` 在变更后把生效效果挂到 `getCurrentAttacks()` 的每个
`CUnitAttack`，`setUnitSpecificCurrentAttacks()` 在攻击集合变化后重新挂载。替换值对象的 `preDamageListeners`
留空，使 `CUnitAttack.runPreDamageListeners` 仍走单位自身的监听器链，不会与 `CAutocastArrowDamageListener`
（STACKING 优先级）重复结算伤害。

**已知边界（不冒充完整实现）**：`CAbilityAbilityBuilderGenericActive` 的 `ATTACKREPLACEMENT` 分支仍是注释，
因为 abilitybuilder 配置没有提供替换效果来源；`CUnitAttackReplacementEffect.chargeResources()` 仍未被攻击链读取，
每箭法力由 `CAutocastArrowDamageListener` 结算。这两处留到单位攻击附带子族按配置语义处理。

### D7 `ANbs` 击杀召唤的字段语义与近似边界

1.27a `AbilityData.slk` / `AbilityMetaData.slk` 的 `Nba1` / `NBA2` / `NBA3` / `Nbau` 对应
`DataA1`「伤害奖励」、`DataB1`「召唤单位数量」、`DataC1`「召唤单位持续时间(秒)」、`UnitID1`「召唤单位 UnitID」；
`openwar3` 的 `runOrbPart` / `orbDeathEffects` 也用同一组字段（`dataOf(lvl, 0/1/2)` 与 `lvl.summon`）。
因此本批用 `CAbilityPassiveSpellBase.populateData` 逐等级读取这四列与 `BuffID1` / `Dur1`，
不在 Java 里硬编码数值；`ANbs` 从第五批纠正后回归的 todo 中移除。

机制上采用「攻击前监听器加 DataA 伤害 + 攻击后监听器挂限时标记」，标记的 `CBuffTimed` 在 `onDeath` 里
用 `CSimulation.createUnitSimple` 与 `CBuffTimedLife` 召唤 `UnitID1` 共 `DataB1` 个、持续 `DataC1` 秒，
归属放箭者；命中即死的那一箭直接走同一条召唤路径。目标排除建筑、英雄、召唤物与魔法免疫单位。

**已知边界**：`openwar3` 的 `blackArrowTakes` 还排除「抗性皮肤」「6 级野怪」，本项目没有对应接口，
未复刻；召唤特效、尸体类型与目标类型 `targs1` 的完整校验也未复刻，中文 Javadoc 已写明近似边界。
`ANba`（英雄黑暗之箭）仍走 `CAbilityColdArrows` 的自动施法箭数值链，其击杀召唤标记尚未合并到同一标记模型。

### D8 单位攻击附带子族的语义表与逐子族接线

第九批用 1.27a `Units\AbilityMetaData.csv` 的 `useSpecific` / `data` / `displayName` 三列与
`UI\WorldEditStrings.txt`（UTF-8）的本地化名，交叉 `Units\AbilityData.csv` 的 `DataA1` / `Dur1` / `BuffID1`，
为 14 个剩余 orb code 建出字段语义表，按语义选模板而不是按技能名猜 Data 列：

| 子族 | code | 元数据行 / Data 列语义 | 本批接线 |
|---|---|---|---|
| 毒攻击附带 | `Apoi` `Apo2` `Aven` `Aspo` | `Poi1`/`Spo1` = 每秒伤害(A)，`Poi2`/`Spo2`/`Poi3`/`Spo3` = 攻速/移速因素(B/C)，`Dur1`/`HeroDur1` = 持续，`BuffID1` = 毒 buff | `PASSIVE` + `createAttackPostDamageListener` + `createTimedTickingBuff`，`periodicExecute` 每 1 秒由 `getAbilityDataAsFloat A` 结算 `SLOW_POISON` 伤害，时长取 `getAbilityDuration`（英雄走 HeroDur1），buff id 取 `getFirstBuffId` |
| 伤害奖励法球 | `AIpb` `AIsb` `Afak` | `Idam` / `fak1` = 伤害奖励(A) | `PASSIVE` + `addBonusDamageDealt(getAbilityDataAsFloat A)`，`STACKING` 优先级 |
| 燃灰数值 | `ANia` `ANic` | `Nic1` = 奖励攻击伤害乘数(A) | 同上接数值部分；`Nic2`..`Nic6` 的堆叠层数、死亡爆炸与范围留边界 |
| 冰霜攻击 | `Afra` `Afrb` | 无 Data 列，只有 `BuffID1=Bfro` 与 `Dur1`/`HeroDur1` | 攻击后按 `getAbilityDuration` 挂 `createTimedBuff`；减速幅度来自 `MiscGame.txt` 的 gameplay constant 而非技能字段，未复刻 |

`openwar3` 的 `runOrbPart` / `applyPoison` 印证了毒族的 A 列语义与「两组家族 B/C 顺序相反」；
`AIcb`(减甲 `Iarp`=B)、`Afbk`(魔法消耗 `fbk1`=A、伤害率 `fbk2`=B)、`AIlp`(Purge `Prg*`)、
以及 `AIsb` 的 `Iob2..4` 几率 / `UnitID1` 效果技能与 `Afak` 的 `fak2..5` 溅射环，
都需要目标类型判据或新基建，本批不冒充完整行为，按语义表留后续批次。

**已知边界**：毒 dot 未复刻「非致命」、不可驱散与 `stackFlags` 的按攻击者叠加；
冰霜只挂 buff 不减速；燃灰只接 DataA 数值；orb 优先级阶梯仍由 `CUnitAttackReplacementState`
的 `AUTOCAST` 挂载路径承接，配置里的监听器是 STACKING 附加数值链，不与自动施法箭重复结算。

### D9 43 个被动与剩余 orb 的语义分组

第十批沿用 D8 的语义表口径，把 openwar3 `target: passive` 中剩余的 43 个 todo code 与
D8 未接的 `AIcb` / `Afbk` / `AIlp` 按 `AbilityMetaData.csv` 的语义列分组，
新建 `dataDrivenPassives.json`（13 个条目、43 个去重 id）：

- 属性回复：`Arel`（`Ihpr` 每秒生命值回复 A）用 `PASSIVE_STATS` 的 `HPGEN` 模板。
- 攻击附带 dot：`Acor`（`Cor1` 每秒伤害）、`Aliq`（`liq1` 额外每秒伤害）用
  `createAttackPostDamageListener` + `createTimedTickingBuff` + `periodicExecute`，时长取 `getAbilityDuration`。
- 攻击附带数值部分：`Awar`(`War2` 施加伤害 B)、`ANca`(`nca1` 分布式伤害因素 A)、
  `Aroc`(`Efk1` 每个目标的伤害 A)、`Aflk`/`Afsh`(`flk3` 全体伤害数量 C)、
  `Adda`(`Dda2` 全体伤害数量 B)、`Abof`(`Hfs1` 施加全体伤害 A)、
  `ANde`(`Nde2` 攻击乘数(建筑物) B)、`Afbk`(`fbk2` 伤害值-单位(%) B)
  接 `addBonusDamageDealt` 的 STACKING 链；几率列（`War1`）、范围列（`War3`/`War4`）、
  最大目标数（`Efk3`）、溅射环（`flk1..5`）与英雄/召唤物判据留边界，不冒充完整 AoE 行为。
- 剩余 orb：`AIcb` 用 `Iarp`（装甲惩罚 B）接 `addDefenseBonus` 负值；
  `AIlp` 用 `Prg3`（召唤单位伤害 C）接 `damageTarget` 数值部分；两者的限时移除与召唤物判据留边界。
- 占位注册：其余 29 个 code 的语义属于召唤 / 变形 / 物品 / 建筑 / AI 类
  （`Asod`/`Aspd`/`Assp` 死亡召唤、`Aphx` 变形、`Apts` 守卫、`Aexh` 尸体、`Awan` 游荡等），
  仅提供无动作的 `PASSIVE` 定义让 `createAbility()` 不再回退 `CAbilityGenericDoNothing`，
  不声称其行为已实现，留给 D5 的下一族。
- `ANpi` / `Apig` / `Atdg` 与 `Aapl` 同属敌对 dot 光环，需 `AURA` 模板的 `Area` 范围修复，留第十一批。

`DataDrivenPassivesConfigurationTest` 断言 13 个条目、43 个不重复 id、模板类型与字段来源；
占位条目显式断言 `onAddAbility` 为空，避免把注册误读成行为实现。

### D10 `Aapl` 敌对 dot 光环与 `AURA` 模板基建修复

1.27a 语义表给出 `Aapl`（疾病云雾）：`Apl1`(A) 光环持续时间 120、`Apl2`(B) 每秒伤害 1、
`Apl3`(C) 灾祸守卫持续时间、`Aplu` 灾祸守卫单位类型(uplg)，`Area1=176`、
`targs1=ground,enemy,organic,neutral`（敌对）、`BuffID1=Bapl`。
`openwar3` 的 `AURA_BUFFS` 注释也明确它是唯一敌对光环，疾病 buff 持续 A 秒，
所以目标走出云后仍掉血、且不可驱散。

本项目 `CAbilityAbilityBuilderAuraTemplate` 是唯一带 `addToAuraActions` 的模板，但存在两处基建缺口：
范围取 `getCastRange()`（Aapl 的 `Rng1` 为空、`Area1` 才是光环范围），且进入/离开光环时
无条件 `unit.add(game, buff)` / `remove`，而该 `buff` 字段从未初始化。第十一批把范围改为 `getArea()`、
为 null buff 加守卫，并顺带收敛该文件的 4 条存量格式诊断（未使用 import、常量命名、两处行尾空白）。
这不改变既有 `AURA_STATS` 模板与 16 项门禁，也没有其他在库配置使用 `AURA` 模板。

新建 `hostileDotAuras.json`，三个条目用 `AURA` 模板的 `addToAuraActions`：
`Aapl` 挂 `createTimedTickingBuff`（时长 `Apl1` A、每 1 秒由 `periodicExecute` 结算 `Apl2` B 魔法伤害）；
`ANpi` / `Apig`（永久献祭，`Eim1` A = 每个间隔时间的伤害、`Dur1`=1 秒）共用同一 tick 形状，
时长取 `getAbilityDuration`；`Atdg` 的持续期不由 `Dur1` 提供，仅做 `AURA` 占位注册。
不写 `removeFromAuraActions`，使 dot 随目标走出云继续，符合疾病语义。

**已知边界**：dot 伤害归属记为受影响单位自身（`getBuffCastingUnit` 在 `addToAuraActions` 的
上下文里是被光环命中的单位），不是光环拥有者；不可驱散、灾祸守卫召唤、`Atdg` 的
中等/小范围分级（Tdg2..5）与 `ANpi` 的每秒魔法消耗（Eim2）/魔法缓冲（Eim3）未复刻。
冒烟只验证启动与地图加载，不声称对战中的光环数值已与原版对齐。

## Risks / Trade-offs

- [JSON 配置语法错误在运行时才暴露] → 用 `AbilityBuilderParserUtil` 的解析器契约单测覆盖新增文件，并在 native 冒烟里观察启动日志。
- [字段语义误读导致数值错误] → 只接 `Idam` 已确认的 DataA 语义，其余子族逐批核对 AbilityMetaData。
- [native 重编译耗时] → 仅在 Java 源码变化时重编译；纯 JSON 配置变化沿用现有 binary 并在验收记录里说明。

## Migration Plan

无数据或配置迁移。顺序：本族第一批（物品法球）→ 箭类 → 单位攻击附带 → 被动 → `Aapl` dot 光环 →
归档本 change 并同步知识库文档，之后进入 D5 的下一族。

## Architecture Principles Compliance

- **SRP**：配置、解析契约单测、文档各自独立，触及。
- **OCP**：以新增 `abilityBehaviors` 配置扩展注册，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：配置只经既有 abilitybuilder 链路生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。
