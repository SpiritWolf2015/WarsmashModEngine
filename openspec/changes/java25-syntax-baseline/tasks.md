# Tasks

## 1. 规范文本与项目上下文

- [ ] 1.1 更新 `CODEBUDDY.md` 的「项目概述」「开发工作流」「Java 源码与架构原则」「注意事项」与 `openspec/config.yaml` 的 context / rules：口径改为「JDK 25 编译运行、源码限于不新增类型/合成成员/不改类 schema 的可热更 Java 25 语法子集」，列明允许与禁止清单，并显式声明 H1/H2/H3 与 2000/200 有效行红线继续严格遵守；验证 `python tools/checks/check_encoding.py`、`python tools/checks/check_doc_links.py` 与 `python tools/checks/check_subagent_workflow.py` 通过
- [ ] 1.2 同步约 17 篇 `docs/` 中文文档（`docs/development/` 6 篇、`docs/explanation/` 含 ADR 0002 末尾追加「修订」段与其 README 条目、`docs/getting-started/`、`docs/reference/`、`docs/development/README.md`、`roadmap.md`），消除「Java 8 语法」口径并改为引用 `CODEBUDDY.md` 单一权威；验证 `grep -rn "Java 8 语法"` 仅剩 ADR 0002 的历史标题/正文，`python tools/checks/check_doc_links.py` 与 `python tools/checks/check_encoding.py` 通过

## 2. 门禁增强与真红验证

- [ ] 2.1 增强 `tools/checks/check_java_hotswap_shape.py`：新增 H4 判据检测 `record` / `sealed` / `permits` / `import module` / 紧凑源文件实例 main，诊断英文且含 `rel:line H4`；`run_self_test()` 保留现有 14 条并新增每类禁项真红样本与 `var` / 文本块 / `instanceof` 模式匹配 / 灵活构造器体的真绿样本；验证 `python tools/checks/check_java_hotswap_shape.py` 与 `python tools/check_all.py` 全绿（仍 15 项）、`python tools/checks/check_script_conventions.py` 通过
- [ ] 2.2 做真红注入：临时在一个手写 Java 文件加入 `record Point(int x, int y) {}`（或 `sealed` / `import module`），运行 `python tools/check_all.py` 确认 `[FAIL] check_java_hotswap_shape` 且英文诊断点名 H4 与文件行号，恢复后确认检查数与被检文件数不变；验证 `git status --porcelain` 无注入残留

## 3. 规格同步与集成复现

- [ ] 3.1 校验两份 delta spec 与既有主规格口径一致：`openspec validate java25-syntax-baseline --strict`、`openspec validate --all --strict --no-interactive` 通过，且 `openspec show java-hotswap-shape --type spec` 与 `openspec show build-toolchain --type spec` 仍保留各自原有 requirement 与场景
- [ ] 3.2 按 CI 顺序复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`，验证全绿且 `git status --porcelain` 无意外未跟踪产物
- [ ] 3.3 对照两份 delta spec 逐条复现场景：方法体语法放行、schema 变更语法拒绝、H1/H2/H3 不回归、record 唯一顶层类型被拦、自测真红真绿、JDK 25 全量构建通过、可热更子集口径在 `build-toolchain` 生效、既有 15 项门禁不回归；验证每个场景有对应检查或可观察输出

## Workflow follow-up

- 归档前确认 `openspec/specs/` 已反映最终规范；`java-hotswap-shape` 的 delta 为在既有 capability 上 ADDED 两条 requirement，`build-toolchain` 的 delta 为 MODIFIED 且需保留原有场景。
- 本变更只调整规范口径与门禁，不做存量 4100 个手写 Java 文件的语法迁移；是否采用允许的子集语法由后续各 change 自行决定，并继续受 `check_java_format.py` 增量 ratchet 约束。
