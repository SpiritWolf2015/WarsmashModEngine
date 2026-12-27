# Tasks

## 1. 前置固化

- [x] 1.1 按里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`，design 声明 55 个 code 集合（按 7 个文件唯一归属）、
  P3 独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节（逐条带 `openwar3/相对路径:行号` 锚），
  tasks 沿用里程碑 D4 验收链。
- [x] 1.2 只读复算三分台账（`112 + 205 + 97 = 414`）、`warsmash.py audit-abilities --asset-codes` 输出、
  7 个配置文件的 id 集合与 5 个单测的断言形状，确认与 P2/P4 文件集合无交集、无重复归属，
  并把复核结果写进验收记录。
- [x] 1.3 逐 code 核对 1.27a `Units\AbilityMetaData.csv` 的 `useSpecific` 语义行与
  `AbilityData.csv` / `UI\WorldEditStrings.txt` 取值，形成首批语义表；按召唤 / 变形 / 尸体 /
  守卫 / 已对齐精度的机制族归类，标记 `launchWave` / `morphToggle` 等无等价物的边界。

## 2. 精度批次

- [x] 2.1 按 D3 在同一配置文件内以确认语义驱动的行为替换既有近似条目，分批实施并更新对应
  解析契约单测断言；每批只改 P3 独占文件集合，不重复注册 id、不引入未播种 RNG / 墙钟时间 / 线程调度。
- [x] 2.2 每批只读统计三分计数前后变化与 FX 绑定 id 数变化，
  跑 `python tools/warsmash.py audit-abilities --asset-codes <清单>` 确认 `behavior_ids` 与 `todo` 口径不变，
  并把本批 code 的语义来源行、接线形状与剩余边界写进验收记录。
- [x] 2.3 行为变化时同步 `docs/explanation/ability-registration.md`，并把对照结论就地刷新到
  `docs/porting/openwar3/details/01-技能语义注册表与分派.md` 与
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`（编号只增不重排），保持四向 See also 与链接有效。

## 3. 集成验收

- [x] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2026-12-27-ability-summon-morph-precision --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM（`git archive HEAD` + 按 `git ls-files`
  归一化 CRLF→LF + 最小 git 基线），跑 5 个定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行 native 冒烟：纯配置变化沿用现有 native binary，用
  `play --mode native --window --ini <临时 ini> --loadfile` 断言地图加载标记，记录日志与截图实测结果；
  日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

- 本机提交 `b2693177`（`ANso` 接周期伤害形状 + `HeroAbilityCompletionConfigurationTest` 断言），**未推送**。
- 本批语义来源行：`ANso` 的 `Nso1`（攻击数量，DataA）、`Nso2`（攻击持续时间，DataB）、
  `Nso3`（攻击减少，DataC）、`Nso4`（移动速度减少 %，DataD）、`Nso5`（攻击速度减少 %，DataE）。
  `heroAbilityCompletion.json` 的 `ANso` 由 `createTimedBuff` + `addBuff` 限时状态升级为
  `createTimedTickingBuff` + `periodicExecute` + `damageTarget(getAbilityDataAsFloat A)` + `addBuff`，
  与同族 `ANmr` 的 `createTimedTickingBuff` 形状一致，duration 仍读 `getAbilityDuration`。
  `Nso4` / `Nso5` 无对应既有 stat buff 类型（资产行为空值），登记为剩余精度边界。

- 台账（414 口径）：本批为**字段精度升级**，不改 code 归属，
  `112 Java 硬编码 + 212 字段近似接线 + 90 限时状态骨架 = 414` 不变，
  36 个物品骨架子集仍为 33；`behavior_ids=305`、`todo=0` 不变；
  `audit-abilities --asset-codes` 为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`。FX 绑定 id 数仍为 45（P5 范围）。
- 本机：`check_java_format.py --base origin/main` 检查 3 个变更 Java 文件通过、
  `python tools/check_all.py` 16 checks / 0 issues、`openspec validate <change> --strict` valid、
  `openspec validate --all --strict` 99 passed；本地提交见上，**未推送**。
- VM 全量同步：归一化 5436 个文件、无孤立删除，最小 git 基线 `a3ad576`；
  `python3 tools/check_all.py` 16 checks / 0 issues、`openspec validate --all --strict` 99 passed。
  三组按 D3 的不相交文件集合并行开工，共享一次 VM 全量同步、一次整链与一次 native 冒烟，如实记录。
- 三组定向单测 `--rerun-tasks` → `3 tests / 0 failures`；共享真红同时注入三处
  （P2 `MAXHP`→`MAXMP`、P3 `createTimedTickingBuff`→`createTimedBuff`、P4 `Afzy` 第二项 `MVSPD`→`HPGEN`）
  → BUILD FAILED，从本机 scp 还原三文件后 `--rerun-tasks` BUILD SUCCESSFUL。
- 整链：`test --lite` / `./gradlew build` / `verify --skip-build` 全通过，
  覆盖率 TOTAL 25.65% `OK: coverage gate passed`，changed-line 门 0/0 SKIP。
- native 冒烟：纯配置变化沿用现有 native binary（未重新 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m" --wait 120 --steps 8 --out /tmp/native-smoke-p234-batch1`
  → `OK: playtest log assertions passed`；两条脚本输入 WARN 与既有批次一致；日志与截图不入库。
- 前置核算（只读）：205 个近似接线中 191 个有 `useSpecific` 语义行；已生成
  「语义行字段 vs 配置已用 `dataField`」缺口清单作为后续批次输入。
  本批只做语义行明确且同文件既有形状可复用的确定性升级点，其余逐 code 语义与形状核对属长期精度工作，
  不把字段近似接线冒充完整行为、不凭技能名猜列、不发明数值。
- 越界发现：无；共享行、其它派生文件集合与全部冻结边界均未改。

### 后续批次（2026-12-27，本机与 VM 实测）

- 本机提交 `bcff64c5`（`AOhx` 对齐 `Aply` 的变形形状 + `MorphAbilitiesConfigurationTest` 断言），**未推送**。
- 语义来源行：`AOhx` 与 `Aply` 共享 `Ply1`（最大野生生物等级）、`Ply2`（变形单位-地面，DataB）、
  `Ply3`~`Ply5`（各形态单位列表）。`morphAbilities.json` 的 `AOhx` 由
  `createTimedBuff` + `addBuff` 限时状态升级为与同文件 `Aply` 一致的
  `transformUnitInstant`（`alternateUnitId: getAbilityDataAsID B`，`duration: getAbilityDuration`），
  `onEndCasting` 由 2 个动作收敛为 1 个；`Ply3`~`Ply5` 的形态列表无既有分发形状，登记为剩余边界。

- 台账（414 口径）：本批仍为字段精度升级，`112 / 212 / 90 = 414` 不变，
  36 个物品骨架子集 33、`behavior_ids=305`、`todo=0`、FX 绑定 45 均不变；
  `audit-abilities --asset-codes` 为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`。
- 本机：`check_java_format.py --base origin/main` 检查 4 个变更 Java 文件通过、
  `check_all.py` 16 checks / 0 issues、三个 `openspec validate <change> --strict` 均 valid、
  `validate --all --strict` 99 passed。
- VM 全量同步：归一化 5437 个文件、无孤立删除，最小 git 基线 `36c5335`；
  `python3 tools/check_all.py` 16 checks / 0 issues、`openspec validate --all --strict` 99 passed。
  三组按 D3 的不相交文件集合共享一次 VM 全量同步、一次整链与一次 native 冒烟，如实记录。
- 四个定向单测 `--rerun-tasks` → `4 tests / 0 failures`；共享真红同时注入四处
  （`percentageBooleanField C`→`B`、`AUav` 的 `percentageOverride true`→`false`、
  `AOhx` 追加一个 `addBuff`、`subtractMp`→`subtractMpX`）→ BUILD FAILED，
  从本机 scp 还原四文件并归一化后 `--rerun-tasks` BUILD SUCCESSFUL。
- 整链：`test --lite` / `./gradlew build` / `verify --skip-build` 全通过，
  覆盖率 TOTAL 25.65%（line 30735/119823）`OK: coverage gate passed`，changed-line 门 0/0 SKIP。
- native 冒烟：纯配置变化沿用现有 native binary（未重新 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m" --wait 120 --steps 8 --out /tmp/native-smoke-p234-batch2`
  → `OK: playtest log assertions passed`；脚本输入 WARN 与既有批次一致；日志与截图不入库。
- 缺口清单推进口径：按「语义行字段 vs 配置已用 `dataField`」清单只挑语义行明确、
  既有形状可复用且同文件有先例的确定性升级点；布尔标志字段已用
  `percentageBooleanField` / `flatBooleanField` / `targetMeleeField` / `targetRangeField`
  读取者不算缺口，无对应既有 action 或 stat buff 类型者逐条登记为剩余边界，
  不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为。
- 越界发现：无；共享行、其它派生文件集合与全部冻结边界均未改。

### 点名缺口批次：Acri（2026-12-27，本机与 VM 实测）

- 本机提交 `3d238d6d`（`precisionAlignedAbilities.json` 补两组减值 buff +
  `PrecisionAlignedAbilitiesConfigurationTest` 断言），**未推送**。
- 语义来源行：`Acri`（Cripple）的 `Cri1`（移动速度减少 %，DataA=0.75）、
  `Cri2`（攻击速度减少 %，DataB=0.5）、`Cri3`（伤害减少，DataC=0.5）。
  该条目原在 `createTimedBuff` 的 `onAddActions` 里只接 `MVSPD(negative A)`；
  本次按同文件既有 `createNonStackingStatBuff` + `addNonStackingStatBuff` 形状补
  `ATKSPD(negative B)`（stackingKey `crippleAtkspd`）与
  `ALLATK(negative C)`（stackingKey `crippleDamage`），`onAddActions` 由 2 个动作增至 6 个；
  `ATKSPD` / `ALLATK` 均为既有 `NonStackingStatBuffType` 枚举值，数值一律经数据回调读取。

- 台账（414 口径）：本批仍为字段精度升级，`112 / 212 / 90 = 414` 不变，
  36 个物品骨架子集 33、`behavior_ids=305`、`todo=0`、FX 绑定 45 均不变；
  `audit-abilities --asset-codes` 为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`。
- 本机：`check_java_format.py --base origin/main` 检查 2 个变更 Java 文件通过、
  `check_all.py` 16 checks / 0 issues、三个 `openspec validate <change> --strict` 均 valid、
  `validate --all --strict` 99 passed。
- VM 全量同步：归一化 5437 个文件、无孤立删除，最小 git 基线 `b56c04f`；
  `python3 tools/check_all.py` 16 checks / 0 issues、`openspec validate --all --strict` 99 passed。
- 三个定向单测 `--rerun-tasks` → `3 tests / 0 failures`，耗时 19m58s
  （VM 负载 average 10.55 导致 `:core:compileTestJava` 全量重编译显著变慢，如实记录不设阈值）；
  两处共享真红（`subtractMp`→`subtractMpX`、`crippleAtkspd`→`crippleSpeedX`）→ BUILD FAILED（9s），
  从本机 scp 还原两文件并归一化后 BUILD SUCCESSFUL（4s）。
- 整链：`test --lite`（29s）/ `./gradlew build`（13s）/ `verify --skip-build` 全通过，
  覆盖率 TOTAL 25.65%（line 30735/119823）`OK: coverage gate passed`，changed-line 门 0/0 SKIP。
- native 冒烟：纯配置变化沿用现有 native binary（未重新 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m" --wait 120 --steps 8 --out /tmp/native-smoke-p234-batch3`
  → `OK: playtest log assertions passed`；两条脚本输入 WARN 与既有批次一致；日志与截图不入库。
- 缺口清单推进口径：只把语义行与既有形状直接对应者接线；无对应 action / stat buff 类型者
  逐条复核并登记为形状缺口，不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为。
- 越界发现：无；共享行、其它派生文件集合与全部冻结边界均未改。

### 缺口清单第四批：AIdi/Adch/Adis 与 Aadm（2026-12-27，本机与 VM 实测）

- 本机提交 `52dc8040`（`precisionAlignedAbilities.json` 两个条目补 `subtractMp` +
  `PrecisionAlignedAbilitiesConfigurationTest` 断言），提交时**未推送**，后由程序员手动推送。
- 语义来源行（1.27a `Units\AbilityMetaData.csv` 的 `useSpecific`）：`AIdi` 的 `Idim`
  （每个单位魔法损失，DataA），`Adch` / `Adis` / `Aadm` 共享的 `Adm1`（魔法损失，DataA）。
  `AIdi` / `Adch` / `Adis` 的共享 `NORMAL_POINTTARGET` 条目在
  `iterateUnitsInRangeOfLocationMatchingCondition` 的 `iterationActions` 里由单个
  `damageTarget(B)` 补为 `damageTarget(B)` +
  `subtractMp(getEnumUnit, getAbilityDataAsFloat A)`；`Aadm` 的 `NORMAL_UNITTARGET` 条目
  `onEndCasting` 由 1 个动作增至 2 个，第二项为
  `subtractMp(getAbilityTargetedUnit, getAbilityDataAsFloat A)`。
  `subtractMp` 沿用同文件 `ANmr` 与 P4 `Adtn` 的既有形状，数值一律经数据回调读取；
  `Aadm` 的 `Adm1` 与 `AIdi` 组的 `Idim` 均为「魔法损失」语义，不凭技能名猜列、不发明数值。
- 单测新增两条断言：`json` 中 `"type": "subtractMp"` 出现 3 次（既有 `ANmr` + 本批两处），
  以及 `get(11)`（`Aadm`）的 `onEndCasting` 大小为 2；前者是真红注入点。

- 台账（414 口径）：本批仍为字段精度升级，`112 / 212 / 90 = 414` 不变，
  36 个物品骨架子集 33、`behavior_ids=305`、`todo=0`、FX 绑定 45 均不变；
  `audit-abilities --asset-codes` 为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `ASSET rows_with_alias=410 distinct_codes=414`、`STATUS done=113 alias=304 partial=0 todo=0`。
- 本机：`check_java_format.py --base origin/main` 检查 1 个变更 Java 文件通过（一次续行空格缩进
  触发 `FMT_INDENT`，改为单行断言后通过）、`check_all.py` 16 checks / 0 issues、
  三个 `openspec validate <change> --strict` 均 valid、`validate --all --strict` 99 passed。
- VM 全量同步：归一化 5437 个文件、无孤立删除，最小 git 基线 `faa9ef8`；
  `python3 tools/check_all.py` 16 checks / 0 issues、`openspec validate --all --strict` 99 passed。
- 定向单测 `PrecisionAlignedAbilitiesConfigurationTest` → `1 test / 0 failures`；
  真红把第 3 处 `"type": "subtractMp"` 注入为 `subtractMpX` → `--rerun-tasks` 报
  `AssertionFailedError at ...java:30`、`1 test completed, 1 failed`、BUILD FAILED（1m32s）；
  从本机 scp 还原单文件并归一化后 `--rerun-tasks` BUILD SUCCESSFUL（42s）、`1 test / 0 failures`。
- 整链：`test --lite`（25s）/ `./gradlew build`（6s）/ `verify --skip-build`（12s）全通过，
  覆盖率 TOTAL 25.65%（line 30735/119823）`OK: coverage gate passed`，changed-line 门 0/0 SKIP。
- native 冒烟：纯配置变化沿用现有 native binary（未重新 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m" --wait 120 --steps 8 --out /tmp/native-smoke-p234-batch4`
  → `OK: playtest log assertions passed`；两条脚本输入 WARN 与既有批次一致；日志与截图不入库。
- 剩余边界：本组 `precisionAlignedAbilities.json` 的 `AIta` / `Afla` / `Andt`（`Idet` / `Fla1`
  侦察类型）、`AIwb` / `Aens` 族（`Ens1`~`Ens3` 空中单位参数）、`ANsa`（`Nsa1` 建造类型允许）
  等仍无对应既有 action / stat buff 类型，按 D3 登记为形状缺口，不把字段近似接线冒充完整行为。
- 越界发现：无；共享行、其它派生文件集合与全部冻结边界均未改。

## 5. 回写里程碑与归档

- [x] 5.1 归档前在 `openspec/changes/2026-12-27-ability-completion-milestone/tasks.md` 的派生清单把
  `P3 ability-summon-morph-precision` 条目标记为完成并填本地提交 hash（明确**未推送**），
  里程碑保持活动状态直到派生清单全部完成。
- [x] 5.2 复核 16 项门禁 / 8 评审维度 / CI 步骤 / AOT 元数据 / 依赖版本线 / 热更语法子集与
  2000 与 200 有效行红线未改，无新增 `tools/checks/check_*.py`，共享行未越界；
  复核完成后独立归档本 change 并同步主规格。
