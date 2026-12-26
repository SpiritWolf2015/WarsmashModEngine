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
- [ ] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 单测 / 真红真绿 /
  `test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [ ] 3.3 执行 native 冒烟：纯配置变化沿用现有 native binary（Java 未变则不必重编译），
  用 `play --mode native --loadfile` + 临时 ini 断言地图加载标记，记录日志与截图实测结果。

## 4. 第一批验收记录（VM 实测）

（待实测后补记。）

## Workflow follow-up

- 本族后续批次：单位状态法术子族；每批沿用同一验收链。
- 本族完成后归档 change 并同步知识库文档，然后进入 D5 下一族（英雄技能补完）。
