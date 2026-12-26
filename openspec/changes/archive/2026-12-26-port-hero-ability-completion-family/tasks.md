# Tasks

## 1. 前置固化

- [x] 1.1 新建本族 change 四件套，登记最后 3 个 todo（`AUfa` / `AUfu` / `ANso`）与
  「基建已存在、数据驱动优先」的策略。
- [x] 1.2 只读核对 `dataDrivenPassives.json` 的 `addDefenseBonus` 用法与
  `createTimedBuff` / `createTimedTickingBuff` 模板，以及 1.27a `AbilityMetaData.csv` /
  `AbilityData.csv` / `WorldEditStrings.txt` 的 `Ufa1` / `Ufa2` / `Nso1`～`Nso5` 语义（design D1～D3）。

## 2. 第一批：英雄技能补完

- [x] 2.1 按 `Ufa1` / `Ufa2` / `Nso1`～`Nso5` 语义新建 `abilityBehaviors` 配置，
  为 `AUfa` / `AUfu` 接限时 buff + 防御奖励，为 `ANso` 接限时状态（design D2/D3）。
- [x] 2.2 新增解析契约单测，断言新文件可解析、id 集合与类型正确、时长与数值来自数据字段而非字面量。
- [x] 2.3 跑 `warsmash.py audit-abilities --asset-codes` 记录 todo 3 → 0，并同步
  `docs/explanation/ability-registration.md` 的族进度。

## 3. 集成验收

- [x] 3.1 本机跑 `check_java_format.py --base origin/main`、`check_openspec.py`、
  `python tools/check_all.py`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 单测 / 真红真绿 /
  `test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [x] 3.3 执行 native 冒烟：纯配置变化沿用现有 native binary（Java 未变则不必重编译），
  用 `play --mode native --loadfile` + 临时 ini 断言地图加载标记，记录日志与截图实测结果。

## 4. 第一批验收记录（VM 实测）

- 本机提交 `13b59919`（`heroAbilityCompletion.json` + `HeroAbilityCompletionConfigurationTest` +
  文档与任务），**未推送**。本机 `check_java_format.py --base origin/main` 检查 1 个变更 Java 文件通过
  （首轮 `FMT_INDENT: space indentation`、次轮 `FMT_LINE_LENGTH: line exceeds 120`，改为局部布尔变量后通过），
  `python tools/check_all.py` 16 checks / 0 issues。
- 按口径全量同步到 Debian 13 XFCE VM：基线 `052c0b7`，归一化 5380/5391 个文件、无孤立删除；
  `python3 tools/check_all.py` 16 checks / 0 issues。
- 审计：`hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `done=113 alias=304 todo=0`（本族开始 3 → 0）；`AUfa` / `AUfu` / `ANso` 三个 id 从 todo 消失，
  以 1.27a 资产清单为输入的 420 个 code 全部有定义。
- `HeroAbilityCompletionConfigurationTest --rerun-tasks` → 1 test / 0 failures；真红把
  `getAbilityDataAsFloat` 全局替换成 `getAbilityDuration` → `There were failing tests`
  （本轮 VM 负载较高，该次构建耗时 11m45s，如实记录），还原后 BUILD SUCCESSFUL。
- `test --lite` / `./gradlew build` / `verify --skip-build` 全通过；
  覆盖率 25.64% `OK: coverage gate passed`，changed-line 门 0/0 SKIP；
  `openspec validate --all --strict` 92 passed / 0 failed。
- native 冒烟：本批未改 `core/src` 生产 Java，沿用第十一批重编译的 native binary（未再次 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m"`
  `--wait 120 --steps 8 --out /tmp/native-smoke-hero-p1` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`，
  两条脚本输入 WARN（`Selecting a unit`、`CBehaviorMove - init path` 未观察到）；
  日志 `/tmp/native-smoke-hero-p1/play.log`、截图 `/tmp/native-smoke-hero-p1/play.png`。
  沿用既有 native cwd 边界：新增 JSON 配置在 native 冒烟中不加载，冒烟只验证启动与地图加载。

### 归档后 VM 复核

- 归档后按口径全量同步到 VM（基线 `c79f790`，删除 5 个孤立文件、归一化 5381/5392）；
  同步时主动用 `find <旧 change 目录> -depth -type d -empty -delete` 清理残留空目录树，
  复核 `LEFT=none`。VM 上 `python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 92 passed / 0 failed、
  `verify --skip-build` 覆盖率 25.64% `OK: coverage gate passed`；
  `audit-abilities` 复核 `todo=0`，工作区干净。本机归档提交后 `16 checks / 0 issues`、92 passed。

## Workflow follow-up

- 本族完成后归档 change 并同步知识库文档，然后进入 D5 最后一族「精度对齐收尾」。
