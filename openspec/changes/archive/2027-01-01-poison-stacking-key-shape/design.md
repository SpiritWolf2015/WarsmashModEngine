# Design

## Context

见 proposal.md 的 Why：缺口清单剩余 278 行 / 116 个 code，
`unitAttackModifiers.json` 的 `Apoi` / `Apo2` / `Aven` / `Aspo`
各只剩 `Poi4` / `Spo4`（叠加类型）一条边界。
`2026-12-31-poison-slow-stat-buff-wiring` 给两个条目的
`createTimedTickingBuff` 补了 `onAddActions` / `onRemoveActions`，
用 `createNonStackingStatBuff` 接上四条因素列，但四处
`stackingKey` 都是 `getAllowStackingKey`，与 `dataField D` 无关。
`NonStackingStatBuff` 的 `ALLOW_STACKING_KEY` 允许同键叠加，
其余固定键让同类属性按既有 `CUnit` 合并口径不叠加；
`ABCallbackGetAbilityDataAsInteger` 给出从 `LEVELDATA` / `CURRENTLEVEL`
读 `dataField` 整数（`-` 视作 0）的先例，
`2026-12-31-unit-classification-condition-shape` 与
`2026-12-31-hardened-skin-damage-shape` 给出「补最小 Java 形状 +
契约单测 + 变更行覆盖率门禁」的既有先例。

## Goals / Non-Goals

**Goals:**

- 新增一个最小 `ABStringCallback` 顶层类型与注册行，用 `dataField D`
  的 `stackFlags` 位标记选择 `MVSPDPCT` / `ATKSPD` 的叠加键，
  数值一律经等级数据读取。
- 同步解析契约单测与新增回调的分支契约单测，沿用里程碑 D4 验收链，
  报告三分计数、`audit-abilities` 口径、表现绑定计数、缺口清单与
  覆盖率 / 变更行门禁。
- 逐条登记剩余边界，不把字段近似接线冒充完整行为。

**Non-Goals:**

- 不新增其它生产 Java action / condition / 模板类型，
  不改 `CUnit` / `NonStackingStatBuff` / `ABTimedTickingBuff`
  的既有字段与方法，不改 `CAbilityData` 按 `code` 查表语义，
  不改共享行、不启用 `abilities_main`、不新增门禁脚本、
  不搬运 openwar3 的 TS 源码。
- 不改 414 台账口径、不改三分计数、不改骨架计数口径。
- 不设数值阈值、不虚构通过结论、不声称与原版行为逐帧一致。

## Decisions

### D1 code 集合与台账口径

沿用已归档里程碑 D1 的 414 个资产 code 与 `112 + 212 + 90 = 414` 三分口径。
本批 code 集合为 `Apoi`、`Apo2`、`Aven`、`Aspo`（`unitAttackModifiers.json`），
语义来源为 1.27a `Units\AbilityMetaData.slk` 的 `useSpecific` / `data` /
`type` 列、`Units\AbilityData.slk` 的 `DataD1` 与
`UI\WorldEditStrings.txt` 标签：`Poi4` / `Spo4`（`data=4`，叠加类型，
`type=stackFlags`）的 `useSpecific` 为
`Apoi,Apo2,Aven,ACvs,ANpa` 与 `Aspo`；四个目标 code 的 `DataD1=1`；
`WESTRING_UE_STACKFLAGS_DAMAGE` / `MOVEMENT` / `ATTACKRATE` / `KILLUNIT`
在 `UI\WorldEditStrings.txt` 的 5653–5656 行依次为伤害 / 移动 /
攻击率 / 杀死单位，对应位序 1 / 2 / 4 / 8（`ANpa` 的 `DataD1=8`
与杀死单位后召唤一致）。
本批不拆条目、不改 code 归属；每批复算 `behavior_ids=305`、`todo=0`
与表现绑定 id 数（本组可复算口径基线 51 / 302），骨架计数 90 不变。

### D2 文件集合：本 change 独占

| 类别 | 文件 |
|---|---|
| 新增 Java（1） | `core/src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/behavior/callback/stringcallbacks/ABCallbackGetStackingKeyFromAbilityData.java` |
| 注册（1） | `core/src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/core/AbilityBuilderGsonBuilder.java` |
| 配置（1） | `core/assets/abilityBehaviors/unitAttackModifiers.json` |
| 单测（2） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/parser/StackingKeyFromAbilityDataContractTest.java`、`UnitAttackModifierConfigurationTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

该配置与单测不与任何已归档 change 的活动文件集合相交（已归档 change 不再编辑其
文件集合，仅本组按需刷新知识库结论）。`AbilityBuilderGsonBuilder.java`
只增一条 import 与一条 `registerSubtype` 调用，
按增量 ratchet「改动到哪个文件就收敛哪个文件」处理。
共享行（`CODEBUDDY.md`、根 `build.gradle`、`settings.gradle`、
`.github/workflows/ci.yml`、`tools/check_all.py`）一律不动。

### D3 最小叠加键形状与确定性接线

新增 `ABCallbackGetStackingKeyFromAbilityData extends ABStringCallback`，
字段为 `DataFieldLetter dataField`、`String flag`、
`ABStringCallback nonStackingKey`：`callback` 只从
`ABLocalStoreKeys.LEVELDATA` / `CURRENTLEVEL` 读取
`levelData.get(level - 1).getData().get(dataField.getIndex())`
（`-` 视作 0，与既有整数回调一致），按 `flag` 的位判定：
命中 `flags & bit` 返回 `NonStackingStatBuff.ALLOW_STACKING_KEY`，
否则返回 `nonStackingKey.callback(...)`。位序只在形状内部按
`DAMAGE=1` / `MOVEMENT=2` / `ATTACKRATE=4` / `KILLUNIT=8` 用
`if-else` 表达，不用 `switch`，不读系统时间、不引入随机源。

`unitAttackModifiers.json` 两个毒球条目的四处 `stackingKey`：

| 条目 | buffType | flag | nonStackingKey |
|---|---|---|---|
| `['Apoi','Apo2','Aven']` | `ATKSPD` | `ATTACKRATE` | `poisonAttackRate` |
| `['Apoi','Apo2','Aven']` | `MVSPDPCT` | `MOVEMENT` | `poisonMovement` |
| `['Aspo']` | `MVSPDPCT` | `MOVEMENT` | `poisonMovement` |
| `['Aspo']` | `ATKSPD` | `ATTACKRATE` | `poisonAttackRate` |

四处都带 `dataField D`，`onAddActions` / `onRemoveActions` 的
`createNonStackingStatBuff` / `addNonStackingStatBuff` /
`storeValueLocally` / `removeNonStackingStatBuff` 结构与
`negativeFloat(getAbilityDataAsFloat B / C)` 数值回调不变。
四个目标 code 的 `DataD1=1` 只有伤害位，因此按此口径
移动 / 攻击率减速 buff 改用固定键（不叠加），
伤害 dot 仍由既有 ticking buff 每层独立结算。
`[取舍]` 位序由四个本地化标签顺序与 `ANpa` 的 `DataD1=8`
推定，属本项目可表达口径，不声称与原版逐帧一致；
不把「按攻击者叠加」的完整行为冒充已复刻。
`ANpa` 的 `Poi4` 与其余无既有形状的字段按数据纪律登记边界。

### D4 参考项目对照（矩阵 T2）

按 `docs/references/UPSTREAM.md` 矩阵 T2，逐条给出借鉴 / 不借鉴 / 许可理由与可核验锚：

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 逐 code 语义注册表与数值分离 | `openwar3/src/sim/spells.ts:1814`、`openwar3/src/data/abilities.ts:680` | 按 base `code` 查表、数值由等级数据提供的纪律 | 不复制约 200 个 handler 体；本项目按 `code` 查表分派 |
| 数据纪律 | `openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按 `useSpecific` 读 `Data` 列、不凭技能名猜列、不发明数值 | `AGENTS.md:144` 的「Warsmash: study, don't lift」划定只读边界；其 docs 结论标 `[待核]` |
| orb / 毒语义 | `openwar3/src/sim/orbs.ts:38`、`openwar3/docs/abilities-audit.md:1` | `runOrbPart` / `applyPoison` 的毒族字段分派形态 | 不复制 TS 源码；`stackFlags` 位序仍以本项目 1.27a 资产标签为准 |
| 统一分派入口 | `openwar3/src/sim/world.ts:22099` | 施法 / 投射物命中 / orb / 自动施法复用同一入口的分发形态 | 不改 `CAbilityData.getAbilityType()` 的按 `code` 查表语义 |

结论落回 `docs/porting/comparison/01-技能完成度与openwar3对照.md` 的既有篇目
（就地刷新正文与锚、编号只增不重排），不新建 token、不改矩阵。

### D5 验收链沿用已归档里程碑 D4

本机 `python tools/checks/check_java_format.py --base origin/main` /
`python tools/checks/check_openspec.py` / `python tools/check_all.py` /
`openspec validate <change> --strict` / `openspec validate --all --strict` →
本地提交并报告 hash（明确**未推送**）→ 按 VM 同步口径全量同步到
Debian 13 XFCE VM → 定向单测与新增契约单测真红真绿 →
`warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build` →
地图加载冒烟。含生产 Java 变化时按 VM 重编译与覆盖率 / 变更行门禁实测；
日志与截图不入库，只报实测、不设数值阈值。

## Risks / Trade-offs

- [stackFlags 位序推定] → 位序只在形状内以 `if-else` 表达，
  由 1.27a 四个 `WESTRING_UE_STACKFLAGS_*` 标签顺序与 `ANpa` 的
  `DataD1=8` 印证，登记为取舍，不声称与原版逐帧一致。
- [新增形状未覆盖] → 新增契约单测覆盖注册与位命中 / 未命中 / 各标签分支，
  变更行门禁按实测记录。
- [叠加键只影响减速 buff] → 伤害 dot 的 ticking buff 结构本批不动，
  「按攻击者叠加」的完整行为仍登记为边界。
- [验证链成本] → 含生产 Java 变化，VM 重编译与覆盖率门禁耗时如实记录。

## Migration Plan

无数据或配置迁移。顺序：四件套与前置只读复核 → 新增形状、注册、
配置接线、单测与文档 → 里程碑 D4 验收链 → 验收记录与剩余边界 →
归档并同步主规格。

## Architecture Principles Compliance

- **SRP**：形状、注册、接线、单测、文档与验收记录各自独立成节，触及。
- **OCP**：以新增只读回调扩展叠加键表达，不改 `CUnit` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：派生 change 只经既有 abilitybuilder 链路与既有验收命令生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
