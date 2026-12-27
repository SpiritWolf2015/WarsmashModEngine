# Tasks

## 1. 前置只读核算

- [x] 1.1 只读分析 openwar3 的 `src/data/abilities.ts`、`src/sim/spells.ts`、`src/sim/world.ts`、
  `docs/abilities-audit.md`、`docs/spell-fx.md`、`OpenWar3_PLAN.md` 与 `AGENTS.md`，
  确认 414 个 distinct base code、约 200 个 handler、五套 FX 机制与「study, don't lift」来源纪律。
- [x] 1.2 用 Python 标准库交叉 414 个 code 与本项目 `CAbilityData.java`、
  `core/assets/abilityBehaviors/*.json`，算出互斥三分台账 112 / 205 / 97 与 36 个物品骨架子集，
  并按 29 个配置文件统计 205 个近似接线的唯一归属。
- [x] 1.3 按同级项目 `rust_dazhang` 的知识库组织方式建立 `docs/references/UPSTREAM.md`
  参考项目矩阵与 `docs/porting/` 推导层知识库，把两篇分析文档重组迁入
  `docs/porting/openwar3/details/01-技能语义注册表与分派.md` 与
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`，同步 `CODEBUDDY.md`、
  `docs/development/writing-docs.md`、`docs/explanation/README.md`、`docs/index.md`、
  `docs/explanation/feature-completeness.md` 与本 change 的引用，跑 `check_doc_links.py`。

## 2. 里程碑制品

- [x] 2.1 新建本里程碑 change 四件套，登记 414 code 台账口径（design D1）、
  派生契约（D2）、不相交分组 manifest（D3）、统一验收链（D4）、完成判据（D5）与许可边界（D6）。
- [x] 2.2 在 `specs/ability-completion-milestone/spec.md` 写入 6 条 ADDED Requirements，
  覆盖台账互斥、派生挂靠、文件集合不相交、验收链、表现绑定独立计数与冻结边界。

## 3. 集成验收

- [x] 3.1 本机跑 `python tools/checks/check_doc_links.py`、
  `python tools/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2026-12-27-ability-completion-milestone --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。

## 4. 验收记录（本机实测）

- 只读核算：`audit-abilities --asset-codes /tmp/alias_code.tsv` 为
  `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `ASSET rows_with_alias=410 distinct_codes=414`、
  `STATUS done=113 alias=304 partial=0 todo=0`；openwar3 审计 799 行去重 414 code，双向差集为空。
- 互斥台账：`112 Java 硬编码 + 205 字段近似接线 + 97 限时状态骨架 = 414`；
  97 骨架中 36 个为物品能力骨架、3 个为英雄能力骨架；205 分布在 29 个配置文件、无重复归属。
- 表现绑定：302 个配置 id 中 45 个带任意 FX 动作，`createLightningEffect` 只覆盖 1 个 id。
- 本 change 无 Java / 配置改动，按 D4 的边界不做 VM 整链与 native 冒烟；
  这两项是派生的具体实现 change 的验收链，不虚构其结论。

## Workflow follow-up

以下为实现 change 的派生清单，**不属于本 change 的 tracked 任务**。每个 change 的 proposal 必须写
`Milestone: 2026-12-27-ability-completion-milestone`，design 声明 code 集合与文件集合，
按 `docs/references/UPSTREAM.md` 矩阵 T2 写「参考项目对照」小节并带 `openwar3/相对路径:行号` 锚，
结论落回 `docs/porting/openwar3/` 对应篇目，tasks 沿用 D4 验收链，
归档前把本清单对应条目标记为完成并填本地提交 hash（明确未推送）：

- P1 `ability-skeleton-clearance` — 97 个骨架（含 36 个物品骨架），独占
  `precisionAlignedBatch4.json` / `precisionAlignedBatch5.json` 与两个批次单测；
  因 D1 骨架集合取两批次文件全部 id，新增 P1 独占的 `precisionAlignedSkeletonClearance.json`
  与 `PrecisionAlignedSkeletonClearanceConfigurationTest` 承接升级 id（不与其它组相交）；
  四件套已就绪（`2026-12-27-ability-skeleton-clearance`）。**已完成**：两批共升级 7 个 code，
  台账收敛到 `112 / 212 / 90`（36 个物品骨架子集 33），剩余 90 个为数据纪律允许的最小骨架集；
  本地提交 `457e321d` / `583f0236` / `3769f4e0` / `3814f328` / `bd4229d1` / `2814c857`，
  **均未推送**；逐项实测见该 change 的 `tasks.md` 第 4 节。
  **已独立归档**：`openspec archive 2026-12-27-ability-skeleton-clearance` 同步新建主规格
  `ability-skeleton-clearance`（5 条契约 / 5 个 scenario），change 移入 `openspec/changes/archive/`。
- P2 `ability-item-passive-precision` — 85 个近似接线，物品 / 被动 / 光环 / orb / 攻击修正组。
  **已完成**：`AIda`、`AIpv`/`AUav`、`ANpi`/`Apig` 三批确定性精度升级与 `AurasConfigurationTest`
  新增，剩余缺口逐条登记为形状缺口；本地提交 `90567f0d` / `bc9db5dd` / `b3f7f73d` /
  `1ca31d58`，连同记录提交 `ae5ef580` / `60ef41b9` / `b56063c4`，**均未推送**（后由程序员手动推送）；
  逐项实测见该 change `tasks.md` 第 4 节。已独立归档并同步主规格。
- P3 `ability-summon-morph-precision` — 55 个近似接线，召唤 / 变形 / 尸体 / 语义精度组。
  **已完成**：`ANso`、`AOhx`、`Acri`、`AIdi`/`Adch`/`Adis`/`Aadm` 四批确定性精度升级，
  剩余缺口逐条登记为形状缺口；本地提交 `b2693177` / `bcff64c5` / `3d238d6d` / `52dc8040`，
  连同记录提交 `ae5ef580` / `60ef41b9` / `b56063c4`，**提交时均未推送**；
  前三批与 `52dc8040` 后由程序员手动推送（本轮观察到 `origin/main` 已到 `52dc8040`）；
  逐项实测见该 change `tasks.md` 第 4 节。已独立归档并同步主规格。
- P4 `ability-channel-unit-precision` — 65 个近似接线，引导 / 区域 / 单位主动组。
  **已完成**：`Afzy`、`Adtn` 两批确定性精度升级，`Achd` 与本批剩余缺口的形状缺口登记，
  剩余缺口逐条登记为形状缺口；本地提交 `1dafd251` / `5b3b5230`，连同记录提交
  `ae5ef580` / `60ef41b9` / `b56063c4`，**均未推送**（后由程序员手动推送）；
  逐项实测见该 change `tasks.md` 第 4 节。已独立归档并同步主规格。
- P5 `ability-spell-presentation-binding` — 五套表现机制绑定，串行于 P2/P3/P4 之后。
  四件套已就绪（`2026-12-27-ability-spell-presentation-binding`），**首批已实施**：
  按 `EfctID1` 用 `getFirstEffectId` 给 8 个 code 接 effect models 一组；
  本地提交 `8de2055b`，**未推送**；**第二批已实施**：按 `*AbilityFunc.txt` 的
  `LightningEffect` / `Targetart` 行给 `AOhw` 接 `createLightningEffect`、
  给 4 个 code 补 `artType`，本地提交 `61d44bec`，**未推送**。
  逐项实测与边界见该 change `tasks.md` 第 5 节。**已完成**：两批绑定与收尾复核、
  知识库对照篇就地刷新，派生清单条目标记完成并独立归档、同步主规格；
  `ubersplats` 调用点等剩余边界如实登记，续作另立 change。
- P6 里程碑收尾 — 台账收敛复核、同步主规格、知识库同步、VM 复核、归档本里程碑。
  **已完成**：收敛复核、知识库对照篇就地刷新、VM 复核与独立归档（同步主规格），
  逐项实测见末尾「P6 里程碑收尾」节。

P2/P3/P4 文件集合互不相交，可并行开工；P5 因横跨同批文件必须串行收尾；
16 项门禁与 8 评审维度在派生过程中保持不变。

## 提案铺开记录（2026-12-27，本机实测）

- 五个派生 change 四件套一次铺开，均为**只规划、不改代码**：proposal 均带
  `Milestone: 2026-12-27-ability-completion-milestone` 引用段，design 均声明 code 集合、不相交文件集合、
  语义来源与矩阵 T2 的「参考项目对照」小节（逐条带 `openwar3/相对路径:行号` 锚），tasks 均沿用 D4 验收链。
- code 集合按 D1 的 414 口径复算并与 D3 manifest 逐项对齐：P1 97、P2 85、P3 55、P4 65，
  其中 P2/P3/P4 合计 205；`Bmil` / `ushd` 两个非资产 id 按口径排除；36 个物品骨架仍为 97 的子集。
- `openspec validate <change> --strict` 五个均 valid，`openspec validate --all --strict` 99 passed / 0 failed，
  `python tools/check_all.py` 16 checks / 0 issues；活动 change 由 1 增至 6（里程碑保持活动且 Complete 状态不变）。
- 本轮未改生产 Java、未改 `abilityBehaviors` 配置、未改门禁 / CI / AOT 元数据 / 依赖版本线；
  按 D4 的边界不做 VM 整链与 native 冒烟，这两项是各派生实现 change 的验收链，不虚构其结论。
- 归档前各派生 change 仍须把本清单对应条目标记为完成并填本地提交 hash（明确未推送）。

### P1 第一批进度（2026-12-27，本机与 VM 实测）

`2026-12-27-ability-skeleton-clearance` 第一批按 D3 把 5 个有 `useSpecific` 语义行的 code
（`Asod` / `Aspd` / `Assp` / `AIbl` / `AIcf`）迁出骨架文件，三分台账由 `112 / 205 / 97` 变为
`112 / 210 / 92`（总和 414），36 个物品骨架子集降为 34；`behavior_ids=305`、`todo=0` 不变。
本机 `check_all.py` 16 checks / 0 issues、`openspec validate --all --strict` 99 passed；
VM 全量同步后三个定向单测 3 tests / 0 failures、真红真绿、`test --lite` / `./gradlew build` /
`verify --skip-build`（覆盖率 25.65% 门禁通过）与 native 冒烟 `OK: playtest log assertions passed` 全通过。
本地提交 `457e321d` / `583f0236` / `3769f4e0` / `3814f328`，**均未推送**；逐项实测见 P1 `tasks.md` 第 4 节。

**P1 第二批（2026-12-27）**：`AIaa` / `ANht` 两个有确认语义行的 code 接
`PASSIVE_STATS` + `ATK` 与 `AURA_STATS` + `ATK` / `DEF` / `HPGEN` / `MPGEN` 模板，
台账由 `112 / 210 / 92` 收敛到 `112 / 212 / 90`，36 个物品骨架子集降为 33。
本机 16 checks / 0 issues、openspec 99 passed；VM 全量同步后三个定向单测 3 tests / 0 failures、
真红真绿、整链（覆盖率 25.65% 门禁通过）与 native 冒烟 `OK: playtest log assertions passed` 全通过。
本地提交 `2814c857`，**未推送**。剩余 90 个骨架 = 33 个有语义行但缺模板形状 + 57 个无语义行，
即 D5 修订后「数据纪律允许的最小骨架集」，逐条边界登记在 P1 design D6 与知识库对照篇。

**已拍板口径（2026-12-27）**：剩余 92 个骨架中 35 个有 `useSpecific` 语义行、57 个连语义行也没有。
按 D3/D6 的数据纪律（不凭技能名猜列、不发明数值、不据参考项目 handler 存在性反推列含义），
57 个只能保持骨架。人拍板选择「继续 P1 可表达批次」：按 D3 继续升级 35 个中形状可表达者，
57 个登记为边界；同时授权把 design D5 的归档条件从「台账不再有骨架」修订为
「骨架收敛到数据纪律允许的最小集」。该修订属活动里程碑的规格解锁，已由人拍板后重走规格门。

### P2/P3/P4 并行开工首批（2026-12-27，本机与 VM 实测）

按 D3 的不相交文件集合并行开工：P2 独占 `itemAbilityActives.json` 与对应单测、
P3 独占 `heroAbilityCompletion.json` 与对应单测、P4 独占 `unitStateAbilities.json` 与对应单测。
前置只读核算确认 205 个近似接线中 191 个有 `useSpecific` 语义行，并生成
「语义行字段 vs 配置已用 `dataField`」缺口清单作为后续批次输入；
本批各选一个语义行明确且同文件既有形状可复用的确定性升级点（`AIda` / `ANso` / `Afzy`），
不把字段近似接线冒充完整行为。台账 `112 / 212 / 90 = 414` 不变（精度升级不改 code 归属），
`behavior_ids=305`、`todo=0`、FX 绑定 45 均不变。

本机 16 checks / 0 issues、三个 `openspec validate <change> --strict` 均 valid、
`validate --all --strict` 99 passed；三组各自本地提交 `90567f0d` / `b2693177` / `1dafd251`，**均未推送**。
按 D3 的并行判据共享一次 VM 全量同步（归一化 5436 文件、基线 `a3ad576`）、
三组定向单测 3 tests / 0 failures、共享真红（三处注入）BUILD FAILED 与还原后绿、
一次整链（`test --lite` / `build` / `verify --skip-build`，覆盖率 25.65% 门禁通过）
与一次 native 冒烟 `OK: playtest log assertions passed`；逐项实测分别记在三份 `tasks.md` 第 4 节。
三组文件集合互不相交、无越界发现，16 项门禁 / 8 维度 / CI / AOT 元数据 / 依赖版本线均未改。

### P2/P3/P4 缺口清单后续批次（2026-12-27，本机与 VM 实测）

按「语义行字段 vs 配置已用 `dataField`」缺口清单继续推进，只挑语义行明确、
既有形状可复用且同文件有先例的确定性升级点：
P2 `AIpv`（`ipv3` → `percentageBooleanField C`）与 `AUav`（`Uav1` → `percentageOverride true`），
P3 `AOhx`（`Ply` → 对齐 `Aply` 的 `transformUnitInstant`），
P4 `Adtn`（`Dtn1` → 补 `subtractMp(A)`）。布尔标志字段已用
`percentageBooleanField` / `targetMeleeField` 等读取者不算缺口；
无对应既有 action 或 stat buff 类型者逐条登记为剩余边界，不凭技能名猜列、不发明数值。
台账 `112 / 212 / 90 = 414` 不变，`behavior_ids=305`、`todo=0`、FX 绑定 45 不变。

本地提交 `bc9db5dd`、`bcff64c5`、`5b3b5230`、`b3f7f73d`（恢复 `auras.json` 原紧凑格式、
只保留局部插入），**均未推送**；新增 P2 独占 `AurasConfigurationTest` 并同步 P2 design D2 与 spec。
本机 16 checks / 0 issues、`validate --all --strict` 99 passed；
VM 全量同步（归一化 5437 文件、基线 `36c5335`）后四个定向单测 4 tests / 0 failures、
四处共享真红 BUILD FAILED 与还原后绿、整链（覆盖率 25.65% 门禁通过）与
native 冒烟 `OK: playtest log assertions passed` 全通过；逐项实测分别记在三份 `tasks.md` 第 4 节。

### 点名缺口批次（2026-12-27，本机与 VM 实测）

按人点名的三项继续推进缺口清单：
P2 `ANpi`/`Apig` 按 `Eim2`（每秒魔法消耗）在 `periodicExecute` 的 `periodicActions` 补
`subtractMp(getAbilityDataAsFloat B)`；P3 `Acri` 按 `Cri2`/`Cri3` 补 `ATKSPD` 与 `ALLATK`
两组减值 stat buff（`onAddActions` 2→6）；P4 `Achd` 经只读复核判定 `Chd2`（攻击升级频率）
无对应既有形状、与 A 并列为升级频率而非周期间隔，按 D6 登记为形状缺口且**不改配置**
（`ANmo` 的 `Esf3` 同理）。
`Eim3`（魔法缓冲要求）属阈值判定，无既有条件形状，亦登记边界。
台账 `112 / 212 / 90 = 414` 不变，`behavior_ids=305`、`todo=0`、FX 绑定 45 不变。

本地提交 `1ca31d58`、`3d238d6d`，**均未推送**。本机 16 checks / 0 issues、
`validate --all --strict` 99 passed；VM 全量同步（归一化 5437 文件、基线 `b56c04f`）后
三个定向单测 3 tests / 0 failures（`--rerun-tasks` 因 VM 负载 10.55 耗时 19m58s，如实记录）、
两处真红 BUILD FAILED 与还原后绿、整链（覆盖率 25.65% 门禁通过）与
native 冒烟 `OK: playtest log assertions passed` 全通过；逐项实测分别记在三份 `tasks.md` 第 4 节。

### 缺口清单第四批与 P2/P3/P4 收尾（2026-12-27，本机与 VM 实测）

按「语义行字段 vs 配置已用 `dataField`」清单继续推进，只挑语义行明确、既有形状可复用
且同文件有先例的确定性升级点：P3 `AIdi`/`Adch`/`Adis` 按 `Idim` / `Adm1`（魔法损失）
在区域 `iterationActions` 补 `subtractMp(getEnumUnit, getAbilityDataAsFloat A)`，
`Aadm` 在 `onEndCasting` 补 `subtractMp(getAbilityTargetedUnit, getAbilityDataAsFloat A)`，
沿用同文件 `ANmr` 与 P4 `Adtn` 的既有形状。P2 / P4 本批经只读复核判定剩余缺口
（伤害奖励率、升级频率、速度因素、共享骨架条目等）无对应既有 action / stat buff 类型，
逐条登记为形状缺口且**不改配置**。台账 `112 / 212 / 90 = 414` 不变，
`behavior_ids=305`、`todo=0`、FX 绑定 45 不变。

本地提交 `52dc8040`，**未推送**。本机 `check_java_format.py --base origin/main` 通过、
16 checks / 0 issues、三个 `openspec validate <change> --strict` 均 valid、
`validate --all --strict` 99 passed；VM 全量同步（归一化 5437 文件、无孤立删除、基线 `faa9ef8`）
后定向单测 1 test / 0 failures、`subtractMp`→`subtractMpX` 真红 BUILD FAILED（1m32s）
与还原后绿（42s）、整链（覆盖率 25.65% 门禁通过）与
native 冒烟 `OK: playtest log assertions passed` 全通过；逐项实测分别记在三份 `tasks.md` 第 4 节。

P2 / P3 / P4 的精度批次与边界登记至此完成，派生清单三条标记完成并独立归档，
各自同步主规格；16 项门禁 / 8 维度 / CI / AOT 元数据 / 依赖版本线 / 热更语法子集
与 2000/200 有效行红线均未改，无越界发现。P5 表现绑定按 D3 在三者完成后串行开工。

### P5 首批 effect models 绑定（2026-12-27，本机与 VM 实测）

P2/P3/P4 归档后按 D3 串行开工 P5，首批只做 effect models 一组：
按 1.27a `AbilityData.csv` 的 `EfctID1` 列，给 `AOeq` / `ANmo` / `ANrc` / `Aclf` /
`AIta` / `Afla` / `Andt` / `Aesn` 八个 code 所在的五个 `onEndCasting` 条目补
`createTemporarySpellEffectOnUnit`，`id` 用既有 `getFirstEffectId` 从资产效果行读取，
不写成字面量；三个解析契约单测同步补断言。只读复算：302 个配置 id 不变，
带表现类动作的 id 按本组口径由 42 增至 50（里程碑权威基线 45 的口径差异如实保留），
`audit-abilities` 的 `behavior_ids=305` / `todo=0`、三分台账 `112 / 212 / 90 = 414` 均不变。

本地提交 `8de2055b`，**未推送**；前置 `3700572a` 为记录文案校正。本机
`check_java_format.py --base origin/main` 检查 3 个变更 Java 文件通过、
16 checks / 0 issues、`validate --all --strict` 99 passed；VM 全量同步因含三次归档
目录移动，按 `git ls-tree` 与 `git ls-files` 差集删除 22 个孤立文件与残留空目录、
归一化 5440 文件、基线 `1439a7c`；三个定向单测 3 tests / 0 failures、
`getFirstEffectId`→`getFirstEffectIdX` 真红 BUILD FAILED 与还原后绿、
整链（覆盖率 25.65% 门禁通过、全量 797 tests / 0 failures）与
native 冒烟 `OK: playtest log assertions passed` 全通过；逐项实测见 P5 `tasks.md` 第 5 节。

首批曾把 `buff art` / `lightning` / `ubersplats` / `sound` 四套登记为
「需新增最小 Java 并重新 `nativeCompile`」，第二批只读核查已更正该结论：
`AbilityDataUI`、`War3MapViewer.getLightningEffectList()`、`ABTimedBuff.onBuffAdd()`
与 `Terrain` 已具备 art 字段读取与分发底座，真实缺口是配置绑定数、槽位选择与
ubersplat 调用点。P5 未归档、里程碑保持活动，P6 收尾仍待执行。

### P5 第二批 lightning 与 buff art / sound 绑定（2026-12-27，本机与 VM 实测）

按 1.27a `Units\*AbilityFunc.txt` 的 Profile 行只读解析：25 个能力带
`LightningEffect` 行、其中 4 个落在配置 id 里，`Targetart` 行在配置 id 中有 65 个。
只挑独立或语义一致条目、纯 `createTimedBuff` 动作、无共享骨架越界风险的确定性点：
`AOhw` 在 `iterationActions` 接 `createLightningEffect(getAlias)`（art 由
`AbilityDataUI` 按能力 alias 读 `LightningEffect` 行）；`Arpb` / `Ahea` /
`Arpl` / `Arpm` 的 `createTimedBuff` 补 `"artType": "TARGET"`，经
`CUnit.addNonStackingFx()` 分发 `Targetart`；sound 由 `ABTimedBuff.onBuffAdd()`
对既有 127 个 `createTimedBuff` id 自动分发，如实计入机制覆盖。
`Alit` / `Aspl` 因与无 `LightningEffect` 行的骨架 id 共享条目，登记为边界。
进度尺：带表现类动作的配置 id 按本组口径由 50 增至 51，
`createLightningEffect` 由 1 个 id 增至 2 个、带 `artType` 的 id 由 1 增至 5；
三分台账 `112 / 212 / 90 = 414`、`behavior_ids=305`、`todo=0` 均不变。

本地提交 `61d44bec`，**未推送**。本机 16 checks / 0 issues、
`validate --all --strict` 99 passed；VM 全量同步（归一化 5440 文件、基线 `9c3cf1b`，
VM 负载较高耗时 5m4s）后四个定向单测 4 tests / 0 failures（7m44s）、
`createLightningEffectX` 真红 BUILD FAILED 与还原后绿、整链（覆盖率 25.65%
门禁通过）与 native 冒烟 `OK: playtest log assertions passed` 全通过；
逐项实测见 P5 `tasks.md` 第 5 节。
`ubersplats` 调用点、`Effectart` / `Specialart` 槽位、信息面板 Status 行逐能力绑定
仍登记为剩余边界（续作另立 change）；知识库对照篇刷新已在 P5 收尾完成，不虚构完成结论。

## P6 里程碑收尾（2026-12-27，本机与 VM 实测）

- 完成判据按 D5 逐条复核：**三分台账收敛** —— `112 Java 硬编码 +
  212 字段近似接线 + 90 限时状态骨架 = 414`，P1 已收敛到数据纪律允许的最小骨架集
  （33 个有语义行但缺模板形状、57 个连语义行也没有），P2/P3/P4 的精度批次与
  P5 的表现绑定均不改 code 归属；`audit-abilities --asset-codes` 为
  `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `ASSET rows_with_alias=410 distinct_codes=414`、
  `STATUS done=113 alias=304 partial=0 todo=0`，`behavior_ids=305` 与 `todo=0` 不变。
  **表现绑定计数可核验** —— 里程碑权威基线 45 / 302 个配置 id，P5 两批后按本组
  可复算口径为 51 / 302；只读复算 `core/assets/abilityBehaviors/*.json` 共 33 个文件，
  `createTemporarySpellEffectOnUnit` 31 个动作、`createTimedBuff` 36 个动作
  （127 个 id 自动分发 sound）、`createTimedArtBuff` 4 个、`createLightningEffect` 2 个 id；
  权威基线 45 与本组口径差异如实保留。
  **派生清单全部完成** —— P1（已归档）、P2 / P3 / P4（第四批精度升级与形状缺口登记后
  独立归档）、P5（两批表现绑定、边界更正、知识库刷新后独立归档），
  五份主规格均已由 `openspec archive` 同步；里程碑本 change 由 `openspec list` 报 ✓ Complete。
- 知识库同步：`docs/porting/comparison/01-技能完成度与openwar3对照.md` 第 7 节与第 8 节、
  `docs/porting/openwar3/details/01-技能语义注册表与分派.md` 第 8 节就地刷新
  （编号只增不重排、四向 See also 与链接有效），`docs/explanation/ability-registration.md`
  第七节同步表现绑定口径；`python tools/checks/check_doc_links.py` 由 `check_all.py` 覆盖通过。
- 冻结边界复核：16 项门禁 / 8 评审维度 / CI 步骤 / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，无新增 `tools/checks/check_*.py`，
  共享行未越界，未启用 `abilities_main`，资产 SLK / 临时 ini / native 日志不入库；
  远端同步仍归程序员手动。
- VM 复核（2026-12-27 实测）：按 `git ls-tree -r --name-only HEAD` 与 `git ls-files`
  差集删除 17 个孤立文件并删除残留空目录，归一化 5442 个文件，
  最小 git 基线 `1730a79`；`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 99 passed（`No active changes found` 后按主规格校验），
  `warsmash.py verify --skip-build` 覆盖率 TOTAL 25.65%（line 30739/119823）
  `OK: coverage gate passed`、changed-line 门 0/0 SKIP；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m" --wait 120 --steps 8 --out /tmp/native-smoke-p6`
  → `OK: playtest log assertions passed`（沿用现有 native binary，本组无生产 Java 改动），
  一条脚本输入 WARN 与既有批次一致，日志与截图不入库。
- 归档结论：`openspec archive 2026-12-27-ability-completion-milestone --yes` 同步
  `openspec/specs/ability-completion-milestone/spec.md`（6 条 ADDED Requirements），
  change 移入 `openspec/changes/archive/`，`openspec list` 报 `No active changes found`；
  P1 / P2 / P3 / P4 / P5 五份派生主规格与里程碑主规格均已入库。
  本轮本地提交 `b6741d7f` / `a669334c`，提交时**未推送**，由程序员手动同步。
- 剩余边界（不因里程碑归档而消失）：`ubersplats` 调用点、`Effectart` / `Specialart`
  槽位、`Buffart` / `Bufftip` / `Buffubertip` 的信息面板 Status 行逐能力绑定、
  共享骨架条目的逐 code 分发，以及 205 个字段近似接线中无既有形状的语义字段；
  续作按里程碑 D2 的派生契约另立 change，不据本归档声称与原版行为逐帧一致。
