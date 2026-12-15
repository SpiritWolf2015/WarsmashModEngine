# Tasks

## 1. 阈值拍板与统计口径

- [x] 1.1 报出 design D4 的行业对齐值（Sonar way New Code ≥80% / Google Level 4 changelist ≥80%）与保守备选 0.60、小改动豁免 20，结合实测锚点（相对 `60d63a58` 为 3/3 条可覆盖变更行、当前 HEAD == origin/main 为 0 条）请人拍板 `CHANGED_LINE_MIN` 与 `CHANGED_LINE_MIN_COVERABLE`；未拍板前不改版本化常量。
- [x] 1.2 在 `tools/warsmash.py` 新增版本化常量与只读统计函数：用 `git merge-base` 解析基线、`git diff --unified=0 <mergebase> -- '*.java'` 解析 `+++ b/` 与 `@@ +start,count @@`，与五个 JaCoCo XML 的 `<package>/<sourcefile>/<line nr ci mi>` 按 `<module>/src/<package>/<sourcefile>` 相交，复用 `GENERATED_COVERAGE_FILES` / `GENERATED_COVERAGE_PACKAGES` 排除生成源码；只用标准库、外部命令列表形式、中文注释与 docstring、英文诊断。验证 `python tools/checks/check_script_conventions.py`、`python tools/check_all.py` 与 `./gradlew build` 通过。

## 2. 门禁接线与诊断

- [x] 2.1 在 `cmd_coverage` 的既有汇总与 `COVERAGE_MIN` 判定之后追加变更行判定：打印英文逐文件与总的可覆盖/已覆盖变更行与比值，低于 `CHANGED_LINE_MIN` 时返回非零并点名文件与未覆盖行号；`--skip-changed-lines` 仅当次诊断绕过，`--dry-run` 不读 git 与 XML，`--min` 与 `--exclude-generated` 行为不变，门禁随 `cmd_verify` 链生效。验证 `python tools/warsmash.py coverage`、`python tools/warsmash.py verify`、`python tools/check_all.py` 与 `./gradlew build` 通过。
- [x] 2.2 实现 D3 边界：基线不可解析 / git 不可用 / 0 条可覆盖变更行 / 少于 `CHANGED_LINE_MIN_COVERABLE` 条时输出英文 `SKIP:` 且不阻断；报告缺失沿用既有 `ERROR: coverage report missing for:` 语义；核对 `COMMAND_GROUPS` 未新增子命令、未改 `check_all.py` 自动发现与 CI 步骤。验证 `python tools/warsmash.py coverage --dry-run` 与 `./gradlew build` 通过。

## 3. 边界与真红注入验证

- [x] 3.1 用「临时新增一条未覆盖的生产 Java 变更行」构造真红，确认 `ERROR:` 诊断点名文件与行号、`verify` 链停止，移除后恢复绿；再用小改动与空 diff 验证两条 `SKIP:` 分支，留痕英文诊断与行号，不放宽断言或门禁换绿。
- [x] 3.2 回归两套既有门禁：`python tools/warsmash.py coverage`、`python tools/warsmash.py coverage --exclude-generated`、`python tools/warsmash.py coverage --min 0.9`（应失败并给出英文诊断）、`./gradlew core:jacocoTestCoverageVerification --rerun` 与 `./gradlew build`，确认 `COVERAGE_MIN`、`coverageMinimums` 与手写源码视图数值均未改变。

## 4. 实测、阈值同步与文档

- [x] 4.1 记录变更行门禁在两个基线（`origin/main` 与 `60d63a58`）下的实测计数、比值与 SKIP/通过结论，以及两套既有分母的覆盖率实测（5.81% / 6.09% 行）；只报实测与相对结论，不虚构达标、不把门禁通过写成整体覆盖率达标。
- [x] 4.2 若阈值数值当次经人拍板，则同步 `tools/warsmash.py` 常量与 `docs/development/build-and-test.md` 的阈值记录并重新实测；未拍板则保持 design 标注的待拍板状态并在文档如实说明。
- [x] 4.3 更新 `docs/how-to/use-ops-script.md`（`coverage` 选项与 `verify` 链）与 `docs/development/build-and-test.md`「测试覆盖率」小节（变更行口径、SKIP 条件、两套既有门禁、CI 不自动执行该门禁的披露、四向 See also 与 `last_updated`），验证 `python tools/checks/check_doc_links.py`、`python tools/checks/check_encoding.py`、`python tools/checks/check_script_conventions.py` 与 `python tools/check_all.py` 通过。

## 5. 集成验收与本地提交

- [x] 5.1 运行 `python tools/check_all.py`、`python tools/warsmash.py check`、`python tools/warsmash.py verify`、`./gradlew build`、`openspec validate --strict add-changed-line-coverage-gate`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`，验证 16 checks 0 issues、build 成功、增量 ratchet 与提交信息门禁通过；核对 `git diff --stat` 不含 `tools/checks/`、`.github/workflows/`、AOT 元数据与依赖版本线。
- [ ] 5.2 按项目流程做本地提交并报告本地提交 hash（明确未推送），验证 `git status --short` 干净；归档前复核本 change 的 delta 与主 specs 的一致性。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
