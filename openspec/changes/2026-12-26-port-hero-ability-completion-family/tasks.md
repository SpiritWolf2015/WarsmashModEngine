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
- [ ] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 单测 / 真红真绿 /
  `test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [ ] 3.3 执行 native 冒烟：纯配置变化沿用现有 native binary（Java 未变则不必重编译），
  用 `play --mode native --loadfile` + 临时 ini 断言地图加载标记，记录日志与截图实测结果。

## 4. 第一批验收记录（VM 实测）

（待实测后补记。）

## Workflow follow-up

- 本族完成后归档 change 并同步知识库文档，然后进入 D5 最后一族「精度对齐收尾」。
