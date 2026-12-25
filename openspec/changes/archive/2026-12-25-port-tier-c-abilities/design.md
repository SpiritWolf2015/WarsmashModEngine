# Design

## Context

A 级已交付并验证；B 级 change 已固化「核心 API 前置」清单。C 级 4 个技能的核心依赖（只读核对 W3AndroidEngine v0.6.163）：

| 技能 | W3AndroidEngine 实现 | 本项目缺口 |
|---|---|---|
| `AEsf` | `CAbilityStarfall`(192行) | `CSimulation.getHarmfulAreas()`、`CHarmfulAreas`(346行)、`CAreaTargetVisibility`、`CBuffSpellArt`、`CStrikeRhythm`、1 lambda + 1 嵌套类 |
| `ANrf` | `CAbilityBlizzard`(337行，三参构造带 `OrderIds.rainoffire`) | 上述 + `CBuffBreathOfFire`(93)、`CCreepCastAbility`(1289)、`SavedFormerly`、1 嵌套 + 1 lambda + 1 匿名；本项目已有同名 129 行简化版 |
| `AUdd` | `CAbilityDeathAndDecay`(138行) | `CSimulation.getHarmfulAreas()`、`CAreaTargetVisibility`、2 lambda |
| `AUan` | `CAbilityAnimateDead`(123行) | `CCreepCastAbility`(1289)、1 lambda、`CUnit` 复活系列 API（`resurrectAsAnimatedCorpse` / `markTakenBySpell` / `setInvulnerableSource` / `ANIMATED_INVULNERABLE`） |

`CHarmfulAreas` + `CSimulation.getHarmfulAreas()` 一次性解锁 `AEsf` / `ANrf` / `AUdd`；`CCreepCastAbility` 同时服务 `ANrf` / `AUan`；`CUnit` 复活 API 是 `AUan` 独有的高风险改动。

## Goals / Non-Goals

**Goals:**

- 固化 C 级 4 个技能的移植清单与核心改动评审边界，按批次补齐后再逐批接线、单测、VM 验证。
- 保持 20 Hz 锁步确定性与全部冻结门禁不变。

**Non-Goals:**

- 不在核心改动评审前逐个硬改 4 个技能；不直接覆盖本项目已有的 `CAbilityBlizzard`。
- 不移植 W3AndroidEngine 的 `save/` 存档包，不实现 `CCreepCastAbility` 的全部 1289 行行为（按实际需要抽取）。
- 不启用 `abilities_main`、不改门禁数量、CI、AOT 元数据或依赖版本线。

## Decisions

### D1 核心改动单独评审批次

`CSimulation` / `CUnit` 的改动触及 simulation 语义，先做单独批次并单独 VM 验证（编译 + 单测 + `verify --skip-build`），确认无回归后再移植依赖它的技能。这与 B 级 D1 的「核心 API 前置优先」一致。

### D2 `ANrf` 用新类而非替换 `CAbilityBlizzard`

W3AndroidEngine 用同一个 `CAbilityBlizzard` 类加三参构造（第三个参数是 order id）同时服务 `AHbz` 与 `ANrf`；本项目 `CAbilityBlizzard` 是 129 行简化版且已被 `AHbz` 注册使用。移植时新建 `CAbilityRainOfFire`（或等价具名子类），避免改动已验证的 `AHbz` 路径。

### D3 验证口径

沿用前几批 VM 同步口径，每批跑 `:core:compileJava` 编译探测 → `:core:test --tests ...` → `warsmash.py test --lite` → `./gradlew build` → `warsmash.py verify --skip-build`，本机只做静态门禁与提交。

## Risks / Trade-offs

- [改 `CSimulation` / `CUnit` 引入锁步或线程归属回归] → 单独批次 + 每批 VM 验证，只补无状态/纯计算或已有等价逻辑的 API。
- [`CCreepCastAbility` 1289 行抽取不完整] → 按 4 个技能实际调用面抽取，不做全量移植，边界如实记录。
- [近似移植与原版机制不一致] → 明确边界，不做 native 冒烟，不声称原版行为已对齐。

## Migration Plan

无数据或配置迁移。顺序：核心改动评审批次 → `CHarmfulAreas` 组(`AEsf` / `AUdd` / `ANrf`) → `AUan` 批次 → 每批本地提交并报告 hash（明确**未推送**）。

## C 级实测结论

核心改动批次把 D1 的「评审批次」落地为最小实现：`CHarmfulAreas` 只做有害区域的注册、武装、命中查询与过期清理，`Area` 拆成顶层 `CHarmfulArea`（符合 H1），不引入 W3AndroidEngine 的电脑玩家躲避 AI 与 `isRemovedFromGame` 依赖；`CSimulation` 只新增一个字段与访问器，不改既有仿真循环。因改动 `CSimulation.java`，按增量 ratchet 顺带收敛了该文件 23 条存量格式诊断（import 分组/未使用、`else` 同行、行宽、空格缩进、连续空行、孤立大括号），等价排版改写后单独整链验证无回归。

技能批次 4 个全部按近似接线落地：`ANrf` 用 `CAbilityRainOfFire extends CAbilityBlizzard` 复用已验证的波次范围伤害，未动 `AHbz`；`AEsf` 与 `AUdd` 用 `CHarmfulAreas` + 具名枚举器 + `CStrikeRhythm` 实现各自节拍的范围伤害；`AUan` 以 `enumCorpsesInRange` 收集尸体后创建同类型单位并挂定时生命 buff。D1 中「补 CUnit 复活系列 API」与「抽取 CCreepCastAbility」经评审判定超出本批边界（会改 simulation 核心语义与野怪 AI），改为在类中文 Javadoc 留痕的省略项，未改 `CUnit`。

VM 实测：17 tests / 0 failures；真红核对移除 `AEsf` 注册 → 17/1 failed，还原后绿；六模块 1176 tests / 0 failures；16 checks / 0 issues、openspec 86 passed、覆盖率 25.49% 通过。

## Architecture Principles Compliance

- **SRP**：核心改动、基础设施、技能实现分层提交，触及。
- **OCP**：以新增 API 与注册项扩展，不改既有 simulation 流程语义，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：移植类只与相邻 `CSimulation` / `CUnit` API 交互，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。
