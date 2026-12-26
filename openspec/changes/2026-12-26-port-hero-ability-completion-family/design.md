# Design

## Context

`warsmash.py audit-abilities --asset-codes /tmp/alias_code.tsv` 在「建筑 / 单位能力」族归档后给出
3 个 todo code，全部是 `hero=1` 的英雄技能，构成本族全部输入：

| code | `AbilityMetaData` 语义行 | `AbilityData` 数值 |
|---|---|---|
| `AUfa` / `AUfu` | `Ufa1` 装甲持续时间(A)、`Ufa2` 装甲奖励(B) | A=45、B=3、`BUfa`、Dur1=5 |
| `ANso` | `Nso1` 攻击数量(A)、`Nso2` 攻击持续时间(B)、`Nso3` 攻击减少(C)、`Nso4` 移速减少(D)、`Nso5` 攻速减少(E) | A=7.14、B=1、C=0.5、`BNso`、Dur1=14 / HeroDur1=6 |

本项目已有 `createTimedBuff` + `addBuff`、`addDefenseBonus` / `removeDefenseBonus`（`dataDrivenPassives.json`
已用）、`createTimedTickingBuff` + `periodicExecute`，因此不需要新的 Java 基建。
`AbilityBuilderParserUtil.loadAbilityBuilderFiles()` 遍历 `new File("abilityBehaviors")` 下所有文件，
新增配置无需改 `CAbilityData` 注册代码。

## Goals / Non-Goals

**Goals:**

- 用现有 abilitybuilder 模板按确认语义为 3 个英雄技能接上由 SLK 数值驱动的行为，audit todo 清零。
- 补解析契约单测，并沿用 VM 全量同步 + 真红/真绿 + 整链 + native 冒烟的验收链。

**Non-Goals:**

- 不重造英雄技能系统，不改 `CSimulation` 核心；不改 `CAbilityData.getAbilityType()` 语义。
- 不做近似接线冒充完整行为；自动施法开关、攻速/移速减少与攻击数量的精确结算留「精度对齐收尾」族。
- 不新增 `tools/checks/check_*.py`、不改冻结门禁数量。

## Decisions

### D1 字段语义以 AbilityMetaData + WorldEditStrings 为准

沿用前几族口径：`useSpecific` 给出字段行适用的 code，`data` 给出 Data 列索引，`displayName` 经
`WorldEditStrings.txt` 得到本地化名；再交叉 `AbilityData.csv` 的实际数值。接线只使用能确认语义的字段。

### D2 Frost Armor 复用限时 buff + 防御奖励模板

`AUfa` / `AUfu` 用 `NORMAL_UNITTARGET` + `createTimedBuff(buffId=getFirstBuffId,
duration=getAbilityDataAsFloat A)`（`Ufa1` 装甲持续时间），
`onAddActions` 挂 `addDefenseBonus(defenseValue=getAbilityDataAsFloat B)`（`Ufa2` 装甲奖励）、
`onRemoveActions` 挂 `removeDefenseBonus` 对称撤销，再 `addBuff` 到 `getAbilityTargetedUnit`。
`AUfu` 的自动施法开关未复刻，按 `AUfa` 同形状接线。

### D3 Soul Burn 复用限时 buff 并如实留边界

`ANso` 的 `Nso1`～`Nso5` 分别是攻击数量、攻击持续时间、攻击减少、移速减少、攻速减少，
现有 abilitybuilder 没有把「攻击减少」表达成可撤销减益的形状，凭字段名把 `Nso1` 当成伤害会造成误读。
因此只用 `NORMAL_UNITTARGET` + `createTimedBuff(duration=getAbilityDuration)` + `addBuff` 接上由
`Dur1`/`HeroDur1` 驱动的限时状态，并把 `Nso1`～`Nso5` 的数值结算留「精度对齐收尾」族。

### D4 验收链

新增配置 → 单测断言解析与 id 集合 → 本机门禁与提交 → VM 全量同步 → `:core:test` 定向单测 +
真红/真绿 + `test --lite` / `build` / `verify --skip-build` → `play --mode native --loadfile`
（临时 ini 指向 1.27a 资产）→ 记录实测。纯配置变化沿用现有 native binary。

**已知边界（不冒充完整实现）**：Frost Armor 的减速攻击者特效与自动施法 AI、Soul Burn 的
攻击数量/持续时间/攻击减少/移速与攻速削减、英雄时长差异的精细化处理均未复刻。

## Risks / Trade-offs

- [JSON 配置语法错误在运行时才暴露] → 用 `AbilityBuilderParserUtil` 的解析器契约单测覆盖新增文件，并在 native 冒烟里观察启动日志。
- [字段语义误读导致数值错误] → 只接 `useSpecific` 已确认的字段行，其余留精度批次。
- [native 重编译耗时] → 仅在 Java 源码变化时重编译；纯 JSON 配置变化沿用现有 binary。

## Migration Plan

无数据或配置迁移。本族一批交付 3 个 code → 归档 change 并同步知识库文档，
之后进入 D5 的「精度对齐收尾」族。

## Architecture Principles Compliance

- **SRP**：配置、解析契约单测、文档各自独立，触及。
- **OCP**：以新增 `abilityBehaviors` 配置扩展注册，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：配置只经既有 abilitybuilder 链路生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
