# Tasks

## 1. 前置固化

- [x] 1.1 新建本族 change 四件套，登记 33 个 todo 的分类（区域 26 / 引导·波次 11 / `Cast1>0` 3，含重叠）
  与「基建已存在、数据驱动优先」的策略。
- [x] 1.2 只读核对 `hostileDotAuras.json` 的 `createTimedTickingBuff` + `periodicExecute` 模板、
  `itemAbilityActives.json` / `humanHeroActives.json` 的范围迭代模板、
  `complexSummons.json` 的 `beginChanneling` / `finishChanneling` 模板，以及 1.27a
  `AbilityMetaData.csv` / `AbilityData.csv` / `WorldEditStrings.txt` 的区域与波次字段语义（design D6）。

## 2. 第一批：区域/波次子族

- [x] 2.1 按 design D6 的字段语义表新建 `abilityBehaviors` 配置，为第一批 code 接上由
  `getAbilityArea` / `getAbilityDataAsFloat` / `getAbilityDataAsInteger` / `getAbilityDuration`
  驱动的 `NORMAL_POINTTARGET` 范围迭代与周期结算。
- [x] 2.2 新增解析契约单测，断言新文件可解析、id 集合与类型正确、范围与伤害来自数据字段而非字面量。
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

- 本机提交 `f531a5a0`（`areaWaveAbilities.json` + `AreaWaveAbilitiesConfigurationTest` + design D6 落地说明 + 文档与任务），**未推送**。
  本机 `check_java_format.py --base origin/main` 检查 1 个变更 Java 文件通过（首次报
  `FMT_BRACES: 'else' must follow '}' on the same line`，按 K&R 修正后通过），
  `python tools/check_all.py` 16 checks / 0 issues，`check_openspec.py` 90 items validated，
  `openspec validate <change> --strict` 有效。
- 按口径全量同步到 Debian 13 XFCE VM：基线 `0177abd`，归一化 5358/5369 个文件、无孤立删除；
  `python3 tools/check_all.py` 16 checks / 0 issues。
- 审计：`hardcoded=113 behavior_ids=220 jass_ids=11 union=332`、
  `done=113 alias=219 todo=85`（本族开始 92 → 85）；
  `ACbf` `ACtc` `Adtn` `Advm` `AOeq` `Alsh` `ANmo` 七个 id 从 todo 消失。
- `AreaWaveAbilitiesConfigurationTest --rerun-tasks` → 1 test / 0 failures；真红把 `getAbilityArea`
  全局替换成 `getAbilityDataAsFloat` → `There were failing tests`，还原后 BUILD SUCCESSFUL
  （沿用「配置型真红需 `--rerun-tasks`」口径）。
- `test --lite` / `./gradlew build` / `verify --skip-build` 全通过；
  覆盖率 25.64% `OK: coverage gate passed`（归档复核时 25.64%），changed-line 门 0/0 SKIP；
  `openspec validate --all --strict` 90 passed / 0 failed。
- native 冒烟：本批未改 `core/src` 生产 Java，沿用第十一批重编译的 native binary（未再次 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m"`
  `--wait 120 --steps 8 --out /tmp/native-smoke-area-p1` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`，
  两条脚本输入 WARN（`Selecting a unit`、`CBehaviorMove - init path` 未观察到）；
  日志 `/tmp/native-smoke-area-p1/play.log`、截图 `/tmp/native-smoke-area-p1/play.png`。
  沿用既有 native cwd 边界：新增 JSON 配置在 native 冒烟中不加载，冒烟只验证启动与地图加载。

## 5. 第二批：引导子族

- [x] 5.1 按 `Pos1` / `Rej1` / `Rej2` / `mfl1` / `Nrc1` / `Nrc2` / `Nsi1`～`Nsi4` /
  `Ams1`～`Ams4` / `Uhf1` / `Uhf2` 语义新建 `core/assets/abilityBehaviors/channelAbilities.json`，
  为 9 个 code 接 `beginChanneling` / `finishChanneling` 与时长驱动配置（design D7）。
- [x] 5.2 新增 `ChannelAbilitiesConfigurationTest`，断言新文件可解析、id 集合与类型正确、
  时长来自 `getAbilityDuration` / `getAbilityCastTime`、范围与伤害来自数据字段而非字面量。
- [x] 5.3 跑 `warsmash.py audit-abilities --asset-codes` 记录 todo 85 → 76，并同步
  `docs/explanation/ability-registration.md` 的族进度。
- [x] 5.4 本机跑 `check_java_format.py --base origin/main`、`check_all.py`，做本地提交并报告 hash（明确**未推送**）。
- [x] 5.5 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 定向单测 / 真红真绿 /
  `test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [x] 5.6 执行 native 冒烟：纯配置变化沿用现有 native binary，用
  `play --mode native --loadfile` + 临时 ini 断言地图加载标记，记录日志与截图实测结果。

## 6. 第二批验收记录（VM 实测）

- 本机提交 `dc2b407f`（`channelAbilities.json` + `ChannelAbilitiesConfigurationTest` + design D7 + 文档与任务），**未推送**。
  本机 `check_java_format.py --base origin/main` 检查 1 个变更 Java 文件通过（首轮
  `FMT_INDENT: space indentation`、续行缩进已按 TAB 修正），`python tools/check_all.py` 16 checks / 0 issues。
- 按口径全量同步到 Debian 13 XFCE VM：基线 `5afc113`，归一化 5360/5371 个文件、无孤立删除；
  `python3 tools/check_all.py` 16 checks / 0 issues。
- 审计：`hardcoded=113 behavior_ids=229 jass_ids=11 union=341`、
  `done=113 alias=228 todo=76`（第一批结束 85 → 76）；9 个引导 id 从 todo 消失。
- `ChannelAbilitiesConfigurationTest --rerun-tasks` → 1 test / 0 failures；真红把 `getAbilityCastTime`
  全局替换成 `getAbilityDuration` → `There were failing tests`，还原后 BUILD SUCCESSFUL。
- `test --lite` / `./gradlew build` / `verify --skip-build` 全通过；
  覆盖率 25.64% `OK: coverage gate passed`，changed-line 门 0/0 SKIP；
  `openspec validate --all --strict` 90 passed / 0 failed。
- native 冒烟：本批未改 `core/src` 生产 Java，沿用第十一批重编译的 native binary（未再次 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m"`
  `--wait 120 --steps 8 --out /tmp/native-smoke-channel-p2` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`，
  一条脚本输入 WARN（`CBehaviorMove - init path` 未观察到）；
  日志 `/tmp/native-smoke-channel-p2/play.log`、截图 `/tmp/native-smoke-channel-p2/play.png`。
  沿用既有 native cwd 边界：新增 JSON 配置在 native 冒烟中不加载，冒烟只验证启动与地图加载。

## 7. 第三批：剩余区域/波次收尾

- [x] 7.1 按 `Ocl1` / `Ocl2` / `Ocl3` / `Dev2` / `Dev3` 语义新建
  `core/assets/abilityBehaviors/remainingAreaAbilities.json`，为 `AOhw` / `Advc` 接数据驱动配置，
  为 15 个未确认形状的 code 做无动作 `PASSIVE` 占位注册（design D8）。
- [x] 7.2 新增 `RemainingAreaAbilitiesConfigurationTest`，断言新文件可解析、id 集合与类型正确、
  占位条目无动作、范围与数值来自数据字段而非字面量。
- [x] 7.3 跑 `warsmash.py audit-abilities --asset-codes` 记录 todo 76 → 59，并同步
  `docs/explanation/ability-registration.md` 的族进度。
- [x] 7.4 本机跑 `check_java_format.py --base origin/main`、`check_all.py`，做本地提交并报告 hash（明确**未推送**）。
- [x] 7.5 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 定向单测 / 真红真绿 /
  `test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [x] 7.6 执行 native 冒烟：纯配置变化沿用现有 native binary，用
  `play --mode native --loadfile` + 临时 ini 断言地图加载标记，记录日志与截图实测结果。

## 8. 第三批验收记录（VM 实测）

- 本机提交 `31f1e489`（`remainingAreaAbilities.json` + `RemainingAreaAbilitiesConfigurationTest` +
  design D8 + 文档与任务），**未推送**。本机 `check_java_format.py --base origin/main` 检查
  2 个变更 Java 文件通过，`python tools/check_all.py` 16 checks / 0 issues，
  `openspec validate <change> --strict` 有效。
- 按口径全量同步到 Debian 13 XFCE VM：基线 `77d4a83`，归一化 5362/5373 个文件、无孤立删除；
  `python3 tools/check_all.py` 16 checks / 0 issues。
- 审计：`hardcoded=113 behavior_ids=246 jass_ids=11 union=358`、
  `done=113 alias=245 todo=59`（第二批结束 76 → 59）；17 个 id 从 todo 消失，
  本族 33 个 code 至此全部有定义。
- `RemainingAreaAbilitiesConfigurationTest --rerun-tasks` → 1 test / 0 failures；真红把
  `getAbilityArea` 全局替换成 `getAbilityDataAsFloat` → `There were failing tests`，还原后 BUILD SUCCESSFUL。
- `test --lite` / `./gradlew build` / `verify --skip-build` 全通过；
  覆盖率 25.64% `OK: coverage gate passed`，changed-line 门 0/0 SKIP；
  `openspec validate --all --strict` 90 passed / 0 failed。
- native 冒烟：本批未改 `core/src` 生产 Java，沿用第十一批重编译的 native binary（未再次 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m"`
  `--wait 120 --steps 8 --out /tmp/native-smoke-remaining-p3` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`，
  一条脚本输入 WARN（`CBehaviorMove - init path` 未观察到）；
  日志 `/tmp/native-smoke-remaining-p3/play.log`、截图 `/tmp/native-smoke-remaining-p3/play.png`。
  沿用既有 native cwd 边界：新增 JSON 配置在 native 冒烟中不加载，冒烟只验证启动与地图加载。

### 归档后 VM 复核

- 归档后按口径全量同步到 VM（基线 `0bb741e`，删除 5 个孤立文件、归一化 5363/5374）；
  同步时主动用 `find <旧 change 目录> -depth -type d -empty -delete` 清理残留空目录树
  （上族曾因该残留被 openspec CLI 当作活动 change 报 `Change must have at least one delta`），
  复核 `LEFT=none`。VM 上 `python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 90 passed / 0 failed、
  `verify --skip-build` 覆盖率 25.64% `OK: coverage gate passed`；
  `audit-abilities` 复核 `todo=59`，工作区干净。本机归档提交后 `16 checks / 0 issues`、90 passed。

## Workflow follow-up

- 本族后续批次：引导子族 → 精度对齐批次；每批沿用同一验收链。
- 本族完成后归档 change 并同步知识库文档，然后进入 D5 下一族（建筑/单位能力）。
