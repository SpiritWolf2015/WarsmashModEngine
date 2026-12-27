# Tasks

## 1. 前置固化（串行于 P2/P3/P4 完成后）

- [x] 1.1 按里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`，design 声明 code 集合（414 口径下全部已落地 code）、
  串行收尾允许的文件集合、五套机制与 art 行的读取 / 分发范围，以及矩阵 T2 的「参考项目对照」小节
  （逐条带 `openwar3/相对路径:行号` 锚），tasks 沿用里程碑 D4 验收链。
- [x] 1.2 只读复算基线：302 个配置 id 中 45 个带任意 FX / 表现类动作、
  `createLightningEffect` 只 1 个 id、`createTemporarySpellEffectOnUnit` 26 个条目、
  `createTimedBuff` 136 个（含 97 骨架），并复算届时三分台账（总和恒为 414）；
  确认 P2/P3/P4 派生清单条目均已完成，并把复核结果写进验收记录。
- [x] 1.3 只读核对 1.27a 的 buff 行 `Targetart` / `Effectart` / `Specialart`、
  `Buffart` / `Bufftip` / `Buffubertip`、`LightningEffect` 与 `UberSplatData.slk` 的字段语义，
  以及既有 `CEffectType` / `UberSplat` / `LightningEffectModel` / `BuffBarIcon` / `AbilityDataUI`
  与 `CSimulation.spawnSpellEffectOnPoint()` / `createLightning()` 的分发接缝，不凭技能名猜列。

## 2. 五套机制绑定批次

- [ ] 2.1 按 D3 分组实施 effect models、buff art、lightning、ubersplats、sound 的绑定，
  补齐 art 数据行的读取与分发；每批列出「机制 → 字段名 → 读取来源 → 分发目标 → 绑定的配置 id 数」，
  art 值从资产数据行读取、不写成字面量，并更新对应解析契约单测断言。
- [ ] 2.2 统一收敛 `PrecisionAlignedAbilitiesConfigurationTest` 与两个批次单测中因行为组变化而
  失真的跨组占位数量断言，只在本组串行阶段改，不回写行为组文件集合。
- [ ] 2.3 若需新增 Java，只做等价改写并逐文件保留版权头：满足可热更 Java 25 语法子集、
  H1/H2/H3/H4、2000 与 200 有效行红线、中文注释与英文运行输出，
  不改 20 Hz 固定步长 / `simulation.getSeededRandom()` / 渲染线程状态所有权 / 网络线程回交方式。
- [x] 2.4 每批只读统计三分计数前后变化与 FX 绑定 id 数变化，
  跑 `python tools/warsmash.py audit-abilities --asset-codes <清单>` 确认 `behavior_ids` 与 `todo` 口径不变，
  并把未完成机制的剩余边界如实写进验收记录，不虚构通过结论。

## 3. 文档与知识库

- [ ] 3.1 行为或表现变化时同步 `docs/explanation/ability-registration.md`，并把对照结论就地刷新到
  `docs/porting/openwar3/details/01-技能语义注册表与分派.md` 与
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`（编号只增不重排），保持四向 See also 与链接有效。

## 4. 集成验收

- [x] 4.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2026-12-27-ability-spell-presentation-binding --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 4.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM（`git archive HEAD` + 按 `git ls-files`
  归一化 CRLF→LF + 最小 git 基线），跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 4.3 执行 native 冒烟：本组若改生产 Java 必须重新 `nativeCompile` 后再跑，
  纯配置变化沿用现有 native binary；用
  `play --mode native --window --ini <临时 ini> --loadfile` 断言地图加载标记，记录日志与截图实测结果；
  日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 5. 验收记录（本机与 VM 实测）

### 首批 effect models 绑定（2026-12-27）

- 本机提交 `8de2055b`（三个配置文件的五个条目补 `createTemporarySpellEffectOnUnit` +
  三个解析契约单测断言），**未推送**；前置提交 `3700572a` 为第四批记录文案校正。
- 前置只读核算（1.1–1.3）：四件套已就绪且 `Milestone` 引用、code 集合、串行文件集合、
  矩阵 T2 参考对照齐备；`audit-abilities --asset-codes` 复算
  `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `ASSET rows_with_alias=410 distinct_codes=414`、`STATUS done=113 alias=304 partial=0 todo=0`，
  三分台账 `112 / 212 / 90 = 414`；302 个配置 id、里程碑权威基线 45 个 FX 绑定 id、
  `createLightningEffect` 1 个 id、`createTemporarySpellEffectOnUnit` 26 个动作、
  `createTimedBuff` 为骨架主形状，P2/P3/P4 派生清单条目均已完成并独立归档。
  接缝核对：`getFirstEffectId`（`ABCallbackGetFirstEffectId`）从 leveldata 的
  `getEffects()` 取首个 effect id，对应 `AbilityData.csv` 的 `EfctID1`；
  `Targetart` / `Effectart` / `Specialart`、`Buffart` / `Bufftip` / `Buffubertip`、
  `LightningEffect`、`UberSplatData.slk` 在 abilitybuilder 中**无**既有读取回调或分发动作，
  这是后四套机制必须新增 Java 才能接线的原因，按 D3 登记为剩余边界。
- 首批机制清单（D3 的「机制 → 字段名 → 读取来源 → 分发目标 → 绑定的配置 id 数」）：
  `effect models` → `EfctID1` → `getFirstEffectId`（读 `CAbilityTypeAbilityBuilderLevelData.getEffects()`）
  → `createTemporarySpellEffectOnUnit(target=getCastingUnit, effectType=CASTER)` → 8 个 code /
  5 个条目（`AOeq`、`ANmo`、`ANrc`+`Aclf`、`AIta`+`Afla`+`Andt`、`Aesn`），
  全部在 `onEndCasting` 末尾追加、不改既有动作顺序与 id 集合。
  候选来自 `AbilityData.csv` 的 44 个带 `EfctID1` 的 code 与 302 个配置 id 的交集，
  扣除已有表现绑定者后为 12 个；其中 `itemSimple.json` 的 `AIct`（紧凑格式且无通用
  `onEndCasting` 形状）、`precisionAlignedBatch5.json` 的 `AIfa`/`AIrv`（与 22 个无
  `EfctID1` 的骨架 id 共享条目，接线会让 `getFirstEffectId` 返回 null）、
  `dataDrivenPassives.json` 的 `Abof`（只有 `onAddAbility`，无施法结束时机）按 D6
  不机械接线，登记为共享骨架/时机边界。
- 进度尺：按本组可复算口径（动作 type 含 `Effect` / `Lightning` / `Splat` / `Sound` / `Art`）
  带表现类动作的配置 id 由 42 增至 50，表现动作出现次数 96→106，
  `createTemporarySpellEffectOnUnit` 26→31；里程碑权威基线 45 的口径差异如实保留，
  不虚构对齐结论。三分台账、`behavior_ids=305`、`todo=0` 均不变。
- 本机：`check_java_format.py --base origin/main` 检查 3 个变更 Java 文件通过、
  `check_all.py` 16 checks / 0 issues、`openspec validate <change> --strict` valid、
  `validate --all --strict` 99 passed；`docs/explanation/ability-registration.md` 新增第七节同步表现绑定口径。
- VM 全量同步：因本轮含三次归档目录移动，按 `git ls-tree -r --name-only HEAD` 与
  `git ls-files` 差集删除 22 个孤立文件并删除残留空目录，归一化 5440 个文件，
  最小 git 基线 `1439a7c`；`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 99 passed。
- 定向单测：`AreaWaveAbilitiesConfigurationTest` / `ChannelAbilitiesConfigurationTest` /
  `PrecisionAlignedAbilitiesConfigurationTest` 三个类 `--rerun-tasks` → `3 tests / 0 failures`（37s）；
  真红把 `areaWaveAbilities.json` 的一处 `getFirstEffectId` 注入为 `getFirstEffectIdX`
  → BUILD FAILED（44s），从 VM 备份还原后三个类 `--rerun-tasks` BUILD SUCCESSFUL（55s）。
  整链后全量测试报告 219 个 XML / 797 tests / 0 failures。
- 整链：`test --lite`（29s）/ `./gradlew build`（8s）/ `verify --skip-build` 全通过，
  覆盖率 TOTAL 25.65%（line 30737/119823）`OK: coverage gate passed`，changed-line 门 0/0 SKIP。
- native 冒烟：本组为纯配置变化，沿用现有 native binary（未重新 `nativeCompile`）；
  `play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m" --wait 120 --steps 8 --out /tmp/native-smoke-p5-batch1`
  → `OK: playtest log assertions passed`；一条脚本输入 WARN（`CBehaviorMove - init path`），
  与既有批次的 WARN 属同类；日志与截图不入库。
- 剩余边界（D3 五套机制）：`buff art`（`Targetart` / `Effectart` / `Specialart` 与
  `Buffart` / `Bufftip` / `Buffubertip` 的信息面板 Status 行）、`lightning`
  （`LightningEffect` 与 `createLightningEffect`，基线只 1 个 id）、
  `ubersplats`（`UberSplatData.slk`）、`sound`（`createSoundEffectOnUnit`）
  四套均未完成读取与分发，需要新增最小 Java 回调与分发接缝并重新 `nativeCompile`，
  本批不虚构其结论；知识库对照篇的结论刷新留到 P5 后续批次统一就地更新。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 / 热更语法子集与
  2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。

## 6. 回写里程碑与归档

- [ ] 6.1 归档前在 `openspec/changes/2026-12-27-ability-completion-milestone/tasks.md` 的派生清单把
  `P5 ability-spell-presentation-binding` 条目标记为完成并填本地提交 hash（明确**未推送**），
  里程碑保持活动状态直到 P6 收尾完成。
- [ ] 6.2 复核 16 项门禁 / 8 评审维度 / CI 步骤 / AOT 元数据 / 依赖版本线 / 热更语法子集与
  2000 与 200 有效行红线未改，无新增 `tools/checks/check_*.py`，共享行未越界；
  复核完成后独立归档本 change 并同步主规格。
