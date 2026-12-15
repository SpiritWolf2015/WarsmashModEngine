# Design

## Context

动机见 `proposal.md` 的 Why，需求契约见 `specs/changed-line-coverage-gate/spec.md`。现状与约束（本机只读测算与源码核对）：

- JaCoCo XML 具备行级数据：`<package name="...">/<sourcefile name="...">/<line nr="10" ci="0" mi="3" mb="0" cb="0"/>`；`ci` 为已覆盖指令数、`mi` 为未覆盖指令数。映射规则为 `<module>/src/<package>/<sourcefile>`，只有出现在 `<line>` 表里的行是「可覆盖行」；测试源码、注释/空行/import 不在表中。`fdfparser/build/generated-src` 的 ANTLR 输出、`shared/build/generated/sources/proto/main/java` 的 protoc 输出、`jassparser/src/net/warsmash/parsers/jass/SmashJassParser.java` 与 `SmashJassLexer.java` 属生成源码，`tools/warsmash.py` 已有版本化清单 `GENERATED_COVERAGE_FILES` / `GENERATED_COVERAGE_PACKAGES`（`--exclude-generated` 视图在用），应直接复用。
- 只读测算：`git diff --unified=0 60d63a58 -- '*.java'` 得到 19 个变更 Java 文件，但只有 3 条可覆盖变更行（均在 `core/src/com/etheller/warsmash/util/Vector4.java`），3 条已覆盖 → 100%；当前 `HEAD == origin/main`（`11c3cc63`），相对基线 0 条变更行 → SKIP。说明测试源码改动不进分母、小分母常见，必须设小改动豁免与显式 SKIP。
- `cmd_coverage` 先调用 `gradle_action(args, ["jacocoTestReport"])` 再读五个 XML，报告与当前工作树源码同批生成，行号可对齐；`cmd_verify` 的链为 `[cmd_check, cmd_openspec, cmd_coverage, cmd_build]`。`cmd_status` 已示范 `cli_path("git", ...)` + `execute(argv)` 列表形式与 `--dry-run` 语义，可复用。
- CI 现有 14 个 run 步骤：conventions job 跑 `python tools/check_all.py`、`check_git_boundary.py`、`check_subagent_workflow.py`、`check_native_image_config.py`、`check_java_format.py --base origin/main`、`openspec validate --all --strict --no-interactive`、`check_commit_messages.py --base origin/main`；build/verify job 跑 `./gradlew build` 与 `python tools/check_all.py`；**没有** `warsmash.py coverage` / `verify` 步骤。`check_native_image_config.py` 的 `FROZEN_CHECKS` 列出 15 项冻结脚本，并校验它们相对 `origin/main` 无 diff；`check_all.py` 自动发现、16 项检查数与 8 维度同样冻结。
- 既有门禁：`build.gradle` 的按模块 `coverageMinimums`（core 4.9%、shared 5.5%、server 25%、jassparser 2.5%、fdfparser 1.0%）与 `tools/warsmash.py` 的 `COVERAGE_MIN = 0.052`（整体行）。`--min` 是总行下限的诊断注入，`--exclude-generated` 是额外的手写源码诊断视图，均不参与门禁分母变更。
- 脚本约定：只用 Python 标准库、`subprocess` 列表形式且禁 `shell=True`、用 `sys.executable` 调 Python、注释与 docstring 中文、运行时诊断英文、UTF-8 无 BOM / LF；`check_script_conventions.py` 全量扫描 `tools/` 下 Python 脚本。
- 硬约束：可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行、中文注释与 `check_java_format.py` 增量 ratchet；不新增 `tools/checks/check_*.py`、不改 CI 步骤、不改 AOT 权威文本与依赖版本线；`git fetch` / `pull` 等远端同步命令仅程序员手动执行，AI 会话一律不得执行（`check_git_boundary.py` 与 `guard_git_remote.py` 三层强制）。
- 用户工作方式偏好：运维能力一律收敛到 `tools/warsmash.py`；阈值数值逐次人拍板；先起 OpenSpec change 规划、评审后再 apply。

## Goals / Non-Goals

**Goals:**

- 用 `git diff -U0` 与 JaCoCo 行级数据算出可复现的变更行覆盖率，输出英文逐文件与总数诊断。
- 让低于版本化下限的生产代码改动在本地 ops 链（`coverage` / `verify`）失败，并点名文件与未覆盖行号。
- 保持现有两套覆盖率门禁、冻结脚本、CI 步骤与源码规范不变，空/小改动显式 SKIP。

**Non-Goals:**

- 不设「项目整体 80%」目标，不追溯补测存量 UI / 渲染 / JASS 运行时大块，不改 `build.gradle` 的 `coverageMinimums` 或 `COVERAGE_MIN`。
- 不新增 `tools/checks/check_*.py`、不改 `check_all.py` 自动发现、不改 CI run 步骤（进 CI 需另起人拍板的变更）。
- 不引入新框架 / 依赖，不新增 Java 源码或测试源码，不改 20 Hz 锁步确定性与渲染线程状态所有权。

## Decisions

### D1 分母只取「被插桩的变更行」，与 Sonar / Codecov patch 同口径

`git diff --unified=0 <基线> -- '*.java'` 解析 `+++ b/<path>` 与 `@@ +start,count @@` 得到新增/修改行号；与 `<module>/src/<package>/<sourcefile>` 的 JaCoCo `<line nr>` 表相交，`ci>0` 记已覆盖。生成源码按 `GENERATED_COVERAGE_FILES` / `GENERATED_COVERAGE_PACKAGES` 排除；测试源码与非插桩行天然不在表中。基线用 `git merge-base origin/main HEAD` 解析后直接 `git diff -U0 <mergebase>`（不带第二 revision，覆盖已提交与工作区未提交改动，与 `check_java_format.py` 增量 ratchet 一致）。
- 备选：按文件/包聚合的「新代码覆盖率」。**不采纳**——需要维护源码目录到包的额外映射，且偏离变更行口径，诊断不能定位到行。
- 备选：用 `jacocoTestCoverageVerification` 的 `element = 'GROUP'` 做整体判定。**不采纳**——Gradle 默认按子项目校验，且无法读取 git diff，社区已确认不会自动得到项目级/变更级判定。

### D2 门禁只加在 `coverage` 子命令，默认开启并随 `verify` 生效

在 `cmd_coverage` 完成既有汇总与 `COVERAGE_MIN` 校验后追加变更行判定：英文输出 `COVERAGE: changed lines ...` / `OK:` / `SKIP:` / `ERROR:`，失败返回 2 并点名文件与未覆盖行号；新增 `--skip-changed-lines` 诊断开关（仅当次调用），`--dry-run` 不读 git 与 XML，`--min` 与 `--exclude-generated` 行为不变。版本化常量 `CHANGED_LINE_MIN`、`CHANGED_LINE_MIN_COVERABLE` 放 `tools/warsmash.py`，`COMMAND_GROUPS` 不新增子命令。
- 备选：新增 `tools/checks/check_changed_lines.py` 并让 `check_all.py` 自动发现。**不采纳**——15 项冻结脚本与 16 项检查数、CI 步骤口径明确禁止。
- 备选：改 `build.gradle` 挂 Gradle 任务进 `check`。**不采纳**——偏离「运维能力收敛到 warsmash.py」，且 Groovy 里解析 git diff 与 XML 成本高、会改变 CI build 行为。

### D3 空基线 / 小改动显式 SKIP，不做静默放行

基线不可解析、git 不可用、报告缺失沿用既有 `ERROR: coverage report missing for:` 语义（报告缺失是构建问题，不伪装 SKIP）；0 条可覆盖变更行、或可覆盖变更行少于 `CHANGED_LINE_MIN_COVERABLE` 时输出英文 `SKIP:` 并说明计数与原因，不阻断。该豁免类比 SonarQube 默认 fudge factor（新增可覆盖行 <20 时忽略覆盖率条件），避免 1–3 行分母下偶发未覆盖即失败；实测锚点正是 3 条可覆盖变更行。

### D4 下限数值待人拍板，两处同步

`CHANGED_LINE_MIN` 建议 0.80（与 SonarQube Sonar way「New code test coverage ≥80.0%」及 Google FSE'19 Level 4 changelist ≥80% 对齐），保守棘轮备选 0.60；`CHANGED_LINE_MIN_COVERABLE` 建议 20（与 Sonar fudge factor 一致）。**具体数值在 apply 前由人拍板**，拍板后同步 `tools/warsmash.py` 常量与 `docs/development/build-and-test.md` 的阈值记录并重新实测；未拍板前不擅自抬高，也不把门禁通过写成整体覆盖率达标。`build.gradle` 的 `coverageMinimums` 与 `COVERAGE_MIN` 不在本变更改动范围。

实施记录（阈值经人拍板）：`CHANGED_LINE_MIN = 0.80`、`CHANGED_LINE_MIN_COVERABLE = 20`。口径复现实测：相对 `origin/main` 为 0 条可覆盖变更行 → SKIP；相对 `60d63a58` 为 19 个变更 Java 文件中 3/3 条已覆盖（100%）但低于 20 条 → SKIP；临时注入 26 条未覆盖生产变更行时 0/26 → `ERROR:` 点名 416–441 行、退出码 2 且 `verify` 链在 `cmd_coverage` 停止（未执行 `cmd_build`），移除后恢复绿；另有 3 条小改动注入 → SKIP。两套既有分母实测仍为 5.81%（含生成源码）/ 6.09%（手写源码）行，分支 3.35% / 3.22%。

### D5 文档与冻结面口径

`docs/how-to/use-ops-script.md` 补 `coverage` 的新选项与 `verify` 链行为；`docs/development/build-and-test.md`「测试覆盖率」补变更行口径、SKIP 条件、两套既有门禁与「CI 不自动执行该门禁」的披露，维护四向 See also 与 `last_updated`。`git diff --stat` 不得含 `tools/checks/`、`.github/workflows/`、冻结脚本、AOT 元数据与依赖版本线。

## Risks / Trade-offs

- 行号漂移：`cmd_coverage` 先跑 `jacocoTestReport`，报告与源码同批生成；若手动改了源码却未重跑报告，行号可能错位 → 文档说明「先 build 再 coverage」，失败诊断给出文件与行号供人工核对，不静默吞掉。
- 小分母噪声：近期生产代码改动少且分母常为个位数 → `CHANGED_LINE_MIN_COVERABLE` 豁免 + 显式 SKIP，避免把门禁变成随机红灯。
- CI 生效范围：CI run 步骤冻结且不跑 `warsmash.py coverage`/`verify`，本门禁与既有 `COVERAGE_MIN` 一样属于本地 ops 链；这是明确的局限而非疏漏，要进 CI 需人拍板改 CI 步骤并同步第 16 项门禁标记，本变更不做。
- `origin/main` 基线由程序员推送更新，本变更只读 `git diff` / `git merge-base`，不执行任何远端同步命令；基线落后时最多多统计一些变更行，不会绕过门禁。
- 诊断质量：只统计「是否被触达」不判断断言质量；与 Fowler「覆盖率不是质量指标」的共识一致，文档需明确「门禁通过不代表测试充分」。

## Migration Plan

无数据或配置迁移。实施顺序：阈值拍板 → `warsmash.py` 常量与 diff/XML 统计（D1）→ 门禁接线与诊断（D2/D3）→ 边界与真红注入验证 → 两套既有门禁回归（D4）→ 文档同步（D5）→ 集成验收（`python tools/check_all.py`、`python tools/warsmash.py check` / `verify`、`./gradlew build`、`openspec validate --strict add-changed-line-coverage-gate`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`）→ 本地提交（不推送）。回退策略：门禁实现、阈值同步与文档同步分别是独立本地提交，可分别 revert；`--skip-changed-lines` 提供当次诊断绕过，不需要回退代码。

## Architecture Principles Compliance

- **SRP**：变更行统计、门禁判定与诊断集中在 `coverage` 子命令的少量新函数，既有汇总与 `COVERAGE_MIN` 判定不改，触及且方向正确。
- **OCP**：通过新增选项与常量扩展 ops 入口，不修改 `check_all.py` 自动发现、门禁扩展点或 CI 步骤，触及。
- **LSP**：不新增继承层次、不改 `DataSource` / `CUnit` 等接口契约，未触及。
- **DIP**：统计依赖 `git diff` 与 JaCoCo XML 的结构化输出，不依赖具体资产路径或 OpenGL 上下文，触及且方向正确。
- **ISP**：不新增或拆分接口，未触及。
- **LoD**：只读 `<line>` 计数器与 diff 行号，不深入被测类内部协作对象，触及。
- **CARP**：复用 `GENERATED_COVERAGE_*`、`cli_path` / `execute`、`cmd_verify` 链与既有诊断前缀，不引入新框架，触及且方向正确。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。
