# Tasks

## 1. 规范文本与项目上下文

- [x] 1.1 在 `CODEBUDDY.md` 新增「Subagent 工作流」小节作为单一权威：显式 opt-in、leader 只编排不写、不用 `bypassPermissions`、继承 deny 与 hook、不相交 manifest 判据与 `shared` 行、leader 单点副作用清单、三层强制、重启 IDE/CLI 加载说明；验证 `python tools/checks/check_encoding.py` 与 `python tools/checks/check_doc_links.py` 通过
- [x] 1.2 更新 `docs/development/contributing.md` 的检查清单与 CI 分层说明（含第 15 项门禁与串行编排链），并在 `openspec/config.yaml` 的 context 注入同一口径；验证 `python tools/check_all.py` 全绿（此时仍为 14 项）、`openspec validate subagent-workflow --strict` 通过且文档链接无死链

## 2. 角色定义与只读评审工作流

- [x] 2.1 新增只读 `critic` 定义与 `.codebuddy/workflows/change-review.js`：Scout 锁定范围、8 维度并行评审、每条 finding 对抗验证、钉死 JSON 字段名与文本解析、空范围/null/解析失败防线；验证用一个已归档 change 的 `scriptPath` 小样本跑出结构化汇总（含未覆盖维度 log），且 `python tools/checks/check_encoding.py` 与 `python tools/checks/check_doc_links.py` 通过
- [x] 2.2 固化其余角色定义（`.codebuddy/agents/` 下 `spec-steward` / `simulation-owner` / `render-owner` / `data-owner` / `parser-owner` / `net-owner` / `gate-owner` / `docs-owner`，可选只读 `runtime-verifier`），每个写明可写范围、不得修改、验收命令、禁止与 frontmatter 的 `tools` / `disallowedTools`；验证逐个 YAML frontmatter 可解析、只读角色无 Write/Edit、各角色可写范围两两交集为空，且 `python tools/checks/check_encoding.py` 通过

## 3. 并行实施工作流与编排链

- [x] 3.1 新增 `.codebuddy/workflows/parallel-implement.js`：读取不相交 manifest 分组 `parallel`、组内只做定向验证、`shared` 文件与 staging/全量门禁/构建/归档交 leader；验证用一个「交集为空」的虚构 manifest 干跑出分组报告、用「有交集」的 manifest 得到中止或合并结论，且 `python tools/checks/check_encoding.py` 通过
- [x] 3.2 在 `docs/development/contributing.md` 补齐规格门/代码门串行链与「人拍板不拿沉默当授权」「实现期改任一 artifact 重走规格门」的约定，并写明试点顺序；验证 `python tools/checks/check_doc_links.py` 与 `python tools/checks/check_encoding.py` 通过、文档描述与 `CODEBUDDY.md` 无冲突

## 4. 机械门禁与真红验证

- [x] 4.1 新增 `tools/checks/check_subagent_workflow.py`：`run(root) -> (errors, notes)`，校验权威文本与 contributing/config 引用、角色定义与工具/所有权一致性、两个工作流存在及评审维度集合、`settings.json` 的 deny 与 hook 未被削弱、CI `run` 步骤无远端同步命令、`.codebuddy/` 新增配置编码基线，并内嵌每维度的通过/失败自测；验证 `python tools/check_all.py` 自动发现为 15 项且 `[PASS] check_subagent_workflow`、`python tools/checks/check_script_conventions.py` 通过
- [x] 4.2 做真红注入：临时移除一个角色定义、删一个评审维度或断开 hook 接线，运行 `python tools/check_all.py` 确认 `[FAIL] check_subagent_workflow` 且英文诊断点名缺失项，恢复后确认检查数与被检项数值不变；验证 `git status --porcelain` 无注入残留

## 5. CI 流水线与集成复现

- [x] 5.1 在 `.github/workflows/ci.yml` 的 `conventions` job 增加显式 `Run subagent workflow gate` 步骤并保留 `fetch-depth: 0` 的说明注释；验证 YAML 可解析、`check_encoding` 通过，且 `verify-windows` job 经 `check_all.py` 自动覆盖同一脚本
- [x] 5.2 按 CI 顺序复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`，验证全绿且 `git status --porcelain` 无意外未跟踪产物
- [x] 5.3 对照两份 delta spec 逐条复现场景：显式 opt-in、角色工具与所有权一致性、交集为空才并行、leader 单点副作用、结构化产出与对抗验证、一致性 PASS、削弱配置 FAIL、自测真红真绿、CI 显式步骤与双平台同口径、既有 14 项门禁不回归；验证每个场景有对应检查或可观察输出

## Workflow follow-up

- 归档前确认 `openspec/specs/` 已反映最终规范；本次 change 的 `subagent-workflow` 为新增 capability，`repository-checks` 的 delta 为 MODIFIED 且需保留现有全部场景。
- `.codebuddy/agents/` 与 `PreToolUse` hook 在新会话加载后生效；实施阶段用样本注入验证判定逻辑，实际会话加载由使用者重启 IDE/CLI 后确认。
- 按 D8 的试点顺序，在归档后另选一个文件集确实不相交的小 change 试跑 `parallel-implement.js`，结果记为后续优化依据。
