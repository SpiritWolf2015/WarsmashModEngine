# Tasks

## 1. 只读基线与门禁冲突检查点

- [x] 1.1 只读核实并留痕：HotSpot 与 helper-free native 双路径（本机 1.27a 资产 + 正斜杠临时 ini + `OrcX02.w3x`）的 `JassException` / `CreateNeutralPassiveBuildings(war3map.j:2346)` 栈链与 `whichWidget is null` 根因、`HandleJassType.getNullValue()` 与 `ObjectJassValueVisitor` 的 null 句柄表示、`JassNative862_...` 等四个同包守卫惯例、OpenGL 3.3 / `Loaded` 正向行；验证两份可检索日志与 `git status --porcelain` 无意外改动
- [x] 1.2 **检查点（待人拍板）**：用 `check_java_format._check_text` 输出目标文件 250 条诊断清单（242 未使用 import、6 import 分组、2 命名），明确其中 `FMT_NAMING: type name must be PascalCase: JassNative642_TriggerRegisterUnitEvent` 在不改类名 / 不改冻结门禁下不可收敛，并列出三条可选路径（允许改类名、允许改格式门禁、先另起门禁前置 change）；验证诊断清单、冻结清单 diff 为空与「未拍板前不改任何源码」可检索，随后暂停等待人拍板，不设 `CHECK_JAVA_FORMAT_BASE`、不跳过 hooks

## 2. 最小修复与文档同步（受 1.2 拍板结果约束）

- [x] 2.1 按拍板结果在 `JassNative642_TriggerRegisterUnitEvent.call` 的 `whichWidget` 取值后加 `if (whichWidget == null) { return eventType.getNullValue(); }`，并在允许的范围内收敛该文件全量格式诊断（删未使用 import、import 分组、全限定构造名、必要时按拍板处理类型名诊断）；不改签名、字段、常量、依赖、native 注册表与非 null 调用顺序；验证 `python tools/checks/check_java_format.py --base origin/main` 0 诊断、`check_java_hotswap_shape.py` / `check_java_size.py` PASS、`./gradlew build` 成功、`git diff` 无签名 / 注册表变更
- [x] 2.2 在 `docs/explanation/` 对应中文页补一句「JASS 触发器注册类 native 对 null 句柄返回空事件句柄、不再解引用」的说明，保持 front matter 与四向 See also 不变；验证 `python tools/checks/check_doc_links.py`、`python tools/checks/check_encoding.py` 通过且与 proposal/design 无冲突

## 3. 门禁、构建与冻结清单

- [x] 3.1 按 CI 顺序复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`；验证 16 checks / 0 issues、29 items passed（新 change 计入后的实际值）、BUILD SUCCESSFUL，且 `git status --porcelain` 无意外未跟踪产物
- [x] 3.2 复核冻结清单：`git diff --name-only origin/main -- <15 项门禁脚本 + java-hotswap-shape 主规格 + ADR 0002>` 为空（除非 1.2 拍板允许改格式门禁，则如实记录该例外），第 16 项门禁仍报 161 native image items / 29 self-test cases，`desktop/build.gradle`、版本化元数据目录与 `.github/workflows/ci.yml` 不含本变更的 diff；验证各项数值与空 diff 可检索

## 4. 双路径冒烟与场景对照

- [x] 4.1 HotSpot 路径：用本机 1.27a 资产 + 临时 ini + `-loadfile OrcX02.w3x` 跑 `desktop:runGame`，检查 OpenGL 3.3 与 `Loaded` 仍在、null-widget `JassException` 与 `Caused by ... whichWidget is null` 计数为 0；若暴露下一个下游缺陷，按失败分支另起变更留痕、不虚构通过结论
- [x] 4.2 native 路径：用 `D:/soft/green/jdk/native_build.bat` 重建 helper-free exe 后以同一资产、ini 与地图冒烟，检查 OpenGL 3.3 与 `Loaded` 存在、null-widget `JassException` 计数为 0，且 `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` / `unsafeAllocated` 无新增；验证构建日志、日志计数与 `git status --porcelain` 可检索
- [x] 4.3 按 `specs/jass-trigger-registration/spec.md` 的 6 个 requirement / 12 个场景逐条做「场景 → 检查或可观察输出」对照，明确记录 `desktop:runtime`（jlink）仍为默认产物、PGO 数值阈值未虚构；验证每个场景有对应命令输出或静态检查

## 观察留痕

- HotSpot `/tmp/jass_fix_hotspot_smoke.log`：OpenGL 3.3 / `Loaded` / `About to run loading file` 仍在，`CreateNeutralPassiveBuildings` 与 `whichWidget is null` 计数归零，null-widget 注册缺陷解除；地图脚本推进到 `CreateNeutralHostile(war3map.j:2252)` 后暴露下一个下游存量缺陷 `JassNative707_SetHeroLevel.call` 的 `whichUnit is null` NPE（同样包装为 `JassException`），按 tasks 4.1 口径另起变更留痕，不虚构通过结论、不扩大本变更范围。
- native `/tmp/jass_fix_native_smoke.log`（`/tmp/jass_fix_native_build.log` 重建 5m11s）：OpenGL 3.3、`Loaded`、`About to run loading file` 均在，`CreateNeutralPassiveBuildings` / `whichWidget is null` / `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` / `unsafeAllocated` 全部为 0；与 HotSpot 同样推进到 `CreateNeutralHostile` 并出现同源的 `JassNative707_SetHeroLevel` 栈，证明解阻与编译方式无关、且未引入新的 AOT 元数据异常。
- 两文件（目标 Java 文件与 `jass-runtime.md`）之外的冻结清单 / AOT 配置 diff 为空；`check_java_format.py` 改动来自已推送的 `allow-jass-native-underscore-type-names` 变更，不在本变更 diff 内。

## Workflow follow-up

- 修复与冒烟通过后，回到 `graalvm-native-image` 继续 2.1 首版 spike 的音频 / `.w3x` 验收与 5.3 PGO 对比；按既有口径，不达标则保留 jlink 为默认产物。
- 归档与 delta 同步由 leader 串行执行；本变更不执行归档、提交以外的远端同步动作，不拿沉默当规格门拍板授权。
