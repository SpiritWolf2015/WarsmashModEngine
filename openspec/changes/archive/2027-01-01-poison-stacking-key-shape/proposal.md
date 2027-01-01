# Proposal

## Why

`2027-01-01-soul-burn-stat-buff-wiring` 让 `ANso` 从缺口清单消失。
按「配置已用 `dataField`」口径复算，剩余 278 行 / 116 个 code 中
`unitAttackModifiers.json` 的 `Apoi` / `Apo2` / `Aven` / `Aspo` 四个 code
各只剩 `Poi4` / `Spo4`（`data=4`，叠加类型）一条边界；
`2026-12-31-poison-slow-stat-buff-wiring` 已把两个条目的
`Poi2` / `Poi3` / `Spo2` / `Spo3` 用既有非叠加属性 buff 形状接上，
但四处 `stackingKey` 一律是 `getAllowStackingKey`，没有读取叠加类型列。
在 VM 上以 1.27a `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` /
`UI\WorldEditStrings.txt` 复核：`Poi4` / `Spo4` 的 `type=stackFlags`，
`useSpecific` 含 `Apoi,Apo2,Aven,ACvs,ANpa` 与 `Aspo`；四个 code 的
`DataD1` 均为 1；四个本地化标签按文件顺序为
`WESTRING_UE_STACKFLAGS_DAMAGE`（伤害）/ `MOVEMENT`（移动）/
`ATTACKRATE`（攻击率）/ `KILLUNIT`（杀死单位），
对应 `stackFlags` 位序 1 / 2 / 4 / 8（`ANpa` 的 `DataD1=8`
与其「杀死单位后召唤」语义一致）。
既有 `NonStackingStatBuff` 用 `stackingKey` 决定同键 buff 是否叠加，
`ALLOW_STACKING_KEY` 允许叠加、固定键按同类最强值合并；
`ABCallbackGetAbilityDataAsInteger` 已给出从 `LEVELDATA` / `CURRENTLEVEL`
读 `dataField` 整数的先例。
因此本批补一个最小字符串回调形状：按 `dataField D` 的位标记
为对应的 `MVSPDPCT` / `ATKSPD` buff 选择叠加键，
使「只有伤害位为 1 时减速部分不叠加」成为可复算的声明式配置，
不发明资产数值、不改既有 buff 合并逻辑。
`ANpa` 的 `Poi4` 与其余无既有形状的语义字段按数据纪律登记为边界。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、D2 派生契约
与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 新增一个 `ABStringCallback` 顶层类型
  `ABCallbackGetStackingKeyFromAbilityData`（独占 `.java` 文件），
  在 `AbilityBuilderGsonBuilder.registerStringCallbacks` 注册
  `getStackingKeyFromAbilityData`：从 `LEVELDATA` / `CURRENTLEVEL`
  读 `dataField` 的整数值，按 `flag` 字符串对应的位判定，
  命中返回既有 `NonStackingStatBuff.ALLOW_STACKING_KEY`，
  否则返回 `nonStackingKey` 回调；不改 `CUnit` 的 buff 合并链路。
- 在独占的 `unitAttackModifiers.json` 内把两个毒球条目的四处
  `stackingKey(getAllowStackingKey)` 换成
  `stackingKey(getStackingKeyFromAbilityData, dataField D,
  flag MOVEMENT / ATTACKRATE, nonStackingKey rawString ...)`，
  其余毒伤害结构、stat buff 数值回调与成对移除动作不变。
- 新增 `StackingKeyFromAbilityDataContractTest` 覆盖注册契约与
  位命中 / 未命中 / 标签位序分支，并同步
  `UnitAttackModifierConfigurationTest` 的形状断言；
  沿用里程碑 D4 验收链（含覆盖率与变更行门禁）。
- 逐批只读复算三分台账、`audit-abilities` 口径、表现绑定计数与
  `unitAttackModifiers.json` 语义行缺口清单；`ANpa` 的 `Poi4`
  与其余无既有形状的语义字段按数据纪律登记为剩余边界。
- 本 change 不动共享行、门禁 / CI / AOT 元数据 / 依赖版本线，
  不启用 `abilities_main`，不改骨架计数口径，不新增 `tools/checks/check_*.py`。

## Capabilities

### New Capabilities

- `poison-stacking-key-shape`: 毒法球叠加类型列经最小字符串回调形状
  决定非叠加属性 buff 叠加键的确定性接线判据、独占文件集合与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载本批接线契约。 -->

## Impact

- 触及 simulation / 锁步确定性：只新增一个只读 `localStore` 的字符串回调
  与其注册行，改 `abilityBehaviors` 声明式配置与解析契约单测；
  不新增方法 / 字段到既有仿真类，不改 `CUnit.addNonStackingStatBuff`
  的合并口径，不改 20 Hz 固定步长与渲染线程状态所有权，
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
