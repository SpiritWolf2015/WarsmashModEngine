# Tasks

## 1. 前置固化（本批已完成）

- [x] 1.1 新建本 change 四件套，登记 4 个 C 级技能、核心改动清单与分批评审边界，写入 design 的依赖表与决策。
- [x] 1.2 只读核对 W3AndroidEngine 与本项目在 `CSimulation` / `CUnit` / `CHarmfulAreas` / `CCreepCastAbility` 上的差异，得出「核心改动单独评审批次」与「`ANrf` 用新类」的决策。

## 2. 核心改动评审批次

- [ ] 2.1 补 `CHarmfulAreas` + `CSimulation.getHarmfulAreas()`，单独 VM 编译/单测/整链验证，确认无锁步回归。
- [ ] 2.2 抽取 `CCreepCastAbility` 的实际调用面并补 `CUnit` 复活系列 API，单独 VM 验证。

## 3. 技能移植批次

- [ ] 3.1 `CHarmfulAreas` 组：`AEsf` / `AUdd` / `ANrf`（`ANrf` 用 `CAbilityRainOfFire`，不动 `AHbz`）。
- [ ] 3.2 `AUan` 批次。
- [ ] 3.3 每批扩展 `CAbilityDataHeroSkillRegistrationTest` 断言具体类与 `OrderIds` 常量，并做真红核对。

## 4. 集成验收

- [ ] 4.1 每批跑 `check_java_format.py --base origin/main`、`check_openspec.py`、`python tools/check_all.py`、`./gradlew build`、`warsmash.py test --lite` 与 `warsmash.py verify --skip-build`，报告实测输出，不虚构达标结论。
- [ ] 4.2 每批本地提交并报告本地提交 hash（明确**未推送**）；全部完成后归档本 change 并同步主 specs。

## Workflow follow-up

- B 级 change 完成后启动本 change 的实施批次；核心改动是本轮移植中风险最高的一级，不做 native 冒烟，不声称原版行为已对齐。
