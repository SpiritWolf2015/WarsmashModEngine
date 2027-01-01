# Proposal

## Why

`2027-01-01-poison-stacking-key-shape` 用叠加键形状闭合了四个毒法球 code 的
`Poi4` / `Spo4`，并把 `ANpa` 的 `Poi4` 与「`stackFlags` 的按攻击者叠加」
完整行为登记为边界。按「配置已用 `dataField`」口径复算，剩余
274 行 / 112 个 code 中 `complexSummons.json` 的 `ANpa` 只剩
`Poi1(A,每秒伤害)` / `Poi2(B,攻击速度因素)` / `Poi3(C,移动速度因素)` /
`Poi4(D,叠加类型)` 四条确认语义行；既有 `ANpa` 条目在 `onEndCasting`
直接 `createTimedLifeBuff` + `for(getAbilityDataAsInteger E)` 创建
`getAbilityUnitId` 单位，是「施法即召唤」的近似，既没有毒伤害与减速，
也没有由叠加类型驱动的死亡召唤。
在 VM 上以 1.27a `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` /
`UI\WorldEditStrings.txt` 复核：`ANpa` 的 `comments=Parasite`，
`DataA1=5`（每秒伤害）/ `DataB1=0`（攻击速度因素）/
`DataC1=0`（移动速度因素）/ `DataD1=8`（叠加类型）/ `DataE1=1`
（`Npa5` 召唤单位计算），`UnitID1=ncfs`，`BuffID1=BNpa,BNpm`，
`Dur1=30`，`Cast1=90`，`targs1=air,ground,enemy,organic,neutral,nonhero`；
`Poi4` 的 `type=stackFlags`、`useSpecific` 含 `ANpa`。
`WESTRING_UE_STACKFLAGS_KILLUNIT`（杀死单位）对应位序 8，
与 `ANpa` 的 `DataD1=8` 一致，说明该位的完整行为是
「宿主死亡后召唤寄生虫」而非施法即召唤。
`AbilityBuilderGsonBuilder` 已注册 `createTimedTickingBuff` /
`periodicExecute` / `createNonStackingStatBuff` / `negativeFloat` /
`createDeathReplacementEffect` / `addDeathReplacementEffect` /
`removeDeathReplacementEffect` / `getStoredDeathReplacementByKey` /
`getDyingUnit` / `getAbilityUnitId` / `getPlayerId` / `getOwnerOfUnit` /
`getBuffCastingUnit` / `createTimedLifeBuff` / `getSecondBuffId` /
`for` / `if` / `bool` / `getAbilityDataAsFloat` / `getAbilityDataAsInteger`；
只缺「按 `stackFlags` 位判定」的条件形状。
因此本批补一个最小 `ABCondition` 顶层类型，把 `Poi4` 的
`KILLUNIT` 位作为死亡召唤门控，并用既有 ticking buff 与非叠加属性
buff 形状接 `Poi1`~`Poi3`，使 `ANpa` 的四条语义行一起闭合、
该 code 从缺口清单消失。`stackFlags` 的「按攻击者叠加」、
毒 dot 的「非致命」与不可驱散仍按数据纪律登记为边界。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 新增一个 `ABCondition` 顶层类型 `ABConditionIsStackingFlagSet`
  （独占 `.java` 文件），在 `AbilityBuilderGsonBuilder.registerConditions`
  注册 `isStackingFlagSet`：`evaluate` 用 `ABIntegerCallback flags`
  读 `getAbilityDataAsInteger D`，按 `flag` 字符串的位判定
  `(flags & bit) != 0`；位序与已归档叠加键形状同口径
  （`DAMAGE=1` / `MOVEMENT=2` / `ATTACKRATE=4` / `KILLUNIT=8`），
  用 `if-else` 表达，不新增既有仿真类的字段或方法。
- 在独占的 `complexSummons.json` 内把 `ANpa` 条目改成
  `createTimedTickingBuff(getFirstBuffId, getAbilityDuration)`：
  `onTickActions` 用 `periodicExecute` + `damageTarget` 接 `Poi1`；
  `onAddActions` 用既有非叠加属性 buff 形状接 `Poi2` / `Poi3`，
  `stackingKey` 沿用已归档的 `getStackingKeyFromAbilityData(dataField D)`，
  并挂 `createDeathReplacementEffect` / `addDeathReplacementEffect`：
  死亡动作以 `isStackingFlagSet(flags=getAbilityDataAsInteger D,
  flag KILLUNIT)` 门控，`for(getAbilityDataAsInteger E)` 次
  创建 `getAbilityUnitId` 单位（玩家取 `getBuffCastingUnit` 的所有者、
  位置取 `getDyingUnit`），并挂 `createTimedLifeBuff(getSecondBuffId,
  getAbilityCastTime, explode false)`；
  `onRemoveActions` 成对移除 stat buff 与死亡替代监听器。
- 新增 `IsStackingFlagSetContractTest` 覆盖注册契约与
  位命中 / 未命中 / 组合位 / 标签位序分支，并同步
  `ComplexSummonsConfigurationTest` 的形状断言与「无硬编码时长」口径；
  沿用里程碑 D4 验收链（含覆盖率与变更行门禁）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  `complexSummons.json` 语义行缺口清单；其余无既有形状的语义字段
  与「按攻击者叠加」完整行为按数据纪律登记为剩余边界。
- 本 change 不动共享行、门禁 / CI / AOT 元数据 / 依赖版本线，
  不启用 `abilities_main`，不改骨架计数口径，不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `parasite-killunit-behavior`: Parasite 由 `stackFlags` 的
  `KILLUNIT` 位门控死亡召唤、并用既有 ticking buff 与非叠加属性 buff
  形状表达毒伤害与减速列的确定性接线判据、独占文件集合与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载本批接线契约。 -->

## Impact

- 触及 simulation / 锁步确定性：只新增一个只读 `localStore` 的条件
  与其注册行，改 `abilityBehaviors` 声明式配置与解析契约单测；
  不新增方法 / 字段到既有仿真类，不改 `CUnit` 的 buff 合并或
  死亡替代分发链路，不改 20 Hz 固定步长与渲染线程状态所有权，
  不引入未播种 RNG、墙钟时间或线程调度。
- 支持的 War3 资产版本：语义来源为 1.27a `Units\AbilityMetaData.slk` /
  `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`，不假设 1.33+ 模型格式或 Lua。
- 许可与来源边界：openwar3 为 MIT 只读参考（`AGENTS.md:144` 的
  "Warsmash: study, don't lift"），本项目 AGPL-3.0 下不搬运 TS 源码、
  不引入新依赖；其 docs 结论标 `[待核]`。
- 冻结边界：不新增 `tools/checks/check_*.py`、不改 `check_all.py` 自动发现与
  16 项门禁数量 / 8 评审维度 / CI 步骤 / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线；资产 SLK、临时 ini 与运行日志不入库；
  远端同步仍归程序员手动。
