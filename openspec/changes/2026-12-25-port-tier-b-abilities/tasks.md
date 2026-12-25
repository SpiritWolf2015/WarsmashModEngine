# Tasks

## 1. 前置固化（本批已完成）

- [x] 1.1 新建本 change 四件套，登记 13 个 B 级技能、共享基础设施与核心 API 前置清单，写入 design 的选点依据与分组。
- [x] 1.2 逐个核对 W3AndroidEngine 与本项目在 `CTimer` / `CBuffTimed` / `CSimulation` / `CUnit` / `CAbilitySpellBase` / `AbstractCAbilityTypeDefinition` / `CTimedCircleFogModifier` 上的 API 差异，得出「核心 API 前置优先」的决策。

## 2. 核心 API 与共享基础设施批次

- [ ] 2.1 按 design 的核心 API 前置清单分批补齐并逐批 VM 编译/单测验证；不改 20 Hz 固定步长、种子随机与渲染线程状态所有权。首批已给 `CTimer` 补 `wholeSteps` / `ceilSteps` / `exactLength` / `currentTime` 四个纯计算静态方法（含中文 Javadoc），VM `:core:compileJava` 通过；其余核心 API 待后续批次。
- [ ] 2.2 补 `CAreaTargetVisibility` / `CBuffSpellArt` / `CSpellDamageFlags` / `CStrikeRhythm` / `CIllusions` / `CUnitPriorityLoopData` 与各 `CBuff*`，按本项目规范（TAB 缩进、一文件一主体、中文注释）重写。首批已落 `CAreaTargetVisibility` 枚举（含类级与枚举值中文 Javadoc），其余待后续批次。

## 3. 技能移植批次

- [x] 3.1a `ANfd`（死亡之指）已移植：新增 `CAbilityFingerOfDeath` 与具名工厂、补 `ANfd` 注册，剥离 `Saved*` 存档耦合、把闪电名改为 `War3ID`、伤害改本项目布尔标志形式并省略魔免抗性覆写；扩展单测 `tierBFingerOfDeathResolvesToItsClass()`，VM `:core:compileJava` 编译探测通过。
- [ ] 3.1b 无重型依赖组剩余：`ANeg`(专用 definition 4 类)、`ANef`(剥离存档)、`AOmi`(需 `CIllusions`)。
- [x] 3.2a `AOvd`（巫毒狂舞）已移植：新增 `CAbilityBigBadVoodoo` / `CBuffBigBadVoodoo` / `CVoodooAreaEnum` / 具名工厂与 `AOvd` 注册；lambda 改为具名枚举器、`canBeAreaTargetedBy` 用本项目 `canBeTargetedBy` + `isHidden` 近似、去掉 W3AndroidEngine 独有的 `CPausedTickingBuff` / `isDispellable`，用新补的 `CTimer.ceilSteps` 与 `wholeSteps`；扩展单测 `tierBBigBadVoodooResolvesToItsClass()`，VM 编译探测通过。
- [ ] 3.2b `CAreaTargetVisibility` + `CBuffSpellArt` 组剩余：`AEtq` / `AHdr` / `ANab` / `ANdh` / `ANhs` / `ANst`。
- [ ] 3.3 剩余组：`ANfl` / `AUls`（`AUls` 的 switch 改 if-else）。
- [ ] 3.4 每批扩展 `CAbilityDataHeroSkillRegistrationTest` 断言具体类与 `OrderIds` 常量，并做真红核对。

## 4. 集成验收

- [ ] 4.1 每批跑 `check_java_format.py --base origin/main`、`check_openspec.py`、`python tools/check_all.py`、`./gradlew build`、`warsmash.py test --lite` 与 `warsmash.py verify --skip-build`，报告实测输出，不虚构达标结论。
- [ ] 4.2 每批本地提交并报告本地提交 hash（明确**未推送**）；全部完成后归档本 change 并同步主 specs。

## Workflow follow-up

- C 级 change 在 B 级完成后启动，需单独评估 `CHarmfulAreas` / `CCreepCastAbility` / `CUnit` 复活 API 等重型核心改动。
