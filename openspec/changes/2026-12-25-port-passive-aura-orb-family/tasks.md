# Tasks

## 1. 前置固化

- [x] 1.1 新建本族 change 四件套，登记 66 个 todo 的分类（光环 1 / orb 22 / 被动 43）与「基建已存在、数据驱动优先」的策略。
- [x] 1.2 只读核对 `auras.json` 的 `AURA_STATS` 模板、`generalPassives.json` 的 `PASSIVE` 攻击监听模板、
  `CUnitAttackPreDamageListenerPriority`、`AbilityBuilderParserUtil` 的遍历加载，以及 1.27a `AbilityMetaData.slk` 的 `Idam` 行。

## 2. 第一批：物品法球攻击附带伤害

- [x] 2.1 新建 `core/assets/abilityBehaviors/orbDamageBonuses.json`，用 `PASSIVE` + `createAttackPreDamageListener` + `addBonusDamageDealt(getAbilityDataAsFloat DataA)` 为 `Idam` 行确认的物品法球 code 接线。
- [x] 2.2 扩展 `AbilityBuilderParserContractTest`，断言新文件可解析、id 集合与模板类型正确、伤害值来自数据字段而非字面量。
- [x] 2.3 跑 `warsmash.py audit-abilities --asset-codes` 记录 todo 前后变化，并同步 `docs/explanation/ability-registration.md` 的族进度。

## 3. 集成验收

- [ ] 3.1 本机跑 `check_java_format.py --base origin/main`、`check_openspec.py`、`python tools/check_all.py`，做本地提交并报告 hash（明确**未推送**）。
- [ ] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 单测 / 真红真绿 / `test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [ ] 3.3 执行 native 冒烟：纯配置变化沿用现有 native binary（Java 未变则不必重编译），用 `play --mode native --loadfile` + 临时 ini 断言地图加载标记，记录日志与截图实测结果。

## Workflow follow-up

- 本族后续批次：箭类 orb → 单位攻击附带 → 43 个被动 → `Aapl` 敌对 dot 光环；每批沿用同一验收链。
- 本族完成后归档 change 并同步知识库文档，然后进入 D5 下一族（召唤/变形/物品）。
