# Tasks

## 1. 规范文本与规范制品

- [x] 1.1 更新 `CODEBUDDY.md` 的「注释与运行输出语言」条目与贡献者细则文档，把中文注释明确扩展到新增/修改源码（`.proto` 与手写 Java），写明运行时输出用英文、存量转写文件英文注释不追溯、新增源码目录需登记受管清单；验证 `python tools/check_all.py` 通过且文档链接有效
- [x] 1.2 确认本次 change 的 `repository-conventions` 与 `repository-checks` delta spec 完整覆盖新要求，验证 `openspec validate "comment-language-gate" --strict` 通过

## 2. 注释语言门禁

- [x] 2.1 新增 `tools/checks/check_comment_language.py`（中文 docstring、英文诊断、仅用标准库、跨平台、`run(root)` 返回 `(errors, notes)`、含受管清单与轻量注释提取），验证 `check_all.py` 自动发现并报告受管文件数
- [x] 2.2 给新脚本加真红自测（英文注释、无中文注释、中文注释通过、字符串字面量不误判、清单外文件不误报），验证注入缺陷时检查 FAIL 并命名文件与行号
- [x] 2.3 验证新门禁在 Linux/Windows 同口径：本地 `check_all.py --root .` 与默认根结果一致，且 CI 的 conventions / verify-windows 入口无需改动即纳入新检查

## 3. 现有文件注释整改

- [x] 3.1 把 `shared/proto/` 三个文件的 11 行英文注释改为简体中文，验证 `check_comment_language.py` 通过、`check_proto.py` 基线不变、`./gradlew build` 通过
- [x] 3.2 给 v0.0.3 新增的 34 个 Java 文件补必要的中文注释（类职责/关键语义），不改任何代码逻辑，验证 `check_comment_language.py`、`check_java_hotswap_shape.py`、`check_java_size.py` 与 `./gradlew build` 全绿
- [x] 3.3 临时把某个受管文件的中文注释改成英文，验证 `python tools/check_all.py` 真红且诊断命名文件与行号，恢复后全绿

## 4. 集成验证

- [x] 4.1 按 CI 顺序复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`，验证全绿并确认 `git status --porcelain` 无意外未跟踪产物
- [x] 4.2 对照两份 delta spec 逐条复现场景（英文注释、无中文注释、真红自测、双平台一致、编码与既有门禁不回归），验证每个场景有对应检查或可观察结果

## Workflow follow-up

- 归档后确认 `openspec/specs/` 已反映最终规范，并在后续新增源码目录时把前缀登记到受管清单。
