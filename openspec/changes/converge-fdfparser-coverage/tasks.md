# Tasks

## 1. 选点复核与基线

- [x] 1.1 复核 design D1 的选点数据：`python tools/warsmash.py coverage --exclude-generated` 记录两套分母基线（总行 5.81% / 手写 6.09%）与 `fdfparser` 手写 177/626 行（28.27%）、零覆盖包 `com/etheller/warsmash/fdfparser` 225 行；确认 `fdfparser/test/` 的 JUnit 5 基建与三个既有测试可用。
- [x] 1.2 只读核对 `FrameDefinitionVisitor`、`FrameDefinitionFieldVisitor`、`FrameTemplateEnvironment`、`FrameDefinition` 与 ANTLR 生成源码的公开 API，确定内存 FDF 片段的最小语法与断言取值；确认 `fdfparser/test/` 不在 JaCoCo `<module>/src/<package>/<sourcefile>` 映射内、变更行门禁分母不受影响。

## 2. 批 1：解析链路 visitor 补测

- [x] 2.1 新增 `FrameDefinitionVisitorTest`：用 `CharStreams.fromString` 构造 `FDFLexer` / `CommonTokenStream` / `FDFParser`，覆盖字符串表声明、模板与 frame 定义、include、匿名子结构与重复字段等分支，断言 `FrameTemplateEnvironment` 的模板/装饰字符串取值与 visitor 返回语义。
- [x] 2.2 新增 `FrameDefinitionFieldVisitorTest`：覆盖标量/向量/字体/文本对齐/菜单项/字符串对/锚点/setpoint 等字段构造与分派分支，断言 `FrameDefinition` 的字段集合与各 `FrameDefinitionField` 取值；含空、最小与畸形片段的边界等价类。
- [x] 2.3 跑 `./gradlew fdfparser:test`、`python tools/checks/check_java_format.py --base origin/main`、`python tools/check_all.py`、`./gradlew build` 与 `python tools/warsmash.py coverage --exclude-generated`，记录 `fdfparser` 行/分支变化。

## 3. 批 2/3：数据模型与 CLI 补测

- [x] 3.1 补齐 `com/etheller/warsmash/parsers/fdf/datamodel` 与 `fields/visitor` 尚未触达的分支：模板继承、`FrameClass` 与 `FrameDefinition` 的边界/空值、各 `Get*FieldVisitor` 的缺省与等价类，断言具体返回值而非仅触达行数。
- [x] 3.2 视实测决定 `Main.main(new String[0])` 无参分支、`TestFDFParserBuilder` 的 IO 异常包装与 `MainAnon901.syntaxError` 的固定输入诊断；每步以 `./gradlew fdfparser:test`、`python tools/check_all.py` 与 `./gradlew build` 验证，不为覆盖静态 LOGGER 引入新框架。

## 4. 以测促修与逐个提交

- [x] 4.1 汇总等价类真红并逐条核对被测类公开契约：测试构造错误按契约修正断言、不放宽；确认生产缺陷才做最小等价改写，每个缺陷一个中文本地提交并报告 hash（明确未推送）。
- [x] 4.2 全绿复核：`./gradlew fdfparser:test`、`./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`，用 `git diff --stat` 核对改动只含 `fdfparser/test/`、文档、四件套与必要的缺陷修复文件。

## 5. 两套分母实测、阈值拍板与文档

- [x] 5.1 同时记录 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 的逐模块与总行/分支数值，以及 `fdfparser` 在两种口径下的行/分支变化；只报实测与相对结论，不虚构达标、不把门禁通过写成整体覆盖率达标。
- [x] 5.2 报出 `build.gradle` 中 `fdfparser` 按模块下限（现 1.0%）与抬升建议值请人拍板；拍板则同步 `coverageMinimums` 与 `docs/development/build-and-test.md` 并重新实测，未拍板则保持常量并在文档如实说明待拍板状态。
- [x] 5.3 更新 `docs/development/build-and-test.md` 的「测试现状」与「测试覆盖率」小节：单模块选点、三批补测、两套分母实测与「分母差异不是质量变化」口径、变更行门禁分母不受影响、CI 不自动执行 ops 链门禁的披露，维护 `last_updated` 与四向 See also；验证 `python tools/checks/check_doc_links.py`、`check_encoding.py`、`check_script_conventions.py` 与 `python tools/check_all.py` 通过。

## 6. 集成验收与本地提交

- [x] 6.1 运行 `python tools/check_all.py`、`python tools/warsmash.py check` / `verify`、`./gradlew build`、`openspec validate --strict converge-fdfparser-coverage`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`，验证 16 checks 0 issues、build 成功、增量 ratchet 与提交信息门禁通过；核对 `git diff --stat` 不含 `tools/checks/`、`.github/workflows/`、AOT 元数据与依赖版本线。
- [ ] 6.2 按项目流程做本地提交并报告本地提交 hash（明确未推送），验证 `git status --short` 干净；归档前复核本 change 的 delta 与主 specs 的一致性。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
