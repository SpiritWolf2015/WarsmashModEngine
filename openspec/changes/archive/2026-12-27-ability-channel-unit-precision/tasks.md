# Tasks

## 1. 前置固化

- [x] 1.1 按里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`，design 声明 65 个 code 集合（按 14 个文件唯一归属）、
  P4 独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节（逐条带 `openwar3/相对路径:行号` 锚），
  tasks 沿用里程碑 D4 验收链。
- [x] 1.2 只读复算三分台账（`112 + 205 + 97 = 414`）、`warsmash.py audit-abilities --asset-codes` 输出、
  14 个配置文件的 id 集合与 4 个单测的断言形状，确认与 P2/P3 文件集合无交集、
  `Bmil` / `ushd` 两个非资产 id 不计入本组，并把复核结果写进验收记录。
- [x] 1.3 逐 code 核对 1.27a `Units\AbilityMetaData.csv` 的 `useSpecific` 语义行与
  `AbilityData.csv` / `UI\WorldEditStrings.txt` 取值，形成首批语义表；按引导 / 波次区域 /
  四族单位主动 / 反应与单位状态的机制族归类，目标类型读能力自身数据、不凭技能名猜列。

## 2. 精度批次

- [x] 2.1 按 D3 在同一配置文件内以确认语义驱动的行为替换既有近似条目，分批实施并更新对应
  解析契约单测断言；每批只改 P4 独占文件集合，不重复注册 id、不引入未播种 RNG / 墙钟时间 / 线程调度。
- [x] 2.2 每批只读统计三分计数前后变化与 FX 绑定 id 数变化，
  跑 `python tools/warsmash.py audit-abilities --asset-codes <清单>` 确认 `behavior_ids` 与 `todo` 口径不变，
  并把本批 code 的语义来源行、接线形状与剩余边界写进验收记录。
- [x] 2.3 行为变化时同步 `docs/explanation/ability-registration.md`，并把对照结论就地刷新到
  `docs/porting/openwar3/details/01-技能语义注册表与分派.md` 与
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`（编号只增不重排），保持四向 See also 与链接有效。

## 3. 集成验收

- [x] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2026-12-27-ability-channel-unit-precision --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM（`git archive HEAD` + 按 `git ls-files`
  归一化 CRLF→LF + 最小 git 基线），跑 4 个定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行 native 冒烟：纯配置变化沿用现有 native binary，用
  `play --mode native --window --ini <临时 ini> --loadfile` 断言地图加载标记，记录日志与截图实测结果；
  日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

- 本机提交 `1dafd251`（`Afzy` 补数据字段 + `UnitStateAbilitiesConfigurationTest` 断言），**未推送**。
- 本批语义来源行：`Afzy` 的 `Blo1`（攻击速度增加 %，DataA）、`Blo2`（移动速度增加 %，DataB）、
  `Blo3`（换算系数，DataC）。`unitStateAbilities.json` 的 `Afzy` 由 `PASSIVE_STATS` + `ATKSPD(A)`
  补为 `ATKSPD(A)` + `MVSPD(B)`，与同文件 `Ablo`（语义行相同、已接两项）对齐；
  `Blo3` 无对应既有 stat buff 类型，登记为剩余精度边界。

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

- 本机提交 `5b3b5230`（`Adtn` 补 `subtractMp` + `AreaWaveAbilitiesConfigurationTest` 断言），**未推送**。
- 语义来源行：`Adtn` 的 `Dtn1`（魔法损失(每个单位)，DataA）与 `Dtn2`（伤害，DataB）。
  `areaWaveAbilities.json` 的 `iterateUnitsInRangeOfLocationMatchingCondition` 的
  `iterationActions` 由单个 `damageTarget(B)` 补为 `damageTarget(B)` +
  `subtractMp(getAbilityDataAsFloat A)`，`subtractMp` 沿用 `precisionAlignedAbilities.json`
  中 `ANmr` 的既有形状，数值一律经数据回调读取。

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

### 点名缺口批次：Achd 复核（2026-12-27，只读复核 + VM 实测）

- 本批 P4 **无配置改动**：按点名要求复核 `Achd`（Cargo Hold Death）的
  `Chd1`（移动升级频率，DataA=10）、`Chd2`（攻击升级频率，DataB=10）、
  `Chd3`（召唤单位伤害，DataC=0）。`unitStateAbilities.json` 的 `Achd` 已用
  `A` 作 `periodicExecute.delaySeconds`、`C` 作 `damageTarget.damage`；
  `B` 与 A 并列为升级频率而非周期伤害间隔，`periodicExecute` 只有单一 `delaySeconds`、
  也无对应「升级频率」的既有 action 或 stat buff 类型。
  按 D6 的数据纪律判定为**形状缺口**，保持原配置并如实登记，不发明第二个周期动作。
  同批复核 `ANmo` 的 `Esf3`（建筑时间减少，DataC=0.35）亦无对应既有形状（A 已作伤害、
  B 已作 `delaySeconds`），同样登记边界。
- P4 定向单测 `UnitStateAbilitiesConfigurationTest` 照跑，验证既有配置未被本批其它组改动破坏；
  本批真红点来自 P2/P3 两处注入，P4 无新增真红点，如实说明。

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

### 缺口清单第四批：形状边界只读复核（2026-12-27，无配置改动）

- 本批 P4 **无配置改动**：按「语义行字段 vs 配置已用 `dataField`」清单复核后，
  剩余缺口均无确认的既有 action / stat buff 形状，按 D3 / D6 逐条登记为形状缺口，不接线。
  复核点（语义来源均为 1.27a `Units\AbilityMetaData.csv` 的 `useSpecific` 行）：
  `areaWaveAbilities.json` 的 `Advm`（`dvm1/dvm2 每个单位的生命值/魔法值`，该文件无
  `heal` / `addMp` 形状）、`AOeq`（`Oeq1 效果延迟`、`Oeq3 单位降速(%)`、`Oeq4 最终区域`，
  `periodicExecute.delaySeconds` 为 `rawFloat 1`，无对应形状）、
  `ACbf`/`ACtc` 共享条目的 `Ucs2/Ucs3/Ucs4/Nbf5` 与 `Ctc2/Ctc3/Ctc4`（B/C/D/E 语义随
  code 不同，同一条目不能按 code 分别接线）；
  `channelAbilities.json` 的 `ANsu`/`Aams`/`Apsh`/`Auhf` 共享 `createTimedBuff` 骨架，
  `Ams1~Ams4` / `Hbn1/Hbn2` / `Uhf1/Uhf2` 同样无法按 code 分别接线，
  `Amfl` 的 `mfl5 伤害魔法施放时间间隔` 与既有 `getAbilityCastTime` 形状不对应；
  `unitStateAbilities.json` 的 `Aprg`（`Prg2/Prg4/Prg5/Prg6`，无 `subtractMp` / 暂停形状）
  与 `reactions.json` 的 `AIdd`（`Def3/Def4 移动/攻击速度因素`，无 stat buff 形状）、
  `ANse`（`Nse1 护盾魔法施放时间间隔`）亦无对应形状。
  `Achd` 的 `Chd2` 与 `ANmo` 的 `Esf3` 沿用上批的形状缺口登记。
- 不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为。

- 台账（414 口径）：本批无改动，`112 / 212 / 90 = 414` 不变，
  36 个物品骨架子集 33、`behavior_ids=305`、`todo=0`、FX 绑定 45 均不变；
  `audit-abilities --asset-codes` 为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`。
- 本机：`check_java_format.py --base origin/main` 检查 1 个变更 Java 文件通过（P3 单测）、
  `check_all.py` 16 checks / 0 issues、三个 `openspec validate <change> --strict` 均 valid、
  `validate --all --strict` 99 passed。
- VM 全量同步：归一化 5437 个文件、无孤立删除，最小 git 基线 `faa9ef8`；
  `python3 tools/check_all.py` 16 checks / 0 issues、`openspec validate --all --strict` 99 passed。
- 定向单测与真红真绿：本批真红点来自 P3 的 `subtractMp`→`subtractMpX` 注入，
  P4 无新增真红点；`PrecisionAlignedAbilitiesConfigurationTest` → `1 test / 0 failures`，
  真红 `1 test completed, 1 failed`、BUILD FAILED（1m32s），还原后 BUILD SUCCESSFUL（42s）。
- 整链：`test --lite`（25s）/ `./gradlew build`（6s）/ `verify --skip-build`（12s）全通过，
  覆盖率 TOTAL 25.65%（line 30735/119823）`OK: coverage gate passed`，changed-line 门 0/0 SKIP。
- native 冒烟：纯配置变化沿用现有 native binary（未重新 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m" --wait 120 --steps 8 --out /tmp/native-smoke-p234-batch4`
  → `OK: playtest log assertions passed`；两条脚本输入 WARN 与既有批次一致；日志与截图不入库。
- 越界发现：无；共享行、其它派生文件集合与全部冻结边界均未改。

## 5. 回写里程碑与归档

- [x] 5.1 归档前在 `openspec/changes/2026-12-27-ability-completion-milestone/tasks.md` 的派生清单把
  `P4 ability-channel-unit-precision` 条目标记为完成并填本地提交 hash（明确**未推送**），
  里程碑保持活动状态直到派生清单全部完成。
- [x] 5.2 复核 16 项门禁 / 8 评审维度 / CI 步骤 / AOT 元数据 / 依赖版本线 / 热更语法子集与
  2000 与 200 有效行红线未改，无新增 `tools/checks/check_*.py`，共享行未越界；
  复核完成后独立归档本 change 并同步主规格。
