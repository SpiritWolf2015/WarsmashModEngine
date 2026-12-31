# Design

## Context

见 proposal.md 的 Why：缺口清单剩余 294 行 / 118 个 code，
`damage-reduction-chance-threshold` 把 `Assk` 的 `Ssk1` 用
`setDamageTakenMultiplier(rawFloat 0)` 近似成「完全忽略伤害」，
`Ssk2` / `Ssk3` 仍登记为边界。`ABDamageTakenModificationListener.onDamage`
把 `CUnitAttackDamageTakenModificationListenerDamageModResult` 放进
`ABLocalStoreKeys.DAMAGEMODRESULT+castId`，该结果有
`baseDamage` / `bonusDamage` / `damageMultiplier` 与
`computeFinalDamage()` / `addBonusDamage(float)`；既有内部动作只有
`setDamageTakenMultiplier` 与 `multiplyDamageTakenMultiplier`，
`2026-12-31-ability-ward-duration-shape` 与
`2026-12-31-unit-classification-condition-shape` 是「补最小 Java 形状 +
契约单测 + 变更行覆盖率门禁」的既有先例。

## Goals / Non-Goals

**Goals:**

- 新增一个最小内部动作形状，用既有组合形状把 `Ssk2` / `Ssk3`
  接成「伤害减去 C 且不低于 B」的确定性判定，并修正 `Ssk1` 门控口径。
- 新增契约单测覆盖新动作的减少 / 下限分支，同步解析契约单测断言，
  沿用里程碑 D4 验收链，报告三分计数、`audit-abilities` 口径、
  表现绑定计数、缺口清单与覆盖率 / 变更行门禁。
- 逐条登记剩余边界，不把字段近似接线冒充完整行为。

**Non-Goals:**

- 不新增 `AbilityBuilderTemplateType` 枚举值、不改 `CAbilityData` 按 `code` 查表语义，
  不改其它内部动作与伤害计算链路，不改共享行、不启用 `abilities_main`、
  不新增门禁脚本、不搬运 openwar3 的 TS 源码。
- 不改 414 台账口径、不改三分计数、不改骨架计数口径。
- 不设数值阈值、不虚构通过结论、不声称与原版行为逐帧一致。

## Decisions

### D1 code 集合与台账口径

沿用已归档里程碑 D1 的 414 个资产 code 与 `112 + 212 + 90 = 414` 三分口径。
本批 code 集合为 `Assk`（`precisionAlignedBatch4.json`），语义来源为 1.27a
`Units\AbilityMetaData.slk` 的 `useSpecific` 行与 `data` 列、
`Units\AbilityData.slk` 的 `DataA1`~`DataE1` 与 `UI\WorldEditStrings.txt` 标签：
`Ssk1`（`data=1`，减少伤害几率 (%)，取值 100）、
`Ssk2`（`data=2`，最小伤害，取值 3）、
`Ssk3`（`data=3`，忽略伤害，取值 12）、
`Ssk4`（`data=4`，包括远程伤害）、`Ssk5`（`data=5`，包括近战伤害）。
每批复算 `behavior_ids=305`、`todo=0` 与表现绑定 id 数
（本组可复算口径基线 51 / 302），骨架计数 90 不变。

### D2 文件集合：本 change 独占

| 类别 | 文件 |
|---|---|
| 生产 Java（2） | 新增 `ABActionDamageTakenModificationReduceDamage.java`（`core/src/.../behavior/action/unitlisteners/`），修改 `AbilityBuilderGsonBuilder.java` |
| 配置（1） | `core/assets/abilityBehaviors/precisionAlignedBatch4.json` |
| 单测（2） | 修改 `PrecisionAlignedBatch4ConfigurationTest.java`，新增 `ReduceDamageTakenContractTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

这些文件不与任何已归档 change 的活动文件集合相交（已归档 change 不再编辑其
文件集合，仅本组按需刷新知识库结论）。共享行（`CODEBUDDY.md`、根 `build.gradle`、
`settings.gradle`、`.github/workflows/ci.yml`、`tools/check_all.py`）一律不动。
`AbilityBuilderGsonBuilder.java` 已在上一批做结构等价排版整改并收敛，
本批只追加 1 行注册与 1 个具体 import，不改其它行。

### D3 最小 Java 形状与确定性接线

新动作 `ABActionDamageTakenModificationReduceDamage implements ABAction` 只声明
`private ABFloatCallback amount` 与 `private ABFloatCallback minimum`：
`runAction` 从 `localStore` 取 `DAMAGEMODRESULT+castId` 的
`CUnitAttackDamageTakenModificationListenerDamageModResult`，
以 `damage = result.computeFinalDamage()`、
`reduced = Math.max(minimum.callback(...), damage - amount.callback(...))`
计算目标伤害，再用既有 `result.addBonusDamage(reduced - damage)` 把差值补回
`bonusDamage`；不写 `baseDamage` / `damageMultiplier`，
不破坏其它 listener 的乘法链。`Math.max` 是标准库，
`ABFloatCallback` 是既有抽象，不新增顶层类型以外的成员、
不新增 lambda / 方法引用 / 匿名类 / switch，H1/H2/H3/H4 与
2000/200 有效行红线不变；新增手写注释用简体中文，TAB 缩进、
无行尾空白、恰好一个末尾换行。
`AbilityBuilderGsonBuilder` 在 `registerActions` 既有链上追加
`.registerSubtype(ABActionDamageTakenModificationReduceDamage.class, "reduceDamageTaken")`
并补对应具体 import，不改 16 项门禁 / 冻结边界。

`Assk` 的 `createDamageTakenModificationListener.actions` 保留
`if` + `f<` 比较 `randomBoundedFloat(rawFloat 100)` 与
`getAbilityDataAsFloat A`（`Ssk1`）及显式空 `elseActions`，
把 `thenActions` 由 `setDamageTakenMultiplier(rawFloat 0)` 改为
`reduceDamageTaken(amount=getAbilityDataAsFloat C, minimum=getAbilityDataAsFloat B)`：
`Ssk3` 只作减少量、`Ssk2` 只作下限，不写成字面量、不发明资产数值。
随机数仍用 `simulation.getSeededRandom()`，游戏状态仍只在渲染线程访问，
20 Hz 固定步长不变。`Ssk4` / `Ssk5` 需远程 / 近战目标分类，
既有 `isTriggeringDamageRanged` + `bool` 只能近似，
按数据纪律登记为边界，本批不接。
`[取舍]` 用 `bonusDamage` 承载减少后的伤害值属本项目可表达口径，
不是对原版硬化皮肤作用时机的逐帧复刻。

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

- [Ssk1 口径修正] → 主规格 `damage-reduction-chance-threshold` 的
  Requirement 由本批 MODIFIED delta 同步，说明命中动作改为
  「减少 C 且不低于 B」，不声称与原版逐帧一致。
- [新增 Java 行未覆盖导致变更行门禁失败] → 新增契约单测直接解析并调用
  新动作，覆盖减少与下限两个分支。
- [Java 源码门禁] → 新文件遵守热更 Java 25 语法子集与 H1/H2/H3/H4，
  不新增顶层类型以外的成员，不改 2000/200 有效行红线。
- [验证链成本] → Java 变化需 VM 重编译，耗时如实记录。

## Migration Plan

无数据或配置迁移。顺序：四件套与前置只读复核 → 新动作类型与注册、
配置接线、单测 → 里程碑 D4 验收链 → 验收记录与剩余边界 → 归档并同步主规格。

## Architecture Principles Compliance

- **SRP**：新动作只承担一次伤害数量调整，注册、接线、单测、文档各自独立，触及。
- **OCP**：以新增 `ABAction` 实现扩展词汇表，不改 `ABAction` 接口或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：新类型实现既有接口、依赖 `ABFloatCallback` 抽象，不改接口契约，触及。
- **LoD** / **CARP**：动作只经既有 localStore 键读写 `DamageModResult`，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
