# Tasks

## 1. 前置固化（本批已完成）

- [x] 1.1 新建本 change 四件套，登记 13 个 B 级技能、共享基础设施与核心 API 前置清单，写入 design 的选点依据与分组。
- [x] 1.2 逐个核对 W3AndroidEngine 与本项目在 `CTimer` / `CBuffTimed` / `CSimulation` / `CUnit` / `CAbilitySpellBase` / `AbstractCAbilityTypeDefinition` / `CTimedCircleFogModifier` 上的 API 差异，得出「核心 API 前置优先」的决策。

## 2. 核心 API 与共享基础设施批次

- [x] 2.1 按 design 的核心 API 前置清单分批补齐并逐批 VM 编译/单测验证；不改 20 Hz 固定步长、种子随机与渲染线程状态所有权。首批已给 `CTimer` 补 `wholeSteps` / `ceilSteps` / `exactLength` / `currentTime` 四个纯计算静态方法（含中文 Javadoc），VM `:core:compileJava` 通过。收尾批对 `getHarmfulAreas` / 隐藏单位 / 幻象 / 攻击后监听等重型 API 采用「近似接线绕开」而非改核心类，未触及 simulation 语义；这些仍列为 C 级前置。
- [x] 2.2 首批已落 `CAreaTargetVisibility` 枚举与 `CBuffSpellArt`（按本项目 `CBuff` / `CAbility` 接口签名改写，含中文 Javadoc），并给 `CBuff` 接口补 `onTickHeldByPause` / `isPositive` / `isDispellable` 三个 default 方法、`CBuffTimed` 覆盖暂停补偿；VM `:core:compileJava` 通过。`CSpellDamageFlags` / `CStrikeRhythm` / `CIllusions` / `CUnitPriorityLoopData` 与其余 `CBuff*` 因收尾批改用近似接线而未移植，留作 C 级或后续完整实现批次的前置。

## 3. 技能移植批次

- [x] 3.1a `ANfd`（死亡之指）已移植：新增 `CAbilityFingerOfDeath` 与具名工厂、补 `ANfd` 注册，剥离 `Saved*` 存档耦合、把闪电名改为 `War3ID`、伤害改本项目布尔标志形式并省略魔免抗性覆写；扩展单测 `tierBFingerOfDeathResolvesToItsClass()`，VM `:core:compileJava` 编译探测通过。
- [x] 3.1b `ANeg` / `ANef` / `AOmi` 已移植：`ANeg` 补 `CAbilityTypeDefinitionEngineeringUpgrade` / `CAbilityTypeEngineeringUpgrade` / `CAbilityTypeEngineeringUpgradeLevelData` / `CAbilityEngineeringUpgrade` 四个类，注册用专用 definition；技能替换不维护英雄已学列表、不迁移英雄标记，后加入技能不自动替换，`resolve` / `onAbilityAdded` 保留为静态方法供后续接线。`ANef` 近似召唤三个元素精灵并挂 `CBuffTimedLife`，省略施法者隐藏与归位；`AOmi` 近似创建同类型镜像单位并挂 `CBuffTimedLife`，省略幻象属性/技能/物品复制与投射物。省略项均在类中文 Javadoc 留痕。
- [x] 3.2a `AOvd`（巫毒狂舞）已移植：新增 `CAbilityBigBadVoodoo` / `CBuffBigBadVoodoo` / `CVoodooAreaEnum` / 具名工厂与 `AOvd` 注册；lambda 改为具名枚举器、`canBeAreaTargetedBy` 用本项目 `canBeTargetedBy` + `isHidden` 近似、去掉 W3AndroidEngine 独有的 `CPausedTickingBuff` / `isDispellable`，用新补的 `CTimer.ceilSteps` 与 `wholeSteps`；扩展单测 `tierBBigBadVoodooResolvesToItsClass()`，VM 编译探测通过。
- [x] 3.2b `CAreaTargetVisibility` 组 6 个技能已批量接线：`AEtq` / `AHdr` / `ANab` / `ANdh` / `ANhs` / `ANst`，共用 `CAreaSpellEffectEnum` 范围结算器，各一个能力类与具名工厂、6 行注册、单测 `tierBAreaGroupResolvesToTheirClasses()`；均为按 SLK 字段布局的近似移植，省略的机制在各类中文 Javadoc 中留痕。
- [x] 3.3 `ANfl` / `AUls` 已移植：`ANfl` 从 W3AndroidEngine 近似完整移植，剥离 `Saved*` 存档耦合、闪电名改 `getLightningId` 的 `War3ID`、`canBeAreaTargetedBy` 用本项目非指向性目标判定近似，两个 lambda 分别拆为具名 `CForkedLightningTargetCollector` 与 `CForkedLightningDistanceComparator`；`AUls` 以引导期间按 `DataB` 间隔的范围波次伤害与 `DataD` 系数回传治疗近似，省略蝗虫单位、逐口撕咬、攻击后监听与 switch 状态机，改为具名 `CLocustSwarmWaveEnum`。省略项均在类中文 Javadoc 留痕。
- [x] 3.4 每批扩展 `CAbilityDataHeroSkillRegistrationTest` 断言具体类与 `OrderIds` 常量，并做真红核对。收尾批新增 `tierBRemainingAbilitiesResolveToTheirClasses()`，断言 5 个 code 对应的具体类、`ANeg` 的专用能力类型与 4 个 `OrderIds` 常量；单测装配补 `Targs2` / `Targs3`，使专用 definition 能被内存对象数据驱动。

## 4. 集成验收

- [x] 4.1 每批跑 `check_java_format.py --base origin/main`、`check_openspec.py`、`python tools/check_all.py`、`./gradlew build`、`warsmash.py test --lite` 与 `warsmash.py verify --skip-build`，报告实测输出，不虚构达标结论。
- [x] 4.2 每批本地提交并报告本地提交 hash（明确**未推送**）；全部完成后归档本 change 并同步主 specs。

## 5. 收尾批验收记录（VM 实测）

- `git archive HEAD` 同步到 Debian 13 XFCE VM，按 5295 个 `git ls-files` 清单归一化 5284 个 CRLF 文件，建最小 git 基线并 `update-ref`。
- `:core:test --tests ...CAbilityDataHeroSkillRegistrationTest`：`tests=16 failures=0 errors=0 skipped=0`；首轮因专用 definition 读 `Targs2`/`Targs3` 为 null 触发 NPE，补齐单测装配后转绿。
- 真红核对：临时移除 `ANfl` 注册行 → `16 tests / 1 failed`，失败项正是 `tierBRemainingAbilitiesResolveToTheirClasses`；还原后 `BUILD SUCCESSFUL`。
- `warsmash.py test --lite` 六模块合计 `1175 tests / 0 failures`（core 764）；`./gradlew build` 与 `warsmash.py verify --skip-build` 均成功；`check_all.py` 16 checks / 0 issues，`openspec validate --strict` 86 passed，覆盖率 25.51% `OK: coverage gate passed`，变更行门禁 `SKIP: changed-line gate has no instrumented changed lines`。
- 13 个 B 级技能全部接线，`CAbilityData` 生效硬编码注册达 105 个；`check_java_format.py --base origin/main` 17 changed files / 0 errors。
- 本地提交 `722e75cf`（5 个技能 + 单测 + tasks）、`f465ec45`（单测装配修复），**均未推送**。

## Workflow follow-up

- C 级 change 在 B 级完成后启动，需单独评估 `CHarmfulAreas` / `CCreepCastAbility` / `CUnit` 复活 API 等重型核心改动。
