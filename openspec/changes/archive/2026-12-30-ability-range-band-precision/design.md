# Design

## Context

已归档里程碑 `2026-12-27-ability-completion-milestone` 固化了 414 个资产 code 的
互斥三分台账（`112 Java 硬编码 + 212 字段近似接线 + 90 限时状态骨架 = 414`）、
派生契约与 D4 验收链；精度续作 `2026-12-27-ability-precision-continuation`
把「语义行字段 vs 配置已用 `dataField`」缺口中无既有形状者登记为形状缺口，
并判定 `hostileDotAuras.json` 的 `Eim3` 与 `Tdg2`~`Tdg5` 需要新增 Java 形状。

本轮在 Debian 13 XFCE VM 上以 1.27a 正版资产只读复核，结论如下（本机路径不入仓）：

- `Units\AbilityMetaData.slk` 表头 X1=`ID`、X2=`field`、X3=`slk`、X6=`data`、
  X8=`displayName`、X23=`useSpecific`；`Atdg` 专属 5 行 `Tdg1`~`Tdg5`
  的 X6 依次为 1~5，即 `DataA`~`DataE`；`ANpi` / `Apig` 的 `Eim3` X6=3，即 `DataC`。
- `UI\WorldEditStrings.txt`：`Tdg1`=每秒伤害、`Tdg2`=中等伤害范围、
  `Tdg3`=中等的每秒伤害值、`Tdg4`=小伤害范围、`Tdg5`=较小的每秒伤害值；
  `Eim2`=每秒魔法消耗、`Eim3`=魔法缓冲要求。
- `Units\AbilityData.slk` 的 `Atdg` 行：`Area1=650`、`DataA1=7`、`DataB1=125`、
  `DataC1=50`、`DataD1=0`、`DataE1=0`；`ANpi` / `Apig` 行 `DataA1=10`、
  `DataB1=0`、`DataC1=0`。公开的龙卷风效果描述（中心 50 / 周围 7 每秒）与
  「中等伤害范围 125 内取中等的每秒伤害值、其余取每秒伤害」的读法一致；
  本 change 只按字段语义接线，不据此声称与原版逐帧一致。
- `AbilityBuilderGsonBuilder` 已注册 `if`、`f<=`、`f>=`、
  `getDistanceBetweenLocations`、`getUnitLocation`、`getUnitCurrentMana`、
  `getAbilityDataAsFloat`、`damageTarget`、`subtractMp`，无需新增生产 Java。

因此 `hostileDotAuras.json` 的 8 条缺口中 7 条可用既有形状表达，
仅 `Aapl` 的 `Apl3 灾祸守卫持续时间` 无对应既有形状。

## Goals / Non-Goals

**Goals:**

- 按已确认的 `useSpecific` 行与 `data` 列，用既有形状给 `Atdg` 接距离分级周期伤害、
  给 `ANpi` / `Apig` 接魔法缓冲门槛，数值一律经数据回调读取。
- 同步解析契约单测断言，沿用里程碑 D4 验收链，报告三分计数、
  `audit-abilities` 口径、表现绑定计数与本文件缺口清单前后变化。
- 逐条登记剩余边界，不把字段近似接线冒充完整行为。

**Non-Goals:**

- 不新增生产 Java action / callback / condition / 模板类型，不做共享骨架条目拆分，
  不做 ubersplat 调用点与 `Effectart` / `Specialart` 槽位的 Java 接线。
- 不改 414 台账口径、不改三分计数、不改 `CAbilityData` 按 `code` 查表语义、
  不改共享行、不启用 `abilities_main`、不新增门禁脚本、不搬运 openwar3 的 TS 源码。
- 不设数值阈值、不虚构通过结论、不声称与原版行为逐帧一致。

## Decisions

### D1 code 集合与台账口径

本组不另立台账：沿用已归档里程碑 D1 的 414 个资产 code 与
`112 + 212 + 90 = 414` 三分口径；`Bmil` / `ushd` 两个非资产 id 按口径排除。
本批 code 集合为 `Atdg`、`ANpi`、`Apig` 三个 `hostileDotAuras.json` 条目，
语义来源为 1.27a `Units\AbilityMetaData.slk` 的 `useSpecific` 行与 `data` 列，
取值来源为 `Units\AbilityData.slk` 与 `UI\WorldEditStrings.txt`。
每批复算 `behavior_ids=305`、`todo=0` 与表现绑定 id 数（本组可复算口径基线 51 / 302）。

### D2 文件集合：本 change 独占

| 类别 | 文件 |
|---|---|
| 配置（1） | `core/assets/abilityBehaviors/hostileDotAuras.json` |
| 解析契约单测（1） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/parser/HostileDotAuraConfigurationTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

该配置与单测不与任何已归档 change 的活动文件集合相交（已归档 change 不再编辑其
文件集合，仅本组按需刷新知识库结论）。共享行（`CODEBUDDY.md`、根 `build.gradle`、
`settings.gradle`、.github/workflows/ci.yml`、`tools/check_all.py`）一律不动，
越界发现只写进验收记录。

### D3 语义来源与确定性接线形状

`Atdg` 的 `periodicActions` 以 `if` + `f<=` 比较
`getDistanceBetweenLocations(getUnitLocation(getBuffCastingUnit),
getUnitLocation(getBuffedUnit))` 与 `getAbilityDataAsFloat B`（`Tdg2 中等伤害范围`），
命中则 `damageTarget(getAbilityDataAsFloat C)`（`Tdg3 中等的每秒伤害值`）；
否则再用同样距离与 `getAbilityDataAsFloat D`（`Tdg4 小伤害范围`）比较，
命中则 `damageTarget(getAbilityDataAsFloat E)`（`Tdg5 较小的每秒伤害值`），
其余取 `damageTarget(getAbilityDataAsFloat A)`（`Tdg1 每秒伤害`）。
`ABActionIf.runAction` 要求 `thenActions` 与 `elseActions` 均非 null，
故每个 `if` 都显式给出两组动作。

`ANpi` / `Apig` 的 `periodicActions` 在既有
`damageTarget(getAbilityDataAsFloat A)`（`Eim1 每个间隔时间的伤害`）之后，
用 `if` + `f>=` 比较 `getUnitCurrentMana(getBuffCastingUnit)` 与
`getAbilityDataAsFloat C`（`Eim3 魔法缓冲要求`），
命中才执行既有 `subtractMp(getBuffCastingUnit, getAbilityDataAsFloat B)`
（`Eim2 每秒魔法消耗`），否则动作表为空。

全部数值经既有数据回调读取，不写成字面量；升级在**同一配置文件内**替换既有近似
条目，避免同一 id 出现在两个文件造成 `loadAbilityBuilderFiles()` 覆盖顺序不确定。
随机数仍用 `simulation.getSeededRandom()`，游戏状态仍只在渲染线程访问，
网络线程仍通过 `Gdx.app.postRunnable()` 回交，20 Hz 固定步长不变；
本批不触碰 simulation Java，只在既有声明式解释器内组合纯函数式条件与数据回调。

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

- [距离分级读法与原版不一致] → D3 只按已确认的字段名与数值接线，公开效果描述仅作旁证，
  不声称逐帧一致，验收记录写明读法。
- [把字段近似接线冒充完整行为] → D3 只接语义行与既有形状直接对应者，
  `Apl3` 逐条登记为边界。
- [台账口径漂移] → D1 复算三分计数与 `audit-abilities` 口径，精度升级不改 code 归属。
- [与已归档文件集合相交] → D2 声明独占配置与单测，越界只写进报告。
- [破坏锁步确定性] → D3 限定既有数据回调与模板，不改 simulation / 渲染线程状态。

## Migration Plan

无数据或 API 迁移，无依赖变化，无构建配置变化。上线顺序：四件套 →
按 D3 接线与单测断言 → 里程碑 D4 验收链 → 验收记录与剩余边界 →
独立归档并同步主规格。回滚：把 D2 的配置与单测恢复到基线即回到升级前的近似接线台账，
不影响已归档 change。

## Architecture Principles Compliance

- **SRP**：距离分级、魔法缓冲门槛、单测断言与文档各自独立成节，触及。
- **OCP**：以声明式配置组合扩展既有解释器能力，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：只经既有 abilitybuilder 链路与既有验收命令生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
- 冻结项复核：不新增 `tools/checks/check_*.py`、不改 16 项门禁数量 / 8 评审维度 /
  CI 步骤 / AOT 元数据 / 依赖版本线 / 热更语法子集与 2000/200 有效行红线；
  本 change 无生产 Java 改动，H1/H2/H3/H4 与可热更 Java 25 语法子集保持硬门禁不变。
