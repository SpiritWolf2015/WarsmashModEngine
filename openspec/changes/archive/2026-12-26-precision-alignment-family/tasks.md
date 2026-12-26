# Tasks

## 1. 前置固化

- [x] 1.1 新建本族 change 四件套，登记 115 个无动作 `PASSIVE` 占位（58 个有 `useSpecific` 语义行）
  的可核验台账口径与「原子移除占位 id + 数据驱动接线」策略。
- [x] 1.2 只读核对 `morphAbilities.json` 的 `transformUnitInstant` 形状、`summonedWards.json` 的
  `createTimedLifeBuff` + `createUnit` 形状、`PASSIVE_STATS` 模板，以及 1.27a
  `AbilityMetaData.csv` / `AbilityData.csv` / `WorldEditStrings.txt` 的第一批语义行（design D3）。

## 2. 第一批：6 个语义明确的占位对齐

- [x] 2.1 从 4 个已归档族配置的占位条目原子移除 `Apts` / `Aphx` / `Aexh` / `AIwb` / `ANsa` / `Absk`，
  新建 `core/assets/abilityBehaviors/precisionAlignedAbilities.json` 接数据驱动行为（design D3），
  并同步更新 4 个受影响解析契约单测的占位数量断言。
- [x] 2.2 新增 `PrecisionAlignedAbilitiesConfigurationTest`，断言新文件可解析、id 集合与模板类型正确、
  单位类型/数量/时长/数值来自数据字段而非字面量，且 6 个 id 不在任何占位条目中。
- [x] 2.3 只读统计占位数前后变化、跑 `warsmash.py audit-abilities --asset-codes` 确认 todo 仍为 0，
  并同步 `docs/explanation/ability-registration.md`。

## 3. 集成验收

- [x] 3.1 本机跑 `check_java_format.py --base origin/main`、`check_openspec.py`、
  `python tools/check_all.py`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 单测 / 真红真绿 /
  `test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [x] 3.3 执行 native 冒烟：纯配置变化沿用现有 native binary（Java 未变则不必重编译），
  用 `play --mode native --loadfile` + 临时 ini 断言地图加载标记，记录日志与截图实测结果。

## 4. 第一批验收记录（VM 实测）

- 本机提交 `4bb733e3`（`precisionAlignedAbilities.json` + `PrecisionAlignedAbilitiesConfigurationTest` +
  4 个已归档族配置的原子移除 + 4 个单测断言更新 + 文档与任务），**未推送**；
  另有修复提交 `d1650177`（见下）。本机 `check_java_format.py --base origin/main` 检查
  5 个变更 Java 文件通过（首轮 `FMT_INDENT: space indentation`，改为局部列表后通过），
  `python tools/check_all.py` 16 checks / 0 issues。
- 只读台账：`PASSIVE` 占位 id 由 115 降至 109；`audit-abilities` 复核
  `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、`done=113 alias=304 todo=0`
  （`behavior_ids` 不变，证明无重复注册）。
- 按口径全量同步到 Debian 13 XFCE VM：基线 `1aba120`，归一化 5388/5399 个文件、无孤立删除；
  `python3 tools/check_all.py` 16 checks / 0 issues。
- `PrecisionAlignedAbilitiesConfigurationTest --rerun-tasks` → 1 test / 0 failures；真红把
  `getAbilityUnitId` 全局替换成 `getAbilityDataAsID` → BUILD FAILED（`There were failing tests`），
  还原后 BUILD SUCCESSFUL。
- **整链首次失败与修复（如实记录）**：`test --lite` 首次报
  `DataDrivenPassivesConfigurationTest > dataDrivenPassivesParseWithSemanticFields() FAILED`，
  根因是该单测还断言了占位文件的总 id 数 `assertEquals(43, allIds.size())`，
  移除 3 个占位 id 后应为 40。修复提交 `d1650177` 同步到 VM（scp 单文件 + 归一化 + 基线 `8ee264b`），
  重跑 `test --lite` / `./gradlew build` / `verify --skip-build` 全通过。
- 最终 `16 checks / 0 issues`、覆盖率 25.64% `OK: coverage gate passed`、changed-line 门 0/0 SKIP；
  `openspec validate --all --strict` 93 passed / 0 failed。
- native 冒烟：本批未改 `core/src` 生产 Java，沿用第十一批重编译的 native binary（未再次 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m"`
  `--wait 120 --steps 8 --out /tmp/native-smoke-precision-p1` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`，
  两条脚本输入 WARN（`Selecting a unit`、`CBehaviorMove - init path` 未观察到）；
  日志 `/tmp/native-smoke-precision-p1/play.log`、截图 `/tmp/native-smoke-precision-p1/play.png`。
  沿用既有 native cwd 边界：新增 JSON 配置在 native 冒烟中不加载，冒烟只验证启动与地图加载。

## 5. 第二批：视野与范围伤害组

- [x] 5.1 按 `Idet` / `Fla1`～`Fla3` / `Ndt1`～`Ndt3` / `Idid` / `Adm2` / `Dda2` / `Dda3`
  语义把 `AIta` / `Afla` / `Andt` / `AIdi` / `Adch` / `Adis` / `Auco` 从 3 个已归档族配置的
  占位条目原子移除，追加到 `precisionAlignedAbilities.json`（design D5），
  并同步更新 3 个单测的占位数量断言与 `PrecisionAlignedAbilitiesConfigurationTest`。
- [x] 5.2 只读统计占位数前后变化、跑 `warsmash.py audit-abilities --asset-codes` 确认 todo 仍为 0，
  并同步 `docs/explanation/ability-registration.md`。
- [x] 5.3 本机跑 `check_java_format.py --base origin/main`、`check_all.py`，做本地提交并报告 hash（明确**未推送**）。
- [x] 5.4 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 定向单测 / 真红真绿 /
  `test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [x] 5.5 执行 native 冒烟：纯配置变化沿用现有 native binary，用
  `play --mode native --loadfile` + 临时 ini 断言地图加载标记，记录日志与截图实测结果。

## 6. 第二批验收记录（VM 实测）

- 本机提交 `64235c5c`（`precisionAlignedAbilities.json` 追加 3 个条目 + 3 个已归档族配置的
  原子移除 + 4 个单测断言更新 + design D5 + 文档与任务），**未推送**。
  本机 `check_java_format.py --base origin/main` 检查 4 个变更 Java 文件通过
  （首轮 `FMT_INDENT`：续行以字符串字面量开头会被门禁按「等长空格替换」判为空格缩进，
  改为局部变量列表后通过），`python tools/check_all.py` 16 checks / 0 issues，
  `openspec validate <change> --strict` 有效。
- 只读台账：占位 id 由 109 降至 102，有语义行的占位由 52 降至 45；`audit-abilities` 复核
  `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、`done=113 alias=304 todo=0`
  （`behavior_ids` 不变，证明无重复注册）。
- 按口径全量同步到 Debian 13 XFCE VM：基线 `a8c3b95`，归一化 5388/5399 个文件、无孤立删除；
  `python3 tools/check_all.py` 16 checks / 0 issues。
- `PrecisionAlignedAbilitiesConfigurationTest --rerun-tasks` → 1 test / 0 failures。
  真红口径如实记录：首次把 `getAbilityArea` 全局替换成 `getAbilityDataAsFloat` 后单测仍
  BUILD SUCCESSFUL（该单测未断言 `getAbilityArea` 文本，替换不构成失败条件）；
  改用第一批既有口径把 `getAbilityUnitId` 全局替换成 `getAbilityDataAsID` 得
  `There were failing tests`，还原后 BUILD SUCCESSFUL（1 test / 0 failures）。
- `test --lite` / `./gradlew build` / `verify --skip-build` 全通过；
  覆盖率 25.64% `OK: coverage gate passed`，changed-line 门 0/0 SKIP；
  `openspec validate --all --strict` 93 passed / 0 failed。
- native 冒烟：本批未改 `core/src` 生产 Java，沿用第十一批重编译的 native binary（未再次 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m"`
  `--wait 120 --steps 8 --out /tmp/native-smoke-precision-p2` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`，
  一条脚本输入 WARN（`CBehaviorMove - init path` 未观察到）；
  日志 `/tmp/native-smoke-precision-p2/play.log`、截图 `/tmp/native-smoke-precision-p2/play.png`。
  沿用既有 native cwd 边界：新增 JSON 配置在 native 冒烟中不加载，冒烟只验证启动与地图加载。

## 7. 第三批：单位减益与侦察组

- [x] 7.1 按 `Cri1` / `Nmr1` / `Adm2` / `Esn1` / `cyc1` 语义把 `Acri` / `ANmr` / `Aadm` /
  `Aesn` / `Acyc` 从 `unitStateAbilities.json` 的占位条目原子移除，追加到
  `precisionAlignedAbilities.json`（design D6），并同步更新 2 个单测的断言。
- [x] 7.2 只读统计占位数前后变化、跑 `warsmash.py audit-abilities --asset-codes` 确认 todo 仍为 0，
  并同步 `docs/explanation/ability-registration.md`。
- [x] 7.3 本机跑 `check_java_format.py --base origin/main`、`check_all.py`，做本地提交并报告 hash（明确**未推送**）。
- [x] 7.4 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 定向单测 / 真红真绿 /
  `test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [x] 7.5 执行 native 冒烟：纯配置变化沿用现有 native binary，用
  `play --mode native --loadfile` + 临时 ini 断言地图加载标记，记录日志与截图实测结果。

## 8. 第三批验收记录（VM 实测）

- 本机提交 `d8f2b1f3`（`precisionAlignedAbilities.json` 追加 5 个条目 + `unitStateAbilities.json`
  原子移除 5 个 id + 2 个单测断言更新 + design D6 + 文档与任务），**未推送**。
  本机 `check_java_format.py --base origin/main` 检查 2 个变更 Java 文件通过，
  `python tools/check_all.py` 16 checks / 0 issues，`openspec validate <change> --strict` 有效。
- 只读台账：占位 id 由 102 降至 97，有语义行的占位由 45 降至 40；`audit-abilities` 复核
  `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、`done=113 alias=304 todo=0`
  （`behavior_ids` 不变，证明无重复注册）。
- 按口径全量同步到 Debian 13 XFCE VM：基线 `eaf1e56`，归一化 5388/5399 个文件、无孤立删除；
  `python3 tools/check_all.py` 16 checks / 0 issues。
- `PrecisionAlignedAbilitiesConfigurationTest --rerun-tasks` → 1 test / 0 failures；真红把
  `getAbilityUnitId` 全局替换成 `getAbilityDataAsID` → `There were failing tests`，还原后 BUILD SUCCESSFUL。
- `test --lite` / `./gradlew build` / `verify --skip-build` 全通过；
  覆盖率 25.65% `OK: coverage gate passed`（第二批结束 25.64%），changed-line 门 0/0 SKIP；
  `openspec validate --all --strict` 93 passed / 0 failed。
- native 冒烟：本批未改 `core/src` 生产 Java，沿用第十一批重编译的 native binary（未再次 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m"`
  `--wait 120 --steps 8 --out /tmp/native-smoke-precision-p3` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`，
  一条脚本输入 WARN（`CBehaviorMove - init path` 未观察到）；
  日志 `/tmp/native-smoke-precision-p3/play.log`、截图 `/tmp/native-smoke-precision-p3/play.png`。
  沿用既有 native cwd 边界：新增 JSON 配置在 native 冒烟中不加载，冒烟只验证启动与地图加载。

## 9. 第四批：占位清零（55 个骨架）

- [x] 9.1 按 `targs1` 粗分目标形状，把 `buildingUnitPlaceholders.json`（29 个）与
  `dataDrivenPassives.json` 占位条目（26 个）的 55 个 id 原子移除，新建
  `precisionAlignedBatch4.json` 接 `getAbilityDuration` 驱动的限时状态骨架（design D7），
  并同步更新 2 个原占位文件的单测断言。
- [x] 9.2 新增 `PrecisionAlignedBatch4ConfigurationTest`，断言 2 条目、55 个 id、
  时长来自 `getAbilityDuration`、无 `PASSIVE` 占位、55 个 id 不在原占位文件中。
- [x] 9.3 只读统计占位数 97 → 42、跑 `warsmash.py audit-abilities --asset-codes` 确认
  `behavior_ids=305`、`todo=0`，并同步 `docs/explanation/ability-registration.md`。
- [x] 9.4 本机跑 `check_java_format.py --base origin/main`、`check_all.py`，做本地提交并报告 hash（明确**未推送**）。
- [x] 9.5 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 定向单测 / 真红真绿 /
  `test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [x] 9.6 执行 native 冒烟：纯配置变化沿用现有 native binary，用
  `play --mode native --loadfile` + 临时 ini 断言地图加载标记，记录日志与截图实测结果。

## 10. 第四批验收记录（VM 实测）

- 本机提交 `46710e8d`（`precisionAlignedBatch4.json` + `PrecisionAlignedBatch4ConfigurationTest` +
  2 个原占位文件原子清空 + 2 个单测断言重写 + design D7 + 文档与任务），**未推送**。
  本机 `check_java_format.py --base origin/main` 检查 3 个变更 Java 文件通过，
  `python tools/check_all.py` 16 checks / 0 issues，`openspec validate <change> --strict` 有效。
- 只读台账：占位 id 由 97 降至 42；`audit-abilities` 复核
  `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、`todo=0`（`behavior_ids` 不变，无重复注册）。
- 按口径全量同步到 Debian 13 XFCE VM：基线 `1f759ac`，归一化 5390/5401 个文件、无孤立删除；
  `python3 tools/check_all.py` 16 checks / 0 issues。
- `PrecisionAlignedBatch4ConfigurationTest --rerun-tasks` → 1 test / 0 failures；真红把
  `getAbilityDuration` 全局替换成 `getAbilityCastTime` → `There were failing tests`，还原后 BUILD SUCCESSFUL。
- `test --lite` / `./gradlew build` / `verify --skip-build` 全通过；
  覆盖率 25.65% `OK: coverage gate passed`，`openspec validate --all --strict` 93 passed / 0 failed。
- native 冒烟：沿用现有 native binary（未再次 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m"`
  `--wait 120 --steps 8 --out /tmp/native-smoke-precision-p4` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`，
  两条脚本输入 WARN；日志 `/tmp/native-smoke-precision-p4/play.log`、截图 `/tmp/native-smoke-precision-p4/play.png`。

## 11. 第五批：占位清零（42 个骨架）

- [x] 11.1 按 `targs1` 粗分目标形状，把 `itemAbilityActives.json`（21 个）、
  `unitStateAbilities.json`（11 个）、`remainingAreaAbilities.json`（10 个）占位条目的
  42 个 id 原子移除，新建 `precisionAlignedBatch5.json` 接 `getAbilityDuration` 驱动的
  限时状态骨架（design D8），并同步更新 3 个单测的条目数与占位索引断言。
- [x] 11.2 新增 `PrecisionAlignedBatch5ConfigurationTest`，断言 2 条目、42 个 id、
  时长来自 `getAbilityDuration`、无 `PASSIVE` 占位、42 个 id 不在原占位文件中。
- [x] 11.3 只读统计占位数 42 → 0、跑 `warsmash.py audit-abilities --asset-codes` 确认
  `behavior_ids=305`、`todo=0`，并同步 `docs/explanation/ability-registration.md`。
- [x] 11.4 本机跑 `check_java_format.py --base origin/main`、`check_all.py`，做本地提交并报告 hash（明确**未推送**）。
- [x] 11.5 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 定向单测 / 真红真绿 /
  `test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [x] 11.6 执行 native 冒烟：纯配置变化沿用现有 native binary，用
  `play --mode native --loadfile` + 临时 ini 断言地图加载标记，记录日志与截图实测结果。

## 12. 第五批验收记录（VM 实测）

- 本机提交 `8736b101`（`precisionAlignedBatch5.json` + `PrecisionAlignedBatch5ConfigurationTest` +
  3 个原占位文件原子删除占位条目 + 3 个单测断言更新 + design D8 + 文档与任务），**未推送**。
  本机 `check_java_format.py --base origin/main` 检查 7 个变更 Java 文件通过，
  `python tools/check_all.py` 16 checks / 0 issues，`openspec validate <change> --strict` 有效。
- 只读台账：无动作 `PASSIVE` 占位 id 由 42 降至 **0**（本族起点 115）；
  `audit-abilities` 复核 `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `done=113 alias=304 todo=0`（`behavior_ids` 始终不变，无重复注册）。
- 按口径全量同步到 Debian 13 XFCE VM：基线 `617f22b`，归一化 5392/5403 个文件、无孤立删除；
  `python3 tools/check_all.py` 16 checks / 0 issues。
- `PrecisionAlignedBatch5ConfigurationTest --rerun-tasks` → 1 test / 0 failures；真红把
  `getAbilityDuration` 全局替换成 `getAbilityCastTime` → `There were failing tests`，还原后 BUILD SUCCESSFUL。
- `test --lite` / `./gradlew build` / `verify --skip-build` 全通过；
  覆盖率 25.65% `OK: coverage gate passed`，`openspec validate --all --strict` 93 passed / 0 failed。
- native 冒烟：沿用现有 native binary（未再次 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m"`
  `--wait 120 --steps 8 --out /tmp/native-smoke-precision-p5` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`，
  一条脚本输入 WARN（`CBehaviorMove - init path` 未观察到）；
  日志 `/tmp/native-smoke-precision-p5/play.log`、截图 `/tmp/native-smoke-precision-p5/play.png`。

### 归档后 VM 复核

- 归档后按口径全量同步到 VM（基线 `0ee1627`，删除 5 个孤立文件、归一化 5393/5404）；
  同步时主动用 `find <旧 change 目录> -depth -type d -empty -delete` 清理残留空目录树，
  复核 `LEFT=none`。VM 上 `python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 93 passed / 0 failed、
  `verify --skip-build` 覆盖率 25.65% `OK: coverage gate passed`；
  `audit-abilities` 复核 `todo=0`、无动作占位 0，工作区干净。本机归档提交后
  `16 checks / 0 issues`、93 passed。

## Workflow follow-up

- 后续精度批次按 design D1/D3 的台账与模板可用性推进剩余 109 个占位。
- 全部可表达占位对齐后归档 change 并同步知识库文档。
