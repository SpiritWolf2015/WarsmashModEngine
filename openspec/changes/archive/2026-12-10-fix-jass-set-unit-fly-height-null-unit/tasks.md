# Tasks

## 1. 只读基线与门禁诊断核实

- [x] 1.1 只读核实并留痕：HotSpot 与 helper-free native 双路径（本机 1.27a 资产 + 正斜杠临时 ini + `OrcX02.w3x`）的 `JassException` / `SetUnitFlyHeightBJ(Scripts\Blizzard.j:3242)` → `Trig_Intro_Cinematic_Q_Actions(war3map.j:6914)` 栈链与 `whichUnit is null` 根因、`JassNative743_SetUnitFlyHeight.java:270` 精确栈与 native 不精确同源帧、`HandleJassType.isNullable()` / `getNullValue()` 的空句柄语义、706 / 707 / 731 同形态守卫、OpenGL 3.3 / `Loaded` 正向行与 731 / 728 帧 / `SetUnitTimeScalePercent` 栈链归零；验证两份可检索日志与 `git status --porcelain` 无意外改动
- [x] 1.2 用 `check_java_format._check_text` 输出 743 文件诊断清单，确认 251 条（245 `FMT_UNUSED_IMPORT`、6 `FMT_IMPORT_ORDER`）且无 `FMT_NAMING`；核实 8 个实际使用的 import、`MECHANICAL_SPLIT_TYPE` 与 `new <Type>(` 构造表达式窄豁免均已生效、不存在需人拍板的冻结规则冲突，不设 `CHECK_JAVA_FORMAT_BASE`、不跳过 hooks；验证诊断分布、豁免源码行与 `git diff --name-only` 仅含本变更规划文件可检索

## 2. 最小修复与文档同步

- [x] 2.1 在 `JassNative743_SetUnitFlyHeight.call` 三个参数取值后加 `if (whichUnit == null) { return null; }`，并在同一原子步收敛该文件 251 条诊断（删 245 个未使用 import、修 6 条 import 分组）；不改签名、字段、常量、依赖、native 注册表、`// 待办：速率` 注释、`whichUnit.setFlyHeight(newHeight)` 形态与非 null 调用顺序；验证 `python tools/checks/check_java_format.py --base origin/main` 0 诊断、`check_java_hotswap_shape.py` / `check_java_size.py` PASS、`./gradlew build` 成功、`git diff` 无签名 / 注册表变更
- [x] 2.2 核对 `docs/explanation/jass-runtime.md` 已有的「单位类 native 按各自返回类型对 null 句柄提前返回」说明，必要时补一句 `SetUnitFlyHeight` 的 nothing 提前返回语义，保持 front matter 与四向 See also 不变；验证 `python tools/checks/check_doc_links.py`、`python tools/checks/check_encoding.py` 通过且与 proposal/design 无冲突

## 3. 门禁、构建与冻结清单

- [x] 3.1 按 CI 顺序复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`；验证 16 checks / 0 issues、实际 items passed 值、BUILD SUCCESSFUL，且 `git status --porcelain` 无意外未跟踪产物
- [x] 3.2 复核冻结清单：`git diff --name-only origin/main -- <15 项门禁脚本 + java-hotswap-shape 主规格 + ADR 0002>` 为空，第 16 项门禁仍报 161 native image items / 29 self-test cases，`desktop/build.gradle`、版本化元数据目录与 `.github/workflows/ci.yml` 不含本变更的 diff；验证各项数值与空 diff 可检索

## 4. 双路径冒烟与场景对照

- [x] 4.1 HotSpot 路径：用本机 1.27a 资产 + 临时 ini + `-loadfile OrcX02.w3x` 跑 `desktop:runGame`，检查 OpenGL 3.3 与 `Loaded` 仍在、743 同源 `.call` 帧与 `whichUnit is null` 计数归零；若暴露下一个下游缺陷，按失败分支另起变更留痕、不虚构通过结论
- [x] 4.2 native 路径：用 `D:/soft/green/jdk/native_build.bat` 重建 helper-free exe 后以同一资产、ini 与地图冒烟，检查 OpenGL 3.3 与 `Loaded` 存在、同源 `.call` 帧不再出现，且 `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` / `unsafeAllocated` 无新增；验证构建日志、日志计数与 `git status --porcelain` 可检索
- [x] 4.3 按 `specs/jass-unit-fly-height-native/spec.md` 的 6 个 requirement / 12 个场景逐条做「场景 → 检查或可观察输出」对照，明确记录 `desktop:runtime`（jlink）仍为默认产物、PGO 数值阈值未虚构、峰值吞吐不是硬指标；验证每个场景有对应命令输出或静态检查

## 观察留痕

- 前一变更 `fix-jass-set-unit-owner-null-unit` 实施并归档后（本地提交 `0fc43b94`、`62da2aa8`），`/tmp/fix_jass731_hotspot_smoke.log` 与 `/tmp/fix_jass731_native_smoke.log`：731 帧与 `Trig_Init_02_Units_Actions(war3map.j:3053)` 归零，暴露本变更的目标缺陷 `JassNative743_SetUnitFlyHeight.call` 的 `whichUnit is null` NPE（同样包装为 `JassException`），属空单位句柄类别（与渲染对等体缺失不同），按 tasks 4.1 口径另起变更留痕，不虚构通过结论、不扩大前一变更范围。
- `/tmp/fix_jass731_native_build.log`（`native_build.bat` 重建 4m45s）与 exe 时间戳 12-10 11:14 可检索；native 的 `Caused by` 因隐式异常栈精简而不精确，根因判据以 HotSpot 精确栈为准。
- 基线门禁状态：`openspec validate --all --strict --no-interactive` 35 passed / 0 failed（归档后，新 change 四件套完成后为 36），`python tools/check_all.py` 16 / 0，第 16 项门禁 161 native image items / 29 self-test cases；`origin/main` 为 `f0f624b5`，本地 HEAD 为 `62da2aa8`。

- 修复后 HotSpot 冒烟 `/tmp/fix_jass743_hotspot_smoke.log`（`desktop:runGame -Pargs="-window -nolog -ini ... -loadfile ...OrcX02.w3x"`，1m 1s）：OpenGL 3.3 1 次、`Loaded` 2 次、`About to run loading file` 1 次仍在；`JassNative743_SetUnitFlyHeight` 同源 `.call` 帧、精确串 `whichUnit" is null`、`SetUnitFlyHeightBJ(Scripts\Blizzard.j:3242)` 与 `Trig_Intro_Cinematic_Q_Actions(war3map.j:6914)` 均归零，743 缺陷解除。脚本继续推进后暴露下一个下游缺陷：`JassException` → `CreateUnitAtLocSaveLast(Scripts\Blizzard.j:2829)` → `CreateNUnitsAtLoc(Scripts\Blizzard.j:2846)` → `Trig_Intro_Setup_Actions(war3map.j:7203)`，`Caused by` 为 `java.lang.NullPointerException: Cannot invoke "String.toLowerCase()" because "this.string" is null` at `StringKey.hashCode(StringKey.java:19)`，经 `HashedGameObject.hasField` / `CUnitDataGetUnitTypeInstancePart1.run` / `CUnitData.create` / `CSimulation.internalCreateUnit` 落到 `JassNative758_CreateUnitAtLoc.call(JassNative758_CreateUnitAtLoc.java:278)`。按 tasks 4.1 失败分支与 design D2 如实留痕为后续开放项，需另起变更，不虚构通过结论、不扩大本变更范围。
- 修复后 native 路径 `/tmp/fix_jass743_native_build.log`（`D:/soft/green/jdk/native_build.bat`，BUILD SUCCESSFUL in 4m 59s、exe 时间戳 12-10 12:09）与 `/tmp/fix_jass743_native_smoke.log`（同一资产 / ini / 地图，1m 16s）：OpenGL 3.3 1 次、`Loaded` 2 次、`About to run loading file` 1 次存在；743 同源 `.call` 帧 0 次，`SetUnitFlyHeightBJ` / `Trig_Intro_Cinematic_Q_Actions` 栈链 0 次，`NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` / `unsafeAllocated` 均 0；下一缺陷落在同一 `JassNative758_CreateUnitAtLoc` `.call` 帧（`Caused by` 因隐式异常栈精简而不精确）。双路径均证明 743 缺陷解除且都暴露同一 758 后续开放项，`git status --porcelain` 仅 3 个本变更文件、无意外未跟踪产物。
- 4.3 场景对照（6 requirement / 12 scenario）：`/tmp/fix_jass743_scenarios.log` 逐条记录「场景 → 检查或可观察输出」，R1-S1 空句柄不解引用 → `git diff` 守卫位于 `setFlyHeight` 之前 + HotSpot 743 帧 0；R1-S2 非 null 路径不变 → 非 null 行仍是 `whichUnit.setFlyHeight(newHeight)` 且 BUILD SUCCESSFUL；R2-S3 HotSpot 推进 → OpenGL3.3=1 / Loaded=2 / 743 帧=0；R2-S4 native 推进 → 同三项与 AOT 异常 0；R3-S5 签名不变 → `git diff` 无签名 / 常量 / 注册表 / 语义 import 变更；R3-S6 范围限定 → 1 个 Java 文件 + 1 页中文 explanation 文档（第 3 项为本变更自身的 tasks.md）；R4-S7 门禁通过 → `check_java_hotswap_shape.py` / `check_java_size.py` 各 4101 文件 PASS、`check_java_format.py --base origin/main` 0 诊断、`check_all.py` 16 checks / 0 issues、`openspec validate --all --strict --no-interactive` 36 passed；R4-S8 未制造检查点 → `_check_text` 251 条（245 `FMT_UNUSED_IMPORT` + 6 `FMT_IMPORT_ORDER`、无 `FMT_NAMING`）、两项豁免在库、`CHECK_JAVA_FORMAT_BASE` 未设、未跳过 hooks；R5-S9 模拟未触及 → 相对 `origin/main` 的 simulation 与 `jassparser/src` diff 为空；R5-S10 资产范围不变 → `CODEBUDDY.md` 与 `openspec/config.yaml` 无 diff，1.22–1.32.10 / 1.33+ 模型排除 / Lua 排除与冻结热更规则未改；R6-S11 AOT 配置与门禁不变 → `desktop/build.gradle`、版本化 `META-INF/native-image/...`、`.github/workflows/ci.yml` 相对 `origin/main` diff 为空，第 16 项门禁仍 161 native image items / 29 self-test cases；R6-S12 默认产物不变 → ADR 0003 第 27 行仍记 `desktop:runtime` 为默认产物、`proposed` 状态，native 冒烟只作解阻证据。`desktop:runtime`（jlink）仍为默认产物；PGO 数值阈值未虚构（开源 CE 无 PGO，验收只报实测曲线与相对结论），峰值吞吐不是硬指标，不引入 Leyden AOT Cache / Oracle GraalVM。

## Workflow follow-up

- 修复与冒烟通过后，回到 `graalvm-native-image` 继续 5.3 的直接实测帧时间与 20 Hz 步进稳定性对比；按既有口径，不达标则保留 jlink 为默认产物。
- 归档与 delta 同步由 leader 串行执行；本变更不执行归档、提交以外的远端同步动作，不拿沉默当规格门拍板授权。
