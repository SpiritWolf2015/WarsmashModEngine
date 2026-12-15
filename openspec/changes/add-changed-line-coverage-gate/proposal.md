# Proposal

## Why

项目整体行覆盖率仅 5.81%（含生成源码）/ 6.09%（手写源码），按 Fowler「低于一半是麻烦信号」和 Google 项目覆盖率中位数约 85% 的口径确实偏低；但存量是转写而来的 UI/渲染/JASS 大块，强依赖图形上下文，无法靠单测在短期内把整体拉到 60–80%。业界对遗留代码库的主流做法是「Clean as You Code」：SonarQube 默认质量门的 80% 针对新代码、Google FSE'19 的 Level 4 是 changelist ≥80%、Codecov 用 `codecov/patch` 只统计变更行。因此补一个**变更行覆盖率门禁**，让新改动的生产代码必须被测试触达，阻止分母继续变大而覆盖率继续被稀释，同时不虚构「整体达标」。

## What Changes

- 在 `tools/warsmash.py` 的 `coverage` 子命令增加变更行覆盖率门禁（随 `verify` 链生效）：以 `git diff --unified=0 <基线> -- '*.java'` 取新增/修改行号，与 JaCoCo XML 的 `<sourcefile>/<line nr ci mi>` 相交，只统计**被插桩的变更行**；`ci>0` 为已覆盖，比值低于版本化下限时给出英文诊断并点名文件与行号，返回非零。
- 复用 `GENERATED_COVERAGE_FILES` / `GENERATED_COVERAGE_PACKAGES` 排除 ANTLR / JFlex-Bison / protoc 生成源码；测试源码、注释/空行/import 等非插桩行不计入分母，与 Sonar「new lines to cover」和 Codecov patch 口径一致。
- 边界行为：基线不可解析或 git 不可用、无可覆盖变更行、可覆盖变更行少于小改动豁免阈值时输出英文 `SKIP:` 且不阻断；提供 `--skip-changed-lines` 诊断开关与 `--dry-run` 语义，保留既有 `--min` 诊断注入与 `--exclude-generated` 视图。
- 版本化下限值 `CHANGED_LINE_MIN` 与小改动豁免阈值 `CHANGED_LINE_MIN_COVERABLE` 落地在 `tools/warsmash.py`；**具体下限数值待人拍板**（design 给出行业对齐值与保守备选），未拍板前不擅自抬高，不把门禁通过写成覆盖率达标。
- 同步中文 `docs/how-to/use-ops-script.md` 与 `docs/development/build-and-test.md` 的覆盖率口径、命令选项与门禁说明。

## Capabilities

### New Capabilities

- `changed-line-coverage-gate`: 变更行覆盖率的可复现统计与门禁契约——只统计被插桩的变更行、小改动与无可覆盖行显式 SKIP、诊断定位到文件与行号，且冻结面与既有覆盖率门禁不变。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；test-coverage-tracking 的既有 5 条需求与场景不改，本能力以新增 capability 承载。 -->

## Impact

- 代码范围：`tools/warsmash.py`（`coverage` 子命令、常量与诊断）、`docs/how-to/use-ops-script.md`、`docs/development/build-and-test.md`，以及本 change 的四件套；不新增测试源码或生产 Java 源码。
- **不触及 simulation 逻辑与锁步确定性**：只读取 `git diff` 与 JaCoCo XML 做只读统计，不改 20 Hz 锁步固定步长、不改 `getSeededRandom()`、不引入未播种 RNG / 墙钟时间 / 线程调度；游戏状态仍只在渲染线程访问，网络线程仍通过 `Gdx.app.postRunnable()` 回交。
- 支持的 War3 资产版本不变：仍为 1.22–1.32.10（1.27a 为 BLP/MPQ、1.32.10 为 DDS/CASC），不假设 1.33+ 模型格式或 Lua；ini 路径继续只用正斜杠。
- 规范约束：只用 Python 标准库、外部命令列表形式调用、注释与 docstring 中文、运行时诊断英文、UTF-8 无 BOM / LF；不新增 `tools/checks/check_*.py`、不改 `tools/check_all.py` 自动发现、不改 CI 步骤、不改 15 项冻结门禁脚本、16 项检查数 / 8 维度 / AOT 权威文本与依赖版本线；不引入新框架或依赖。
- **门禁生效范围披露**：CI 现有 run 步骤冻结（不跑 `warsmash.py coverage`/`verify`），本门禁与既有 `COVERAGE_MIN` 一样在本地 ops 链生效；若要进 CI 需人拍板改 CI 步骤并同步第 16 项门禁的静态标记，本变更不做。
