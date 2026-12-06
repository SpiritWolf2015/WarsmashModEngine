# Proposal

## Why

v0.0.3 的 review 发现：`shared/proto/*.proto` 写了英文注释、本提交新增的 34 个 Java 文件没有中文注释，而项目约定是"中文注释 + 英文运行时输出"。根因有两层：规范文本（`CODEBUDDY.md:113` 与 `repository-conventions` 的 `Comment and runtime output languages`）把中文注释限定在 `tools/` 下检查脚本 / repository tooling，未明确覆盖 `.proto` 与 Java 源码；`check_script_conventions.py` 也只扫描 `tools/` 下 `*.py`，`check_encoding.py` 只查编码基线，没有任何门禁检查新增源码的注释语言，CI 因此没有拦住偏差。本变更把规范边界显式扩展到新增源码、补齐可执行门禁，并整改已有文件。

## What Changes

- 澄清规范：`CODEBUDDY.md`、贡献者细则与 `repository-conventions` 的 Requirements 明确"所有新增/修改源码的注释用简体中文，运行时诊断与日志输出用英文"，并说明门禁覆盖范围与存量例外的处理口径
- 新增 `tools/checks/check_comment_language.py`：标准库、跨平台、中文 docstring 与英文诊断，检查 `.proto` 注释语言与受管新增 Java 源码的注释语言（含"必须至少有一条中文注释"），带真红自测；由 `check_all.py` 自动发现并因此进入 CI 的 conventions job 与双平台验证
- 把 `shared/proto/` 三个文件的 11 行英文注释改为简体中文；给 v0.0.3 新增的 34 个 Java 文件补必要的中文注释（类职责/关键语义），一律不改代码逻辑
- 门禁采用"受管新增源码清单"口径（与编码基线白名单落地方式一致），存量转写文件的英文版权头与既有英文注释不纳入改判，避免 4000+ 存量文件误报

## Capabilities

### New Capabilities

无。

### Modified Capabilities

- `repository-conventions`: 「Comment and runtime output languages」需从仅约束 tooling 扩展为覆盖新增/修改源码注释，并明确运行时输出语言与存量例外。
- `repository-checks`: 「Local repository check suite」的检查覆盖面需包含注释语言检查，且新检查必须给出可复现的真红场景与双平台一致结果。

## Impact

- 规范：`CODEBUDDY.md`、`docs/development/contributing.md`（或同等贡献者细则）、`openspec/specs/repository-conventions/spec.md` 的 Requirement 文本
- 新增文件：`tools/checks/check_comment_language.py`（受管源码清单内嵌于脚本）
- 修改文件：`shared/proto/*.proto`（3 个）、v0.0.3 新增的 34 个 Java 文件（仅注释）
- 门禁与 CI：`check_all.py` 自动发现新脚本，无需改 workflow；`openspec validate --strict` 需覆盖变更后的 delta spec
- **模拟逻辑与锁步确定性**：本变更**不触及** `CSimulation`、技能、寻路、JASS 的语义、数值或控制流；只改注释文本与静态检查脚本，不改 20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与 `postRunnable` 分布
- **War3 资产版本**：**不影响**支持范围，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）
- **AGPL 与版权头**：不改动任何转写文件的版权头；新增注释不引入许可冲突
