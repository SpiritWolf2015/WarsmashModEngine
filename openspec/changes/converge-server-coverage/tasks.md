# Tasks

## 1. 选点复核与基线

- [x] 1.1 复核 design D1 的选点数据：`python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 记录两套分母基线（总行 10.78% / 手写 7.47%）与 `server` 行 323/1104（29.26%）、分支 74/330（22.42%）、781 行未覆盖且 79% 集中在 `uberserver` 包；确认 `server/test/` 的 2 个既有测试与 JUnit 5 基建可用。
- [x] 1.2 只读核对 `GamingNetworkServerBusinessLogicImpl`、`GamingNetworkServerToClientWriter`、`HostedGame`、`ChatChannel`、`SessionImpl`、`GamingNetworkServerTracker`、`UserManager` / `UserImpl` 与 protobuf 生成 envelope 的公开 API，确定固定输入与断言取值；确认 `server/test/` 不在 JaCoCo `<module>/src/<package>/<sourcefile>` 映射内、变更行门禁分母不受影响；确认 `server` 无生成源码稀释按模块分母。

## 2. 批 1：值对象与工具补测

- [x] 2.1 新增 `AcceptedGameListKey` 相等性 / `toString`、`UserStats` / `UserRanking` / `UserRank` / `UserImpl` 字段往返与通知次数、`PasswordAuthentication` 低代价哈希往返与非法 token、`SessionImpl` / `HostedGamePlayerData` / `LobbyActionFailureReason` 的断言测试，用具名内存 `UserManager` 记录器避免 `users.db` 文件副作用。
- [x] 2.2 跑 `./gradlew server:test`、`python tools/checks/check_java_format.py --base origin/main`、`python tools/check_all.py`、`./gradlew build` 与 `python tools/warsmash.py coverage --exclude-generated`，记录 `server` 行/分支变化。

## 3. 批 2/3：业务逻辑、协议与游戏补测

- [x] 3.1 新增业务逻辑测试：具名内存 `GamingNetworkClientConnectionContext` / `GamingNetworkServerTracker` 记录器断言握手、账号、登录（重复登录踢 session / 错误密码 / 未知用户 / bad session）、频道、建房、加入、离开、地图上传、游戏列表、聊天 / emote、槽位与开局失败分支的事件名与参数。
- [x] 3.2 新增协议写入器测试：用 `EmbeddedChannel` 捕获 `LobbyServerToClientEnvelope`，逐方法断言协议版本、payload 类型与各字段值，含欢迎消息 / 频道名 / 游戏名 / 地图名 / 用户名 / 消息文本超长时的截断等价类。
- [x] 3.3 视实测补 `HostedGame` / `ChatChannel` 的槽位与消息 fan-out、`LoggingGamingNetworkServerTracker` 日志行格式，以及 `GamingNetworkServerMain` / `LobbyServerPipeline` 中无需真实端口的分支；`@TempDir` 只用于地图写读路径，每步以 `./gradlew server:test`、`python tools/check_all.py` 与 `./gradlew build` 验证。

## 4. 以测促修与全绿复核

- [x] 4.1 汇总等价类真红并逐条核对被测类公开契约：测试构造错误按契约修正断言、不放宽；确认生产缺陷才做最小等价改写，每个缺陷一个中文本地提交并报告 hash（明确未推送）。
- [x] 4.2 全绿复核：`./gradlew server:test`、`./gradlew core:test`、`./gradlew build`、`python tools/check_all.py`，用 `git diff --stat` 核对改动只含 `server/test/`、文档、四件套与必要的缺陷修复文件。

## 5. 两套分母实测、阈值拍板与文档

- [x] 5.1 同时记录 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 的逐模块与总行/分支数值，以及 `server` 在两种口径下的行/分支变化；只报实测与相对结论，明确 `server` 无生成源码、两套口径该模块数值一致，不虚构达标、不把门禁通过写成整体覆盖率达标。
- [x] 5.2 报出 `build.gradle` 中 `server` 按模块下限（现 25%，分母 1104 行手写源码）与抬升建议值请人拍板；拍板则同步 `coverageMinimums` 与 `docs/development/build-and-test.md` 并重新实测，未拍板则保持常量并在文档如实说明待拍板状态。
- [x] 5.3 更新 `docs/development/build-and-test.md` 的「测试现状」与「测试覆盖率」小节：第三个收敛模块、三批补测、两套分母实测与「分母差异不是质量变化」口径、变更行门禁分母不受影响、CI 不自动执行 ops 链门禁的披露，维护 `last_updated` 与四向 See also；验证 `python tools/checks/check_doc_links.py`、`check_encoding.py`、`check_script_conventions.py` 与 `python tools/check_all.py` 通过。

## 6. 集成验收与本地提交

- [ ] 6.1 运行 `python tools/check_all.py`、`python tools/warsmash.py check` / `verify`、`./gradlew build`、`openspec validate --strict converge-server-coverage`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`，验证 16 checks 0 issues、build 成功、增量 ratchet 与提交信息门禁通过；核对 `git diff --stat` 不含 `tools/checks/`、`.github/workflows/`、AOT 元数据与依赖版本线。
- [ ] 6.2 按项目流程做本地提交并报告本地提交 hash（明确未推送），验证 `git status --short` 干净；归档前复核本 change 的 delta 与主 specs 的一致性。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
