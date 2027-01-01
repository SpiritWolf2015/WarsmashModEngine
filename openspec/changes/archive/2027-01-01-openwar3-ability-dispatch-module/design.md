# Design

## Context

见 proposal.md 的 Why：openwar3 分派层由逐 code 语义注册表、
`SpellApi` 五组通用原语与 `applySpellEffect` 统一入口构成；
本项目对应 `CAbilityData.getAbilityType` 按 `code` 查表、
abilitybuilder 声明式配置与三路注册装配。
`docs/porting/openwar3/details/01-技能语义注册表与分派.md`
给出只读结论与可核验锚，`docs/references/UPSTREAM.md` 的 T2 矩阵
要求 change 的 design 有「参考项目对照」小节。
`2026-12-27-ability-completion-milestone` 给出里程碑与派生契约先例，
`2027-01-01-earthquake-and-defend-speed-factors` 等派生批次给出
D4 验收链的实测口径。

## Goals / Non-Goals

**Goals:**

- 固化分派层总纲规格与派生契约，登记 5 个按原语组划分的子 change。
- 规定子 change 的引用形态、文件分区、验收链、回写与归档条件。
- 明确「分派层对齐」的完成判据，不把语义行缺口清单行数当主判据。

**Non-Goals:**

- 不新增生产 Java action / callback / condition / 模板类型，
  不改 `CAbilityData` 三路注册语义，不改共享行、不启用
  `abilities_main`、不新增门禁脚本、不搬运 openwar3 的 TS 源码。
- 不改 414 台账口径、不改三分计数、不改骨架计数口径。
- 不设数值阈值、不虚构通过结论、不声称与原版或 openwar3 逐帧一致。

## Decisions

### D1 分派层映射口径

| openwar3 | 锚 | 本项目对应 | 口径 |
|---|---|---|---|
| 逐 code 语义注册表 | `openwar3/src/data/abilities.ts:680`、`openwar3/src/sim/spells.ts:1814` | `Units\AbilityMetaData.slk` 的 `useSpecific` / `data` 列 + `warsmash.py audit-abilities` 的 414 code 台账 | 分派键是 base `code`，数值由等级数据提供，不猜列、不发明数值 |
| 通用原语 | `openwar3/src/sim/spells.ts:38` | abilitybuilder 的 action / callback / condition 词汇（217 / 260 / 58） | 按 `SpellApi` 五组归类，复用既有形状，不改为新框架 |
| 统一分派入口 | `openwar3/src/sim/world.ts:22099` | `CAbilityData.getAbilityType(alias)` 按 `code` 查表，三路装配定义表 | 施法 / 投射物命中 / orb / 自动施法共用同一入口的形态，不改三路注册语义 |
| 等级数值助手 | `openwar3/src/sim/spells.ts` 的 `d(lvl,i,def)` | `getAbilityDataAsFloat` / `getAbilityDataAsInteger` / `getAbilityDataAsBoolean` + `DataFieldLetter` | 数值与行为分离 |
| 表现原语 | `openwar3/src/sim/spells.ts:212`、`openwar3/docs/spell-fx.md:23,32,243,292,299` | `createSpellEffect*` / `createLightningEffect` / `createTemporarySpellEffect*` 与 `viewer5` 渲染底座 | 五套 FX 机制，逐能力绑定数与槽位选择登记为后续边界 |

三分台账 `112 + 205 + 97 = 414`、配置 id 302、
`behavior_ids=305`、`todo=0` 与表现绑定 52 / 302 为可复算基线；
骨架计数 90 不变。

### D2 派生契约与文件分区

每个子 change MUST：

1. proposal 显式写 `Milestone: 2027-01-01-openwar3-ability-dispatch-module`；
2. design 声明本批 code 集合、独占文件集合、语义来源、
   矩阵 T2 的「参考项目对照」小节与本原语组映射；
3. tasks 沿用里程碑 D4 验收链（本机门禁 → 本地提交 →
   VM 全量同步 → 定向真红真绿 → `test --lite` / `build` /
   `verify --skip-build` → 地图冒烟 → 验收记录 → 归档同步主规格）；
4. 完成后回写本总 change `tasks.md` 的派生清单状态；
5. 不修改共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
   热更语法子集与 2000/200 有效行红线。

串行顺序与不相交配置分区：

| # | 子 change | 原语组 | 配置 / 单测分区 |
|---|---|---|---|
| 1 | `2027-01-01-dispatch-registry-entry` | 统一分派入口 / 逐 code 注册表 | 新增 `AbilityDispatchRegistryContractTest.java`，不改配置 |
| 2 | `2027-01-01-dispatch-numeric-and-effect-primitives` | 辅助数值 / 效果（伤害倍率） | `generalPassives.json`、`precisionAlignedAbilities.json` 与对应契约单测 |
| 3 | `2027-01-01-dispatch-damage-effect-primitives` | 效果（`spellDamage` / 最大值） | `channelAbilities.json` 与 `ChannelAbilitiesConfigurationTest` |
| 4 | `2027-01-01-dispatch-state-and-control-primitives` | 状态 / 控制（`applyBuff` / stun / 范围） | `summonedWards.json` 与 `SummonedWardsConfigurationTest` |
| 5 | `2027-01-01-dispatch-composite-and-summon-primitives` | 复合机制（召唤 / 持续伤害） | `complexSummons.json` 与 `ComplexSummonsConfigurationTest` |

文档（`docs/explanation/ability-registration.md`、
`docs/porting/comparison/01-技能完成度与openwar3对照.md`）
由各子 change 串行就地刷新，编号只增不重排；
共享行（`CODEBUDDY.md`、根 `build.gradle`、`settings.gradle`、
`.github/workflows/ci.yml`、`tools/check_all.py`）一律不动。

### D3 参考项目对照（矩阵 T2）

按 `docs/references/UPSTREAM.md` 矩阵 T2，逐条给出借鉴 / 不借鉴 / 许可理由与可核验锚：

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 逐 code 语义注册表与数值分离 | `openwar3/src/sim/spells.ts:1814`、`openwar3/src/data/abilities.ts:680` | 按 base `code` 查表、数值由等级数据提供的纪律 | 不复制约 200 个 handler 体；本项目按 `code` 查表分派 |
| 通用原语收口 | `openwar3/src/sim/spells.ts:38` | `SpellApi` 五组词汇的分组形态与「handler 只经原语碰世界」 | 不把 `SpellApi` 原语搬成 Java 类，沿用既有 abilitybuilder 动作 |
| 统一分派入口 | `openwar3/src/sim/world.ts:22099` | 施法 / 投射物命中 / orb / 自动施法复用同一入口的分发形态 | 不改 `CAbilityData.getAbilityType()` 的按 `code` 查表语义与三路装配 |
| 数据纪律 | `openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按 `useSpecific` 读 `Data` 列、不凭技能名猜列、不发明数值 | `AGENTS.md:144` 的「Warsmash: study, don't lift」划定只读边界；其 docs 结论标 `[待核]` |
| 表现机制 | `openwar3/docs/spell-fx.md:23,32,243,292,299` | 五套 FX 机制作为表现绑定分组判据 | 不把「有渲染器」当成「表现已接线」，不复制 `spawnEffect` 实现 |

结论落回 `docs/porting/comparison/01-技能完成度与openwar3对照.md` 的既有篇目
（就地刷新正文与锚、编号只增不重排），不新建 token、不改矩阵。
参考项目未提供本项目 255 行剩余语义列的现成答案，按数据纪律登记
「参考缺口」，不臆造。

### D4 验收链与归档条件

沿用里程碑 D4：本机 `check_java_format.py --base origin/main` /
`check_openspec.py` / `check_all.py` /
`openspec validate <change> --strict` / `validate --all --strict` →
本地提交并报告 hash（明确**未推送**）→ VM 全量同步 →
定向单测真红真绿 → `test --lite` / `./gradlew build` /
`verify --skip-build` → 地图冒烟（只报实测、不虚构通过结论）。
含生产 Java 变化时按 VM 重编译与覆盖率 / 变更行门禁实测。

**完成判据（分派层对齐）**：派生清单 5 个子 change 全部完成、
各自归档并同步主规格；派生清单状态全部回写为完成；
总纲规格与主规格一致；16 项门禁与 `openspec validate --all --strict`
通过。语义行缺口清单的剩余行（如 `liq4` / `Ucs2` / `Oeq4` /
`Iob5` 等需新 Java 接缝者）如实登记为后续边界，
不以行数清零作为本总 change 的归档条件。

## Risks / Trade-offs

- [派生清单相交] → D2 串行顺序与配置 / 单测分区不相交，
  文档与总 change 派生清单由串行回写，不并行 staging。
- [分派层对齐被误读为全量实现] → D4 明确不以缺口行数清零为判据，
  并把未闭合语义行登记为后续边界。
- [许可边界] → 只借鉴行为描述与数据纪律，不复制 TS 源码、
  不引入依赖，参考结论标 `[待核]`。
- [验证链成本] → 每个子 change 独立走 D4，耗时如实记录。

## Migration Plan

无数据或配置迁移。顺序：总 change 四件套 → 5 个子 change 串行实现
与归档 → 派生清单状态回写 → 门禁与校验 → 归档总 change 并同步主规格。

## Architecture Principles Compliance

- **SRP**：总纲、派生契约、验收记录与归档条件各自独立成节，触及。
- **OCP**：以派生 change 扩展能力实现，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：派生 change 只经既有 abilitybuilder 链路与既有验收命令生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
