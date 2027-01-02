---
title: 单位技能的注册链路与覆盖现状
last_updated: 2026-12-31
---

# 单位技能的注册链路与覆盖现状

本文解释「一个技能代号为什么能用 / 不能用」：引擎在 `CAbilityData` 里维护一张以四字符 `code` 为键的能力类型定义表，技能能否被学习或施放取决于这张表，而不是等级、技能点或图标。同时记录 2026-12 这批按 1.27a 资产清单分批补齐注册后的覆盖口径与近似边界。

## 一、三条注册路径

`CAbilityData.getAbilityType(alias)` 先从对象数据取 `readSLKTag("code")`，再用得到的 `code` 查 `codeToAbilityTypeDefinition`。因此「技能表」的口径是 **code 而不是 alias**：同一 code 的多个别名（技能等级、地图自定义变体）共用一条定义。定义表由三条路径装配：

| 路径 | 入口 | 当前规模 | 状态 |
|---|---|---|---|
| Java 硬编码 | `CAbilityData.registerCodes()` | 109 个 code | 生效，每条用 `new CAbilityTypeDefinitionSpellBase(new CAbilityDataFactoryXxx())` 或专用 definition |
| ability builder JSON | `core/assets/abilityBehaviors/*.json`，由 `loadAbilityBuilderFiles()` 读 `new File("abilityBehaviors")` | 94 个去重 id | 运行时生效：`desktop/build.gradle` 把 run 任务工作目录设为 `core/assets` |
| JASS 能力脚本 | `resources/Scripts/Abilities/**/*.j` 的 `RegisterAbilityStructType` | 11 个 code | **未生效**：`WarsmashConstants.JASS_FILE_LIST` 默认只有 `common.j` / `Blizzard.j` / `war3map.j`，`abilitiesDefaults.j` 的 `abilities_main` 线程不加载，`CommonEnvironment.main()` 走 `reportMissingThread` 跳过 |

桌面运行时工作目录是 `core/assets`，所以 JSON 路径的优先级与硬编码几乎不重叠（交集仅 1 个）；JASS 脚本链若启用，其 `registerJassType` 会把同名 code id 覆盖成 `CAbilityTypeJassDefinition`，替换刚接回的 Java 实现，且该路径从未做运行时验证，所以本轮明确不启用它。

## 二、未注册时表现不同

- **英雄学习技能**：`CAbilityHero.innerCheckCanUse` 把 `abilityType == null` 当作 `useOk()` 放行，按钮可点；点击后 `learnSkill` 落到 else 分支报 `NOTEXTERN: Ability is not yet programmed, unable to learn!`，经 `MeleeUI` 显示为黄色世界帧文字。`NOTEXTERN` 前缀表示本地化字符串表没有这个 key，直接把引擎自造的英文调试串显示出来。
- **兵种 / 建筑 / 物品技能**：`CAbilityData.createAbility()` 回退为 `CAbilityGenericDoNothing`，`innerCheckCanUse` 返回 `notAnActiveAbility()`、所有 `checkCanTarget` 返回 `orderIdNotAccepted()`；命令卡上的技能是空壳，不弹学习警告。订单路径另有 `NOTEXTERN: No such ability`。

所以「1 级大法师学不了水元素」这类现象不是技能点不足，而是 `AHwe` 在三条路径上都没命中注册。

## 三、不是「去 lambda」改坏的

本仓库 fork 前的原始项目（git HEAD `f9e0aeed`，2025-12-08）里，`AHwe` 以及 `AHhb AHds AHre AHbz AHab AHmt AHtb AHtc AHav` 共 9 行的注册**本来就是注释**，且 `JASS_FILE_LIST` 同样是默认三个脚本、`abilityBehaviors` 同样是 15 个 JSON。也就是说上游跑同一场景会弹出一模一样的 `NOTEXTERN` 警告。

本仓库把原项目 `CAbilityTypeDefinitionSpellBase` 内的嵌套 `public static interface AbilityConstructor` 拆成同包顶层 `AbilityConstructor.java`，把 `(handleId, alias) -> new CAbilityX(...)` 改为具名 `CAbilityDataFactoryXxx implements AbilityConstructor`，是为满足 H2「禁 lambda 与方法引用」的热更形状规范。逐条比对结论：原项目生效注册 72 个 code 在本仓库**0 丢失、0 目标类错配**，72 个目标类全部一致；`CAbilityHero` 的 `learnSkill` / `innerCheckCanUse` / `checkBeforeQueue` 忽略空白后无差异。因此这批注册补齐是在修上游遗留缺口，不是补自身改造的回归。

另一条 fork 线 W3AndroidEngine（v0.6.163）保留 lambda 与嵌套接口，硬编码注册 199 个、酒馆英雄与物品/单位技能的专用 Java 实现明显更多；它是本轮选点的主要参考，但源码不能照搬，必须按 H1/H2 与一文件一主体改写。

## 四、本轮补齐的范围

资产侧的客观输入来自 1.27a 正版 MPQ：在 Debian 13 VM 上用仓库自带的 `core/src/mpq/` 读取器提取 `Units\AbilityData.slk` / `Units\UnitAbilities.slk`，合并得到 801 个 alias / 420 个不同 code，`heroAbilList` 涉及 102 个 code。仓库内不写入任何 SLK 或临时脚本。

按「有 Java 实现或可复用工厂」的判据分批接线，每批都建 OpenSpec change 四件套、扩展 `CAbilityDataHeroSkillRegistrationTest`、并在 VM 上全量编译与跑整链：

1. 恢复 `AHwe` 与被注释的 8 个人族英雄技能注册；`AHab` / `Acoi` 已由 JSON 覆盖，不重复登记。
2. 按 SLK 的 `UnitID1` / `DataA1` 字段布局与 `OrderIds` 常量，接线 4 个召唤系英雄技能（`AEsv` / `ANlm` / `ANvc` / `AOwd`），以及 3 个无目标 AoE 技能。
3. 以 W3AndroidEngine 的 21 个已实现英雄技能为目标，分 A / B / C 三级移植：A 级 4 个基础设施齐备的、B 级 13 个需共享基础设施或剥离存档的、C 级 4 个需核心 API 评审的。

C 级的核心批次只给 `CSimulation` 加 `CHarmfulAreas` 字段与 `getHarmfulAreas()` 访问器、补 `CStrikeRhythm` 纯计算节拍工具，不改仿真主循环；`CCreepCastAbility` 的 1289 行野怪施法系统、`CUnit` 复活/无敌系列 API 与电脑玩家「走出有害区域」AI 经评审判定超出边界，改为近似绕开并在各能力类中文 Javadoc 逐条留痕。全部新增类都有类级中文 Javadoc，符合 `docs/development/java-code-format.md` 的「必要注释」要求。

## 五、可审计地基与状态机

参考 openwar3 的 `docs/abilities-audit.md` 后，本项目把已有 `code` 分派骨架升级为可审计地基：`tools/warsmash.py audit-abilities`
是只读子命令，解析硬编码 `codeToAbilityTypeDefinition`、`abilityBehaviors` JSON id、JASS 脚本注册，并可用 `--asset-codes`
传入「alias / code」资产清单，输出 `done / alias / partial / todo` 四类状态与缺口 code 列表。判定口径：命中硬编码定义为
`done`，仅命中 JSON 定义为 `alias`，只在未启用的 JASS 脚本链里为 `partial`，资产引用但三路径皆无为 `todo`。它不写仓库文件、
不新增 `check_*.py`（16 项检查数与 8 维度属冻结口径），由验收链显式调用而不是自动发现。`CAbilityData` 另提供
`getRegisteredCodeDefinitions()` 只读视图供审计与回归单测取用，不改变 `getAbilityType()` 语义。

以 1.27a `AbilityData.slk` 的 800 行 / 420 个不同 code 为输入时，当前清单为：硬编码 109、JSON 94、JASS 11，
三路径并集 202，资产清单中尚有 221 个 code 未接线。这份清单是后续按机制族分批替换近似接线与补完技能的客观输入。

按 D5 的族顺序，首个「被动 / 光环 / orb」族已建 change 并落地第一批：该族基建（ `auras.json` 的 `AURA_STATS` 模板、
`generalPassives.json` 的 `PASSIVE` 攻击监听模板、`NonStackingStatBuff`、`CAbilityColdArrows`）本来就在，
66 个 todo 中光环仅剩 1、orb 22、被动 43。第一批依据 1.27a `AbilityMetaData.slk` 的 `Idam` 行（DataA = 攻击附带伤害量）
新增 `orbDamageBonuses.json`，为 `AIfb` / `AIlb` / `AIob` / `AIzb` 四个物品法球接上由 SLK 数值驱动的 `PASSIVE` 行为，
todo 由 221 降至 217。字段语义未确认的 code 不凭技能名猜测，留本族后续批次。第二批又按 `Hca1`/`Hfa1`/`Nba1`/`Poa1` 的 `data=1` 语义把 `AHfa` / `AEpa` / `ANba` / `ANbs` 接入同一模板（todo 217 → 213）；自动施法开关、法力消耗与投射物替换需改 `CAbilityColdArrows` 生产 Java，单列后续批次。第三批（D4）已把自动施法箭的仿真接线补上：`CAutocastArrowDamageListener` 经 `CUnit.addPreDamageListener` 在开关打开且法力足够时附加 DataA 伤害并扣 Cost 法力，等级数值由 `CAbilityTypeColdArrows.setLevel` 传入；order id 泛化已在第四批完成（同一套行为按 flamingarrows / poisonarrows 指令组服务 `AHfa` / `AEpa`）；blackarrow 指令组已由 1.27a `AbilityFunc.txt` 佐证并接线 `ANba`；`ANbs` 经核对属于击杀召唤效果而非伤害箭，已从不精确接线中移除、回归待办；投射物替换的 `CUnitAttackReplacementEffect` 值对象与 `CUnitAttack` 挂载入口已补齐，但 `Missileart` 等字段只在 `AbilityFunc.txt` 且 `CUnit` 侧优先级挂载仍缺，故资产通路单列核心批次；同时用 `WorldEditStrings.txt` 确认了各 Data 列的本地化语义，避免凭技能名猜字段。第七批补上核心接缝：`AbilityFields` 增 `Missileart` / `Missilearc`，`CAbilityTypeDefinitionColdArrows` 由合并后的能力编辑器对象（ `Units\*AbilityFunc.txt` 的 `Profile` 表）装配投射物替换值对象，`CUnitAttackReplacementState` 按枚举声明顺序裁决唯一生效效果，`CUnit` 增加 `addAttackReplacement` / `removeAttackReplacement` 并在攻击集合变化后重挂载；`CAbilityColdArrows` 只在自动施法开关打开时按 `AUTOCAST` 优先级挂载，替换值对象的监听器留空以免与 `CAutocastArrowDamageListener` 重复结算。`CAbilityAbilityBuilderGenericActive` 的 `ATTACKREPLACEMENT` 分支仍缺配置来源、`chargeResources()` 仍未被攻击链读取，留单位攻击附带子族处理。第八批把第五批纠正后回归待办的 `ANbs` 接成击杀召唤：`CAbilityBlackArrowSummon` 从 `DataA1` / `DataB1` / `DataC1` / `UnitID1` / `BuffID1` / `Dur1` 读数值，`CBlackArrowAttackListener` 负责攻击前附加伤害与攻击后标记，`CBuffBlackArrowMark` 在目标死亡时按数量、持续时间与 `UnitID1` 召唤黑暗之奴并归属放箭者；「抗性皮肤」「6 级野怪」等免疫判据与 `ANba` 的标记合并仍属近似边界。

第九批按 1.27a `Units\AbilityMetaData.csv` 的 `useSpecific` / `data` / `displayName` 交叉
`UI\WorldEditStrings.txt` 与 `Units\AbilityData.csv` 建出字段语义表（design D8），把「单位攻击附带」子族
逐子族接线：新建 `unitAttackModifiers.json`，为 `Apoi` / `Apo2` / `Aven` / `Aspo` 用
`createAttackPostDamageListener` + `createTimedTickingBuff` + `periodicExecute` 接上由 `Poi1` / `Spo1`（DataA
每秒伤害）与 `Dur1` / `HeroDur1` 驱动的毒 dot；为 `AIpb` / `AIsb` / `Afak`（`Idam` / `fak1` 伤害奖励）与
`ANia` / `ANic`（`Nic1` 奖励攻击伤害乘数）接上 `addBonusDamageDealt(getAbilityDataAsFloat A)`；
为 `Afra` / `Afrb`（`BuffID1=Bfro`）按 `getAbilityDuration` 挂限时冰霜 buff。毒的「非致命」/不可驱散/按攻击者叠加、
冰霜的 gameplay constant 减速幅度、燃灰的堆叠与死亡爆炸、`AIcb` 减甲 / `Afbk` 燃烧魔法 / `AIlp` Purge 所需的目标判据
仍属近似边界，不冒充完整行为。

第十批按同一字段语义表把 openwar3 `target: passive` 中剩余的 43 个 code 与 `AIcb` / `Afbk` / `AIlp`
分组接进 `dataDrivenPassives.json`：`Arel` 用 `PASSIVE_STATS` 的 `HPGEN`，`Acor` / `Aliq` 用每秒伤害驱动
的 ticking buff，八组攻击附带数值由 `War2` / `nca1` / `Efk1` / `flk3` / `Dda2` / `Hfs1` / `Nde2` / `fbk2`
列取值，`AIcb` 的 `Iarp` 装甲惩罚与 `AIlp` 的 `Prg3` 召唤单位伤害接数值部分；
其余 29 个属于召唤 / 变形 / 物品 / 建筑 / AI 机制的 code 只做无动作 `PASSIVE` 占位注册，
留 D5 下一族，不冒充行为实现。几率列、范围列、英雄/召唤物判据与限时移除均属近似边界。

第十一批收尾 `Aapl` 敌对 dot 光环：按 `Apl1`（光环持续时间）/ `Apl2`（每秒伤害）语义，
修 `CAbilityAbilityBuilderAuraTemplate` 的范围来源为 `Area1` 并加 null buff 守卫，
用 `AURA` 模板的 `addToAuraActions` 挂 `createTimedTickingBuff` + `periodicExecute`，
`ANpi` / `Apig` 按 `Eim1` 共用同一形状，`Atdg` 占位注册。
疾病随目标走出云继续，但伤害归属、不可驱散与灾祸守卫召唤仍属近似边界。
至此本族 66 个 todo code 全部有定义，audit 的 todo 由 221 降至 149（其余属其他机制族）。

本族 change `2026-12-25-port-passive-aura-orb-family` 已归档，主规格 `passive-aura-orb-family`
  固化了语义表驱动的字段口径、分批审计与敌对 dot 光环契约；后续按 D5 族顺序进入召唤/变形/物品族。

按 D5 族顺序进入「召唤 / 变形 / 物品」族：149 个 todo 中该族 55 个（召唤 18 / 变形 4 / 物品 39，含重叠），
基建 `RaiseDead.json` 的 `createUnit` / `createTimedLifeBuff` 模板、`Transformations.json` 的变形模板与
`itemSimple.json` 本来就在。第一批按 `AbilityMetaData.csv` 的 `hwdu` / `Stau` / `Ntou` / `Osf1` / `Osf2`
语义表新建 `summonedWards.json`，为 `Aeye` / `Ahwd` / `Asta` / `ANto` / `AIsh` 接上由 `getAbilityUnitId`、
`getAbilityDataAsInteger` 与 `getAbilityDuration` 驱动的 `NORMAL_POINTTARGET` 召唤配置，todo 由 149 降至 144；
陷阱激活/眩晕、龙卷风建筑伤害光环、守卫视野与治疗光环仍属近似边界。

第二批按 `Emeu`（交替形态单位）/ `Eme1`（普通形态单位）/ `Eme2`（变形旗帜）/ `Ply1`～`Ply5`
（野生生物等级与地面/空中/两栖/水中变形单位）语义新建 `morphAbilities.json`：
`ANcr` / `ANrg` 用 `NORMAL_NOTARGET` + `transformUnitInstant` 接上由 `UnitID1` / `DataA` / `DataB`
位标志 / `Dur1` / `HeroDur1` 驱动的切换形态；`Aply` 用 `NORMAL_UNITTARGET` 接 `Ply2` 的 `nshe` 地面形态；
`AOhx` 的 `Ply*` 列都是逗号分隔候选列表，现有解析器无可用的字符串拆分回调，
`getAbilityDataAsID` 对非 4 字符串会抛异常，故只按 `BOhx` 与 `Dur1`/`HeroDur1` 挂限时 buff 占位，
不冒充随机小动物形态。todo 由 144 降至 140；变形奖励列、特效与高度插值仍属近似边界。

第三批按 `Ihpg` / `Ihps` / `Imps` / `Impg` / `Ilum` / `Ispi` / `Idef` / `ipv1` / `ipv2` / `ipmu` /
`imou` / `imo1` 等语义行新建 `itemAbilityActives.json`：恢复类用 `heal` / `addMp` + 范围迭代，
`AIlu` 用 `giveResourcesToPlayer`，数值类用 `PASSIVE_STATS`，`AIpm` / `AImo` 用 `createUnit` +
`createTimedLifeBuff` / `for`；另有 24 个语义或形状未确认的 `AI*` code 沿用第十批口径做**无动作
`PASSIVE` 占位注册**，不读 Data 列、不冒充行为。`AIan` / `AIrs` 属复活/尸体形状，留引导/复活批次。
todo 由 140 降至 104；限时消耗品被接成常驻数值 buff、引诱延迟/间隔与 AoE 边界仍属近似边界。

第四批按 `Cad1` / `Hre1` / `Hre2` / `Ndou` / `Ndo2` / `Ndo3` / `Uin2` / `Uin4` / `ipmu` /
`Npa5` / `Npa6` / `Nsl1` / `Hwe1` / `Hwe2` / `Btl1` / `Gydu` / `Gyd1` 语义新建
`complexSummons.json`：`AIan` / `AIrs` / `ACad` 用尸体范围守卫 + `for` + `resurrect` 接复活，
`Aps2` 用 `beginChanneling` / `finishChanneling` 接引导，其余 8 个用 `createTimedLifeBuff` +
`for` + `createUnit(getAbilityUnitId)` 接由 `UnitID1` / Data 列 / `Dur1` / `Cast1` 驱动的复杂召唤。
todo 由 104 降至 92，本族 55 个 code 至此全部有定义；重复命中最近尸体、占据单位与各类
伤害/碰撞/装载细节仍属近似边界。

本族 change `2026-12-26-port-summon-transform-item-family` 已归档，主规格
`summon-transform-item-family` 固化了「按确认的 `UnitID` / `data` 字段接线」「每批 audit todo 下降」
「沿用 VM 全量同步 + 真红真绿 + 整链 + native 冒烟」「未确认语义不凭技能名猜测」四条契约；
族内 todo 由 149 降至 92（其余属其他机制族）。后续按 D5 族顺序进入「引导 / 波次 / 区域」族。

按 D5 族顺序进入「引导 / 波次 / 区域」族：92 个 todo 中该族 33 个（区域 26 个 `Area1` 非空、
引导/波次 11 个 handler 关键词、3 个 `Cast1>0`，含重叠），基建 `createTimedTickingBuff` +
`periodicExecute`、范围迭代与 `beginChanneling` / `finishChanneling` 本来就在。
第一批按 `Ucs1` / `Ctc1` / `Dtn2` / `dvm5` / `Oeq2` / `Lsh1` / `Esf1` / `Esf2` 语义新建
`areaWaveAbilities.json`，为 `ACbf` / `ACtc` / `Adtn` / `Advm` 接由 `getAbilityArea` +
`getAbilityDataAsFloat` 驱动的范围伤害，为 `AOeq` / `Alsh` / `ANmo` 接由 `getAbilityDuration` +
`periodicExecute` 驱动的周期波次（目标点经 `storeValueLocally` 传入 tick）；todo 由 92 降至 85。
`AOhw` 的治疗波跳跃链、波次美术与行进命中判定仍属近似边界，留第二批。

第二批按 `Pos1` / `Rej1` / `Rej2` / `mfl1` / `Nrc1` / `Nrc2` / `Nsi1`～`Nsi4` / `Ams1`～`Ams4` /
`Uhf1` / `Uhf2` 语义新建 `channelAbilities.json`：`Apos` / `Arpb` 用 `getAbilityCastTime` 驱动引导时长，
其余 7 个用 `getAbilityDuration`，全部挂 `beginChanneling` / `finishChanneling`；
`Arpb` 另接由 `getAbilityArea` + `heal(A)` / `addMp(B)` 驱动的范围恢复，`Amfl` 接
`createTimedTickingBuff` + `periodicExecute`。todo 由 85 降至 76；占据单位、护盾吸收与
每点魔法值伤害的精确结算仍属近似边界。

第三批按 `Ocl1` / `Ocl2` / `Ocl3` / `Dev2` / `Dev3` 语义新建 `remainingAreaAbilities.json`：
`AOhw` 用 `getAbilityArea` + `heal(getAbilityDataAsFloat A)` 接范围恢复，`Advc` 用
`createTimedTickingBuff` + `periodicExecute` + `damageTarget(B)` 接周期范围伤害；
另有 15 个虽有语义行但缺可用 abilitybuilder 形状的 code 沿用既有口径做**无动作 `PASSIVE` 占位注册**，
不读 Data 列、不冒充行为实现（逐条边界见 design D8）。todo 由 76 降至 59，
本族 33 个 code 至此全部有定义；跳跃链、灵魂链分摊与传送/荒芜之地等机制留后续族。

本族 change `2026-12-26-port-channel-wave-area-family` 已归档，主规格
`channel-wave-area-family` 固化了「区域与波次读确认的范围/伤害字段」「引导用既有 channel 动作且时长
不写死」「每批 audit todo 下降」「沿用 VM 全量同步 + 真红真绿 + 整链 + native 冒烟」「未确认语义
不凭技能名猜测」五条契约；族内 todo 由 92 降至 59。后续按 D5 族顺序进入「建筑/单位能力」族。

按 D5 族顺序进入「建筑 / 单位能力」族：59 个 todo 中该族 56 个（29 个无 `useSpecific` 语义行的
建筑/单位通用能力、27 个有确认语义行的单位状态法术），另 3 个英雄技能留「英雄技能补完」族。
第一批按第十批与物品族既有口径新建 `buildingUnitPlaceholders.json`，为 29 个 id 做**无动作
`PASSIVE` 占位注册**，单测显式断言无 action 列表；todo 由 59 降至 30。建造、售卖、训练、运输、
单位无敌/蝗虫与燃烧美术均不复刻、不读 Data 列，留「精度对齐收尾」族。

第二批按 `Hea1` / `Ctb1` / `Blo1` / `Blo2` / `ast1` / `ast2` / `Chd1`～`Chd3` / `Prg1` / `Prg3` /
`Ens1`～`Ens3` 语义新建 `unitStateAbilities.json`：`Anhe` / `ACtb` 接 `heal` / `damageTarget`，
`Ablo` / `Afzy` / `Aast` 接 `PASSIVE_STATS`，`Achd` / `Aprg` 接 `createTimedTickingBuff` +
`periodicExecute`，`Aens` / `Aweb` 接限时 buff；另有 18 个虽有语义行但缺可用形状的 code 做
无动作 `PASSIVE` 占位注册（逐条边界见 design D6）。todo 由 30 降至 3，本族 56 个 code 全部有定义，
审计剩余仅 `AUfa` / `AUfu` / `ANso` 三个英雄技能，属 D5 的「英雄技能补完」族。

本族 change `2026-12-26-port-building-unit-abilities-family` 已归档，主规格
`building-unit-abilities-family` 固化了「有确认语义行的 code 读确认字段」「未确认形状做无动作
`PASSIVE` 占位且不冒充行为」「每批 audit todo 下降」「沿用 VM 全量同步 + 真红真绿 + 整链 +
native 冒烟」「未确认语义不凭技能名猜测」五条契约；族内 todo 由 59 降至 3。
后续按 D5 族顺序进入「英雄技能补完」族。

按 D5 族顺序进入「英雄技能补完」族：最后 3 个 todo 全是 `hero=1` 的英雄技能。按 `Ufa1` 装甲持续时间 /
`Ufa2` 装甲奖励 / `Nso1`～`Nso5` 攻击数量与减益语义新建 `heroAbilityCompletion.json`：
`AUfa` / `AUfu` 用 `createTimedBuff(getAbilityDataAsFloat A)` + `addDefenseBonus(B)` / `removeDefenseBonus(B)`
接 Frost Armor，`ANso` 用 `createTimedBuff(getAbilityDuration)` 接 Soul Burn 限时状态
（`Nso1`～`Nso5` 的精确结算留「精度对齐收尾」族）。todo 由 3 降至 0，
以 1.27a 资产清单为输入的 420 个 code 至此全部有定义；自动施法开关、攻速/移速削减与
各族已登记的近似边界仍待精度对齐。

本族 change `2026-12-26-port-hero-ability-completion-family` 已归档，主规格
`hero-ability-completion-family` 固化了「英雄技能读确认字段」「该批清零 audit todo」「沿用 VM 全量同步 +
真红真绿 + 整链 + native 冒烟」「未确认语义不凭技能名猜测」四条契约。按 D5 族顺序，
六个机制族（被动/光环/orb → 召唤/变形/物品 → 引导/波次/区域 → 建筑/单位能力 → 英雄技能补完）
至此全部完成，audit 的 todo 由 221 降至 0；最后一族「精度对齐收尾」处理各批已登记的近似边界。

按 D5 族顺序进入「精度对齐收尾」族：todo 虽为 0，但前六族为遵守「不凭技能名猜 Data 列」
留下 115 个无动作 `PASSIVE` 占位注册，其中 58 个有 `useSpecific` 语义行。第一批按只读台账口径
从 4 个已归档族配置的占位条目原子移除 `Apts` / `Aphx` / `Aexh` / `AIwb` / `ANsa` / `Absk`，
新建 `precisionAlignedAbilities.json` 接由 `hwdu` / `Emeu` / `Eme1` / `Eme2` / `exhu` / `exh1` /
`Ens1` / `Nsa5` / `bsk1` / `bsk2` 语义驱动的 `createTimedLifeBuff` + `createUnit`、
`transformUnitInstant`、`for` + `createUnit`、限时 buff 与 `PASSIVE_STATS` 配置，
并同步更新 4 个解析契约单测的占位数量断言。占位数由 115 降至 109，
`audit-abilities` 复核 `behavior_ids=305`、`todo=0`，无重复注册；
其余 109 个占位（含 52 个有语义行但形状未确认者）与各族近似边界留后续精度批次。

第二批按 `Idet` / `Fla1`～`Fla3` / `Ndt1`～`Ndt3` / `Idid` / `Adm2` / `Dda2` / `Dda3`
语义把 `AIta` / `Afla` / `Andt` 接 `createLocationVisionModifier`（半径取 `getAbilityArea`、
时长取 `getAbilityDuration`），把 `AIdi` / `Adch` / `Adis` 与 `Auco` 接范围迭代 + `damageTarget`；
七个 id 从 3 个已归档族配置的占位条目原子移除，并同步更新 3 个单测断言。
占位数由 109 降至 102（有语义行 52 → 45），`behavior_ids=305`、`todo=0` 不变，无重复注册。
侦察类型枚举、驱散判据与召唤物伤害上限仍属近似边界，留后续精度批次。

第三批按 `Cri1` / `Nmr1` / `Adm2` / `Esn1` / `cyc1` 语义把 `Acri` 接
`createNonStackingStatBuff(negativeFloat(A))`、`ANmr` 接 `createTimedTickingBuff` +
`subtractMp(A)`、`Aadm` 接 `damageTarget(B)`、`Aesn` 接 `createLocationVisionModifier`、
`Acyc` 接限时 buff；五个 id 从 `unitStateAbilities.json` 的占位条目原子移除。
占位数由 102 降至 97（有语义行 45 → 40），`behavior_ids=305`、`todo=0` 不变，无重复注册。

第四批按 `targs1` 粗分目标形状，把 `buildingUnitPlaceholders.json` 与
`dataDrivenPassives.json` 占位条目中的 55 个 id 全部对齐为**限时状态骨架**
（`createTimedBuff(getAbilityDuration)` + `addBuff`，无硬编码数值），新建
`precisionAlignedBatch4.json` 承载，并同步更新两个原占位文件的单测断言。
占位数由 97 降至 42，`behavior_ids=305`、`todo=0` 不变；
建造/售卖/运输/被动数值等机制仍未复刻，design D7 明确记录骨架边界，不冒充行为实现。

第五批按同一口径把最后 42 个占位（`itemAbilityActives.json` / `unitStateAbilities.json` /
`remainingAreaAbilities.json`）对齐为限时状态骨架，新建 `precisionAlignedBatch5.json`。
至此 `abilityBehaviors` 中无动作 `PASSIVE` 占位 id 由 115 降至 0，
`audit-abilities` 复核 `behavior_ids=305`、`todo=0` 不变，115 个 code 全部有行为配置且无重复注册。
骨架仅复刻按 `Dur1` 挂限时 buff，各机制精度边界逐条记在已归档各族 design 与本族 design，
不声称行为已与原版对齐。

本族 change `2026-12-26-precision-alignment-family` 已归档，主规格
`precision-alignment-family` 固化了「原子移除占位 id 且不重复注册」「对齐配置读确认字段」
「每批 audit todo 保持 0 且占位数下降」「沿用 VM 全量同步 + 真红真绿 + 整链 + native 冒烟」
「未确认语义不凭技能名猜测」五条契约。D5 全部七族至此完成：
audit 的 todo 由 221 降至 0，无动作占位由 115 降至 0；各机制精度边界逐条记在
已归档各族 design 与本族 design，属长期精度工作，不声称行为与原版对齐。

地基 change `2026-12-25-ability-code-dispatch-foundation` 随后归档，主规格
`ability-code-dispatch-audit` 固化了「只读 `audit-abilities` 清单」「code 分派与 alias 继承不变」
「每批验收含 native 冒烟」「近似接线按机制族逐族替换」四条契约。至此 OpenSpec 活动 change 清零，
审计地基与七族主规格共同构成当前能力注册的事实来源；各机制精度边界仍属长期工作。

## 五、近似边界与验证口径

本轮是**按 SLK 字段布局的近似接线**：`populateData` 读对应 `Data*` / `Area` 字段，`doEffect` 做范围结算或召唤；原版的投射物、引导、buff、幻象属性复制、技能替换梯度、有害区域躲避 AI 等机制或省略或简化。每个类的中文 Javadoc 都写明省略项，**不做 native 冒烟，不声称对战行为已与原版对齐**。W3AndroidEngine 也没有的 20 个 `heroAbilList` code 与 SLK 里其余未注册 code 仍不在本轮范围。

验证按 Debian 13 VM 同步口径执行：`git archive HEAD` 全量同步、按 `git ls-files` 清单归一化 CRLF→LF、建最小 git 基线，然后 `:core:compileJava` 编译探测 → `:core:test --tests ...CAbilityDataHeroSkillRegistrationTest`（最终 17 tests / 0 failures，另有「移除某行注册即真红、还原即真绿」的对照）→ `warsmash.py test --lite`（六模块 1176 tests / 0 failures）→ `./gradlew build` → `warsmash.py verify --skip-build`（16 checks / 0 issues、openspec 86 passed、覆盖率门禁通过）。回归单测只用 `FixedObjectData` / `Element` / `DataTable` 内存装配，不需要正版资产、OpenGL 上下文或运行中的 `CSimulation`。

后续批次的验收链另加 native 冒烟：在 Debian 13 VM 上生成临时 ini 指向 1.27a 资产，必要时重新 `nativeCompile`，用 `python3 tools/warsmash.py play --mode native` 断言地图加载标记并留英文报告；冒烟只报实测，不设数值阈值、不虚构通过结论。

## 六、技能补完里程碑 P1 第一批骨架清零（2026-12-27）

里程碑 `2026-12-27-ability-completion-milestone` 以 414 个资产 code 为唯一口径给出互斥三分台账
（`112 Java 硬编码 + 205 字段近似接线 + 97 限时状态骨架 = 414`），并把具体实现派生到 P1–P5 五个 change。
P1 `2026-12-27-ability-skeleton-clearance` 第一批按 1.27a `Units\AbilityMetaData.csv` 的 `useSpecific` 语义行，
把 `Asod` / `Aspd` / `Assp`（`Sod1` 单位数量、`Sod2` 单位类型）、`AIbl`（`Ibl1` 创建单位）、
`AIcf`（`Icfd` 每个持续时间的伤害）五个 code 从两个批次骨架文件原子移除，新建
`precisionAlignedSkeletonClearance.json` 接 `for` + `createUnit(getAbilityDataAsID)`、
`createTimedLifeBuff` + `createUnit(getAbilityUnitId)`、
`iterateUnitsInRangeOfLocationMatchingCondition` + `damageTarget(getAbilityDataAsFloat)` 三种既有形状，
并补 `PrecisionAlignedSkeletonClearanceConfigurationTest`、更新两个批次单测的 id 数断言。
因里程碑 D1 的骨架集合取两个批次文件的**全部 id**，升级 id 必须离开这两个文件，骨架计数才会下降。

只读复算：`112 + 210 + 92 = 414`，`behavior_ids=305`、`todo=0` 不变；
`audit-abilities --asset-codes` 输出 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`。

第二批按 `Iaa1`（攻击修改，DataA）把 `AIaa` 接 `PASSIVE_STATS` + `ATK`，
按 `Roa1`（伤害增加 %）、`Roa2`（防御增加）、`Roa3`（生命值恢复速度）、`Roa4`（魔法再生）
把 `ANht` 接 `AURA_STATS` + `ATK` / `DEF` / `HPGEN` / `MPGEN`，数值全部经 `dataField` 读取。
台账进一步收敛到 `112 + 212 + 90 = 414`，36 个物品骨架子集降为 33，`behavior_ids=305`、`todo=0` 不变。

剩余 90 个骨架中 33 个有 `useSpecific` 语义行但缺既有模板形状、57 个连语义行也没有，
按数据纪律保持骨架并逐条登记边界，不凭技能名猜列、不发明数值。
2026-12-27 人拍板把里程碑 D5 归档条件由「台账不再有骨架」修订为
「骨架收敛到数据纪律允许的最小集」，这 90 个即该最小集；后续只升级语义行与模板形状都确认的 code，不虚构清零。

## 七、技能补完里程碑 P5 首批表现绑定（2026-12-27）

`2026-12-27-ability-spell-presentation-binding` 串行于 P2/P3/P4 归档后开工，首批只做
effect models 一组：按 1.27a `AbilityData.csv` 的 `EfctID1` 列，给 `AOeq` / `ANmo` /
`ANrc` / `Aclf` / `AIta` / `Afla` / `Andt` / `Aesn` 八个 code 所在的五个
`onEndCasting` 条目补 `createTemporarySpellEffectOnUnit`，`id` 一律用既有
`getFirstEffectId` 回调从资产效果行读取，不写成字面量；
`AreaWaveAbilitiesConfigurationTest` / `ChannelAbilitiesConfigurationTest` /
`PrecisionAlignedAbilitiesConfigurationTest` 同步补断言。
只读复算：配置 id 302 不变，带表现类动作的 id 按本组可复算口径
（动作 type 含 `Effect` / `Lightning` / `Splat` / `Sound` / `Art`）由 42 增至 50，
`createTemporarySpellEffectOnUnit` 动作出现次数 26→31；里程碑权威基线 45 的口径差异
如实保留，不虚构对齐结论。`audit-abilities --asset-codes` 仍为
`hardcoded=113 behavior_ids=305 jass_ids=11 union=417`，
三分台账 `112 + 212 + 90 = 414` 不变。
buff art / lightning / ubersplats / sound 四套机制与 buff 行
`Targetart` / `Effectart` / `Specialart`、`Buffart` / `Bufftip` / `Buffubertip`、
`LightningEffect`、`UberSplatData.slk` 尚无既有读取回调与分发接缝，
按该 change 的 D3 登记为剩余边界，不把渲染底座存在性当成表现已接线。

第二批只读核查更正了上述边界：`AbilityDataUI` / `AbilityDataUIAbilityDataUIPart1`
已读取 `LightningEffect` / `TargetArt` / `EffectArt` / `SpecialArt` / `Buffart` /
`Bufftip` / `Buffubertip` / `Effectsound` 等 Profile 字段，
`War3MapViewer.getLightningEffectList()` 按能力 alias 分发闪电，
`ABTimedBuff.onBuffAdd()` 在 `artType != null` 时经 `CUnit.addNonStackingFx()`
分发 buff art 且总是经 `unitSoundEffectEvent()` 分发声音，
`Terrain` 已读 `Splats\UberSplatData.slk`。五套机制的读取与分发底座已存在，
真实缺口是逐能力的配置绑定数、`artType` 槽位选择与 ubersplat 调用点。
据此第二批按 `Units\*AbilityFunc.txt` 的 `LightningEffect` / `Targetart` 行，
给 `AOhw` 接 `createLightningEffect(getAlias)`，给 `Arpb` / `Ahea` /
`Arpl` / `Arpm` 的纯 `createTimedBuff` 补 `"artType": "TARGET"`；
带表现类动作的 id 按本组口径由 50 增至 51，`createLightningEffect` 由 1 个 id
增至 2 个、带 `artType` 的 id 由 1 增至 5，`createTimedBuff` 的 127 个 id
已由既有逻辑自动分发声音。三分台账 `112 + 212 + 90 = 414` 不变。
共享骨架条目、`Effectart` / `Specialart` 槽位与 ubersplat 调用点仍按数据纪律
登记为剩余边界，不凭技能名猜列、不发明数值。

## 八、里程碑归档后的精度续作（2026-12-27）

`openspec/changes/2026-12-27-ability-precision-continuation` 沿用已归档里程碑的
414 口径与验收链，按「语义行字段 vs 配置已用 `dataField`」缺口清单继续接线。
首批按 1.27a `Units\AbilityMetaData.csv` 的 `useSpecific` 行：`Atdg` 的
`Tdg1`（每秒伤害，DataA）在 `hostileDotAuras.json` 由无动作的 `AURA` 模板补为
同文件 `ANpi` / `Apig` 既有的 `createTimedTickingBuff` + `periodicExecute` +
`damageTarget(getAbilityDataAsFloat A)` + `addBuff` 形状；
`AIlp` 与 `Aprg` 的 `Prg6`（魔法损失，DataF）分别在
`dataDrivenPassives.json` 的攻击后监听动作与 `unitStateAbilities.json` 的
`periodicActions` 补 `subtractMp`，沿用既有形状与数据回调，不写成字面量。
只读复算：三分台账 `112 + 212 + 90 = 414` 不变，
`audit-abilities --asset-codes` 仍为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`，
缺口清单由 124 个 code / 313 行收敛到 124 个 code / 310 行；
带表现类动作的配置 id 数 51 / 302 不变（本批为行为精度升级）。
`Tdg3` / `Tdg5` 的范围衰减伤害、`Prg1` / `Prg2` 升级频率等无既有形状者
逐条登记为形状缺口，不凭技能名猜列、不发明数值。

## 九、距离分级与魔法缓冲的既有形状接线（2026-12-30）

`openspec/changes/2026-12-30-ability-range-band-precision` 沿用已归档里程碑的
414 口径与验收链，在 Debian 13 VM 上以 1.27a 正版资产只读复核
`Units\AbilityMetaData.slk`（表头 X1=`ID`、X6=`data`、X23=`useSpecific`）、
`Units\AbilityData.slk` 与 `UI\WorldEditStrings.txt`：
`Atdg` 的 `Tdg1`~`Tdg5` 依次对应 `DataA`~`DataE`，语义分别为每秒伤害、
中等伤害范围、中等的每秒伤害值、小伤害范围、较小的每秒伤害值；
`ANpi` / `Apig` 的 `Eim3`（`DataC`）为魔法缓冲要求。
由此更正精度续作第二批的判定：这些缺口**不需要新增生产 Java 形状**，
`AbilityBuilderGsonBuilder` 已注册 `if`、`f<=`、`f>=`、
`getDistanceBetweenLocations`、`getUnitLocation`、`getUnitCurrentMana`。

`hostileDotAuras.json` 中 `Atdg` 的周期伤害按
`getDistanceBetweenLocations` 与 `getAbilityDataAsFloat B`（中等伤害范围）、
`D`（小伤害范围）分级，分别取 `getAbilityDataAsFloat C`、`E` 与 `A`；
`ANpi` / `Apig` 的 `subtractMp(getAbilityDataAsFloat B)` 先由
`f>=` 比较 `getUnitCurrentMana(getBuffCastingUnit)` 与
`getAbilityDataAsFloat C` 决定是否执行。数值一律经数据回调读取，
不改 20 Hz 固定步长、随机数来源与渲染线程状态所有权；
`Aapl` 的 `Apl3 灾祸守卫持续时间` 无对应既有形状，按数据纪律登记为剩余边界，
不据字段名猜列、不发明数值，也不声称与原版逐帧一致。

## 十、AURA 一次性动作槽与 Apl3 守卫限时生命（2026-12-31）

`openspec/changes/2026-12-31-ability-ward-duration-shape` 沿用已归档里程碑的
414 口径与验收链，在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`Aapl` 专属 `Apl1`（光环持续时间，DataA）、`Apl2`（每秒伤害，DataB）、
`Apl3`（灾祸守卫持续时间，DataC）与 `Aplu`（灾祸守卫单位类型，UnitID）；
`Aura - Plague (Abomination)` 行为 `Data11=120` / `Data12=1` / `Data13=10`。
`createUnit` / `getAbilityUnitId` / `createTimedLifeBuff` / `addBuff` 等形状已有
`summonedWards.json` 先例，唯一缺口是 AURA 模板没有「能力加到单位时执行一次」的
动作槽，故给 `AbilityBuilderParserTemplateFields`、`AbilityBuilderParser`、
`CAbilityTypeAbilityTemplateBuilder` 与 `CAbilityAbilityBuilderAuraTemplate`
补 `onAddActions`，在 `onAdd()` 里按既有 `ABAction` 顺序执行一次。

`hostileDotAuras.json` 的 `Aapl` 用
`createTimedLifeBuff(getFirstBuffId, getAbilityDataAsFloat C, rawBoolean false)` →
`createUnit(getAbilityUnitId, getUnitLocation(getCastingUnit))` →
`addBuff(getLastCreatedUnit, getLastCreatedBuff)` 接上守卫限时生命；
`hostileDotAuras.json` 的语义行缺口清单由此清零。数值一律经数据回调读取，
不改 20 Hz 固定步长、随机数来源与渲染线程状态所有权，不新增枚举值、
不新增生产 Java 顶层类型，也不声称与原版瘟疫云的触发时机逐帧一致。

## 十一、Replenish 的最小生命 / 魔法要求（2026-12-31）

`openspec/changes/2026-12-31-channel-threshold-precision` 沿用已归档里程碑的
414 口径与验收链，按更准确的「配置已用 `dataField`」口径
（`dataField` / `percentageBooleanField` / `flatBooleanField` /
`targetMeleeField` / `targetRangeField` 均计入已用列）复算全量剩余
309 行 / 122 个 code。在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`Arpb`（Replenish (Life & Mana)）的 `Rej1`（生命值取得，DataA）、
`Rej2`（魔法点取得，DataB）、`Rpb3`（最小生命要求，DataC）、
`Rpb4`（最小魔法要求，DataD）、`Rpb5`（施法者所控制的最多单位数量，DataE），
`Units\AbilityData.slk` 行为 `Area1=700` / `DataA1=25` / `DataB1=25` /
`DataC1=0` / `DataD1=0` / `DataE1=5`。

`channelAbilities.json` 的 `Arpb` 两个 `iterationActions` 由平铺的
`heal(A)` / `addMp(B)` 改为 `if` + `f>=` 判据：分别以
`getUnitCurrentHp(getEnumUnit)` 与 `getAbilityDataAsFloat C`、
`getUnitCurrentMana(getEnumUnit)` 与 `getAbilityDataAsFloat D` 比较后命中才执行。
资产数据下 `DataC` / `DataD` 均为 0，即不设门槛；数值一律经数据回调读取。
`Rpb5` 无对应既有计数 / 上限形状，按数据纪律登记为剩余边界。
三分台账 `112 + 212 + 90 = 414`、表现绑定 51 / 302 不变；
不凭技能名猜列、不发明数值、不声称与原版逐帧一致。

## 十二、Replenish 同族的最小生命 / 魔法要求（2026-12-31）

`openspec/changes/2026-12-31-replenish-threshold-precision` 承接
`2026-12-31-channel-threshold-precision`，按更准确的「已用 `dataField`」口径
复算剩余 307 行 / 122 个 code，在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`Rpb3`（最小生命要求，DataC）的 `useSpecific` 为 `Arpb,Arpl`，
`Rpb4`（最小魔法要求，DataD）的 `useSpecific` 为 `Arpb,Arpm`；
`Rpb5`（施法者所控制的最多单位数量，DataE）与
`Rpb6`（最多可影响到的单位，Cast 列）同属三者且已被既有配置表达。
`Units\AbilityData.slk` 中 `Arpl`（Replenish (Life)）为
`DataA1=10` / `DataC1=0` / `DataE1=5`，
`Arpm`（Replenish (Mana)）为 `DataB1=3` / `DataD1=0` / `DataE1=5`。

`undeadUnitActives.json` 中 `Arpl` / `Arpm` 各为单 id `NORMAL_NOTARGET` 条目：
`specialFields.bufferManaRequired` 已用 `getAbilityDataAsInteger E`（`Rpb5`），
`iterationActions` 外层 `if` 的 `i<` + `getAbilityCastTimeAsInteger` 已表达
`Rpb6 最多可影响到的单位`。本批把内层平铺的 `heal(A)` / `addMp(B)`
分别改为 `if` + `f>=` 判据：`getUnitCurrentHp(getEnumUnit)` 与
`getAbilityDataAsFloat C`、`getUnitCurrentMana(getEnumUnit)` 与
`getAbilityDataAsFloat D` 比较后命中才执行；资产数据下 `DataC` / `DataD`
均为 0，即不设门槛。新增 `UndeadUnitActivesConfigurationTest` 解析契约单测。
`undeadUnitActives.json` 的语义行缺口清单由此清零；三分台账
`112 + 212 + 90 = 414`、表现绑定 51 / 302 不变；
不凭技能名猜列、不发明数值、不声称与原版逐帧一致。

## 十三、Cloak of Flames 的魔法阈值与周期消耗（2026-12-31）

`openspec/changes/2026-12-31-cloak-flames-threshold-precision` 承接
`2026-12-31-replenish-threshold-precision`，按更准确的「已用 `dataField`」口径
复算剩余 305 行 / 120 个 code，在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`AIcf`（ItemCloakOfFlames）的 `Icfd`（`data=1`，每个持续时间的伤害）、
`Icfm`（`data=2`，每秒消耗魔法）、`Icfx`（`data=3`，额外魔法要求）；
`Units\AbilityData.slk` 行为 `Area1=160` / `DataA1=10` / `DataB1=0` / `DataC1=0`。

`precisionAlignedSkeletonClearance.json` 中 `AIcf` 是 P1 从骨架文件迁出的单 id 条目，
此前 `onEndCasting` 只有一次性范围 `damageTarget(A)`，与 `Icfd` / `Icfm` 的
周期语义不符。本批用既有 `createTimedTickingBuff` + `periodicExecute`
在仿真时钟上周期执行，并以 `if` + `f>=` 比较
`getUnitCurrentMana(getBuffCastingUnit)` 与 `getAbilityDataAsFloat C`
（`Icfx 额外魔法要求`），命中才执行范围 `damageTarget(getAbilityDataAsFloat A)`
与 `subtractMp(getBuffCastingUnit, getAbilityDataAsFloat B)`（`Icfm 每秒消耗魔法`），
末尾 `addBuff(getCastingUnit, getLastCreatedBuff)`。
资产数据下 `DataB=0` / `DataC=0` 即不设门槛也不扣魔；数值一律经数据回调读取。
`precisionAlignedSkeletonClearance.json` 的语义行缺口清单由此清零，
骨架计数与 P1 已迁出的 7 个 id 集合不变；三分台账
`112 + 212 + 90 = 414`、表现绑定 51 / 302 不变；
不凭技能名猜列、不发明数值、不声称与原版逐帧一致。

## 十四、Pulverize 的播种随机几率阈值（2026-12-31）

`openspec/changes/2026-12-31-pulverize-chance-threshold` 承接
`2026-12-31-cloak-flames-threshold-precision`，按更准确的「已用 `dataField`」口径
复算剩余 303 行 / 119 个 code，在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`Awar`（Pulverize）的 `War1`（`data=1`，践踏几率 (%)）、
`War2`（`data=2`，施加伤害）、`War3`（`data=3`，全体伤害范围）、
`War4`（`data=4`，部分伤害范围）；
`Units\AbilityData.slk` 行为 `DataA1=25` / `DataB1=60` /
`DataC1=250` / `DataD1=350`。

`dataDrivenPassives.json` 中 `Awar` 是单 id `PASSIVE` 条目，
`createAttackPreDamageListener.actions` 原本无条件
`addBonusDamageDealt(B)`。`generalPassives.json` 的 `AHbh` / `AOcr` / `ANdb`
组已给出 `if` + `f<` + `randomBoundedFloat(rawFloat 100)` +
`getAbilityDataAsFloat A` 的几率阈值先例，且
`ABCallbackRandomBoundedFloat` 经 `simulation.getSeededRandom()` 取数。
本批据此把 `addBonusDamageDealt(B)` 门控为
`randomBoundedFloat(100) < getAbilityDataAsFloat A`，
保持 20 Hz 锁步确定性，不引入未播种 RNG / 墙钟时间 / 线程调度。
`War3` / `War4` 缺「部分伤害值」列，按数据纪律登记为剩余边界，不发明数值。
三分台账 `112 + 212 + 90 = 414`、表现绑定 51 / 302 不变；
不凭技能名猜列、不把字段近似接线冒充完整行为，也不声称与原版逐帧一致。

## 十五、Cloud of Fog 的共享条目拆分与失误几率（2026-12-31）

`openspec/changes/2026-12-31-cloud-fog-chance-threshold` 承接
`2026-12-31-pulverize-chance-threshold`，按更准确的「已用 `dataField`」口径
复算剩余 302 行 / 119 个 code，在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`ANrc`（Rain of Chaos）的 `Nrc1`（创造单位技能，DataA=ANin）/
`Nrc2`（创建单位数量，DataB=2）与 `Aclf`（Cloud of Fog）的
`Nsi1`（攻击防止，DataA=2）/ `Nsi2`（失误几率 (%)，DataB=0）/
`Nsi3`（移动速度调整，DataC=0）/ `Nsi4`（攻击速度调整，DataD=0）。
同一 `Data` 字母对两个 code 含义不同，因此先把 `channelAbilities.json` 的
`['ANrc','Aclf']` 拆成两个同文件独立条目，`ANrc` 动作不变。

`Aclf` 的 `createTimedBuff` 用既有 `onAddActions` / `onRemoveActions`：
`createAttackPreDamageListener` 内以 `if` + `f<` 比较
`randomBoundedFloat(rawFloat 100)` 与 `getAbilityDataAsFloat B`
（`Nsi2 失误几率 (%)`），命中才 `preDamageListenerSetMiss`；
经 `addAttackPreDamageListener` / `removeAttackPreDamageListener` 挂到
`getBuffedUnit`。`generalPassives.json` 是同口径几率阈值与 `preDamageListenerSetMiss`
先例，随机源为 `simulation.getSeededRandom()`；资产数据下 `DataB=0` 即 0% 失误。
`Nsi1` / `Nsi3` / `Nsi4` 与 `Nrc1` / `Nrc2` 无对应既有形状，登记为边界。
拆分只改条目归属，三分台账 `112 + 212 + 90 = 414`、骨架计数 90
与表现绑定 51 / 302 不变；不凭技能名猜列、不发明数值，
也不声称与原版作用对象与触发时机逐帧一致。

## 十六、Orb of Spells 的共享条目拆分与击中几率（2026-12-31）

`openspec/changes/2026-12-31-orb-spells-chance-threshold` 承接
`2026-12-31-cloud-fog-chance-threshold`，按更准确的「已用 `dataField`」口径
复算剩余 301 行 / 119 个 code，在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`AIsb`（Orb of Spells）的 `Idam`（伤害奖励，DataA=6）、
`Iob2`（击中单位的几率(%)，DataB=15）、`Iob3`（击中英雄的几率(%)，DataC=5）、
`Iob4`（击中召唤物的几率 (%)，DataD=35）、`Iob5`（允许攻击索引，DataE=2），
`Iob2`~`Iob4` 的 `useSpecific=AIdf,AIll,AIsb`；
同条目的 `AIpb`（Orb of Venom，`Idic(A,伤害奖励率)`）与
`Afak`（Orb of Annihilation，`fak1`~`fak5`）同字母不同义。

`unitAttackModifiers.json` 的 `['AIpb','AIsb','Afak']` 因此拆为
`['AIpb','Afak']` 与 `['AIsb']` 两个同文件 `PASSIVE` 条目（共 5 个条目），
前者动作不变；`AIsb` 的 `createAttackPreDamageListener.actions` 由平铺
`addBonusDamageDealt(A)` 改为 `if` + `f<` 比较
`randomBoundedFloat(rawFloat 100)` 与 `getAbilityDataAsFloat B`，
命中才 `addBonusDamageDealt(A)`。随机源为 `simulation.getSeededRandom()`，
20 Hz 锁步确定性不变。`Iob3` / `Iob4` 需英雄 / 召唤物目标分类条件而现有条件形状
不支持，`Iob5` 无对应既有形状，按数据纪律登记为边界。
拆分只改条目归属，三分台账 `112 + 212 + 90 = 414`、骨架计数 90
与表现绑定 51 / 302 不变；不凭技能名猜列、不发明数值、
也不声称与原版逐帧一致。

## 十七、减伤几率的共享骨架条目拆分（2026-12-31）

`openspec/changes/2026-12-31-damage-reduction-chance-threshold` 承接
`2026-12-31-orb-spells-chance-threshold`，按更准确的「已用 `dataField`」口径
复算剩余 300 行 / 119 个 code，在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`precisionAlignedBatch4.json` 的 `Assk` 有
`Ssk1`（`data=1`，减少伤害几率 (%)）、`Ssk2`（`data=2`，最小伤害）、
`Ssk3`（`data=3`，忽略伤害）、`Ssk4`（`data=4`，包括远程伤害）、
`Ssk5`（`data=5`，包括近战伤害）五条确认语义行。
该 9 id 共享骨架条目因此拆为 `['Assk']` 与其余 8 个 id 两个同文件
`NORMAL_UNITTARGET` 条目（共 3 个条目），后者动作不变。

`['Assk']` 沿用 `createTimedBuff(getFirstBuffId, getAbilityDuration)` +
`addBuff`，并给 `createTimedBuff` 补 `onAddActions` / `onRemoveActions`：
`createDamageTakenModificationListener` 的 `actions` 以 `if` + `f<` 比较
`randomBoundedFloat(rawFloat 100)` 与 `getAbilityDataAsFloat A`，
命中才 `setDamageTakenMultiplier(rawFloat 0)`（形状常量，表示忽略本次伤害）；
监听器经 `addDamageTakenModificationListener` / `removeDamageTakenModificationListener`
挂到 `getBuffedUnit` 并随 buff 生命周期移除。`cloud-fog` 批次的 `Aclf` 与
`generalPassives.json` 给出同族先例，`randomBoundedFloat` 仍经
`simulation.getSeededRandom()` 取数，20 Hz 锁步确定性不变。
`Ssk2` / `Ssk3` 缺「最小伤害 / 忽略伤害数量」的既有形状，
`Ssk4` / `Ssk5` 需远程 / 近战目标分类条件而现有条件形状不支持，
按数据纪律登记为边界。拆分只改条目归属，三分台账
`112 + 212 + 90 = 414`、骨架计数 90 与表现绑定 51 / 302 不变；
不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为，
也不声称与原版逐帧一致。

## 十八、共享引导条目拆分与速度属性接线（2026-12-31）

`openspec/changes/2026-12-31-speed-stat-buff-wiring` 承接
`2026-12-31-damage-reduction-chance-threshold`，按更准确的「已用 `dataField`」口径
复算剩余 299 行 / 119 个 code，在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`channelAbilities.json` 的 `Apsh` 有 `Hbn1`（`data=1`，移动速度减少 (%)）/
`Hbn2`（`data=2`，攻击速度减少 (%)），`Auhf` 有
`Uhf1`（`data=1`，攻击速度奖励 (%)）/ `Uhf2`（`data=2`，每秒伤害）。
`['ANsu','Aams','Apsh','Auhf']` 因此拆为 `['ANsu','Aams']`、
`['Apsh']` 与 `['Auhf']` 三个同文件 `NORMAL_NOTARGET` 条目（共 8 个条目），
前者动作不变。

后两者的 `createTimedBuff` 补 `onAddActions` / `onRemoveActions`：
`Apsh` 用 `MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat A)` 接 `Hbn1`、
`ATKSPD` + `negativeFloat(getAbilityDataAsFloat B)` 接 `Hbn2`；
`Auhf` 用 `ATKSPD` + `getAbilityDataAsFloat A` 接 `Uhf1`。
每个 `createNonStackingStatBuff` 经 `addNonStackingStatBuff` 挂到
`getBuffedUnit`，用 `storeValueLocally` 保存，并由
`removeNonStackingStatBuff` 配 `getStoredNonStackingStatBuffByKey` 成对移除。
`generalPassives.json` 给出同族先例，`buffType` 字符串是既有
`NonStackingStatBuffType` 枚举名，不新增枚举值、不改生产 Java；
20 Hz 锁步确定性与渲染线程状态所有权不变。`Uhf2 每秒伤害` 需周期伤害与
作用域判定，与 `Aams` / `ANsu` 的既有缺口按数据纪律登记为边界。
拆分只改条目归属，三分台账 `112 + 212 + 90 = 414`、
骨架计数 90 与表现绑定 51 / 302 不变；不凭技能名猜列、不发明数值、
不把字段近似接线冒充完整行为，也不声称与原版逐帧一致。

## 十九、英雄与召唤物目标分类条件（2026-12-31）

`openspec/changes/2026-12-31-unit-classification-condition-shape` 承接
`2026-12-31-speed-stat-buff-wiring`，按「配置已用 `dataField`」口径
复算剩余 296 行 / 118 个 code，在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`AIsb`（Orb of Spells）的 `Iob3`（`data=3`，击中英雄的几率 (%)）与
`Iob4`（`data=4`，击中召唤物的几率 (%)）此前被多批登记为边界。
`registerConditions` 原有 `isUnitBuilding` / `isUnitEnemy` 等分类条件，
但没有英雄与召唤物判定；`CUnit.isHero()` 与
`CUnit.getClassifications()` 已存在，`CUnitClassification.SUMMONED` 由
既有召唤类能力写入。本批因此只新增 `ABConditionIsUnitHero` /
`ABConditionIsUnitSummoned` 两个顶层类型（各一个 `ABUnitCallback unit` 字段、
`evaluate` 只读单位属性），并在 `AbilityBuilderGsonBuilder` 注册
`isUnitHero` / `isUnitSummoned`；不新增顶层类型以外的成员、
不新增 lambda / 方法引用 / switch，H1/H2/H3/H4 与 2000/200 有效行红线不变。
触及的既有 Java 文件按增量 ratchet「改动到哪个文件就收敛哪个文件」做
结构等价排版整改（通配符 import 展开、缩进与行尾收敛），不改语义。

`unitAttackModifiers.json` 的 `AIsb` 改为先
`storeValueLocally(rawString orbRoll, randomBoundedFloat(rawFloat 100))`
只取一次播种随机数，再以三个 `if` + `and` / `not` / `f<` 组合
按目标分类比较 `getStoredFloatByKey(orbRoll)` 与
`getAbilityDataAsFloat B` / `C` / `D`，命中才
`addBonusDamageDealt(getAbilityDataAsFloat A)`；三条分类互斥且共用一次随机数，
随机源仍为 `simulation.getSeededRandom()`，20 Hz 锁步确定性不变。
`Iob5 允许攻击索引` 与其余无既有形状的字段按数据纪律登记为边界。
三分台账 `112 + 212 + 90 = 414`、骨架计数 90 与表现绑定 51 / 302 不变；
不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为，
也不声称与原版逐帧一致。

## 二十、Hardened Skin 的最小伤害与忽略伤害（2026-12-31）

`openspec/changes/2026-12-31-hardened-skin-damage-shape` 承接
`2026-12-31-unit-classification-condition-shape`，按「配置已用 `dataField`」口径
复算剩余 294 行 / 118 个 code，在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`Assk`（Hardened Skin，`Units\AbilityData.slk` 的 `comments`）行的
`DataA1=100`（`Ssk1`，减少伤害几率 (%)）、`DataB1=3`（`Ssk2`，最小伤害）、
`DataC1=12`（`Ssk3`，忽略伤害）、`DataD1=1` / `DataE1=1`（`Ssk4` / `Ssk5`）。
`ABDamageTakenModificationListener` 把
`CUnitAttackDamageTakenModificationListenerDamageModResult` 放进 localStore，
既有内部动作只有伤害倍率型，无法表达「伤害减去 12 且不低于 3」。

本批因此只新增 `ABActionDamageTakenModificationReduceDamage` 一个顶层动作
（`amount` / `minimum` 两个 `ABFloatCallback` 字段），
从 `DAMAGEMODRESULT` 取结果，以
`max(minimum, computeFinalDamage() - amount)` 求目标伤害，
再用既有 `addBonusDamage` 把差值补回 `bonusDamage`，
不写 `baseDamage` / `damageMultiplier`、不破坏其它 listener 的乘法链；
在 `AbilityBuilderGsonBuilder` 注册 `reduceDamageTaken`。
`precisionAlignedBatch4.json` 的 `Assk` 命中动作由第十七节的
`setDamageTakenMultiplier(rawFloat 0)`（完全忽略的近似口径）修正为
`reduceDamageTaken(amount=getAbilityDataAsFloat C, minimum=getAbilityDataAsFloat B)`，
`Ssk1` 的 `f<` 播种随机门控保持不变，数值一律经数据回调读取，
不发明资产数值。主规格 `damage-reduction-chance-threshold` 的
Requirement 由本批 MODIFIED delta 同步这一口径修正。
`Ssk4` / `Ssk5` 需远程 / 近战目标分类，既有 `isTriggeringDamageRanged` +
`bool` 只能近似，按数据纪律登记为边界，本批不接。
三分台账 `112 + 212 + 90 = 414`、骨架计数 90 与表现绑定 51 / 302 不变；
不凭技能名猜列、不把字段近似接线冒充完整行为，
也不声称与原版逐帧一致。

## 二十一、Hardened Skin 的远程与近战分类（2026-12-31）

`openspec/changes/2026-12-31-hardened-skin-range-classification` 承接
`2026-12-31-hardened-skin-damage-shape`，按「配置已用 `dataField`」口径
复算剩余 292 行 / 118 个 code，在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`Assk`（Hardened Skin）的 `Ssk4`（`data=4`，包括远程伤害，`DataD1=1`）与
`Ssk5`（`data=5`，包括近战伤害，`DataE1=1`）。
`ABDamageTakenModificationListener.onDamage` 已把
`ABLocalStoreKeys.DAMAGEISRANGED+castId` 放进 localStore，
`AbilityBuilderGsonBuilder` 已注册 `isTriggeringDamageRanged` /
`getAbilityDataAsBoolean` / `bool` / `and` / `or` / `not`，
因此本批不新增 Java 类型。

`precisionAlignedBatch4.json` 的 `Assk` 命中条件由单一 `f<` 改为
`and`：`condition1` 保持
`f<(randomBoundedFloat(rawFloat 100), getAbilityDataAsFloat A)`（`Ssk1`），
`condition2` 为 `or` 组合
`and(bool(isTriggeringDamageRanged), bool(getAbilityDataAsBoolean D))`
与 `and(not(bool(isTriggeringDamageRanged)), bool(getAbilityDataAsBoolean E))`；
命中动作仍为 `reduceDamageTaken(amount=DataC, minimum=DataB)`，
`elseActions` 显式为空表。`Ssk4` / `Ssk5` 经 `dataField D` / `E`
的布尔回调读取，不写成字面量；`isTriggeringDamageRanged` 只读 localStore，
随机源仍为 `simulation.getSeededRandom()`，20 Hz 锁步确定性不变。
`[取舍]` 用既有远程判定表达两类伤害属本项目可表达口径，
不声称与原版硬化皮肤的作用时机逐帧一致。
三分台账 `112 + 212 + 90 = 414`、骨架计数 90 与表现绑定 51 / 302 不变；
不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为。

## 二十二、毒与减速法球的共享条目拆分（2026-12-31）

`openspec/changes/2026-12-31-poison-slow-stat-buff-wiring` 承接
`2026-12-31-hardened-skin-range-classification`，按「配置已用 `dataField`」口径
复算剩余 290 行 / 117 个 code，在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`unitAttackModifiers.json` 的 `['Apoi','Apo2','Aven','Aspo']` 共享条目已用
`dataField A` 做毒伤害，但 `Poi2(B,攻击速度因素)` / `Poi3(C,移动速度因素)`
与 `Spo2(B,移动速度因素)` / `Spo3(C,攻击速度因素)` 同字母不同义
（`Apoi` / `Apo2` / `Aven` 的 `DataB1=0` / `DataC1=0`，
`Aspo` 的 `DataB1=0.5` / `DataC1=0.25`）。
该条目因此拆为 `['Apoi','Apo2','Aven']` 与 `['Aspo']` 两个同文件
`PASSIVE` 条目（共 6 个条目），毒伤害结构与 `onRemoveAbility` 不变。

两组条目的 `createTimedTickingBuff` 补 `onAddActions` / `onRemoveActions`：
前者用 `ATKSPD` + `negativeFloat(getAbilityDataAsFloat B)` 接 `Poi2`、
`MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat C)` 接 `Poi3`；
后者用 `MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat B)` 接 `Spo2`、
`ATKSPD` + `negativeFloat(getAbilityDataAsFloat C)` 接 `Spo3`。
每个 stat buff 经 `addNonStackingStatBuff(getBuffedUnit, ...)` 挂载、
`storeValueLocally` 保存，并由 `removeNonStackingStatBuff` 配
`getStoredNonStackingStatBuffByKey` 成对移除；`speed-stat-buff-wiring`
给出同族先例，数值一律经数据回调读取，不写成字面量。
`Poi4` / `Spo4` 的「叠加类型」无对应既有形状，按数据纪律登记为边界。
拆分只改条目归属，三分台账 `112 + 212 + 90 = 414`、
骨架计数 90 与表现绑定 51 / 302 不变；不凭技能名猜列、不发明数值、
不把字段近似接线冒充完整行为，也不声称与原版逐帧一致。

## 二十三、Soul Burn 的攻击间隔与三类属性削减（2027-01-01）

`openspec/changes/2027-01-01-soul-burn-stat-buff-wiring` 承接
`2026-12-31-poison-slow-stat-buff-wiring`，按「配置已用 `dataField`」口径
复算剩余 282 行 / 117 个 code，在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`heroAbilityCompletion.json` 的 `ANso`（`Units\AbilityData.slk` 的
`comments` 为 `Firelord - Soul Burn`）已用 `Nso1(A,攻击数量)` 做每秒毒伤害，
但 `periodicExecute.delaySeconds` 仍是硬编码 `rawFloat 1`，
`Nso2(B,攻击持续时间)` / `Nso3(C,攻击减少)` /
`Nso4(D,移动速度减少 (%))` / `Nso5(E,攻击速度减少 (%))` 四条语义行未接；
`DataB1=1` / `DataC1=0.5` / `DataD1=0` / `DataE1=0`，
`DataB2`~`DataB4` 同为 1。

本批不新增 Java 形状：把 `delaySeconds` 改为
`getAbilityDataAsFloat B`，并给同一 `createTimedTickingBuff` 补
`onAddActions` / `onRemoveActions`，用 `ALLATKPCT` +
`negativeFloat(getAbilityDataAsFloat C)` 接 `Nso3`、
`MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat D)` 接 `Nso4`、
`ATKSPD` + `negativeFloat(getAbilityDataAsFloat E)` 接 `Nso5`。
每个 stat buff 经 `addNonStackingStatBuff(getBuffedUnit, ...)` 挂载、
`storeValueLocally` 保存，并由 `removeNonStackingStatBuff` 配
`getStoredNonStackingStatBuffByKey` 成对移除；`speed-stat-buff-wiring`
给出 `ATKSPD` / `MVSPDPCT` 先例，`humanUnitActives.json` 的 Inner Fire
给出 `ALLATKPCT` 先例，数值一律经数据回调读取，不写成字面量。
`[取舍]` 用 `negativeFloat` 把削减值取负后作为百分比 / 速度 buff 的值
属本项目可表达口径；`DataB` 与既有 `rawFloat 1` 同值只是巧合，
不把巧合当作语义依据，也不声称与原版 Soul Burn 逐帧一致。
`Poi4` / `Spo4` 的「叠加类型」与其余无既有形状的字段登记为边界。
三分台账 `112 + 212 + 90 = 414`、骨架计数 90 与表现绑定 51 / 302 不变；
不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为。

## 二十四、毒法球叠加类型与叠加键形状（2027-01-01）

`openspec/changes/2027-01-01-poison-stacking-key-shape` 承接
`2027-01-01-soul-burn-stat-buff-wiring`，按「配置已用 `dataField`」口径
复算剩余 278 行 / 116 个 code，其中 `unitAttackModifiers.json` 的
`Apoi` / `Apo2` / `Aven` / `Aspo` 各只剩 `Poi4` / `Spo4`（`data=4`，
叠加类型）一条边界。在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`Poi4` / `Spo4` 的 `type=stackFlags`，`useSpecific` 为
`Apoi,Apo2,Aven,ACvs,ANpa` 与 `Aspo`，四个目标 code 的 `DataD1=1`；
`UI\WorldEditStrings.txt` 的 5653–5656 行依次给出
`WESTRING_UE_STACKFLAGS_DAMAGE`（伤害）/ `MOVEMENT`（移动）/
`ATTACKRATE`（攻击率）/ `KILLUNIT`（杀死单位）四个标签，
对应 `stackFlags` 位序 1 / 2 / 4 / 8（`ANpa` 的 `DataD1=8`
与杀死单位后召唤一致）。既有 `NonStackingStatBuff` 用
`stackingKey` 决定是否叠加，`ALLOW_STACKING_KEY` 允许叠加，
固定键让同类属性按既有 `CUnit` 合并口径不叠加。

本批新增一个 `ABStringCallback` 顶层类型
`ABCallbackGetStackingKeyFromAbilityData` 并注册
`getStackingKeyFromAbilityData`：从 `LEVELDATA` / `CURRENTLEVEL`
读 `dataField D` 的整数（`-` 视作 0），按 `flag` 的位判定后
返回 `ALLOW_STACKING_KEY` 或 `nonStackingKey` 回调；
不新增字段或方法到既有仿真类，不用 `switch`、lambda 与方法引用。
`unitAttackModifiers.json` 两个毒球条目的四处
`stackingKey(getAllowStackingKey)` 换成该形状，均带 `dataField D`，
`MVSPDPCT` 用 `MOVEMENT` / `poisonMovement`，
`ATKSPD` 用 `ATTACKRATE` / `poisonAttackRate`；
毒伤害结构、`negativeFloat` 数值回调与成对移除动作不变。
四个 code 的 `DataD1=1` 只有伤害位，因此减速属性改用固定键，
伤害 dot 仍由既有 ticking buff 每层独立结算。
`[取舍]` 位序由四个本地化标签顺序与 `ANpa` 的 `DataD1=8` 推定，
属本项目可表达口径；`stackFlags` 的「按攻击者叠加」完整行为
与 `ANpa` 的 `Poi4` 仍登记为边界，不声称与原版逐帧一致。
三分台账 `112 + 212 + 90 = 414`、骨架计数 90 与表现绑定 51 / 302 不变；
不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为。

## 二十五、Parasite 的 KILLUNIT 位与死亡召唤（2027-01-01）

`openspec/changes/2027-01-01-parasite-killunit-behavior` 承接
`2027-01-01-poison-stacking-key-shape`，按「配置已用 `dataField`」口径
复算剩余 274 行 / 112 个 code：`complexSummons.json` 的 `ANpa` 只剩
`Poi1(A,每秒伤害)` / `Poi2(B,攻击速度因素)` / `Poi3(C,移动速度因素)` /
`Poi4(D,叠加类型)` 四条语义行，既有条目是「施法即召唤」的近似。
在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`Units\AbilityData.slk` 的 `comments=Parasite`、`DataA1=5` /
`DataB1=0` / `DataC1=0` / `DataD1=8` / `DataE1=1`
（`Npa5` 召唤单位计算）、`UnitID1=ncfs`、
`BuffID1=BNpa,BNpm`、`Dur1=30`、`Cast1=90`；
`WESTRING_UE_STACKFLAGS_KILLUNIT`（杀死单位）对应位序 8，
与 `ANpa` 的 `DataD1=8` 一致，说明该位的完整行为是
「宿主死亡后召唤寄生虫」而非施法即召唤。

本批新增一个 `ABCondition` 顶层类型 `ABConditionIsStackingFlagSet`
并注册 `isStackingFlagSet`：`evaluate` 用
`getAbilityDataAsInteger D` 读整数，按 `flag` 的位判定
`(flags & bit) != 0`，位序与已归档叠加键形状同口径
（1 / 2 / 4 / 8），不用 `switch`、lambda 与方法引用。
`ANpa` 条目改为 `createTimedTickingBuff(getFirstBuffId,
getAbilityDuration)`：`onTickActions` 用 `periodicExecute` +
`damageTarget(getAbilityDataAsFloat A)` 接 `Poi1`；
`onAddActions` 用 `ATKSPD` / `MVSPDPCT` 配
`negativeFloat(getAbilityDataAsFloat B / C)` 接 `Poi2` / `Poi3`，
`stackingKey` 沿用 `getStackingKeyFromAbilityData(dataField D)`，
并挂 `createDeathReplacementEffect` / `addDeathReplacementEffect`：
死亡动作以 `if(isStackingFlagSet(flags=getAbilityDataAsInteger D,
flag KILLUNIT))` 门控，`createTimedLifeBuff(getSecondBuffId,
getAbilityCastTime)` 后按 `for(getAbilityDataAsInteger E)` 次
创建 `getAbilityUnitId` 单位（玩家取 `getBuffCastingUnit` 的所有者、
位置取 `getDyingUnit`）；`onRemoveActions` 成对移除 stat buff
与死亡替代监听器。
`[取舍]` 按 `BuffID1` 顺序把第一 buff 给寄生毒、第二 buff 给
召唤单位定时生命；`periodicExecute` 的每秒间隔是引擎固定 tick
口径，不是资产时长。`stackFlags` 的「按攻击者叠加」、
毒 dot 的「非致命」与不可驱散仍登记为边界，
不声称与原版逐帧一致；位序由四个本地化标签顺序与
`ANpa` 的 `DataD1=8` 推定，属本项目可表达口径。
三分台账 `112 + 212 + 90 = 414`、骨架计数 90 不变；表现绑定按
里程碑宽口径（动作 type 含 `Effect` / `Lightning` / `Splat` / `Sound` / `Art`）
由 51 / 302 变为 52 / 302，原因是 `createDeathReplacementEffect` /
`removeDeathReplacementEffect` 的 type 名含 `Effect`，属文本命中，
不是新增画面表现机制，不虚构对齐结论。
不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为。

## 二十六、速度因素共享条目的逐 code 分发（2027-01-01）

`openspec/changes/2027-01-01-slow-factor-shared-entries` 承接
`2027-01-01-parasite-killunit-behavior`，按「配置已用 `dataField`」口径
复算剩余 270 行 / 111 个 code：两组「移动/攻击速度减少」语义行都落在
共享条目里，且同字母对不同 code 不同义。在 Debian 13 VM 上以 1.27a
正版资产只读复核：`areaWaveAbilities.json` 的 `ACtc`
（Thunder Clap (Creep)）有 `Ctc2(B,对目标的额外伤害)` /
`Ctc3(C,移动速度减少)` / `Ctc4(D,攻击速度减少)`，
`DataA1=70` / `DataB1=0` / `DataC1=0.25` / `DataD1=0.25`，
`Area1=250`，`BuffID1=BCtc`；`dataDrivenPassives.json` 的
`Aliq`（Liquid Fire）有 `liq2(B,移动速度减少)` /
`liq3(C,攻击速度减少)` / `liq4(D,修理允许)`，
`DataA1=8` / `DataB1=0` / `DataC1=0.8` / `DataD1=0`，
`BuffID1=Bliq`；`Acor` 只有 `Cor1(A,每秒伤害)`，其 `DataB1` /
`DataC1` 为 `-`，不能在共享条目内按字母接线。

本批不新增 Java 形状：两个共享条目各按 code 拆成两个同文件条目
（`areaWaveAbilities.json` 共 7 个、`dataDrivenPassives.json` 共 13 个）。
`['ACtc']` 保留 `iterateUnitsInRangeOfLocationMatchingCondition` 结构，
把 `damageTarget.damage` 改为
`f+(getAbilityDataAsFloat A, getAbilityDataAsFloat B)` 接 `Ctc2`，
并给每个 `getEnumUnit` 挂
`createTimedBuff(getFirstBuffId, getAbilityDuration)`：
其 `onAddActions` / `onRemoveActions` 用 `MVSPDPCT` +
`negativeFloat(getAbilityDataAsFloat C)` 接 `Ctc3`、
`ATKSPD` + `negativeFloat(getAbilityDataAsFloat D)` 接 `Ctc4`。
`['Aliq']` 的 `createTimedTickingBuff` 补 `onAddActions` /
`onRemoveActions`，用 `MVSPDPCT` +
`negativeFloat(getAbilityDataAsFloat B)` 接 `liq2`、
`ATKSPD` + `negativeFloat(getAbilityDataAsFloat C)` 接 `liq3`。
每个 stat buff 经 `addNonStackingStatBuff(getBuffedUnit, ...)` 挂载、
`storeValueLocally` 保存，并由 `removeNonStackingStatBuff` 配
`getStoredNonStackingStatBuffByKey` 成对移除；`stackingKey` 用
`getAllowStackingKey`，数值一律经数据回调读取。
`[取舍]` `negativeFloat` 把因素取负后作为 `ATKSPD` / `MVSPDPCT`
的值属本项目可表达口径；同一施法对多个单位 iterate 时
`storeValueLocally` 的键按 `castId` 组合，沿用既有批次口径，
不声称与原版逐帧一致。`liq4 修理允许`、`ACbf` 的 `Ucs*` / `Nbf5`
与其余无既有形状的字段登记为边界。
三分台账 `112 + 212 + 90 = 414`、骨架计数 90 与表现绑定 52 / 302 不变；
不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为。

## 二十七、冰霜吐息的波与两条形状缺口（2027-01-01）

`openspec/changes/2027-01-01-breath-of-frost-wave-and-repair-boundaries`
承接 `2027-01-01-slow-factor-shared-entries`，按「配置已用 `dataField`」
口径复算剩余 265 行 / 110 个 code。在 Debian 13 VM 上以 1.27a 正版资产
只读复核：`ACbf`（Breath of Frost (Creep)）的
`Ucs1(A,伤害)` / `Ucs2(B,最大伤害)` / `Ucs3(C,距离)` /
`Ucs4(D,最终区域)` / `Nbf5(E,每秒伤害)`，
`DataA1=50` / `DataB1=99999` / `DataC1=800` / `DataD1=150` /
`DataE1=7`，`Area1=150`、`Rng1=700`、`Dur1=5` / `HeroDur1=5`、
`BuffID1=BCbf`；`Aliq`（Liquid Fire）的 `liq4(D,修理允许)` 为
`bool`、`DataD1=0`，`targs1=structure,enemy,neutral`。

本批不新增 Java 形状：`['ACbf']` 保留第一段
`iterateUnitsInRangeOfLocationMatchingCondition(getTargetedLocation,
getAbilityArea)`，并补第二段以
`createLocationFromOffset(origin=getTargetedLocation,
dist=getAbilityDataAsFloat C, angle=getAngleBetweenLocations(
origin=getUnitLocation(getCastingUnit), target=getTargetedLocation))`
接 `Ucs3`、`range=getAbilityDataAsFloat D` 接 `Ucs4`；
两段 `iterationActions` 都在既有
`damageTarget(getAbilityDataAsFloat A)` 之后追加
`createTimedTickingBuff(getFirstBuffId, getAbilityDuration)` +
`addBuff(getEnumUnit, getLastCreatedBuff)`，其 `periodicExecute` 用
`damageTarget(getAbilityDataAsFloat E)` 接 `Nbf5`。
`[取舍]` 起点区域 + 偏移终点区域两段表达「波」属本项目可表达口径，
不声称与原版锥形扩散逐帧一致。

两条边界由此从笼统描述推进为精确形状缺口：
`Ucs2(B,最大伤害)` 的 99999 是技能总伤害上限，既有
`getTotalDamageDealt` 读的是 `ABAttackPreDamageListener` 的
`TOTALDAMAGEDEALT+castId` 单次攻击伤害结果，不是技能级累计量，
需要「按 `castId` 累计本次施法结算值并与 `DataB` 比较」的
累计伤害上限形状；`liq4(D,修理允许)` 需要让被燃烧建筑不可被修理，
既有 `disableWorkerAbilities` / `enableWorkerAbilities` 只作用于
单位自身的采集 / 建造 / 修理能力（变形语义），
`CAbilityRepair.innerCheckCanTarget` 只经
`target.canBeTargetedBy(...)` 与 `isConstructing()` 判定，
`addTargetAllowed` / `removeTargetAllowed` 改的是 level data 的
全局目标允许列表，需要 `CAbilityRepair` 目标检查可读取的
「禁止被修理」状态与对应 abilitybuilder 成对挂 / 移除动作。
本批不把这两条冒充已接线、不把近似口径伪装成完整行为。
三分台账 `112 + 212 + 90 = 414`、骨架计数 90 与表现绑定 52 / 302 不变；
不凭技能名猜列、不发明数值、不声称与原版逐帧一致。

## 二十八、狂热每秒伤害与云雾速度调整（2027-01-01）

`openspec/changes/2027-01-01-unholy-frenzy-dot-and-cloud-fog-adjustments`
承接 `2027-01-01-breath-of-frost-wave-and-repair-boundaries`，
按「配置已用 `dataField`」口径复算剩余 262 行 / 110 个 code：
`channelAbilities.json` 的 `Auhf`（Unholy Frenzy）只剩
`Uhf2(B,每秒伤害)`、`Aclf`（Cloud of Fog）只剩
`Nsi3(C,移动速度调整)` / `Nsi4(D,攻击速度调整)`。
在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`Auhf` 的 `DataA1=0.75`（`Uhf1` 攻速奖励，已接）/ `DataB1=4`，
`Dur1=45` / `HeroDur1=45`，`BuffID1=BUhf`；
`Aclf` 的 `DataC1=0` / `DataD1=0`，`Dur1=30` / `HeroDur1=30`，
`BuffID1=Bclf`。

本批不新增 Java 形状：`Auhf` 的
`createTimedBuff(getFirstBuffId, getAbilityDuration)` 换成同槽兼容的
`createTimedTickingBuff`，保留 `onAddActions` 的 `ATKSPD` +
`getAbilityDataAsFloat A` stat buff 组与 `onRemoveActions`，
只补 `onTickActions`：`periodicExecute(delaySeconds=rawFloat 1,
unique=unholyFrenzyDot)` 配
`damageTarget(source=getBuffCastingUnit, target=getBuffedUnit,
damageType=MAGIC, damage=getAbilityDataAsFloat B)` 接 `Uhf2`。
`Aclf` 的既有失误几率 `createAttackPreDamageListener` /
`addAttackPreDamageListener` 与 `onRemoveActions` 不变，
在 `onAddActions` / `onRemoveActions` 补两组
`createNonStackingStatBuff` + `addNonStackingStatBuff(getBuffedUnit, ...)` +
`storeValueLocally` 与 `removeNonStackingStatBuff` 成对动作：
`MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat C)` 接 `Nsi3`、
`ATKSPD` + `negativeFloat(getAbilityDataAsFloat D)` 接 `Nsi4`，
`stackingKey` 用 `getAllowStackingKey`。
`[取舍]` `Aclf` 的 `DataC1` / `DataD1` 均为 0，接线后该资产版本下
无数值变化；`negativeFloat` 把调整值取负后作为 `ATKSPD` /
`MVSPDPCT` 的值属本项目可表达口径；`periodicExecute` 的每秒间隔
是引擎固定 tick 口径，不是资产时长，不声称与原版逐帧一致。
`liq4` / `Ucs2` 的形状缺口与其余无既有形状的字段仍登记为边界。
三分台账 `112 + 212 + 90 = 414`、骨架计数 90 与表现绑定 52 / 302 不变；
不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为。

## 二十九、地震与防御的速度因素（2027-01-01）

`openspec/changes/2027-01-01-earthquake-and-defend-speed-factors`
承接 `2027-01-01-unholy-frenzy-dot-and-cloud-fog-adjustments`，
按「配置已用 `dataField`」口径复算剩余 259 行 / 109 个 code，
在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`AOeq`（Farseer - Earthquake）的 `Oeq1(A,效果延迟)` /
`Oeq2(B,每秒对建筑的伤害)` / `Oeq3(C,单位降速(%))` /
`Oeq4(D,最终区域)`，`DataA1=0.5` / `DataB1=50` /
`DataC1=0.75` / `DataD1=250`，`Area1=250`、`Rng1=1000`、
`Dur1=25` / `HeroDur1=20`、`BuffID1=BOeq,BOea`、`EfctID1=XOeq`；
`AIdd`（Defend (Item)）的 `Def3(C,移动速度因素)` /
`Def4(D,攻击速度因素)`，`DataC1=0` / `DataD1=0`。

本批不新增 Java 形状：`AOeq` 的 `periodicExecute.delaySeconds`
由 `rawFloat 1` 换成 `getAbilityDataAsFloat A` 接 `Oeq1`，
并在 `iterationActions` 的 `damageTarget(getAbilityDataAsFloat B)`
之后追加 `createTimedBuff(getFirstBuffId, getAbilityDuration)` +
`addBuff(getEnumUnit, getLastCreatedBuff)`，
其 `onAddActions` / `onRemoveActions` 用 `MVSPDPCT` +
`negativeFloat(getAbilityDataAsFloat C)` 接 `Oeq3`。
`AIdd` 保持三个伤害修改 / 偏转监听器不变，按
`generalPassives.json` 的 `AUts` 先例在 `onAddAbility` /
`onRemoveAbility` 补两组 `createNonStackingStatBuff` +
`addNonStackingStatBuff(getCastingUnit, ...)` + `storeValueLocally`
与 `removeNonStackingStatBuff` 成对动作：
`MVSPDPCT` + `negativeFloat(getAbilityDataAsFloat C)` 接 `Def3`、
`ATKSPD` + `negativeFloat(getAbilityDataAsFloat D)` 接 `Def4`。
`[取舍]` `AIdd` 的 `DataC1` / `DataD1` 均为 0，接线后该资产版本下
无数值变化；`AOeq` 减速 buff 用 `getAbilityDuration` 作为时长、
`negativeFloat` 把降速百分比取负后作为 `MVSPDPCT` 的值
属本项目可表达口径，不声称与原版逐帧一致。
`Oeq4(D,最终区域)` 缺对应「距离」列、需波机制接缝，
`Ncr5` / `Ncr6` 标注「仅限信息面板」，
`liq4` / `Ucs2` 的形状缺口与其余无既有形状的字段仍登记为边界。
三分台账 `112 + 212 + 90 = 414`、骨架计数 90 与表现绑定 52 / 302 不变；
不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为。

## 三十、openwar3 分派层总纲与注册表契约（2027-01-01）

`openspec/changes/2027-01-01-openwar3-ability-dispatch-module` 作为总 change，
把 openwar3 的「逐 code 语义注册表 + `SpellApi` 五组通用原语 +
`applySpellEffect` 统一分派入口」映射到本项目：
`Units\AbilityMetaData.slk` 的 `useSpecific` 语义列与
`audit-abilities` 的 414 code 台账、abilitybuilder 的
action / callback / condition 词汇、`CAbilityData.getAbilityType` 按
base `code` 查 `codeToAbilityTypeDefinition`。
不改三路注册语义、不复制 TS 源码、不引入新框架。
总 change 派生 5 个按原语组划分、配置分区不相交的子 change，
完成判据是分派层对齐（派生清单全部完成并同步主规格），
不以语义行缺口清单行数清零为主判据。
派生清单第 1 项 `2027-01-01-dispatch-registry-entry` 新增
`AbilityDispatchRegistryContractTest`：遍历 33 个
`abilityBehaviors` 文件经 `AbilityBuilderGsonBuilder.create()` 解析，
断言 174 条目 / 302 个去重 id 且无重复 id，
解析代表性 action / float callback / condition 形状验证通用原语已注册，
并静态断言 `CAbilityData.java` 含 `readSLKTag("code")` 与
`codeToAbilityTypeDefinition.get(code)`。
`[取舍]` 静态文本断言只固化分派键形态，不改生产代码，
不把注册覆盖当成行为完成、不声称与原版或 openwar3 逐帧一致。
三分台账 `112 + 205 + 97 = 414`、骨架计数 90 与表现绑定 52 / 302 不变。

## 三十一、魔法免疫与变形免疫的数值门控（2027-01-01）

`openspec/changes/2027-01-01-dispatch-numeric-and-effect-primitives`
是 `2027-01-01-openwar3-ability-dispatch-module` 派生清单第 2 项，
把 openwar3 `SpellApi` 的等级数值助手与效果原语映射到本项目
`getAbilityDataAsFloat` / `getAbilityDataAsBoolean` /
`multiplyDamageTakenMultiplier` 等既有形状。
在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`Amim`（Magic Immunity）的 `mim1(A,魔法伤害因素)` `DataA1=0`，
`Aeth`（Ghost (Visible)）的 `Eth1(A,变形免疫)` `bool` `DataA1=1`。
`Amim` 补 `createDamageTakenModificationListener` +
`multiplyDamageTakenMultiplier(getAbilityDataAsFloat A)` 的
魔法 / 法术伤害倍率门控与成对移除；
`Aeth` 的 `MORPH_IMMUNE` 挂载条件改为
`and(bool(getAbilityDataAsBoolean A), bool(getAbilityDataAsBoolean B))`，
保留 `Eth2` 既有口径。`[取舍]` `and` 组合属本项目可表达口径，
不声称与原版逐帧一致。三分台账 `112 + 205 + 97 = 414`、
骨架计数 90 与表现绑定 52 / 302 不变；
不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为。

## 三十二、Mana Flare 的周期间隔与最大伤害（2027-01-01）

`openspec/changes/2027-01-01-dispatch-damage-effect-primitives`
是 `2027-01-01-openwar3-ability-dispatch-module` 派生清单第 3 项，
把 openwar3 `SpellApi` 的效果原语映射到本项目
`damageTarget` / `fMin` / `isUnitHero` / `getAbilityDataAsFloat` 形状。
在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`Amfl`（Mana Flare）的 `mfl3(C,单位-最大伤害)=90`、
`mfl4(D,英雄-最大伤害)=50`、`mfl5(E,伤害魔法施放时间间隔)=12`，
`DataA1=3`（`mfl1`，既有配置已用）、`Area1=750`、`Dur1=30`。
本批把 `periodicExecute.delaySeconds` 由 `getAbilityCastTime`
换成 `getAbilityDataAsFloat E` 接 `mfl5`，并把
`iterationActions` 的单个 `damageTarget` 改为
`if(isUnitHero(getEnumUnit))` 分支：英雄分支
`fMin(DataA, DataD)` 接 `mfl4`、单位分支 `fMin(DataA, DataC)`
接 `mfl3`，伤害源 / 目标 / 类型不变。
`[取舍]` `fMin` 把最大伤害上限夹到既有 `mfl1` 伤害值上，
`mfl2` 与 `mfl6` 按数据纪律登记边界，不声称与原版逐帧一致。
三分台账 `112 + 205 + 97 = 414`、骨架计数 90 与表现绑定 52 / 302 不变；
不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为。

## 三十三、Stasis Trap 的激活延迟与范围眩晕（2027-01-01）

`openspec/changes/2027-01-01-dispatch-state-and-control-primitives`
是 `2027-01-01-openwar3-ability-dispatch-module` 派生清单第 4 项，
把 openwar3 `SpellApi` 的 `applyBuff` / stun / `unitsInArea`
原语映射到本项目 `createTimedBuff` 的 `onExpireActions`、
`addStunBuff` 与范围迭代形状。
在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`Asta`（Stasis Trap）的 `Sta1(A,激活延迟)=10`、
`Sta2(B,侦察范围)=250`、`Sta3(C,爆炸范围)=400`、
`Sta4(D,眩晕持续时间)=6`，`UnitID1=otot`、`BuffID1=Bsta`。
`summonedWards.json` 的 `['Aeye','Ahwd','Asta','ANto']`
按 code 分发拆为 `['Aeye','Ahwd','ANto']` 与 `['Asta']`，
后者以 `storeValueLocally(trapLoc)` 保存位置，
`createTimedBuff(duration=getAbilityDataAsFloat A)` 的
`onExpireActions` 保留既有 `createTimedLifeBuff` /
`createUnit` / `addBuff`，并追加
`iterateUnitsInRangeOfLocationMatchingCondition(
range=getAbilityDataAsFloat C)` 配
`addStunBuff(duration=getAbilityDataAsFloat D)`。
`[取舍]` 以施法者 timed buff 到期触发陷阱激活、
`Bsta` 同时用于延迟与眩晕标记属本项目可表达口径；
`Sta2(B,侦察范围)` 需视野修饰形状，登记边界，
不声称与原版逐帧一致。
三分台账 `112 + 205 + 97 = 414`、骨架计数 90 与表现绑定 52 / 302 不变；
不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为。

## 三十四、Inferno 的落地范围伤害（2027-01-01）

`openspec/changes/2027-01-01-dispatch-composite-and-summon-primitives`
是 `2027-01-01-openwar3-ability-dispatch-module` 派生清单第 5 项，
把 openwar3 `SpellApi` 的 `requestSummon` / `unitsInArea` /
`spellDamage` 复合机制原语映射到本项目
`createTimedLifeBuff` + `createUnit` 召唤链与
`iterateUnitsInRangeOfLocationMatchingCondition` + `damageTarget`。
在 Debian 13 VM 上以 1.27a 正版资产只读复核：
`ANin`（Inferno）/ `AUin`（Dreadlord - Inferno）的
`Uin1(A,伤害)` `DataA1=50`，`Area1=250`、`Rng1=900`、
`UnitID1=ninf`、`BuffID1=BNin`；两者同字母同义，
可在共享条目内按字母接线。
`complexSummons.json` 的 `['ANin','AUin']` 保留既有
`createTimedLifeBuff` / `createUnit` / `addBuff` 三动作，
在 `onEndCasting` 追加
`iterateUnitsInRangeOfLocationMatchingCondition(
location=getTargetedLocation, range=getAbilityArea)` 配
`damageTarget(damage=getAbilityDataAsFloat A)`。
`[取舍]` 以落地点范围伤害表达 `Uin1`、不引入碰撞延迟
与召唤额外数值属本项目可表达口径；
`ANdo Ndo1(A,每秒伤害)` 需持续伤害 tick 形状与单测口径放宽，
登记边界，不声称与原版逐帧一致。
三分台账 `112 + 205 + 97 = 414`、骨架计数 90 与表现绑定 52 / 302 不变；
不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为。

## 三十五、三档电脑 AI 的只读难度档位（2027-01-01）

`openspec/changes/2027-01-01-melee-ai-difficulty-profile` 是
`2027-01-01-openwar3-melee-ai-module` 派生清单第 1 项。
openwar3 只读取证（`openwar3/docs/melee-ai.md:243`）给出三档
电脑的难度分布：`MELEE_NEWBIE=1` / `NORMAL=2` / `INSANE=3`
（Easy / Normal / Insane），Easy 全在脚本（rank>1 升级、
第二/第三英雄、塔、tier-2/3 生产、开局 `Sleep(240)` 与
波间 `Sleep(60)`），Insane 全在引擎（双倍采集在 deposit 结算、
无视战争迷雾），Normal 是两者的缺席。
本批新增 `CMeleeAIDifficultyProfile` 只读顶层类型与契约单测，
按 `AIDifficulty` 给出 build / army / cast 周期 tick、
升级与英雄上限、防御延迟、迷雾门与采集倍率，
周期按 20 Hz 固定步长换算（`CAST_PERIOD=0.5` 为 10 tick）。
`[取舍]` 除 `CAST_PERIOD` 与 common.ai sleep 形态外，
档位数值按本项目口径与设计推断得出、登记 `[待核]`，
借鉴 `openwar3/src/ai/plus/profile.ts` 自述
「tuning 不是参考数据」的纪律；本批不改采集或迷雾结算，
不引入独立随机流、墙钟时间或线程调度，
不声称与 War3 三档电脑数值一致。
三分台账 `112 + 205 + 97 = 414`、骨架计数 90 与表现绑定
52 / 302 不变；不凭技能名猜列、不发明数值。

## 三十六、四族 AI 端口与命名策略表（2027-01-01）

`openspec/changes/2027-01-01-melee-ai-race-ports` 是
`2027-01-01-openwar3-melee-ai-module` 派生清单第 2 项。
openwar3 只读取证（`openwar3/src/ai/plus/races.ts:41`、`:175`）
给出 Computer+ 四族端口形态：一族一张带权重的命名策略表，
`PlusStrategy` 有 `tier` / `weight` / `expandAt` / `expandAgainAt`；
`:52` 与 `:58` 说明 AMAI 的形态是「每条策略自带扩张时钟」，
数值是 openwar3 自己的 tuning；`:794` 的 `rifles` 行给出
`weight: 26, expandAt: 240, expandAgainAt: 660` 可核验示例。
本项目 `CRace`（整数 id 与 `ordinal()`）由 `CRaceManager` 从资产装配。
本批新增 `CMeleeAIRacePort` 只读顶层类型与契约单测，
`forRace(CRace)` 按 `ordinal()` 用 `if-else` 返回四族端口
（`rifles` / `raiders` / `fiends` / `lore`），
扩张时钟按 20 Hz 固定步长换算，未知 ordinal 兜底为 human 端口。
`[取舍]` 权重与时钟除可核验示例与 AMAI 形态叙述外
按本项目 tuning 得出、标 `[待核]`，
端口只读、不下命令、不改采集或结算，
不引入独立随机流、墙钟时间或线程调度。
三分台账 `112 + 205 + 97 = 414`、骨架计数 90 与表现绑定
52 / 302 不变；不凭技能名猜列、不发明数值。

## 三十七、三 pass 决策分层与瞄准层级（2027-01-01）

`openspec/changes/2027-01-01-melee-ai-decision-layers` 是
`2027-01-01-openwar3-melee-ai-module` 派生清单第 3 项。
openwar3 只读取证：`openwar3/src/ai/casting.ts:44` 的
`CAST_PERIOD=0.5` 给出施法 chooser 的独立半秒时钟
（旁有 2s build pass 与 1s attack pass），`:75` 的
`NEAR_DEATH=0.5` 与 AoE「至少 2 到 3 单位」门槛；
`openwar3/src/ai/plus/targeting.ts` 给出「一条
kill-priority ladder 两个 caller、难度决定瞄准质量、
不追健康英雄」形态，`plus/profile.ts` 的
`castTargeting`（naive/sound/expert）给出层级映射。
本批新增 `CMeleeAIDecision` 只读顶层类型与契约单测：
持有 `CMeleeAIDifficultyProfile`，用整数模运算给出
build / army / cast 三 pass 的 20 Hz tick 周期门，
按难度返回 naive / sound / expert 瞄准层级与
AoE 保守门槛。`[取舍]` 本批只做周期门与层级读数、
不下命令、不改 `CSimulation.update()`；
`CAST_PERIOD=0.5` 由档位的 10 tick 承载，
随机数仍用 `simulation.getSeededRandom()`，
不复制 openwar3 的独立 Park–Miller 流，
层级与门槛标 `[待核]`，不声称与原版逐帧一致。
三分台账 `112 + 205 + 97 = 414`、骨架计数 90 与表现绑定
52 / 302 不变；不凭技能名猜列、不发明数值。

## 三十八、AI 玩家控制器与电脑槽位启动链（2027-01-01）

`openspec/changes/2027-01-01-melee-ai-player-state` 是
`2027-01-01-openwar3-melee-ai-module` 派生清单第 4 项。
openwar3 只读取证（`openwar3/docs/melee-ai.md:548`、
`openwar3/src/ai/aiPlayer.ts:246`、`:64`）给出
authority 侧驱动、决策经与人类同一命令门、
AI 不碰世界随机流的口径；本项目
`JassAIEnvironment.startComputerPlayers()` / `startAI()`
已有按槽位去重的 JASS AI 线程队列，
`CSimulation.getSeededRandom()` 与 20 Hz `update()` 为确定性底座。
本批新增 `CMeleeAIPlayer` 顶层类型（组合三档档位、
四族端口与决策分层，`onTick` 按周期门累计决策计数、
接受播种随机流但不抽取），并在 `JassAIEnvironment.startAI(...)`
去重成功后按槽位登记控制器、提供只读诊断 getter。
`CMeleeAIPlayerStartupContractTest` 覆盖电脑槽位登记、
难度 / 端口 / 决策读数、去重、确定性序列与
「播种随机流未被推进」断言。
`[取舍]` 槽位种族由资产装配，本批按 human 端口兜底；
Java 控制器与 JASS AI 线程共存、不下命令，
完整 `Command` 门接入与 `CSimulation.update()` 驱动
登记为后续边界；不引入独立随机流、墙钟或线程调度，
不声称与 openwar3 或原版玩法一致。
三分台账 `112 + 205 + 97 = 414`、骨架计数 90 与表现绑定
52 / 302 不变；不凭技能名猜列、不发明数值。

## 三十九、联机电脑槽位与共用可用性门（2027-01-01）

`openspec/changes/2027-01-01-melee-ai-lan-slots` 是
`2027-01-01-openwar3-melee-ai-module` 派生清单第 5 项。
openwar3 只读取证（`openwar3/docs/melee-ai.md:398`、
`:243`、`:548`）给出：槽位由地图 `MeleeStartingAI` 发牌，
只保留 `PLAYER_SLOT_STATE_PLAYING` 且 `MAP_CONTROL_COMPUTER`，
大厅拥有三档难度与 match seed；AI 与人类共用
ownership/cost/tech/food 判定门。
本项目 `CMapControl` / `CPlayerSlotState` / `CBasePlayer` /
`War3MapConfig` 与 `JassAIEnvironment.startComputerPlayers()`
的 `COMPUTER && PLAYING` 判定正是同一形态。
本批新增 `CMeleeAILanSlot` 只读顶层类型与契约单测：
`fromConfig(War3MapConfig, int)` 读取槽位状态、
难度未配置按 NORMAL 兜底，`isEligible()` 给出
`COMPUTER && PLAYING` 的共用可用性门判据；
`CMeleeAILanSlotContractTest` 覆盖三档 × 槽位矩阵、
兜底、确定性与 USER / 非 PLAYING 槽位不可用。
`[取舍]` 这是 openwar3 地图发牌与共用门形态的只读判据，
不下命令、不改 `shared` / `server` 协议；
完整 `Command` 门接入与 `CSimulation.update()` 驱动、
Blizzard `.ai` 脚本策略与 Computer+ tuning 数值
按总 change 判据登记为后续边界，
不声称与 openwar3 或原版玩法逐帧一致。
三分台账 `112 + 205 + 97 = 414`、骨架计数 90 与表现绑定
52 / 302 不变；不凭技能名猜列、不发明数值。

## 四十、castId 取证与构造期缺省容错（2027-01-02）

`openspec/changes/archive/2027-01-02-abilitybuilder-cast-id-evidence`
给出 1.27a 资产的取证结论：`Units\AbilityData.slk` 的 95 列没有
order / castId 列，`Units\AbilityMetaData.slk` 的
`aord` / `aoru` / `aoro` / `aorf`（`type=orderString`，
`slk=Profile`）只定义 World Editor 字段、不存每个 code 的取值；
`Units\UnitAbilities.slk`、`Units\CommandStrings.txt`、
`UI\SoundInfo\AbilitySounds.slk` 与 `UI\TriggerData.txt`
均无 ability code → order 字符串映射表。
合法 order 名全集是
`core/src/.../simulation/orders/OrderIds.java` 的 715 个字段名
（Wurst / WaterKnight 权威列表），`UI\WorldEditStrings.txt`
的 289 个 `WESTRING_UNITORDER*_*` 键后缀是其 UI 提示子集。

把 `AbilityData.slk` 的 `comments` 尾部规范化后与
`OrderIds` 字段名精确匹配：167 个缺 `castId` 的 ids 中
69 个唯一命中（如 `AOeq` `Farseer - Earthquake` → `earthquake`、
`ANpa` `Parasite` → `parasite`、`Asta` `Stasis Trap` →
`stasistrap`），已按此补齐；其余 98 个（52 个仅子串模糊匹配、
46 个无对应，多为 `On Fire` / `Flag` / `Sell Item` 等占位或
物品能力）按数据纪律保持缺省、登记边界。
`CAbilityAbilityBuilderGenericActive` 与 4 个 `*Simple` 构造器
改为 `if (config.getCastId() != null)` 后才调用
`OrderIdUtils.getOrderId`，`CAbilityAbilityBuilderActiveToggle`
的 `unorderId` 对齐既有 null 判断先例；
`orderId` 是 `int` 字段，缺省时保持 Java 初值 0，
即 `OrderIdUtils.getOrderId` 对未知字符串的既有返回值。
`AbilityBuilderCastIdContractTest` 反射 `OrderIds` 字段名，
钉住 715 / 119 / 98 三个计数、69 个取证取值、6 处构造器形状
与未知 order 名返回 0。
`[取舍]` `Aatk` → `attack` / `Amov` → `move` 属通用命令 order，
其 `comments` 与字段名精确相等、可核验，但绑定后
`innerCheckCastOrderId` 可能命中通用命令；
98 个缺省能力不因此获得新的施法行为；
不凭技能名猜列、不发明数值、不声称与 1.27a 客户端内部
order 绑定逐条一致。三分台账 `112 + 212 + 90 = 414`、
骨架计数 90、`audit-abilities` 的 `behavior_ids=305` /
`todo=0` 与表现绑定 52 / 302 不变。

## 四十一、局域网裁判位与 AI 命令门（2027-01-02）

`openspec/changes/archive/2027-01-02-openwar3-lan-observer-melee-ai-module`
的总 change 派生 5 个串行子 change，按
`docs/references/UPSTREAM.md` 矩阵 T2 / T4 收口上一轮验收登记的
三个功能缺口：

- 裁判位 / 观战位：openwar3
  `src/net/lobbySetup.ts:92-97` 的 `ObserverSlot` / Observers bench、
  `:450` 的 `moveToObservers`、`src/rules/hosted.ts:60` 的
  `observerBase` 已实现。本项目 proto 与两侧枚举追加
  `OBSERVER = 6`，`PlayerSlotPane` 的 NameMenu 加第 6 项，
  `HostedGame` 增 `observerSessions` bench 并在
  `onStartGame` 给观战者发 `-1` 标记开局消息；
  `MenuUIAnon1103` 让观战者不连回合服务器、本地 20 Hz 推进。
- AI 下命令：openwar3 `src/ai/aiPlayer.ts:40-75` 的
  `AiHost.execute` 经 `RtsController.execute` 走与人类点击相同的
  ownership / cost / tech / food 门。本项目新增
  `CMeleeAICommandPort` 收敛到 `CPlayerUnitOrderExecutor`，
  `CSimulation.update()` 在 20 Hz 固定步长内驱动
  `CMeleeAIPlayer.tick`，army pass 下 `attack` / `move`、
  cast pass 对 `getBaseOrderId() != 0`（有 `castId` 取证结果）
  的 abilitybuilder 主动能力下施法命令。
- AI 用技能：119 个有 `castId` 的主动技能现在能被 AI 的
  cast pass 选中并经 `checkBeforeQueue` / `checkCanUse` 走与人类
  相同的门；98 个缺省能力本就无施法命令、不会被施放。
- `[取舍]` openwar3 的观战 HUD、`.ai` 脚本 build array 与
  `AiCaster` 属表现层与策略层，本批不复制；build pass 保持
  决策计数、训练 / 升级命令登记边界；
  `MapListContainer` 的滚动条既有 UI 限制导致 GUI 未能在地图列表
  滚到 `(2)EchoIsles.w3x`，由内容副本冒烟与协议层端到端测试
  补足证据，不虚构 GUI 槽位设置通过结论。
  20 Hz 锁步、播种随机流、渲染线程状态所有权不变，
  不凭技能名猜列、不发明数值。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [加载测试地图](../getting-started/run-a-map.md)
- Reference → [版本支持矩阵](../reference/supported-versions.md)
- Explanation → [游戏业务逻辑架构](game-logic-architecture.md)
