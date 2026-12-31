# Design

## Context

见 proposal.md 的 Why：缺口清单剩余 292 行 / 118 个 code，
`Assk` 的 `Ssk4` / `Ssk5` 被前三批登记为「远程 / 近战目标分类」边界。
`ABDamageTakenModificationListener.onDamage` 已把
`ABLocalStoreKeys.DAMAGEISRANGED+castId` 放进 localStore；
`ABCallbackIsTriggeringDamageRanged` 读该键，
`ABCallbackGetAbilityDataAsBoolean` 以 `dataField` 读等级数据
（`Integer.parseInt(data) == 1`），`ABConditionBool` / `And` / `Or` / `Not`
均已注册。`2026-12-31-unit-classification-condition-shape` 与
`2026-12-31-hardened-skin-damage-shape` 是既有组合形状批次先例。

## Goals / Non-Goals

**Goals:**

- 用既有布尔分类形状把 `Ssk4` / `Ssk5` 接成可复算的门控，
  数值一律经数据回调读取。
- 同步解析契约单测断言，沿用里程碑 D4 验收链，报告三分计数、
  `audit-abilities` 口径、表现绑定计数、缺口清单与覆盖率 / 变更行门禁。
- 逐条登记剩余边界，不把字段近似接线冒充完整行为。

**Non-Goals:**

- 不新增生产 Java action / callback / condition / 模板类型，
  不改 `CAbilityData` 按 `code` 查表语义，不改共享行、
  不启用 `abilities_main`、不新增门禁脚本、不搬运 openwar3 的 TS 源码。
- 不改 414 台账口径、不改三分计数、不改骨架计数口径。
- 不设数值阈值、不虚构通过结论、不声称与原版行为逐帧一致。

## Decisions

### D1 code 集合与台账口径

沿用已归档里程碑 D1 的 414 个资产 code 与 `112 + 212 + 90 = 414` 三分口径。
本批 code 集合为 `Assk`（`precisionAlignedBatch4.json`），语义来源为 1.27a
`Units\AbilityMetaData.slk` 的 `useSpecific` 行与 `data` 列、
`Units\AbilityData.slk` 的 `DataA1`~`DataE1` 与 `UI\WorldEditStrings.txt` 标签：
`Ssk4`（`data=4`，包括远程伤害，取值 1）、
`Ssk5`（`data=5`，包括近战伤害，取值 1）。
每批复算 `behavior_ids=305`、`todo=0` 与表现绑定 id 数
（本组可复算口径基线 51 / 302），骨架计数 90 不变。

### D2 文件集合：本 change 独占

| 类别 | 文件 |
|---|---|
| 配置（1） | `core/assets/abilityBehaviors/precisionAlignedBatch4.json` |
| 单测（1） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/parser/PrecisionAlignedBatch4ConfigurationTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

该配置与单测不与任何已归档 change 的活动文件集合相交（已归档 change 不再编辑其
文件集合，仅本组按需刷新知识库结论）。共享行（`CODEBUDDY.md`、根 `build.gradle`、
`settings.gradle`、`.github/workflows/ci.yml`、`tools/check_all.py`）一律不动。

### D3 确定性接线形状

`Assk` 的 `createDamageTakenModificationListener.actions` 里唯一的 `if`
把 `condition` 由 `f<` 改为 `and`：
`condition1` 保持 `f<(randomBoundedFloat(rawFloat 100), getAbilityDataAsFloat A)`
（`Ssk1 减少伤害几率 (%)`）；
`condition2` 为 `or`，其
`condition1` 为 `and(bool(isTriggeringDamageRanged),
bool(getAbilityDataAsBoolean D))`（`Ssk4 包括远程伤害`），
`condition2` 为 `and(not(bool(isTriggeringDamageRanged)),
bool(getAbilityDataAsBoolean E))`（`Ssk5 包括近战伤害`）。
这里 `getAbilityDataAsBoolean` 的字段名为 `dataField`，取值 `"D"` / `"E"`。
`thenActions` 仍为
`reduceDamageTaken(amount=getAbilityDataAsFloat C, minimum=getAbilityDataAsFloat B)`，
`elseActions` 显式为空表。
全部资产数值经既有数据回调读取，不写成字面量；
布尔回调只读 localStore 与等级数据，随机数仍用
`simulation.getSeededRandom()`，游戏状态仍只在渲染线程访问，
20 Hz 固定步长不变。
`[取舍]` 用 `isTriggeringDamageRanged` 判定「远程 / 近战」属本项目
可表达口径，资产 `DataD1=1` / `DataE1=1` 表示两类都包括；
不声称与原版硬化皮肤的作用时机逐帧一致。

### D4 参考项目对照（矩阵 T2）

按 `docs/references/UPSTREAM.md` 矩阵 T2，逐条给出借鉴 / 不借鉴 / 许可理由与可核验锚：

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 逐 code 语义注册表与数值分离 | `openwar3/src/sim/spells.ts:1814`、`openwar3/src/data/abilities.ts:680` | 按 base `code` 查表、数值由等级数据提供的纪律 | 不复制约 200 个 handler 体；本项目按 `code` 查表分派 |
| 数据纪律 | `openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按 `useSpecific` 读 `Data` 列、不凭技能名猜列、不发明数值 | `AGENTS.md:144` 的「Warsmash: study, don't lift」划定只读边界；其 docs 结论标 `[待核]` |
| 表现原语与逻辑层边界 | `openwar3/src/sim/spells.ts:212`、`openwar3/src/sim/spells.ts:38` | `emitEffect` 等属 `SpellApi` 表现组，与查询 / 效果分列 | 不把 `SpellApi` 原语搬成 Java 类，沿用既有 abilitybuilder 动作 |
| 统一分派入口 | `openwar3/src/sim/world.ts:22099` | 施法 / 投射物命中 / orb / 自动施法复用同一入口的分发形态 | 不改 `CAbilityData.getAbilityType()` 的按 `code` 查表语义 |

结论落回 `docs/porting/comparison/01-技能完成度与openwar3对照.md` 的既有篇目
（就地刷新正文与锚、编号只增不重排），不新建 token、不改矩阵。

### D5 验收链沿用已归档里程碑 D4

本机 `python tools/checks/check_java_format.py --base origin/main` /
`python tools/checks/check_openspec.py` / `python tools/check_all.py` /
`openspec validate <change> --strict` / `openspec validate --all --strict` →
本地提交并报告 hash（明确**未推送**）→ 按 VM 同步口径全量同步到
Debian 13 XFCE VM → 定向单测真红真绿 →
`warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build` →
地图加载冒烟。纯配置变化沿用既有产物；日志与截图不入库，只报实测、不设数值阈值。

## Risks / Trade-offs

- [分类语义近似] → `isTriggeringDamageRanged` 是本项目已有的远程判定，
  与资产 `DataD` / `DataE` 布尔列组合，登记为可表达口径，不声称逐帧一致。
- [组合条件解析失败] → 单测断言覆盖 `bool` / `and` / `or` / `not` /
  `isTriggeringDamageRanged` / `getAbilityDataAsBoolean` 与 `dataField D` / `E`，
  真红真绿验证形状被真正解析。
- [验证链成本] → 纯配置变化沿用现有 native binary，Java 变化才重编译，耗时如实记录。

## Migration Plan

无数据或配置迁移。顺序：四件套与前置只读复核 → 条件接线、单测断言 →
里程碑 D4 验收链 → 验收记录与剩余边界 → 归档并同步主规格。

## Architecture Principles Compliance

- **SRP**：条件组合、单测、文档与验收记录各自独立成节，触及。
- **OCP**：以既有声明式条件组合扩展能力实现，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：派生 change 只经既有 abilitybuilder 链路与既有验收命令生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
