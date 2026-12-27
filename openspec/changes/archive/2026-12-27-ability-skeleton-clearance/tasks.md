# Tasks

## 1. 前置固化

- [x] 1.1 按里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`，design 声明 97 个 code 集合、36 个物品骨架子集口径、
  P1 独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节（逐条带 `openwar3/相对路径:行号` 锚），
  tasks 沿用里程碑 D4 验收链。
- [x] 1.2 只读复算三分台账（`112 + 205 + 97 = 414`）、`warsmash.py audit-abilities --asset-codes` 输出、
  两个批次文件的 id 集合与两个批次单测的断言形状，确认 `skel & hard = 0`、无重复归属，
  并把复核结果写进验收记录。
- [x] 1.3 逐 code 核对 1.27a `Units\AbilityMetaData.csv` 的 `useSpecific` 语义行与
  `AbilityData.csv` / `UI\WorldEditStrings.txt` 取值，形成首批语义表；
  无语义行或既有模板形状不足者登记为剩余边界，不猜测列含义、不发明数值。

## 2. 骨架清零批次

- [x] 2.1 按 D3 原子形状分批实施：从骨架条目移除本批 id → 在同一批次文件内追加由数据回调驱动的
  行为条目 → 更新对应批次解析契约单测断言；每批只改 P1 独占文件集合，不重复注册 id。
- [x] 2.2 每批只读统计三分计数前后变化、36 个物品骨架计数与 FX 绑定 id 数变化，
  跑 `python tools/warsmash.py audit-abilities --asset-codes <清单>` 确认 `behavior_ids` 与 `todo` 口径不变，
  并把语义来源行、接线形状与剩余边界写进验收记录。
- [x] 2.3 行为变化时同步 `docs/explanation/ability-registration.md`，并把对照结论就地刷新到
  `docs/porting/openwar3/details/01-技能语义注册表与分派.md` 与
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`（编号只增不重排），保持四向 See also 与链接有效。

## 3. 集成验收

- [x] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2026-12-27-ability-skeleton-clearance --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM（`git archive HEAD` + 按 `git ls-files`
  归一化 CRLF→LF + 最小 git 基线），跑两个批次定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行 native 冒烟：纯配置变化沿用现有 native binary，用
  `play --mode native --window --ini <临时 ini> --loadfile` 断言地图加载标记，记录日志与截图实测结果；
  日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

- 本机提交 `457e321d`（5 个 code 原子移出 + 新配置 + 新单测 + 两批次单测断言 + D2/D3 就地登记）、
  `583f0236` 与 `3769f4e0`（批次5 单测残留代表 id 断言的两次修复），**均未推送**；
  `check_java_format.py --base origin/main` 检查 3 个变更 Java 文件通过，
  `python tools/check_all.py` 16 checks / 0 issues，`openspec validate --all --strict` 99 passed。
- 台账（414 口径、分类优先级 Java 硬编码 → 骨架 → 近似接线）：
  骨架 97 → **92**、近似接线 205 → **210**、Java 硬编码 **112**，总和恒为 414；
  36 个物品骨架按「任一 `I` 行」口径降为 **34**（本批移出的 `AIbl` / `AIcf` 属该子集），仍为 92 的子集。
  `behavior_ids=305` 不变；`audit-abilities --asset-codes /tmp/alias_code.tsv` 为
  `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、`ASSET rows_with_alias=410 distinct_codes=414`、
  `STATUS done=113 alias=304 partial=0 todo=0`。`Bmil` / `ushd` 两个非资产 id 按 D1 口径排除。
- 本批语义来源行（1.27a `Units\AbilityMetaData.csv` 的 `useSpecific`）：
  `Asod` / `Aspd` / `Assp` 用 `Sod1`（单位数量，DataA）与 `Sod2`（单位类型，DataB）；
  `AIbl` 用 `Ibl1`（创建单位(每个玩家种族)，`UnitID1`）；
  `AIcf` 用 `Icfd`（每个持续时间的伤害，DataA）与 `Area1`。
  接线形状分别为 `for` + `createUnit(getAbilityDataAsID)`、`createTimedLifeBuff` + `createUnit(getAbilityUnitId)`、
  `iterateUnitsInRangeOfLocationMatchingCondition` + `damageTarget(getAbilityDataAsFloat)`，
  数值一律经既有数据回调读取、不写成字面量。
- FX 绑定 id 数变化：本批未新增 FX 动作，302 个配置 id 中 45 个带任意 FX 动作的基线不变（表现绑定属 P5）。
- VM 同步口径：全量 `git archive HEAD` + 按 `git ls-files` 归一化 5435 个文件、无孤立删除，最小 git 基线
  `9229222`；单文件修复两次 scp 后基线 `fde1a22`。VM 上 `python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 99 passed。
- 定向单测 `--rerun-tasks`：`3 tests / 0 failures`。首次 `:core:test` 因
  `PrecisionAlignedBatch5ConfigurationTest` 残留 `assertTrue(ids.contains("AIbl"))` 失败，
  修复提交 `583f0236` 又因误选 `Aspa`（属批次4 而非批次5）失败，改用 `Aabs` 的 `3769f4e0` 后通过，如实记录。
  真红把新配置的 `getAbilityDataAsID` 临时替换成 `getAbilityUnitId` → BUILD FAILED（新单测断言失败），
  还原后 `--rerun-tasks` BUILD SUCCESSFUL。
- 整链：`python3 tools/warsmash.py test --lite` / `./gradlew build` / `verify --skip-build` 全通过；
  覆盖率 TOTAL 25.65% `OK: coverage gate passed`，changed-line 门 0/0 SKIP。
- native 冒烟：纯配置变化沿用现有 native binary（未重新 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m" --wait 120 --steps 8 --out /tmp/native-smoke-p1-batch1`
  → `OK: playtest log assertions passed`；两条脚本输入 WARN（`Selecting a unit`、`CBehaviorMove - init path` 未观察到）；
  日志 `play.log` 与截图 `play.png` 不入库。沿用既有 native cwd 边界：新增 JSON 配置在 native 冒烟中不加载，
  冒烟只验证启动与地图加载。
- 剩余边界：92 个骨架中 35 个有 `useSpecific` 语义行、57 个连语义行也没有；按 D3/D6 不猜测列含义、
  不发明数值、不据 openwar3 handler 存在性反推语义，保持骨架并逐条登记。
  2026-12-27 人拍板把里程碑 D5 归档条件修订为「骨架收敛到数据纪律允许的最小集」并授权继续 P1 可表达批次；
  本批记录按新口径如实保留剩余边界，不虚构清零、不提前归档 P1。
  知识库结论已就地刷新到 `docs/porting/comparison/01-技能完成度与openwar3对照.md` 与
  `docs/explanation/ability-registration.md`（编号只增不重排），四向 See also 与链接有效。
- 越界发现：无；共享行、其它派生文件集合、16 项门禁 / 8 评审维度 / CI 步骤 / AOT 元数据 /
  依赖版本线 / 热更语法子集与 2000 与 200 有效行红线均未改。

### 第二批（2026-12-27，本机与 VM 实测）

- 本机提交 `2814c857`（`AIaa` / `ANht` 移出批次文件 + 追加两条模板条目 + 三个单测断言更新），
  **未推送**；`check_java_format.py --base origin/main` 检查 3 个变更 Java 文件通过、
  `check_all.py` 16 checks / 0 issues、`openspec validate --strict` valid。
- 台账（414 口径）：骨架 92 → **90**、近似接线 210 → **212**、Java 硬编码 **112**，总和恒为 414；
  36 个物品骨架子集 34 → **33**（`AIaa` 属该子集）；`behavior_ids=305`、`todo=0` 不变。
- 本批语义来源行：`AIaa` 用 `Iaa1`（攻击修改，DataA）接 `PASSIVE_STATS` + `ATK`(A)；
  `ANht` 用 `Roa1`（伤害增加 %，A）、`Roa2`（防御增加，B）、`Roa3`（生命值恢复速度，C）、
  `Roa4`（魔法再生，D）接 `AURA_STATS` + `ATK`(percentageOverride true) / `DEF` / `HPGEN` / `MPGEN`。
  数值全部经 `dataField` 读取；`Roa5`–`Roa7`（喜欢进攻 / 喜欢友好 / 最多单位）无对应既有 action，登记为边界。
  FX 绑定 id 数仍为 45（P5 范围）。
- VM 全量同步：归一化 5435 个文件、无孤立删除，基线 `4eb82b2`；
  `python3 tools/check_all.py` 16 checks / 0 issues、`openspec validate --all --strict` 99 passed。
- 三个定向单测 `--rerun-tasks` → `3 tests / 0 failures`；真红把 `AURA_STATS` 临时替换为
  `PASSIVE_STATS` → BUILD FAILED（新单测 `AURA_STATS` 断言失败），还原后 BUILD SUCCESSFUL。
- 整链：`test --lite`（11m44s）/ `./gradlew build`（2m47s）/ `verify --skip-build` 全通过，
  覆盖率 TOTAL 25.65% `OK: coverage gate passed`，changed-line 门 0/0 SKIP。
- native 冒烟：纯配置变化沿用现有 native binary（未重新 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m" --wait 120 --steps 8 --out /tmp/native-smoke-p1-batch2`
  → `OK: playtest log assertions passed`；两条脚本输入 WARN 与第一批一致；日志与截图不入库。
- 收敛结论（人拍板口径）：两批共 7 个 code 可严格升级，剩余 90 个骨架 =
  **33 个有确认语义行但缺既有模板形状 + 57 个连语义行也没有**，即「数据纪律允许的最小骨架集」。
  逐条边界见 design D6、知识库对照篇与 `docs/explanation/ability-registration.md` 第六节；
  不据 openwar3 handler 存在性反推列含义、不发明数值、不虚构清零。
- 越界发现：无；共享行、其它派生文件集合与全部冻结边界均未改。

## 5. 回写里程碑与归档

- [x] 5.1 归档前在 `openspec/changes/2026-12-27-ability-completion-milestone/tasks.md` 的派生清单把
  `P1 ability-skeleton-clearance` 条目标记为完成并填本地提交 hash（明确**未推送**），
  里程碑保持活动状态直到派生清单全部完成。
- [x] 5.2 复核 16 项门禁 / 8 评审维度 / CI 步骤 / AOT 元数据 / 依赖版本线 / 热更语法子集与
  2000 与 200 有效行红线未改，无新增 `tools/checks/check_*.py`，共享行未越界；
  复核完成后独立归档本 change 并同步主规格。

### 5.2 归档复核（2026-12-27）

- 以立项前基线 `76c8e714` 复核 `git diff --stat 76c8e714..HEAD`：共享行
  （`CODEBUDDY.md`、根 `build.gradle`、`settings.gradle`、`.github/workflows/ci.yml`、`tools/check_all.py`）
  与 `tools/checks/`、`desktop/build.gradle`、`server/build.gradle`、`gradle/`、`.codebuddy/`、
  `openspec/config.yaml` 均无 diff；生产 Java 变更 0，`tools/checks/check_*.py` 仍为 16 个。
- `python tools/check_all.py` 16 checks / 0 issues（含 `check_native_image_config.py` 的
  15 frozen checks / 8 gate dimensions 与 `check_subagent_workflow.py` 的 8 review dimensions 自测）、
  `openspec validate 2026-12-27-ability-skeleton-clearance --strict` valid、
  `openspec validate --specs` 93 passed / 0 failed；`openspec list` 本 change 为 11/11 tasks。
- 归档前修订自身 delta 使主规格反映最终行为：把「收敛到数据纪律允许的最小骨架集」与
  「有语义行但缺模板形状也保持骨架」写入 requirement，并补齐实际使用的 `getAbilityDataAsID` /
  `getAbilityArea` 回调；Purpose 与 5 条 requirement / 5 条 scenario 结构不变。
- 变更摘要：3 个 `abilityBehaviors` 配置、3 个解析契约单测、5 个 change 四件套与里程碑清单、
  `docs/explanation/ability-registration.md` 与 `docs/porting/comparison/01-技能完成度与openwar3对照.md`；
  注册链路文档第六节与对照篇第八节的收敛结论已同步。
- 归档与 `openspec/specs/` delta 同步在复核后由 leader 单点执行；远端同步仍归程序员手动。

## 6. 归档后复核（本机与 VM 实测）

- 主规格 `ability-skeleton-clearance` 由本 change 的 delta 同步新建，5 条契约与 5 个 scenario 逐字一致，
  Purpose 逐字复制、无 delta 段头、LF 行尾；`openspec validate --specs` 94 passed。
- `openspec archive 2026-12-27-ability-skeleton-clearance -y` 输出 `+ 5 added`，
  change 移入 `openspec/changes/archive/`；本机 `python tools/check_all.py` 16 checks / 0 issues
  （归档移动未暂存时首轮报 5 条 `tracked file missing from working tree`，`git add -A` 后归零，如实记录）、
  `openspec validate --all --strict` 99 passed；活动 change 由 6 降至 5。
- 本地提交 `a1b54d3f`，**未推送**。
- 按 VM 同步口径全量同步归档提交：删除 5 个孤立文件、归一化 5436 个文件，
  `find openspec/changes/2026-12-27-ability-skeleton-clearance -depth -type d -empty -delete` 后 `LEFT=none`，
  `git add --pathspec-from-file` + `git add -u` 建最小 git 基线 `4b41701`。
- VM 复核：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 99 passed、`openspec validate --specs` 94 passed、
  `verify --skip-build` 覆盖率 25.65% `OK: coverage gate passed`（changed-line 0/0 SKIP）、
  `audit-abilities --asset-codes` 为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417` /
  `STATUS done=113 alias=304 partial=0 todo=0`；`openspec list` 活动 change 为 5 个且本 change 已不在其中，
  无残留空目录。
