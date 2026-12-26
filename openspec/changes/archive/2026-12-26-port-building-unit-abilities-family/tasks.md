# Tasks

## 1. 前置固化

- [x] 1.1 新建本族 change 四件套，登记 56 个 todo 的分类（建筑/单位通用能力 29 /
  单位状态法术 27）与「基建已存在、数据驱动优先」的策略。
- [x] 1.2 只读核对 `dataDrivenPassives.json` / `itemAbilityActives.json` 的 `PASSIVE` 占位口径、
  `PASSIVE_STATS` 模板与 `createTimedBuff` / `createTimedTickingBuff` / 范围迭代模板，以及 1.27a
  `AbilityMetaData.csv` / `AbilityData.csv` / `WorldEditStrings.txt` 的语义行清单（design D1～D5）。

## 2. 第一批：建筑/单位通用能力

- [x] 2.1 按 design D5 的 29 个 id 清单新建 `abilityBehaviors` 配置，做无动作 `PASSIVE` 占位注册。
- [x] 2.2 新增解析契约单测，断言新文件可解析、id 集合与类型正确、占位条目无任何 action 列表。
- [x] 2.3 跑 `warsmash.py audit-abilities --asset-codes` 记录 todo 前后变化，并同步
  `docs/explanation/ability-registration.md` 的族进度。

## 3. 集成验收

- [x] 3.1 本机跑 `check_java_format.py --base origin/main`、`check_openspec.py`、
  `python tools/check_all.py`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 单测 / 真红真绿 /
  `test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [x] 3.3 执行 native 冒烟：纯配置变化沿用现有 native binary（Java 未变则不必重编译），
  用 `play --mode native --loadfile` + 临时 ini 断言地图加载标记，记录日志与截图实测结果。

## 4. 第一批验收记录（VM 实测）

- 本机提交 `01672872`（`buildingUnitPlaceholders.json` + `BuildingUnitPlaceholdersConfigurationTest` +
  文档与任务），**未推送**。本机 `check_java_format.py --base origin/main` 检查 1 个变更 Java 文件通过，
  `python tools/check_all.py` 16 checks / 0 issues。
- 按口径全量同步到 Debian 13 XFCE VM：基线 `2e80532`，归一化 5370/5381 个文件、无孤立删除；
  `python3 tools/check_all.py` 16 checks / 0 issues。
- 审计：`hardcoded=113 behavior_ids=275 jass_ids=11 union=387`、
  `done=113 alias=274 todo=30`（本族开始 59 → 30）；29 个建筑/单位通用能力 id 从 todo 消失。
- `BuildingUnitPlaceholdersConfigurationTest --rerun-tasks` → 1 test / 0 failures；真红把
  `"type": "PASSIVE"` 替换成 `"type": "NORMAL_NOTARGET"` → `There were failing tests`，还原后 BUILD SUCCESSFUL。
- `test --lite` / `./gradlew build` / `verify --skip-build` 全通过；
  覆盖率 25.64% `OK: coverage gate passed`，changed-line 门 0/0 SKIP；
  `openspec validate --all --strict` 91 passed / 0 failed。
- native 冒烟：本批未改 `core/src` 生产 Java，沿用第十一批重编译的 native binary（未再次 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m"`
  `--wait 120 --steps 8 --out /tmp/native-smoke-building-p1` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`，
  两条脚本输入 WARN（`Selecting a unit`、`CBehaviorMove - init path` 未观察到）；
  日志 `/tmp/native-smoke-building-p1/play.log`、截图 `/tmp/native-smoke-building-p1/play.png`。
  沿用既有 native cwd 边界：新增 JSON 配置在 native 冒烟中不加载，冒烟只验证启动与地图加载。

## 5. 第二批：单位状态法术

- [x] 5.1 按 `Hea1` / `Ctb1` / `Blo1` / `Blo2` / `ast1` / `ast2` / `Chd1`～`Chd3` /
  `Prg1` / `Prg3` / `Ens1`～`Ens3` 语义新建 `core/assets/abilityBehaviors/unitStateAbilities.json`，
  为 9 个 code 接数据驱动配置，为 18 个缺形状的 code 做无动作 `PASSIVE` 占位注册（design D6）。
- [x] 5.2 新增 `UnitStateAbilitiesConfigurationTest`，断言新文件可解析、id 集合与模板类型正确、
  占位条目无动作、数值与时长来自数据字段而非字面量。
- [x] 5.3 跑 `warsmash.py audit-abilities --asset-codes` 记录 todo 30 → 3，并同步
  `docs/explanation/ability-registration.md` 的族进度。
- [x] 5.4 本机跑 `check_java_format.py --base origin/main`、`check_all.py`，做本地提交并报告 hash（明确**未推送**）。
- [x] 5.5 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 定向单测 / 真红真绿 /
  `test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [x] 5.6 执行 native 冒烟：纯配置变化沿用现有 native binary，用
  `play --mode native --loadfile` + 临时 ini 断言地图加载标记，记录日志与截图实测结果。

## 6. 第二批验收记录（VM 实测）

- 本机提交 `2078f648`（`unitStateAbilities.json` + `UnitStateAbilitiesConfigurationTest` + design D6 +
  文档与任务），**未推送**。本机 `check_java_format.py --base origin/main` 检查 2 个变更 Java 文件通过，
  `python tools/check_all.py` 16 checks / 0 issues，`openspec validate <change> --strict` 有效。
- 按口径全量同步到 Debian 13 XFCE VM：基线 `abcf3c9`，归一化 5372/5383 个文件、无孤立删除；
  `python3 tools/check_all.py` 16 checks / 0 issues。
- 审计：`hardcoded=113 behavior_ids=302 jass_ids=11 union=414`、
  `done=113 alias=301 todo=3`（第一批结束 30 → 3）；27 个 id 从 todo 消失，
  本族 56 个 code 全部有定义，剩余 3 个为「英雄技能补完」族的 `AUfa`/`AUfu`/`ANso`。
- `UnitStateAbilitiesConfigurationTest --rerun-tasks` → 1 test / 0 failures；真红把
  `getAbilityDataAsFloat` 全局替换成 `getAbilityDuration` → `There were failing tests`，还原后 BUILD SUCCESSFUL。
- `test --lite` / `./gradlew build` / `verify --skip-build` 全通过；
  覆盖率 25.64% `OK: coverage gate passed`，changed-line 门 0/0 SKIP；
  `openspec validate --all --strict` 91 passed / 0 failed。
- native 冒烟：本批未改 `core/src` 生产 Java，沿用第十一批重编译的 native binary（未再次 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m"`
  `--wait 120 --steps 8 --out /tmp/native-smoke-building-p2` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`，
  一条脚本输入 WARN（`CBehaviorMove - init path` 未观察到）；
  日志 `/tmp/native-smoke-building-p2/play.log`、截图 `/tmp/native-smoke-building-p2/play.png`。
  沿用既有 native cwd 边界：新增 JSON 配置在 native 冒烟中不加载，冒烟只验证启动与地图加载。

### 归档后 VM 复核

- 归档后按口径全量同步到 VM（基线 `e98728d`，删除 5 个孤立文件、归一化 5373/5384）；
  同步时主动用 `find <旧 change 目录> -depth -type d -empty -delete` 清理残留空目录树
  （前两族曾因该残留被 openspec CLI 当作活动 change 报 `Change must have at least one delta`），
  复核 `LEFT=none`。VM 上 `python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 91 passed / 0 failed、
  `verify --skip-build` 覆盖率 25.64% `OK: coverage gate passed`；
  `audit-abilities` 复核 `todo=3`，工作区干净。本机归档提交后 `16 checks / 0 issues`、91 passed。

## Workflow follow-up

- 本族后续批次：单位状态法术子族；每批沿用同一验收链。
- 本族完成后归档 change 并同步知识库文档，然后进入 D5 下一族（英雄技能补完）。
