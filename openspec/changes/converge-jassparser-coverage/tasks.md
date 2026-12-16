# Tasks

## 1. 选点复核与基线

- [x] 1.1 复核 design D1 的选点数据：`python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 记录两套分母基线（总行 11.32% / 手写 8.14%）与 `jassparser` 行 299/6879（4.35%）、手写 299/5735（5.21%）、分支 48/2235（2.15%）、手写 48/1415（3.39%）、11 个零覆盖包与主导洼地分布；确认 `jassparser/test/` 的 8 个既有测试与 JUnit 5 基建可用，确认 `com/etheller/interpreter` 的 1812 行 ANTLR 生成源码仍计入两套分母。
- [x] 1.2 只读核对 `GlobalScope` / `DefaultScope` / `ScopedScope` / `StructScope`、各 `JassValue` 与 cast visitor、表达式/语句/定义节点、执行指令与 `JassProgram` 的公开 API，确定固定输入与断言取值；确认 `jassparser/test/` 不在 JaCoCo `<module>/src/<package>/<sourcefile>` 映射内、变更行门禁分母不受影响；确认按模块门禁分母含 ANTLR 生成源码。

## 2. 批 1：值与表达式/visitor 补测

- [x] 2.1 新增 `JassType` / 各 `JassValue` 与 cast visitor、算术与表达式节点、表达式 visitor 分派的断言测试，用内存装配与具名记录器避免图形上下文、资产与网络依赖，覆盖边界与非法输入等价类。
- [x] 2.2 跑 `./gradlew jassparser:test`、`python tools/checks/check_java_format.py --base origin/main`、`python tools/check_all.py`、`./gradlew build` 与 `python tools/warsmash.py coverage --exclude-generated`，记录 `jassparser` 行/分支变化。

## 3. 批 2/3：作用域、定义、语句与执行指令补测

- [x] 3.1 新增作用域、定义与语句批测试：具名记录器断言 `GlobalScope` / `DefaultScope` / `ScopedScope` / `StructScope` 的函数与变量解析、函数/参数/库定义、语句节点、trigger 与 variableevent 的回调次数与失败原因。
- [x] 3.2 新增执行指令与工具批测试：断言 `.../ast/execution/instruction` 的指令指针、循环与局部变量、`JassProgram` 与工具类的分派结果，逐项断言字段、次数与失败原因。
- [x] 3.3 视实测补 `net/warsmash/parsers/jass/util` 与剩余 visitor 中无需真实端口或资产的分支；不为 ANTLR 生成源码补测，每步以 `./gradlew jassparser:test`、`python tools/check_all.py` 与 `./gradlew build` 验证。

## 4. 以测促修与全绿复核

- [x] 4.1 汇总等价类真红并逐条核对被测类公开契约：测试构造错误按契约修正断言、不放宽；确认生产缺陷才做最小等价改写，每个缺陷一个中文本地提交并报告 hash（明确未推送）。
- [x] 4.2 全绿复核：`./gradlew jassparser:test`、`./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`，用 `git diff --stat` 核对改动只含 `jassparser/test/`、文档、四件套与必要的缺陷修复文件。

## 5. 两套分母实测、阈值拍板与文档

- [x] 5.1 同时记录 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 的逐模块与总行/分支数值，以及 `jassparser` 在两种口径下的行/分支变化；只报实测与相对结论，明确按模块分母 6879 行与手写分母 5735 行仍含 ANTLR 生成源码、稀释抬升，不虚构达标、不把门禁通过写成整体覆盖率达标。
- [ ] 5.2 报出 `build.gradle` 中 `jassparser` 按模块下限（现 2.5%，分母 6879 行含生成源码）与抬升建议值请人拍板；拍板则同步 `coverageMinimums` 与 `docs/development/build-and-test.md` 并重新实测，未拍板则保持常量并在文档如实说明待拍板状态。
- [ ] 5.3 更新 `docs/development/build-and-test.md` 的「测试现状」与「测试覆盖率」小节：第四个收敛模块、三批补测、两套分母实测与「分母差异不是质量变化」口径、ANTLR 生成源码稀释披露、变更行门禁分母不受影响、CI 不自动执行 ops 链门禁的披露，维护 `last_updated` 与四向 See also；验证 `python tools/checks/check_doc_links.py`、`check_encoding.py`、`check_script_conventions.py` 与 `python tools/check_all.py` 通过。

## 6. 集成验收与本地提交

- [ ] 6.1 运行 `python tools/check_all.py`、`python tools/warsmash.py check` / `verify`、`./gradlew build`、`openspec validate --strict converge-jassparser-coverage`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`，验证 16 checks 0 issues、build 成功、增量 ratchet 与提交信息门禁通过；核对 `git diff --stat` 不含 `tools/checks/`、`.github/workflows/`、AOT 元数据与依赖版本线。
- [ ] 6.2 按项目流程做本地提交并报告本地提交 hash（明确未推送），验证 `git status --short` 干净；归档前复核本 change 的 delta 与主 specs 的一致性。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
