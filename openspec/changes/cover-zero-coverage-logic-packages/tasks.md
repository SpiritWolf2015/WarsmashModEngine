# Tasks

## 1. 排除生成源码的诊断视图

- [x] 1.1 在 `tools/warsmash.py` 的 `coverage` 子命令增加 `--exclude-generated` 选项：按 JaCoCo XML 的 `<package>/<sourcefile>` 聚合 LINE / BRANCH，用静态清单剔除 `fdfparser` 四个 ANTLR 文件、`jassparser` 的 `SmashJassParser.java` / `SmashJassLexer.java` 与 `shared` 两个 protoc 包，额外打印英文的逐模块与总行/分支手写源码数值；默认输出、`COVERAGE_MIN`、`verify` 链与 `build.gradle` 的 `coverageMinimums` 不变。验证 `python tools/warsmash.py coverage`、`python tools/warsmash.py coverage --exclude-generated`、`python tools/checks/check_script_conventions.py`、`python tools/check_all.py` 与 `./gradlew build` 通过。
- [x] 1.2 复核排除清单与实测基线（手写源码行 4651/91240 = 5.10%、分支 1027/36405 = 2.82%；生成源码 22376 行 / 8974 分支），产出 214 个零覆盖包与 166 个无平台依赖候选包（18293 行）的排序清单并记入实施报告；验证 `python tools/warsmash.py coverage --exclude-generated` 输出可复现且 `./gradlew build` 通过。

## 2. 批 1：解析 / 数据模型零覆盖包

- [x] 2.1 为 `fdfparser` 的 `parsers/fdf/datamodel/fields` 与 `fields/visitor` 补字段构造器、visitor 分派与边界/等价类断言；验证 `./gradlew fdfparser:test`、`./gradlew build`、`check_java_format.py --base origin/main`、`check_java_hotswap_shape.py`、`check_java_size.py` 通过。
- [x] 2.2 为 `jassparser` 的 `com/etheller/interpreter/ast/expression` 与 `ast/execution/instruction` 补可用内存作用域驱动的子集断言（表达式求值、指令执行的等价类与空值边界）；验证 `./gradlew jassparser:test`、`./gradlew build`、`python tools/check_all.py` 通过。
- [x] 2.3 为 `core` 的 `parsers/w3x/objectdata` 与 `parsers/w3x/unitsdoo` 补内存字节数组的空流默认值与往返断言，参照 `War3MapW3eTest` 写法；验证 `./gradlew core:test`、`./gradlew build`、`check_comment_language.py` 与 `python tools/warsmash.py coverage --exclude-generated` 通过。

## 3. 批 2 / 批 3：编解码、文件系统与作用域包

- [x] 3.1 为 `core` 的 `mpq`、`com/hiveworkshop/blizzard/casc/vfs` 与 `casc/storage` 补可用内存字节数组驱动的表结构、路径节点与引用解析子集断言；验证 `./gradlew build`、`python tools/check_all.py` 与两套分母覆盖率命令通过。
- [x] 3.2 为 `core` 的 `parsers/jass/scope` 与 `shared` 的 `net/warsmash/uberserver/lobby/state` 等无平台依赖子集补空集合、字段往返与等价类断言；验证 `./gradlew build`、`check_java_format.py --base origin/main` 通过，并确认未引入 `Gdx.input` / OpenGL 依赖。
- [x] 3.3 按实测提升与暴露的缺陷决定是否为 `units/manager` 等较大纯逻辑包补第三批断言，优先能覆盖分支的断言；验证 `./gradlew build`、`python tools/check_all.py` 与 `python tools/warsmash.py coverage` 通过。

## 4. 以测促修：发现、定位与逐个提交

- [x] 4.1 汇总各批真红断言，逐条核对被测类契约，区分「生产缺陷」与「测试构造错误」，列出确认为缺陷的清单（文件、行号、失败断言与英文诊断），不通过放宽断言换绿。
- [x] 4.2 对确认的每个缺陷做最小结构等价改写（不增删方法 / 字段 / 类型、不改签名、不引入未播种 RNG / 墙钟时间 / 线程调度、不改 20 Hz 固定步长与 `getSeededRandom()`），**每个缺陷一个中文提交信息的本地提交（明确未推送）**；每次提交前跑 `check_java_format.py --base origin/main`、`check_java_hotswap_shape.py`、`check_java_size.py`、`python tools/check_all.py`、`./gradlew build`，必要时双路径冒烟。
- [x] 4.3 全部缺陷修复后跑 `./gradlew core:test`、`./gradlew fdfparser:test`、`./gradlew jassparser:test` 与 `./gradlew build`，确认真红断言转绿且无新失败；核对 `git diff --stat` 不含 `tools/checks/`、`.github/workflows/`、AOT 元数据与依赖版本线的改动。

## 5. 两套分母实测、阈值拍板与文档

- [x] 5.1 运行 `python tools/warsmash.py coverage` 与 `python tools/warsmash.py coverage --exclude-generated`，记录含生成源码与手写源码两套分母的逐模块与总行/分支实测数值、相对基线（5.01% / 5.10% 行）的变化，给出保守 ratchet 下限建议值；只报实测曲线与相对结论，不虚构达标。
- [x] 5.2 若阈值数值当次经人拍板，则同步抬升根 `build.gradle` 的 `coverageMinimums`、`tools/warsmash.py` 的 `COVERAGE_MIN` 与 `docs/development/build-and-test.md` 的基线/阈值记录，重新实测并记录；未拍板则保持阈值不变并在文档中如实说明。
- [x] 5.3 更新 `docs/development/build-and-test.md`「测试现状」与「测试覆盖率」小节（新增覆盖模块、两套分母口径与实测变化、四向 See also 与 `last_updated`），验证 `python tools/checks/check_doc_links.py`、`python tools/checks/check_encoding.py` 与 `python tools/check_all.py` 通过。

## 6. 集成验收与本地提交

- [x] 6.1 运行 `python tools/check_all.py`、`python tools/warsmash.py check`、`python tools/warsmash.py verify`、`./gradlew build`、`openspec validate --strict cover-zero-coverage-logic-packages`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`，验证 16 checks 0 issues、build 成功、增量 ratchet 与提交信息门禁通过。
- [x] 6.2 按项目流程做本地提交并报告本地提交 hash（明确未推送），验证 `git status --short` 干净；归档前复核本 change 的 delta 与主 specs 的一致性。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
