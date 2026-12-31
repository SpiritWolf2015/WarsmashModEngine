# Design

## Context

见 proposal.md 的 Why：缺口清单剩余 299 行 / 119 个 code，
`channelAbilities.json` 的 `['ANsu','Aams','Apsh','Auhf']` 共享引导条目
此前被 `2026-12-31-channel-threshold-precision` 明确留给后续。
本项目 abilitybuilder 已注册 `createTimedBuff` 的 `onAddActions` /
`onRemoveActions`、`createNonStackingStatBuff` / `addNonStackingStatBuff` /
`removeNonStackingStatBuff` / `getNonStackingStatBuffTypeFromString` /
`getAllowStackingKey` / `getLastCreatedNonStackingStatBuff` /
`getStoredNonStackingStatBuffByKey` / `storeValueLocally` /
`negativeFloat` / `getAbilityDataAsFloat` / `rawString`；
`generalPassives.json` 给出成对的创建 / 保存 / 移除 stat buff 先例，
`2026-12-31-cloud-fog-chance-threshold` 给出 buff 生命周期内挂 listener 的先例。

## Goals / Non-Goals

**Goals:**

- 按「共享条目逐 code 分发」口径拆出 `Apsh` 与 `Auhf`，用既有非叠加属性
  buff 形状接 `Hbn1` / `Hbn2` / `Uhf1`，数值一律经数据回调读取。
- 同步解析契约单测断言，沿用里程碑 D4 验收链，报告三分计数、
  `audit-abilities` 口径、表现绑定计数与缺口清单前后变化。
- 逐条登记剩余边界，不把字段近似接线冒充完整行为。

**Non-Goals:**

- 不新增生产 Java action / callback / condition / 模板类型，不改 P1 骨架计数口径，
  不做共享骨架条目的进一步拆分。
- 不改 414 台账口径、不改三分计数、不改共享行、不启用 `abilities_main`、
  不新增门禁脚本、不搬运 openwar3 的 TS 源码。
- 不设数值阈值、不虚构通过结论、不声称与原版行为逐帧一致。

## Decisions

### D1 code 集合与台账口径

沿用已归档里程碑 D1 的 414 个资产 code 与 `112 + 212 + 90 = 414` 三分口径。
本批 code 集合为 `ANsu`、`Aams`、`Apsh`、`Auhf`（`channelAbilities.json`），
语义来源为 1.27a `Units\AbilityMetaData.slk` 的 `useSpecific` 行与 `data` 列、
`Units\AbilityData.slk` 的 `DataA1`~`DataE1` 与 `UI\WorldEditStrings.txt` 标签：
`Apsh` 的 `Hbn1`（`data=1`，移动速度减少 (%)）/ `Hbn2`（`data=2`，攻击速度减少 (%)），
`Auhf` 的 `Uhf1`（`data=1`，攻击速度奖励 (%)）/ `Uhf2`（`data=2`，每秒伤害）。
拆分只改条目归属，不改 code 归属；每批复算 `behavior_ids=305`、`todo=0`
与表现绑定 id 数（本组可复算口径基线 51 / 302），骨架计数 90 不变。

### D2 文件集合：本 change 独占

| 类别 | 文件 |
|---|---|
| 配置（1） | `core/assets/abilityBehaviors/channelAbilities.json` |
| 解析契约单测（1） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/parser/ChannelAbilitiesConfigurationTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

该配置与单测不与任何已归档 change 的活动文件集合相交（已归档 change 不再编辑其
文件集合，仅本组按需刷新知识库结论）。共享行（`CODEBUDDY.md`、根 `build.gradle`、
`settings.gradle`、`.github/workflows/ci.yml`、`tools/check_all.py`）一律不动。

### D3 拆分与确定性接线形状

把 `['ANsu','Aams','Apsh','Auhf']` 拆成 `['ANsu','Aams']`、`['Apsh']`、
`['Auhf']` 三个同文件 `NORMAL_NOTARGET` 条目：前者保持原有
`onBeginCasting` / `onEndChannel` / `onEndCasting` 不变。
后两者沿用同族 `createTimedBuff(getFirstBuffId, getAbilityDuration)` +
`addBuff`，并给 `createTimedBuff` 补 `onAddActions` / `onRemoveActions`：
`Apsh` 的 `onAddActions` 依次
`createNonStackingStatBuff(buffType getNonStackingStatBuffTypeFromString(rawString MVSPDPCT),
stackingKey getAllowStackingKey, value negativeFloat(getAbilityDataAsFloat A))` +
`addNonStackingStatBuff(getBuffedUnit, getLastCreatedNonStackingStatBuff)` +
`storeValueLocally(rawString mspd, getLastCreatedNonStackingStatBuff)`，
再对 `rawString ATKSPD` 与 `negativeFloat(getAbilityDataAsFloat B)` 重复一遍
并以 `rawString aspd` 保存；
`Auhf` 的 `onAddActions` 用 `ATKSPD` + `getAbilityDataAsFloat A` 并保存为
`rawString aspd`。每个条目的 `onRemoveActions` 用
`removeNonStackingStatBuff(getBuffedUnit,
getStoredNonStackingStatBuffByKey(rawString <对应 key>))` 成对移除。
`buffType` 字符串为既有枚举名（`MVSPDPCT` / `ATKSPD`），
`negativeFloat` 表示「减少」，不是发明的资产数值；
全部资产数值经既有数据回调读取，不写成字面量。
stat buff 只经 buff 生命周期挂载与移除，游戏状态仍只在渲染线程访问，
20 Hz 固定步长不变。`Uhf2 每秒伤害` 需周期伤害与作用域判定，
与 `Aams` / `ANsu` 的既有缺口一起按数据纪律登记为边界。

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

- [共享引导条目拆分被误读为 code 归属变化] → 拆分只改条目归属，
  台账三分与骨架计数 90 在验收记录中前后复算并如实报告。
- [stat buff 未成对移除] → 每个创建动作配 `storeValueLocally` 与
  `removeNonStackingStatBuff`，单测断言覆盖移除形状。
- [枚举名近似] → `MVSPDPCT` / `ATKSPD` 是既有 `NonStackingStatBuffType` 枚举名，
  不新增枚举值、不改生产 Java。
- [验证链成本] → 纯配置变化沿用现有 native binary，Java 变化才重编译，耗时如实记录。

## Migration Plan

无数据或配置迁移。顺序：四件套与前置只读复核 → 条目拆分与形状接线、
单测断言 → 里程碑 D4 验收链 → 验收记录与剩余边界 → 归档并同步主规格。

## Architecture Principles Compliance

- **SRP**：拆分、接线、单测、文档与验收记录各自独立成节，触及。
- **OCP**：以新增声明式条目扩展能力实现，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：派生 change 只经既有 abilitybuilder 链路与既有验收命令生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
