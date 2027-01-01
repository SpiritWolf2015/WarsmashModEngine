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

- [ ] 3.1 派生清单 5 个子 change 全部完成、各自归档并同步主规格，
  状态与本地提交 hash 全部回写。
- [ ] 3.2 跑 `python tools/check_all.py`（16 项门禁 0 issues）、
  `openspec validate --all --strict` 与
  `openspec validate 2027-01-01-openwar3-ability-dispatch-module --strict`。
- [ ] 3.3 归档本总 change 并同步
  `openspec/specs/openwar3-ability-dispatch-module/spec.md`，
  做本地提交并报告 hash（明确**未推送**）。

## 4. 验收记录

（派生清单完成后填写：各子 change 的收敛与验收实测摘要、
剩余语义行缺口与后续边界、越界发现。）

## Workflow follow-up

- 表现原语组与剩余需新 Java 接缝的语义行按数据纪律登记为后续边界，
  由程序员手动决定远端同步时机。
