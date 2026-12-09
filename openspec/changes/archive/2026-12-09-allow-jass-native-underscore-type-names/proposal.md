# Proposal

## Why

`fix-jass-trigger-register-unit-event-null-widget` 的 1.2 检查点确认：目标文件 `JassNative642_TriggerRegisterUnitEvent.java` 属于 `check_java_format.py --base origin/main` 增量 ratchet，任何改动都会触发 250 条全文件诊断，其中 249 条可收敛，唯一不可收敛的是 `FMT_NAMING: type name must be PascalCase: JassNative642_TriggerRegisterUnitEvent`（`PASCAL_CASE = ^[A-Z][A-Za-z0-9]*$`，类名含下划线）。这类 `JassNative<编号>_<名称>` 与 `Jass2Anon<编号>` 等机械拆分文件是既有代码结构，不是新引入的命名缺陷；改类名需动 `Jass2.java` 注册表（404 条诊断）且属类 schema（类型增删）变更，违反可热更语法子集。用户于 2026-12-09 明确选择「先另起门禁前置 change」，本变更据此给格式门禁增加一条**窄范围豁免**并同步自测与规范口径，使后续 JASS 修复可在不绕过门禁的前提下收敛。

**人拍板与已知口径冲突**：`CODEBUDDY.md` 的「源码规范与既有 CI 检查冻结」写明既有 15 项门禁脚本 / CI 检查步骤一律不改，`openspec/config.yaml` 的 tasks 规则禁止 AOT 任务改这些脚本；本变更由人拍板授权对该冻结口径做**仅此一处**的窄例外（本变更不是 AOT 任务），不改 `check_all.py` 自动发现、16 项检查数、`GATE_DIMENSIONS` 8 维、三平台 CI job、其余 14 项门禁脚本与主规格 / ADR。改 `check_java_format.py` 后 `check_native_image_config._frozen_diff_errors` 会报 `frozen file changed relative to origin/main`，须由人提交并推送使 `origin/main` 前进后才放行；该瞬时 FAIL 属已知且由 Git 操作边界决定（AI 不执行推送）。

## What Changes

- **门禁窄豁免**：`check_java_format.py` 的 `_naming_issues` 类型名判定对既有的机械拆分类名形态（`JassNative<数字>_<PascalCase>`，必要时含 `Jass2Anon<数字>`）放行；普通 `Bad_Class` / 小写开头类名仍报 `FMT_NAMING`
- **自测与口径同步**：门禁内嵌真红 / 真绿自测新增「豁免名通过、其它下划线名失败、小写类型名仍失败」样例；`docs/development/java-code-format.md` 与 `CODEBUDDY.md` AOT 小节补记该窄例外及人拍板依据，`openspec/config.yaml` 的 tasks 规则保持不变（其约束仅针对 AOT 任务）
- **冻结门禁的机械放行**：不改 `check_native_image_config.py` 的 `FROZEN_CHECKS` / `GATE_DIMENSIONS` / 自测计数；靠人推送后 `origin/main` 前进解除 `_frozen_diff_errors` 的单条诊断，不改脚本本身
- **BREAKING（流程层面）**：`check_java_format.py` 从「既有 15 项门禁脚本一律不改」中获得首个窄例外；此后同类豁免仍需逐次人拍板，不自动扩展

## Capabilities

### New Capabilities

无。

### Modified Capabilities

- `java-source-format`: ADDED 一条「Mechanical split type names exempt from PascalCase」requirement，声明窄豁免形态、边界与自测契约；保留现有 5 条 requirement 与全部场景。

## Impact

- 门禁：仅 `tools/checks/check_java_format.py`（`PASCAL_CASE` 判定附近 + 内嵌自测）；不改 `java_source_common.py` 的排除规则（否则会削弱 H1/H2/H3/H4 与规模门禁的全量扫描）、不改 `check_all.py` 自动发现与 16 项检查数
- 规范文本：`CODEBUDDY.md` AOT 小节追加一句窄例外说明，保留 `check_native_image_config.py` 的 `AUTHORITY_MARKERS` / `FROZEN_MARKERS` 全部标记；`docs/development/java-code-format.md` 补说明；`openspec/config.yaml` 不改
- 文档 / 编码：`check_doc_links.py`、`check_encoding.py`、`check_comment_language.py`、`check_script_conventions.py` 需通过；门禁诊断与 notes 仍为英文，中文 docstring / 注释符合脚本约定
- **模拟逻辑与锁步确定性**：不触及任何游戏源码、`CSimulation`、技能 / 行为 / 战斗 / 投射物 / 寻路与 JASS 触发器的语义、数值与控制流；不改 20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与 `Gdx.app.postRunnable()` 回交
- **War3 资产版本**：不影响，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）
- **AOT 产物**：不改 `--no-fallback`、版本化 `META-INF/native-image/...` 元数据、`nativeCompile` 接线、版本常量、三平台 CI job 与第 16 项门禁标记；`desktop:runtime`（jlink）仍为默认产物
- 依赖、许可与版权：不新增依赖，不改动任何转写文件版权头
