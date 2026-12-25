# Tasks

## 1. 能力类与依赖移植

- [x] 1.1 新增 4 个能力类、`CBuffRoots`、`CBuffDarkConversion`、`CTransmuteProjectileListener`（各一文件，TAB 缩进、无 lambda/switch/嵌套/匿名类），用 `check_java_format.py --base origin/main`、`check_java_hotswap_shape.py`、`check_java_size.py` 验证。
- [x] 1.2 做一次 VM `:core:compileJava` 编译探测，修正 `getRaceName` 缺失（改用 `CUnitRace.parseRace` + `CUnitType.getRace()`），实测编译成功；其余 API 差异按 design 表格吸收。
- [x] 1.3 新增 4 个具名 `AbilityConstructor` 工厂，在 `registerCodes()` 的兽族 / 暗夜 / 中立段补 `AOfs` / `AEer` / `ANdc` / `ANtm` 共 4 行注册，验证增量格式 ratchet 通过。

## 2. 单测与制品

- [x] 2.1 扩展 `CAbilityDataHeroSkillRegistrationTest`：新增 `portedTierAAbilitiesResolveToTheirClasses()`（4 个 code 到具体子类与 `OrderIds` 常量）与 `namedTierAConstructorsReturnTheirSpells()`（4 个新工厂），保留自定义 `A000` 未注册对照。
- [x] 2.2 新建本 change 四件套并 `openspec validate --strict` 严格校验通过。

## 3. 本机门禁、提交与 VM 实测

- [x] 3.1 本机 `check_java_format.py --base origin/main`（21 changed handwritten Java files / 0 errors）、`check_openspec.py`（84 items）、`check_encoding.py`、`check_doc_links.py`、`check_comment_language.py`、`check_copyright.py`、`check_java_hotswap_shape.py`、`check_java_size.py`、`check_git_boundary.py`、`check_subagent_workflow.py`、`check_native_image_config.py`、`check_script_conventions.py`、`check_ini.py`、`check_proto.py`、`check_protocol.py`、`check_commit_messages.py` 全部 0 errors；本地提交 `3889b9cf`（明确**未推送**）。
- [x] 3.2 按 VM 同步口径把本机 HEAD `3889b9cf` 同步到 Debian 13 XFCE VM：按 `git ls-files` 清单归一化 5238 / 5249 个含 CRLF 的文本文件，建最小基线 `de18a58` 并 `update-ref`。`./gradlew :core:test --tests ...CAbilityDataHeroSkillRegistrationTest` 的 JUnit 报告 `tests=12 failures=0 errors=0 skipped=0`。真红核对：VM 副本临时移除 `AEer` 注册行 → `tests=12 failures=1`，失败项为 `portedTierAAbilitiesResolveToTheirClasses()`；还原文件后 `BUILD SUCCESSFUL`。
- [x] 3.3 `python3 tools/warsmash.py test --lite`（六模块全绿，`BUILD SUCCESSFUL`）、`./gradlew build`（51 tasks，`BUILD SUCCESSFUL`）、`python3 tools/warsmash.py verify --skip-build`（`OK: coverage gate passed`，总行覆盖 30279/118806 (25.49%)）、`python3 tools/check_all.py`（16 checks / 0 issues）、`openspec validate --all --strict`（84 passed / 0 failed）。变更行门禁 `SKIP: changed-line gate has no instrumented changed lines`。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 后续按 B 级、C 级 change 继续移植；B 级需共享基础设施，C 级需评估核心 API 改动。
