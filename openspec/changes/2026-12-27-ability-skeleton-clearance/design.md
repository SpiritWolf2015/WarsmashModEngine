# Design

## Context

按里程碑 design D1 只读复算：`CAbilityData.registerCodes()` 的 `put(War3ID.fromString("XXXX"))` 得 113 个硬编码 code
（其中 112 个在 414 个资产 code 内）；`core/assets/abilityBehaviors/*.json` 的 `"id"` 共 305 个；
`precisionAlignedBatch4.json`（55 个 id）与 `precisionAlignedBatch5.json`（42 个 id）合计 **97 个骨架 id**，
与硬编码集合无交集。以 `/tmp/alias_code.tsv` 的 414 个 distinct code 为唯一全集、按
「Java 硬编码 → 骨架 → 近似接线」优先级分类，得 `112 + 205 + 97 = 414`；配置全集统计会得 207 个近似接线，
多出的 `Bmil` / `ushd` 两个非资产 id 属 D1 口径陷阱。

97 个骨架当前的形状是 `createTimedBuff(getAbilityDuration)` + `addBuff`，只挂限时状态、不施加确认语义驱动的效果。
其中 36 个物品能力骨架按 openwar3 审计表中「任一 `I` 行」口径统计（`AIaa` `AIbl` `AIcf` `AIdc` `AIdm` `AIfa`
`AIfe` `AIfl` `AIfm` `AIfn` `AIfo` `AIgl` `AIil` `AIma` `AIrb` `AIri` `AIrt` `AIrv` `AIsi` `AIso` `AItp` `AIvi`
`AIvu` `ANpr` `AUds` `Aami` `Ablp` `Acmg` `Amec` `Aret` `Ashs` `Asou` `Aspb` `Aspl` `Aste` `Ault`），
是 97 的子集；按「审计表首行」口径会得 34，属 D1 已列陷阱。

openwar3 的对照事实（`docs/porting/openwar3/details/01-技能语义注册表与分派.md`、
`docs/porting/comparison/01-技能完成度与openwar3对照.md`）：其 `SPELL_HANDLERS` 约 200 个 code，
本项目 97 个骨架中 26 个在 openwar3 有对应 handler；`applySpellEffect` 统一分派与 `SpellApi` 通用原语
是本项目继续沿用 abilitybuilder 声明式链路、不引入新框架的判断依据。

## Goals / Non-Goals

**Goals:**

- 把 97 个骨架中语义可确认、既有模板可表达者升级为由数据字段驱动的行为，使三分台账的骨架计数下降且总和恒为 414。
- 逐条登记语义来源（`AbilityMetaData.csv` 的 `useSpecific` 行）与剩余边界，不猜测 Data 列、不发明数值。
- 独占 P1 文件集合、沿用里程碑 D4 验收链，归档前回写里程碑派生清单。

**Non-Goals:**

- 不把 97 个骨架一次性全部升级；无语义行或既有模板形状缺口者保持骨架并如实登记。
- 不改生产 Java、不改 `CAbilityData` 分派链路、不改共享行与其它派生的文件集合。
- 不做画面表现绑定（P5 串行收尾）、不新增门禁脚本、不启用 `abilities_main`、不搬运 openwar3 的 TS 源码。

## Decisions

### D1 code 集合：97 个骨架 id（36 个物品骨架为子集）

按 414 口径、优先级「Java 硬编码 → 骨架 → 近似接线」得到本组唯一 code 集合，
即 `precisionAlignedBatch4.json` 与 `precisionAlignedBatch5.json` 的 id 全集：

`AAns ACdv ACsp AEbu AGbu AHbu AHer AIaa AIbl AIcf AIdc AIdm AIfa AIfe AIfl AIfm AIfn AIfo AIgl AIil
AIma AIrb AIri AIrt AIrv AIsi AIso AItp AIvi AIvu ANbu ANdp ANht ANpr AObu AUbu AUds Aabs Aalr Aami Aamk
Aatk Aawa Ablp Achl Acmg Adev Afih Afin Afio Afir Afiu Afrz Agra Agyb Aimp Alit Aloc Amec Amed Amel Amgl
Amin Amov Amtc Ansp Arbr Aret Arev Arng Asal Ashs Asid Asla Asod Asou Aspa Aspb Aspd Aspi Aspl Asps Assk
Assp Aste Asth Asud Atau Atdp Atlp Atol Atsp Attu Atwa Ault Auns Awan`

分批时每批必须在验收记录列出该批 id 子集、语义行与接线形状，并把三分计数变化写回里程碑口径。

### D2 文件集合：P1 独占，与 P2/P3/P4 不相交

| 类别 | 文件 |
|---|---|
| 配置 | `core/assets/abilityBehaviors/precisionAlignedBatch4.json`、`core/assets/abilityBehaviors/precisionAlignedBatch5.json`，以及 P1 独占的新建 `core/assets/abilityBehaviors/precisionAlignedSkeletonClearance.json` |
| 解析契约单测 | `PrecisionAlignedBatch4ConfigurationTest.java`、`PrecisionAlignedBatch5ConfigurationTest.java`，以及 P1 独占的新建 `PrecisionAlignedSkeletonClearanceConfigurationTest.java` |
| 文档 | `docs/explanation/ability-registration.md`（行为变化时按 config.yaml 的 tasks 规则同步） |

**实现发现（第一批，已就地登记）**：里程碑 D1 把骨架集合定义为两个批次文件的**全部 id**，
因此「在同文件内追加数据驱动条目」不会让骨架计数下降、等于另改台账口径。
按已归档 `precision-alignment-family` 的既有做法修正为「从批次文件原子移除 id → 在 P1 独占的新配置里接线 →
更新两个批次单测的 id 数断言并新增对应解析契约单测」；新配置与新单测只属 P1，不与 P2/P3/P4 文件集合相交，
也不改 D1 的 414 口径与分类优先级。

两个批次单测会只读引用 `buildingUnitPlaceholders.json`、`dataDrivenPassives.json`、
`itemAbilityActives.json`、`remainingAreaAbilities.json`、`unitStateAbilities.json` 的占位数量断言；
P1 **不改这些被引用文件**，其断言若因其它派生组变化而需调整，留到 P5 串行收尾或在对应组 design 登记边界，
不借 P1 触碰对方文件集合。共享行一律不动，越界发现只写进验收记录。

### D3 语义来源与升级形状

逐 code 以 1.27a `Units\AbilityMetaData.csv` 的 `useSpecific` 行确认 `Data` 列含义，
再以 `AbilityData.csv` / `UI\WorldEditStrings.txt` 取等级数值；沿用既有 abilitybuilder 模板与
`getAbilityUnitId` / `getAbilityDataAsFloat` / `getAbilityDataAsInteger` / `getAbilityDuration` /
`getAbilityHeroDuration` 等数据回调，不改解析器、不新增 action 类型。
升级按既有族验证过的「从骨架条目原子移除 id → 在 P1 独占的新配置里追加数据驱动条目 →
更新该批次单测断言并补新配置单测」形状进行（`id` 必须**离开**两个批次文件，D1 的骨架计数才会下降），
避免同一 id 在两个文件重复注册造成 `loadAbilityBuilderFiles()` 覆盖顺序不确定。
无确认语义行、无对应回调或模板形状不足者保持骨架，在验收记录逐条登记为剩余边界，不冒充完整实现。

### D4 参考项目对照（矩阵 T2）

按 `docs/references/UPSTREAM.md` 矩阵 T2，逐条给出借鉴 / 不借鉴 / 许可理由与可核验锚：

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 逐 code 语义台账是升级输入 | `openwar3/docs/abilities-audit.md:1` | 414 个 code 的枚举台账与状态分类纪律 | 不复制 799 行审计表为本项目文件；MIT 只读参考，本项目 AGPL-3.0 |
| 逐 code handler 与通用原语收口 | `openwar3/src/sim/spells.ts:1814`、`openwar3/src/sim/spells.ts:38` | 「一份逐 code 语义注册表 + 一组通用原语」的结构判断 | 不搬运 TS handler 体与 `SpellApi` 实现，沿用本项目 abilitybuilder 声明式配置 |
| 统一分派入口 | `openwar3/src/sim/world.ts:22099`、`openwar3/src/sim/world.ts:21268` | 施法 / 投射物命中 / orb 复用同一入口，以及 `AI` 开头物品能力走独立分支的判据 | 不改 `CAbilityData.getAbilityType()` 的按 `code` 查表语义，不引入新框架 |
| 光环 / orb 非 handler 分派 | `openwar3/src/sim/spells.ts:5485`、`openwar3/src/sim/orbs.ts:53` | 非 handler 机制族要单列台账 | 不照搬其数据形状，本项目按 `useSpecific` 读资产字段 |
| 数据纪律 | `openwar3/docs/README.md`、`openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按 `useSpecific` 读 `Data` 列、不凭技能名猜列、不发明数值、真实游戏数据为 ground truth | `AGENTS.md:144` 的「Warsmash: study, don't lift」划定只读边界；其 docs 结论标 `[待核]` |
| 表现绑定另立组 | `openwar3/docs/spell-fx.md:23,32,243,292,299` | 五套 FX 机制作为 P5 分组判据 | 本 change 不做表现绑定，不把「有渲染器」当成表现已接线 |

结论落回 `docs/porting/openwar3/details/01-技能语义注册表与分派.md` 与
`docs/porting/comparison/01-技能完成度与openwar3对照.md` 的既有篇目（就地刷新正文与锚、
编号只增不重排），不新建 token、不改矩阵。

### D5 验收链沿用里程碑 D4

本机 `python tools/checks/check_java_format.py --base origin/main` / `check_openspec.py` /
`python tools/check_all.py` / `openspec validate 2026-12-27-ability-skeleton-clearance --strict`
→ 本地提交并报告 hash（明确**未推送**）→ 按 `docs` 与 VM 同步口径全量同步到 Debian 13 XFCE VM
（`git archive HEAD` + 按 `git ls-files` 归一化 CRLF→LF + 最小 git 基线）→ 定向批次单测真红真绿 →
`warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build` →
`play --mode native --window --ini <临时 ini> --loadfile` 地图加载断言。
纯配置变化沿用现有 native binary，Java 变化必须重编译；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。
归档前在里程碑 `tasks.md` 派生清单把 P1 条目标记为完成并填本地提交 hash。

### D6 骨架收敛结论（2026-12-27，按人拍板口径）

逐条以 1.27a `Units\AbilityMetaData.csv` 的 `useSpecific` 行核对 97 个骨架后，
按 D3/D6 的数据纪律与既有模板形状（371 个 action / callback `type`）分类，
两批共 7 个 code 可严格升级（`Asod` `Aspd` `Assp` `AIbl` `AIcf` `AIaa` `ANht`），
台账由 `112 / 205 / 97` 收敛到 `112 / 212 / 90`，36 个物品骨架子集降到 33。

剩余 **90 个骨架 = 33 个有确认语义行但缺既有模板形状 + 57 个连语义行也没有**：

- 33 个形状缺口的代表类型：需要 RNG 决定最小/最大单位数（`ANdp`）、需要未提供的 `UnitID` 来源
  （`Amec`）、传送群 / 驱散 / 法术书 / 建造类型 / 英雄属性奖励 / 攻击索引等无对应 action
  （`AIrt` `AItp` `AUds` `AIdc` `Aspb` `ANpr` `Aamk` `Agra`）、限时侦察与既有 DETECTOR 常驻形状不符
  （`AIfa` `AIrv` `Ansp`）、表现绑定属 P5（`Alit`）。
- 57 个无语义行：按 `AGENTS.md:144` 的「study, don't lift」与 D6 的不猜列纪律，
  不得据 openwar3 的 handler 存在性反推 `Data` 列含义，也不得发明数值。

这 90 个即**数据纪律允许的最小骨架集**，对应人拍板修订后的里程碑 D5 归档条件；
结论不冒充行为实现、不虚构清零，逐条边界留在 `tasks.md` 验收记录与知识库对照篇。

## Risks / Trade-offs

- [台账口径漂移] → D1 固定 414 口径与分类优先级，验收记录写明统计方式与 36 子集口径。
- [与 P2/P3/P4 文件相交] → D2 只改独占文件；跨组单测断言的交叉引用如实登记，不借本组触碰对方文件。
- [无语义行却强行升级] → D3 要求逐条 `useSpecific` 行；未确认者保持骨架并登记边界。
- [重复注册 id] → D3 原子形状与 `warsmash.py audit-abilities` 复核 `behavior_ids` 不变。
- [把参考项目源码当可复制资产] → D4 的许可理由与 `AGENTS.md:144` 只读边界。
- [验收链成本] → 纯配置变化沿用现有 native binary，Java 变化才重编译，耗时如实记录。

## Migration Plan

无数据或 API 迁移，无依赖变化，无构建配置变化。上线顺序：里程碑 D3 的 P1 前置 → 本 change 四件套人拍板 →
逐批语义确认与原子升级 → 里程碑 D4 验收链 → 回写里程碑派生清单 → 独立归档并同步主规格。
回滚：把两个批次配置文件与两个单测恢复到基线即回到 97 个骨架的台账，不影响 P2/P3/P4 的文件集合。
归档与 `openspec/specs/` delta 同步在 P1 完成后单独执行，本 change 不执行远端同步。

## Architecture Principles Compliance

- **SRP**：台账口径、文件集合、语义来源、参考对照、验收链各自独立成节，触及。
- **OCP**：以新增配置条目扩展能力行为，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：只经既有 abilitybuilder 链路与既有验收命令生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
