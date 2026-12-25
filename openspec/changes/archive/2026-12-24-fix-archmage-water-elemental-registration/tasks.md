# Tasks

## 1. 规格制品

- [x] 1.1 新建 `fix-archmage-water-elemental-registration` 四件套：`.openspec.yaml` / proposal / design / tasks / `specs/hero-ability-registration/spec.md`（英文）；在本机用 `openspec validate --strict fix-archmage-water-elemental-registration` 与 `python tools/checks/check_openspec.py` 验证通过。
- [x] 1.2 在 design 中写清「不是必须用 lambda、而是 H2 禁止 lambda」的澄清、具名工厂的命名豁免约束、`CAbilityData` 增量格式 ratchet 收敛原因与 VM 同步口径。

## 2. 回归单测

- [x] 2.1 在 `core/test/.../simulation/data/` 新增 `CAbilityDataHeroSkillRegistrationTest.java`：用 `FixedObjectData` + `Element` + `DataTable(StringBundle.EMPTY)` 内存装配，断言 `getAbilityType('AHwe')` 的别名 / 代码 / 等级数、`createAbility('AHwe', ...)` 产出 `CAbilitySummonWaterElemental`、具名工厂返回类型与 `OrderIds.waterelemental`，并用自定义未注册代号 `A000` 作真红对照。
- [x] 2.2 核对新增测试源码通过 `check_java_format.py --base origin/main` 增量 ratchet、`check_encoding.py`、`check_comment_language.py` 与一文件一主体，验证无 lambda / switch / 嵌套类型、中文职责注释与英文断言。
- [x] 2.3 更新 `docs/development/build-and-test.md` 记录该回归单测与 VM 验收口径，维护 `last_updated` 与四向 See also，验证 `check_doc_links.py` 与 `python tools/check_all.py` 通过。

## 3. VM 同步、编译与单测实测

- [x] 3.1 把本机 HEAD（`d618aee9`）同步到 Debian 13 XFCE VM：`git archive HEAD | ssh debian13 "tar -xf - -C /srv/WarsmashModEngine"` 后按 `git ls-files` 清单归一化 5184 / 5195 个含 CRLF 的文本文件（`gradlew` 由 CRLF 变 POSIX shell script / LF），在副本 `git add --pathspec-from-file` + `git commit` 建最小基线 `7c1b914` 并 `git update-ref refs/remotes/origin/main HEAD`；`git status --short` 只剩 VM 本地的 `warsmash-linux.ini` 与 `server/CommandLog.log`，门禁不再全 SKIP。
- [x] 3.2 在 VM 上 `./gradlew :core:test --tests ...CAbilityDataHeroSkillRegistrationTest` 编译并运行新增单测：JUnit 报告 `tests=4 failures=0 errors=0 skipped=0`，四个方法全绿。`python3 tools/warsmash.py test --lite` 六模块全绿，汇总 1163 tests / 0 failures / 0 errors（`core` 752）。真红核对：在 VM 副本临时把 `AHwe` 注册行替换为注释后重跑，`4 tests completed, 2 failed`，失败的正是 `registeredHeroSkillResolvesToConstructibleAbilityType()` 与 `registeredHeroSkillCreatesSummonWaterElementalAbility()`；还原文件后再跑 `BUILD SUCCESSFUL`，证明断言对注册恢复敏感、修复确实生效。
- [x] 3.3 在 VM 上 `./gradlew build`（51 tasks，7 executed，`BUILD SUCCESSFUL`）与 `python3 tools/warsmash.py verify --skip-build`（check_all → openspec → coverage，`EXIT=0`）：`Summary: 16 checks, 0 issues`（`check_java_format` 因 VM 基线 `origin/main = HEAD` 报 SKIP，按同步口径属预期），`openspec validate --all --strict` 80 passed / 0 failed，`COVERAGE: TOTAL line 30099/118593 (25.38%), branch 8545/47763 (17.89%), minimum 5.20%` + `OK: coverage gate passed`，`changed-line gate` 为 `SKIP: changed-line gate has no instrumented changed lines`。`check_all` 单独复核同样是 16 checks / 0 issues。

## 4. 集成验收与归档

- [x] 4.1 `git diff --stat` 抽查：本 change 四件套、`core/test/.../CAbilityDataHeroSkillRegistrationTest.java` 与 `docs/development/build-and-test.md`，不含 `tools/checks/`、CI、AOT 元数据与依赖版本线。
- [x] 4.2 本地提交 `d618aee9`「补充水元素注册修复的 openspec change 与回归单测」（修复代码本身为 `293d32cd`），明确**未推送**；`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`、`check_openspec.py` 与 `check_doc_links.py` 均通过。
- [x] 4.3 归档前复核本 change 的 delta 与主 specs 一致性，VM 实测结论已写入 tasks 3.1–3.3 与 design 的验收记录段。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
