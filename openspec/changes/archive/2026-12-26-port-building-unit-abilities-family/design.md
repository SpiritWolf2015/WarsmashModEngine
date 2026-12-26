# Design

## Context

`warsmash.py audit-abilities --asset-codes /tmp/alias_code.tsv` 在上一族归档后给出 59 个 todo code。按
1.27a `Units\AbilityMetaData.csv` 的 `useSpecific` 语义列、`Units\AbilityData.csv` 的 `item` / `hero` /
`Data*` 数值列与 `UI\WorldEditStrings.txt` 的本地化名，「建筑 / 单位能力」族占 56 个：

| 子族 | 判据 | 本项目等价物 | 现状 |
|---|---|---|---|
| 建筑/单位通用能力 | 无 `useSpecific` 语义行（`*bu` 建造、售卖/训练/运输、单位状态开关、On Fire 等） | `PASSIVE` 无动作占位注册（第十批与物品族既有口径） | 29 个 todo |
| 单位状态法术 | 有确认语义行且 `hero=0` 或 `item=1` 的单位/物品状态能力 | `PASSIVE_STATS`、`createTimedBuff`、`createTimedTickingBuff` + `periodicExecute`、`heal` / `damageTarget` | 27 个 todo |

另 3 个英雄技能（`AUfa` / `AUfu` Lich - Frost Armor、`ANso` Firelord - Soul Burn）留「英雄技能补完」族。
`AbilityBuilderParserUtil.loadAbilityBuilderFiles()` 遍历 `new File("abilityBehaviors")` 下所有文件并交给
`CAbilityDataAbilityBuilderFileListener` 注册 `codeToAbilityTypeDefinition`，因此新增配置无需改 Java 注册代码。

## Goals / Non-Goals

**Goals:**

- 用现有 abilitybuilder 模板按 `AbilityMetaData` 确认的字段语义，为单位状态法术接上由 SLK 数值驱动的行为。
- 对无语义行、形状未确认的建筑/单位通用能力做无动作 `PASSIVE` 占位注册，并明确其不是行为实现。
- 建立本族的可观测进度：每批 `audit-abilities` 记录 todo 下降，单测断言配置可解析。
- 沿用 VM 全量同步 + 真红/真绿 + 整链 + native 冒烟的验收链。

**Non-Goals:**

- 不重造单位能力系统，不改 `CSimulation` 核心；不改 `CAbilityData.getAbilityType()` 语义。
- 不在本 change 一次做完 56 个 code；按子族（通用能力 → 状态法术）分批。
- 不做近似接线冒充完整行为；字段语义未确认的 code 不读 Data 列、不凭技能名猜形状。
- 不新增 `tools/checks/check_*.py`、不改冻结门禁数量。

## Decisions

### D1 字段语义以 AbilityMetaData + WorldEditStrings 为准

沿用前几族的语义表口径：`useSpecific` 给出字段行适用的 code 列表，`data` 给出 Data 列索引
（1 = DataA），`displayName` 经 `WorldEditStrings.txt` 得到本地化名。例如 `Hea1` = 生命值取得(A)、
`Blo1` = 攻击速度增加(A)、`Cri1`/`Cri2` = 移速/攻速减少、`Ens1`～`Ens3` = 空军坠落/高度/近战范围、
`Ufa2` = 装甲奖励(B)、`Udp1`～`Udp5` = 生命魔法转换、`Dda1`～`Dda4` = 全体/部分伤害范围与数量。
接线只使用能确认语义的字段。

### D2 无语义行 code 用无动作占位注册

29 个建筑/单位通用能力没有 `useSpecific` 行，凭技能名猜 Data 列会重演「近似接线冒充完整行为」。
按第十批 `dataDrivenPassives.json` 与物品族 `itemAbilityActives.json` 的既有口径，
用一个 `PASSIVE` 条目声明这些 id、不带任何 action 列表；单测显式断言 `onAddAbility` /
`onEndCasting` 为空，把「有定义」与「有行为」区分开。

### D3 单位状态法术复用既有模板

有确认语义行的 code 按形状选择：`PASSIVE_STATS`（数值类）、`createTimedBuff` +
`addBuff`（限时状态）、`createTimedTickingBuff` + `periodicExecute`（周期结算）、
`iterateUnitsInRangeOfLocationMatchingCondition`（范围）。数值一律取 `getAbilityDataAsFloat`，
时长取 `getAbilityDuration`，范围取 `getAbilityArea`，无硬编码数值。

### D4 分批与验收

每批：新增/扩展 `abilityBehaviors` 配置 → 单测断言解析与 id 集合 → 本机门禁与提交 → VM 全量同步 →
`:core:test` 定向单测 + 真红/真绿 + `test --lite` / `build` / `verify --skip-build` →
必要时重编译 native binary 并跑 `play --mode native --loadfile`（临时 ini 指向 1.27a 资产）→ 记录实测。
纯配置变化沿用现有 native binary 并在验收记录里说明。

### D5 第一批建筑/单位通用能力的清单与边界

29 个 id：`ACsp` `AEbu` `AGbu` `AHbu` `AHer` `ANbu` `AObu` `AUbu` `Aalr` `Aami` `Aatk` `Aawa`
`Afih` `Afin` `Afiu` `Aloc` `Amed` `Amov` `Arbr` `Aret` `Arev` `Ashs` `Asid` `Aspi` `Asud`
`Atdp` `Atlp` `Atol` `Ault`。其中 6 个 `*bu` 建造类、`Aatk`/`Amov`/`AHer`/`Aloc` 等引擎内建开关、
`Asid`/`Asud`/`Aret`/`Arev` 售卖与重训、`Atdp`/`Atlp`/`Amed`/`Achd`(第二批) 运输装载、
`Afih`/`Afin`/`Afiu` 建筑燃烧、`Arbr`/`Aspi`/`Atol` 建筑状态。

**已知边界（不冒充完整实现）**：占位注册只保证 `CAbilityData.getAbilityType()` 命中、
命令卡不再是空壳；建造、售卖、训练、运输、单位无敌/蝗虫、视野、燃烧美术与英雄重训均不复刻，
不读取任何 Data 列。这些留「精度对齐收尾」族。

### D6 第二批单位状态法术的语义表与边界

按 D1/D3 口径核对 27 个 code。能纯配置接线且语义已确认的 9 个：

| code 组 | 元数据行 / 语义 | 接线形状 |
|---|---|---|
| `Anhe` | `Hea1` 生命值取得(A) | `NORMAL_UNITTARGET` + `heal(getAbilityDataAsFloat A)` |
| `ACtb` | `Ctb1` 伤害(A) | `NORMAL_UNITTARGET` + `damageTarget(A)` |
| `Ablo` | `Blo1` 攻击速度增加(A)、`Blo2` 移动速度增加(B) | `TEMPLATE` `PASSIVE_STATS` + `ATKSPD(A)` + `MVSPD(B)` |
| `Afzy` | `Blo1` 攻击速度增加(A)、`Blo3` 换算系数(C) | `PASSIVE_STATS` + `ATKSPD(A)` |
| `Aast` | `ast1` 生命回复因素(A)、`ast2` 魔法回复因素(B) | `PASSIVE_STATS` + `HPGEN(A)` + `MPGEN(B)` |
| `Achd` | `Chd1` 移动升级频率(A)、`Chd2` 攻击升级频率(B)、`Chd3` 召唤单位伤害(C) | `createTimedTickingBuff(getAbilityDuration)` + `periodicExecute(A)` + `damageTarget(C)` |
| `Aprg` | `Prg3` 召唤单位伤害(C)、`Prg1`/`Prg2` 升级频率 | 同周期形状，间隔取 `Prg1`(A) |
| `Aens` / `Aweb` | `Ens1` 坠落持续时间(A)、`Ens2` 高度(B)、`Ens3` 近战范围(C) | `createTimedBuff(getAbilityDuration)` + `addBuff` |

其余 18 个虽有语义行但缺可用形状，按 D2 口径做**无动作 `PASSIVE` 占位注册**，不读 Data 列：
`AAns`(`Ndt1`/`Ndt2`/`Ans5`/`Ans6` 收费与顺序 id)、`ACdv`/`Adev`(`Dev1` 野怪等级上限)、
`ANmr`(`Nmr1` 每秒魔法消耗)、`ANpr`/`ANsa`(`Nsa1`～`Nsa5` 建造类型与回复)、
`Aabs`(`abs1`/`abs2` 吸收上限)、`Aadm`(`Adm1`/`Adm2` 驱散)、`Acmg`(`Cmg2`/`Cmg3` 控制魔法)、
`Acri`(`Cri1`～`Cri3` 减益)、`Acyc`(`cyc1` 可驱散)、`Aesn`(`Esn1`～`Esn4` 视野)、
`Agra`(`gra1`～`gra5` 攻击索引)、`Ansp`(`Nsp1`～`Nsp3` 收费与侦察)、
`Aspb`(`spb1` 法术列表为逗号分隔)、`Aste`(`Udp1`～`Udp5` 生命魔法转换)、
`Auco`(`Dda1`～`Dda4`/`Uco5`/`Uco6` 不稳定化合物)、`Auns`(`Sal1`/`Sal2` 营救费用)。

**已知边界（不冒充完整实现）**：`PASSIVE_STATS` 把限时状态接成常驻数值 buff；
`Achd`/`Aprg` 的周期伤害近似为对 buff 单位结算，未复刻升级频率与暂停时长；
`Aens`/`Aweb` 的坠落/高度/近战范围、驱散、法术书、视野、营救与转换机制均未复刻；
18 个占位 code 只保证 `code` 有定义、命令卡不再是空壳。全部留「精度对齐收尾」族。
本族 56 个 code 至此全部有定义，audit 的 todo 由 59 降至 3（仅剩 `AUfa`/`AUfu`/`ANso`
三个英雄技能，属「英雄技能补完」族）。

## Risks / Trade-offs

- [JSON 配置语法错误在运行时才暴露] → 用 `AbilityBuilderParserUtil` 的解析器契约单测覆盖新增文件，并在 native 冒烟里观察启动日志。
- [占位注册被误读为行为实现] → 单测显式断言 action 列表为空，design 与本族 spec 都写明边界。
- [字段语义误读导致数值错误] → 只接 `useSpecific` 已确认的字段行，其余逐批核对。
- [native 重编译耗时] → 仅在 Java 源码变化时重编译；纯 JSON 配置变化沿用现有 binary。

## Migration Plan

无数据或配置迁移。顺序：本族第一批（通用能力占位）→ 第二批（状态法术）→
归档本 change 并同步知识库文档，之后进入 D5 的「英雄技能补完」族。

## Architecture Principles Compliance

- **SRP**：配置、解析契约单测、文档各自独立，触及。
- **OCP**：以新增 `abilityBehaviors` 配置扩展注册，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：配置只经既有 abilitybuilder 链路生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
