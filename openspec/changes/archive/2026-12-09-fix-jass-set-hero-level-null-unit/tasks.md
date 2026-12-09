# Tasks

## 1. 只读基线与门禁诊断核实

- [x] 1.1 只读核实并留痕：HotSpot 与 helper-free native 双路径（本机 1.27a 资产 + 正斜杠临时 ini + `OrcX02.w3x`）的 `JassException` / `CreateNeutralHostile(war3map.j:2252)` 栈链与 `whichUnit is null` 根因、`HandleJassType.getNullValue()` 与 `ObjectJassValueVisitor` 的 null 句柄表示、`JassNative570/595/710/939` 等按返回类型守卫的同包惯例、OpenGL 3.3 / `Loaded` 正向行；验证两份可检索日志与 `git status --porcelain` 无意外改动
- [x] 1.2 用 `check_java_format._check_text` 输出目标文件诊断清单，确认 249 条（243 `FMT_UNUSED_IMPORT`、6 `FMT_IMPORT_ORDER`）无 `FMT_NAMING`，且 `236f8b26` 的 `MECHANICAL_SPLIT_TYPE` 豁免已生效；明确不存在需人拍板的冻结规则冲突，不设 `CHECK_JAVA_FORMAT_BASE`、不跳过 hooks；验证诊断分布、豁免源码行与 `git diff --name-only` 为空可检索

## 2. 最小修复与文档同步

- [x] 2.1 在 `JassNative707_SetHeroLevel.call` 的 `whichUnit` 取值后加 `if (whichUnit == null) { return null; }`，并在同一原子步收敛该文件 249 条格式诊断（删 243 个未使用 import、修 6 条 import 分组）；不改签名、字段、常量、依赖、native 注册表与非 null 调用顺序；验证 `python tools/checks/check_java_format.py --base origin/main` 0 诊断、`check_java_hotswap_shape.py` / `check_java_size.py` PASS、`./gradlew build` 成功、`git diff` 无签名 / 注册表变更
- [x] 2.2 在 `docs/explanation/jass-runtime.md` 补一句「JASS 单位类 native 对 null 句柄按各自返回类型提前返回、不再解引用」的说明，保持 front matter 与四向 See also 不变；验证 `python tools/checks/check_doc_links.py`、`python tools/checks/check_encoding.py` 通过且与 proposal/design 无冲突

## 3. 门禁、构建与冻结清单

- [x] 3.1 按 CI 顺序复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`；验证 16 checks / 0 issues、30 items passed（新 change 计入后的实际值）、BUILD SUCCESSFUL，且 `git status --porcelain` 无意外未跟踪产物
- [x] 3.2 复核冻结清单：`git diff --name-only origin/main -- <15 项门禁脚本 + java-hotswap-shape 主规格 + ADR 0002>` 为空（允许 `check_java_format.py` 与 `origin/main` 一致，即无本变更 diff），第 16 项门禁仍报 161 native image items / 29 self-test cases，`desktop/build.gradle`、版本化元数据目录与 `.github/workflows/ci.yml` 不含本变更的 diff；验证各项数值与空 diff 可检索

## 4. 双路径冒烟与场景对照

- [x] 4.1 HotSpot 路径：用本机 1.27a 资产 + 临时 ini + `-loadfile OrcX02.w3x` 跑 `desktop:runGame`，检查 OpenGL 3.3 与 `Loaded` 仍在、null-unit `JassException` 与 `Caused by ... whichUnit is null` 计数为 0；若暴露下一个下游缺陷，按失败分支另起变更留痕、不虚构通过结论
- [x] 4.2 native 路径：用 `D:/soft/green/jdk/native_build.bat` 重建 helper-free exe 后以同一资产、ini 与地图冒烟，检查 OpenGL 3.3 与 `Loaded` 存在、同源 `.call` 帧与 `CreateNeutralHostile` 栈链不再出现，且 `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` / `unsafeAllocated` 无新增；验证构建日志、日志计数与 `git status --porcelain` 可检索
- [x] 4.3 按 `specs/jass-hero-level-native/spec.md` 的 6 个 requirement / 12 个场景逐条做「场景 → 检查或可观察输出」对照，明确记录 `desktop:runtime`（jlink）仍为默认产物、PGO 数值阈值未虚构；验证每个场景有对应命令输出或静态检查

## 观察留痕

- 前一变更 `fix-jass-trigger-register-unit-event-null-widget` 的 `/tmp/jass_fix_hotspot_smoke.log`：OpenGL 3.3 / `Loaded` / `About to run loading file` 仍在，`CreateNeutralPassiveBuildings` 与 `whichWidget is null` 计数归零；地图脚本推进到 `CreateNeutralHostile(war3map.j:2252)` 后暴露本变更的目标缺陷 `JassNative707_SetHeroLevel.call` 的 `whichUnit is null` NPE（同样包装为 `JassException`），按 tasks 4.1 口径另起变更留痕，不虚构通过结论、不扩大前一变更范围。
- `/tmp/jass_fix_native_smoke.log`（`/tmp/jass_fix_native_build.log` 重建 5m11s）：与 HotSpot 同样推进到 `CreateNeutralHostile` 并出现同源的 `JassNative707_SetHeroLevel` 栈，证明解阻与编译方式无关、且未引入新的 AOT 元数据异常；native 的 `Caused by` 因隐式异常栈精简而不精确，根因判据以 HotSpot 精确栈为准。
- 基线门禁状态：`openspec validate --all --strict --no-interactive` 29 passed / 0 failed，`python tools/check_all.py` 16 / 0，活动 change 仅 `graalvm-native-image` 11/13；本地 HEAD `325a1c4c` 未推送，`origin/main` 为 `236f8b26`。
- 修复后 HotSpot 冒烟 `/tmp/fix_jass707_hotspot_smoke.log`（`desktop:runGame` + 1.27a 资产 + 正斜杠临时 ini + `OrcX02.w3x`）：OpenGL 3.3、`Loaded`、`About to run loading file` 仍在，`JassNative707_SetHeroLevel` 帧计数归零、地图脚本从 `CreateNeutralHostile(war3map.j:2252)` 推进到 `:2253`，证明 707 的 null 守卫生效；但 `JassException` 与 `Caused by ... whichUnit is null` 未归零，暴露下一个下游缺陷 `JassNative706_SelectHeroSkill.call(JassNative706_SelectHeroSkill.java:270)` 的同类 `whichUnit.getHeroData()` 未判空（706 帧 2 次），按 tasks 4.1 口径记为失败分支、另起变更留痕，不虚构通过结论、不扩大本变更范围。
- 修复后 native 重建与冒烟：`/tmp/fix_jass707_native_build.log`（`native_build.bat` 重建 3m56s、`REBUILD_EXIT=0`、exe 时间戳 16:17 可检索）、`/tmp/fix_jass707_native_smoke.log`（同一资产 / ini / 地图）：OpenGL 3.3、`Loaded`、`About to run loading file` 仍在，`JassNative707_SetHeroLevel` 同源 `.call` 帧计数归零，`NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` / `unsafeAllocated` 均无新增；但 `CreateNeutralHostile` 栈链仍出现，根因与 HotSpot 一致为 `JassNative706_SelectHeroSkill.call`（native 栈不精确落在 `:268`）的同类 `whichUnit.getHeroData()` 未判空，按失败分支如实记录、另起变更留痕，不虚构通过结论。
- 12 场景对照留痕（`C:/Users/grubbyguo/AppData/Local/Temp/fix_jass707_scenarios.log`）：6 个 requirement / 12 个场景逐条有对应命令输出或静态检查；`desktop:runtime`（jlink）仍为默认产物、`desktop:dist` 保留、ADR 0003 仍 `proposed`，PGO 数值阈值未虚构（开源 CE 无 `--pgo-instrument`，验收只报实测曲线与相对结论）；下一个下游缺陷 `JassNative706_SelectHeroSkill` 记为另起变更的失败分支。

## Workflow follow-up

- 修复与冒烟通过后，回到 `graalvm-native-image` 继续 2.1 首版 spike 的音频 / `.w3x` 验收与 5.3 PGO 对比；按既有口径，不达标则保留 jlink 为默认产物。
- 归档与 delta 同步由 leader 串行执行；本变更不执行归档、提交以外的远端同步动作，不拿沉默当规格门拍板授权。
