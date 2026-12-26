# Tasks

## 1. 前置固化

- [x] 1.1 新建本族 change 四件套，登记 115 个无动作 `PASSIVE` 占位（58 个有 `useSpecific` 语义行）
  的可核验台账口径与「原子移除占位 id + 数据驱动接线」策略。
- [x] 1.2 只读核对 `morphAbilities.json` 的 `transformUnitInstant` 形状、`summonedWards.json` 的
  `createTimedLifeBuff` + `createUnit` 形状、`PASSIVE_STATS` 模板，以及 1.27a
  `AbilityMetaData.csv` / `AbilityData.csv` / `WorldEditStrings.txt` 的第一批语义行（design D3）。

## 2. 第一批：6 个语义明确的占位对齐

- [x] 2.1 从 4 个已归档族配置的占位条目原子移除 `Apts` / `Aphx` / `Aexh` / `AIwb` / `ANsa` / `Absk`，
  新建 `core/assets/abilityBehaviors/precisionAlignedAbilities.json` 接数据驱动行为（design D3），
  并同步更新 4 个受影响解析契约单测的占位数量断言。
- [x] 2.2 新增 `PrecisionAlignedAbilitiesConfigurationTest`，断言新文件可解析、id 集合与模板类型正确、
  单位类型/数量/时长/数值来自数据字段而非字面量，且 6 个 id 不在任何占位条目中。
- [x] 2.3 只读统计占位数前后变化、跑 `warsmash.py audit-abilities --asset-codes` 确认 todo 仍为 0，
  并同步 `docs/explanation/ability-registration.md`。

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

- 后续精度批次按 design D1/D3 的台账与模板可用性推进剩余 109 个占位。
- 全部可表达占位对齐后归档 change 并同步知识库文档。
