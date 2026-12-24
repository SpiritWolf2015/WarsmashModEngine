# Design

## Context

上一批只恢复 `AHwe`。修复前的 `CAbilityData.registerCodes()`（`CAbilityData.java:73` 起）人类段有 9 行被注释的人族英雄技能注册，全部写作 `new CAbilityTypeDefinitionSpellBase((handleId, alias) -> new CAbilityX(...))`——这是 H2 禁 lambda 之前的遗留写法，不能原样解注释。

核对结果：

| 代号 | Java 实现 | 处置 |
|---|---|---|
| `AHhb` / `AHds` / `AHre` | `CAbilityHolyLight` / `CAbilityDivineShield` / `CAbilityResurrect` | 新具名工厂 |
| `AHbz` / `AHmt` | `CAbilityBlizzard` / `CAbilityMassTeleport` | 新具名工厂 |
| `AHtb` / `AHtc` / `AHav` | `CAbilityThunderBolt` / `CAbilityThunderClap` / `CAbilityAvatar` | `AHtb` 复用既有 `CAbilityDataFactory_CAbilityThunderBolt`，另两个新工厂 |
| `AHab` | `CAbilityBrilliance extends CAbilityAuraBase`（构造三参数，非 `CAbilitySpell`） | `auras.json` 已以 `AURA_STATS` 模板注册，不重复登记 |
| `Acoi` | `CAbilityCoupleInstant` | 已在 JSON 中，不动 |

8 个实现类分别继承 `CAbilityTargetSpellBase` / `CAbilityNoTargetSpellBase` / `CAbilityPointTargetSpellBase`，都经 `CAbilitySpellBase implements CAbilitySpell`，与 `CAbilityTypeDefinitionSpellBase` 要求的 `AbilityConstructor.create()` 返回类型一致；`populateData()` 读取的 `DataA` / `DataB` / `Area` / `BuffID` 等字段在 `HashedGameObject` 缺失时返回空串或 0，不会抛异常，因此内存 `Element` 装配可覆盖 `createAbility()` 的完整填充链。`CAbilityTypeBlizzard` 是未完成骨架（`createAbility()` 返回 null）且无对应 definition，不采用。

运行时 `desktop/build.gradle:14,36` 把 run 任务工作目录设为 `core/assets`，`CAbilityData.java:253` 的 `loadAbilityBuilderFiles()` 因此能命中 `core/assets/abilityBehaviors`，JSON 的 94 个 id 会生效；单测工作目录是 `core/`，该目录不存在，JSON 不加载，正好让单测只验证硬编码注册。

## Goals / Non-Goals

**Goals:**

- 用符合 H2 的具名工厂把 8 个人族英雄技能接回硬编码注册表，不重复登记已由 JSON 覆盖的代号。
- 扩展既有回归单测，使每个新代号都断言到具体能力类，并保留一个不会随后续批次失效的未注册对照。
- 在 Debian 13 VM 上编译、运行单测与 `verify --skip-build`，只报实测结果；保持 20 Hz 锁步确定性与全部冻结门禁不变。

**Non-Goals:**

- 不启用 `abilities_main` JASS 脚本链（其 `RegisterAbilityStructType` 会在初始化后期覆盖同名 code id，且与本批的 Java 实现路径不同，需单独批次与运行时验证）。
- 不批量补 JSON 之外的全量技能表（需要 War3 资产 SLK 清单与范围拍板）。
- 不改 `CAbilityHero` / `CAbilityData` 既有流程、门禁数量、CI、AOT 元数据或依赖版本线；不做 native 冒烟或截图验收，不声称对战中已实测这些技能可玩。

## Decisions

### D1 具名工厂，复用优先

每个技能一个顶层具名 `AbilityConstructor` 实现，命名沿用上一批建立的 PascalCase 形态 `CAbilityDataFactory<Skill>`（避免 `check_java_format.py` 的 `MECHANICAL_SPLIT_TYPE` 窄豁免只覆盖 `JassNative\d+_...` 导致的 `FMT_NAMING`）。`AHtb` 与既有 `ANfb` 共用 `CAbilityThunderBolt` 实现，直接复用 `CAbilityDataFactory_CAbilityThunderBolt`，不新增等价工厂（CARP）。

### D2 单测泛化为多代号内存装配

`abilityData()` 改为 `abilityData(String... ids)`，为每个 id 造 `Element`（`levels` / `code` / `Targs1` / `UnitID1` / `DataA1` / `Area1` / `BuffID1`）并 `put` 到 `FixedObjectData`。新增两组断言：`humanHeroSkillRegistrationsResolveToConcreteAbilities()` 用 `createAbility()` 断言 8 个具体类，`namedHumanHeroConstructorsReturnConcreteSpells()` 直接构造 7 个新工厂断言返回类型；前者若某行注册缺失会回退成 `CAbilityGenericDoNothing` 而真红，后者隔离工厂类本身与注册表接线两个失败面。未注册对照改用自定义 `A000`，保证后续批次继续恢复注册时该断言不失效。

### D3 不重复登记 JSON 已覆盖的代号

`AHab` 由 `auras.json` 的 `TEMPLATE / AURA_STATS` 注册，`Acoi` 也在 JSON 中；硬编码再登记会在 `registerCodes()` 末尾被 JSON 加载覆盖，且 `CAbilityBrilliance` 不是 `CAbilitySpell` 子类，无法用 `AbilityConstructor`。保留一行中文注释说明边界，不恢复。

### D4 验证口径

沿用上一批的 VM 同步口径（`git archive` → 按 `git ls-files` 归一化 CRLF→LF → 最小 git 基线 → `update-ref`），在 VM 上跑 `:core:test --tests ...`、`warsmash.py test --lite`、`./gradlew build` 与 `warsmash.py verify --skip-build`，本机只做静态门禁与提交。

## Risks / Trade-offs

- [恢复注册后技能仍可能因 SLK 字段或行为实现不完整而不可玩] → 单测只证明注册解析与对象构造，`Goals` 明确不做 native 冒烟，不虚构对战结论。
- [新工厂类名触发 `FMT_NAMING`] → 用 PascalCase 且一文件一主体，提交前跑 `check_java_format.py --base origin/main`。
- [`CAbilityData.java` 改动触发增量格式 ratchet 全文件检查] → 该文件上一批已收敛 38 条诊断，新增行遵守 TAB 缩进 / 120 行宽 / 注释紧贴，门禁实测为准。
- [后续批次恢复更多代号使既有对照断言失效] → 对照改用自定义 `A000`，并同步更新上一批制品与 docs 的相关措辞。

## Migration Plan

无数据或配置迁移。顺序：工厂类与注册行（1.x）→ 单测扩展与制品措辞同步（2.x）→ 本机门禁与本地提交 → VM 同步、编译、单测、整链验收（3.x）→ 报告本地提交 hash 并明确**未推送**。回退策略：工厂、注册行、单测、制品分层提交，可分别 revert。

## VM 验收记录（2026-12-24）

按 D4 的同步口径把本机 HEAD `ee22f17d` 同步到 Debian 13 XFCE VM，归一化 5196 / 5207 个含 CRLF 的文本文件后建最小 git 基线 `a2ad5e5`，`git update-ref refs/remotes/origin/main HEAD`。

- `:core:test --tests ...CAbilityDataHeroSkillRegistrationTest`：`BUILD SUCCESSFUL`，JUnit `tests=6 failures=0 errors=0 skipped=0`。
- 真红核对：VM 副本临时移除 `AHbz` 注册行 → `6 tests completed, 1 failed`（`humanHeroSkillRegistrationsResolveToConcreteAbilities`）；还原后 `BUILD SUCCESSFUL`。按 Goals 的边界，未做 native 冒烟或截图，不声称对战中这 8 个技能已实测可玩。
- 六模块 `python3 tools/warsmash.py test --lite`：1165 tests / 0 failures / 0 errors / 0 skipped（`core` 754，比上一批 +2）。
- `./gradlew build`：51 tasks，`BUILD SUCCESSFUL`。
- `python3 tools/warsmash.py verify --skip-build`：`16 checks, 0 issues`、`openspec validate --all --strict` 81 passed / 0 failed、总行覆盖 30190/118615 (25.45%)、分支 8545/47763 (17.89%)、`OK: coverage gate passed`、变更行门禁 `SKIP: changed-line gate has no instrumented changed lines`。`check_java_format` 在 VM 上因 `origin/main = HEAD` 报 SKIP；本机侧对 9 个变更手写 Java 文件为 0 errors。

## Architecture Principles Compliance

- **SRP**：每个工厂只负责构造一种能力，注册表只负责登记，测试只负责断言，触及。
- **OCP**：以新增工厂与注册项扩展，不改 `getAbilityType()` / `createAbility()` 既有流程，触及。
- **LSP**：工厂实现 `AbilityConstructor` 并返回其声明的 `CAbilitySpell` 子类，未改接口契约，触及。
- **DIP**：`CAbilityData` 依赖 `ObjectData` / `CAbilityTypeDefinition` 抽象，未触及（不改依赖方向）。
- **ISP**：不新增或拆分接口，未触及。
- **LoD**：测试只与 `CAbilityData` 公开方法及返回类型交互，触及。
- **CARP**：`AHtb` 复用既有工厂，其余复用 `CAbilityTypeDefinitionSpellBase` 与内存桩组合，不引入新框架，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。
