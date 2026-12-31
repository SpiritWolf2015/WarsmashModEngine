# Design

## Context

`2026-12-31-pulverize-chance-threshold` 接上了 `Awar` 的 `War1`。
本轮在 Debian 13 XFCE VM 上以 1.27a 正版资产只读复核（本机路径不入仓）：

- `Units\AbilityMetaData.slk`：`Nrc1`（`data=1`，创造单位技能）、
  `Nrc2`（`data=2`，创建单位数量）专属 `ANrc`；
  `Nsi1`（`data=1`，攻击防止）、`Nsi2`（`data=2`，失误几率 (%)）、
  `Nsi3`（`data=3`，移动速度调整）、`Nsi4`（`data=4`，攻击速度调整）
  的 `useSpecific=ANsi,ACsi,ANdh,Aclf,AIse,AIfg`。
- `Units\AbilityData.slk`：`ANrc`（Rain of Chaos）行 `DataA1=ANin` / `DataB1=2`；
  `Aclf`（Cloud of Fog）行 `Dur1=30` / `Area1=300` /
  `DataA1=2` / `DataB1=0` / `DataC1=0` / `DataD1=0`。
- `channelAbilities.json` 中 `ANrc` / `Aclf` 共用一个 `NORMAL_POINTTARGET` 条目，
  `onEndCasting` 为 `createTimedBuff` + `addBuff` +
  `createTemporarySpellEffectOnUnit`；同一 `Data` 字母对两个 code 含义不同，
  不能在共享条目内按字母接线。
- `AbilityBuilderGsonBuilder` 已注册 `createTimedBuff`（含 `onAddActions` /
  `onRemoveActions`）、`createAttackPreDamageListener`、`if`、`f<`、
  `randomBoundedFloat`、`rawFloat`、`getAbilityDataAsFloat`、
  `preDamageListenerSetMiss`、`addAttackPreDamageListener`、
  `removeAttackPreDamageListener`、`getBuffedUnit`、`rawPriority`；
  `generalPassives.json` 给出 `f<` + `randomBoundedFloat(100)` +
  `getAbilityDataAsFloat A` 与 `preDamageListenerSetMiss` 的既有先例。
  `ABTimedBuff.onBuffAdd()` 以 `unit` 为 `caster` 执行 `onAddActions`，
  故 `getBuffedUnit` 在该槽内即 buff 持有者。

按更准确的「已用 `dataField`」口径复算，全量剩余 302 行 / 119 个 code。

## Goals / Non-Goals

**Goals:**

- 把共享条目按 code 拆成两个独立条目，再用既有播种随机阈值形状给 `Aclf`
  接 `Nsi2 失误几率 (%)`，数值一律经数据回调读取。
- 同步解析契约单测断言并沿用里程碑 D4 验收链，报告三分计数、
  `audit-abilities` 口径、表现绑定计数与缺口清单前后变化。
- 逐条登记剩余边界，不把字段近似接线冒充完整行为。

**Non-Goals:**

- 不新增生产 Java action / callback / condition / 模板类型，不改骨架计数口径，
  不把 `Assk` / `AIsb` 所在的骨架 / 多 id 共享条目纳入本批。
- 不改 414 台账口径、不改三分计数、不改共享行、不启用 `abilities_main`、
  不新增门禁脚本、不搬运 openwar3 的 TS 源码。
- 不设数值阈值、不虚构通过结论、不声称与原版行为逐帧一致。

## Decisions

### D1 code 集合与台账口径

沿用已归档里程碑 D1 的 414 个资产 code 与 `112 + 212 + 90 = 414` 三分口径。
本批 code 集合为 `ANrc`、`Aclf`（`channelAbilities.json`），语义来源为 1.27a
`Units\AbilityMetaData.slk` 的 `useSpecific` 行与 `data` 列、
`Units\AbilityData.slk` 的 `DataA1`~`DataD1` 与 `UI\WorldEditStrings.txt` 标签。
拆分只改条目归属，不改 code 归属；每批复算 `behavior_ids=305`、`todo=0`
与表现绑定 id 数（本组可复算口径基线 51 / 302），骨架计数 90 不变。

### D2 文件集合：本 change 独占

| 类别 | 文件 |
|---|---|
| 配置（1） | `core/assets/abilityBehaviors/channelAbilities.json` |
| 解析契约单测（1） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/parser/ChannelAbilitiesConfigurationTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

该配置不与任何已归档 change 的活动文件集合相交（已归档 change 不再编辑其文件集合，
仅本组按需刷新知识库结论）。共享行（`CODEBUDDY.md`、根 `build.gradle`、
`settings.gradle`、.github/workflows/ci.yml、`tools/check_all.py`）一律不动。

### D3 拆分与确定性接线形状

把 `['ANrc','Aclf']` 拆成两个同文件条目：`ANrc` 条目保持原有
`onBeginCasting` / `onEndChannel` / `onEndCasting` 动作不变；
`Aclf` 条目沿用相同 `NORMAL_POINTTARGET` 与引导动作，
`onEndCasting` 的 `createTimedBuff` 增 `onAddActions` / `onRemoveActions`：
`onAddActions` 内 `createAttackPreDamageListener` 的 `actions` 为
`if` + `f<` 比较 `randomBoundedFloat(rawFloat 100)` 与
`getAbilityDataAsFloat B`（`Nsi2 失误几率 (%)`），命中才
`preDamageListenerSetMiss(miss=rawBoolean true)`，随后
`addAttackPreDamageListener(targetUnit=getBuffedUnit, priority=STACKING,
listener=getLastCreatedAttackPreDamageListener)`；
`onRemoveActions` 用 `removeAttackPreDamageListener` 同参摘除。
`elseActions` 显式为空表；`DataB1=0` 即 0% 失误，资产数据下不改变既有行为。
`randomBoundedFloat` 经 `game.getSeededRandom().nextFloat(bound)` 取数，
与 `generalPassives.json` 先例同口径，保持 20 Hz 锁步确定性；
不引入未播种 RNG、墙钟时间或线程调度。全部数值经既有数据回调读取，
不写成字面量。`Nsi1` / `Nsi3` / `Nsi4` 与 `Nrc1` / `Nrc2` 无对应既有形状，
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

- [共享条目拆分影响加载顺序] → D3 在同一文件内拆分且 id 不重复，
  `loadAbilityBuilderFiles()` 不会覆盖；定向单测复核 id 集合与条目数。
- [失误作用对象与原版不一致] → 只按 `Nsi2` 字段名接到 buff 持有者的
  pre-damage listener，登记为边界，不声称逐帧一致。
- [破坏锁步确定性] → D3 只用经 `simulation.getSeededRandom()` 的既有回调。
- [台账口径漂移] → D1 复算三分计数与 `audit-abilities` 口径，拆分不改 code 归属。

## Migration Plan

无数据或 API 迁移，无依赖变化，无构建配置变化。上线顺序：四件套 →
按 D3 拆分与接线、单测断言 → 里程碑 D4 验收链 → 验收记录与剩余边界 →
独立归档并同步主规格。回滚：把 D2 的配置与单测恢复到基线即回到升级前的共享条目台账，
不影响已归档 change。

## Architecture Principles Compliance

- **SRP**：条目拆分、几率阈值、单测断言与文档各自独立成节，触及。
- **OCP**：以声明式配置组合扩展既有解释器能力，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：只经既有 abilitybuilder 链路与既有验收命令生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
- 冻结项复核：不新增 `tools/checks/check_*.py`、不改 16 项门禁数量 / 8 评审维度 /
  CI 步骤 / AOT 元数据 / 依赖版本线 / 热更语法子集与 2000/200 有效行红线；
  本 change 无生产 Java 改动，H1/H2/H3/H4 与可热更 Java 25 语法子集保持硬门禁不变。
