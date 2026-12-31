# Design

## Context

`2026-12-30-ability-range-band-precision` 把 `hostileDotAuras.json` 的
「语义行字段 vs 配置已用 `dataField`」缺口收敛到 `Aapl` 的 `Apl3` 一条。
本轮在 Debian 13 XFCE VM 上以 1.27a 正版资产只读复核（本机路径不入仓）：

- `Units\AbilityMetaData.slk` 中 `Aapl` 专属行：`Apl1`（`data=1`，光环持续时间）、
  `Apl2`（`data=2`，每秒伤害）、`Apl3`（`data=3`，灾祸守卫持续时间）、
  `Aplu`（`field=UnitID`，灾祸守卫单位类型）。
- `Units\AbilityData.slk`（`war3.mpq`）的 `Aura - Plague (Abomination)` 行：
  `Area1=176`、`Data11=120`、`Data12=1`、`Data13=10`。
- 既有注册形状：`createUnit`（`id` / `playerIndex` / `loc` / `facing`）、
  `getAbilityUnitId`（读 `UnitID1`）、`getUnitLocation`、
  `createTimedLifeBuff`（`buffId` / `duration` / `explode`）、
  `getAbilityDataAsFloat`、`rawBoolean`、`addBuff`、`getLastCreatedUnit`、
  `getLastCreatedBuff`、`getFirstBuffId`；`summonedWards.json` 的 `Aeye` / `Ahwd` /
  `Asta` / `ANto` 已给出「先建限时生命 buff、再建单位、再挂 buff」的先例。
- `CAbilityAbilityBuilderAuraTemplate` 只有 `addToAuraActions` /
  `updateAuraLevelActions` / `removeFromAuraActions` 三个槽，
  `onAdd()` 只初始化 `auraGroup` 与 `localStore`，没有能力加到单位时执行一次的动作槽；
  `addToAuraActions` 对每个进入光环的单位各跑一次，不能用来生成守卫。

因此唯一的形状缺口是 AURA 模板的 `onAddActions` 槽，而不是新动作 / 回调 / 条件类型。

## Goals / Non-Goals

**Goals:**

- 给 AURA 模板补最小 `onAddActions` 形状，并用既有形状把 `Apl3` 接成
  守卫单位的限时生命，数值一律经数据回调读取。
- 同步解析契约单测与新增模板执行契约单测，沿用里程碑 D4 验收链，
  报告三分计数、`audit-abilities` 口径、表现绑定计数、缺口清单与覆盖率 / 变更行门禁。
- 逐条登记剩余边界，不把字段近似接线冒充完整行为。

**Non-Goals:**

- 不新增 `AbilityBuilderTemplateType` 枚举值，不改 `CAbilityData` 按 `code` 查表语义，
  不改共享行、不启用 `abilities_main`、不新增门禁脚本、不搬运 openwar3 的 TS 源码。
- 不改 414 台账口径、不改三分计数、不改其它模板类型与动作槽的行为。
- 不设数值阈值、不虚构通过结论、不声称与原版行为逐帧一致。

## Decisions

### D1 code 集合与台账口径

沿用已归档里程碑 D1 的 414 个资产 code 与 `112 + 212 + 90 = 414` 三分口径，
`Bmil` / `ushd` 两个非资产 id 按口径排除。本批 code 集合为
`Aapl`（`hostileDotAuras.json` 第一个条目），语义来源为 1.27a
`Units\AbilityMetaData.slk` 的 `useSpecific` 行与 `data` 列、
`Units\AbilityData.slk` 的 `Data13` 列与 `UI\WorldEditStrings.txt` 标签。
每批复算 `behavior_ids=305`、`todo=0` 与表现绑定 id 数（本组可复算口径基线 51 / 302）。

### D2 文件集合：本 change 独占

| 类别 | 文件 |
|---|---|
| 生产 Java（4） | `AbilityBuilderParserTemplateFields.java`、`AbilityBuilderParser.java`、`CAbilityTypeAbilityTemplateBuilder.java`、`CAbilityAbilityBuilderAuraTemplate.java`（均在 `core/src/.../abilitybuilder/` 下） |
| 配置（1） | `core/assets/abilityBehaviors/hostileDotAuras.json` |
| 单测（3） | `HostileDotAuraConfigurationTest.java`、新增 `AuraOnAddActionsContractTest.java` 与具名辅助类 `RecordingABAction.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

这些文件不与任何已归档 change 的活动文件集合相交（已归档 change 不再编辑其文件集合，
仅本组按需刷新知识库结论）。共享行（`CODEBUDDY.md`、根 `build.gradle`、
`settings.gradle`、.github/workflows/ci.yml、`tools/check_all.py`）一律不动，
越界发现只写进验收记录。触及的两个既有 Java 文件的存量格式缺陷按增量 ratchet
「改动到哪个文件就收敛哪个文件」做结构等价排版整改，不改语义。

### D3 最小 Java 形状与确定性接线

`AbilityBuilderParserTemplateFields` 增 `List<ABAction> onAddActions` 与取值 / 赋值，
`AbilityBuilderParser` 增同名代理方法；`CAbilityTypeAbilityTemplateBuilder` 的
两处 `AURA` 构造把 `parser.getOnAddActions()` 追加为末位参数；
`CAbilityAbilityBuilderAuraTemplate` 增同名字段、构造器末位参数，
并在 `onAdd()` 初始化 `auraGroup` / `localStore` 之后按既有 `ABAction` 顺序
逐个 `runAction(game, unit, localStore, castId)`，空列表不执行任何动作。
不新增顶层类型、不新增 lambda / 方法引用 / 匿名类 / switch，
H1/H2/H3/H4 与 2000/200 有效行红线不变；新增手写注释用简体中文。

`Aapl` 的 `onAddActions` 按 `summonedWards.json` 先例接线：
`createTimedLifeBuff(getFirstBuffId, getAbilityDataAsFloat C, rawBoolean false)` →
`createUnit(getAbilityUnitId, getUnitLocation(getCastingUnit))` →
`addBuff(getLastCreatedUnit, getLastCreatedBuff)`。
`Apl3`（`DataC`）只作守卫限时生命的长度，`Aplu`（`UnitID1`）只作守卫单位类型，
不写成字面量；`createTimedLifeBuff` 的 `explode` 为必填回调，按先例取 `false`。
随机数仍用 `simulation.getSeededRandom()`，游戏状态仍只在渲染线程访问，
网络线程仍通过 `Gdx.app.postRunnable()` 回交，20 Hz 固定步长不变。
`[取舍]` 在 `onAdd()` 生成守卫是本项目能力生命周期内可表达的一次性挂钩，
不是对原版「瘟疫云触发时机」的逐帧复刻；公开效果描述只作旁证，登记为剩余边界。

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

- [onAdd 触发时机与原版不一致] → D3 明确只在能力加到单位时执行一次，
  登记为剩余边界，不声称逐帧一致。
- [格式整改改变语义] → D2/D3 只做结构等价排版，配合真红真绿与模板执行契约单测复核。
- [把字段近似接线冒充完整行为] → D3 只接确认语义行与既有形状，其余登记边界。
- [台账口径漂移] → D1 复算三分计数与 `audit-abilities` 口径，接线不改 code 归属。
- [破坏锁步确定性] → D3 限定既有数据回调与动作，不改 simulation / 渲染线程状态。
- [变更行覆盖率] → 新增模板执行契约单测覆盖 `onAddActions` 的构造传递与执行路径。

## Migration Plan

无数据或 API 迁移，无依赖变化，无构建配置变化。上线顺序：四件套 →
按 D3 补形状与接线、单测断言 → 里程碑 D4 验收链 → 验收记录与剩余边界 →
独立归档并同步主规格。回滚：把 D2 的 4 个 Java 文件、配置与单测恢复到基线
即回到升级前的近似接线台账，不影响已归档 change。

## Architecture Principles Compliance

- **SRP**：模板字段声明、构造传递、执行时点与配置接线各自独立成节，触及。
- **OCP**：以新增一次性动作槽扩展 AURA 模板能力，不改既有动作槽与分派流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：只经既有 `ABAction` 组合与既有验收命令生效，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
- 冻结项复核：不新增 `tools/checks/check_*.py`、不改 16 项门禁数量 / 8 评审维度 /
  CI 步骤 / AOT 元数据 / 依赖版本线 / 热更语法子集与 2000/200 有效行红线；
  新增 Java 遵守 H1/H2/H3/H4 与可热更 Java 25 语法子集。
