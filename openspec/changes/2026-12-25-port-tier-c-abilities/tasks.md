# Tasks

## 1. 前置固化（本批已完成）

- [x] 1.1 新建本 change 四件套，登记 4 个 C 级技能、核心改动清单与分批评审边界，写入 design 的依赖表与决策。
- [x] 1.2 只读核对 W3AndroidEngine 与本项目在 `CSimulation` / `CUnit` / `CHarmfulAreas` / `CCreepCastAbility` 上的差异，得出「核心改动单独评审批次」与「`ANrf` 用新类」的决策。

## 2. 核心改动评审批次

- [x] 2.1 新增 `CHarmfulArea` / `CHarmfulAreas`（只做注册、武装、命中查询与过期清理，不实现电脑玩家走出区域 AI，避免改 `CUnitUpdate` 等核心流程），`CSimulation` 加字段与 `getHarmfulAreas()` 访问器，另补纯计算工具 `CStrikeRhythm`；因改动 `CSimulation.java` 触发增量 ratchet，同步收敛其 23 条存量格式诊断。单独提交并单独跑 VM 编译/单测/整链，确认无锁步回归（16 checks / 0 issues、openspec 86 passed、覆盖率 25.50%）。
- [x] 2.2 评审批次结论：抽取 `CCreepCastAbility` 的 1289 行野怪施法系统与补 `CUnit` 复活系列 API 都要改 simulation 核心语义，超出本批边界；改为「近似接线绕开」——`ANrf` 复用本项目已有 `CAbilityBlizzard` 的具名子类，`AUan` 以 `enumCorpsesInRange` + `createUnitSimple` 创建同类型单位，只保留尸体收集与定时生命 buff。省略项在各能力类中文 Javadoc 留痕，不改 `CUnit`。

## 3. 技能移植批次

- [x] 3.1 `AEsf` / `AUdd` / `ANrf` 已移植：`CAbilityStarfall`（按单位各自节拍的打击，`CStarfallAreaEnum` / `CStarfallStrike` / `CStrikeRhythm`）、`CAbilityDeathAndDecay`（按时钟扣最大生命比例并清树，`CDeathAndDecayAreaEnum` / `CDeathAndDecayTreeEnum`）、`CAbilityRainOfFire`（继承 `CAbilityBlizzard` 仅覆盖 order id，不动 `AHbz`）。lambda 全部拆为具名枚举器，嵌套类拆为独立文件，存档字段与野怪施法接口未引入。
- [x] 3.2 `AUan` 已移植：`CAbilityAnimateDead` + `CAnimateDeadCorpseEnum`，保留物品形态无尸体时的命令错误提示；复活、改归属、无敌来源与野怪自动施法钩子省略并在类注释留痕。
- [x] 3.3 新增 `tierCAbilitiesResolveToTheirClasses()`，断言 4 个 code 对应的具体类与 `starfall` / `deathanddecay` / `rainoffire` / `animatedead` 四个 `OrderIds` 常量；真红核对见验收记录。

## 4. 集成验收

- [x] 4.1 核心批次与技能批次各自跑过 `check_java_format.py --base origin/main`、`check_openspec.py`、`python tools/check_all.py`、`./gradlew build`、`warsmash.py test --lite` 与 `warsmash.py verify --skip-build`，实测输出见下方验收记录，不虚构达标结论。
- [ ] 4.2 每批本地提交并报告本地提交 hash（明确**未推送**）；全部完成后归档本 change 并同步主 specs。


## 5. 验收记录（VM 实测）

- 核心批次（`eb2e564d`）与技能批次（`a0198dc4`）各自按 `git archive HEAD` 同步到 Debian 13 XFCE VM，按 `git ls-files` 清单归一化 CRLF→LF 并建最小 git 基线、更新 `origin/main`。
- 核心批次单独整链：`:core:compileJava`、`:core:test`、`warsmash.py test --lite`、`./gradlew build`、`verify --skip-build` 均通过；16 checks / 0 issues、openspec 86 passed、覆盖率 25.50% `OK: coverage gate passed`，确认 `CSimulation` 收敛与新增字段无锁步回归。
- 技能批次：`:core:test --tests ...CAbilityDataHeroSkillRegistrationTest` → `17 tests / 0 failures / 0 errors`；真红核对移除 `AEsf` 注册 → `17/1 failed`，失败项正是 `tierCAbilitiesResolveToTheirClasses`，还原后绿。
- 技能批次整链：`warsmash.py test --lite` 六模块 `1176 tests / 0 failures`（core 765）、`./gradlew build`、`verify --skip-build` 全通过；16 checks / 0 issues、openspec 86 passed、覆盖率 25.49% `OK: coverage gate passed`，变更行门禁 `SKIP: changed-line gate has no instrumented changed lines`。
- `CAbilityData` 生效硬编码注册达 109；`check_java_format.py --base origin/main` 19 changed files / 0 errors。
- 本地提交 `eb2e564d`（核心批次）、`a0198dc4`（技能批次），**均未推送**。归档仍需单独的 sync 确认，本批未执行。

## Workflow follow-up

- B 级 change 完成后启动本 change 的实施批次；核心改动是本轮移植中风险最高的一级，不做 native 冒烟，不声称原版行为已对齐。
