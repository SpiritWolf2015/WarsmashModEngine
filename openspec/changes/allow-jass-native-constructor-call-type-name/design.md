# Design

## Context

见 proposal.md 的 Why。补充现状约束与只读核实结论：

- `tools/checks/check_java_format.py`：`PASCAL_CASE = re.compile(r"^[A-Z][A-Za-z0-9]*$")`；`METHOD_DECL = re.compile(r"\b([A-Za-z_$][\w$<>\[\],.?]*)\s+([A-Za-z_$][\w$]*)\s*\(")`；`_naming_issues`（:238-258）遍历 `TYPE_DECL` 与 `METHOD_DECL` 的匹配，`if name in KEYWORDS or name in type_names: continue` 后，方法名含 `_` 或首字母大写即报 `FMT_NAMING`。`new War3ID(skill)` 使 `METHOD_DECL` 的 group(1)=`new`、group(2)=`War3ID`，于是被当作首字母大写的方法名。内嵌 `_self_test` 已有 `NAMING_PASSES`、`TYPE_NAMING_FAILS`、`METHOD_NAMING_FAILS`、`CONSTANT_NAMING_FAILS`、`MECHANICAL_SPLIT_TYPE_NAME_PASSES`、`NON_EXEMPT_UNDERSCORE_TYPE_NAME_FAILS` 等样例，`check_all.py` 先跑自测再检查文件。
- `MECHANICAL_SPLIT_TYPE = re.compile(r"^(?:JassNative\d+_[A-Z][A-Za-z0-9]*|Jass2Anon\d+)$")`（已推送 `236f8b26`）只用于 TYPE_DECL 的类型名判定，覆盖不了方法名误判；类名 `JassNative706_SelectHeroSkill` 已因此无类型名诊断。`check_java_format.py` 是 `--base origin/main` 增量 ratchet，改动该文件即触发全量规则自测。
- `check_native_image_config.py`：`FROZEN_CHECKS` 含 `check_java_format.py`，`_frozen_diff_errors`（:303-311）用 `git diff --name-only origin/main -- <15 项门禁 + java-hotswap-shape 主规格 + ADR 0002>`，命中即报 `frozen file changed relative to origin/main`。`AUTHORITY_MARKERS` / `FROZEN_MARKERS` 校验 `CODEBUDDY.md` 的 AOT 小节与 H1/H2/H3/H4 表述。
- 前次窄豁免 change `2026-12-09-allow-jass-native-underscore-type-names` 的 design：D2 自测与豁免原子同步；D3 例外只写进中文 docs 与 AOT 权威小节、不改 `openspec/config.yaml`（该配置约束限定 AOT 任务，此变更不是 AOT 任务）；D4 冻结 diff 瞬时 FAIL 由人推送解除；D5 按 CI 顺序 + 真红注入验收。本次沿用同一形态，豁免对象从类型名改为构造表达式。
- `CODEBUDDY.md:136` 的「冻结口径的窄例外（人拍板）」小节明确「后续同类豁免仍须逐次人拍板」；用户已拍板本次路径。`docs/development/java-code-format.md:42-46` 的「命名」段已有机械拆分类名白名单说明。
- 基线门禁状态：`openspec validate --all --strict --no-interactive` 32 passed / 0 failed，`python tools/check_all.py` 16 / 0，第 16 项门禁 161 native image items / 29 self-test cases；活动 change 有 `fix-jass-select-hero-skill-null-unit` 与 `graalvm-native-image`。

## Goals / Non-Goals

**Goals:**

- 让 `new <Type>(` 构造表达式不再被方法名命名规则误判，解除 `fix-jass-select-hero-skill-null-unit` 的 706 修复检查点，同时保持窄豁免边界可审计。
- 自测与豁免原子同步，中文 docs 与 AOT 权威小节如实记录第二次人拍板例外，保持 16 项检查数、8 维、自动发现与其余冻结项不变。

**Non-Goals:**

- 不改 `METHOD_DECL` / `PASCAL_CASE` / `MECHANICAL_SPLIT_TYPE` / `TYPE_DECL` 与规则集 `RULES` 的其它判定，不放宽任何格式规则或增量基线；不设 `CHECK_JAVA_FORMAT_BASE`、不跳过 hooks。
- 不改 `check_native_image_config.py` 的 `FROZEN_CHECKS` / `GATE_DIMENSIONS` / 自测计数、不改 `check_all.py` 自动发现、16 项检查数与 8 维、其余 14 项门禁脚本与 CI 检查步骤、`java-hotswap-shape` 主规格、ADR 0002 修订段、H1 一文件一主体与 H1/H2/H3/H4、2000/200 有效行红线、`java_source_common.java_source_files()` 排除规则、`openspec/config.yaml`、三平台 CI job 与任何 native-image 配置。
- 不改任何 Java 源码（含 706 文件本身）、不改模拟语义、20 Hz 固定步长、渲染线程状态所有权与逐文件版权头；不新增依赖。

## Decisions

**D1 豁免只作用于 `METHOD_DECL` 匹配中 group(1) 为 `new` 的构造表达式。** 在 `_naming_issues` 的方法名判定循环里，遇到 `new <Type>(` 形态（`match.group(1) == "new"`）跳过 camelCase 判定；其余匹配仍按原规则执行。依据：`new War3ID(skill)` 是构造表达式而非方法声明，这是词法清理后可靠判定的误报；形态限定为 `new` 前缀，不会放过 `Get_Value()`、`Bad_Class` 等真实违规。备选：改 `METHOD_DECL` 正则排除 `new`（会改动规则集且影响所有匹配，风险更大，已否决）、放宽 `PASCAL_CASE` 或让方法名豁免下划线（破坏前次拍板口径，已否决）、在 706 源码里用静态工厂替换构造（`War3ID` 无等价工厂，且属改业务源码掩盖门禁缺陷，已否决）。

**D2 自测与豁免在同一原子步落地。** 新增两个自测样例（构造表达式通过、非豁免方法名 / 类名仍失败），保留 `NAMING_PASSES`、`TYPE_NAMING_FAILS`、`METHOD_NAMING_FAILS`、`CONSTANT_NAMING_FAILS`、`MECHANICAL_SPLIT_TYPE_NAME_PASSES`、`NON_EXEMPT_UNDERSCORE_TYPE_NAME_FAILS` 等全部原样例；`_self_test` 仍先于文件检查执行。依据：项目门禁惯例是「marker-set / self-test 扩展与所检查内容原子同步」，`check_script_conventions.py` 与 `check_all.py` 都会执行自测。备选：只改判定不加自测（门禁真红/真绿契约缺口，已否决）、改自测计数或 `GATE_DIMENSIONS`（破坏冻结口径，已否决）。

**D3 例外只写进中文 docs 与 AOT 权威小节，不动 `openspec/config.yaml`。** `CODEBUDDY.md` 的「冻结口径的窄例外（人拍板）」小节以追加句记录第二次窄例外与变更名并保留「逐次人拍板」表述，`docs/development/java-code-format.md` 的「命名」段补一句构造表达式说明；`check_native_image_config.py` 的全部 `AUTHORITY_MARKERS` / `FROZEN_MARKERS` 保持匹配。依据：config.yaml 的约束限定 AOT 任务，本变更不是 AOT 任务，改配置反而扩大范围（前次 design D3 同口径）；权威文本必须如实反映冻结口径的例外。备选：把 `FROZEN_CHECKS` 里的 `check_java_format.py` 删掉（会把 15 frozen checks 变 14、161 项被检项变 160，且与 CODEBUDDY 口径冲突，已否决）。

**D4 冻结 diff 的瞬时 FAIL 由人推送解除，不改第 16 项门禁。** 改动 `check_java_format.py` 后本地 `check_all.py` 会有 `[FAIL] check_native_image_config` 的 `frozen file changed relative to origin/main`；本变更的验收把该诊断列为「待人推送」的已知状态，由人提交并推送后 `origin/main` 前进，再复跑确认 `16 checks / 0 issues`。依据：Git 操作边界禁止 AI 推送，`_frozen_diff_errors` 的基线就是 `origin/main`；前次窄豁免已验证该路径。备选：设环境变量、改门禁基线或从 `FROZEN_CHECKS` 移除条目（绕过 / 破坏冻结清单，已否决）。

**D5 验收按 CI 顺序 + 真红注入。** 复跑 `check_java_format.py --base origin/main`（本变更无 Java 文件改动时应 SKIP）、内嵌自测、`check_java_hotswap_shape.py` / `check_java_size.py` / `check_script_conventions.py` / `check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`；并用临时样本验证「`new War3ID(` 通过、`Get_Value()` 与 `Bad_Class` 失败」。依据：改的是机械门禁，必须用真红 / 真绿证据证明规则边界没被放宽。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | 只改 `_naming_issues` 的方法名判定与 `_self_test` 样例，规则集与其它检查职责不变 |
| OCP | 是 | 以判定条件与自测样例扩展规则边界，不改 `RULES` 结构、`check_all.py` 自动发现与门禁发现机制 |
| LSP | 否 | 不引入类型层次或可替换实现 |
| DIP | 是 | 门禁依赖 `run(root)` 抽象与词法清理后的文本，不假设具体 Java 文件 |
| ISP | 是 | 新样例只暴露既有 `hit` / `change` 接口，不扩大脚本对外契约 |
| LoD | 是 | 只与仓库内检查脚本、文档与权威小节交互 |
| CARP | 是 | 复用既有 `PASCAL_CASE` / `METHOD_DECL` 与自测框架，不复制参考项目实现 |

以上原则**不放宽、不改写** Java 热更结构门禁（H1 一文件一主体与 H1/H2/H3/H4）、源码规模门禁、Java 格式增量 ratchet、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头。本变更不改 Java 源码，故可热更 Java 25 语法子集与 H1/H2/H3/H4 保持硬门禁不变；`--no-fallback`、版本化 reachability 元数据、三平台 native CI job、既有 15 项检查与 16 项检查数、8 维度、`check_all.py` 自动发现机制亦不变。无模拟语义与状态推进改动，随机数仍用 `simulation.getSeededRandom()`，游戏状态仍只在渲染线程访问，网络线程仍经 `Gdx.app.postRunnable()` 回交。

## Risks / Trade-offs

- [豁免被后续代码当作下划线 / 大写方法名许可] → 只跳过 `group(1) == "new"` 的构造表达式，新增真红自测证明 `Get_Value()` 与 `Bad_Class` 仍失败；CODEBUDDY 写明逐次人拍板
- [`_frozen_diff_errors` 在人推送前使 `check_all.py` FAIL] → D4 如实列为已知瞬时状态，由人提交推送后复跑确认；不改第 16 项门禁、不设环境变量
- [改 `CODEBUDDY.md` 触发 AOT 权威标记校验] → 只追加一句，保留 `AUTHORITY_MARKERS` / `FROZEN_MARKERS` 全部标记，并由 `check_native_image_config.py` 校验
- [自测样例破坏 `_self_test` 真红/真绿计数] → 保留全部原样例，只增不减；`check_script_conventions.py` 与 `check_all.py` 复跑确认
- [诊断或注释语言越界] → 诊断仍英文，注释与 docstring 仍简体中文，`check_comment_language.py` / `check_encoding.py` 复跑确认

## Migration Plan

无数据、API 或存档格式迁移。上线顺序：只读基线 → 门禁豁免 + 自测原子步 → 中文 docs / 权威小节同步 → 门禁 / 构建 / 真红注入验收 → **人提交并推送**使 `origin/main` 前进 → 复跑 16 项门禁确认全绿 → 恢复 `fix-jass-select-hero-skill-null-unit` 的 apply。回滚只需还原 `check_java_format.py` 与两页文档；本变更不执行任何远端同步动作，归档与 delta 同步按项目工作流由人确认后进行。

## Open Questions

无。豁免形态、自测契约与待人推送路径均已由前次窄豁免先例与本次人拍板确定，不存在会改变规格、方案或任务拆分的可延后未知项。
