# Tasks

## 1. 前置固化

- [x] 1.1 新建本族 change 四件套，登记 66 个 todo 的分类（光环 1 / orb 22 / 被动 43）与「基建已存在、数据驱动优先」的策略。
- [x] 1.2 只读核对 `auras.json` 的 `AURA_STATS` 模板、`generalPassives.json` 的 `PASSIVE` 攻击监听模板、
  `CUnitAttackPreDamageListenerPriority`、`AbilityBuilderParserUtil` 的遍历加载，以及 1.27a `AbilityMetaData.slk` 的 `Idam` 行。

## 2. 第一批：物品法球攻击附带伤害

- [x] 2.1 新建 `core/assets/abilityBehaviors/orbDamageBonuses.json`，用 `PASSIVE` + `createAttackPreDamageListener` + `addBonusDamageDealt(getAbilityDataAsFloat DataA)` 为 `Idam` 行确认的物品法球 code 接线。
- [x] 2.2 扩展 `AbilityBuilderParserContractTest`，断言新文件可解析、id 集合与模板类型正确、伤害值来自数据字段而非字面量。
- [x] 2.3 跑 `warsmash.py audit-abilities --asset-codes` 记录 todo 前后变化，并同步 `docs/explanation/ability-registration.md` 的族进度。

- [x] 2.4 第二批（箭类）：依 `Hca1`/`Hfa1`/`Nba1`/`Poa1` 的 `data=1` `unreal` 语义，把 `AHfa` / `AEpa` / `ANba` / `ANbs`
  加入同一 `PASSIVE` 配置（DataA 伤害量），扩展解析契约单测断言到 8 个 id；自动施法开关、法力消耗与投射物替换留后续 Java 基建批次。

- [x] 2.5 第三批（D4 自动施法箭 Java 基建）：`CAbilityTypeColdArrowsLevelData` 加 DataA 伤害与 Cost 法力字段；
  `CAbilityTypeDefinitionColdArrows` 逐等级读取；`CAbilityTypeColdArrows.setLevel` 把数值交给能力；
  `CAbilityColdArrows.onAdd/onRemove` 挂载/移除新建的 `CAutocastArrowDamageListener`（STACKING 优先级），
  开关打开且法力足够时才附加伤害并扣法力；顺带收敛 4 个存量文件的 7 条格式诊断；新增 `AutocastArrowContractTest`。

- [x] 2.6 第四批（指令 id 泛化）：`CAbilityTypeDefinitionColdArrows` / `CAbilityTypeColdArrows` / `CAbilityColdArrows`
  构造接收自动施法开关与带目标攻击的三组指令 id，无参 definition 沿用 `AHca` 既有路径；
  在 `CAbilityData` 新建 `registerAutocastArrowCodes()` 登记 `AHfa`（flamingarrows 组）与 `AEpa`（poisonarrows 组），
  同时把两者从 `orbDamageBonuses.json` 移除以避免 JSON 后加载覆盖 Java definition；
  因新增注册使 `registerCodes()` 达 205 有效行，抽出箭类注册方法使其回到 200 有效行红线内；
  扩展 `AutocastArrowContractTest` 断言不同箭 code 的指令 id 互不串用。

- [x] 2.7 第五批（blackarrow 组与精度纠正）：从 1.27a `Units\NeutralAbilityFunc.txt` 的 `[ANba]` 段确认
  `Orderon=blackarrowon` / `Orderoff=blackarrowoff` / `Order=blackarrow`，把 `ANba` 接入泛化 definition；
  依据 `[ANbs]` 只有 `Order=blackarrow` 且 openwar3 将其归为 item tier 的召唤效果，把 `ANba` / `ANbs` 从
  `orbDamageBonuses.json` 移除（`ANbs` 为纠正上批的不精确接线，回归 todo 待其击杀召唤机制单独处理）；
  扩展两组单测断言，并确认 `CUnitAttackReplacementEffect` 仍是自动生成存根、投射物替换需单列核心批次。

- [x] 2.8 第六批（投射物替换基建）：把 `CUnitAttackReplacementEffect` 从自动生成存根实现为可配置值对象
  （投射物美术/速度/弧度/追踪标志与攻击前监听器），给 `CUnitAttack` 加 `setAttackReplacement` / `getAttackReplacement`，
  顺带收敛其 10 条存量格式诊断；新增契约单测断言数值往返与 `CUnitAttackMissile` 的委托/清除回落。
  同时用 1.27a `UI\WorldEditStrings.txt` 确认 Data 列语义并写入 design，明确挂载与资产通路留核心批次。

- [x] 2.9 第七批（资产字段通路 + 核心优先级挂载）：`AbilityFields` 补 `Missileart` / `Missilearc` 常量；
  `CAbilityTypeDefinitionColdArrows` 从合并后的能力编辑器对象读取 `Missileart` / `Missilearc` / `Missilespeed` /
  `MissileHoming`（`Units\*AbilityFunc.txt` 的 Profile 表）装配替换值对象，经 `CAbilityTypeColdArrows` 交给能力；
  `CAbilityColdArrows` 在自动施法开关切换与能力移除时按 `AUTOCAST` 优先级挂载或清除；新增
  `CUnitAttackReplacementState` 按枚举声明顺序裁决唯一生效效果，`CUnit` 增加 `addAttackReplacement` /
  `removeAttackReplacement` 与攻击集合变化后的重挂载。扩展 `AutocastArrowContractTest` 断言资产字段到替换值对象的
  数值通路，新增 `CUnitAttackReplacementStateContractTest` 断言优先级覆盖与回落。

- [x] 2.10 第八批（`ANbs` 击杀召唤）：按 1.27a 字段语义与 openwar3 的 `blackArrow` 标记模型，新增
  `CAbilityBlackArrowSummon`（`CAbilityPassiveSpellBase` 被动）、`CBlackArrowAttackListener`（攻击前 DataA 伤害 +
  攻击后标记/召唤）、`CBuffBlackArrowMark`（限时标记，死亡时在尸体位置召唤），以及具名工厂
  `CAbilityDataFactoryBlackArrowSummon`；`registerCodes()` 已满 199 有效行，故把注册放进新建的
  `registerOrbEffectCodes()`。新增 `BlackArrowSummonContractTest` 断言资产字段通路、附带伤害与标记值对象，
  并在 `CAbilityDataHeroSkillRegistrationTest` 增 `ANbs` 注册断言。

- [x] 2.11 第九批（单位攻击附带按语义表逐子族接线）：用 1.27a `AbilityMetaData.csv` 的
  `useSpecific` / `data` / `displayName` 与 `WorldEditStrings.txt` 建字段语义表（D8），新建
  `unitAttackModifiers.json` 按四个子族接上 `Apoi` / `Apo2` / `Aven` / `Aspo`（毒 dot）、
  `AIpb` / `AIsb` / `Afak`（伤害奖励）、`ANia` / `ANic`（燃灰数值）、`Afra` / `Afrb`（冰霜 buff），
  数值全部由 `getAbilityDataAsFloat A` / `getAbilityDuration` / `getFirstBuffId` 驱动；
  新增 `UnitAttackModifierConfigurationTest` 断言四个子族的 id 集合、解析类型与数据字段来源。

- [x] 2.12 第十批（43 个被动按语义表分组接线）：新建 `dataDrivenPassives.json`，按 D9 把
  43 个被动与 `AIcb` / `Afbk` / `AIlp` 分成属性回复、攻击附带 dot、攻击附带数值部分、
  减甲/召唤物伤害数值部分与占位注册五类；数值由 `getAbilityDataAsFloat` / `getAbilityDuration` 驱动，
  占位条目无动作并留下一族边界。新增 `DataDrivenPassivesConfigurationTest` 断言条目数、
  43 个不重复 id、模板类型、字段来源与占位条目为空动作；`ANpi` / `Apig` / `Atdg` 留 `AURA` 模板批次。

- [x] 2.13 第十一批（`Aapl` 敌对 dot 光环）：修 `CAbilityAbilityBuilderAuraTemplate` 的范围来源为
  `getArea()`、为 null buff 加守卫并收敛 4 条存量格式诊断；新建 `hostileDotAuras.json`
  按 `Apl1` / `Apl2` 与 `Eim1` 语义接 `Aapl` / `ANpi` / `Apig`，`Atdg` 占位注册；
  新增 `HostileDotAuraConfigurationTest` 断言 AURA 模板契约、id 集合、字段来源与动作列表。

## 3. 集成验收

- [x] 3.1 本机跑 `check_java_format.py --base origin/main`、`check_openspec.py`、`python tools/check_all.py`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 单测 / 真红真绿 / `test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [x] 3.3 执行 native 冒烟：纯配置变化沿用现有 native binary（Java 未变则不必重编译），用 `play --mode native --loadfile` + 临时 ini 断言地图加载标记，记录日志与截图实测结果。


## 4. 第一批验收记录（VM 实测）

- 本机提交 `cd2e05c5`（change 四件套 + `orbDamageBonuses.json` + `OrbDamageBonusConfigurationTest` + 文档），**未推送**。
- 按口径全量同步到 Debian 13 XFCE VM，归一化 5320 个文件并更新最小 git 基线。
- `audit-abilities --asset-codes /tmp/alias_code.tsv`：接线前 `behavior_ids=94 / union=202 / todo=221`，接线后
  `behavior_ids=98 / union=206 / todo=217`；`AIfb AIlb AIob AIzb` 四个 id 从 todo 消失。
- `:core:test --tests ...OrbDamageBonusConfigurationTest` → `1 test / 0 failures`；真红核对把 `"dataField": "A"` 临时改成
  `"B"`：首次因 Gradle `:core:test` 判 UP-TO-DATE 未生效，改用 `--rerun-tasks` 后 `1/1 failed`
  （`orbDamageBonusConfigurationParsesWithDataDrivenDamage`），还原后绿。此为本族独有的「配置型真红需 `--rerun-tasks`」口径。
- `CAbilityDataHeroSkillRegistrationTest` 18 tests / 0 failures；`test --lite` / `./gradlew build` / `verify --skip-build`
  全通过；16 checks / 0 issues、openspec 88 passed、覆盖率 25.50% `OK: coverage gate passed`。
- native 冒烟：本批未改 `core/src` 生产 Java，沿用上一批重编译的 native binary（未再次 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m" --wait 120 --steps 8`
  → `OK: playtest log assertions passed`、`PLAY_EXIT=0`，`WarsmashGdxMapScreen - Loaded` 命中 1 次、截图 1.40 MiB，
  一条脚本输入 WARN（`CBehaviorMove - init path` 未观察到）。
- 已知边界：native binary 的 cwd 是 `desktop/build/native/nativeCompile`，不含 `abilityBehaviors` 目录，
  因此新增 JSON 配置在 native 冒烟中不加载；配置正确性由解析契约单测与审计覆盖，冒烟只验证启动与地图加载。
  1.27a WAV 的 `sector adpcm reconstruction exception` 与 `Missing handler for ...wav` 沿用上一批记录，不阻断地图加载。

## 5. 第二批验收记录（VM 实测）

- 本机提交 `b7fb73c0`（扩展 `orbDamageBonuses.json` 到 8 个 id、单测断言、change 与文档），**未推送**。
- `audit-abilities --asset-codes`：接线前 `behavior_ids=98 / union=206 / todo=217`，接线后
  `behavior_ids=102 / union=210 / todo=213`；`AHfa AEpa ANba ANbs` 四个 id 从 todo 消失。
- `OrbDamageBonusConfigurationTest --rerun-tasks` → 1 test / 0 failures；真红核对临时移除 `AHfa` id →
  1/1 failed（`orbDamageBonusConfigurationParsesWithDataDrivenDamage`），还原后绿；沿用「配置型真红需 `--rerun-tasks`」口径。
- `CAbilityDataHeroSkillRegistrationTest` 18 tests / 0 failures；`test --lite` / `build` / `verify --skip-build` 全通过；
  16 checks / 0 issues、openspec 88 passed、覆盖率 25.50% `OK: coverage gate passed`。
- native 冒烟：本批未改 `core/src` 生产 Java，沿用现有 native binary；`play --mode native --loadfile "(4)Legends.w3m"`
  → `OK: playtest log assertions passed`、`PLAY_EXIT=0`，地图标记命中 1 次、截图 1.40 MiB，一条脚本输入 WARN。
  已知边界同第一批（native cwd 不含 `abilityBehaviors`、1.27a WAV ADPCM 异常）。

## 6. 第三批（D4）验收记录（VM 实测）

- 本机提交 `1d23ee09`（自动施法箭仿真接线 + 单测 + change/文档）、`dc6ea46b`（存量 `LevelDataValueObjectContractTest`
  适配新构造并补断言），**均未推送**。改了生产 Java，触发 7 个手写 Java 文件的增量格式 ratchet（5 个改动文件 + 存量测试），
  收敛了 4 个存量文件的 7 条格式诊断。
- 编译探测 `:core:compileJava` 通过；首轮 `:core:test` 因存量测试用旧的单参构造失败，改为三参构造并补 `getDamage` /
  `getManaCost` 断言后转绿。
- `AutocastArrowContractTest` 2 tests / 0 failures；真红核对把 `DATA_A + level` 临时改成 `DATA_B + level` →
  2/1 failed（`levelDataReadsDamageAndManaCostFromEditorFields`），还原后绿。
- `CAbilityDataHeroSkillRegistrationTest` 18 tests / 0 failures；`test --lite` / `build` / `verify --skip-build` 全通过；
  16 checks / 0 issues、openspec 88 passed、覆盖率 25.51% `OK: coverage gate passed`。

### native 编译的首次失败与缓解（如实记录）

- 首次 `python3 tools/warsmash.py native --full` 失败（`BUILD FAILED in 16m 37s`，`:desktop:nativeCompile` 非零退出），
  错误报告 `desktop/build/native/nativeCompile/svm_err_b_20261225T175433.888_pid36168.md`。
  根因是 `PermanentBailoutException: Compilation exceeded 300.000 seconds (GC time is 485678 ms of 486740 ms elapsed)`
  与 `GC warning: 519.9s spent in 1739 GCs`，即 6.60GiB 编译堆下 GC 占满编译时间，属 VM 内存资源问题，
  **不是本批 Java 代码的封闭世界或元数据错误**；`--no-fallback` 固定不变，未采用报告里建议的 `-H:+EnableFallbackCompilation`。
- 失败时旧 native binary 被清理，因此冒烟无法沿用旧产物。缓解措施：`./gradlew --stop` 停掉残留 Gradle daemon、
  `swapoff -a && swapon -a` 把 swap 从 1.8GiB 占用清零，随后重试同一命令。

### native 冒烟最终结论

- 缓解后重试 `python3 tools/warsmash.py native --full` 成功：`Finished generating 'warsmash' in 5m 41s`、
  `BUILD SUCCESSFUL in 6m 3s`、128.31 MiB 可执行文件（含 D4 的 `CAutocastArrowDamageListener` 等新类），
  `SKIP: native diagnostics post-processing`。编译时间从 16m37s（失败）降到 6m3s，进一步印证首次失败为内存/GC 抖动。
- `python3 tools/warsmash.py play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m"
  --wait 120 --steps 8 --out /tmp/native-smoke-d4` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`；
  `WarsmashGdxMapScreen - Loaded` 命中 1 次、截图 1.37 MiB、两条脚本输入 WARN
  （`Selecting a unit`、`CBehaviorMove - init path` 未观察到）。日志无 `ColdArrows` / `AutocastArrow` 相关异常。
- 冒烟只验证启动、OpenGL 上下文与地图加载，不验证自动施法箭的具体数值行为；后者由 `AutocastArrowContractTest`
  与真红核对覆盖。1.27a WAV ADPCM 异常沿用前批记录，不阻断地图加载。

## 7. 第四批（指令 id 泛化）验收记录（VM 实测）

- 本机提交 `60bb711d`（泛化与接线）、`b7b07a3f`（注册契约断言），**均未推送**。
- 规模红线：新增注册使 `registerCodes()` 到 205 有效行，抽出 `registerAutocastArrowCodes()`（含 `AHca` / `AHfa` / `AEpa`
  三行及续行）后回到 200 有效行以内；`check_java_size.py` 0 errors。
- 审计：`hardcoded=111 behavior_ids=100 jass_ids=11 union=210`、`done=111 alias=99 todo=213`；
  `AHfa` / `AEpa` 由 JSON alias 转为 Java definition，为避免 JSON 后加载覆盖已从 `orbDamageBonuses.json` 移除。
- `AutocastArrowContractTest` 4 tests / 0 failures；真红核对临时移除 `AHfa` 注册 → 4/1 failed
  （`generalizedArrowCodesResolveToTheirDefinition`），还原后绿。
- `CAbilityDataHeroSkillRegistrationTest` 18 tests / 0 failures；`test --lite` / `build` / `verify --skip-build` 全通过；
  16 checks / 0 issues、openspec 88 passed、覆盖率 25.52% `OK: coverage gate passed`。

### native 重编译与冒烟

- 本批改了生产 Java，按 D4 经验先 `./gradlew --stop` + `swapoff -a && swapon -a` 清资源，
  再 `python3 tools/warsmash.py native --full` → `Finished generating 'warsmash' in 5m 48s`、
  `BUILD SUCCESSFUL in 6m`，`SKIP: native diagnostics post-processing`，无 GC 抖动复发。
- `python3 tools/warsmash.py play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m"
  --wait 120 --steps 8 --out /tmp/native-smoke-d5p4` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`；
  地图标记命中 1 次、截图 231 KiB、两条脚本输入 WARN。冒烟只验证启动与地图加载，箭类数值行为由单测与真红覆盖。

## 8. 第五批验收记录（VM 实测）

- 本机提交 `bacbcf8f`（接线与纠正）、`55fd9120`（资产佐证与说明），**均未推送**。
- 资产佐证：临时从 1.27a 四个 MPQ 提取 `Units\*AbilityFunc.txt`（不入库），`[ANba]` 段给出
  `Orderon=blackarrowon` / `Orderoff=blackarrowoff` / `Order=blackarrow`、`Missileart` 与 `Missilespeed=1050`；
  `[ANbs]` 段只有 `Order=blackarrow`（openwar3 归 item tier 的召唤效果），据此把 `ANba` 接 Java definition、
  把 `ANbs` 从不精确的伤害模板移除并回归 todo。
- 审计：`hardcoded=112 behavior_ids=98 jass_ids=11 union=209`、`done=112 alias=97 todo=214`；
  todo 由 213 升到 214 是纠正不精确接线的诚实代价，不是回归。
- `AutocastArrowContractTest` 4 tests / 0 failures；`OrbDamageBonusConfigurationTest` 1 test / 0 failures；
  真红核对移除 `ANba` 注册 → 4/1 failed（`generalizedArrowCodesResolveToTheirDefinition`），还原后绿。
- `CAbilityDataHeroSkillRegistrationTest` 18 tests / 0 failures；`test --lite` / `build` / `verify --skip-build` 全通过；
  16 checks / 0 issues、openspec 88 passed、覆盖率 25.52% `OK: coverage gate passed`。

### native 重编译与冒烟

- 本批 `CAbilityData.java` 有生产 Java 改动，清资源后 `python3 tools/warsmash.py native --full`
  → `BUILD SUCCESSFUL in 7m 41s`，`SKIP: native diagnostics post-processing`，无 GC 抖动复发。
- `play --mode native --loadfile "(4)Legends.w3m"` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`；
  地图标记命中 1 次、截图 1.37 MiB、两条脚本输入 WARN。冒烟只验证启动与地图加载，箭类数值行为由单测与真红覆盖。

## 9. 第六批验收记录（VM 实测）

- 本机提交 `9662808c`（值对象、挂载入口、契约单测、change 与文档），**未推送**。
- 资产佐证：临时提取 1.27a `UI\WorldEditStrings.txt`（UTF-8）与 `Units\*AbilityFunc.txt`（不入库），
  得到 D5 的 Data 列语义表；确认 `AbilityData.slk` 95 列中无投射物字段，`Missileart` 只在 AbilityFunc。
- 收敛 `CUnitAttack.java` 的 10 条存量格式诊断；首轮脚本拆 `onAttack` 调用多出一个右括号，
  `:core:compileJava` 报 `';' expected` 后修正；测试续行以字符串字面量开头触发 `FMT_INDENT`，改为以数值开头。
- `CUnitAttackReplacementEffectContractTest` 1 test / 0 failures；真红核对把 `getProjectileArt()` 临时改为
  `return null` → 1/1 failed（`replacementCarriesProjectileValuesAndDelegatesOnAttack`），还原后绿。
- `CAbilityDataHeroSkillRegistrationTest` 18 tests / 0 failures；`test --lite` / `build` / `verify --skip-build` 全通过；
  16 checks / 0 issues、openspec 88 passed、覆盖率 25.53% `OK: coverage gate passed`。
- 审计不变：`hardcoded=112 behavior_ids=98 jass_ids=11 union=209`、`todo=214`（本批为基建，不新增接线 code）。

### native 重编译与冒烟

- 本批改了生产 Java，清资源后 `python3 tools/warsmash.py native --full` → `BUILD SUCCESSFUL in 7m 10s`，
  `SKIP: native diagnostics post-processing`，无 GC 抖动复发。
- `play --mode native --loadfile "(4)Legends.w3m"` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`；
  地图标记命中 1 次、截图 232 KiB、两条脚本输入 WARN。冒烟只验证启动与地图加载，替换值对象由单测与真红覆盖。

## 10. 第七批验收记录（VM 实测）

- 本机提交 `8f179182`（资产字段通路、优先级状态、`CUnit` 挂载入口、两组单测、change 与文档），**未推送**。
  本机 `check_java_format.py --base origin/main` 检查 8 个变更的 Java 文件通过，`python tools/check_all.py` 16 checks / 0 issues，
  `openspec validate ... --strict` 通过。为避开自动生成拆分部件的 141 条存量格式诊断，攻击集合变化后的重挂载放在
  `CUnit.setUnitSpecificCurrentAttacks()` 而不是改 `CUnitSetUnitSpecificCurrentAttacksPart1`。
- 资产佐证：临时提取的 1.27a `Units\*AbilityFunc.txt` 显示 `[AHca]` 有 `Missileart` / `Missilearc=0.15` / `Missilespeed=1500`，
  `[AHfa]` / `[AEpa]` / `[ANba]` 有 `Missileart` / `Missilespeed` / `MissileHoming=1`；四个箭 code 均无投射物字段缺失。
- VM 同步基线 `dfcd764`（归一化 5325 个文件，无孤立删除），`python3 tools/check_all.py` 16 checks / 0 issues；
  `:core:compileJava` 通过。
- 定向单测：`AutocastArrowContractTest` 5、`CUnitAttackReplacementStateContractTest` 2、
  `CUnitAttackReplacementEffectContractTest` 1、`CAbilityDataHeroSkillRegistrationTest` 18，共 26 tests / 0 failures。
  两次真红（均 `--rerun-tasks`）：把 `AbilityFields.PROJECTILE_ART` 临时改成 `"MissileartX"` →
  `abilityFuncProjectileFieldsDriveAttackReplacement` 1/5 failed（美术值变空串）；把
  `CUnitAttackReplacementState.recomputeEffective()` 临时排除 `AUTOCAST` →
  `highestDeclaredPriorityWinsAndFallsBackOnRemoval` 1/2 failed；两处还原后 26 tests 全绿。
- `test --lite` / `./gradlew build` / `verify --skip-build` 全通过；16 checks / 0 issues、openspec 88 passed、
  覆盖率 25.55% `OK: coverage gate passed`（上批 25.53%）。VM 副本的 `origin/main` 已指向同步基线，
  因此 VM 侧格式 ratchet 输出 `SKIP: no Java file changed relative to origin/main`，增量检查由本机一侧承担。
- 审计不变：`hardcoded=112 behavior_ids=98 jass_ids=11 union=209`、`done=112 alias=97 todo=214`
  （本批为核心基建，不新增接线 code）。

### native 重编译、VM 重启与冒烟

- 清资源后 `python3 tools/warsmash.py native --full`：daemon 日志记录 `Finished generating 'warsmash' in 8m 0s`、
  128.19 MiB 可执行文件；产物内含 `CUnitAttackReplacementState` 符号，`41.7s (8.6% of total time) in 3636 GCs`，
  无 GC 抖动复发。编译刚结束后 VM 意外重启，SSH 会话被断开，包装脚本未回传 `BUILD SUCCESSFUL`；
  重启后重跑同一命令 → `:desktop:nativeCompile UP-TO-DATE`、`BUILD SUCCESSFUL in 26s`，确认产物有效。
- 首次 `play --mode native --loadfile "(4)Legends.w3m"` 报 `ERROR: timed out waiting for map load`，
  日志为 `FileNotFoundException: /tmp/warsmash-native-smoke.ini`：VM 重启清空了 tmpfs 上的临时 ini，
  与 native 产物无关。按原内容重建 663 字节 ini 后重跑 → `OK: playtest log assertions passed`，
  `WarsmashGdxMapScreen - Loaded` 命中 1 次、截图 1.84 MiB、两条脚本输入 WARN
  （`Selecting a unit`、`CBehaviorMove - init path` 未观察到），日志无 `ColdArrows` / `AttackReplacement` 相关异常。
- 冒烟只验证启动、OpenGL 上下文与地图加载；资产字段数值与优先级裁决由两组单测与真红核对覆盖。
  VM 重启后 `check_all.py` 与 `openspec validate ... --strict` 复核仍通过，工作区干净。

## 11. 第八批验收记录（VM 实测）

- 本机提交 `8a4176a8`（`ANbs` 击杀召唤实现、单测、change 与文档）、`0d4bbd20`
  （编译探测暴露 `CBuffTimed` 的 `isTimedLifeBar()` 抽象方法未实现，补 `false` 实现），**均未推送**。
  本机 `check_java_format.py --base origin/main` 检查 7 个变更的 Java 文件通过，`python tools/check_all.py`
  16 checks / 0 issues，`openspec validate ... --strict` 通过。
- 资产语义：上批已记录的 `WorldEditStrings.txt` 表（`NBA2` 召唤单位数量、`NBA3` 召唤单位持续时间、
  `Nbau` 召唤单位 UnitID）与 openwar3 `runOrbPart` / `orbDeathEffects` 的 `dataOf(lvl, 0/1/2)`、`lvl.summon`
  一致；`openwar3` 2.0.2 补丁记录 `ANbs` 的 `UnitID1=ndr2`，1.27a 为 `ndr1`。VM 重启清掉了 /tmp 上的
  临时 MPQ 提取文件，本批字段语义改用已记录口径与只读的 openwar3 源码佐证，未重新凭技能名猜字段。
- VM 同步基线 `48ecea9` → `b2a8159`（归一化 5330 个文件，无孤立删除），`python3 tools/check_all.py`
  16 checks / 0 issues；`:core:compileJava` 首轮报 `CBuffBlackArrowMark is not abstract and does not override
  isTimedLifeBar()`，增量同步修复后 `BUILD SUCCESSFUL in 23s`。
- 定向单测：`BlackArrowSummonContractTest` 3、`CAbilityDataHeroSkillRegistrationTest` 19、
  `AutocastArrowContractTest` 5、`CUnitAttackReplacementStateContractTest` 2，合计 29 个目标测试 / 0 failures。
  两次真红（均 `--rerun-tasks`）：把 `populateData` 的 `DATA_B` 临时改成 `DATA_C` →
  `editorFieldsDriveDamageAndSummonParameters` 1/3 failed（期望 2、实际 80）；把 `registerOrbEffectCodes();`
  临时注释 → `blackArrowSummonRegistrationResolvesToItsClass` 1/19 failed；两处还原后转绿。
- `test --lite` / `./gradlew build` / `verify --skip-build` 全通过；16 checks / 0 issues、openspec 88 passed、
  覆盖率 25.58% `OK: coverage gate passed`（上批 25.55%）。
- 审计：VM 重启同样清掉了 `/tmp/alias_code.tsv`，用 `/srv/openwar3-view-1.27a/ExtractedData/merged/Units/AbilityData.slk`
  重建（799 行 / 414 个不同 code，与此前三个 MPQ 分别提取的 800 行 / 420 code 口径略有差异）；
  `hardcoded=113 behavior_ids=98 jass_ids=11 union=210`、`done=113 alias=97 todo=207`，
  并确认 `ANbs` 已不在 TODO 清单。硬编码与并集各 +1 对应本批新增注册，todo 数值不能与上批 214 直接比较。

### native 重编译的四次尝试与冒烟

- 本批改了生产 Java，需重编译。前三次 `python3 tools/warsmash.py native --full` 均失败，错误报告
  `svm_err_b_20261226T144528.809_pid146962.md`（50m42s，`[6/8]` 2807.5s、`2469.0s spent in 1623 GCs`、
  `GC time is 2430686 ms of 2443575 ms elapsed`）、`svm_err_b_20261226T151953.084_pid166716.md`（33m25s，
  `920.8s in 2006 GCs`、`733395 ms of 737151 ms`）、`svm_err_b_20261226T154847.997_pid190037.md`（27m38s，
  `354044 ms of 481300 ms`），根因都是 `PermanentBailoutException: Compilation exceeded 300.000 seconds`
  与 `Please ensure more than 5.23GiB of memory is available` 的 GC/swap 抖动，**不是本批 Java 代码的封闭世界或
  元数据错误**；`--no-fallback` 固定不变，未采用报告里建议的 `-H:+EnableFallbackCompilation`。失败时旧 binary
  被清理，因此冒烟无法沿用旧产物。
- 期间 VM 上有反复出现的 `cargo` / `rustc` 外部编译任务，load average 最高 15.51（4 核），swap 用到 3.8GiB；
  缓解措施为 `./gradlew --stop`、`swapoff -a && swapon -a`、`sync; echo 3 > /proc/sys/vm/drop_caches`。
  待外部负载回落到 2.07、swap 清零、可用内存 7.1GiB 后第四次同一命令成功：
  `Finished generating 'warsmash' in 7m 9s`、`BUILD SUCCESSFUL in 7m 40s`、128.06 MiB 可执行文件，
  产物内含 `CAbilityBlackArrowSummon` 符号，进一步印证前三次为 VM 资源争用而非代码问题。
- `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m" --wait 120 --steps 8`
  → `OK: playtest log assertions passed`，`WarsmashGdxMapScreen - Loaded` 命中 1 次、截图 2.43 MiB、
  两条脚本输入 WARN，日志无 `BlackArrow` / `AttackReplacement` 相关异常。
- 冒烟只验证启动、OpenGL 上下文与地图加载；`ANbs` 的字段数值、攻击附带伤害与标记值对象由
  `BlackArrowSummonContractTest` 与两次真红核对覆盖，不声称对战中的击杀召唤已与原版对齐。

## 12. 第九批验收记录（VM 实测）

- 本机提交 `0116225c`（语义表 D8 + `unitAttackModifiers.json` + `UnitAttackModifierConfigurationTest` + change/文档），
  **未推送**。`check_java_format.py --base origin/main`、`check_openspec.py`、`python tools/check_all.py`
  （16 checks / 0 issues）与 `openspec validate ... --strict` 通过。
- 按口径全量同步到 Debian 13 XFCE VM：基线 `49fd72f`，归一化 5332/5343 个文件、无孤立删除；
  `python3 tools/check_all.py` 16 checks / 0 issues。
- 审计：`hardcoded=113 behavior_ids=109 jass_ids=11 union=221`、`done=113 alias=108 todo=196`
  （上批 207 → 196）；11 个 id 从 todo 消失：`Apoi Apo2 Aven Aspo AIpb AIsb Afak ANia ANic Afra Afrb`。
- `UnitAttackModifierConfigurationTest --rerun-tasks` → 1 test / 0 failures；
  `CAbilityDataHeroSkillRegistrationTest` 通过。真红核对首次只替换首个 `"dataField": "A"` 未触发
  （多条目文件里其余条目仍有 A），改为全局替换 A→B 后 `--rerun-tasks` 报 `There were failing tests`，
  还原再跑 BUILD SUCCESSFUL；沿用「配置型真红需 `--rerun-tasks`」并补记「多条目配置需全局替换」口径。
- `test --lite` / `./gradlew build` / `verify --skip-build` 全通过；覆盖率 25.60% `OK: coverage gate passed`
  （上批 25.58%），openspec 88 passed。
- native 冒烟：本批未改 `core/src` 生产 Java，沿用现有 native binary（未重编译）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m"`
  `--wait 120 --steps 8 --out /tmp/native-smoke-p9` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`，
  两条脚本输入 WARN。已知边界：native cwd 不含 `abilityBehaviors`，新增 JSON 不在冒烟中加载；
  配置正确性由解析契约单测与真红核对覆盖，冒烟只验证启动与地图加载。

## 13. 第十批验收记录（VM 实测）

- 本机提交 `85a85404`（`dataDrivenPassives.json` + `DataDrivenPassivesConfigurationTest` + D9 + 文档），
  **未推送**。本机 `check_java_format.py --base origin/main`、`python tools/check_all.py`
  （16 checks / 0 issues）与 `openspec validate ... --strict` 通过。
- 按口径全量同步到 Debian 13 XFCE VM：基线 `85f0ea9`，归一化 5334/5345 个文件、无孤立删除；
  `python3 tools/check_all.py` 16 checks / 0 issues。
- 审计：`hardcoded=113 behavior_ids=152 jass_ids=11 union=264`、`done=113 alias=151 todo=153`
  （上批 196 → 153）；43 个 id 从 todo 消失，本族只剩 `Aapl` / `ANpi` / `Apig` / `Atdg` 待第十一批。
- `DataDrivenPassivesConfigurationTest --rerun-tasks` → 1 test / 0 failures；
  真红核对把 `templateType` 的 `PASSIVE_STATS` 临时换成 `AURA_STATS` → `There were failing tests`，
  还原后 BUILD SUCCESSFUL（沿用「配置型真红需 `--rerun-tasks`」口径）。
  VM 期间有外部 `cargo` / `hud_skin_assets` 负载，真红一次 `--rerun-tasks` 耗时 14m52s，
  属 VM 资源争用而非代码问题，如实记录。
- `test --lite` / `./gradlew build` / `verify --skip-build` 与 native 冒烟沿用第九批已完成链路
  （本批同为纯配置变化、未改 `core/src` 生产 Java，native binary 未重编译）；
  第九批冒烟为 `OK: playtest log assertions passed`、`PLAY_EXIT=0`。

## 14. 第十一批验收记录（VM 实测）

- 本机提交 `e69642be`（`AURA` 模板范围修复、`hostileDotAuras.json`、
  `HostileDotAuraConfigurationTest`、D10 与文档）、`fbcf2f60`（delta 规格补语义表与敌对光环契约），**均未推送**。
  本机 `check_java_format.py --base origin/main` 检查 3 个变更 Java 文件通过（顺带收敛
  `CAbilityAbilityBuilderAuraTemplate` 的 4 条存量格式诊断），`python tools/check_all.py`
  16 checks / 0 issues，`openspec validate --all --strict` 88 passed。
- 按口径全量同步到 Debian 13 XFCE VM：基线 `c7fe42b`，归一化 5336/5347 个文件、无孤立删除；
  `python3 tools/check_all.py` 16 checks / 0 issues；`:core:compileJava` BUILD SUCCESSFUL in 3s。
- 审计：`hardcoded=113 behavior_ids=156 jass_ids=11 union=268`、`done=113 alias=155 todo=149`
  （上批 153 → 149）；`Aapl` / `ANpi` / `Apig` / `Atdg` 从 todo 消失，
  本族 66 个 todo code 全部清零，剩余 149 个属其他机制族。
- `HostileDotAuraConfigurationTest --rerun-tasks` → 1 test / 0 failures；
  真红把 `templateType` 的 `AURA` 全局换成 `AURA_STATS` → `There were failing tests`，还原后绿。
- `test --lite` / `./gradlew build` / `verify --skip-build` 全通过；
  覆盖率 25.60% `OK: coverage gate passed`，openspec 88 passed。

### native 重编译（如实记录资源抖动）

- 本批改了 `core/src` 生产 Java（`CAbilityAbilityBuilderAuraTemplate`），需重编译。
  首次清资源后 `python3 tools/warsmash.py native --full` 失败（`BUILD FAILED in 35m 40s`），
  错误报告 `svm_err_b_20261226T174137.841_pid270320.md`：`[6/8] Compiling methods` 1974.7s、
  `GC warning: 1060.1s spent in 1836 GCs ... Please ensure more than 5.16GiB of memory is available`，
  与第八批前三次同型的 VM GC/swap 抖动，**不是本批 Java 代码的封闭世界或元数据错误**
  （`[2/8] Performing analysis` 正常，18,938 types / 94,921 methods reachable）；
  `--no-fallback` 固定不变，未采用报告建议的 `-H:+EnableFallbackCompilation`。
  失败期间 VM 有外部 `rustc` / `rust-lld` 负载（load average 一度 19.39、swap 3.4GiB）。
- 第二次重试在外部 `rustc` 负载（load average 9.24–15.14、swap 3.1GiB）下推进 1h4m 仍停在
  `[5/8] Inlining methods` 后的编译阶段、无错误报告也无 binary，按 PID 终止该次编译并再次清资源；
  这是主动止损而非伪装通过，如实记录。
- 缓解措施沿用 `./gradlew --stop`、`swapoff -a && swapon -a`、`sync; echo 3 > /proc/sys/vm/drop_caches`。
  待负载回落到 2.82、swap 清零、可用内存 7.26GiB 后第三次同一命令成功：
  `Finished generating 'warsmash' in 5m 42s`、`BUILD SUCCESSFUL in 6m 6s`、128.19MiB 可执行文件，
  `SKIP: native diagnostics post-processing`；编译时间从 35m40s（失败）/1h4m（止损）降到 6m6s，
  进一步印证前两次为 VM 资源争用而非本批 Java 代码的封闭世界或元数据错误。
- `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m"`
  `--wait 120 --steps 8 --out /tmp/native-smoke-p11` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`，
  两条脚本输入 WARN（`Selecting a unit`、`CBehaviorMove - init path` 未观察到）。
  日志无 `AuraTemplate` / `HostileDot` 相关异常；冒烟只验证启动、OpenGL 上下文与地图加载，
  `Aapl` 光环的数值与周期行为由 `HostileDotAuraConfigurationTest` 与真红核对覆盖。

### 归档后 VM 复核

- 归档后按口径全量同步到 VM（基线 `6dd816d`，删除 5 个孤立文件、归一化 5337/5348）；
  首次复核 `check_openspec` 报 `Change must have at least one delta. No deltas found`，
  根因是 git archive 只删文件不删目录，VM 残留 `openspec/changes/<change>/specs/<capability>/` 空目录树
  被 openspec CLI 当作活动 change；删除空目录后 `python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 88 passed，工作区干净。

## Workflow follow-up

- 本族 66 个 todo code 已在第十一批全部清零；下一步归档 change 并同步知识库文档，
  然后进入 D5 下一族（召唤/变形/物品）。
  每批沿用同一验收链。
- 本族完成后归档 change 并同步知识库文档，然后进入 D5 下一族（召唤/变形/物品）。
