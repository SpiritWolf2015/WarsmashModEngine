# Proposal

## Why

`fix-jass-select-hero-skill-null-unit` 的 706 修复被一条不可收敛的格式诊断卡住：`check_java_format.py` 的 `METHOD_DECL = re.compile(r"\b([A-Za-z_$][\w$<>\[\],.?]*)\s+([A-Za-z_$][\w$]*)\s*\(")` 把 `JassNative706_SelectHeroSkill.java:272` 的 `new War3ID(skill)` 当作「返回类型 + 方法名」，`_naming_issues` 遂报 `FMT_NAMING: method name must be camelCase: War3ID`。该文件共 250 条诊断，前 249 条（243 `FMT_UNUSED_IMPORT`、6 `FMT_IMPORT_ORDER`）可同原子步收敛，仅此 1 条不可收敛；`CAbilityHero.selectHeroSkill(CSimulation, CUnit, War3ID)` 需要 `War3ID` 实例，而 `War3ID` 只有 `public War3ID(int)` 构造器与 `fromString(String)` 静态工厂，等价改写避不开 `new War3ID(` 形态。CODEBUDDY.md 的「冻结口径的窄例外（人拍板）」要求此类豁免逐次人拍板，用户已选择「另起门禁前置 change」路径。这是继 `allow-jass-native-underscore-type-names`（机械拆分类名豁免，已推送 `236f8b26`）之后的第二次窄例外，形态不同：上次豁免的是 `TYPE_DECL` 的类型名判定，本次豁免的是 `METHOD_DECL` 把构造表达式误判为方法声明。

## What Changes

- 在 `tools/checks/check_java_format.py` 的 `_naming_issues` 中，对 `METHOD_DECL` 匹配 `group(1) == "new"` 的构造表达式（`new <Type>(` 形态）跳过方法名 camelCase 判定；不改 `METHOD_DECL`、`PASCAL_CASE`、`MECHANICAL_SPLIT_TYPE`、`TYPE_DECL` 与规则集 `RULES`，不放宽任何其它格式规则、不改增量 ratchet 基线 `origin/main`、不设 `CHECK_JAVA_FORMAT_BASE`、不跳过 hooks
- 在同一原子步新增与豁免对应的内嵌真红/真绿自测样例（`new War3ID(` 形态不报 `FMT_NAMING`、非豁免的 `Get_Value()` / `Bad_Class` 仍报 `FMT_NAMING`），保留 `NAMING_PASSES`、`TYPE_NAMING_FAILS`、`METHOD_NAMING_FAILS`、`CONSTANT_NAMING_FAILS`、`MECHANICAL_SPLIT_TYPE_NAME_PASSES`、`NON_EXEMPT_UNDERSCORE_TYPE_NAME_FAILS` 等全部原样例；诊断仍为英文，注释与 docstring 仍为简体中文，脚本只用标准库且跨平台
- `CODEBUDDY.md` 的「冻结口径的窄例外（人拍板）」小节只追加一句记录第二次窄例外与变更名，保留 `check_native_image_config.py` 的全部 `AUTHORITY_MARKERS` / `FROZEN_MARKERS`；`docs/development/java-code-format.md` 的「命名」段补一句规则说明，保持 front matter 与四向 See also 不变
- **不改**：`check_native_image_config.py` 的 `FROZEN_CHECKS` / `GATE_DIMENSIONS` / 自测计数、`check_all.py` 自动发现、16 项检查数与 8 维、其余 14 项门禁脚本与 CI 检查步骤、`java-hotswap-shape` 主规格、ADR 0002 修订段、H1 一文件一主体与 H1/H2/H3/H4、2000/200 有效行红线、`java_source_common.java_source_files()` 排除规则、`openspec/config.yaml` 规则、三平台 CI job 与任何 native-image 配置
- 验收如实记录 `check_native_image_config.py` 的 `_frozen_diff_errors`（`git diff --name-only origin/main -- <15 项门禁>`）在改动 `check_java_format.py` 后产生的 `[FAIL] ... frozen file changed relative to origin/main` 为「待人推送」的已知瞬时状态：由人提交并推送使 `origin/main` 前进后复跑确认 `16 checks / 0 issues`，不为绕过它而改第 16 项门禁、不改门禁基线、不设环境变量

## Capabilities

### New Capabilities

无。

### Modified Capabilities

- `java-source-format`: ADDED 一条「Constructor call type names exempt from method naming」requirement，声明 `new <Type>(` 形态的窄豁免、非豁免边界、自测契约与其它规则 / 基线不变；保留现有 6 条 requirement 与全部场景。

## Impact

- 门禁脚本：仅 `tools/checks/check_java_format.py` 的 `_naming_issues` 判定与 `_self_test` 样例；`_frozen_diff_errors` 会把该文件相对 `origin/main` 的改动报为瞬时 FAIL，按前次先例由人推送解除
- 文档：`CODEBUDDY.md` AOT 小节追加一句、`docs/development/java-code-format.md` 命名段补一句；`check_doc_links.py` / `check_encoding.py` / `check_script_conventions.py` 需通过
- **模拟逻辑与锁步确定性**：不触及 `CSimulation`、技能、行为、战斗、投射物、寻路与 JASS 触发器，不改 20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与 `Gdx.app.postRunnable()` 回交；不改任何 Java 源码（含 706 文件本身，那是后续 change 的实施范围）
- **War3 资产版本**：无影响，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）；`[DataSources]` 外部资产读取路径不变
- **AOT 产物**：不改 `--no-fallback`、`nativeCompile` 接线、版本常量、版本化 `META-INF/native-image/...` 元数据、三平台 CI job 与第 16 项门禁标记；`desktop:runtime`（jlink）仍为默认产物、`desktop:dist` 保留、ADR 0003 仍 `proposed`。开源工具链（GraalVM CE / Mandrel / Liberica NIK）无 PGO，验收只报实测曲线与相对结论、不设数值阈值，峰值吞吐不是硬指标，不引入 Leyden AOT Cache / Oracle GraalVM
- 依赖、许可与版权：不新增依赖，不改任何转写文件版权头；本变更不执行任何远端同步动作，归档与 delta 同步由 leader 串行执行
