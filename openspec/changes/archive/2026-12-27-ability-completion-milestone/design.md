# Design

## Context

只读分析的两个输入已经固化在知识库：openwar3 的结构与规模见
`docs/porting/openwar3/details/01-技能语义注册表与分派.md`，本项目与它的逐项对比见
`docs/porting/comparison/01-技能完成度与openwar3对照.md`；参考项目矩阵见
`docs/references/UPSTREAM.md`。可核验的静态事实：

- openwar3 `docs/abilities-audit.md` 的 799 行能力数据去重出 **414 个 distinct base code**，
  与本项目 `audit-abilities --asset-codes /tmp/alias_code.tsv` 的 `distinct_codes=414` 完全一致（双向差集为空）。
- openwar3 用 `src/sim/spells.ts` 的 `SPELL_HANDLERS`（约 200 个 code、5552 行）经 `SpellApi`
  逐 code 承载行为，`src/sim/world.ts:22099` 的 `applySpellEffect` 统一分派，
  `docs/spell-fx.md` 定义五套画面表现机制并把 buff 行的三种 art 与信息面板 Status 行绑定。
- 本项目同 414 个 code 的互斥落地形态：**112 Java 硬编码行为 + 205 字段近似接线 + 97 限时状态骨架 = 414**；
  97 个骨架中含 **36 个物品能力骨架**（`AIaa` `AIbl` `AIcf` `AIdc` `AIdm` `AIfa` `AIfe` `AIfl` `AIfm`
  `AIfn` `AIfo` `AIgl` `AIil` `AIma` `AIrb` `AIri` `AIrt` `AIrv` `AIsi` `AIso` `AItp` `AIvi` `AIvu`
  `ANpr` `AUds` `Aami` `Ablp` `Acmg` `Amec` `Aret` `Ashs` `Asou` `Aspb` `Aspl` `Aste` `Ault`）。
- 205 个近似接线分布在 29 个 `abilityBehaviors` 文件（每个 code 只属于一个文件，不存在重复注册），
  其中 121 个在 openwar3 有对应 handler；97 个骨架中 26 个在 openwar3 有对应 handler。
- 302 个配置 id 中只有 **45** 个带任意 FX / 表现类动作；`createLightningEffect` 只覆盖 1 个 id。
  本项目的渲染底座是齐备的（`viewer5` 2228 个 Java 文件 / 210413 行、182 个特效类、
  `CSimulation.spawnSpellEffectOnPoint()` / `createLightning()`），缺的是逐能力的 art 绑定。

`audit-abilities` 的 `todo=0` 与「无动作占位为 0」都只说明注册链路闭合。本里程碑把「实现完毕」重新定义为
**逐 code 接上由确认语义驱动的业务逻辑，并接上对应的画面表现绑定**，且以可复算的台账为唯一进度尺。

## Goals / Non-Goals

**Goals:**

- 固化 414 code 的互斥三分台账与 36 个物品骨架的子集口径，作为所有派生 change 的共同输入。
- 固化派生契约：后续实现 change 全部引用本里程碑、声明不相交文件集合、沿用统一验收链并回写进度。
- 给出可独立 `openspec validate --strict`、可独立归档的分组 manifest 与顺序依赖。
- 把画面表现绑定单列为可计数目标，避免「有渲染器」被误读为「表现已接线」。

**Non-Goals:**

- 本 change 不改生产 Java、`abilityBehaviors` 配置、门禁、CI 或 AOT 元数据；只交付制品、文档与口径。
- 不在本 change 内实现任何具体技能，也不承诺与原版行为逐帧一致；剩余精度边界继续登记在各派生 design。
- 不新增 `tools/checks/check_*.py`，不把台账做成机械门禁（沿用 `audit-abilities` 的只读统计口径）。
- 不启用 `abilities_main`、不改 `WarsmashConstants.JASS_FILE_LIST`、不搬运 openwar3 的 TS 源码。

## Decisions

### D1 台账以 414 个资产 code 为唯一口径，互斥三分

统计方式沿用既有 `tools/warsmash.py` 的只读审计：硬编码集合取 `CAbilityData.registerCodes()` 中
`put(War3ID.fromString("XXXX"))`；配置 id 取 `core/assets/abilityBehaviors/*.json` 的 `"id"`；
骨架集合取 `precisionAlignedBatch4.json` / `precisionAlignedBatch5.json` 的 id。
分类优先级为 Java 硬编码 → 骨架 → 近似接线，且只保留 414 个资产 code 中的成员。
「36 个物品骨架」按 openwar3 审计表中任一 `I` 行出现的 code 统计，是 97 的子集。

**口径陷阱**：以配置文件全集（而非 414 个资产 code）统计会得到 207 个近似接线（多 2 个非资产 id）；
以审计表首行而非任一 `I` 行统计会得到 34 个物品骨架。派生 change 的验收记录必须写明采用 414 口径与「任一 I 行」口径。

### D2 派生 change 挂靠本里程碑并回写进度

每个派生 change 的 proposal 必须有 `Milestone: 2026-12-27-ability-completion-milestone` 引用段，
design 声明本批 code 集合、文件集合与语义来源（`AbilityMetaData.csv` 的 `useSpecific` 行），
并按 `docs/references/UPSTREAM.md` 矩阵 T2 写「参考项目对照」小节、逐条带
`openwar3/相对路径:行号` 锚（借鉴什么 / 不借鉴什么 / 许可理由），
结论落到 `docs/porting/openwar3/` 对应篇目；tasks 沿用 D4 验收链；
归档前在本里程碑 `tasks.md` 的派生清单把对应条目标记为完成并填本地提交 hash。
里程碑保持**活动**状态直到派生清单全部完成，最后才同步主规格并归档。
派生 change 不得另立台账或另定验收口径。

### D3 分组 manifest：按机制族 + 文件集合不相交

按 205 个近似接线的实际文件归属（每个 code 唯一归属）分成三组，与骨架组共同构成四个**文件集合互不相交**
的行为组；表现绑定组因横跨同批文件而串行收尾：

| 组 | 建议 change 名 | code 数 | 文件集合（配置 + 对应单测） | 前置 |
|---|---|---|---|---|
| P1 | `ability-skeleton-clearance` | 97（含 36 物品骨架） | `precisionAlignedBatch4.json`、`precisionAlignedBatch5.json` 与两个批次单测 | 无 |
| P2 | `ability-item-passive-precision` | 85 | `generalPassives.json` 21、`auras.json` 17、`dataDrivenPassives.json` 14、`itemAbilityActives.json` 12、`unitAttackModifiers.json` 11、`hostileDotAuras.json` 4、`orbDamageBonuses.json` 4、`itemSimple.json` 2 | P1 |
| P3 | `ability-summon-morph-precision` | 55 | `precisionAlignedAbilities.json` 18、`complexSummons.json` 12、`Transformations.json` 9、`summonedWards.json` 5、`RaiseDead.json` 4、`morphAbilities.json` 4、`heroAbilityCompletion.json` 3 | P1 |
| P4 | `ability-channel-unit-precision` | 65 | `nightElfUnitActives.json` 10、`channelAbilities.json` 9、`areaWaveAbilities.json` 7、`humanUnitActives.json` 7、`undeadUnitActives.json` 6、`reactions.json` 5、`unitStateAbilities.json` 9、`undeadHeroUnitActives.json` 3、`neutralHeroUnitActives.json` 2、`remainingAreaAbilities.json` 2、`humanHeroActives.json` 2、`neutralUnitActives.json` 1、`nightElfHeroUnitActives.json` 1、`orcHeroActives.json` 1 | P1 |
| P5 | `ability-spell-presentation-binding` | 横跨全部落地 code | 串行收尾，可改所有配置与单测 | P2/P3/P4 |
| P6 | 里程碑收尾 | — | 同步主规格、知识库、VM 复核、归档本里程碑 | P5 |

P2/P3/P4 文件集合互不相交，可并行开工（各自独立 `openspec validate --strict` 与独立归档）；
P1 先做完是因为骨架文件的 id 升级会影响台账分母的解释，且 D1 的骨架集合以这两个文件为准。
共享行（`CODEBUDDY.md`、根 `build.gradle`、`settings.gradle`、`.github/workflows/ci.yml`、
`tools/check_all.py`）不在任何派生 change 内改，越界发现只写入验收记录。

### D4 统一验收链（沿用 D5 七族口径）

本机 `check_java_format.py --base origin/main` / `check_openspec.py` / `python tools/check_all.py` /
`openspec validate <change> --strict` → 本地提交并报告 hash（明确**未推送**）→ VM 全量同步
（`git archive HEAD` + 按 `git ls-files` 归一化 CRLF→LF + 最小 git 基线）→ 定向配置单测真红真绿 →
`warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build` →
`play --mode native --window --ini <临时 ini> --loadfile` 地图加载断言。纯配置变化沿用现有 native binary，
Java 变化必须重编译；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

### D5 完成判据与归档条件

派生 change 的验收记录必须报告：三分台账前后计数（总和恒为 414）、本批 code 的语义来源行、
FX 绑定 id 数变化、16 项门禁 / openspec / 覆盖率 / native 冒烟实测。
P5 的目标是把 45 个 FX 绑定 id 提升到覆盖所有已落地 code，并补齐 buff 行
`Targetart` / `Effectart` / `Specialart` 与 `Buffart` / `Bufftip` / `Buffubertip`、
`LightningEffect` 与 `UberSplatData.slk` 的读取与分发；不能完成时如实登记剩余边界。
只有派生清单全部完成、骨架收敛到数据纪律允许的最小集、知识库文档同步后，才同步主规格并归档本里程碑。

**D5 归档口径修订（2026-12-27 人拍板）**：原条件为「台账不再有骨架」。P1 第一批按 D1 的 414 口径与
`useSpecific` 语义行逐条核对后实测：92 个剩余骨架中 35 个有确认语义行、57 个连语义行也没有。
按 D6 的数据纪律（不凭技能名猜列、不发明数值、不据 openwar3 handler 存在性反推 `Data` 列含义），
57 个只能保持骨架；若强求「零骨架」就会把注册当成行为完成，正是本里程碑 Why 要防的第三类问题。
人拍板把归档条件改为「骨架收敛到数据纪律允许的最小集」，并要求 P1 的验收记录逐条登记
剩余骨架的语义缺口与模板形状缺口、不得虚构清零。此改动属活动里程碑的规格解锁，已由人拍板后重走规格门
（`openspec validate --strict`、`python tools/check_all.py`）；不改 16 项门禁 / 8 维度 / 冻结边界。

### D6 来源与许可边界

openwar3 为 MIT，其 `AGENTS.md:144` 写「Warsmash: study, don't lift」，`OpenWar3_PLAN.md:135`
把 Warsmash 列为行为参考。派生 change 只把参考项目的**行为描述、字段命名与数据纪律**当研究资料：
按 `useSpecific` 读 `Data` 列、不凭技能名猜列、`abilList` 不等于可用、不发明数值。
不搬运其 TS 源码、不引入新框架，新增 Java 仍走 AGPL-3.0 与每文件版权头规则。

## Risks / Trade-offs

- [台账口径漂移] → D1 固定分类优先级与 414 口径，验收记录必须写明统计方式；known trap 已在 D1 列出。
- [派生 change 自行其是] → D2 要求显式引用与回写，里程碑保持活动直到清单完成。
- [文件集合相交导致并行覆盖] → D3 以实际文件归属给出不相交 manifest，表现绑定串行收尾。
- [把渲染底座当成表现完成] → D5 与 spec 都以「配置 id 的 FX 绑定数」为唯一可核验进度。
- [把参考项目源码当可复制资产] → D6 明确只研究行为与命名，且本项目为 AGPL-3.0。
- [验收链成本] → 纯配置变化沿用现有 native binary，Java 变化才重编译，耗时如实记录。

## Migration Plan

无数据或配置迁移。顺序：本里程碑四件套与两篇知识库文档 → P1 骨架清零 → P2/P3/P4 并行或依次实现 →
P5 表现绑定串行收尾 → P6 台账收敛复核、同步主规格、归档本里程碑并同步
`docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md`
与 `docs/references/UPSTREAM.md`。

## Architecture Principles Compliance

- **SRP**：台账、派生契约、分组 manifest、验收链、文档各自独立成节，触及。
- **OCP**：以新增派生 change 扩展能力实现，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：派生 change 只经既有 abilitybuilder 链路与既有验收命令生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
