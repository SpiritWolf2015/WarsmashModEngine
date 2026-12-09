# Tasks

## 1. 只读基线

- [x] 1.1 只读核实并留痕：`check_java_format.py` 的 `PASCAL_CASE` / `TYPE_DECL` / `_naming_issues` 判定、`_self_test` 现有命名样例、`run()` 的增量基线与 `_changed_java` 口径、目标文件 250 条诊断与唯一不可收敛项、机械拆分文件名形态清单、`check_native_image_config.py` 的 `FROZEN_CHECKS` / `_frozen_diff_errors` 与 `AUTHORITY_MARKERS` / `FROZEN_MARKERS`；验证可检索日志与 `git status --porcelain` 无意外改动
- [x] 1.2 记录人拍板依据与口径冲突：用户 2026-12-09 选择「先另起门禁前置 change」；`CODEBUDDY.md` AOT 小节「既有 15 项门禁脚本一律不改」与 `openspec/config.yaml` tasks 规则（限定 AOT 任务）的边界；验证 `git diff --name-only origin/main -- <15 项门禁 + java-hotswap-shape 主规格 + ADR 0002>` 为空且说明可检索

## 2. 门禁窄豁免与文档同步

- [x] 2.1 **原子步**：在 `check_java_format.py` 的 `_naming_issues` 类型名判定中增加 `JassNative<digits>_<PascalCase>`（及必要的 `Jass2Anon<digits>`）形态豁免常量，其余类型名仍走 `PASCAL_CASE`；同步新增 `MECHANICAL_SPLIT_TYPE_NAME_PASSES` 与 `NON_EXEMPT_UNDERSCORE_TYPE_NAME_FAILS` 自测样例，保留全部既有样例；不改 `_check_text` / `RULES` 调度、增量基线、`check_all.py` 自动发现与 16 项检查数；验证 `python tools/checks/check_java_format.py --base origin/main` 与内嵌自测 PASS、`check_script_conventions.py` / `check_comment_language.py` PASS
- [x] 2.2 在 `docs/development/java-code-format.md` 补一句机械拆分类名豁免说明，并在 `CODEBUDDY.md` AOT 小节追加一句「由人拍板的窄例外」与变更名，保留 `AUTHORITY_MARKERS` / `FROZEN_MARKERS` 全部标记、`openspec/config.yaml` 不改；验证 `python tools/checks/check_doc_links.py`、`python tools/checks/check_encoding.py`、`python tools/checks/check_native_image_config.py` 的权威文本维度通过且与 proposal/design 无冲突

## 3. 门禁、构建与真红验证

- [x] 3.1 按 CI 顺序复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`；如实记录人推送前 `check_native_image_config` 的 `frozen file changed relative to origin/main` 单条已知诊断（D4），其余 15 项 PASS、30 items passed、BUILD SUCCESSFUL，且 `git status --porcelain` 无意外未跟踪产物
- [x] 3.2 真红 / 真绿注入：用临时样本验证 `class JassNative642_TriggerRegisterUnitEvent` 不报类型名诊断、`class Bad_Class` 与 `class sample` 仍报 `FMT_NAMING`、`TYPE_NAMING_FAILS` / `METHOD_NAMING_FAILS` 自测不变；恢复后确认 `check_java_hotswap_shape.py` / `check_java_size.py` 仍报 4101 个手写 Java 文件、第 16 项门禁仍报 161 native image items / 29 self-test cases；验证注入输出与 `git status --porcelain` 无残留

## 4. 场景对照与交接

- [x] 4.1 按 `specs/java-source-format/spec.md` 的 1 个 ADDED requirement / 4 个场景逐条做「场景 → 检查或可观察输出」对照，明确记录其余 5 条既有 requirement 与场景未改；验证每个场景有对应命令输出或静态检查
- [x] 4.2 复核冻结边界：`git diff --stat` 只含 `check_java_format.py` 与两页中文文档（加本 change 目录），`check_native_image_config.py` 的 `FROZEN_CHECKS` / `GATE_DIMENSIONS` / 自测计数、`desktop/build.gradle`、版本化元数据目录与 `.github/workflows/ci.yml` 不含本变更 diff；验证空 diff 与各项数值可检索

## Workflow follow-up

- **人提交并推送**本变更（AI 只做本地提交并报告未推送）；`origin/main` 前进后复跑 `python tools/check_all.py` 确认 16 checks / 0 issues，`_frozen_diff_errors` 的单条诊断解除。
- 归档与 delta 同步由 leader 串行执行；之后恢复 `fix-jass-trigger-register-unit-event-null-widget` 的 2.1 实施，再回到 `graalvm-native-image` 的 2.1 / 5.3 验收；不达标则保留 jlink 为默认产物。
