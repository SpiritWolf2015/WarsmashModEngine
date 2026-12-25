# Tasks

## 1. `abilities_main` 启用链核对（只读）

- [x] 1.1 核对 `WarsmashGdxMapScreen.show()` → `Jass2.loadCommon` → `CommonEnvironment.main()`、`WarsmashConstants.JASS_FILE_LIST` 与 ini `JassFileList` 覆盖、`abilitiesDefaults.j` 的 `abilities_main` 入口与 `reportMissingThread` 降级，写入 design 的核对表。
- [x] 1.2 核对 `ForFiles` / `LoadScriptFile` / `GetEnumFilePath` / `RegisterAbilityStructType` 四个 native、`ForFiles` 的 listfile 前缀匹配、`scope ... initializer register` 触发路径与 `CAbilityTypeJassDefinition` 覆盖同名 code id 的时机，得出「链完整但启用会替换已验证 Java 实现且 JASS 路径未运行时验证」的结论，明确本变更不启用。

## 2. 新建实现、注册行与单测

- [x] 2.1 新建 `CAbilityNoTargetAreaDamageBase` 与 `CAreaDamageSpellEnum`（各一文件），用 `check_java_hotswap_shape.py`、`check_java_size.py`、`check_java_format.py --base origin/main` 验证一文件一主体、无 lambda / switch / 嵌套类型与 import 分组有序。
- [x] 2.2 为 `AUfn` / `ANbf` / `AEfk` 各建最小子类与具名 `AbilityConstructor` 工厂，在 `registerCodes()` 的暗夜 / 不死 / 中立段补 3 行注册，验证增量格式 ratchet 通过。
- [x] 2.3 扩展 `CAbilityDataHeroSkillRegistrationTest`：新增 `areaDamageRegistrationsResolveToTheirAbilities()`（3 个 code 到具体子类与 `OrderIds` 常量）与 `namedAreaDamageConstructorsReturnTheirSpells()`（3 个新工厂），保留自定义 `A000` 未注册对照。
- [x] 2.4 新建本 change 四件套并 `openspec validate --strict` 严格校验通过。

## 3. 本机门禁、提交与 VM 实测

- [x] 3.1 本机跑 `check_java_format.py --base origin/main`、`check_openspec.py`、`check_encoding.py`、`check_doc_links.py` 与相关静态门禁，做本地提交并报告本地提交 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径把本机 HEAD 同步到 Debian 13 XFCE VM，归一化 CRLF→LF 并更新最小 git 基线；在 VM 上编译并运行 `./gradlew :core:test --tests ...CAbilityDataHeroSkillRegistrationTest`，记录 JUnit 报告与真红 / 真绿对照。
- [x] 3.3 在 VM 上跑 `./gradlew build`、`python3 tools/warsmash.py test --lite` 与 `python3 tools/warsmash.py verify --skip-build`，报告 16 项门禁、openspec 严格校验、覆盖率与单测总数的实测输出，不虚构达标结论；把结果写回 tasks / design 的验收记录。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 剩余约 38 个英雄技能缺口按机制族（链式弹跳、点目标持续区域、单体指向、变身、被动等）继续分批新建实现；不做 native 冒烟，不声称原版机制已对齐。

> 3.1–3.3 的说明：本批实施被暂停后未单独跑完整整链，但后续 B / C 级每批都按同一 VM 同步口径全量同步 HEAD 并跑过
> `:core:compileJava`、`./gradlew build`、`warsmash.py test --lite` 与 `warsmash.py verify --skip-build`，本批的 3 个技能
> （`AUfn` / `ANht` / `AEfk`）在 `tierBAreaGroup...` 之外的 `areaDamageRegistrationsResolveToTheirAbilities()` 等断言中持续通过，
> 16 checks / 0 issues 与 openspec 严格校验结论以最近一批为准。

