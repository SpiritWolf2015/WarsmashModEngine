# Design

## Context

见 proposal.md 的 Why：缺口清单剩余 296 行 / 118 个 code，
`orb-spells` 与 `damage-reduction` 两批都把「英雄 / 召唤物目标分类条件」
登记为剩余边界。现有 `registerConditions` 有 `isUnitBuilding` / `isUnitEnemy`
等分类条件，其实现均为一个 `ABUnitCallback unit` 字段加 `evaluate()`；
`CUnit.isHero()` 与 `CUnit.getClassifications()` 已存在，
`CUnitClassification.SUMMONED` 由既有召唤类能力写入。
`AbilityBuilderGsonBuilder` 已注册 `and` / `not` / `f<` / `randomBoundedFloat` /
`rawFloat` / `rawString` / `storeValueLocally` / `getStoredFloatByKey` /
`getAbilityDataAsFloat` / `addBonusDamageDealt` / `getAttackedUnit`，
`2026-12-31-ability-ward-duration-shape` 是「补最小 Java 形状 + 契约单测 +
变更行覆盖率门禁」的既有先例。

## Goals / Non-Goals

**Goals:**

- 新增两个最小 `ABCondition` 顶层类型与注册行，用既有组合形状把
  `Iob3` / `Iob4` 接成一次播种随机数的分类几率判定。
- 新增契约单测覆盖新增 Java 形状，同步解析契约单测断言，
  沿用里程碑 D4 验收链，报告三分计数、`audit-abilities` 口径、
  表现绑定计数、缺口清单与覆盖率 / 变更行门禁。
- 逐条登记剩余边界，不把字段近似接线冒充完整行为。

**Non-Goals:**

- 不新增 `AbilityBuilderTemplateType` 枚举值、不改 `CAbilityData` 按 `code` 查表语义，
  不改其它条件类型与动作槽的行为，不改共享行、不启用 `abilities_main`、
  不新增门禁脚本、不搬运 openwar3 的 TS 源码。
- 不改 414 台账口径、不改三分计数、不改骨架计数口径。
- 不设数值阈值、不虚构通过结论、不声称与原版行为逐帧一致。

## Decisions

### D1 code 集合与台账口径

沿用已归档里程碑 D1 的 414 个资产 code 与 `112 + 212 + 90 = 414` 三分口径。
本批 code 集合为 `AIsb`（`unitAttackModifiers.json`），语义来源为 1.27a
`Units\AbilityMetaData.slk` 的 `useSpecific` 行与 `data` 列、
`Units\AbilityData.slk` 的 `DataA1`~`DataE1` 与 `UI\WorldEditStrings.txt` 标签：
`Idam`（`data=1`，伤害奖励）、`Iob2`（`data=2`，击中单位的几率 (%)）、
`Iob3`（`data=3`，击中英雄的几率 (%)）、`Iob4`（`data=4`，击中召唤物的几率 (%)）、
`Iob5`（`data=5`，允许攻击索引）。
每批复算 `behavior_ids=305`、`todo=0` 与表现绑定 id 数
（本组可复算口径基线 51 / 302），骨架计数 90 不变。

### D2 文件集合：本 change 独占

| 类别 | 文件 |
|---|---|
| 生产 Java（3） | 新增 `ABConditionIsUnitHero.java` / `ABConditionIsUnitSummoned.java`（`core/src/.../abilitybuilder/behavior/condition/unit/`），修改 `AbilityBuilderGsonBuilder.java` |
| 配置（1） | `core/assets/abilityBehaviors/unitAttackModifiers.json` |
| 单测（2） | 修改 `UnitAttackModifierConfigurationTest.java`，新增 `UnitClassificationConditionContractTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

这些文件不与任何已归档 change 的活动文件集合相交（已归档 change 不再编辑其
文件集合，仅本组按需刷新知识库结论）。共享行（`CODEBUDDY.md`、根 `build.gradle`、
`settings.gradle`、`.github/workflows/ci.yml`、`tools/check_all.py`）一律不动。
`AbilityBuilderGsonBuilder.java` 属既有存量格式文件，按增量 ratchet
「改动到哪个文件就收敛哪个文件」做结构等价排版整改：60 个通配符 import
展开为具体 import、空格缩进改 TAB、行尾空白 / 连续空行 / 行宽收敛，
不改任何注册链语义与类型结构。

### D3 最小 Java 形状与确定性接线

两个新条件类型各只声明一个 `private ABUnitCallback unit`，实现
`evaluate(CSimulation, CUnit, Map<String, Object>, int)`：
取 `unit.callback(...)`，`null` 返回 `false`，否则分别返回
`theUnit.isHero()` 与
`theUnit.getClassifications().contains(CUnitClassification.SUMMONED)`。
不新增顶层类型以外的成员、不新增 lambda / 方法引用 / 匿名类 / switch，
H1/H2/H3/H4 与 2000/200 有效行红线不变；新增手写注释用简体中文，
TAB 缩进、无行尾空白、恰好一个末尾换行。
`AbilityBuilderGsonBuilder` 只在 `registerConditions` 的既有链上追加
两个 `registerSubtype` 并补 import，不改 16 项门禁 / 冻结边界。

`AIsb` 的 `createAttackPreDamageListener.actions` 改为：
先 `storeValueLocally(rawString orbRoll, randomBoundedFloat(rawFloat 100))`
只取一次播种随机数；再三个 `if`，
条件分别为 `and(and(not(isUnitHero(getAttackedUnit)),
not(isUnitSummoned(getAttackedUnit))), f<(getStoredFloatByKey(orbRoll), getAbilityDataAsFloat B))`、
`and(isUnitHero(getAttackedUnit), f<(getStoredFloatByKey(orbRoll), getAbilityDataAsFloat C))`、
`and(isUnitSummoned(getAttackedUnit), f<(getStoredFloatByKey(orbRoll), getAbilityDataAsFloat D))`，
命中才 `addBonusDamageDealt(getAbilityDataAsFloat A)`，
每个 `elseActions` 显式为空表。三条目标分类互斥且共用一次随机数，
不引入未播种 RNG / 墙钟时间 / 线程调度；条件只读单位属性，
游戏状态仍只在渲染线程访问，20 Hz 固定步长不变。
`Iob5 允许攻击索引` 与其余无既有形状的字段按数据纪律登记为边界。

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
`warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`
（Java 变化需重编译并报告覆盖率 / 变更行门禁）→ 地图加载冒烟。
日志与截图不入库，只报实测、不设数值阈值。

## Risks / Trade-offs

- [分类几率与原版触发时机不一致] → 一次播种随机数 + 三类互斥比较属本项目
  可表达口径，登记为剩余边界，不声称与原版逐帧一致。
- [新增 Java 行未覆盖导致变更行门禁失败] → 新增契约单测直接解析并调用
  两个条件类型，覆盖 `evaluate` 的 null 单位分支与注册形状。
- [Java 源码门禁] → 新增文件遵守热更 Java 25 语法子集与 H1/H2/H3/H4，
  不新增顶层类型以外的成员，不改 2000/200 有效行红线。
- [验证链成本] → Java 变化需 VM 重编译，耗时如实记录。

## Migration Plan

无数据或配置迁移。顺序：四件套与前置只读复核 → 新增条件类型与注册、
配置接线、单测 → 里程碑 D4 验收链 → 验收记录与剩余边界 → 归档并同步主规格。

## Architecture Principles Compliance

- **SRP**：两个条件类型各只承担一种分类判定，注册、接线、单测、文档各自独立，触及。
- **OCP**：以新增 `ABCondition` 实现扩展词汇表，不改 `ABCondition` 接口或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：新类型实现既有接口、依赖 `ABUnitCallback` 抽象，不改接口契约，触及。
- **LoD** / **CARP**：条件只经既有回调取单位并读其属性，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
