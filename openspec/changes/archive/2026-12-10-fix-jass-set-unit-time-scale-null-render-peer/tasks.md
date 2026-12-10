# Tasks

## 1. 只读基线与门禁诊断核实

- [x] 1.1 只读核实并留痕：HotSpot 与 helper-free native 双路径（本机 1.27a 资产 + 正斜杠临时 ini + `OrcX02.w3x`）的 `JassException` / `SetUnitTimeScalePercent(Scripts\Blizzard.j:4433)` 栈链与 `renderPeer is null` 根因、`JassNative728_SetUnitTimeScale.java:271` 精确栈与 native 不精确同源帧、`War3MapViewer.getRenderPeer(CUnit)` 的 `unitToRenderPeer.get(unit)` 实现、同包 `605/565/564` 等未判空用法、OpenGL 3.3 / `Loaded` 正向行与 706 / `CreateNeutralHostile` 归零；验证两份可检索日志与 `git status --porcelain` 无意外改动
- [x] 1.2 用 `check_java_format._check_text` 输出 728 文件诊断清单，确认 249 条（243 `FMT_UNUSED_IMPORT`、6 `FMT_IMPORT_ORDER`）且无 `FMT_NAMING`；核实 `MECHANICAL_SPLIT_TYPE` 与 `new <Type>(` 构造表达式窄豁免均已生效、不存在需人拍板的冻结规则冲突，不设 `CHECK_JAVA_FORMAT_BASE`、不跳过 hooks；验证诊断分布、豁免源码行与 `git diff --name-only` 为空可检索

## 2. 最小修复与文档同步

- [x] 2.1 在 `JassNative728_SetUnitTimeScale.call` 的 `getRenderPeer(whichUnit)` 取值后加 `if (renderPeer == null) { return null; }`，并在同一原子步收敛该文件 249 条诊断（删 243 个未使用 import、修 6 条 import 分组）；不改签名、字段、常量、依赖、native 注册表、`renderPeer.instance.setAnimationSpeed(timeScale)` 形态与非 null 调用顺序；验证 `python tools/checks/check_java_format.py --base origin/main` 0 诊断、`check_java_hotswap_shape.py` / `check_java_size.py` PASS、`./gradlew build` 成功、`git diff` 无签名 / 注册表变更
- [x] 2.2 核对 `docs/explanation/jass-runtime.md` 已有的「单位类 native 按各自返回类型对 null 句柄提前返回」说明，必要时补一句渲染对等体缺失时的 nothing 提前返回语义，保持 front matter 与四向 See also 不变；验证 `python tools/checks/check_doc_links.py`、`python tools/checks/check_encoding.py` 通过且与 proposal/design 无冲突

## 3. 门禁、构建与冻结清单

- [x] 3.1 按 CI 顺序复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`；验证 16 checks / 0 issues、实际 items passed 值、BUILD SUCCESSFUL，且 `git status --porcelain` 无意外未跟踪产物
- [x] 3.2 复核冻结清单：`git diff --name-only origin/main -- <15 项门禁脚本 + java-hotswap-shape 主规格 + ADR 0002>` 为空，第 16 项门禁仍报 161 native image items / 29 self-test cases，`desktop/build.gradle`、版本化元数据目录与 `.github/workflows/ci.yml` 不含本变更的 diff；验证各项数值与空 diff 可检索

## 4. 双路径冒烟与场景对照

- [x] 4.1 HotSpot 路径：用本机 1.27a 资产 + 临时 ini + `-loadfile OrcX02.w3x` 跑 `desktop:runGame`，检查 OpenGL 3.3 与 `Loaded` 仍在、728 同源 `.call` 帧与 `renderPeer is null` 计数归零；若暴露下一个下游缺陷，按失败分支另起变更留痕、不虚构通过结论
- [x] 4.2 native 路径：用 `D:/soft/green/jdk/native_build.bat` 重建 helper-free exe 后以同一资产、ini 与地图冒烟，检查 OpenGL 3.3 与 `Loaded` 存在、同源 `.call` 帧不再出现，且 `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` / `unsafeAllocated` 无新增；验证构建日志、日志计数与 `git status --porcelain` 可检索
- [x] 4.3 按 `specs/jass-unit-render-peer/spec.md` 的 6 个 requirement / 12 个场景逐条做「场景 → 检查或可观察输出」对照，明确记录 `desktop:runtime`（jlink）仍为默认产物、PGO 数值阈值未虚构、峰值吞吐不是硬指标；验证每个场景有对应命令输出或静态检查

## 观察留痕

- 修复后双路径冒烟 `/tmp/fix_jass728_hotspot_smoke.log` 与 `/tmp/fix_jass728_native_smoke.log`（1.27a 资产 + 正斜杠临时 ini + `OrcX02.w3x`）：OpenGL 3.3 / `Loaded` / `About to run loading file` 仍在，`JassNative728_SetUnitTimeScale` 同源 `.call` 帧与 `renderPeer" is null` 计数均归零，`SetUnitTimeScalePercent(Scripts\Blizzard.j:4433)` 栈链不再出现，证明 728 的 null 渲染对等体守卫生效、地图脚本已越过该阶段；native 侧 `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` / `unsafeAllocated` 零新增。
- 双路径随后暴露下一个下游缺陷：`JassNative731_SetUnitOwner.call`（HotSpot 精确 `JassNative731_SetUnitOwner.java:272`，`whichUnit is null` 导致 `CUnit.setPlayerIndex(...)` 调用失败；native 不精确 `:268`），栈链 `Trig_Init_02_Units_Actions(war3map.j:3053)` → `GlobalScope` / `CSimulation.update`，`JassException` 计数未归零。按 tasks 4.1 口径记为**失败分支另起变更留痕**，不虚构通过结论、不扩大本变更范围。
- `/tmp/fix_jass728_native_build.log`（`native_build.bat` 重建 4m09s，`--no-fallback`）与 exe 时间戳可检索；`/tmp/fix_jass728_scenarios.log` 为 6 requirement / 12 场景的逐条对照；`/tmp/fix_jass728_check_all.log`、`/tmp/fix_jass728_validate.log`、`/tmp/fix_jass728_gradle_build_ci.log`、`/tmp/fix_jass728_gate16.log` 为门禁与构建留痕。

- 前一变更 `fix-jass-select-hero-skill-null-unit` 归档后（提交 `b3ccdd7d`），`/tmp/fix_jass706_hotspot_smoke.log` 与 `/tmp/fix_jass706_native_smoke.log`：706 帧与 `CreateNeutralHostile` 栈链归零，暴露本变更的目标缺陷 `JassNative728_SetUnitTimeScale.call` 的 `renderPeer is null` NPE（同样包装为 `JassException`），属不同类别（渲染对等体缺失而非 null 单位句柄），按 tasks 4.1 口径另起变更留痕，不虚构通过结论、不扩大前一变更范围。
- `/tmp/fix_jass706_native_build.log`（`native_build.bat` 重建 4m11s）与 exe 时间戳可检索；native 的 `Caused by` 因隐式异常栈精简而不精确，根因判据以 HotSpot 精确栈为准。
- 基线门禁状态：`openspec validate --all --strict --no-interactive` 33 passed / 0 failed（新 change 计入后为 34），`python tools/check_all.py` 16 / 0，第 16 项门禁 161 native image items / 29 self-test cases；`origin/main` 为 `b3ccdd7d`。

## Workflow follow-up

- 修复与冒烟通过后，回到 `graalvm-native-image` 继续 5.3 的直接实测帧时间与 20 Hz 步进稳定性对比；按既有口径，不达标则保留 jlink 为默认产物。
- 归档与 delta 同步由 leader 串行执行；本变更不执行归档、提交以外的远端同步动作，不拿沉默当规格门拍板授权。
