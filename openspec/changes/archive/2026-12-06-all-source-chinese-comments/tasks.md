# Tasks

## 1. 规范文本与规范制品

- [x] 1.1 更新 `CODEBUDDY.md` 的「注释与运行输出语言」、`docs/development/code-style.md`、`contributing.md`、`writing-docs.md`：把"新增/修改源码"扩展为"全部手写源码注释中文"，删除"存量英文注释不追溯整改"与"受管清单登记"要求，写明生成源码、版权/许可声明、Javadoc 标签与符号行的豁免；验证文档链接与 `check_all.py` 中英文诊断不变
- [x] 1.2 确认本次 change 的两份 delta spec 完整覆盖全量口径，验证 `openspec validate "all-source-chinese-comments" --strict` 通过

## 2. 门禁全量升级

- [x] 2.1 把 `check_comment_language.py` 的文件集合改为 `java_source_common.java_source_files(root)` + `tools/**/*.py`，实现版权/许可头、生成源码、Javadoc 标签与符号行的豁免，判定自然语言英文注释；验证扫描文件数与排除口径（生成源码、版权头）正确
- [x] 2.2 扩展 `_self_test()` 覆盖全量判定口径（英文报错、中文通过、版权头豁免、Javadoc 标签、符号行、字符串字面量不误判、生成源码排除），验证自测通过且 `check_script_conventions.py` 不报中文运行时字符串
- [x] 2.3 记录全量基线并做真红注入：统计自然语言英文注释行数/文件数/唯一文本数，临时注入一条英文注释验证 `check_all.py` FAIL 且诊断含文件与行号，恢复后确认基线数值不变

## 3. 分批注释整改

- [x] 3.1 建立"唯一英文注释文本 → 中文"映射，先处理高频重复文本（TODO/IDE 存根/常见短语），替换后运行 `./gradlew build` 与 `python tools/check_all.py`，记录剩余英文注释数
- [x] 3.2 按包/模块分批翻译并替换剩余唯一文本（每批只改注释行），每批 `./gradlew build` + `check_all.py` 复检，直到门禁报出的自然语言英文注释数为 0
- [x] 3.3 核对整改范围：版权头与许可声明、生成源码、Javadoc 标签与符号行未被改动；`check_copyright.py`、两个 Java 全量门禁与 `check_encoding.py` 通过；逐文件确认只改注释文本

## 4. 集成验证

- [x] 4.1 按 CI 顺序复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`，验证全绿且 `git status --porcelain` 无意外未跟踪产物
- [x] 4.2 对照两份 delta spec 逐条复现场景（任意手写源码英文注释报错、豁免项不报错、全量扫描、自测、双平台同口径、编码与既有门禁不回归），验证每个场景有对应检查或可观察结果

## Workflow follow-up

- 归档前确认 `openspec/specs/` 已反映最终规范；`comment-language-gate` 与 `v0-0-3-netty-protobuf` 两个未归档 change 的 delta 与本次变更需按顺序合并。
