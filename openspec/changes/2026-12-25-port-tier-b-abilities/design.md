# Design

## Context

A 级实测结论（本地提交 `3889b9cf` / `5a063521`）：4 个技能接线后 VM 上 `core:test` 12 tests / 0 failures、16 checks / 0 issues、openspec 84 passed，真红核对有效。A 级已证明「W3AndroidEngine 的能力类可以按本项目规范改写」，但也暴露出 API 层差异需要在移植类内吸收（如 `getRaceName` → `CUnitRace`）。

B 级逐个读源码后，发现下列**核心 API 前置**（本项目缺失，C 级同样依赖）：

| 类别 | 缺失 API | 影响的 B/C 技能 |
|---|---|---|
| `CTimer` | `wholeSteps` / `ceilSteps` / `currentTime` / `exactLength` | `ANef`、`ANrf`、`AOvd`、`AUls` 等引导计时 |
| `CBuffTimed` | `onTickHeldByPause` / `isPositive` | `ANdc`(已近似)、多个 CBuff |
| `CSimulation` | `getHarmfulAreas` / `countFood` / `unitSummoned` / `unitRepositioned` | `AEsf`、`ANrf`、`AUdd`、`AUan` |
| `CUnit` | `setHidden` / `isHidden` / `leaveOutOfUnitCount` / `setPoint` / `resurrectAsAnimatedCorpse` / `markTakenBySpell` / `setInvulnerableSource` | `ANef`、`AUan`、`ANst` |
| `CAbilitySpellBase` | `DAMAGE_FLAGS`（`CDamageFlags` 形式） | 多数伤害技能需改成 `damage(..., false, true, ...)` |
| `AbstractCAbilityTypeDefinition` | `getLightningName` | `ANfd`、`ANfl` |
| `CTimedCircleFogModifier` | 六参构造（含 detectLevels） | `AOfs`(已近似)、`ANeg` 无关 |

共享基础设施（W3AndroidEngine 新增，本项目无）：`CAreaTargetVisibility`(25行，9 个技能共用)、`CBuffSpellArt`(120行)、`CSpellDamageFlags`(15行)、`CStrikeRhythm`(36行)、`CIllusions`(62行)、`CUnitPriorityLoopData`(33行)、各 `CBuff*`(44–114行)、`CAbilityEngineeringUpgrade` 系列(191+67+44+48行)、`CAbilityAreaDetection`(87行)。

## Goals / Non-Goals

**Goals:**

- 固化 B 级 13 个技能的移植清单与核心 API 前置，按批次补齐后再逐批接线、单测、VM 验证。
- 保持 20 Hz 锁步确定性与全部冻结门禁不变。

**Non-Goals:**

- 不在核心 API 补齐前逐个硬改 13 个技能（会产生大量编译错误与语义近似）。
- 不实现 C 级的 `CHarmfulAreas`(346行) / `CCreepCastAbility`(1289行) 与 W3AndroidEngine 的 `save/` 存档包(24 文件)。
- 不启用 `abilities_main`、不改门禁数量、CI、AOT 元数据或依赖版本线。

## Decisions

### D1 核心 API 前置优先

A 级已验证「在移植类内吸收 API 差异」可行，但 B 级有 4 类以上 API 无法在类内吸收（如 `doChannelTick`/`doChannelEnd` 的 `CTimer.currentTime`、隐藏单位、复活动画）。因此顺序改为：先补核心 API 与共享基础设施（单独批次、单独 VM 验证），再批量移植技能。

### D2 13 个技能按依赖分组

- 无重型依赖、可先做：`ANeg`(专用 definition 4 类)、`ANfd`(剥离存档)、`ANef`(剥离存档但需 CUnit 隐藏 API)、`AOmi`(需 `CIllusions`)。
- 需 `CAreaTargetVisibility` + `CBuffSpellArt` 组：`AEtq`、`AHdr`、`ANab`、`ANdh`、`ANhs`、`ANst`、`AOvd`。
- 需 `Saved*` 剥离 + lambda 改写：`ANfl`、`AUls`(另有 switch 改 if-else)。

### D3 验证口径

沿用前几批 VM 同步口径，每批跑 `:core:compileJava` 编译探测 → `:core:test --tests ...` → `warsmash.py test --lite` → `./gradlew build` → `warsmash.py verify --skip-build`，本机只做静态门禁与提交。

## Risks / Trade-offs

- [补核心 API 触及 simulation 语义] → 每批单独 VM 验证，只补无状态/纯计算或已有等价逻辑的 API，不引入未播种 RNG、墙钟时间或线程调度。
- [近似移植与原版机制不一致] → 明确边界，不做 native 冒烟，不声称原版行为已对齐。
- [W3AndroidEngine 源码缩进混合空格/TAB] → 全部按 TAB 缩进重写，提交前跑 `check_java_format.py --base origin/main`。

## Migration Plan

无数据或配置迁移。顺序：核心 API 与共享基础设施批次 → 无重型依赖技能批次 → `CAreaTargetVisibility` 组批次 → 剩余批次 → 每批本地提交并报告 hash（明确**未推送**）。

## B 级收尾批实测结论

13 个 B 级技能全部接线（本地提交 `722e75cf` / `f465ec45`）。收尾 5 个的策略分两类：`ANfl` 按 W3AndroidEngine 近似完整移植，仅剥离存档、换闪电 id 与范围目标判定、把两个 lambda 拆成具名枚举器与比较器；`ANeg` 用专用 definition 四件套实现等级梯度数据，但技能替换不维护英雄已学列表、不改 `CAbility` 的 hero 标记；`ANef` / `AOmi` / `AUls` 因本项目缺单位隐藏、幻象、攻击后监听与位置重设 API，改用按 SLK 字段布局的近似接线，省略项逐类在中文 Javadoc 留痕，未触及 `CSimulation` / `CUnit` 核心语义。

VM 实测：16 tests / 0 failures；真红核对移除 `ANfl` 注册 → 16/1 failed，还原后绿；六模块 1175 tests / 0 failures；16 checks / 0 issues、openspec 86 passed、覆盖率 25.51% 通过。首轮单测因专用 definition 逐等级读 `TargsN` 而内存装配只有 `Targs1` 触发 NPE，补齐 `Targs2`/`Targs3` 后转绿——这也是「专用 definition 需要完整等级字段」的实测证据。

## Architecture Principles Compliance

- **SRP**：核心 API 补齐、基础设施、技能实现分层提交，触及。
- **OCP**：以新增 API 与注册项扩展，不改既有 simulation 流程语义，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：移植类只与相邻 `CSimulation` / `CUnit` API 交互，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。
