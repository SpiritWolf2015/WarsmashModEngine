# Proposal

## Why

总 change `2027-01-01-openwar3-ability-dispatch-module` 的派生清单第 1 项
是「统一分派入口与逐 code 注册表契约」。openwar3 用
`KNOWN_ABILITIES` / `SPELL_HANDLERS` 构成逐 code 语义注册表、
`SimWorld.applySpellEffect` 作为统一分派入口；本项目对应
`CAbilityData.getAbilityType(alias)` 从对象数据取
`readSLKTag("code")` 再查 `codeToAbilityTypeDefinition`，
定义表由 Java 硬编码、`loadAbilityBuilderFiles()` 读
`abilityBehaviors`、JASS 三路装配。
`warsmash.py audit-abilities` 给出 `hardcoded=113 behavior_ids=305
jass_ids=11 union=417`、`done=113 alias=304 partial=0 todo=0` 与
414 code 台账，但缺少一个把「全部配置文件可解析、id 不重复、
分派入口按 base `code` 查表、通用原语已注册」固化为
可复算契约单测的接缝。
本批新增 `AbilityDispatchRegistryContractTest`，不改生产 Java、
不改 `abilityBehaviors` 配置、不改门禁与 CI，
作为后续 4 个原语组子 change 的共同基线。

Milestone: 2027-01-01-openwar3-ability-dispatch-module（总 change，
进行中；本 change 沿用其派生契约与里程碑
2026-12-27-ability-completion-milestone 的 D1 台账口径、D4 验收链）。

## What Changes

- 新增 `AbilityDispatchRegistryContractTest`：
  遍历 `assets/abilityBehaviors/*.json`（33 文件 / 174 条目 / 302 id）
  经 `AbilityBuilderGsonBuilder.create()` 解析为 `AbilityBuilderFile`，
  断言条目数、id 总数与跨文件无重复；
  解析代表性 action / callback / condition 形状断言
  `getAbilityDataAsFloat` / `createTimedTickingBuff` /
  `iterateUnitsInRangeOfLocationMatchingCondition` /
  `isUnitValidTarget` 等通用原语已注册；
  静态断言 `CAbilityData.java` 含 `readSLKTag("code")` 与
  `codeToAbilityTypeDefinition.get(code)`，固化统一分派入口按
  base `code` 查表的口径。
- 本 change 不改 `abilityBehaviors` 配置、不改生产 Java、
  不改门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，
  不启用 `abilities_main`，不改骨架计数口径，
  不新增 `tools/checks/check_*.py`。
- 沿用总 change 派生契约与里程碑 D4 验收链，
  完成后回写总 change 的派生清单状态。

## Capabilities

### New Capabilities

- `dispatch-registry-entry`: 统一分派入口与逐 code 注册表、
  通用原语注册的可复算契约与派生验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载契约。 -->

## Impact

- 触及 simulation / 锁步确定性：仅新增解析契约单测，无仿真逻辑改动；
  20 Hz 固定步长、`simulation.getSeededRandom()` 与渲染线程状态所有权不变。
- 支持的 War3 资产版本：口径来自 1.27a `AbilityMetaData.slk` /
  `AbilityData.slk` 与 `audit-abilities` 的 414 code 台账，
  不假设 1.33+ 模型格式或 Lua。
- 许可与来源边界：openwar3 为 MIT 只读参考（`AGENTS.md:144` 的
  "Warsmash: study, don't lift"），只借鉴分派结构与数据纪律，
  不搬运 TS 源码、不引入依赖；其 docs 结论标 `[待核]`。
- 冻结边界：不新增 `tools/checks/check_*.py`、不改 `check_all.py`
  自动发现与 16 项门禁数量 / 8 评审维度 / CI 步骤 / AOT 元数据 /
  依赖版本线 / 热更语法子集与 2000/200 有效行红线；
  资产 SLK、临时 ini 与运行日志不入库；远端同步仍归程序员手动。
