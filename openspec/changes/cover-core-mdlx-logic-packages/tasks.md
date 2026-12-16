# Tasks

## 1. 选点复核与基线

- [x] 1.1 复核 design D1 的选点数据：`python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 记录两套分母基线（总行 13.43% / 手写 10.77%）与 `core` 行 4475/82441（5.43%）、分支 1003/34222（2.93%），确认 227 个包 / 3589 个 sourcefile、185 个零覆盖包、31 个平台无关零覆盖包与主导洼地分布；确认 `core/test/` 的 35 个既有测试与 `MdlxBinaryRoundTripTest` 的 `BinaryWriter` / `BinaryReader` / `MdlTokenOutputStream` 内存装配基建可用，确认 `core` 无生成源码排除项、两套口径下分母相同。
- [x] 1.2 只读核对 `MdlxBlockDescriptor` / `MdlxModel` / 各 `Mdlx*` 块、`Mdlx*Timeline` 与 descriptor、`MdlTokenInputStream` / `MdlTokenOutputStream` / `MdlUtils`、`com/hiveworkshop/json`、`mpq/compression`、`casc/vfs` 与 `storage` 的公开 API，确定固定输入与断言取值；确认 `core/test/` 不在 JaCoCo `<module>/src/<package>/<sourcefile>` 映射内、变更行门禁分母不受影响。

## 2. 批 1：MDLX 块与描述符补测

- [x] 2.1 新增 `Mdlx*Descriptor` 块标识与分派、`MdlxModel` chunk 装配、各模型块（`MdlxExtent` / `MdlxSequence` 之外）的 `readMdx` / `writeMdx` 往返与默认值断言测试，用 `BinaryWriter` / `BinaryReader` 内存缓冲与固定输入避免图形上下文、资产与网络依赖，覆盖边界与非法输入等价类。
- [x] 2.2 跑 `./gradlew core:test`、`python tools/checks/check_java_format.py --base origin/main`、`python tools/check_all.py`、`./gradlew build` 与 `python tools/warsmash.py coverage --exclude-generated`，记录 `core` 行/分支变化。

## 3. 批 2/3：时间线、MDL 文本流与平台无关辅助包补测

- [x] 3.1 新增时间线与 MDL 文本流批测试：`Mdlx*Timeline` 与 descriptor、`MdlxAnimatedObject`、`MdlTokenInputStream` / `MdlTokenOutputStream` / `MdlUtils` 的 token 读写、块迭代与失败原因，以及 `com/hiveworkshop/rms/parsers/mdlx/mdl` / `timeline` 子包，具名记录器断言回调次数与写出字节数。
- [x] 3.2 新增平台无关辅助包批测试：`com/hiveworkshop/json`、`mpq/compression` / `huffman`、`com/hiveworkshop/blizzard/casc/vfs` / `storage` / `trash`、`com/etheller/warsmash/datasources` / `units/manager` 中无需真实文件或端口的分支，逐项断言字段、次数与失败原因。
- [x] 3.3 视实测补剩余平台无关洼地中无需真实端口或资产的分支；不为需 Gdx / OpenGL / `CSimulation` 状态的包补测，每步以 `./gradlew core:test`、`python tools/check_all.py` 与 `./gradlew build` 验证。

## 4. 以测促修与全绿复核

- [x] 4.1 汇总等价类真红并逐条核对被测类公开契约：测试构造错误按契约修正断言、不放宽；确认生产缺陷才做最小等价改写，每个缺陷一个中文本地提交并报告 hash（明确未推送）。
- [x] 4.2 全绿复核：`./gradlew core:test`、`./gradlew jassparser:test`、`./gradlew build`、`python tools/check_all.py`，用 `git diff --stat` 核对改动只含 `core/test/`、文档、四件套与必要的缺陷修复文件。

## 5. 两套分母实测、阈值拍板与文档

- [x] 5.1 同时记录 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 的逐模块与总行/分支数值，以及 `core` 在两种口径下的行/分支变化；只报实测与相对结论，明确 `core` 两套口径分母同为 82441 行、两套总行分母 113617 / 91241 的差异来自其它模块的生成源码，不虚构达标、不把门禁通过写成整体覆盖率达标。
- [x] 5.2 报出 `build.gradle` 中 `core` 按模块下限（现 4.9%，分母 82441 行）与抬升建议值请人拍板；拍板则同步 `coverageMinimums` 与 `docs/development/build-and-test.md` 并重新实测，未拍板则保持常量并在文档如实说明待拍板状态。
- [x] 5.3 更新 `docs/development/build-and-test.md` 的「测试现状」与「测试覆盖率」小节：本轮按包选点、三批补测、两套分母实测与「分母差异不是质量变化」口径、变更行门禁分母不受影响、CI 不自动执行 ops 链门禁的披露，维护 `last_updated` 与四向 See also；验证 `python tools/checks/check_doc_links.py`、`check_encoding.py`、`check_script_conventions.py` 与 `python tools/check_all.py` 通过。

## 6. 集成验收与本地提交

- [x] 6.1 运行 `python tools/check_all.py`、`python tools/warsmash.py check` / `verify`、`./gradlew build`、`openspec validate --strict cover-core-mdlx-logic-packages`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`，验证 16 checks 0 issues、build 成功、增量 ratchet 与提交信息门禁通过；核对 `git diff --stat` 不含 `tools/checks/`、`.github/workflows/`、AOT 元数据与依赖版本线。
- [ ] 6.2 按项目流程做本地提交并报告本地提交 hash（明确未推送），验证 `git status --short` 干净；归档前复核本 change 的 delta 与主 specs 的一致性。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
