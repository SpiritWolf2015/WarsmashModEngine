# Tasks

## 1. 变更制品与选点复核

- [x] 1.1 新建 `cover-jassparser-ast-remaining-logic` 四件套：proposal / `specs/jass-ast-remaining-regression-tests/spec.md`（英文）/ design / tasks；在本机用 `openspec validate --strict cover-jassparser-ast-remaining-logic` 验证通过。
- [x] 1.2 在 VM 复核 `jassparser` 的 JaCoCo XML 包级与 `sourcefile` 级覆盖、源码导入与既有 `jassparser/test/` 装配基建，确认手写源码剩余未覆盖行/分支数、五个主导类与平台无关性，作为选点依据写入 design。

## 2. 算术符号与表达式重写批

- [x] 2.1 新增 `ArithmeticSigns` 剩余重载断言回归：整数/实数/字符串/布尔/句柄/code/struct 组合的返回值类型与数值、`predictType` 与短路值、null 与句柄相等边界，以及各 `UnsupportedOperationException` 英文失败原因；用 `./gradlew jassparser:test` 验证全绿。
- [x] 2.2 新增 `ReplaceNewExpressionVisitor` 断言回归：各类表达式与语句节点在含/不含 `JassNewExpression` 下的同一性保持与重建结果，断言子节点、标识符、参数列表与新结构体类型字段；用 `./gradlew jassparser:test`、`python tools/checks/check_java_format.py --base` 验证断言与增量格式门禁通过。

## 3. 结构体方法表与作用域解析批

- [x] 3.1 新增 `StructJassType` / `GlobalScope` / 作用域与函数/定义块断言回归：方法表索引、成员继承、默认方法生成与 `visit` 分派，作用域函数/变量/类型/方法解析顺序、回调次数与英文失败原因，全部用固定内存装配与具名记录器。
- [x] 3.2 补充剩余值对象、visitor、cast 与工具类小洼地的边界与失败等价类断言；用 `./gradlew jassparser:test`、`./gradlew build` 与 `python tools/check_all.py` 验证 16 checks 0 issues 且全项目构建成功。

## 4. 语句指令追加批与真红核对

- [x] 4.1 新增 `InstructionAppendingJassStatementVisitor` 断言回归：if / loop / return / set / call / 数组赋值 / 局部变量定义 / exitwhen / throw 等语句的指令序列类型、顺序、跳转与槽位目标，以及最小或非法输入的英文失败原因，全部用内存装配，不启动窗口、设备、真实端口或加载资产。
- [x] 4.2 等价类真红逐条核对被测类公开契约：属测试构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按「只新增测试源码」口径不改生产 Java。用 `./gradlew jassparser:test` 与 `python tools/check_all.py` 验证全绿。

## 5. 两套分母实测、文档同步与集成验收

- [x] 5.1 在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`jassparser` 的行/分支覆盖数，明确两套分母保持六模块不变、总行百分比变化只来自新增测试覆盖的行；确认 `COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 jassparser 仍取 35%、`changed-line-coverage-gate` 仍 SKIP，不虚构达标结论。
- [x] 5.2 更新 `docs/development/build-and-test.md` 的「测试现状」与「测试覆盖率」小节：本批断言型测试范围、两套分母实测与「分母不变、只报相对结论」、阈值待拍板状态，维护 `last_updated` 与四向 See also；验证 `python tools/checks/check_doc_links.py`、`check_encoding.py`、`check_script_conventions.py` 与 `python tools/check_all.py` 通过。
- [x] 5.3 运行 `python tools/check_all.py`、`python tools/warsmash.py check` / `verify`、`./gradlew build`、`openspec validate --strict cover-jassparser-ast-remaining-logic`、`check_java_format.py --base`、`check_commit_messages.py --base`，验证 16 checks 0 issues、build 成功、增量 ratchet 与提交信息门禁通过；用 `git diff --stat` 核对改动只含 `jassparser/test/`、`docs/development/build-and-test.md` 与本 change 四件套，不含 `tools/checks/`、`.github/workflows/`、构建接线、AOT 元数据与依赖版本线。
- [x] 5.4 按项目流程做本地提交并报告本地提交 hash（明确**未推送**），验证 `git status --short` 干净；归档前复核本 change 的 delta 与主 specs 的一致性。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
