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

- [ ] 3.1 本机跑 `check_java_format.py --base origin/main`、`check_openspec.py`、
  `python tools/check_all.py`，做本地提交并报告 hash（明确**未推送**）。
- [ ] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 单测 / 真红真绿 /
  `test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [ ] 3.3 执行 native 冒烟：纯配置变化沿用现有 native binary（Java 未变则不必重编译），
  用 `play --mode native --loadfile` + 临时 ini 断言地图加载标记，记录日志与截图实测结果。

## Workflow follow-up

- 本族后续批次：变形子族 → 物品子族 → 引导/复活等复杂召唤；每批沿用同一验收链。
- 本族完成后归档 change 并同步知识库文档，然后进入 D5 下一族（引导/波次/区域）。
