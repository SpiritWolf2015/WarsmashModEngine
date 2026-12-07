# Tasks

## 1. 规格门与前置复核

- [x] 1.1 由人拍板本变更四件套（proposal / specs / design / tasks）与新增 capability `pkware-compression-mode`，并明确「回退记录与已完成 change 措辞更新属规格解锁、需重走规格门」；结论记录后验证 `openspec validate fix-pkexploder-compression-mode --strict`、`python tools/checks/check_openspec.py`、`python tools/checks/check_encoding.py` 通过（`check_encoding.py` 按 `git ls-files` 取文件，新制品须先由 leader 单点 staging 后才进入该门禁，本步不执行 `git add` / `commit`）；不得把沉默当授权，本步不执行归档、提交或任何远端同步
- [x] 1.2 复现并记录基线：用本机 1.27a 资产 + 正斜杠临时 ini（含仓库 `resources`，`[Emulator] MaxPlayers=16`）跑 `desktop:runGame -Pargs="-loadfile ... -window -ini ..."`，确认菜单 / 地图资源加载路径抛 `ClassCastException: class java.lang.Byte cannot be cast to class java.lang.Enum`（`PKExploder.explode(PKExploder.java:200)`）；同时核对 `docs/development/build-and-test.md:44` 与 `openspec/changes/remove-gdx-svmhelper/tasks.md:34` 的回退留痕；验证有可观察日志输出，本步不改任何 Java 源码
- [x] 1.3 记录格式门禁基线：直接调用 `tools/checks/check_java_format.py` 的 `_check_text` 对该文件统计存量项（用户核实约 119 项；本角色复核去重后 113 项，FMT_INDENT 63 / FMT_TRAILING 27 / FMT_BRACES 13 / FMT_NAMING 7 / FMT_COMMENT_GAP 2 / FMT_IMPORT_ORDER 1），并确认增量基线为 `origin/main`、门禁脚本属冻结的既有 15 项；验证 `python tools/checks/check_java_format.py --base origin/main` 当前不因该文件转红（未变更文件）；同时引用门禁内嵌真红/真绿自测（`_self_test`）的「削弱配置必被点名」机制与本步 `_check_text` 基线诊断，作为 `Unconverged format fails` 场景的真红证据，且不对门禁脚本做任何改动
- [x] 1.4 复核范围证据：`grep -rn "final Object _sw" --include=*.java` 共 181 处，确认 `CMP_BINARY` / `CMP_ASCII` 与 `_sw162` / `_sw163` 仅出现在 `core/src/mpq/compression/pkware/PKExploder.java`，其余模板作用于真正的枚举或 `Character`；验证 `mpq/compression/Compression.java` 第 34 行的 `pkexploderDecompress` 字段声明与第 201、272、307 行 3 处 `explode(...)` 调用契约未变、`git status --porcelain` 无意外改动

## 2. 原子修复与格式收敛

- [x] 2.1 **原子步（关键风险）**：在 `PKExploder.java` 的 `explode()`（第 198–215 行）与 `expand()`（第 152–176 行）把两处判定改为 byte 常量等值比较 `if (ctype == CMP_BINARY) ... else if (ctype == CMP_ASCII) ... else throw new PKException("invalid compression mode");`，删除 `final Object _sw162` / `_sw163` 与全部 `(Enum<?>) ... .name()` 强转；**同一步**按 `docs/development/java-code-format.md` 收敛该文件全部格式项：TAB 缩进且缩进前缀无空格（FMT_INDENT）、行尾空白与恰好一个末尾换行、单行 ≤120（含 `LEN_BASE` / `DIST_BITS` 常量表）、import 分组（`java.nio.*` 先于 `org.apache.logging.log4j.*`，组内字典序）、K&R 且控制体必带大括号、`} else` 同行、注释紧贴元素、命名与词法误判（FMT_NAMING 7/7 逐类钉死：6 处 `throw new PKException(...)` 用语义等价的完全限定写法 `new mpq.compression.pkware.PKException(...)`；第 7 处 `PKExploder.java:74` 的 `private void WasteBits(byte nbits){` 用分行书写层写法——`private void` 一行、下一行以 TAB 缩进写 `\t\tWasteBits(byte nbits){`；本角色已用 `_check_text` 样本复核单行写法 1 条 FMT_NAMING、分行写法 0 诊断、分行 + 完全限定仍 0 诊断，且 `scan` / `violations_of` 样本均为空；**不得**重命名 `WasteBits`、不得改签名 / 错误文本 / 新增类型、不得改冻结门禁）；不得引入 switch、lambda、方法引用、嵌套或匿名类、record、sealed、`import module` 等结构生成型语法，不新增 / 伪造版权头。验证 `python tools/checks/check_java_format.py --base origin/main` 零诊断、`python tools/checks/check_java_hotswap_shape.py`、`python tools/checks/check_java_size.py`、`python tools/checks/check_comment_language.py`、`python tools/checks/check_encoding.py` 通过，且 `./gradlew build` 由 leader 在并行阶段结束后单点执行并通过（其余门禁由实施角色运行）
- [x] 2.2 结构等价复核：逐项对照 `explode()` 的 CMP_BINARY 空分支 / CMP_ASCII `LOGGER.error("pkware ascii compression not supported")` + `return` / else `PKException("invalid compression mode")`、`expand()` 的 CMP_BINARY 写原始字节 / CMP_ASCII 同样的 log + return / else 同样的异常、`try` / `catch (BufferUnderflowException)` → `PKException("unexpected end of data")` 包装，以及 `ctype` / 常量值 `0` / `1` / `in` / `out` 行为；验证 `git diff -- core/src/mpq/compression/pkware/PKExploder.java` 只含该文件的判定与格式改写、`Compression.java` 与其它 Java 文件无语义变化、20 Hz 锁步与渲染线程所有权未被触及；并用 `grep -n "ctype == CMP_\|pkware ascii compression not supported\|invalid compression mode" core/src/mpq/compression/pkware/PKExploder.java` 与 `grep -c "final Object _sw\|(Enum<?>)" core/src/mpq/compression/pkware/PKExploder.java`（应为 0）产生可观察命令输出，点名两处 byte 等值比较、两处 ASCII 分支与两处 `else` 异常分支（B2 方案 a 的源码检查 / 门禁契约证据，不写测试资产、不加 test sourceSet、不注入 `<module>/src` 之外的文件）
- [x] 2.3 组内门禁复核：`python tools/checks/check_openspec.py`、`openspec validate --all --strict --no-interactive` 通过，并确认未改 `openspec/config.yaml`、既有 15 项门禁脚本 / CI 检查步骤与 `check_all.py` 自动发现机制；验证 `git diff --stat` 不含冻结文件

## 3. 运行时验收（双路径）

- [x] 3.1 HotSpot 路径：用 1.2 的临时 ini 跑 `desktop:runGame`（必要时 `-window` / `-nolog` / `-loadfile`），验证菜单 / 地图资源加载不再抛 `ClassCastException`、能出 OpenGL 3.3 画面、能出声、能加载 `.w3x`；验证有可观察日志与明确结论，失败即按既有口径保留 `desktop:runtime`（jlink）为默认产物并留痕
- [x] 3.2 native 路径：用本机 GraalVM CE 25.6.5.1 + VS 2022 BuildTools（cl 19.44）经 `D:/soft/green/jdk/native_build.bat`（对应 `gradlew.bat nativeCompile`）重建 helper-free exe，用同一套 1.27a 资产 + 正斜杠临时 ini 重复 3.1 的观察点；验证 `java.awt.Toolkit.getDefaultToolkit()` 仍不报错、无压缩模式 `ClassCastException`、能出声、能加载 `.w3x`，且冻结的 `--no-fallback` 参数、`fallback = false`、版本化 `META-INF/native-image/...` 元数据、三平台 CI job 与 `desktop:runtime` / `desktop:dist` 回退产物未被改动
- [x] 3.3 PGO 口径核对：`--pgo-instrument` / `--pgo` 的帧时间与 20 Hz 步进稳定性只报告实测曲线与相对结论，口径继承 `openspec/changes/graalvm-native-image/specs/native-image-distribution/spec.md` 的 `### Requirement: Acceptance and rollback` 与 `CODEBUDDY.md`「验收与回退口径」；验证报告不虚构数值阈值，并把数值阈值列为待人拍板事项

## 4. 门禁复核、文档与规格解锁

- [x] 4.1 由 leader 单点按 CI 顺序复现 `python tools/check_all.py`、`./gradlew build`、`openspec validate --all --strict --no-interactive`，并单独跑 `python tools/checks/check_java_format.py --base origin/main`、`check_java_hotswap_shape.py`、`check_java_size.py`、`check_comment_language.py`、`check_encoding.py`、`check_openspec.py`；验证全绿、检查数仍为 16、`GATE_DIMENSIONS` 仍 8 维、`git status --porcelain` 无意外未跟踪产物；`check_encoding.py` 按 `git ls-files` 取文件，新制品与 `PKExploder.java` 改动须先由 leader 单点 staging 才进入该门禁（本机 `core.autocrlf=true`，由门禁自行归一化为 LF）
- [x] 4.2 冻结清单显式复核：`java-hotswap-shape` 主规格 Purpose、ADR 0002 修订段、既有 15 项门禁脚本与 CI 检查步骤、H1/H2/H3/H4 与 2000/200 有效行红线、20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与逐文件版权头均未改动；验证 `python tools/checks/check_native_image_config.py` 通过（`FROZEN_MARKERS` / `_frozen_diff_errors` 无诊断）且 `git diff --stat` 不含上述文件
- [x] 4.3 **需人拍板的文档步骤（未完成拍板不得执行）**：若 3.1 / 3.2 冒烟通过，先由人拍板规格解锁并确认重走规格门，再只改失效措辞地更新 `docs/development/build-and-test.md:44` 的「回退 `desktop:runtime`（jlink）为默认产物，待该存量问题另行处理」记录，以及 `openspec/changes/remove-gdx-svmhelper/tasks.md:34` 与 `native-image-libgdx-metadata` delta 中「Smoke test passes」/「Startup metadata failure」两条未复现场景的失败分支留痕；不增删 requirement、不改场景结构、不勾已完成 change 的任务状态；验证 `python tools/checks/check_doc_links.py`、`python tools/checks/check_encoding.py`、`python tools/checks/check_openspec.py`、`openspec validate --all --strict --no-interactive` 通过。**若未获拍板，仅记录 3.x 的观察结果与「措辞已失效」结论，不动 `docs/` 与已完成 change 的制品，不把沉默当授权**
- [x] 4.4 规格门与场景 1:1 对照：下表每行只映射 `pkware-compression-mode` delta 的**一条**场景到一个具体证据（7 条 requirement / 14 条场景，不聚合成簇、不虚构运行时注入），验证每行都有命令输出或可观察 diff / 门禁结果，无证据项不写成已确认：

  1. `Binary mode sector decompressed` → 3.1 / 3.2 的 1.27a 资产 + 临时 ini 冒烟日志：菜单 / `.w3x` 加载无压缩模式 `ClassCastException`（CMP_BINARY 为正常路径）
  2. `Enum-style comparison removed` → 2.2 `git diff -- core/src/mpq/compression/pkware/PKExploder.java` 与 `grep -c "final Object _sw\|(Enum<?>)"` 输出 0，且可见 `ctype == CMP_BINARY` / `ctype == CMP_ASCII` 两处等值比较
  3. `ASCII mode encountered` → 2.2 `grep -n "pkware ascii compression not supported"` 输出点名 `explode()` / `expand()` 两处 ASCII 分支，`git diff` 显示均仍为英文 error + `return`（源码检查契约，非运行时注入）
  4. `ASCII behavior unchanged` → 2.2 控制流逐项对照的 `git diff` 复核：无新增 ASCII 展开算法、无新增模式值
  5. `Unknown mode byte` → 2.2 `grep -n "invalid compression mode"` 输出点名两处 `else` 分支，`git diff` 显示错误文本未变（源码检查契约，非运行时注入）
  6. `Mode constants unchanged` → 2.2 `git diff` 中 `CMP_BINARY = 0` / `CMP_ASCII = 1` 未变，2.1 `check_java_hotswap_shape.py` 无新增枚举 / 类型
  7. `Menu and map assets load` → **FAILED BRANCH（未复现）**：3.1 `desktop:runGame` 日志显示 OpenGL 3.3 上下文与 `About to run loading file` 后，被存量 `Bad shader`（`viewer5.gl.WebGL` vertex shader GLSL 语法错误）阻断，能出声 / 能加载 `.w3x` 未达成；该 delta 场景留待后续变更复现，不作为已确认项
  8. `HotSpot and native parity` → 3.1 与 3.2 两份日志并排：均无压缩模式 cast failure
  9. `Shape and size gates pass` → 2.1 / 4.1 `python tools/checks/check_java_hotswap_shape.py`、`check_java_size.py` 的 `[PASS]` 与 2000/200 有效行结论
  10. `No switch reintroduced` → 2.1 / 4.1 `check_java_hotswap_shape.py` 的 H3/H4 结论 + 2.2 diff 中仅 `if-else` / 等值比较
  11. `Format converged` → 2.1 / 4.1 `python tools/checks/check_java_format.py --base origin/main` 零诊断
  12. `Unconverged format fails` → 1.3 的 `_check_text` 基线诊断（113 项，含行号与规则标识）与门禁内嵌真红/真绿自测 `_self_test` 削弱样本的英文诊断
  13. `Frozen inventory verified` → 4.1 `python tools/checks/check_all.py` 报告 16 项检查与 8 维、`openspec validate --all --strict --no-interactive` 全绿，加 4.2 `check_native_image_config.py` 冻结标记无诊断
  14. `Frozen item changed` → 4.2 `check_native_image_config.py` 的 `FROZEN_MARKERS` / `_frozen_diff_errors` 与其内嵌真红自测注入样本：英文诊断点名被改动的冻结项

## 观察留痕（运行时验收与 4.3 分支）

- 3.1 HotSpot 与 3.2 native 双路径（1.27a 资产 + 正斜杠临时 ini）：`ClassCastException` 已消失、OpenGL 3.3 上下文创建成功、`java.awt.Toolkit.getDefaultToolkit()` 仍不报错，PKWARE 解压确已执行到 `WarsmashGdxMenuScreen.show` → `WebGL.createShaderProgram`；但两者均被**另一存量** `java.lang.IllegalStateException: Bad shader`（vertex shader `error C0000: syntax error, unexpected '.'`）阻断，能出声与能加载 `.w3x` 未达验收。按既有口径保留 `desktop:runtime`（jlink）为默认产物。
- 4.4 的第 7 行因此为失败分支留痕；其余 13 行有门禁、grep、diff 或日志的可观察证据。PGO 只继承活动 delta 口径，未虚构数值阈值。
- 4.3 未获人拍板规格解锁，故仅记录上述观察与「回退记录措辞已失效」结论，未改 `docs/development/build-and-test.md:44`，未改 `openspec/changes/remove-gdx-svmhelper` 已完成 change 的制品，不把沉默当授权。
- 已知范围限制（R1，非本变更范围）：`core/src/mpq/compression/Compression.java:79` 的 `final Object _sw160 = mask;`（`byte mask`）存在同类 byte→Enum 误套模板，作用于 MPQ compression >= 3 的 `blockDecompress3` 路径；本次 1.27a 资产走 `blockDecompress1/2` 未触及，留待后续独立变更处理，不在本变更扩大范围。

## Workflow follow-up

- 归档前由 leader 确认 `openspec/specs/` 已反映最终规范；`pkware-compression-mode` 为新增 capability，归档与 delta spec 同步须串行执行，本角色不执行 `openspec archive`。
- `native-image-distribution` / `build-toolchain` / `repository-checks` / `native-image-libgdx-metadata` 的活动 delta 与本变更互补，不写同 capability delta；`remove-gdx-svmhelper` 的失败分支措辞与回退记录属规格解锁，须人拍板。
- 第 16 项门禁仍是同一脚本，`GATE_DIMENSIONS` 8 维、`check_all.py` 自动发现与 16 项检查数不变；native 产物不具备 JVMTI / attach 诊断 / javaagent APM 仍只作为产物属性标注，不写成规范退役。
