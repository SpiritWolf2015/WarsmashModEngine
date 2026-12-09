# Tasks

## 1. 只读基线与格式预检

- [x] 1.1 只读核实并留痕：HotSpot 与 helper-free native 双路径（本机 1.27a 资产 + 正斜杠临时 ini + `OrcX02.w3x`）的 `StringKey.hashCode` / `AbilityDataUIAbilityDataUIPart1.run:104` NPE 栈链、构造函数全部 `this.X = X` 自赋值清单、`AbilityDataUI` 调用点可用的常量与变量、OpenGL 3.3 / `Loaded` / 地形模型加载正向行；验证两份可检索日志与 `git status --porcelain` 无意外改动
- [x] 1.2 用 `check_java_format._check_text` 预检两个 Java 文件的全量格式诊断清单（34 + 26 条），记录冻结清单（15 项门禁脚本、`java-hotswap-shape` 主规格、ADR 0002 修订段）相对 `origin/main` 的 diff 为空；验证预检输出与 `git diff --name-only` 结果可检索

## 2. 原子步修复与文档同步

- [x] 2.1 **原子步**：删除 `AbilityDataUIAbilityDataUIPart1` 构造函数中的全部自赋值，在 `AbilityDataUI` 的调用点构造后、`run()` 前用 public 字段逐项注入常量 / 运行期值；同一落地内收敛两个文件全量格式诊断，不改签名、字段、常量、依赖与 `run()` 调用顺序；验证 `python tools/checks/check_java_format.py --base origin/main` 0 诊断、`check_java_hotswap_shape.py` 与 `check_java_size.py` PASS、`./gradlew build` 成功、`git diff` 无签名 / 常量变更
- [x] 2.2 在 `docs/explanation/rendering-pipeline.md` 补一句「技能数据 UI 拆分部分的字段键名与运行期上下文由 `AbilityDataUI` 构造期通过 public 字段注入，不再依赖构造函数自赋值」的说明，保持 front matter 与四向 See also 不变；验证 `python tools/checks/check_doc_links.py`、`python tools/checks/check_encoding.py` 通过且与 proposal/design 无冲突

## 3. 门禁、构建与冻结清单

- [x] 3.1 按 CI 顺序复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`；验证 16 checks / 0 issues、27 items passed、BUILD SUCCESSFUL，且 `git status --porcelain` 无意外未跟踪产物
- [x] 3.2 复核冻结清单：`git diff --name-only origin/main -- <15 项门禁脚本 + java-hotswap-shape 主规格 + ADR 0002>` 为空，第 16 项门禁仍报 161 native image items / 29 self-test cases，`desktop/build.gradle`、版本化元数据目录与 `.github/workflows/ci.yml` 不含本变更的 diff；验证各项数值与空 diff 可检索，并把并行的 `graalvm-native-image` 改动如实区分

## 4. 双路径冒烟与场景对照

- [x] 4.1 HotSpot 路径：用本机 1.27a 资产 + 临时 ini + `-loadfile OrcX02.w3x` 跑 `desktop:runGame`，检查 OpenGL 3.3 与 `Loaded` 仍在、`StringKey.hashCode` 栈与 `Exception in thread` 计数为 0；验证日志计数与关键行可检索
- [x] 4.2 native 路径：用 `D:/soft/green/jdk/native_build.bat` 重建 helper-free exe 后以同一资产、ini 与地图冒烟，检查 OpenGL 3.3 与 `Loaded` 存在、null-hotkey 栈与 `Exception in thread` 计数为 0，且 `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` 无新增、`unsafeAllocated` 缺口不回归；验证构建日志、日志计数与 `git status --porcelain` 可检索
- [x] 4.3 按 `specs/ability-data-ui-initialization/spec.md` 的 6 个 requirement / 12 个场景逐条做「场景 → 检查或可观察输出」对照，明确记录 `desktop:runtime`（jlink）仍为默认产物、PGO 数值阈值未虚构；验证每个场景有对应命令输出或静态检查

## 观察留痕

- HotSpot `/tmp/fix_ability_hotspot_smoke.log`：OpenGL 3.3 与 `Loaded` 仍在，`StringKey.hashCode` / `AbilityDataUIAbilityDataUIPart1.run` 计数 0，地图加载推进到 `CreateNeutralPassiveBuildings` 的 JASS 主函数；`Exception in thread` 计数 1 属于另一条 `JassException`（`JassNative642_TriggerRegisterUnitEvent` 的 `whichWidget` 为 null），是本修复解阻后暴露的下游存量缺陷，按 design「失败分支如实留痕、另起变更」口径不计为本变更回归、不虚构通过结论。
- native `/tmp/fix_ability_native_smoke.log`（`/tmp/fix_ability_native_build.log` 重建 8m12s）：OpenGL 3.3、`Loaded`、`About to run loading file` 均在，`StringKey.hashCode` / `AbilityDataUIAbilityDataUIPart1.run` / `unsafeAllocated` / `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` 全部为 0；与 HotSpot 同样推进到 `CreateNeutralPassiveBuildings` 并出现同一条 `JassException`，证明解阻与编译方式无关、且未引入新的 AOT 元数据异常。
- 两文件预检 60 条格式诊断收敛为 0；构造函数的 34 处自赋值删除后仅保留 `this.outer = outer;`（构造函数参数），调用点注入 34 个常量 / 运行期值。

## Workflow follow-up

- 修复与冒烟通过后，回到 `graalvm-native-image` 继续 2.1 首版 spike 的音频 / `.w3x` 验收与 5.3 PGO 对比；按既有口径，不达标则保留 jlink 为默认产物。
- 归档与 delta 同步由 leader 串行执行；本变更不执行归档、提交以外的远端同步动作，不拿沉默当规格门拍板授权。
