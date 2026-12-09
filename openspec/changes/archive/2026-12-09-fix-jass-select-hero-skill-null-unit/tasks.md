# Tasks

## 1. 只读基线与门禁诊断核实

- [x] 1.1 只读核实并留痕：HotSpot 与 helper-free native 双路径（本机 1.27a 资产 + 正斜杠临时 ini + `OrcX02.w3x`）的 `JassException` / `CreateNeutralHostile(war3map.j:2253)` 栈链与 `whichUnit is null` 根因、`JassNative706_SelectHeroSkill.java:270` 精确栈与 native 不精确同源帧、`HandleJassType.getNullValue()` 与 `ObjectJassValueVisitor` 的 null 句柄表示、`553/570/595/710/939` 按返回类型守卫的同包惯例、OpenGL 3.3 / `Loaded` 正向行与 707 帧归零；验证两份可检索日志与 `git status --porcelain` 无意外改动
- [x] 1.2 用 `check_java_format._check_text` 输出 706 文件诊断清单，确认 250 条（243 `FMT_UNUSED_IMPORT`、6 `FMT_IMPORT_ORDER`、1 `FMT_NAMING: method name must be camelCase: War3ID` 于 `new War3ID(skill)`），`MECHANICAL_SPLIT_TYPE` 豁免对类名生效但覆盖不了该误判，且 `War3ID` 无等价静态工厂可避开 `new War3ID(`；明确存在需人拍板的冻结规则冲突，不设 `CHECK_JAVA_FORMAT_BASE`、不跳过 hooks；验证诊断分布、豁免源码行、`METHOD_DECL` 正则与 `git diff --name-only` 为空可检索

## 2. 冻结规则冲突检查点

- [x] 2.1 只留痕不实施：把第 250 条 `FMT_NAMING` 冲突写入观察留痕并列出可选口径（另起门禁前置 change 加 `new Type(` 形态窄豁免并同步内嵌自测 / 直接拍板本次豁免口径），明确两者都保持 16 项检查数、8 维与既有 15 项门禁冻结；在此检查点暂停等待人拍板，验证留痕文本无「已收敛」表述、无门禁脚本 diff、无 `CHECK_JAVA_FORMAT_BASE` 或 hook-skip

## 3. 最小修复与文档同步（检查点通过后）

- [x] 3.1 在 `JassNative706_SelectHeroSkill.call` 的 `whichUnit` 取值后加 `if (whichUnit == null) { return null; }`，并在同一原子步收敛该文件 249 条可收敛诊断（删 243 个未使用 import、修 6 条 import 分组）；不改签名、字段、常量、依赖、native 注册表、`new War3ID(skill)` 形态与非 null 调用顺序；验证 `python tools/checks/check_java_format.py --base origin/main` 仅剩检查点已拍板口径下的诊断、`check_java_hotswap_shape.py` / `check_java_size.py` PASS、`./gradlew build` 成功、`git diff` 无签名 / 注册表变更
- [x] 3.2 核对 `docs/explanation/jass-runtime.md` 已有的「单位类 native 按各自返回类型对 null 句柄提前返回」说明，必要时补一句 706 的 nothing 返回类型，保持 front matter 与四向 See also 不变；验证 `python tools/checks/check_doc_links.py`、`python tools/checks/check_encoding.py` 通过且与 proposal/design 无冲突

## 4. 门禁、构建与冻结清单

- [x] 4.1 按 CI 顺序复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`；验证 16 checks / 0 issues、实际 items passed 值、BUILD SUCCESSFUL，且 `git status --porcelain` 无意外未跟踪产物
- [x] 4.2 复核冻结清单：`git diff --name-only origin/main -- <15 项门禁脚本 + java-hotswap-shape 主规格 + ADR 0002>` 为空（允许 `check_java_format.py` 与 `origin/main` 一致或仅含已拍板窄豁免且同步内嵌自测），第 16 项门禁仍报 161 native image items / 29 self-test cases，`desktop/build.gradle`、版本化元数据目录与 `.github/workflows/ci.yml` 不含本变更的 diff；验证各项数值与空 diff 可检索

## 5. 双路径冒烟与场景对照

- [x] 5.1 HotSpot 路径：用本机 1.27a 资产 + 临时 ini + `-loadfile OrcX02.w3x` 跑 `desktop:runGame`，检查 OpenGL 3.3 与 `Loaded` 仍在、706 同源 `.call` 帧与 `whichUnit is null` 计数归零；若暴露下一个下游缺陷，按失败分支另起变更留痕、不虚构通过结论
- [x] 5.2 native 路径：用 `D:/soft/green/jdk/native_build.bat` 重建 helper-free exe 后以同一资产、ini 与地图冒烟，检查 OpenGL 3.3 与 `Loaded` 存在、同源 `.call` 帧不再出现，且 `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` / `unsafeAllocated` 无新增；验证构建日志、日志计数与 `git status --porcelain` 可检索
- [x] 5.3 按 `specs/jass-hero-skill-native/spec.md` 的 6 个 requirement / 12 个场景逐条做「场景 → 检查或可观察输出」对照，明确记录 `desktop:runtime`（jlink）仍为默认产物、PGO 数值阈值未虚构、峰值吞吐不是硬指标；验证每个场景有对应命令输出或静态检查

## 观察留痕

- 前一变更 `fix-jass-set-hero-level-null-unit` 归档后（提交 `77fe3295`），`/tmp/fix_jass707_hotspot_smoke.log` 与 `/tmp/fix_jass707_native_smoke.log`：707 帧归零、地图脚本推进到 `CreateNeutralHostile(war3map.j:2253)`，暴露本变更的目标缺陷 `JassNative706_SelectHeroSkill.call` 的 `whichUnit is null` NPE（同样包装为 `JassException`），按 tasks 5.1 口径另起变更留痕，不虚构通过结论、不扩大前一变更范围。
- `/tmp/fix_jass707_native_build.log`（`native_build.bat` 重建 3m56s）与 exe 时间戳可检索；native 的 `Caused by` 因隐式异常栈精简而不精确，根因判据以 HotSpot 精确栈为准。
- 基线门禁状态：`openspec validate --all --strict --no-interactive` 31 passed / 0 failed，`python tools/check_all.py` 16 / 0，第 16 项门禁 161 native image items / 29 self-test cases，活动 change 仅 `graalvm-native-image` 11/13；本地 HEAD `77fe3295` 未推送，`origin/main` 为 `222418f2`。
- 修复后 HotSpot 冒烟 `/tmp/fix_jass706_hotspot_smoke.log`（`desktop:runGame` + 1.27a 资产 + 正斜杠临时 ini + `OrcX02.w3x`）：OpenGL 3.3、`Loaded`、`About to run loading file` 仍在，`JassNative706_SelectHeroSkill` 帧、`whichUnit` 与 `CreateNeutralHostile` 栈链计数均归零，证明 706 的 null 守卫生效、地图脚本已越过 `CreateNeutralHostile` 阶段；但 `JassException` 与 `Exception in thread` 未归零，暴露下一个不同类别的下游缺陷：`JassNative728_SetUnitTimeScale.call(JassNative728_SetUnitTimeScale.java:271)` 的 `Cannot read field "instance" because "renderPeer" is null`（栈链 `SetUnitTimeScalePercent(Scripts\Blizzard.j:4433)` → `Trig_Init_02_Units_Actions(war3map.j:3037)`），按 tasks 5.1 口径记为失败分支、另起变更留痕，不虚构通过结论、不扩大本变更范围。
- 修复后 native 重建与冒烟：`/tmp/fix_jass706_native_build.log`（`native_build.bat` 重建 4m11s、`REBUILD_EXIT=0`、exe 时间戳 17:19 可检索）、`/tmp/fix_jass706_native_smoke.log`（同一资产 / ini / 地图）：OpenGL 3.3、`Loaded`、`About to run loading file` 仍在，`JassNative706_SelectHeroSkill` 同源 `.call` 帧与 `CreateNeutralHostile` 栈链计数归零，`NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` / `unsafeAllocated` 均无新增；但 `JassException` 未归零，根因与 HotSpot 一致为 `JassNative728_SetUnitTimeScale.call`（native 栈不精确落在 `:268`）的 `renderPeer is null`，按失败分支如实记录、另起变更留痕，不虚构通过结论。
- 12 场景对照留痕（`C:/Users/grubbyguo/AppData/Local/Temp/fix_jass706_scenarios.log`）：6 个 requirement / 12 个场景逐条有对应命令输出或静态检查；`desktop:runtime`（jlink）仍为默认产物、`desktop:dist` 保留、ADR 0003 仍 `proposed`，PGO 数值阈值未虚构、峰值吞吐不是硬指标；下一个不同类别的下游缺陷 `JassNative728_SetUnitTimeScale` 记为另起变更的失败分支。
- 冻结规则冲突检查点（tasks 2.1）已由人拍板：选择「另起门禁前置 change」路径，`allow-jass-native-constructor-call-type-name` 已 apply 7/7、本地提交并推送 `717a1d29`，`origin/main` 前进后复跑 `python tools/check_all.py` 确认 16 checks / 0 issues；第 250 条 `FMT_NAMING: method name must be camelCase: War3ID` 由 `new <Type>(` 构造表达式窄豁免消解，706 文件诊断分布现为 249 条（243 `FMT_UNUSED_IMPORT`、6 `FMT_IMPORT_ORDER`、0 `FMT_NAMING`），16 项检查数、8 维与既有 15 项门禁冻结保持不变；未设 `CHECK_JAVA_FORMAT_BASE`、未跳过 hooks、本变更无门禁脚本 diff，检查点通过。

## Workflow follow-up

- 修复与冒烟通过后，回到 `graalvm-native-image` 继续 5.3 的直接实测帧时间与 20 Hz 步进稳定性对比；按既有口径，不达标则保留 jlink 为默认产物。
- 归档与 delta 同步由 leader 串行执行；本变更不执行归档、提交以外的远端同步动作，不拿沉默当规格门拍板授权。
