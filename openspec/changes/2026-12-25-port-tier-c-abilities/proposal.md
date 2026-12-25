# Proposal

## Why

按 A→B→C 顺序，本变更承载 C 级 4 个技能的移植规划：`AEsf`(Starfall)、`ANrf`(Rain of Fire)、`AUdd`(Death and Decay)、`AUan`(Animate Dead)。它们是 W3AndroidEngine 中依赖重型核心基础设施的实现，不能像 A 级那样在移植类内部吸收差异。

关键事实：本项目 `CSimulation` 没有 `getHarmfulAreas()`，`CUnit` 没有 `resurrectAsAnimatedCorpse` / `markTakenBySpell` / `setInvulnerableSource` / `ANIMATED_INVULNERABLE`；`CHarmfulAreas`(346行)、`CCreepCastAbility`(1289行)、`CBuffBreathOfFire`(93行)、`CAreaTargetVisibility`、`SavedFormerly` 均不存在；W3AndroidEngine 的 `CAbilityBlizzard`(337行) 是带 `OrderIds.rainoffire` 三参构造的增强版，本项目已有同名 129 行简化版。

## What Changes

- 建立 C 级 change 四件套，登记 4 个技能、核心改动清单与分批评审边界，作为 B 级完成后的实施依据。
- 后续批次按「先评估并补齐核心 API（`CHarmfulAreas` + `CSimulation.getHarmfulAreas`、`CCreepCastAbility`、`CUnit` 复活系列），再逐批移植 4 个技能」推进；`ANrf` 需替换或新建 `CAbilityRainOfFire`，不直接覆盖本项目 `CAbilityBlizzard`。
- 每个技能仍需具名工厂、一文件一主体、无 lambda/switch/匿名类，并过增量格式 ratchet 与 VM 编译/单测验证。
- 不启用 `abilities_main`、不改 16 项门禁 / 8 维度 / CI / AOT 元数据 / 依赖版本线；资产 SLK 与临时程序不入库。

## Capabilities

### New Capabilities

- `ported-tier-c-abilities`: C 级英雄技能移植的可观测契约与核心改动评审边界，以分批方式落地。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载行为契约。 -->

## Impact

- 触及 simulation / 锁步确定性：C 级必须改 `CSimulation` / `CUnit`，是本轮移植中风险最高的一级；必须保持 20 Hz 固定步长、种子随机与渲染线程状态所有权，逐批在 VM 上编译与跑单测验证。
- 支持的 War3 资产版本：选型依据为 1.27a 的 `AbilityData.slk`；不假设 1.33+ 模型格式或 Lua，ini 路径继续只用正斜杠。
- 边界：不实现 W3AndroidEngine 的 `save/` 存档包(24 文件)，不声称原版行为已对齐；不做 native 冒烟或截图验收。
- 规范约束：可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行红线、中文注释与英文运行输出、`check_java_format.py --base origin/main` 增量 ratchet、`python tools/check_all.py`、`openspec validate --strict` 与 `./gradlew build`。
