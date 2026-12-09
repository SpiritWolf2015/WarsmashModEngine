# Design

## Context

见 proposal.md 的 Why。补充现状约束：

- `check_java_format.py`：`PASCAL_CASE = re.compile(r"^[A-Z][A-Za-z0-9]*$")`；`_naming_issues` 遍历 `TYPE_DECL = re.compile(r"(?<![\w$])(?:class|interface|enum|@interface)\s+(\w+)")` 的匹配，非 PascalCase 即报 `FMT_NAMING`。内嵌 `_self_test` 有 `NAMING_PASSES`、`TYPE_NAMING_FAILS`（`class sample`）、`METHOD_NAMING_FAILS`、`CONSTANT_NAMING_FAILS` 等样例，`check_all.py` 先跑自测再检查文件。
- `check_java_format.py --base origin/main` 是增量 ratchet：`_changed_java` 用 `git diff --name-only <base> -- "*.java"` 取变更文件，`java_source_common.java_source_files()` 决定手写源码集合（4101 个），选中文件跑全量 `_check_text` 诊断。
- 目标文件 `JassNative642_TriggerRegisterUnitEvent.java` 250 条诊断：242 `FMT_UNUSED_IMPORT`、6 `FMT_IMPORT_ORDER`、2 `FMT_NAMING`（257 行类型名下划线、272 行 `new HandleJassValue(` 被误判为方法名）。后者可用全限定构造名收敛，前者不可。
- 同批机械拆分文件名形态：`JassNative<数字>_<名称>.java`、`Jass2Anon<数字>.java`、`JassNative323_TriggerRegisterOnUnitTickAnon1301.java` 等；`Jass2.java` 注册 `new JassNative642_TriggerRegisterUnitEvent(eventType)`，重命名类名会连带改注册表（该文件 404 条诊断）并触碰类 schema 冻结。
- `check_native_image_config.py`：`FROZEN_CHECKS` 含 `check_java_format.py`，`_frozen_diff_errors` 用 `git diff --name-only origin/main -- <15 项门禁 + java-hotswap-shape 主规格 + ADR 0002>`，命中即报 `frozen file changed relative to origin/main`。`AUTHORITY_MARKERS` / `FROZEN_MARKERS` 校验 `CODEBUDDY.md` 的 AOT 小节与 H1/H2/H3/H4 表述。
- `openspec/config.yaml` 的 tasks 规则「No AOT task may modify ... the existing 15 check scripts or their CI steps」限定 AOT 任务；本变更是 Java 格式门禁变更，不是 AOT 任务，但 `CODEBUDDY.md` 的 AOT 小节作为单一权威仍写了「一律不改」，因此由人拍板做窄例外并如实记录。
- Git 操作边界：AI 只能本地提交并报告未推送，推送由程序员手动执行；`origin/main` 只有在人推送后才前进。

## Goals / Non-Goals

**Goals:**

- 给格式门禁增加最小可审计的类型名豁免，让 `fix-jass-trigger-register-unit-event-null-widget` 在不绕过门禁、不改类名的前提下收敛目标文件格式诊断。
- 同步门禁自测、中文文档与 AOT 权威小节的例外说明，保持 16 项检查数、8 维、自动发现与其余冻结项不变。

**Non-Goals:**

- 不放宽 H1 一文件一主体、H1/H2/H3/H4、2000/200 有效行红线、`java-hotswap-shape` 主规格、ADR 0002 修订段与其余 14 项门禁脚本 / CI 检查步骤。
- 不改 `java_source_common.java_source_files()` 排除规则（否则削弱全量热更形状 / 规模门禁）、不改 `check_all.py` 自动发现、不改 `check_native_image_config.py` 的 `FROZEN_CHECKS` / `GATE_DIMENSIONS` / 自测计数、不改三平台 CI job 与任何 native-image 配置。
- 不批量重命名机械拆分类、不改游戏源码与 20 Hz 锁步确定性、不把 native 产物设为默认。

## Decisions

**D1 用白名单形态豁免，不放宽 `PASCAL_CASE` 本身。** 在 `_naming_issues` 判定类型名时，先匹配 `JassNative\d+_[A-Z][A-Za-z0-9]*`（及必要的 `Jass2Anon\d+` 形态）并放行，其余仍走 `PASCAL_CASE`。依据：只豁免既有机械拆分产物，规则本体与 `TYPE_NAMING_FAILS` / `METHOD_NAMING_FAILS` 等样例语义不变；`PASCAL_CASE` 若改为允许下划线，会给所有新代码开口子。备选：全局改 `PASCAL_CASE` 允许下划线（放宽过度，已否决）、按文件白名单豁免（需传入 rel 且掩盖单文件内其它命名问题，已否决）、改类名（触碰类 schema 与 Jass2，已否决）。

**D2 自测与豁免在同一原子步落地。** 新增 `MECHANICAL_SPLIT_TYPE_NAME_PASSES` 与 `NON_EXEMPT_UNDERSCORE_TYPE_NAME_FAILS` 两个自测样例，保留 `TYPE_NAMING_FAILS` 等原样例；`_self_test` 仍先于文件检查执行。依据：项目门禁惯例是「marker-set / self-test 扩展与所检查内容原子同步」，`check_script_conventions.py` 与 `check_all.py` 都会执行自测。备选：只改判定不加自测（门禁真红/真绿契约缺口，已否决）。

**D3 例外只写进中文 docs 与 AOT 权威小节，不动 `openspec/config.yaml` 规则。** `CODEBUDDY.md` AOT 小节以追加句记录「由人拍板的窄例外」与变更名，保留 `check_native_image_config.py` 的全部 `AUTHORITY_MARKERS` / `FROZEN_MARKERS`；`docs/development/java-code-format.md` 补一句规则说明。依据：config.yaml 的约束限定 AOT 任务，本变更不是 AOT 任务，改配置反而扩大范围；权威文本必须如实反映冻结口径的例外，避免文档与实践失真。备选：把 FROZEN_CHECKS 里的 `check_java_format.py` 删掉（会把 15 frozen checks 变 14、161 项被检项变 160，且与 CODEBUDDY 口径冲突，已否决）。

**D4 冻结 diff 的瞬时 FAIL 由人推送解除，不改第 16 项门禁。** 改动 `check_java_format.py` 后本地 `check_all.py` 会有 `[FAIL] check_native_image_config` 的 `frozen file changed relative to origin/main`；本变更的验收把该诊断列为「待人推送」的已知状态，由人提交并推送后 `origin/main` 前进，再复跑确认 16 checks / 0 issues。依据：Git 操作边界禁止 AI 推送，`_frozen_diff_errors` 的基线就是 `origin/main`；为绕开它而改第 16 项门禁会破坏冻结清单与自测计数。备选：设环境变量或改门禁基线（绕过，已否决）。

**D5 验收按 CI 顺序 + 真红注入。** 复跑 `check_java_format.py --base origin/main`（此时无 Java 文件变更应 SKIP）、内嵌自测、`check_java_hotswap_shape.py` / `check_java_size.py` / `check_script_conventions.py` / `check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`；并用临时样本验证「豁免名通过、`Bad_Class` 失败」。依据：改的是机械门禁，必须用真红 / 真绿证据证明规则边界没被放宽。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | `_naming_issues` 只负责命名判定，豁免形态作为独立常量表达 |
| OCP | 是 | 以形态白名单扩展判定，不改 `_check_text` / `RULES` 调度与增量基线 |
| LSP | 否 | 不引入类型层次 |
| DIP | 否 | 不引入新抽象 |
| ISP | 否 | 不新增接口 |
| LoD | 是 | 只与匹配到的类型名字符串交互 |
| CARP | 是 | 复用既有 `PASCAL_CASE` / `TYPE_DECL` 与自测框架，不复制参考项目实现 |

以上原则**不放宽、不改写** Java 热更结构门禁、源码规模门禁、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头。

**确定性 / UI 线程说明**：本变更只改 Python 静态检查脚本，不触及任何游戏源码、模拟状态推进或线程模型；20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与 `Gdx.app.postRunnable()` 回交不变，无墙钟时间 / 随机数 / 线程调度引入。

## Risks / Trade-offs

- [豁免被后续代码当作下划线命名许可] → 只匹配 `JassNative<digits>_<PascalCase>` 形态，新增真红自测证明 `Bad_Class` 仍失败；CODEBUDDY 写明逐次人拍板
- [`_frozen_diff_errors` 在人推送前使 `check_all.py` FAIL] → D4 如实列为已知瞬时状态，由人提交推送后复跑确认；不改第 16 项门禁、不设环境变量
- [改 `CODEBUDDY.md` 触发 AOT 权威标记校验] → 只追加一句，保留 `AUTHORITY_MARKERS` / `FROZEN_MARKERS` 全部标记，并由 `check_native_image_config.py` 校验
- [`check_script_conventions.py` / `check_comment_language.py` 对新常量有新诊断] → 中文 docstring / 注释、英文运行输出，脚本约定门禁覆盖
- [与活动 change `graalvm-native-image` 的规格解锁标记冲突] → 本变更不改该 change 的任何 artifact；若后续需改，仍按解锁标记由人拍板后重走规格门

## Migration Plan

无数据、API 或存档格式迁移。上线顺序：只读基线 → 门禁豁免 + 自测原子步 → 中文 docs / 权威小节同步 → 门禁 / 构建 / 真红注入验收 → **人提交并推送**使 `origin/main` 前进 → 复跑 16 项门禁确认全绿 → 恢复 `fix-jass-trigger-register-unit-event-null-widget` 的 2.1 实施。回滚只需还原 `check_java_format.py` 与两页文档；本变更不执行任何远端同步动作，归档与 delta 同步按项目工作流由人确认后进行。
