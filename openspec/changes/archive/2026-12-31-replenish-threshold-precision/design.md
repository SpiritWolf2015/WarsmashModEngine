# Design

## Context

`2026-12-31-channel-threshold-precision` 接上了 `Arpb` 的 `Rpb3` / `Rpb4`。
本轮在 Debian 13 XFCE VM 上以 1.27a 正版资产只读复核（本机路径不入仓）：

- `Units\AbilityMetaData.slk`：`Rej1`（`data=1`，生命值取得）的 `useSpecific`
  含 `Arpl`；`Rej2`（`data=2`，魔法点取得）的 `useSpecific` 含 `Arpm`；
  `Rpb3`（`data=3`，最小生命要求）的 `useSpecific=Arpb,Arpl`；
  `Rpb4`（`data=4`，最小魔法要求）的 `useSpecific=Arpb,Arpm`；
  `Rpb5`（`data=5`，施法者所控制的最多单位数量）与
  `Rpb6`（`field=Cast`，最多可影响到的单位）同属三者。
- `Units\AbilityData.slk`：`Arpl`（Replenish (Life)）行
  `Area1=700` / `DataA1=10` / `DataC1=0` / `DataE1=5`；
  `Arpm`（Replenish (Mana)）行 `Area1=700` / `DataB1=3` / `DataD1=0` / `DataE1=5`。
- `undeadUnitActives.json` 中 `Arpl` / `Arpm` 各为单 id `NORMAL_NOTARGET` 条目，
  `specialFields.bufferManaRequired` 已用 `getAbilityDataAsInteger E`（`Rpb5`），
  `iterationActions` 外层 `if` 的 `i<` + `getAbilityCastTimeAsInteger` 已表达
  `Rpb6 最多可影响到的单位`；内层分别有 `heal(getAbilityDataAsFloat A)` 与
  `addMp(getAbilityDataAsFloat B)`。
- `AbilityBuilderGsonBuilder` 已注册 `if`、`f>=`、`getUnitCurrentHp`、
  `getUnitCurrentMana`；`ABActionIf.runAction` 要求 `thenActions` 与
  `elseActions` 均非 null。

按更准确的「已用 `dataField`」口径复算，全量剩余 307 行 / 122 个 code，
其中 `undeadUnitActives.json` 仅剩 `Arpl Rpb3(C)` 与 `Arpm Rpb4(D)` 两条。

## Goals / Non-Goals

**Goals:**

- 按已确认的 `useSpecific` 行与 `data` 列，用既有阈值形状给 `Arpl` / `Arpm`
  接最小生命 / 最小魔法要求，数值一律经数据回调读取。
- 新增解析契约单测并沿用里程碑 D4 验收链，报告三分计数、
  `audit-abilities` 口径、表现绑定计数与缺口清单前后变化。
- 逐条登记剩余边界，不把字段近似接线冒充完整行为。

**Non-Goals:**

- 不新增生产 Java action / callback / condition / 模板类型，不做共享条目拆分，
  不改 `specialFields.bufferManaRequired` 与既有 `i<` 数量门槛。
- 不改 414 台账口径、不改三分计数、不改共享行、不启用 `abilities_main`、
  不新增门禁脚本、不搬运 openwar3 的 TS 源码。
- 不设数值阈值、不虚构通过结论、不声称与原版行为逐帧一致。

## Decisions

### D1 code 集合与台账口径

沿用已归档里程碑 D1 的 414 个资产 code 与 `112 + 212 + 90 = 414` 三分口径。
本批 code 集合为 `Arpl`、`Arpm`（`undeadUnitActives.json`），语义来源为 1.27a
`Units\AbilityMetaData.slk` 的 `useSpecific` 行与 `data` 列、
`Units\AbilityData.slk` 的 `DataA1`~`DataE1` 与 `UI\WorldEditStrings.txt` 标签。
每批复算 `behavior_ids=305`、`todo=0` 与表现绑定 id 数（本组可复算口径基线 51 / 302）。

### D2 文件集合：本 change 独占

| 类别 | 文件 |
|---|---|
| 配置（1） | `core/assets/abilityBehaviors/undeadUnitActives.json` |
| 解析契约单测（1，新增） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/parser/UndeadUnitActivesConfigurationTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

该配置不与任何已归档 change 的活动文件集合相交（已归档 change 不再编辑其文件集合，
仅本组按需刷新知识库结论）。共享行（`CODEBUDDY.md`、根 `build.gradle`、
`settings.gradle`、.github/workflows/ci.yml、`tools/check_all.py`）一律不动。

### D3 语义来源与确定性接线形状

`Arpl` 的外层 `if`（`i<` 数量门槛）的 `thenActions` 内，把平铺的
`heal(getAbilityDataAsFloat A)` 替换为 `if` + `f>=` 比较
`getUnitCurrentHp(getEnumUnit)` 与 `getAbilityDataAsFloat C`
（`Rpb3 最小生命要求`），命中才 `heal`；`Arpm` 同样把
`addMp(getAbilityDataAsFloat B)` 替换为 `if` + `f>=` 比较
`getUnitCurrentMana(getEnumUnit)` 与 `getAbilityDataAsFloat D`
（`Rpb4 最小魔法要求`），命中才 `addMp`。
每个 `if` 都显式给出 `thenActions` 与 `elseActions`（后者为空表）。
全部数值经既有数据回调读取，不写成字面量；升级在**同一配置文件内**替换既有近似
条目，避免同一 id 出现在两个文件造成 `loadAbilityBuilderFiles()` 覆盖顺序不确定。
随机数仍用 `simulation.getSeededRandom()`，游戏状态仍只在渲染线程访问，
网络线程仍通过 `Gdx.app.postRunnable()` 回交，20 Hz 固定步长不变。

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

- [阈值方向与原版不一致] → D3 按字段名的字面读法「达到要求才生效」接线，
  资产数据下 `DataC=0` / `DataD=0` 即无门槛，不声称逐帧一致。
- [把字段近似接线冒充完整行为] → D3 只接确认语义行与既有形状直接对应者，
  `Rpb5` / `Rpb6` 记为既有覆盖而非新接线。
- [台账口径漂移] → D1 复算三分计数与 `audit-abilities` 口径，精度升级不改 code 归属。
- [破坏锁步确定性] → D3 限定既有数据回调与模板，不改 simulation / 渲染线程状态。

## Migration Plan

无数据或 API 迁移，无依赖变化，无构建配置变化。上线顺序：四件套 →
按 D3 接线与单测断言 → 里程碑 D4 验收链 → 验收记录与剩余边界 →
独立归档并同步主规格。回滚：把 D2 的配置与单测恢复到基线即回到升级前的近似接线台账，
不影响已归档 change。

## Architecture Principles Compliance

- **SRP**：阈值条件、单测断言与文档各自独立成节，触及。
- **OCP**：以声明式配置组合扩展既有解释器能力，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：只经既有 abilitybuilder 链路与既有验收命令生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
- 冻结项复核：不新增 `tools/checks/check_*.py`、不改 16 项门禁数量 / 8 评审维度 /
  CI 步骤 / AOT 元数据 / 依赖版本线 / 热更语法子集与 2000/200 有效行红线；
  本 change 无生产 Java 改动，H1/H2/H3/H4 与可热更 Java 25 语法子集保持硬门禁不变。
