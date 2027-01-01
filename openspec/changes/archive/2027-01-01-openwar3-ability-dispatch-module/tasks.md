# Tasks

## 1. 总纲与派生契约

- [x] 1.1 新建本总 change 四件套：proposal 引用已归档里程碑
  `2026-12-27-ability-completion-milestone`，design 声明分派层映射、
  派生契约、不相交文件分区与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 只读复算 414 code 三分台账、`audit-abilities` 口径、
  配置 id / 表现绑定计数与剩余语义行缺口清单，
  核对 `CAbilityData.getAbilityType` 的三路装配与
  `AbilityBuilderGsonBuilder` 的形状词汇分组。
- [x] 1.3 登记 5 个按 `SpellApi` 原语组划分的派生子 change、
  串行顺序、不相交配置 / 单测分区、完成判据与归档条件。

## 2. 派生清单（串行，完成后回写状态）

- [x] 2.1 `2027-01-01-dispatch-registry-entry`
  —— 统一分派入口与逐 code 注册表契约。
  分区：新增 `AbilityDispatchRegistryContractTest.java`，不改配置。
  状态：已完成并归档同步主规格；本地提交 hash：`9d1506d2` /
  `830efa04` / `82bc0eab` / 归档提交 `d6ca0b0f`，均未推送。
- [x] 2.2 `2027-01-01-dispatch-numeric-and-effect-primitives`
  —— 辅助数值 / 效果（伤害倍率）原语。
  分区：`generalPassives.json`（`Amim` / `Aeth`）。
  状态：已完成并归档同步主规格；本地提交 hash：`a2a7aa3e` /
  `3c2e09d5`，均未推送；缺口清单 255 行 / 109 code → 253 行 / 107 code。
- [x] 2.3 `2027-01-01-dispatch-damage-effect-primitives`
  —— 效果（`spellDamage` / 最大值）原语。
  分区：`channelAbilities.json` 与 `ChannelAbilitiesConfigurationTest`。
  状态：已完成并归档同步主规格；本地提交 hash：`a5da8815` /
  `3fc3a50b`，均未推送；缺口清单 253 行 / 107 code → 250 行 / 107 code。
- [x] 2.4 `2027-01-01-dispatch-state-and-control-primitives`
  —— 状态 / 控制（`applyBuff` / stun / 范围）原语。
  分区：`summonedWards.json` 与 `SummonedWardsConfigurationTest`。
  状态：已完成并归档同步主规格；本地提交 hash：`03488058` /
  `14c33f41`（契约条目数 174→175）/ `4b2c32d9`，均未推送；
  缺口清单 250 行 / 107 code → 247 行 / 107 code。
- [x] 2.5 `2027-01-01-dispatch-composite-and-summon-primitives`
  —— 复合机制（召唤 / 持续伤害）原语。
  分区：`complexSummons.json` 与 `ComplexSummonsConfigurationTest`。
  状态：已完成并归档同步主规格；本地提交 hash：`87fca227` /
  `ac4da808`，均未推送；缺口清单 247 行 / 107 code → 245 行 / 107 code。

## 3. 归档条件

- [x] 3.1 派生清单 5 个子 change 全部完成、各自归档并同步主规格，
  状态与本地提交 hash 全部回写。
- [x] 3.2 跑 `python tools/check_all.py`（16 项门禁 0 issues）、
  `openspec validate --all --strict` 与
  `openspec validate 2027-01-01-openwar3-ability-dispatch-module --strict`。
- [x] 3.3 归档本总 change 并同步
  `openspec/specs/openwar3-ability-dispatch-module/spec.md`，
  做本地提交并报告 hash（明确**未推送**）。

## 4. 验收记录

### 派生清单完成情况（2027-01-01，本机与 VM 实测）

| # | 子 change | 原语组 | 闭合行 | 归档 |
|---|---|---|---|---|
| 1 | `dispatch-registry-entry` | 统一分派入口 / 逐 code 注册表 | 0（新增契约单测） | 已同步主规格 |
| 2 | `dispatch-numeric-and-effect-primitives` | 辅助数值 / 效果 | 2（`mim1` / `Eth1`） | 已同步主规格 |
| 3 | `dispatch-damage-effect-primitives` | 效果 / 最大值 | 3（`mfl5` / `mfl3` / `mfl4`） | 已同步主规格 |
| 4 | `dispatch-state-and-control-primitives` | 状态 / 控制 | 3（`Sta1` / `Sta3` / `Sta4`） | 已同步主规格 |
| 5 | `dispatch-composite-and-summon-primitives` | 复合机制 / 召唤 | 2（`ANin` / `AUin` 的 `Uin1`） | 已同步主规格 |

全量语义行缺口清单由 **255 行 / 109 个 code** 收敛到
**245 行 / 107 个 code**（共 10 行闭合、2 个 code 从清单消失），
三分台账 `112 / 212 / 90 = 414`、`behavior_ids=305`、
`todo=0`、表现绑定 52 / 302 与骨架计数 90 始终不变。

- 各子 change 均独立走完总 change 派生契约 / 里程碑 D4 验收链：
  本机 16 项门禁 0 issues、`openspec validate --all --strict`
  通过、格式增量门禁无诊断；VM 全量同步、定向单测真红真绿
  （真红注入均造成 `:core:test` failing tests、还原后真绿）、
  `warsmash.py test --lite` / `./gradlew build` /
  `warsmash.py verify --skip-build` 三步退出码均 0，
  变更行门禁 `TOTAL 106/109 (97.25%)` 通过、
  `audit-abilities` 口径不变；地图加载冒烟命中
  `WarsmashGdxMapScreen - Loaded`，个别批次复现既有
  `orderIdString` 空值 `JassException`，一次批次
  `OK: playtest log assertions passed`（`PLAY_EXIT=0`），
  一次 GraalVM native `SIGSEGV` 超时后同配置复跑命中 `Loaded`，
  两次实测均如实记录、不虚构通过结论。
- 派生清单中途的两类收敛动作如实登记：
  4-id 守卫条目拆分使全局配置条目数 174→175，
  `AbilityDispatchRegistryContractTest` 断言按实测同步；
  子 change 5 的 `.openspec.yaml` 曾先于四件套其余文件同步，
  造成 `validate 142 passed / 1 failed` 与
  `check_all 16 checks, 1 issues`，随四件套补齐后复校
  0 issues / 0 failed。
- 归档条件复核：派生清单 5 项全部 `[x]`、各自归档并同步主规格、
  状态与本地提交 hash 全部回写；`python tools/check_all.py`
  16 checks / 0 issues、`openspec validate --all --strict`
  127 passed / 0 failed、
  `openspec validate 2027-01-01-openwar3-ability-dispatch-module --strict`
  valid；总纲规格与主规格一致。

### 剩余边界（不作为本总 change 归档条件）

- 表现原语组（`emitEffect` / `emitLightning` / `emitSplat`
  与五套 FX 机制的逐能力绑定数、槽位选择）。
- 需新 Java 接缝的语义行：`liq4(D,修理允许)` 需
  `CAbilityRepair` 目标检查可读取的「禁止被修理」状态
  与 abilitybuilder 成对挂 / 移除动作；
  `Ucs2(B,最大伤害)` 需技能级累计伤害上限形状；
  `Oeq4(D,最终区域)` 需对应「距离」列与波机制；
  `Iob5(E,允许攻击索引)` 需攻击索引接缝；
  其余 245 行 / 107 个 code 按数据纪律继续登记。
- 不以语义行缺口清单行数清零作为分派层对齐的判据，
  不把注册覆盖或近似接线冒充完整行为，
  不声称与原版或 openwar3 逐帧一致。

### 越界发现

无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
热更语法子集与 2000/200 有效行红线均未改，
未新增 `tools/checks/check_*.py`，未执行任何远端同步命令。

## Workflow follow-up

- 表现原语组与剩余需新 Java 接缝的语义行按数据纪律登记为后续边界，
  由程序员手动决定远端同步时机。
