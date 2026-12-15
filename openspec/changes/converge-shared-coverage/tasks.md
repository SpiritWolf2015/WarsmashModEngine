# Tasks

## 1. 选点复核与基线

- [x] 1.1 复核 design D1 的选点数据：`python tools/warsmash.py coverage --exclude-generated` 记录两套分母基线（总行 6.81% / 手写 6.57%）与 `shared` 手写 281/1334 行（21.06%）、4 个零覆盖包 365 行；确认 `shared/test/` 的 6 个既有测试与 `EmbeddedChannel` 往返基建可用。
- [x] 1.2 只读核对 `GamingNetworkClientToServerWriter`、`GamingNetworkServerToClientNotifier`、`GamingNetworkServerToClientListener`、`War3ID` / `RawcodeUtils`、`NetMapDownloader` 与 protobuf 生成消息的公开 API，确定固定输入与断言取值；确认 `shared/test/` 不在 JaCoCo `<module>/src/<package>/<sourcefile>` 映射内、变更行门禁分母不受影响。

## 2. 批 1：纯工具与值对象补测

- [x] 2.1 新增 `War3ID` / `RawcodeUtils` 的边界与等价类断言，覆盖 `net/warsmash/nio/util` 回调接口与 `net/warsmash/uberserver` 各原因枚举、`GamingNetworkServerToClientListenerAdapter` 的空实现分派。
- [x] 2.2 补齐 `net/warsmash/uberserver/lobby/state` 尚未触达的分支，断言槽位值对象与状态转换语义；跑 `./gradlew shared:test`、`python tools/checks/check_java_format.py --base origin/main`、`python tools/check_all.py`、`./gradlew build` 与 `python tools/warsmash.py coverage --exclude-generated`，记录 `shared` 行/分支变化。

## 3. 批 2/3：协议写入器、通知器与编解码补测

- [x] 3.1 新增协议写入器测试：用 `EmbeddedChannel` 捕获 `LobbyClientToServerEnvelope`，逐方法断言协议版本、消息类型与各字段值，含用户名/频道名/消息文本超长时的截断等价类。
- [x] 3.2 新增通知器与地图下载器测试：用独立具名 listener 断言 fan-out 次数与参数；用 `@TempDir` 与内存 `ByteBuffer` 断言 `NetMapDownloader` 的序列号、`finish()` 与乱序诊断，不启动真实网络。
- [x] 3.3 视实测决定 `networking/codec` 与 `com/etheller/warsmash/networking` 剩余分支的补测深度，复用既有 `EmbeddedChannel` 往返手法；每步以 `./gradlew shared:test`、`python tools/check_all.py` 与 `./gradlew build` 验证。

## 4. 以测促修与全绿复核

- [x] 4.1 汇总等价类真红并逐条核对被测类公开契约：测试构造错误按契约修正断言、不放宽；确认生产缺陷才做最小等价改写，每个缺陷一个中文本地提交并报告 hash（明确未推送）。
- [x] 4.2 全绿复核：`./gradlew shared:test`、`./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`，用 `git diff --stat` 核对改动只含 `shared/test/`、文档、四件套与必要的缺陷修复文件。

## 5. 两套分母实测、阈值拍板与文档

- [x] 5.1 同时记录 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 的逐模块与总行/分支数值，以及 `shared` 在两种口径下的行/分支变化；只报实测与相对结论，明确 151 个 protoc 文件稀释含生成源码口径、不虚构达标、不把门禁通过写成整体覆盖率达标。
- [x] 5.2 报出 `build.gradle` 中 `shared` 按模块下限（现 5.5%，分母含生成源码的 21603 行）与抬升建议值请人拍板；拍板则同步 `coverageMinimums` 与 `docs/development/build-and-test.md` 并重新实测，未拍板则保持常量并在文档如实说明待拍板状态。
- [x] 5.3 更新 `docs/development/build-and-test.md` 的「测试现状」与「测试覆盖率」小节：第二个收敛模块、三批补测、两套分母实测与「分母差异不是质量变化」口径、变更行门禁分母不受影响、CI 不自动执行 ops 链门禁的披露，维护 `last_updated` 与四向 See also；验证 `python tools/checks/check_doc_links.py`、`check_encoding.py`、`check_script_conventions.py` 与 `python tools/check_all.py` 通过。

## 6. 集成验收与本地提交

- [x] 6.1 运行 `python tools/check_all.py`、`python tools/warsmash.py check` / `verify`、`./gradlew build`、`openspec validate --strict converge-shared-coverage`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`，验证 16 checks 0 issues、build 成功、增量 ratchet 与提交信息门禁通过；核对 `git diff --stat` 不含 `tools/checks/`、`.github/workflows/`、AOT 元数据与依赖版本线。
- [x] 6.2 按项目流程做本地提交并报告本地提交 hash（明确未推送），验证 `git status --short` 干净；归档前复核本 change 的 delta 与主 specs 的一致性。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
