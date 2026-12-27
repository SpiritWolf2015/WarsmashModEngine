# Design

## Context

已归档里程碑 `openspec/changes/archive/2026-12-27-ability-completion-milestone/`
固化了 414 个资产 code 的互斥三分台账（`112 Java 硬编码 + 212 字段近似接线 +
90 限时状态骨架 = 414`）、派生契约与 D4 验收链。P2/P3/P4 四批精度升级、
P5 两批表现绑定与 P6 收尾均已完成并归档，六份主规格入库。

归档记录仍留下可核验的剩余边界：按 1.27a `Units\AbilityMetaData.csv` 的
`useSpecific` 行与 `core/assets/abilityBehaviors/*.json` 已用 `dataField` 交叉，
124 个配置 id 有 313 个缺口行；其中「魔法损失」「每秒伤害」等语义可直接对应
既有 `subtractMp` 与 `createTimedTickingBuff` + `periodicExecute` + `damageTarget`
形状，而「升级频率」「叠加类型」「允许攻击索引」等无既有 action / stat buff 类型。
本 change 只做前者，后者逐条登记为形状缺口。

## Goals / Non-Goals

**Goals:**

- 按「语义行字段 vs 配置已用 `dataField`」清单逐批接线，只挑语义行明确、
  既有形状可复用、同文件（或同族）有先例的确定性升级点。
- 每批同步解析契约单测断言，沿用里程碑 D4 验收链，报告三分计数、
  `audit-abilities` 口径与表现绑定计数前后变化。
- 逐条登记无既有形状的缺口，不把字段近似接线冒充完整行为。

**Non-Goals:**

- 不新增生产 Java action / callback / 模板类型，不做共享骨架条目拆分，
  不做 ubersplat 调用点与 `Effectart` / `Specialart` 槽位的 Java 接线。
- 不改 414 台账口径、不改三分计数、不改 `CAbilityData` 按 `code` 查表语义、
  不改共享行、不启用 `abilities_main`、不新增门禁脚本、不搬运 openwar3 的 TS 源码。
- 不设数值阈值、不虚构通过结论、不声称与原版行为逐帧一致。

## Decisions

### D1 code 集合与台账口径

本组不另立台账：code 集合为已归档里程碑 D1 的 414 个资产 code 中
212 个字段近似接线内、仍有确认语义行且形状可表达者；`Bmil` / `ushd`
两个非资产 id 按里程碑口径排除。每批在验收记录列出该批 id 子集、
语义来源行与接线形状，并复算 `112 / 212 / 90 = 414`、
`behavior_ids=305`、`todo=0` 与表现绑定 id 数（本组可复算口径基线 51 / 302）。

第一批：`Atdg`（`hostileDotAuras.json`）、`AIlp`（`dataDrivenPassives.json`）、
`Aprg`（`unitStateAbilities.json`），共 3 个 code、3 个条目。

### D2 文件集合：本 change 独占

| 类别 | 文件 |
|---|---|
| 配置（3） | `hostileDotAuras.json`、`dataDrivenPassives.json`、`unitStateAbilities.json`（均在 `core/assets/abilityBehaviors/`） |
| 解析契约单测（3） | `HostileDotAuraConfigurationTest.java`、`DataDrivenPassivesConfigurationTest.java`、`UnitStateAbilitiesConfigurationTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md`（行为变化时按 writing-docs 同步） |

三者互不相交且不与任何已归档 change 的活动文件集合相交（已归档 change 不再编辑其文件集合，
仅本组按需刷新知识库结论）。共享行（`CODEBUDDY.md`、根 `build.gradle`、
`settings.gradle`、`.github/workflows/ci.yml`、`tools/check_all.py`）一律不动，
越界发现只写进验收记录。

### D3 语义来源与精度形状

逐 code 以 1.27a `Units\AbilityMetaData.csv` 的 `useSpecific` 行确认 `Data` 列含义，
再以 `AbilityData.csv` / `UI\WorldEditStrings.txt` 取等级数值；沿用既有
abilitybuilder 模板与 `getAbilityDataAsFloat` / `getAbilityDuration` / `getFirstBuffId`
等数据回调，不改解析器、不新增 action 类型。升级在**同一配置文件内**替换既有近似条目，
避免同一 id 出现在两个文件造成 `loadAbilityBuilderFiles()` 覆盖顺序不确定。
无确认语义行、无对应回调或模板形状不足者保持近似接线，在验收记录逐条登记为剩余精度边界。
随机数仍用 `simulation.getSeededRandom()`，游戏状态仍只在渲染线程访问，
网络线程仍通过 `Gdx.app.postRunnable()` 回交，20 Hz 固定步长不变。

### D4 参考项目对照（矩阵 T2）

按 `docs/references/UPSTREAM.md` 矩阵 T2，逐条给出借鉴 / 不借鉴 / 许可理由与可核验锚：

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 逐 code 语义注册表与数值分离 | `openwar3/src/sim/spells.ts:1814`、`openwar3/src/data/abilities.ts:680` | 按 base `code` 查表、数值由 `AbilityDef` 等级数据提供的纪律 | 不复制约 200 个 handler 体；本项目按 `code` 查表分派 |
| 数据纪律 | `openwar3/docs/README.md`、`openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按 `useSpecific` 读 `Data` 列、不凭技能名猜列、不发明数值 | `AGENTS.md:144` 的「Warsmash: study, don't lift」划定只读边界；其 docs 结论标 `[待核]` |
| 表现原语与逻辑层边界 | `openwar3/src/sim/spells.ts:212`、`openwar3/src/sim/spells.ts:38` | `emitEffect` 等属 `SpellApi` 表现组，与查询 / 效果 / 复合机制分列 | 不把 `SpellApi` 原语搬成 Java 类，沿用既有 abilitybuilder 动作 |
| 统一分派入口 | `openwar3/src/sim/world.ts:22099` | 施法 / 投射物命中 / orb / 自动施法复用同一入口的分发形态 | 不改 `CAbilityData.getAbilityType()` 的按 `code` 查表语义 |

结论落回 `docs/porting/comparison/01-技能完成度与openwar3对照.md` 的既有篇目
（就地刷新正文与锚、编号只增不重排），不新建 token、不改矩阵。

### D5 验收链沿用已归档里程碑 D4

本机 `python tools/checks/check_java_format.py --base origin/main` /
`python tools/checks/check_openspec.py` / `python tools/check_all.py` /
`openspec validate 2026-12-27-ability-precision-continuation --strict` /
`openspec validate --all --strict` → 本地提交并报告 hash（明确**未推送**）→
按 VM 同步口径全量同步到 Debian 13 XFCE VM（`git archive HEAD` + 按 `git ls-files`
归一化 CRLF→LF + 最小 git 基线）→ 定向配置单测真红真绿 →
`warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build` →
`play --mode native --window --ini <临时 ini> --loadfile` 地图加载断言。
纯配置变化沿用现有 native binary；日志与截图不入库，只报实测、不设数值阈值。

## Risks / Trade-offs

- [把字段近似接线冒充完整行为] → D3 只接语义行与既有形状直接对应者，其余登记边界。
- [台账口径漂移] → D1 复算三分计数与 `audit-abilities` 口径，精度升级不改 code 归属。
- [与已归档文件集合相交] → D2 声明独占三配置与三单测，越界只写进报告。
- [破坏锁步确定性] → D3 限定既有数据回调与模板，不改 simulation / 渲染线程状态。

## Migration Plan

无数据或 API 迁移，无依赖变化，无构建配置变化。上线顺序：四件套 →
按 D3 分批接线与单测断言 → 里程碑 D4 验收链 → 验收记录与剩余边界 →
独立归档并同步主规格。回滚：把 D2 的 3 个配置与 3 个单测恢复到基线即回到
升级前的近似接线台账，不影响已归档 change。
