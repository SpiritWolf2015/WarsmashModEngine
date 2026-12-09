# Tasks

## 1. 活动 change 的规格与四件套口径修订

- [x] 1.1 修订 `openspec/changes/graalvm-native-image/specs/native-image-distribution/spec.md` 的 `### Requirement: Acceptance and rollback` 与 `#### Scenario: Performance regression`：去掉 "after profile-guided builds" 与以 PGO 比较为 WHEN 的表述，改为「直接实测 native 与 HotSpot 的帧时间与 20 Hz 步进稳定性、只报实测曲线与相对结论」；不新增 requirement、不改其它场景。验证 `openspec validate --strict` 通过，且 `grep -c "pgo-instrument\|--pgo" openspec/changes/graalvm-native-image/specs/native-image-distribution/spec.md` 为 0
- [x] 1.2 修订 `openspec/changes/graalvm-native-image/tasks.md:28` 的 5.3：把 `--pgo-instrument` / `--pgo` 重建要求替换为直接实测对比与「启动 / OpenGL 3.3 / 音频 / 加载地图」冒烟，明确不设数值阈值、不达标记录回退 jlink；验证 `openspec status --change graalvm-native-image` 的任务数仍为 13，且 5.3 仍为未完成项直至复测
- [x] 1.3 修订 `openspec/changes/graalvm-native-image/design.md:48`（D8）、`:69`（风险项）与 `proposal.md:18`（验收与回退）：改为实测对比口径，并如实记录开源工具链无 PGO、无 GraalNN / ML 静态 profile 推断、CE 下 `-O3`≡`-O2`；验证 `git diff` 只含这三处文本且 `python tools/checks/check_encoding.py` 通过

## 2. 权威文本与文档同步

- [x] 2.1 修订 `CODEBUDDY.md` 的「GraalVM Native Image AOT 产物」小节「验收与回退口径」：把 `--pgo-instrument` / `--pgo` 改为直接实测帧时间与 20 Hz 步进稳定性对比、只报实测曲线与相对结论；保留小节标题使 `check_native_image_config.py:43` 的 AUTHORITY_MARKERS 仍匹配，不改「Java 源码与架构原则」「注意事项」既有表述。验证 `python tools/check_all.py` 输出 `[PASS] check_native_image_config` 且 `git diff CODEBUDDY.md` 只含该小节
- [x] 2.2 同步 `docs/development/build-and-test.md` 的「能力边界与验收」段与 2026-12-09 验收复测结论、`docs/development/roadmap.md:96` 的完成标准、`docs/explanation/decisions/0003-graalvm-native-image.md:27` 的许可复核约束；保留 `desktop:runtime`（jlink）为默认产物与 ADR `proposed` 结论，不回溯改 `:44` 的失败分支措辞。验证 `python tools/checks/check_doc_links.py`、`python tools/checks/check_encoding.py` 通过且 `grep -c -- "--pgo-instrument\|--pgo" docs/development/build-and-test.md docs/development/roadmap.md` 为 0
- [x] 2.3 在 `docs/development/build-and-test.md` 的构建参数段补一句 `-O3` 说明：GraalVM CE 下与 `-O2` 等价，保留该参数是因为第 16 项门禁静态校验 `desktop/build.gradle` 含 `'-O3'`，不构成 PGO 平替；不删参数、不改 `tools/checks/check_native_image_config.py` 的 BUILD_MARKERS 与内嵌自测。验证 `python tools/check_all.py` 的 16 项检查数与 8 维度不变、`git status --porcelain` 无门禁脚本变更

## 3. 规格门与门禁集成核对

- [x] 3.1 按 CI 顺序复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`，确认全绿且检查数仍为 16；验证 `git status --porcelain` 无意外未跟踪产物
- [x] 3.2 核对冻结面：`git diff --stat` 不含既有 15 项门禁脚本、CI 检查步骤、`java-hotswap-shape` 主规格、ADR 0002 修订段、Java 源码、20 Hz 锁步与渲染线程所有权表述；`grep -n "GATE_DIMENSIONS\|'-O3'\|验收与回退口径" tools/checks/check_native_image_config.py` 显示 marker 未削弱；验证 `python tools/checks/check_subagent_workflow.py` 与 `python tools/checks/check_git_boundary.py` 通过

## 4. 按新口径完成验收复测与场景对照

- [x] 4.1 用本机 1.27a 资产 + 正斜杠临时 ini，对 native 与 HotSpot 双路径采集帧时间与 20 Hz 步进稳定性的实测曲线与相对结论，并复现「启动 / OpenGL 3.3 / 音频 / 加载地图」冒烟；若双路径阻断导致无可观察输出，按失败分支如实记录真实文件与行号，不虚构数值阈值。验证验收报告含可观察输出或明确的失败分支留痕，且 `desktop:runtime`（jlink）仍为默认产物、`desktop:dist` 保留
- [x] 4.2 按 `specs/native-image-measured-acceptance/spec.md` 的 6 个 requirement / 12 个场景逐条做「场景 → 检查或可观察输出」对照，明确记录峰值吞吐非硬指标、数值阈值按「只报实测曲线与相对结论」口径、优化旋钮只用开源项（Serial GC 堆调优与 `-march=native`）、不引入 Leyden AOT Cache / Oracle GraalVM / Liberica NIK 变更；验证每个场景有对应命令输出或静态检查
- [x] 4.3 在验收报告中如实披露规格解锁后续项：主 `openspec/specs/native-image-awt-raster-jni/spec.md:78`、`:native-image-reflection-pool-metadata/spec.md:78` 与已完成 / 已归档 change 的 `--pgo-instrument` / `--pgo` 历史措辞未回溯整改，THEN 的「只报实测曲线与相对结论、数值阈值待人拍板」口径仍成立；验证报告文本无数值阈值且列出该披露

## Workflow follow-up

- 归档前确认 `openspec/specs/` 已反映最终规范：`native-image-measured-acceptance` 为新增 capability，`native-image-distribution` 由 `graalvm-native-image` 活动 ADDED delta 同步；`java-hotswap-shape` 主规格按用户要求冻结、无 delta。
- 归档与 delta 同步由 leader 串行执行；默认产物是否切回 native 属后续编排层决策，本变更不自动提升。
- 代表性对局的具体采集方式、是否换 Liberica NIK、已归档文本历史措辞是否回溯整改，均为 design.md Open Questions 中可延后项，不改变本变更的规格与任务拆分；本变更不执行任何远端同步动作。
