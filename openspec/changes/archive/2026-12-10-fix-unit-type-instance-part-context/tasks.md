# Tasks

## 1. 只读基线与格式预检

- [x] 1.1 只读核实并留痕：HotSpot 与 helper-free native 双路径（本机 1.27a 资产 + 正斜杠临时 ini + `OrcX02.w3x`；`/tmp/gvm_hotspot_map2.log`、`/tmp/gvm_native_map.log`）的 `StringKey.hashCode` / `CUnitDataGetUnitTypeInstancePart1.run:262` NPE 栈链、构造函数 72 处 `this.X = X` 自赋值清单、调用点 `CUnitData.getUnitTypeInstance:538-720` 可用的 137 个常量 / `REQUIRES_TIER_X` 数组 / 75 个局部变量与两个方法参数、OpenGL 3.3 / `Loaded` / TOC 与模型加载正向行；验证两份可检索日志与 `git status --porcelain` 无意外改动
- [x] 1.2 用 `check_java_format._check_text` 预检两个 Java 文件的全量格式诊断清单（46 + 40 条），用 `check_java_size.analyze` 记录 `getUnitTypeInstance` 174 / `run()` 96 方法有效行与两文件类有效行，记录冻结清单（15 项门禁脚本、`java-hotswap-shape` 主规格、ADR 0002 修订段）相对 `origin/main` 的 diff 为空；验证预检输出与 `git diff --name-only` 结果可检索

## 2. 原子步修复与文档同步

- [x] 2.1 **原子步**：删除 `CUnitDataGetUnitTypeInstancePart1` 构造函数中的 72 处自赋值（保留 `this.outer = outer` 与 13 个真实参数赋值），在 `CUnitData.getUnitTypeInstance` 构造拆分部分后、`run()` 前用 public 字段逐项注入 71 个常量 / 运行期值（按「同一行 2–3 条赋值、TAB 缩进、≤120 行宽」分组，必要时合并可合并的历史折行表达式），`unitTypeInstance` 不注入；同一落地内收敛两文件 86 条格式诊断，不改签名、字段、类型、依赖与 `run()` 调用顺序；验证 `python tools/checks/check_java_format.py --base origin/main` 0 诊断、`check_java_hotswap_shape.py` 与 `check_java_size.py` PASS（含 `getUnitTypeInstance` ≤200 有效行）、`./gradlew build` 成功、`git diff` 无签名 / 常量变更
- [x] 2.2 在 `docs/explanation/simulation.md` 的单位数据段补一句「单位类型实例拆分部分的字段键名与运行期上下文由 `CUnitData` 构造期通过 public 字段注入，不再依赖构造函数自赋值」的说明，保持 front matter 与四向 See also 不变；验证 `python tools/checks/check_doc_links.py`、`python tools/checks/check_encoding.py` 通过且与 proposal/design 无冲突

## 3. 门禁、构建与冻结清单

- [x] 3.1 按 CI 顺序复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`；验证 16 checks / 0 issues、0 failed、BUILD SUCCESSFUL，且 `git status --porcelain` 无意外未跟踪产物
- [x] 3.2 复核冻结清单：`git diff --name-only origin/main -- <15 项门禁脚本 + java-hotswap-shape 主规格 + ADR 0002>` 为空，第 16 项门禁仍报 161 native image items / 29 self-test cases，`desktop/build.gradle`、版本化元数据目录与 `.github/workflows/ci.yml` 不含本变更的 diff；验证各项数值与空 diff 可检索，并把并行的 `graalvm-native-image` 改动如实区分

## 4. 双路径冒烟与场景对照

- [x] 4.1 HotSpot 路径：用本机 1.27a 资产 + 临时 ini + `-loadfile OrcX02.w3x` 跑 `desktop:runGame`（必要时 `--rerun` 避免 `UP-TO-DATE` 空转），检查 OpenGL 3.3 与 `Loaded` 仍在、`StringKey.hashCode` / `CUnitDataGetUnitTypeInstancePart1.run` 栈与 `Exception in thread` 计数为 0；验证日志计数与关键行可检索
- [x] 4.2 native 路径：用 `D:/soft/green/jdk/native_build.bat` 重建 helper-free exe 后以同一资产、ini 与地图冒烟，检查 OpenGL 3.3 与 `Loaded` 存在、null 字段键栈与 `Exception in thread` 计数为 0，且 `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` 无新增、`unsafeAllocated` 缺口不回归；验证构建日志、日志计数与 `git status --porcelain` 可检索
- [x] 4.3 按 `specs/unit-type-instance-part-initialization/spec.md` 的 6 个 requirement / 12 个场景逐条做「场景 → 检查或可观察输出」对照，明确记录 `desktop:runtime`（jlink）仍为默认产物、PGO 数值阈值未虚构；验证每个场景有对应命令输出或静态检查

## 观察留痕

- HotSpot `/tmp/fix_unit_hotspot_smoke.log`：`StringKey.hashCode` / `CUnitDataGetUnitTypeInstancePart1.run` 计数 0，OpenGL 3.3、`About to run loading file`、菜单与地图 `Loaded` 均在，null 字段键栈已解除；`Exception in thread` 计数 1 属解阻后暴露的下游存量缺陷 `CUnitData.create(CUnitData.java:248)` 的 `unitTypeInstance is null`（`getUnitTypeInstance` 构造分支未把 `part.run()` 新建的 `CUnitType` 赋回局部变量），按 design「失败分支如实留痕、另起变更」口径不计为本变更回归、不虚构通过结论。
- native `/tmp/fix_unit_native_smoke.log`（`/tmp/fix_unit_native_build.log` 重建 6m20s / `Finished generating 'warsmash' in 4m58s`）：同链解阻，OpenGL 3.3 / `Loaded` / `About to run loading file` 均在，`StringKey.hashCode` / `CUnitDataGetUnitTypeInstancePart1.run` / `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` / `unsafeAllocated` / `Class cannot be created` 全部为 0；出现与 HotSpot 同链的下游 `JassException`，证明解阻与编译方式无关、且未引入新的 AOT 元数据异常。
- 落地数值：72 处自赋值删除后仅保留 `this.outer = outer;` 与 13 个真实参数赋值；调用点注入 71 个常量 / 运行期值（28 行紧凑分组、≤120 行宽），`unitTypeInstance` 不注入；86 条格式诊断收敛为 0，合并 7 处历史折行使 `getUnitTypeInstance` 有效行由 206 回落至 199（红线 200），`check_java_format.py --base origin/main` 0 诊断、`check_java_hotswap_shape.py` / `check_java_size.py` PASS、`./gradlew build` 成功。
- 6 个 requirement / 12 个场景逐条对照：No self-assignment remains → `git diff` 与 `_check_text`；Context injected before run → 注入块与 `part.run()` 顺序 + build；HotSpot / Native map loading advances → 两份冒烟日志计数；Signatures unchanged → `git diff` 无签名 / 常量值变化；Change confined → `git diff --stat` 仅两 Java 文件与 `docs/explanation/simulation.md`；Shape, size and format gates pass 与 Unconverged format fails → shape / size / format / `check_all.py` 16 checks 0 issues 及其内嵌真红真绿自测；Simulation untouched / Asset version scope unchanged → 冻结清单空 diff 与权威文本未改；AOT configuration and gates unchanged → `check_native_image_config.py` 161 items / 29 self-test cases；Default artifact unchanged → `docs/development/build-and-test.md` 的 2026-12-10 回退结论（jlink 仍默认、ADR 0003 `proposed`）。`desktop:runtime`（jlink）仍为默认产物，PGO 数值阈值未虚构、峰值吞吐非硬指标。

## Workflow follow-up

- 修复与冒烟通过后，回到 `graalvm-native-image` 继续 2.1 首版 spike 的音频 / `.w3x` 验收与 5.3 按新口径的帧时间 / 20 Hz 步进稳定性复测；按既有口径，不达标则保留 jlink 为默认产物。
- 归档与 delta 同步由 leader 串行执行；本变更不执行归档、提交以外的远端同步动作，不拿沉默当规格门拍板授权。
