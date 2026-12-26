# Tasks

## 1. 前置固化

- [x] 1.1 新建本族 change 四件套，登记 55 个 todo 的分类（召唤 18 / 变形 4 / 物品 39，含重叠）与
  「基建已存在、数据驱动优先」的策略。
- [x] 1.2 只读核对 `RaiseDead.json` 的 `createUnit` / `createTimedLifeBuff` 模板、
  `Transformations.json` 的 `alternateUnitId` 模板、`itemSimple.json`，以及 1.27a
  `AbilityMetaData.csv` / `AbilityData.csv` / `WorldEditStrings.txt` 的守卫召唤字段语义。

## 2. 第一批：守卫/召唤子族

- [x] 2.1 新建 `core/assets/abilityBehaviors/summonedWards.json`，用 `NORMAL_POINTTARGET` +
  `createUnit(getAbilityUnitId, getTargetedLocation)` + `createTimedLifeBuff(getAbilityDuration)` +
  `for(getAbilityDataAsInteger)` 为 `Aeye` / `Ahwd` / `Asta` / `ANto` / `AIsh` 接上数据驱动召唤。
- [x] 2.2 新增 `SummonedWardsConfigurationTest`，断言新文件可解析、id 集合与类型正确、
  单位类型/数量/持续时间来自数据字段而非字面量。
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

- 本机提交 `bf295cb4`（change 四件套 + `summonedWards.json` + `SummonedWardsConfigurationTest` + 文档），**未推送**。
  本机 `check_java_format.py --base origin/main` 检查 1 个变更 Java 文件通过，
  `python tools/check_all.py` 16 checks / 0 issues，`openspec validate --all --strict` 89 passed。
- 按口径全量同步到 Debian 13 XFCE VM：基线 `cfa4bdd`，归一化 5344/5355 个文件、无孤立删除；
  `python3 tools/check_all.py` 16 checks / 0 issues。
- 审计：`hardcoded=113 behavior_ids=161 jass_ids=11 union=273`、`done=113 alias=160 todo=144`
  （上族结束 149 → 144）；`Aeye Ahwd Asta ANto AIsh` 五个 id 从 todo 消失。
- `SummonedWardsConfigurationTest --rerun-tasks` → 1 test / 0 failures；真红把 `getAbilityUnitId`
  全局替换成 `getAbilityDataAsID` → `There were failing tests`，还原后 BUILD SUCCESSFUL
  （沿用「配置型真红需 `--rerun-tasks`」口径）。
- `test --lite` / `./gradlew build` / `verify --skip-build` 全通过；
  覆盖率 25.61% `OK: coverage gate passed`（上族结束 25.60%）。
- native 冒烟：本批未改 `core/src` 生产 Java，沿用第十一批重编译的 native binary（未再次 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m"`
  `--wait 120 --steps 8 --out /tmp/native-smoke-summon-p1` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`，
  一条脚本输入 WARN（`CBehaviorMove - init path` 未观察到）。
  已知边界：native binary 的 cwd 是 `desktop/build/native/nativeCompile`，不含 `abilityBehaviors` 目录，
  新增 JSON 配置在 native 冒烟中不加载；配置正确性由解析契约单测与真红核对覆盖，冒烟只验证启动与地图加载。

## 5. 第二批：变形子族

- [x] 5.1 按 `Emeu` / `Eme1` / `Eme2` / `Eme3` / `Eme4` / `Ply1`～`Ply5` 语义新建
  `core/assets/abilityBehaviors/morphAbilities.json`，为 `ANcr` / `ANrg` / `Aply` 接
  `transformUnitInstant` 的数据驱动变形，为 `AOhx` 接时限 buff 占位并写明候选列表边界（design D7）。
- [x] 5.2 新增 `MorphAbilitiesConfigurationTest`，断言新文件可解析、id 集合与类型正确、
  形态单位与时长来自数据字段而非字面量。
- [x] 5.3 跑 `warsmash.py audit-abilities --asset-codes` 记录 todo 144 → 140，并同步
  `docs/explanation/ability-registration.md` 的族进度。
- [x] 5.4 本机跑 `check_java_format.py --base origin/main`、`check_openspec.py`、
  `python tools/check_all.py`，做本地提交并报告 hash（明确**未推送**）。
- [x] 5.5 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 定向单测 / 真红真绿 /
  `test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [x] 5.6 执行 native 冒烟：纯配置变化沿用现有 native binary，用
  `play --mode native --loadfile` + 临时 ini 断言地图加载标记，记录日志与截图实测结果。

## 6. 第二批验收记录（VM 实测）

- 本机提交 `867badba`（`morphAbilities.json` + `MorphAbilitiesConfigurationTest` + design D7 + 文档与任务），**未推送**。
  本机 `check_java_format.py --base origin/main` 检查 1 个变更 Java 文件通过，
  `python tools/check_all.py` 16 checks / 0 issues，`openspec validate --all --strict` 89 passed。
- 按口径全量同步到 Debian 13 XFCE VM：基线 `6f6ba87`，归一化 5346/5357 个文件、无孤立删除；
  `python3 tools/check_all.py` 16 checks / 0 issues。
- 审计：`hardcoded=113 behavior_ids=165 jass_ids=11 union=277`、
  `done=113 alias=164 todo=140`（第一批结束 144 → 140）；`ANcr` `ANrg` `AOhx` `Aply` 四个 id 从 todo 消失。
- `MorphAbilitiesConfigurationTest --rerun-tasks` → 1 test / 0 failures；真红把 `getAbilityUnitId`
  全局替换成 `getAbilityDataAsID` → `There were failing tests`，还原后 BUILD SUCCESSFUL
  （沿用「配置型真红需 `--rerun-tasks`」口径）。
- `test --lite` / `./gradlew build` / `verify --skip-build` 全通过；
  覆盖率 25.62% `OK: coverage gate passed`（第一批结束 25.61%），changed-line 门 0/0 SKIP；
  `openspec validate --all --strict` 89 passed / 0 failed。
- native 冒烟：本批未改 `core/src` 生产 Java，沿用第十一批重编译的 native binary（未再次 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m"`
  `--wait 120 --steps 8 --out /tmp/native-smoke-summon-p2` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`，
  两条脚本输入 WARN（`Selecting a unit`、`CBehaviorMove - init path` 未观察到）；
  日志 `/tmp/native-smoke-summon-p2/play.log`、截图 `/tmp/native-smoke-summon-p2/play.png`。
  已知边界：native binary 的 cwd 是 `desktop/build/native/nativeCompile`，不含 `abilityBehaviors` 目录，
  新增 JSON 配置在 native 冒烟中不加载；配置正确性由解析契约单测与真红核对覆盖，冒烟只验证启动与地图加载。

## 7. 第三批：物品子族

- [x] 7.1 按 `Ihpg` / `Ihps` / `Imps` / `Impg` / `Ilum` / `Ispi` / `Idef` / `ipv1` / `ipv2` /
  `ipmu` / `imou` / `imo1` 语义新建 `core/assets/abilityBehaviors/itemAbilityActives.json`，
  为 12 个 code 接数据驱动行为，为 24 个未确认语义的 code 做无动作 `PASSIVE` 占位注册（design D8）。
- [x] 7.2 新增 `ItemAbilityActivesConfigurationTest`，断言新文件可解析、id 集合与模板类型正确、
  恢复量/数量/单位类型来自数据字段而非字面量、占位条目无动作。
- [x] 7.3 跑 `warsmash.py audit-abilities --asset-codes` 记录 todo 140 → 104，并同步
  `docs/explanation/ability-registration.md` 的族进度。
- [x] 7.4 本机跑 `check_java_format.py --base origin/main`、`check_openspec.py`、
  `python tools/check_all.py`，做本地提交并报告 hash（明确**未推送**）。
- [x] 7.5 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 定向单测 / 真红真绿 /
  `test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [x] 7.6 执行 native 冒烟：纯配置变化沿用现有 native binary，用
  `play --mode native --loadfile` + 临时 ini 断言地图加载标记，记录日志与截图实测结果。

## 8. 第三批验收记录（VM 实测）

- 本机提交 `2686215a`（`itemAbilityActives.json` + `ItemAbilityActivesConfigurationTest` + design D8 + 文档与任务），**未推送**。
  本机 `check_java_format.py --base origin/main` 检查 2 个变更 Java 文件通过，
  `python tools/check_all.py` 16 checks / 0 issues，`openspec validate --all --strict` 89 passed。
- 按口径全量同步到 Debian 13 XFCE VM：基线 `9bf2fb9`，归一化 5348/5359 个文件、无孤立删除；
  `python3 tools/check_all.py` 16 checks / 0 issues。
- 审计：`hardcoded=113 behavior_ids=201 jass_ids=11 union=313`、
  `done=113 alias=200 todo=104`（第二批结束 140 → 104）；36 个 `AI*` id 从 todo 消失，
  `AIan` / `AIrs` 两个复活形状刻意留第四批。
- `ItemAbilityActivesConfigurationTest --rerun-tasks` → 1 test / 0 failures；真红把 `getAbilityUnitId`
  全局替换成 `getAbilityDataAsID` → `There were failing tests`，还原后 BUILD SUCCESSFUL。
- `test --lite` / `./gradlew build` / `verify --skip-build` 全通过；
  覆盖率 25.63% `OK: coverage gate passed`（第二批结束 25.62%），changed-line 门 0/0 SKIP；
  `openspec validate --all --strict` 89 passed / 0 failed。
- native 冒烟：本批未改 `core/src` 生产 Java，沿用第十一批重编译的 native binary（未再次 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m"`
  `--wait 120 --steps 8 --out /tmp/native-smoke-summon-p3` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`，
  两条脚本输入 WARN（`Selecting a unit`、`CBehaviorMove - init path` 未观察到）；
  日志 `/tmp/native-smoke-summon-p3/play.log`、截图 `/tmp/native-smoke-summon-p3/play.png`。
  沿用第一批的 native cwd 边界：新增 JSON 配置在 native 冒烟中不加载，冒烟只验证启动与地图加载。

## 9. 第四批：引导/复活等复杂召唤

- [x] 9.1 按 `Cad1` / `Hre1` / `Ndou` / `Ndo2` / `Ndo3` / `Uin2` / `Uin4` / `ipmu` / `Npa5` /
  `Npa6` / `Nsl1` / `Hwe1` / `Hwe2` / `Btl1` / `Gydu` / `Gyd1` 语义新建
  `core/assets/abilityBehaviors/complexSummons.json`，为 12 个 code 接复活、引导与复杂召唤（design D9）。
- [x] 9.2 新增 `ComplexSummonsConfigurationTest`，断言新文件可解析、id 集合与类型正确、
  尸体数量/单位类型/持续时间来自数据字段而非字面量、引导与复活动作存在。
- [x] 9.3 跑 `warsmash.py audit-abilities --asset-codes` 记录 todo 104 → 92，并同步
  `docs/explanation/ability-registration.md` 的族进度。
- [x] 9.4 本机跑 `check_java_format.py --base origin/main`、`check_openspec.py`、
  `python tools/check_all.py`，做本地提交并报告 hash（明确**未推送**）。
- [x] 9.5 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 定向单测 / 真红真绿 /
  `test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [x] 9.6 执行 native 冒烟：纯配置变化沿用现有 native binary，用
  `play --mode native --loadfile` + 临时 ini 断言地图加载标记，记录日志与截图实测结果。

## 10. 第四批验收记录（VM 实测）

- 本机提交 `1352cf46`（`complexSummons.json` + `ComplexSummonsConfigurationTest` + design D9 + 文档与任务），**未推送**。
  本机 `check_java_format.py --base origin/main` 检查 3 个变更 Java 文件通过，
  `python tools/check_all.py` 16 checks / 0 issues，`openspec validate --all --strict` 89 passed。
- 按口径全量同步到 Debian 13 XFCE VM：基线 `c011cbd`，归一化 5350/5361 个文件、无孤立删除；
  `python3 tools/check_all.py` 16 checks / 0 issues。
- 审计：`hardcoded=113 behavior_ids=213 jass_ids=11 union=325`、
  `done=113 alias=212 todo=92`（第三批结束 104 → 92）；12 个 id 从 todo 消失，
  本族 55 个 code 全部有定义。
- `ComplexSummonsConfigurationTest --rerun-tasks` → 1 test / 0 failures；真红把 `getAbilityUnitId`
  全局替换成 `getAbilityDataAsID` → `There were failing tests`，还原后 BUILD SUCCESSFUL。
- `test --lite` / `./gradlew build` / `verify --skip-build` 全通过；
  覆盖率 25.64% `OK: coverage gate passed`（第三批结束 25.63%），changed-line 门 0/0 SKIP；
  `openspec validate --all --strict` 89 passed / 0 failed。
- native 冒烟：本批未改 `core/src` 生产 Java，沿用第十一批重编译的 native binary（未再次 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m"`
  `--wait 120 --steps 8 --out /tmp/native-smoke-summon-p4` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`，
  一条脚本输入 WARN（`CBehaviorMove - init path` 未观察到）；
  日志 `/tmp/native-smoke-summon-p4/play.log`、截图 `/tmp/native-smoke-summon-p4/play.png`。
  沿用第一批的 native cwd 边界：新增 JSON 配置在 native 冒烟中不加载，冒烟只验证启动与地图加载。

### 归档后 VM 复核

- 归档后按口径全量同步到 VM（基线 `5c6edb5`，删除 5 个孤立文件、归一化 5351/5362）；
  同步时主动用 `find <旧 change 目录> -depth -type d -empty -delete` 清理残留空目录树
  （上族曾因该残留被 openspec CLI 当作活动 change 报 `Change must have at least one delta`），
  复核 `LEFT=none`。VM 上 `python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 89 passed / 0 failed、
  `verify --skip-build` 覆盖率 25.64% `OK: coverage gate passed`；
  `audit-abilities` 复核 `todo=92`，工作区干净。本机归档提交后 `16 checks / 0 issues`、89 passed。

## Workflow follow-up

- 本族四批（守卫/召唤 → 变形 → 物品 → 引导/复活等复杂召唤）均沿用同一验收链，
  55 个本族 code 至此全部有定义；精度边界逐条记在各批 design 的「已知边界」与知识库文档。
- 本族完成后归档 change 并同步知识库文档，然后进入 D5 下一族（引导/波次/区域）。
