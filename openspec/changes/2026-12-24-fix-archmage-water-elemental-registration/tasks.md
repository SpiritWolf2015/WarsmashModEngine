# Tasks

## 1. 规格制品

- [x] 1.1 新建 `fix-archmage-water-elemental-registration` 四件套：`.openspec.yaml` / proposal / design / tasks / `specs/hero-ability-registration/spec.md`（英文）；在本机用 `openspec validate --strict fix-archmage-water-elemental-registration` 与 `python tools/checks/check_openspec.py` 验证通过。
- [x] 1.2 在 design 中写清「不是必须用 lambda、而是 H2 禁止 lambda」的澄清、具名工厂的命名豁免约束、`CAbilityData` 增量格式 ratchet 收敛原因与 VM 同步口径。

## 2. 回归单测

- [x] 2.1 在 `core/test/.../simulation/data/` 新增 `CAbilityDataHeroSkillRegistrationTest.java`：用 `FixedObjectData` + `Element` + `DataTable(StringBundle.EMPTY)` 内存装配，断言 `getAbilityType('AHwe')` 的别名 / 代码 / 等级数、`createAbility('AHwe', ...)` 产出 `CAbilitySummonWaterElemental`、具名工厂返回类型与 `OrderIds.waterelemental`，并用未注册代号 `AHbz` 作真红对照。
- [x] 2.2 核对新增测试源码通过 `check_java_format.py --base origin/main` 增量 ratchet、`check_encoding.py`、`check_comment_language.py` 与一文件一主体，验证无 lambda / switch / 嵌套类型、中文职责注释与英文断言。
- [x] 2.3 更新 `docs/development/build-and-test.md` 记录该回归单测与 VM 验收口径，维护 `last_updated` 与四向 See also，验证 `check_doc_links.py` 与 `python tools/check_all.py` 通过。

## 3. VM 同步、编译与单测实测

- [ ] 3.1 把本机 HEAD 同步到 Debian 13 XFCE VM：按 `git ls-files` 清单归一化 CRLF→LF（含 `gradlew`），在副本建最小 git 基线并 `git update-ref refs/remotes/origin/main HEAD`，核对 `git status` 与门禁不再全 SKIP。
- [ ] 3.2 在 VM 上编译并运行新增单测（`python3 tools/warsmash.py test` 或 `:core:test --tests CAbilityDataHeroSkillRegistrationTest`），记录实际测试报告与通过 / 失败条数；另行核对「注册缺失会真红」的对照断言有效。
- [ ] 3.3 在 VM 上跑 `./gradlew build` 与 `python3 tools/warsmash.py verify --skip-build`（check_all → openspec → coverage），报告 16 项门禁、`openspec validate --strict` 与覆盖率的实测输出，不虚构达标结论。

## 4. 集成验收与归档

- [ ] 4.1 用 `git diff --stat` 抽查改动范围只含本 change 四件套、`core/test/` 新增测试与 `docs/development/build-and-test.md`，不含 `tools/checks/`、CI、AOT 元数据与依赖版本线。
- [ ] 4.2 按项目流程做本地提交并报告本地提交 hash（明确**未推送**），验证 `check_java_format.py --base`、`check_commit_messages.py --base` 与 `git status --short` 干净。
- [ ] 4.3 归档前复核本 change 的 delta 与主 specs 一致性，VM 实测结论写入 tasks / design 的验收记录。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
