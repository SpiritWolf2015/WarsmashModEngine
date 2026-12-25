# Tasks

## 1. 具名工厂与注册行

- [x] 1.1 新增 7 个具名顶层 `AbilityConstructor` 工厂（`HolyLight` / `DivineShield` / `Resurrect` / `Blizzard` / `MassTeleport` / `ThunderClap` / `Avatar`），`AHtb` 复用既有 `CAbilityDataFactory_CAbilityThunderBolt`；用 `check_java_format.py --base origin/main` 验证一文件一主体、无 lambda / switch / 嵌套类型与 import 分组有序。
- [x] 1.2 在 `CAbilityData.registerCodes()` 恢复 `AHhb` / `AHds` / `AHre` / `AHbz` / `AHmt` / `AHtb` / `AHtc` / `AHav` 共 8 行注册，`AHab` 留中文注释说明由 `auras.json` 覆盖，`Acoi` 保持注释；验证增量格式 ratchet 与 `check_java_hotswap_shape.py` / `check_java_size.py` 通过。

## 2. 回归单测与制品同步

- [x] 2.1 把 `CAbilityDataHeroSkillRegistrationTest.abilityData()` 泛化为多代号内存装配，新增 `humanHeroSkillRegistrationsResolveToConcreteAbilities()`（8 个代号到具体能力类）与 `namedHumanHeroConstructorsReturnConcreteSpells()`（7 个新工厂），未注册对照改用自定义 `A000`。
- [x] 2.2 同步更新上一批 change 的 spec / design / tasks 与 `docs/development/build-and-test.md` 中「`AHbz` 仍被注释」的措辞，验证 `openspec validate --strict`、`check_doc_links.py` 与 `check_encoding.py` 通过。
- [x] 2.3 新建本 change 四件套并 `openspec validate --strict` 严格校验通过。

## 3. 本机门禁、提交与 VM 实测

- [x] 3.1 本机 `check_java_format.py --base origin/main`（9 changed handwritten Java files / 0 errors）、`check_openspec.py`（81 items）、`check_encoding.py`、`check_doc_links.py`、`check_comment_language.py`、`check_copyright.py`、`check_java_hotswap_shape.py`、`check_java_size.py`、`check_git_boundary.py`、`check_subagent_workflow.py`、`check_native_image_config.py`、`check_script_conventions.py`、`check_ini.py`、`check_proto.py`、`check_protocol.py`、`check_commit_messages.py` 全部 0 errors；本地提交 `ee22f17d`（明确**未推送**）。
- [x] 3.2 按 VM 同步口径把本机 HEAD `ee22f17d` 同步到 Debian 13 XFCE VM：按 `git ls-files` 清单归一化 5196 / 5207 个含 CRLF 的文本文件，建最小基线 `a2ad5e5` 并 `update-ref`。`./gradlew :core:test --tests ...CAbilityDataHeroSkillRegistrationTest` 的 JUnit 报告 `tests=6 failures=0 errors=0 skipped=0`。真红核对：VM 副本临时移除 `AHbz` 注册行 → `6 tests completed, 1 failed`（`humanHeroSkillRegistrationsResolveToConcreteAbilities`），还原文件后 `BUILD SUCCESSFUL`，证明新增断言对批次 1 的注册敏感。
- [x] 3.3 `python3 tools/warsmash.py test --lite`（六模块全绿，1165 tests / 0 failures / 0 errors，`core` 754）、`./gradlew build`（51 tasks，`BUILD SUCCESSFUL`）、`python3 tools/warsmash.py verify --skip-build`（`EXIT=0`）：`16 checks, 0 issues`、`openspec validate --all --strict` 81 passed / 0 failed、`COVERAGE: TOTAL line 30190/118615 (25.45%), branch 8545/47763 (17.89%)` + `OK: coverage gate passed`、变更行门禁 `SKIP: changed-line gate has no instrumented changed lines`。`check_java_format` 在 VM 上因 `origin/main = HEAD` 报 SKIP，与同步口径一致。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 后续批次：评估 `abilities_main` JASS 脚本链（其注册会覆盖同名 code id，需运行时验证）与 JSON 之外技能表的范围拍板。
