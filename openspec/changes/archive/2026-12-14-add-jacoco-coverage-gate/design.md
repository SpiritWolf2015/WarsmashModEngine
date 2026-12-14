# Design

## Context

动机见 `proposal.md` 的 Why，需求契约见 `specs/test-coverage-tracking/spec.md`。当前状态与约束：

- 一次性探针（临时 Gradle init script + JaCoCo 0.8.16）实测：总行覆盖率 3.57%（4061/113616）、指令 3.10%、分支 1.78%、方法 3.24%、类 5.97%；分模块行覆盖率为 core 2.70%、shared 5.93%、server 29.26%、jassparser 3.08%、fdfparser 1.32%，desktop 无测试且报告 SKIPPED。59 个 `@Test` 分布在 36 个测试/辅助文件中。分母包含 ANTLR 生成源码（`FDFParser` / `FDFLexer`）与 protoc 输出，故数值结构性偏低。
- `tools/check_all.py` 自动发现 `tools/checks/check_*.py`，当前 16 项检查 / 0 issues；`check_native_image_config.py` 的 `FROZEN_CHECKS` 列出 15 个冻结脚本，`GATE_DIMENSIONS` 为 8 维，并静态校验权威文本、`build.gradle` 版本线、CI 的 14 个 run steps 与冻结文件相对 `origin/main` 无 diff。`check_subagent_workflow.py` 也校验 CI 文本与 `tools/check_all.py`。因此新增第 17 项 check 脚本会改变冻结口径中的「16 项检查数」，需逐次人拍板，本变更不采用。
- CI 的 `build` job 已执行 `./gradlew build`，`conventions` job 执行 `python tools/check_all.py` 与若干显式门禁；不改 CI 步骤即可让覆盖率门禁随 Gradle `check` 生效。
- `tools/warsmash.py` 用 argparse 子命令 + `set_defaults(func=...)` 分派，已有 `test` / `check` / `java-format` / `openspec` / `verify`；`COMMAND_GROUPS` 维护命令速查分组；运行输出英文、注释与 docstring 中文、仅用标准库、外部命令列表形式调用。项目约定新增运维能力一律收敛到该脚本。
- 依赖取最新稳定线：Maven Central `org.jacoco:org.jacoco.agent` metadata 的 `<latest>` / `<release>` 均为 0.8.16；JDK 25 下的探针已实测通过。JaCoCo 按上游声明为 EPL-2.0，仅作构建期工具，不进入分发产物。
- 硬约束：可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行、中文注释与英文运行输出、UTF-8 无 BOM / LF、`check_java_format.py` 增量 ratchet；AOT 的 `--no-fallback`、版本化 reachability 元数据、三平台 CI job、冻结的 15 项检查与 16 项检查数 / 8 维度 / `check_all.py` 自动发现一律不动。本变更不改任何 `.java` 源码，故 H1/H2/H3/H4 与热更子集、锁步确定性、渲染线程状态所有权均不触及。

## Goals / Non-Goals

**Goals:**

- 把覆盖率从「一次性探针」变成常规构建产出、可重复汇总与阻止倒退的门禁。
- 在不新增 `tools/checks/check_*.py`、不改 CI 步骤与冻结门禁的前提下接入。
- 用中文文档固化口径、实测基线与阈值，避免把 3.57% 误读为已测功能通过率。

**Non-Goals:**

- 不提升覆盖率本身、不新增业务单测、不重排测试结构。
- 不把 `repository-checks` 等主规格的既有需求改写为「17 项检查」，不新增第 17 项 check 脚本。
- 不上传覆盖率报告到 CI artifact、不引入覆盖率 SaaS / 新框架 / 游戏运行时依赖。
- 不改 native-image 元数据、jlink / fat jar 回退产物、AOT 冻结面与依赖版本线。

## Decisions

### D1 门禁落在 Gradle `check` 链与 `warsmash.py coverage`，不新增 check 脚本

根 `build.gradle` 的 `allprojects { plugins.withId('java') { ... } }` 应用 Gradle 内置 `jacoco` 插件，配置 `jacocoTestReport`（XML）与 `jacocoTestCoverageVerification`（按模块最小行覆盖率），并让 `check` 依赖两者；`./gradlew build` 因此自动产出报告并执行阈值校验。`tools/warsmash.py` 新增 `coverage` 子命令做汇总与英文诊断，并接入 `verify` 链与 `COMMAND_GROUPS`。
- 备选：新增 `tools/checks/check_coverage.py` 作为第 17 项门禁。**不采纳**——`check_all.py` 自动发现会让检查数变 17，与 AOT 冻结口径「16 项检查数不变」冲突，且需逐次人拍板；冻结脚本与 CI 步骤也不得改。
- 备选：在 CI 增加 `Run coverage gate` 步骤。**不采纳**——`check_native_image_config.py` 校验 CI 的 14 个 run steps，新增步骤会破冻结标记；复用既有 `./gradlew build` 即可。

### D2 JaCoCo 取最新稳定线 0.8.16，显式固定 `toolVersion`

在根 `build.gradle` 的 `ext` 增加 `jacocoVersion = '0.8.16'`，`jacoco { toolVersion = jacocoVersion }` 应用于所有 Java 子项目；Gradle 9.3 内置 jacoco 插件负责 agent 与 report/verification 任务。探针已验证 JDK 25 下 0.8.16 可正常 instrument 与出报告。
- 备选：不固定版本，用 Gradle 默认。**不采纳**——默认版本随 Gradle 变化，指标不可复现，且不符合「依赖取最新稳定线」偏好。
- 备选：只用临时 init script 手工跑。**不采纳**——不满足「可追踪指标」。

### D3 阈值采用保守 ratchet 下限，不虚构提升

`jacocoTestCoverageVerification` 为每个模块设 `LINE / COVEREDRATIO` 下限：core 0.025、shared 0.055、server 0.25、jassparser 0.025、fdfparser 0.010；`warsmash.py` 的 `COVERAGE_MIN` 设总行覆盖率下限 0.030。各值均低于实测（2.70% / 5.93% / 29.26% / 3.08% / 1.32% / 总 3.57%），留 0.2–4 个百分点余量，只阻止「覆盖归零 / 大幅倒退」，不声称覆盖率提升。`coverage` 子命令提供 `--min` 仅用于真红注入验证，默认下限不随之改变。
- 备选：设高阈值推动补测。**不采纳**——现状 3.57% 会让 CI 立刻变红，且本变更 Non-Goals 明确不新增业务单测。
- 备选：不设数值下限，只校验报告存在。**不采纳**——无法阻止覆盖率静默倒退，不构成「门禁」。
- 阈值数值属**待人拍板**项：如需调整，须同步根 `build.gradle`、`tools/warsmash.py` 常量与 `docs/development/build-and-test.md` 的记录，并重新实测基线。

### D4 `coverage` 子命令用标准库解析 XML，输出英文诊断

`cmd_coverage(args)` 调用 `./gradlew jacocoTestReport`（复用现有 `gradle_action` 与 `--dry-run`），用 `xml.etree.ElementTree` 读取 5 个 `<module>/build/reports/jacoco/test/jacocoTestReport.xml` 的 `counter` 元素，输出逐模块与汇总的行/分支 `covered/total` 与百分比，低于 `COVERAGE_MIN` 时输出 `ERROR: ...` 并返回非零。`verify` 的 steps 在 `check` / `openspec` 之后追加 `coverage`；`COMMAND_GROUPS` 的 checks 组加入 `coverage`。报告落在各自 `build/` 下，被 gitignore，不入库。
- 备选：解析 HTML 报告或用第三方库。**不采纳**——HTML 不便机器读取，第三方库违反「仅用标准库且跨平台」。

### D5 文档与许可登记按项目口径同步

`docs/development/build-and-test.md` 增「测试覆盖率」小节（命令、口径含生成源码、实测基线 3.57% 与阈值），`docs/how-to/use-ops-script.md` 命令速查补 `coverage`，`docs/development/licensing.md` 表格登记 JaCoCo 0.8.16（EPL-2.0，构建期工具，不进分发产物，与 ADR 0003 的构建期元数据源口径一致）；三篇更新 `last_updated`，四向 See also 保持有效链接。
- 备选：只在 design 里记录、不改 docs。**不采纳**——运维入口新增子命令必须同步命令速查，且许可复核要求逐项登记新增依赖。

## Risks / Trade-offs

- [3% 下限只能阻止归零或大幅倒退，不能推动覆盖率提升 → 文档如实写明「ratchet 下限」口径，不把门禁通过写成覆盖率达标，也不虚构通过结论；提升覆盖率另起 change。
- [分母含 ANTLR / protoc 生成源码，parser 模块数值被结构性拉低 → 文档明确口径；按模块设阈值而非全局单一高阈值，避免 fdfparser 1.32% 误报失败。
- [新增 Gradle 插件可能改变构建耗时或与冻结版本线检查冲突 → `check_native_image_config.py` 只校验 `build.gradle` 中既有版本线字样与冻结标记，插入 jacoco 配置不移除任何 marker；实施后跑 `python tools/checks/check_native_image_config.py` 与 `python tools/check_all.py` 确认 16 项检查数、8 维度、CI 步骤数不变。
- [`coverage` 的 `--min` 可被用于绕过门禁 → 仅作为诊断参数，默认值版本化在脚本常量中，文档不鼓励调低；真红注入后立即恢复。
- [JaCoCo 报告产物可能被误提交 → 用 `git status --short` 与 `git diff --stat` 核对无报告文件入库，报告路径位于各模块 `build/` 下。

## Migration Plan

无数据或配置迁移。实施顺序：先改根 `build.gradle` 并验证 `./gradlew build` 产出 5 个 XML 且 verification 通过；再在 `tools/warsmash.py` 加 `coverage` / `verify` / `COMMAND_GROUPS` 并做真红 / 真绿注入；再同步三篇文档与许可登记；最后跑 `python tools/warsmash.py check`、`python tools/warsmash.py verify`、`openspec validate --strict`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`，按项目流程本地提交（不推送）。回退策略：Gradle 接线、运维子命令与文档彼此独立，可分别 revert 对应本地提交；若 JaCoCo 与未来 JDK / Gradle 组合不兼容，只需调整 `jacocoVersion` 并重新实测基线。

## Architecture Principles Compliance

- **SRP**：根 `build.gradle` 只新增覆盖率接线，`warsmash.py coverage` 只负责报告汇总与阈值诊断，文档只负责口径固化，未把门禁逻辑混进 simulation 或渲染代码，触及且方向正确。
- **OCP**：通过 `plugins.withId('java')` 与 `COMMAND_GROUPS` 扩展现有扩展点，不修改 `check_all.py` 自动发现与冻结门禁脚本，触及且方向正确。
- **LSP**：不新增继承层次、不改 `DataSource` / `CUnit` 等接口契约，未触及。
- **DIP**：`coverage` 子命令依赖 XML 计数这一抽象口径，不依赖 Gradle 报告实现细节，触及且方向正确。
- **ISP**：不新增或拆分接口，未触及。
- **LoD**：`coverage` 只读各模块 XML 的 counter 元素，不深入 JaCoCo 内部类结构，触及。
- **CARP**：复用既有 `gradle_action` / `cmd_verify` / `COMMAND_GROUPS` 与 Gradle 内置 jacoco 插件，不引入继承或新框架，触及且方向正确。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。
