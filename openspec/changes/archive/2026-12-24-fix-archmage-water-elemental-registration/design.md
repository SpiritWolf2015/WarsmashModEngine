# Design

## Context

动机与证据见 `proposal.md` 的 Why，需求契约见 `specs/hero-ability-registration/spec.md`。修复前的静态事实：

- `CAbilityHero.innerCheckCanUse()`（`CAbilityHero.java:175-204`）把 `abilityType == null` 当作 `useOk()` 放行，因此学习按钮亮且可点；1 级大法师默认 `skillPoints = 1`（`:34`），等级与技能点都不是原因。
- 点击后 `checkBeforeQueue()` → `learnSkill()`（`:101-119`）在 `getAbilityType()` 返回 null 时调 `showInterfaceError()` 报 `NOTEXTERN: Ability is not yet programmed, unable to learn!`（`:116-117`）；`MeleeUI.showInterfaceError()` 经黄色世界帧文字显示，`NOTEXTERN` 前缀表示该串未在本地化字符串表登记，是引擎自造的调试文本。
- `CAbilityData.getAbilityType()`（`CAbilityData.java:314-329`）从 `ObjectData` 取 `GameObject`，读 `code` SLK 标签，再用 `code` 查 `codeToAbilityTypeDefinition`。该表有三条来源：`registerCodes()` 硬编码、ability builder JSON（`core/assets/abilityBehaviors/*.json`）、JASS `RegisterAbilityStructType` 注册（`registerJassType()`）。
- `AHwe` 三条路径均未命中：硬编码注册行在 `CAbilityData.java:121-122` 被注释（`AHbz` / `AHab` / `AHmt` 同样）；`humanHeroActives.json` 只有 `AHfs` / `AHbn`；`resources/Scripts/Abilities/Human/Archmage/SummonWaterElemental.j:41` 的 `RegisterAbilityStructType('AHwe', ...)` 依赖 `abilitiesDefaults.j` 的 `abilities_main` 线程，而 `WarsmashConstants.JASS_FILE_LIST` 默认只有 `common.j` / `Blizzard.j` / `war3map.j`，默认 ini 无 `JassFileList` 覆盖，`CommonEnvironment.main()` 因此走 `reportMissingThread("abilities_main")` 跳过。
- Java 侧实现 `CAbilitySummonWaterElemental`（`abilities/skills/human/archmage/CAbilitySummonWaterElemental.java:16`）已存在，继承 `CAbilityNoTargetSpellBase`，`populateData()` 读 `UnitID` / `DataA` / buff / `Area` 字段；`CAbilitySummonOwlScout` 继承自它，已有 `CAbilityDataFactory_CAbilitySummonOwlScout` 注册先例。

修复代码（本地提交 `293d32cd`）恢复了 `registerCodes()` 中 `AHwe` 的注册，用 `CAbilityTypeDefinitionSpellBase` + 具名 `CAbilityDataFactorySummonWaterElemental implements AbilityConstructor` 代替原本注释里的 lambda 写法，并因 `check_java_format.py` 是增量 ratchet（改到哪个文件就收敛哪个文件）收敛了 `CAbilityData.java` 的 38 条存量格式诊断。本变更不再改生产 Java，只补规格制品、回归单测与 VM 实测。

## Goals / Non-Goals

**Goals:**

- 为已落地的修复补完整 change 四件套，并通过 `openspec validate --strict`。
- 增加不依赖图形上下文、正版资产与运行中 `CSimulation` 的回归单测，能对「`AHwe` 注册缺失」真红、对「注册恢复」真绿。
- 在 Debian 13 VM（重负载只在 VM 的既定口径）上编译、运行单测，用实际输出判断修复是否成功。
- 保持 20 Hz 锁步确定性、渲染线程状态所有权与全部冻结门禁不变。

**Non-Goals:**

- 不改 `CAbilityHero` / `CAbilityData` / `CSimulation` 语义，不启用 `abilities_main` 脚本注册链，不批量恢复其它被注释的英雄技能。
- 不改 16 项门禁、8 个评审维度、CI 步骤、AOT 元数据、依赖版本线或 `check_java_format.py` 的豁免清单（扩豁免需逐次人拍板）。
- 不做 native 冒烟或截图验收，不声称「对战中能召唤水元素」已实测；单测只证明注册与构造链路。

## Decisions

### D1 具名工厂而非 lambda（澄清：不是「必须用 lambda」，而是「不能用 lambda」）

`CAbilityTypeDefinitionSpellBase` 的构造参数要的是单方法接口 `AbilityConstructor`（`create(handleId, alias)`），Java 里可用 lambda 实现，具名类实现同一接口功能完全等价。项目 H2「禁止 lambda 与方法引用」（基于 Arthas retransform 只能替换方法体的热更约束）不允许 lambda，所以 `registerCodes()` 里其余技能早已改用具名顶层类 `CAbilityDataFactory_* implements AbilityConstructor`；被注释的 `AHwe` 行是改造前的遗留写法，不能原样解注释。

新文件命名为 `CAbilityDataFactorySummonWaterElemental`（PascalCase）而非 `CAbilityDataFactory_CAbilitySummonWaterElemental`：`check_java_format.py` 的 `MECHANICAL_SPLIT_TYPE` 窄豁免只覆盖 `JassNative\d+_...` / `Jass2Anon\d+`，带下划线的类名在新文件里会触发 `FMT_NAMING: type name must be PascalCase`；`_changed_java()` 明确把未跟踪的新 Java 文件纳入增量检查，绕过不了。给机械豁免扩面需人拍板，故新写手写类直接用合规命名。

### D2 单测选点：注册解析 + 工厂构造 + 未注册对照

`CAbilityData` 构造只依赖 `ObjectData` 接口，`getAbilityType()` 只依赖 `GameObject` 的 `readSLKTag("code")` 与 `codeToAbilityTypeDefinition`；`registerCodes()` 末尾的 `AbilityBuilderParserUtil.loadAbilityBuilderFiles()` 读工作目录下 `abilityBehaviors` 目录，目录不存在时 `listFiles()` 返回 null 直接跳过且异常被吞掉，不依赖磁盘资产。因此可用既有 `FixedObjectData` + `Element` + `DataTable(StringBundle.EMPTY)` 内存桩装配，复用 `AbilityDefinitionShellsContractTest` 的字段构造方式。

选三处断言形成可复现对照：

1. `getAbilityType('AHwe')` 非 null 且别名 / 代码 / 等级数固定——注册缺失时返回 null，会真红。
2. `createAbility('AHwe', handleId)` 产出 `CAbilitySummonWaterElemental`——注册缺失时 `CAbilityData.createAbility()` 回退成 `CAbilityGenericDoNothing`，会真红；同时覆盖具名工厂的接线。
3. 未注册代号（例如自定义 `A000`）返回 null / `CAbilityGenericDoNothing`——证明断言对注册表内容敏感，而非恒真；后续批次恢复其它技能注册时该对照代号保持不变。

另直接调用 `CAbilityDataFactorySummonWaterElemental.create()` 断言返回类型与 `OrderIds.waterelemental`，隔离「工厂类本身」与「注册表接线」两个失败面。测试源码放在 `core/test/`，不进 `<module>/src` 硬门禁扫描范围，但仍须通过 `check_java_format.py` 增量 ratchet 与 `check_encoding.py` / `check_comment_language.py`；一文件一主体、中文职责注释、无 lambda / switch / 嵌套类型。

### D3 VM 同步按既有口径，编译与单测只在 VM 跑

按「日常开发只在 Debian13 XFCE VM」与「dev 副本同步口径」：本机 `git archive HEAD` 导出后必须按 `git ls-files` 清单归一化 CRLF→LF（含 `gradlew`），在 VM 副本 `git init` + `git add --pathspec-from-file` + `git commit` 建本地基线，再 `git update-ref refs/remotes/origin/main HEAD`，避免 `check_encoding.py` 的 `git ls-files failed` 与格式 ratchet / 提交信息门禁全 SKIP。验证用 `python3 tools/warsmash.py test`（六模块 test）或 `:core:test --tests <类名>`、`./gradlew build`、`python3 tools/warsmash.py verify --skip-build`（check_all → openspec → coverage），只报实际输出。

## Risks / Trade-offs

- [单测误把「注册存在」当作「技能可玩」] → 只断言类型解析与对象构造，`Goals` 明确不做 native 冒烟或截图验收，不虚构对战通过结论。
- [内存 `Element` 字段不足导致 `populate()` 抛异常] → 复用 `AbilityDefinitionShellsContractTest.element()` 的字段集合（`levels` / `code` / `Targs1` / `UnitID1` / `DataA1` / `Area1` / `BuffID1`），把 `createAbility()` 的填充链跑通。
- [新增 change 触发 `check_openspec.py` 严格校验失败] → 本机先跑 `openspec validate --strict <change>`，再纳入 `check_all.py`；spec 用英文、Requirement / Scenario 结构齐全。
- [同步到 VM 后行尾 / git 基线不对导致门禁全红或全 SKIP] → 按 D3 的清单归一化与最小 git 基线执行，并在 VM 上核对 `git status` 与门禁的 PASS/SKIP 明细。
- [改 docs 破坏四向 See also 或链接] → 只在现有页追加中文说明并更新 `last_updated`，`check_doc_links.py` 校验相对链接。

## Migration Plan

无数据或配置迁移。实施顺序：四件套（1.x）→ 回归单测（2.x）→ 本机静态门禁与本地提交 → 同步 VM 并归一化 / 建基线（3.x）→ VM 编译、单测、集成验收（3.x / 4.x）→ `git diff --stat` 抽查、报告本地提交 hash 并明确**未推送** → 满足评审要求后归档并同步主 specs。回退策略：单测、制品、docs 分层提交，可分别 revert。

## VM 验收记录（2026-12-24）

按 D3 的同步口径把本机 HEAD `d618aee9` 完整同步到 Debian 13 XFCE VM，归一化 5184 / 5195 个含 CRLF 的文本文件后建最小 git 基线 `7c1b914`，`git update-ref refs/remotes/origin/main HEAD`。

- 新增单测 `./gradlew :core:test --tests ...CAbilityDataHeroSkillRegistrationTest`：`BUILD SUCCESSFUL`，JUnit `tests=4 failures=0 errors=0 skipped=0`。
- 真红核对：VM 副本临时移除 `AHwe` 注册行 → `4 tests completed, 2 failed`（`registeredHeroSkillResolvesToConstructibleAbilityType`、`registeredHeroSkillCreatesSummonWaterElementalAbility`）；还原后 `BUILD SUCCESSFUL`。这直接证明「恢复注册」是让断言转绿的原因，而非测试恒真。按 Goals 的边界，未做 native 冒烟或截图，不声称对战中召唤水元素已实测。
- 六模块 `python3 tools/warsmash.py test --lite`：1163 tests / 0 failures / 0 errors / 0 skipped（`core` 752）。
- `./gradlew build`：51 tasks，`BUILD SUCCESSFUL`。
- `python3 tools/warsmash.py verify --skip-build`：`16 checks, 0 issues`、`openspec validate --all --strict` 80 passed / 0 failed、总行覆盖 30099/118593 (25.38%)、分支 8545/47763 (17.89%)、`OK: coverage gate passed`、变更行门禁 `SKIP: changed-line gate has no instrumented changed lines`。`check_java_format` 在 VM 上因 `origin/main = HEAD` 报 SKIP，与同步口径一致；本机侧该门禁对新增测试文件为 1 changed handwritten Java files inspected / 0 errors。

## Architecture Principles Compliance

- **SRP**：注册表接线、能力构造、回归断言分别落在 `CAbilityData`、具名工厂、测试类，触及。
- **OCP**：以新增注册项与新增工厂类扩展 `codeToAbilityTypeDefinition`，不改 `getAbilityType()` / `createAbility()` 既有流程，触及。
- **LSP**：新工厂实现 `AbilityConstructor` 并返回其声明的 `CAbilitySpell` 子类，未改接口契约，触及。
- **DIP**：`CAbilityData` 依赖 `ObjectData` / `CAbilityTypeDefinition` 抽象，测试用内存桩替换，未触及（不改依赖方向）。
- **ISP**：`AbilityConstructor` 为单方法接口，不新增或拆分接口，未触及。
- **LoD**：测试只与 `CAbilityData` 公开方法及其返回类型交互，不深挖内部 `HashMap`，触及。
- **CARP**：复用既有 `FixedObjectData` / `Element` 与 `CAbilityTypeDefinitionSpellBase` 组合，不引入继承层次或新框架，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。
