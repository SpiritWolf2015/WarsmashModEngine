# Tasks

## 1. 选点复核与基线

- [x] 1.1 复核 design D1 的选点数据：`python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 记录两套分母基线（总行 16.63% / 手写 14.75%）与 `core` 行 8110/82441（9.84%）、分支 1959/34222（5.72%），确认 227 个包 / 3589 个 `sourcefile`、平台无关低覆盖包按未覆盖行降序分布与含图形 / 状态导入的排除项；确认 `core/test/` 的 62 个既有 Java 文件（54 个 `*Test.java`）与 `JSONObjectTest` / `War3ObjectDataChangesetTest` / `HashLookupTest` / `War3MapDooTest` / `MdlxBinaryRoundTripTest` 的内存装配基建可用，确认 `core` 无生成源码排除项、两套口径下分母相同。
- [x] 1.2 只读核对 `com/hiveworkshop/json` / `units/custom` / `mpq` / `parsers/w3x/doo` / `w3e` / `unitsdoo` / `objectdata` / `casc/trash` / `storage` / `vfs` / `abilitybuilder/parser` 与 `mdlx` / `util` 剩余分支的公开 API，确定固定输入与断言取值；确认 `core/test/` 不在 JaCoCo `<module>/src/<package>/<sourcefile>` 映射内、变更行门禁分母不受影响。

## 2. 批 1：文本流与 JSON 补测

- [x] 2.1 新增 `com/hiveworkshop/json` 的 `JSONTokener` / `JSONWriter` / `JSONStringer` / `JSONPointer` 与剩余值对象的内存文本流、固定输入、token 序列、写出字节数、边界 / 非法输入等价类与失败原因断言测试，避免图形上下文、资产与网络依赖。
- [x] 2.2 跑 `./gradlew core:test`、`python tools/checks/check_java_format.py --base origin/main`、`python tools/check_all.py`、`./gradlew build` 与 `python tools/warsmash.py coverage --exclude-generated`，记录 `core` 行/分支变化。

## 3. 批 2/3：值对象、存档压缩与剩余洼地补测

- [x] 3.1 新增值对象与存档 / 压缩批测试：`units/custom` 的 changeset / `ObjectMap` / `Change` / `WTSFile`、`mpq` 的块表 / 哈希表 / `HashLookup` 与压缩分支、`parsers/w3x/doo` / `w3e` / `unitsdoo` 值对象的小端流往返、默认值与边界，逐项断言字段、字节数、迭代次数与失败原因，具名记录器断言回调次数。
- [x] 3.2 视实测补 `casc/trash` / `storage` / `vfs`、`abilitybuilder/parser` 与 `util` 中无需图形状态的分支，以及 `mdlx` 低装配成本剩余块；不为需 Gdx / OpenGL / `CSimulation` 状态、真实端口或正版资产的包补测，每步以 `./gradlew core:test`、`python tools/check_all.py` 与 `./gradlew build` 验证。

## 4. 以测促修与全绿复核

- [x] 4.1 汇总等价类真红并逐条核对被测类公开契约：测试构造错误按契约修正断言、不放宽；确认生产缺陷才做最小等价改写，每个缺陷一个中文本地提交并报告 hash（明确未推送）。
- [x] 4.2 全绿复核：`./gradlew core:test`、`./gradlew jassparser:test`、`./gradlew build`、`python tools/check_all.py`，用 `git diff --stat` 核对改动只含 `core/test/`、文档、四件套与必要的缺陷修复文件。

## 5. 两套分母实测、阈值拍板与文档

- [x] 5.1 同时记录 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 的逐模块与总行/分支数值，以及 `core` 在两种口径下的行/分支变化；只报实测与相对结论，明确 `core` 两套口径分母同为 82441 行、两套总行分母 113617 / 91241 的差异来自其它模块的生成源码，不虚构达标、不把门禁通过写成整体覆盖率达标。
- [x] 5.2 报出 `build.gradle` 中 `core` 按模块下限（现 8.8%，分母 82441 行）与抬升建议值请人拍板；拍板则同步 `coverageMinimums` 与 `docs/development/build-and-test.md` 并重新实测，未拍板则保持常量并在文档如实说明待拍板状态。
- [x] 5.3 更新 `docs/development/build-and-test.md` 的「测试现状」与「测试覆盖率」小节：本轮按包选点、三批补测、两套分母实测与「分母差异不是质量变化」口径、变更行门禁分母不受影响、CI 不自动执行 ops 链门禁的披露，维护 `last_updated` 与四向 See also；验证 `python tools/checks/check_doc_links.py`、`check_encoding.py`、`check_script_conventions.py` 与 `python tools/check_all.py` 通过。

## 6. 集成验收与本地提交

- [x] 6.1 运行 `python tools/check_all.py`、`python tools/warsmash.py check` / `verify`、`./gradlew build`、`openspec validate --strict cover-core-remaining-logic-packages`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`，验证 16 checks 0 issues、build 成功、增量 ratchet 与提交信息门禁通过；核对 `git diff --stat` 不含 `tools/checks/`、`.github/workflows/`、AOT 元数据与依赖版本线。
- [x] 6.2 按项目流程做本地提交并报告本地提交 hash（明确未推送），验证 `git status --short` 干净；归档前复核本 change 的 delta 与主 specs 的一致性。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
