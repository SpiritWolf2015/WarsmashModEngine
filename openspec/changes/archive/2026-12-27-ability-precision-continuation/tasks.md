# Tasks

## 1. 前置固化

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链。
- [x] 1.2 只读复算三分台账（`112 / 212 / 90 = 414`）、
  `warsmash.py audit-abilities --asset-codes` 输出、表现绑定 id 数与
  「语义行字段 vs 配置已用 `dataField`」缺口清单，确认三个目标文件的
  id 集合与解析契约单测断言形状，并把复核结果写进验收记录。
- [x] 1.3 逐 code 核对 1.27a `Units\AbilityMetaData.csv` 的 `useSpecific` 语义行与
  `AbilityData.csv` / `UI\WorldEditStrings.txt` 取值，形成首批语义表；
  无语义行或模板形状不足者登记为剩余边界。

## 2. 精度批次

- [x] 2.1 按 D3 在同一配置文件内以确认语义驱动的行为替换既有近似条目，
  分批实施并更新对应解析契约单测断言；每批只改 D2 独占文件集合，不重复注册 id。
- [x] 2.2 每批只读统计三分计数前后变化与表现绑定 id 数变化，
  跑 `python tools/warsmash.py audit-abilities --asset-codes <清单>` 确认
  `behavior_ids` 与 `todo` 口径不变，并把本批 code 的语义来源行、
  接线形状与剩余边界写进验收记录。
- [x] 2.3 行为变化时同步 `docs/explanation/ability-registration.md`，
  并把对照结论就地刷新到
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`
  （编号只增不重排），保持四向 See also 与链接有效。

## 3. 集成验收

- [x] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2026-12-27-ability-precision-continuation --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM（`git archive HEAD` + 按
  `git ls-files` 归一化 CRLF→LF + 最小 git 基线），跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行 native 冒烟：纯配置变化沿用现有 native binary，用
  `play --mode native --window --ini <临时 ini> --loadfile` 断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批：Atdg / AIlp / Aprg（2026-12-27）

- 本地提交 `205bc6d5`（四件套，只规划不改代码）与 `142385a7`（首批实现），
  提交时**均未推送**。
- 前置只读核算（1.1–1.3）：三分台账 `112 / 212 / 90 = 414`、
  `audit-abilities --asset-codes` 为 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `ASSET rows_with_alias=410 distinct_codes=414`、
  `STATUS done=113 alias=304 partial=0 todo=0`；带表现类动作的配置 id 51 / 302；
  「语义行字段 vs 配置已用 `dataField`」缺口清单为 124 个 code / 313 行，
  三个目标文件的 id 集合与三个解析契约单测断言形状已复核。
- 语义来源行（1.27a `Units\AbilityMetaData.csv` 的 `useSpecific`）：
  `Atdg` 的 `Tdg1`（每秒伤害，DataA）、`Tdg2`~`Tdg5`（中等/小伤害范围与衰减伤害值）；
  `AIlp` / `Aprg` 共享 `Prg1`~`Prg6`，其中 `Prg6`（魔法损失，DataF）为本批接线点。
- 接线形状（D3）：
  - `Atdg` 在 `hostileDotAuras.json` 由无动作的 `AURA` 模板升级为同文件
    `ANpi` / `Apig` 既有的 `addToAuraActions` → `createTimedTickingBuff` +
    `periodicExecute(delaySeconds=rawFloat 1)` + `damageTarget(getAbilityDataAsFloat A)` +
    `addBuff` 形状，`duration` 用 `getAbilityDuration`，`unique` 键为 `thornsAuraDot`。
  - `AIlp` 在 `dataDrivenPassives.json` 的 `createAttackPostDamageListener.actions`
    由单个 `damageTarget(C)` 补为 `damageTarget(C)` +
    `subtractMp(getAttackedUnit, getAbilityDataAsFloat F)`。
  - `Aprg` 在 `unitStateAbilities.json` 的 `periodicActions` 由单个 `damageTarget(C)`
    补为 `damageTarget(C)` + `subtractMp(getBuffedUnit, getAbilityDataAsFloat F)`。
  `subtractMp` 沿用 P3 / P4 既有形状，数值一律经数据回调读取，不写成字面量。
- 单测：`HostileDotAuraConfigurationTest` 把 `Atdg` 的
  `assertNull(getAddToAuraActions())` 改为 `assertEquals(2, getAddToAuraActions().size())`
  并移除不再使用的 `assertNull` import；`DataDrivenPassivesConfigurationTest` 与
  `UnitStateAbilitiesConfigurationTest` 各补一条 `subtractMp` 存在性断言。
- 台账与进度尺：本批为字段精度升级、不改 code 归属，
  `112 / 212 / 90 = 414`、`behavior_ids=305`、`todo=0`、表现绑定 51 / 302 均不变；
  缺口清单由 124 个 code / 313 行收敛到 124 个 code / 310 行
  （`Atdg` 剩余 4 行、`AIlp` 剩余 4 行、`Aprg` 剩余 3 行）。
- 本机：`check_java_format.py --base origin/main` 检查 3 个变更 Java 文件通过、
  `check_all.py` 16 checks / 0 issues、
  `openspec validate <change> --strict` valid、`validate --all --strict` 100 passed。
- VM 全量同步：按 `git ls-tree -r --name-only HEAD` 与 `git ls-files` 差集删除
  7 个孤立文件、归一化 5447 个文件，最小 git 基线 `f24a50c`；
  `python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 100 passed。
- 定向单测：`HostileDotAuraConfigurationTest` / `DataDrivenPassivesConfigurationTest` /
  `UnitStateAbilitiesConfigurationTest` 三个类 `--rerun-tasks` → `3 tests / 0 failures`（53s）；
  真红把 `dataDrivenPassives.json` 的 `subtractMp` 注入为 `subtractMpX`
  → BUILD FAILED（45s），从 VM 备份还原后三个类 `--rerun-tasks` BUILD SUCCESSFUL（42s）。
- 整链：`test --lite`（24s）/ `./gradlew build`（5s）/ `verify --skip-build` 全通过，
  覆盖率 TOTAL 25.65%（line 30739/119823）`OK: coverage gate passed`，
  changed-line 门 0/0 SKIP。
- native 冒烟（如实记录三次尝试）：沿用现有 native binary（本批无生产 Java 改动）。
  第一次 `ERROR: unexpected log marker: Exception in thread`，堆栈为
  `java.security.ProviderException: nextBytes() failed` → `NativePRNG` →
  `Files.createTempFile` → `ImageIO.read` → `MeleeUI.createMinimap`（日志先有 `Loaded`）；
  第二次 `ERROR: timed out waiting for map load`，日志含
  `javax.imageio.IIOException` / `MenuUI.update`；两次均在 VM 负载 8.71–10.27 时
  发生且堆栈全在 UI 图像加载路径，与本批配置解析无关。
  第三次以 `--wait 240` 重跑
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m" --wait 240 --steps 8 --out /tmp/native-smoke-cont-batch1-retry2`
  → `OK: playtest log assertions passed`，两条脚本输入 WARN 与既有批次一致；
  日志与截图不入库，不虚构「首次即通过」。
- 剩余边界：`Tdg3` / `Tdg5` 的范围衰减伤害、`Tdg2` / `Tdg4` 伤害范围、
  `Prg1` / `Prg2` 升级频率、`Prg4` / `Prg5` 暂停持续时间与
  `ANsa` 的 `Nsa4 魔法伤害减少` 等无对应既有 action / stat buff 类型者，
  按 D3 登记为形状缺口，不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 / 热更语法子集与
  2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。

### 第二批只读复核与剩余边界（2026-12-27）

按「语义行字段 vs 配置已用 `dataField`」清单对 D2 三个文件逐 code 复核剩余缺口，
结论如下（均按 D3 登记为形状缺口或共享条目边界，不接线）：

- `hostileDotAuras.json`：`Atdg` 的 `Tdg2` / `Tdg4`（伤害范围）与
  `Tdg3` / `Tdg5`（中等 / 较小的每秒伤害值）需要按距离分发的条件形状，
  `ANpi` / `Apig` 的 `Eim3 魔法缓冲要求` 是阈值判定，
  `Aapl` 的 `Apl3 灾祸守卫持续时间` 无对应既有形状；该文件可用形状仅
  `createTimedTickingBuff` / `periodicExecute` / `damageTarget` / `subtractMp` / `addBuff`。
- `dataDrivenPassives.json`：`AIlp` 的 `Prg1` / `Prg2`（升级频率）、
  `Prg4` / `Prg5`（暂停持续时间）无既有形状；
  `Acor` / `Aliq` 共享条目的 `liq2 移动速度减少` / `liq3 攻击速度减少`
  虽可对应 `MVSPD` / `ATKSPD` 的 `createNonStackingStatBuff` 形状，
  但同一条目还含只有 `Cor1` 语义行的 `Acor`，按数据纪律不按 code 分别接线；
  `AIcb` 的 `Idic 伤害奖励率` 属 pre-damage listener 语义而条目用 post-damage，
  `Iob5 允许攻击索引` 无既有形状；`Awar` / `Abof` / `Adda` / `Afbk` / `ANde` /
  `Aroc` / `Aflk` / `Afsh` 的范围 / 数量 / 几率 / 间隔类字段同样无对应形状。
- `unitStateAbilities.json`：`Aprg` 的 `Prg2` / `Prg4` / `Prg5`、
  `Achd` 的 `Chd2`、两者共享的 `Blo3 换算系数`、
  `Aens` / `Aweb` 共享条目的 `Ens1`~`Ens3`（坠落 / 高度 / 近战范围）
  均无对应既有 action / stat buff 类型。
- 全量复算：124 个 code / 310 行缺口，其中绝大多数需新增 abilitybuilder
  action / condition / 模板形状才能表达，或落在共享 id 条目上无法按 code 分发；
  本 change 的 Non-Goals 明确不新增生产 Java 与不拆分共享条目，
  故不再虚构第二批接线，续作需另立 change 先补最小 Java 形状。

### 归档复核（5.1）

复核 16 项门禁 / 8 评审维度 / CI 步骤 / AOT 元数据 / 依赖版本线 /
热更语法子集与 2000 / 200 有效行红线均未改，无新增 `tools/checks/check_*.py`，
共享行未越界，未启用 `abilities_main`，资产 SLK / 临时 ini / native 日志不入库；
远端同步仍归程序员手动。`python tools/check_all.py` 16 checks / 0 issues、
`openspec validate --all --strict` 100 passed。

## 5. 归档

- [x] 5.1 复核 16 项门禁 / 8 评审维度 / CI 步骤 / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000 与 200 有效行红线未改，无新增 `tools/checks/check_*.py`，
  共享行未越界；复核完成后独立归档本 change 并同步主规格。

### 归档结论与 VM 复核（2026-12-27）

- `openspec archive 2026-12-27-ability-precision-continuation --yes` 同步
  `openspec/specs/ability-precision-continuation/spec.md`（4 条 ADDED Requirements），
  change 移入 `openspec/changes/archive/`，`openspec list` 报 `No active changes found`。
- 实现发现（已修）：本 change 的 spec delta 未写 `## Purpose`，
  `openspec archive` 生成的主规格 Purpose 为 `TBD - created by archiving ...` 占位符，
  `check_openspec.py` 与 `openspec validate --all --strict` 报
  `overview:5: Purpose section is still a placeholder`（16 checks 1 issues / 99 passed 1 failed）。
  按 CLI 提示直接编辑主规格 Purpose 为真实描述后恢复 16 checks 0 issues / 100 passed；
  后续 capability 的 delta 应显式写 `## Purpose`。
- VM 复核：按 `git ls-tree -r --name-only HEAD` 与 `git ls-files` 差集删除 12 个孤立
  文件并删除残留空目录，归一化 5448 个文件，最小 git 基线 `cd2db2a`；
  `python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 100 passed。
- 本地提交（提交时**均未推送**，由程序员手动同步）：
  `205bc6d5`（四件套）、`142385a7`（首批）、`c1a0d9b7`（首批记录）、
  `3195ec70`（第二批边界与归档复核）、归档提交、`7aa75026`（Purpose 修复）。
- 剩余边界：124 个 code / 310 行缺口中绝大多数需新增 abilitybuilder
  action / condition / 模板形状或拆分共享 id 条目才能表达，
  按本 change 的 Non-Goals 与 D3 不虚构接线；续作需另立 change 先补最小 Java 形状。
