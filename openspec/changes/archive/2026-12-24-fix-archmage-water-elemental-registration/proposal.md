# Proposal

## Why

2026-12-24 对战实测：人族 1 级大法师点击「召唤水元素」学习按钮后弹出黄色英文警告 `NOTEXTERN: Ability is not yet programmed, unable to learn!`，技能点未消耗、技能未学会。静态定位到 `CAbilityHero.learnSkill()` 在 `CAbilityData.getAbilityType('AHwe')` 返回 null 时走 else 分支报该 NOTEXTERN 串；`CAbilityData.registerCodes()` 里 `AHwe` 的注册行被注释，ability builder JSON 与 JASS 能力脚本注册链也均未覆盖 `AHwe`，而 Java 侧 `CAbilitySummonWaterElemental` 已存在，属「实现存在但未接线」。

修复代码已由本地提交 `293d32cd` 落地（恢复注册 + 新增具名 `AbilityConstructor` 工厂 + 收敛 `CAbilityData.java` 的增量格式诊断），但当时按「直接修 bug 并逐个提交」的口径未建 change 四件套、未补回归单测，也未在 Debian 13 VM 上编译与实测。本变更补齐规格制品与单测，并在 VM 上编译、运行单测，用可复现的断言验证修复确实生效。

## What Changes

- 新建 `fix-archmage-water-elemental-registration` change 四件套（proposal / design / tasks / `specs/hero-ability-registration/spec.md`，后者为英文），用 `openspec validate --strict` 严格校验。
- 在 `core/test/` 下新增针对 `AHwe` 能力类型注册与具名工厂的回归单测，复用既有 `FixedObjectData` / `Element` / `DataTable` 内存装配，不依赖图形上下文、正版资产或运行中的 `CSimulation`。
- 更新 `docs/development/build-and-test.md` 记录该回归单测与 VM 验收口径，维护 `last_updated` 与四向 See also。
- 在 Debian 13 XFCE VM 上同步本机 HEAD、编译并运行 `core:test`，核对「注册缺失会失败、注册恢复后通过」的断言，只报实测结果。
- 不改 `CAbilityHero` / `CSimulation` 语义、不改 20 Hz 锁步确定性、不改 16 项门禁数量与 8 个评审维度、不改依赖版本线、不改 AOT 元数据与 CI 步骤；不引入新框架或新依赖。

## Capabilities

### New Capabilities

- `hero-ability-registration`: 英雄技能代号经 `CAbilityData.registerCodes()` 解析为可构造的 `CAbilityType`、并由具名 `AbilityConstructor` 产出对应 `CAbility` 的可观测契约，含「未注册代号返回空能力」的对照行为与回归测试口径。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载行为契约。 -->

## Impact

- 触及 simulation / 锁步确定性：能力类型注册表与英雄技能学习走 `CSimulation`，但本变更只新增注册项与测试源码，不往既有 simulation 类新增方法体、不改 20 Hz 固定步长、随机数仍用 `simulation.getSeededRandom()`、游戏状态仍只在渲染线程访问，确定性不受影响。
- 支持的 War3 资产版本：验收覆盖 1.27a（BLP/MPQ，`MaxPlayers=16`），`AHwe` 是 1.22–1.32.10 共有的人族英雄技能代号；不假设 1.33+ 模型格式或 Lua，ini 路径继续只用正斜杠。
- 代码范围：`core/src/.../simulation/data/CAbilityData.java`（已提交）、`core/src/.../simulation/data/CAbilityDataFactorySummonWaterElemental.java`（已提交）、`core/test/.../simulation/data/CAbilityDataHeroSkillRegistrationTest.java`（本变更新增）、本 change 四件套与 `docs/development/build-and-test.md`。
- 规范约束：可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行红线、中文注释与英文运行输出、`check_java_format.py --base origin/main` 增量 ratchet、`python tools/check_all.py`、`openspec validate --strict` 与 `./gradlew build`；新增 `.java` 一律一文件一主体。
