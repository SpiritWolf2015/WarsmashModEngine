# Tasks

## 1. 只读基线

- [x] 1.1 只读核实并留痕：`check_java_format.py` 的 `METHOD_DECL` / `_naming_issues` / `_self_test` 现状、`JassNative706_SelectHeroSkill.java:272` 的 `new War3ID(skill)` 产生 `FMT_NAMING: method name must be camelCase: War3ID`、706 文件 250 条诊断分布（243 / 6 / 1）、`MECHANICAL_SPLIT_TYPE` 只覆盖类名、`War3ID` 无等价静态工厂；验证诊断输出、源码行与 `git status --porcelain` 无意外改动
- [x] 1.2 只读核实前次窄豁免先例 `2026-12-09-allow-jass-native-underscore-type-names` 的 design D2/D3/D4、`check_native_image_config.py` 的 `FROZEN_CHECKS` 与 `_frozen_diff_errors` 基线、`CODEBUDDY.md:136` 与 `docs/development/java-code-format.md:42-46` 的现有表述；验证 `openspec validate --all --strict --no-interactive` 实际 items passed 值、`python tools/check_all.py` 16 / 0 与 161 native image items / 29 self-test cases 可检索

## 2. 门禁豁免与自测原子步

- [x] 2.1 在 `tools/checks/check_java_format.py` 的 `_naming_issues` 中，对 `METHOD_DECL` 匹配 `group(1) == "new"` 的构造表达式跳过方法名 camelCase 判定，并在同一原子步新增两个内嵌自测样例（构造表达式通过、非豁免方法名 / 类名仍失败），保留全部原样例；不改 `METHOD_DECL` / `PASCAL_CASE` / `MECHANICAL_SPLIT_TYPE` / `TYPE_DECL` / `RULES` 与增量基线；验证 `python tools/checks/check_java_format.py` 自测无 `SELFTEST` 错误、`python tools/checks/check_script_conventions.py` 通过、`_check_text` 对 `new War3ID(skill)` 样本不再报 `FMT_NAMING` 且对 `Get_Value()` / `Bad_Class` 仍报 `FMT_NAMING`

## 3. 文档与权威文本同步

- [x] 3.1 在 `CODEBUDDY.md` 的「冻结口径的窄例外（人拍板）」小节只追加一句，记录 `allow-jass-native-constructor-call-type-name` 为经人拍板的第二次窄例外及其形态（`new <Type>(` 构造表达式的方法名判定豁免），保留「后续同类豁免仍须逐次人拍板」表述与全部 `AUTHORITY_MARKERS` / `FROZEN_MARKERS`；验证 `python tools/checks/check_native_image_config.py` 的权威标记项与 `python tools/checks/check_encoding.py` 通过、`git diff CODEBUDDY.md` 只含该小节
- [x] 3.2 在 `docs/development/java-code-format.md` 的「命名」段补一句构造表达式豁免说明，保持 front matter 与四向 See also 不变；验证 `python tools/checks/check_doc_links.py`、`python tools/checks/check_encoding.py` 通过且与 proposal/design 无冲突

## 4. 门禁、构建与真红注入验收

- [x] 4.1 按 CI 顺序复现 `python tools/checks/check_java_format.py --base origin/main`（本变更无 Java 文件改动时应 SKIP）、`python tools/checks/check_java_hotswap_shape.py`、`python tools/checks/check_java_size.py`、`python tools/checks/check_script_conventions.py`、`python tools/checks/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`；用临时样本做真红/真绿注入（`new War3ID(` 通过、`Get_Value()` 与 `Bad_Class` 失败），验证各项输出与 BUILD SUCCESSFUL，且 `git status --porcelain` 无意外未跟踪产物
- [x] 4.2 如实记录 `check_native_image_config.py` 的 `_frozen_diff_errors` 在改动 `check_java_format.py` 后产生的 `[FAIL] check_native_image_config: tools/checks/check_java_format.py: frozen file changed relative to origin/main` 为「待人推送」的已知瞬时状态；验证该诊断可检索、未改第 16 项门禁 / 未设环境变量 / 未从 `FROZEN_CHECKS` 移除条目，且其余冻结清单（14 项门禁、`java-hotswap-shape` 主规格、ADR 0002）相对 `origin/main` 的空 diff 可检索

## 观察留痕

- 冻结 diff 瞬时状态留痕（`C:/Users/grubbyguo/AppData/Local/Temp/allow_constructor_frozen_diff.log`）：`git diff --name-only origin/main -- <15 项门禁 + java-hotswap-shape 主规格 + ADR 0002>` 仅 `tools/checks/check_java_format.py` 一项，其余 14 项门禁、主规格与 ADR 0002 空 diff 可检索；`python tools/check_all.py` 报 `[FAIL] check_native_image_config: tools/checks/check_java_format.py: frozen file changed relative to origin/main`（16 checks / 1 issues）为待人推送的已知状态，未改第 16 项门禁、未设 `CHECK_JAVA_FORMAT_BASE`、未跳过 hooks、未从 `FROZEN_CHECKS` 移除条目、未设环境变量；人提交并推送使 `origin/main` 前进后复跑确认 16 / 0。
- 真红 / 真绿注入：`new War3ID(skill)` 样本不再报 `FMT_NAMING`，`Get_Value()` 与 `Bad_Class` 仍报 `FMT_NAMING`，`_self_test()` 返回空；706 文件诊断分布由 250 条（243 / 6 / 1）变为 249 条（243 / 6 / 0）。`check_java_format.py --base origin/main` 因 707 修复已提交但 `origin/main` 落后而检查 1 个 Java 文件、0 诊断（非 SKIP）。

## Workflow follow-up

- 由人提交并推送本变更使 `origin/main` 前进后，复跑 `python tools/check_all.py` 确认 `16 checks / 0 issues`、第 16 项门禁仍报 161 native image items / 29 self-test cases，再恢复 `fix-jass-select-hero-skill-null-unit` 的 apply（其 tasks 2.1 检查点视为已拍板）。
- 归档与 delta 同步由 leader 串行执行；本变更不执行归档、提交以外的远端同步动作，不拿沉默当规格门拍板授权。
