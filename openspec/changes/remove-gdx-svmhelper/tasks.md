# Tasks

## 1. 规格门与前置

- [ ] 1.1 由人拍板本变更的四件套，并确认同步活动 `graalvm-native-image`（in-progress 7/13）制品文本属于规格解锁、需重走规格门；记录结论后验证 `openspec validate remove-gdx-svmhelper --strict` 通过、`python tools/checks/check_openspec.py` 通过；不得把沉默当授权，不得在本步执行归档或任何远端同步
- [ ] 1.2 复现并记录对照实验基线：确认 `gdx-svmhelper` 2.0.1 的 `AnnotationFeature.beforeAnalysis` 在 GraalVM 25 抛 `NoSuchMethodError`、临时移除依赖后可产出 `warsmash.exe`、启动期报 `NoSuchMethodError: java.awt.Toolkit.getDefaultToolkit()`；同时记录 `--no-fallback` 在 GraalVM 25 已废弃且无效果，缺失暴露机制是封闭世界 AOT + `fallback = false` + 版本化元数据 + 冒烟/门禁检查；验证有可观察输出且不改任何 Java 源码、`./gradlew build` 仍可用

## 2. 构建接线与依赖移除（含原子门禁前置）

- [ ] 2.1 **原子步（B1 前置）**：从根 `build.gradle` 移除 `implementation("io.github.berstanio:gdx-svmhelper:$svmHelperVersion") { ... }` 块、`svmHelperVersion = '2.0.1'` 常量与「排除其内置的 GraalVM 22.3.1 svm」注释，保留 GraalVM 25.6.5.1 / Native Build Tools 1.1.20 / reachabilityMetadataVersion 1.0.24 / LWJGL 3.3.6 四条版本线；**同一步**在 `tools/checks/check_native_image_config.py` 中删去 `VERSION_MARKERS` 的 `svmHelperVersion = '2.0.1'` 条目（剩 4 条）、在 `_version_errors` 增加 `svmHelperVersion` / `gdx-svmhelper` 残留的英文诊断、调整 `_self_test`：保留削弱 `VERSION_MARKERS[0]` 的「version lines」真红样本，新增「注入 `svmHelperVersion` 必须被点名」的注入样本。验证无 `gdx-svmhelper` / `svmHelperVersion` / `svm:22.3.1` 残留、`python tools/checks/check_native_image_config.py` 通过、`./gradlew build` 与 `python tools/checks/check_encoding.py` 通过；本步前后任一时刻 `python tools/checks/check_all.py`（leader 单点）不得出现 `[FAIL] check_native_image_config`
- [ ] 2.2 在 `desktop/build.gradle` 的 `graalvmNative` 扩展中确认 `graalvmNative.agent` 与 `config-merge-dir` 合并接线、`metadataRepository { version = rootProject.ext.reachabilityMetadataVersion }`（1.0.24）、冻结的 `--no-fallback` 参数、`fallback = false`、`configurationFileDirectories`、`nativeImageClasspath` 与三平台 `.*\.(so|dll|dylib)` 资源模式；验证 `./gradlew nativeCompile --dry-run` 或实际构建能列出参数、冻结参数与 `fallback = false` 未被削弱、`desktop:runtime` 与 `desktop:dist` 仍可产出
- [ ] 2.3 用 `./gradlew nativeCompile` 产出 helper-free 可执行文件（本机 GraalVM CE 25.6.5.1 + VS 2022 cl 19.44），确认构建不再出现 Feature 内部 API 错误；验证 `./gradlew build` 通过且 `python tools/checks/check_java_hotswap_shape.py`、`python tools/checks/check_java_size.py` 无新增违规

## 3. tracing agent 与版本化元数据（本段不做门禁断言）

- [ ] 3.1 用 tracing agent 覆盖菜单 / 加载地图 / 联机 / 存档四条路径，`config-merge-dir` 合并后落 `desktop/src/main/resources/META-INF/native-image/warsmash` 的版本化配置；验证四路径均有采集输出、合并不丢条目且 `python tools/checks/check_encoding.py` 通过
- [ ] 3.2 在 `reachability-metadata.json` / `reflect-config.json` / `jni-config.json` / `resource-config.json` / `proxy-config.json` 与资源清单补齐 AWT Toolkit（`java.awt.Toolkit.getDefaultToolkit()` 所需 JNI / 反射）、LibGDX 内部反射目标、LWJGL JNI 条目与四路径代表性标记，并保留 `BLPReaderSpi` / `BLPWriterSpi`、`META-INF/services`、Gson 注册类型、`resources/Icon*.png`、log4j2 配置与按平台原生库模式；验证条目可逐条读出且 `python tools/checks/check_encoding.py` 通过；门禁断言后移到 4.1 / 5.1，AWT 启动期断言后移到 6.1
- [ ] 3.3 逐项收缩 `-H:Preserve` 脚手架，确认无长期保留的 `-H:Preserve=all`；验证 `./gradlew build` 与 `python tools/checks/check_encoding.py` 通过、元数据清单条目可被逐条读出（点名验证在 4.1 / 6.2）

## 4. 第 16 项门禁标记扩展与真红验证

- [ ] 4.1 **原子步（方案 a）**：在 3.1 / 3.2 内容已就位后，同一原子步扩展 `tools/checks/check_native_image_config.py` 的 `METADATA_MARKERS`（AWT/Toolkit、LibGDX、LWJGL、四路径代表性标记）、`BUILD_MARKERS`（`desktop/build.gradle` 已存在的字面量 `agent {`、`metadataCopy {`、`mergeWithExisting = true`；若某个字面量缺失须在本步同原子补齐后再加标记），并为每个被检维度补真红注入 / 真绿自测样本（`_self_test` 的 `expect_hit` 点名对应英文 label）；`AUTHORITY_MARKERS` 的 helper-free 依赖线与 tracing agent 元数据线由 5.1 与权威文本同原子步加入。**不改** `GATE_DIMENSIONS` 8 维、`FROZEN_CHECKS` 15 项、`FROZEN_MARKERS`、`check_all.py` 自动发现机制与既有 15 项门禁脚本 / CI 检查步骤；`inspected` 项数由常量长度动态统计、不硬编码。验证 `python tools/checks/check_native_image_config.py` 通过、`python tools/checks/check_script_conventions.py` 通过
- [ ] 4.2 真红注入（只削弱被检内容、**不删门禁标记**，否则门禁会停止检查而非报 `[FAIL]`）：(i) 向根 `build.gradle` 注入 `svmHelperVersion` / `gdx-svmhelper` 残留；(ii) 从版本化配置删一条 AWT/Toolkit 元数据模式；(iii) 从 `desktop/build.gradle` 删 `agent {` / `metadataCopy {` / `mergeWithExisting = true` 接线；(iv) 从 `desktop/build.gradle` 去掉冻结的 `'--no-fallback'` 构建参数；(v) 从根 `build.gradle` 删一条剩余版本线。逐项确认 `python tools/checks/check_all.py`（leader 单点）报 `[FAIL] check_native_image_config` 且英文诊断点名缺失项，恢复后检查数仍为 16、`GATE_DIMENSIONS` 仍 8 维、`git status --porcelain` 无注入残留；此步为「Coverage path missing」「Metadata entry removed」「Weakened version marker set」「Deprecated flag does not mask gaps」提供机械支撑

## 5. 权威文本、许可与活动制品同步

- [ ] 5.1 **原子步（B2 收尾 + R1 复核）**：同步 `CODEBUDDY.md`「GraalVM Native Image AOT 产物」小节的依赖线（去掉 `gdx-svmhelper` 2.0.1、写入 helper-free 依赖线与 `graalvmNative.agent` + `metadataRepository` 1.0.24 的 tracing agent 元数据线）、`docs/development/build-and-test.md` 的 native 任务说明；**`openspec/config.yaml` 的 context / rules 已在规格门阶段预同步为目标态，此处仅复核**目标态措辞与 `openspec instructions` 注入一致，不重复改写。同原子步把上述两条权威文本标记加入 `AUTHORITY_MARKERS` 并补 `_self_test` 注入样本。验证 `python tools/checks/check_native_image_config.py` 通过（B1 中后移的门禁断言在此收口）、`python tools/checks/check_doc_links.py`、`python tools/checks/check_encoding.py` 通过
- [ ] 5.2 更新 `docs/development/licensing.md` 许可表与 ADR 0003 决策段：登记「不再随 AOT 产物分发 `gdx-svmhelper`」，另补两条许可登记行——「reachability metadata repository（`graalvm-reachability-metadata` 1.0.24）：构建期元数据版本源，按上游声明登记，不随运行时产物分发」与「GraalVM Native Image tracing agent（`graalvmNative.agent`）：随 GraalVM CE / Native Build Tools 提供的构建期工具，不进入分发产物」；**核实 `1.0.24` 对照 release metadata 为与 GraalVM 25 兼容的最新稳定线（排除 RC / 预览）并记录结论，若非最新则同步 `VERSION_MARKERS`、许可表与 spec delta 的规格时点版本**；保留 GraalVM CE / GFTC 与 AGPL-3.0 复核结论，ADR 状态保持 `proposed`。验证 `python tools/checks/check_doc_links.py`、`python tools/checks/check_encoding.py` 通过且描述与 `CODEBUDDY.md` 无冲突
- [ ] 5.3 同步 `openspec/changes/graalvm-native-image/` 四件套内提到 `gdx-svmhelper` 与 D2 版本线的文本（proposal / design 的 D2 / tasks 2.1 / `native-image-distribution` delta 的「libGDX helper version」场景措辞）与 proposal 的规格解锁标记，只改失效措辞、不增删 requirement、不改场景结构、不勾任务完成状态；验证 `openspec validate --all --strict --no-interactive`、`python tools/checks/check_openspec.py`、`python tools/checks/check_encoding.py` 通过
- [ ] 5.4 显式复核冻结清单：`java-hotswap-shape` 主规格 Purpose、ADR 0002 修订段、既有 15 项门禁脚本与 CI 检查步骤、H1/H2/H3/H4、2000/200 有效行红线、20 Hz 锁步固定步长、渲染线程状态所有权与转写文件版权头均未改动；验证 `git diff --stat` 不含上述冻结文件、`python tools/checks/check_native_image_config.py` 通过

## 6. 验收与回退

- [ ] 6.1 用带冻结 `--no-fallback` 参数、由 `fallback = false` 拒绝 fallback image 的 helper-free 可执行文件做启动冒烟：本机 1.27a 资产 + 临时 ini（路径正斜杠），验证能启动、能出 OpenGL 3.3 画面、能出声、能加载 `.w3x`，且 `java.awt.Toolkit.getDefaultToolkit()` 不再报错；缺失暴露由封闭世界 AOT + 版本化元数据门禁 + 本冒烟完成；失败即记录回退 `desktop:runtime`（jlink）为默认产物，验证有可观察输出与明确结论
- [ ] 6.2 **验收阈值来源（R4）**：`--pgo-instrument` / `--pgo` 的帧时间与 20 Hz 步进稳定性只报告实测曲线与相对结论，**不虚构数值阈值**；口径显式继承活动 delta `openspec/changes/graalvm-native-image/specs/native-image-distribution/spec.md` 的 `### Requirement: Acceptance and rollback`（`#### Scenario: Performance regression`）、`#### Scenario: Smoke test passes` 与 `CODEBUDDY.md`「验收与回退口径」，该处只给口径未给数值阈值，数值阈值须由人拍板或后续独立变更定义。并对照 `native-image-libgdx-metadata` delta 的**全部 15 条场景**逐条复现并留痕：
  - Helper-free build → 2.3 的 `nativeCompile` 输出无 `NoSuchMethodError`
  - Helper reintroduced → 4.2 (i) 向根 `build.gradle` 注入残留 + `_version_errors` 英文诊断
  - Traced configuration complete → 3.1 四路径采集输出 + 6.1 冒烟
  - Coverage path missing → 4.1 `BUILD_MARKERS` 字面量 / 四路径代表性标记 + 4.2 (iii) 删 `desktop/build.gradle` 接线注入
  - Repository version pinned → 5.2 版本核实 + `VERSION_MARKERS` 的 `reachabilityMetadataVersion`
  - Repository version weakened → 4.2 (v) 注入 + 英文诊断
  - AWT Toolkit resolved → 6.1 冒烟的 `getDefaultToolkit()` 观察点
  - Metadata entry removed → 4.1 `METADATA_MARKERS` + 4.2 (ii) 注入
  - Consistent repository → 4.1 / 5.1 门禁通过 + 16 项检查数与 `inspected` 报告
  - Weakened version marker set → `_self_test`「version lines」+ 4.2 (v) 注入
  - Smoke test passes → 6.1
  - Startup metadata failure → 6.1 失败分支 → 回退 jlink 记录
  - Deprecated flag does not mask gaps → 4.2 (ii)（保留 `--no-fallback` 仍 `[FAIL]`）+ 6.1
  - Consistent authority text → 5.1 `AUTHORITY_MARKERS` + 门禁通过
  - Frozen constraint changed → 5.4 `FROZEN_MARKERS` / `_frozen_diff_errors` 与门禁内嵌自测
- [ ] 6.3 按 CI 顺序由 leader 单点复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`，验证全绿且检查数仍为 16、`GATE_DIMENSIONS` 仍 8 维、`git status --porcelain` 无意外未跟踪产物

## Workflow follow-up

- 归档前由 leader 确认 `openspec/specs/` 已反映最终规范；`native-image-libgdx-metadata` 为新增 capability，`graalvm-native-image` 的两份活动 delta 与本变更互补，归档与 delta 同步须串行执行。
- `subagent-workflow` 的 `repository-checks` MODIFIED delta 仍未归档；本变更不写该 capability 的 delta，覆盖清单由后续独立变更同步。
- 第 16 项门禁仍是同一脚本，`GATE_DIMENSIONS` 8 维、`check_all.py` 自动发现机制与 16 项检查数不变；`--no-fallback` 在 GraalVM 25 已废弃且无效果，仅作冻结构建参数保留；native 产物不具备热更 / attach 诊断 / javaagent APM 仍只作为产物属性标注，不写成规范退役。
