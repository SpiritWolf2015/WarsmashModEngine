# Tasks

## 1. 资产盘点与选点

- [x] 1.1 在 Debian 13 VM 上用仓库自带 `mpq` 读取器从 1.27a 的四个 MPQ 提取 `Units\AbilityData.slk` / `Units\UnitAbilities.slk` / `Units\AbilityMetaData.slk` 到 `/tmp`，按 ini 优先级合并，留痕 801 alias / 420 code / 102 heroAbilList code / 48 个无注册英雄 code；仓库内不留 SLK、脚本或临时 Java 文件。
- [x] 1.2 以 SLK 的 `UnitID1` + 数量型 `DataA1` 与 `CAbilitySummonWaterElemental.populateData()` 的字段布局为判据，从 48 个缺口中选定 `AEsv` / `ANlm` / `ANvc` / `AOwd`，并核对 `OrderIds` 的 `spiritofvengeance` / `lavamonster` / `volcano` / `ward` 常量；排除字段语义不符的其它候选。

## 2. 子类、工厂、注册行与单测

- [x] 2.1 新增 4 个 `CAbilitySummonWaterElemental` 最小子类（各一文件、只覆盖 `getBaseOrderId()`）与 4 个具名 `AbilityConstructor` 工厂，用 `check_java_format.py --base origin/main`、`check_java_hotswap_shape.py`、`check_java_size.py` 验证一文件一主体、无 lambda / switch / 嵌套类型与 import 分组有序。
- [x] 2.2 在 `CAbilityData.registerCodes()` 的兽族 / 暗夜 / 中立段补 `AOwd` / `AEsv` / `ANlm` / `ANvc` 共 4 行注册，验证增量格式 ratchet 通过。
- [x] 2.3 扩展 `CAbilityDataHeroSkillRegistrationTest`：新增 `summonFamilyRegistrationsResolveToTheirAbilities()`（4 个 code 到具体子类与 `OrderIds` 常量）与 `namedSummonConstructorsReturnTheirSpells()`（4 个新工厂），保留自定义 `A000` 未注册对照。
- [x] 2.4 新建本 change 四件套并 `openspec validate --strict` 严格校验通过。

## 3. 本机门禁、提交与 VM 实测

- [x] 3.1 本机 `check_java_format.py --base origin/main`（17 changed handwritten Java files / 0 errors）、`check_openspec.py`（82 items）、`check_encoding.py`、`check_doc_links.py`、`check_comment_language.py`、`check_copyright.py`、`check_java_hotswap_shape.py`、`check_java_size.py`、`check_git_boundary.py`、`check_subagent_workflow.py`、`check_native_image_config.py`、`check_script_conventions.py`、`check_ini.py`、`check_proto.py`、`check_protocol.py`、`check_commit_messages.py` 全部 0 errors；本地提交 `ca4f3b29`（明确**未推送**）。
- [x] 3.2 按 VM 同步口径把本机 HEAD `ca4f3b29` 同步到 Debian 13 XFCE VM：按 `git ls-files` 清单归一化 5209 / 5220 个含 CRLF 的文本文件，建最小基线 `641aee9` 并 `update-ref`。`./gradlew :core:test --tests ...CAbilityDataHeroSkillRegistrationTest` 的 JUnit 报告 `tests=8 failures=0 errors=0 skipped=0`。真红核对：VM 副本临时移除 `AOwd` 注册行 → `tests=8 failures=1`，失败项为 `summonFamilyRegistrationsResolveToTheirAbilities()`；还原文件后 `BUILD SUCCESSFUL`，证明新增断言对批次 2 的注册敏感。
- [x] 3.3 `python3 tools/warsmash.py test --lite`（六模块全绿，1167 tests / 0 failures / 0 errors，`core` 756）、`./gradlew build`（51 tasks，`BUILD SUCCESSFUL`）、`python3 tools/warsmash.py verify --skip-build`（`EXIT=0`）：`16 checks, 0 issues`、`openspec validate --all --strict` 82 passed / 0 failed、`COVERAGE: TOTAL line 30214/118639 (25.47%), branch 8545/47763 (17.89%)` + `OK: coverage gate passed`、变更行门禁 `SKIP: changed-line gate has no instrumented changed lines`。`check_java_format` 在 VM 上因 `origin/main = HEAD` 报 SKIP，与同步口径一致；仓库内无 SLK、临时 Java 或提取脚本。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 剩余 44 个英雄技能缺口按「需要新建专用 Java 实现」分批评估；不做 native 冒烟，不声称召唤行为已与原版一致。
