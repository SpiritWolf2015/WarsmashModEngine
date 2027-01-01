# Proposal

## Why

`docs/porting/openwar3/details/01-技能语义注册表与分派.md` 与
`docs/porting/comparison/01-技能完成度与openwar3对照.md` 的只读推导显示：
openwar3 的技能功能实现由**逐 code 语义注册表**（`KNOWN_ABILITIES`
324 行 / `SPELL_HANDLERS` 约 200 个 code）、**一组通用原语**
（`SpellApi`，分通用查询 / 效果 / 复合机制 / 表现 / 辅助五组）与
**统一分派入口**（`SimWorld.applySpellEffect`）构成，
施法、投射物命中、orb、自动施法复用同一入口；
文件头自述「加一个技能 = 一条 handler + 一行 `KNOWN_ABILITIES`」。
本项目的 `CAbilityData.getAbilityType(alias)` 按 `code` 查表，
定义表由 Java 硬编码、`loadAbilityBuilderFiles()` 读
`abilityBehaviors`、JASS 三路装配；底座已有 361 个能力 Java 类、
217 个 action / 260 个 callback / 58 个 condition，
`warsmash.py audit-abilities` 给出 414 个 code 的可复算台账。

已归档里程碑 `2026-12-27-ability-completion-milestone` 固化了
414 code 的三分台账与派生契约，但它是**台账口径**而非
「分派层模块」的完成声明；后续批次按语义族零散推进，
缺少一份把 openwar3 分派形态映射到本项目原语与分派入口的总纲。
因此需要新建一个**总 change**：把「逐 code 语义注册表 +
通用原语收口 + 统一分派入口」这一结构固化为本项目的能力模块规格，
并派生一组按 `SpellApi` 原语组划分的子 change，
每个子 change 用既有 abilitybuilder 词汇实现对应机制族的可表达接线
与可复算契约。完成判据采用「**openwar3 分派层对齐**」：
以分派入口 / 注册表 / 原语组的规格与派生清单完成为准，
不以语义行缺口清单的行数清零为主判据；剩余行按数据纪律登记为后续边界。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、
D2 派生契约形态与 D4 验收链，不回写已归档里程碑）。

## What Changes

- 固化总纲规格：逐 code 语义注册表（414 code / `useSpecific` 语义列 /
  `audit-abilities` 台账）、通用原语收口（abilitybuilder 的
  action / callback / condition 词汇按 `SpellApi` 五组归类）、
  统一分派入口（`CAbilityData.getAbilityType` 按 `code` 查表），
  明确「不复制 TS 源码、不引入新框架、不改三路注册语义」的边界。
- 给出派生契约：每个子 change 在 proposal 显式引用本总 change 的
  `Milestone`，在 design 声明本批 code 集合、独占文件集合、
  语义来源与矩阵 T2 的「参考项目对照」小节，在 tasks 沿用
  里程碑 D4 验收链；完成后回写本总 change 的派生清单状态。
- 登记 5 个按原语组划分的子 change 与顺序依赖、不相交文件分区、
  完成判据与归档条件；表现原语组与未闭合语义行按数据纪律登记为后续边界。
- 本 change 本身只交付四件套、派生契约与知识库结论，
  **不改生产 Java、不改 `abilityBehaviors` 配置、不改门禁与 CI**；
  实际实现由子 change 承担。
- 归档条件：派生清单 5 个子 change 全部完成并同步主规格、
  派生清单状态回写完毕、16 项门禁与 `openspec validate --all --strict`
  通过，才同步 `openspec/specs/openwar3-ability-dispatch-module/spec.md`
  并归档本总 change。

## Capabilities

### New Capabilities

- `openwar3-ability-dispatch-module`: openwar3 分派层形态到本项目
  逐 code 注册表、通用原语组与统一分派入口的映射规格、派生契约、
  不相交分组与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载总纲契约。 -->

## Impact

- 触及 simulation / 锁步确定性：本 change 无代码改动；派生 change 若触及
  simulation，必须保持 20 Hz 固定步长、`simulation.getSeededRandom()`
  与渲染线程状态所有权不变，并在各自 design 中说明。
- 支持的 War3 资产版本：台账以 1.27a 的 `AbilityMetaData.slk` /
  `AbilityData.slk` / `WorldEditStrings.txt` 与 openwar3 审计表的
  414 个 code 为输入，不假设 1.33+ 模型格式或 Lua；ini 路径只用正斜杠。
- 许可与来源边界：openwar3 为 MIT 只读参考（`AGENTS.md:144` 的
  "Warsmash: study, don't lift"），本项目 AGPL-3.0 下只借鉴行为描述、
  字段命名与数据纪律，**不搬运 TS 源码、不引入依赖、不作子模块**；
  其 README / docs 结论一律 `[待核]`，不改 20 Hz 锁步、热更语法子集
  与渲染线程状态所有权。
- 冻结边界：不新增 `tools/checks/check_*.py`、不改 `check_all.py`
  自动发现与 16 项门禁数量 / 8 评审维度 / CI 步骤 / AOT 元数据 /
  依赖版本线 / 热更语法子集与 2000/200 有效行红线；不启用
  `abilities_main`；资产 SLK、临时 ini 与运行日志不入库；
  远端同步仍归程序员手动。
