# Tasks

## 1. Gradle 覆盖率报告与门禁接线

- [x] 1.1 在根 `build.gradle` 的 `ext` 增加 `jacocoVersion = '0.8.16'`，在 `allprojects` 的 `plugins.withId('java')` 内应用内置 `jacoco` 插件并显式设置 `toolVersion`；配置 `jacocoTestReport` 只输出 XML、配置 `jacocoTestCoverageVerification` 按模块设 `LINE / COVEREDRATIO` 下限（core 0.025、shared 0.055、server 0.25、jassparser 0.025、fdfparser 0.010），并让 `check` 依赖两者。验证 `./gradlew build` 成功、5 个模块的 XML 报告存在且含非零 covered 行、desktop 无测试时报告 SKIPPED 不报错，且 `python tools/checks/check_native_image_config.py`、`python tools/check_all.py` 仍为 16 项检查 / 0 issues、8 维度与冻结标记不变。
- [x] 1.2 真红注入：临时把 core 下限调到高于实测 2.70%，验证 `./gradlew build` 因 coverage verification 失败并给出英文诊断点名该模块；恢复下限后重新构建为绿，核对 `git diff --stat` 不含 `tools/checks/`、`.github/workflows/`、`check_all.py` 的改动。

## 2. 一站式运维入口的覆盖率命令

- [x] 2.1 在 `tools/warsmash.py` 新增 `coverage` 子命令：用 `gradle_action` 触发 `jacocoTestReport`，用标准库 `xml.etree.ElementTree` 读取 5 个 `<module>/build/reports/jacoco/test/jacocoTestReport.xml` 的 counter，输出英文的逐模块与汇总行/分支 `covered/total` 与百分比，断言总行覆盖率不低于版本化常量 `COVERAGE_MIN = 0.030`，违反则 `ERROR:` 诊断并非零退出；提供 `--min` 仅用于诊断注入；把 `coverage` 加入 `verify` 的 steps 与 `COMMAND_GROUPS` 的 checks 组。验证 `python tools/warsmash.py coverage`、`python tools/warsmash.py commands` 与 `python tools/warsmash.py verify` 通过，运行输出英文、注释与 docstring 中文、仅用标准库。
- [x] 2.2 真红 / 真绿注入：`python tools/warsmash.py coverage --min 0.9` 应失败并给出英文诊断，默认下限恢复绿；验证 `python tools/checks/check_comment_language.py`、`python tools/checks/check_encoding.py` 与 `python tools/checks/check_script_conventions.py` 通过。

## 3. 中文文档与许可登记

- [x] 3.1 在 `docs/development/build-and-test.md` 增「测试覆盖率」小节：记录 `python tools/warsmash.py coverage`、`./gradlew build` 自动门禁、XML 报告路径、分母含 ANTLR / protoc 生成源码的口径、首次实测基线 3.57%（4061/113616）与 ratchet 下限 0.030，明确门禁通过不代表覆盖率达标；更新 `last_updated`。
- [x] 3.2 在 `docs/how-to/use-ops-script.md` 的命令速查补 `coverage` 并更新 `last_updated`；在 `docs/development/licensing.md` 的依赖许可表登记 JaCoCo 0.8.16（EPL-2.0，构建期工具，不进入分发产物，与 ADR 0003 构建期元数据源口径一致）。验证四向 See also 有效、`python tools/checks/check_doc_links.py` 与 `python tools/check_all.py` 通过。

## 4. 集成验收

- [x] 4.1 运行 `python tools/check_all.py`、`python tools/warsmash.py check`、`python tools/warsmash.py verify`、`./gradlew build`、`openspec validate --strict add-jacoco-coverage-gate`、`python tools/checks/check_java_format.py --base origin/main`，验证 16 checks 0 issues、build 成功、增量 ratchet 通过，且 `git diff --stat` 不含 `tools/checks/`、`.github/workflows/`、`openspec/specs/`、`tools/check_all.py` 的改动。
- [x] 4.2 核对覆盖率报告不入库（`git status --short` 只含预期改动）、复核 design D3 的阈值数值与实测基线一致，并在文档中如实记录实测值与相对结论，不虚构覆盖率提升。

## 5. 本地提交

- [ ] 5.1 按项目流程做本地提交并报告本地提交 hash（明确未推送），验证提交信息含中文、`python tools/checks/check_commit_messages.py --base origin/main` 增量通过、`git status --short` 干净。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
