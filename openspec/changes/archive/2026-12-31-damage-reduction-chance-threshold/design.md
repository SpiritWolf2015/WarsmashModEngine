# Design

## Context

见 proposal.md 的 Why：缺口清单剩余 300 行 / 119 个 code，`precisionAlignedBatch4.json`
的 9 id 共享骨架条目里 `Assk` 的五条语义行此前被多批登记为后续边界。
本项目 abilitybuilder 已注册 `if` / `f<` / `randomBoundedFloat` / `rawFloat` /
`getAbilityDataAsFloat` / `createDamageTakenModificationListener` /
`addDamageTakenModificationListener` / `removeDamageTakenModificationListener` /
`setDamageTakenMultiplier` / `multiplyDamageTakenMultiplier` 与
`createTimedBuff` 的 `onAddActions` / `onRemoveActions`；
`2026-12-31-cloud-fog-chance-threshold` 的 `Aclf` 给出「buff 内以播种随机几率
门控 listener 动作」的同构先例，`generalPassives.json` 给出伤害修改监听器先例。

## Goals / Non-Goals

**Goals:**

- 按「共享条目逐 code 分发」口径拆出 `Assk`，用既有播种随机形状接
  `Ssk1(A,减少伤害几率 (%))`，数值一律经数据回调读取。
- 同步解析契约单测断言，沿用里程碑 D4 验收链，报告三分计数、
  `audit-abilities` 口径、表现绑定计数与缺口清单前后变化。
- 逐条登记剩余边界，不把字段近似接线冒充完整行为。

**Non-Goals:**

- 不新增生产 Java action / callback / condition / 模板类型，不改 P1 骨架计数口径，
  不把已迁出的 id 移回 `precisionAlignedBatch4.json` / `precisionAlignedBatch5.json`。
- 不改 414 台账口径、不改三分计数、不改共享行、不启用 `abilities_main`、
  不新增门禁脚本、不搬运 openwar3 的 TS 源码。
- 不设数值阈值、不虚构通过结论、不声称与原版行为逐帧一致。

## Decisions

### D1 code 集合与台账口径

沿用已归档里程碑 D1 的 414 个资产 code 与 `112 + 212 + 90 = 414` 三分口径。
本批 code 集合为 `Assk`（`precisionAlignedBatch4.json`），语义来源为 1.27a
`Units\AbilityMetaData.slk` 的 `useSpecific` 行与 `data` 列、
`Units\AbilityData.slk` 的 `DataA1`~`DataE1` 与 `UI\WorldEditStrings.txt` 标签：
`Ssk1`（`data=1`，减少伤害几率 (%)）、`Ssk2`（`data=2`，最小伤害）、
`Ssk3`（`data=3`，忽略伤害）、`Ssk4`（`data=4`，包括远程伤害）、
`Ssk5`（`data=5`，包括近战伤害）。
拆分只改条目归属，不改 code 归属；每批复算 `behavior_ids=305`、`todo=0`
与表现绑定 id 数（本组可复算口径基线 51 / 302），骨架计数 90 不变。

### D2 文件集合：本 change 独占

| 类别 | 文件 |
|---|---|
| 配置（1） | `core/assets/abilityBehaviors/precisionAlignedBatch4.json` |
| 解析契约单测（1） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/parser/PrecisionAlignedBatch4ConfigurationTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

该配置与单测不与任何已归档 change 的活动文件集合相交（已归档 change 不再编辑其
文件集合，仅本组按需刷新知识库结论）。共享行（`CODEBUDDY.md`、根 `build.gradle`、
`settings.gradle`、`.github/workflows/ci.yml`、`tools/check_all.py`）一律不动。

### D3 拆分与确定性接线形状

把 `precisionAlignedBatch4.json` 的 9 id 共享 `NORMAL_UNITTARGET` 条目拆成
`['Assk']` 与其余 8 个 id 两个同文件条目：其余 8 个 id 保持原有
`onEndCasting`（`createTimedBuff` + `addBuff`）不变；`['Assk']` 沿用同族
`createTimedBuff(getFirstBuffId, getAbilityDuration)` + `addBuff`，
并给 `createTimedBuff` 补 `onAddActions` / `onRemoveActions`：
`onAddActions` 内 `createDamageTakenModificationListener` 的 `actions` 为
`if` + `f<` 比较 `randomBoundedFloat(rawFloat 100)` 与
`getAbilityDataAsFloat A`（`Ssk1 减少伤害几率 (%)`），命中才
`setDamageTakenMultiplier(rawFloat 0)`（既有形状常量，表示本次伤害被忽略），
`elseActions` 显式为空表；随后
`addDamageTakenModificationListener(getBuffedUnit, getLastCreatedDamageTakenModificationListener)`；
`onRemoveActions` 为
`removeDamageTakenModificationListener(getBuffedUnit, getLastCreatedDamageTakenModificationListener)`。
`randomBoundedFloat` 经 `game.getSeededRandom().nextFloat(bound)` 取数，
与既有先例同口径，保持 20 Hz 锁步确定性；不引入未播种 RNG、
墙钟时间或线程调度。全部资产数值经既有数据回调读取，不写成字面量；
`rawFloat 100` 与 `rawFloat 0` 是形状常量（百分比上限与倍率），
不读作资产数值、不发明 `Data` 列数值。
`Ssk2` / `Ssk3` 缺「最小伤害 / 忽略伤害数量」的既有形状，
`Ssk4` / `Ssk5` 需远程 / 近战目标分类条件而现有条件形状不支持，
按数据纪律登记为边界。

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
Debian 13 XFCE VM → 定向配置单测真红真绿 →
`warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build` →
地图加载冒烟。纯配置变化沿用既有产物；日志与截图不入库，只报实测、不设数值阈值。

## Risks / Trade-offs

- [共享骨架条目拆分被误读为骨架收敛] → 拆分只改条目归属不改 code 归属，
  台账三分与骨架计数 90 在验收记录中前后复算并如实报告。
- [几率命中动作语义近似] → `setDamageTakenMultiplier(0)` 属本项目可表达口径的
  「忽略伤害」，`Ssk2` / `Ssk3` 的数量语义登记为边界，不声称与原版逐帧一致。
- [验证链成本] → 纯配置变化沿用现有 native binary，Java 变化才重编译，耗时如实记录。
- [文件集合相交] → D2 列独占文件，越界发现只写进验收记录。

## Migration Plan

无数据或配置迁移。顺序：四件套与前置只读复核 → 条目拆分与形状接线、
单测断言 → 里程碑 D4 验收链 → 验收记录与剩余边界 → 归档并同步主规格。

## Architecture Principles Compliance

- **SRP**：拆分、接线、单测、文档与验收记录各自独立成节，触及。
- **OCP**：以新增声明式条目扩展能力实现，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：派生 change 只经既有 abilitybuilder 链路与既有验收命令生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
