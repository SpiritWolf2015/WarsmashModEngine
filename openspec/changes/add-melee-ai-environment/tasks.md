# Tasks

## 1. AI 脚本清单与加载

- [x] 1.1 新增独立的 AI 脚本清单常量与 `DataSource` 路径/基名回退解析，缺脚本时给英文诊断且不阻断；验证 `./gradlew core:test` 与新增的路径解析单测通过
- [x] 1.2 补 `core/test` 下的 AI 脚本装载断言（命中、缺失、基名回退三种情形）；验证测试通过且 `check_java_format.py --base origin/main` 增量 ratchet 通过

## 2. 环境装配与 native 注册

- [x] 2.1 在 `CommonEnvironment` 侧注册 melee AI 启动所需最小 native 集并委托 `JassAIEnvironment`；验证 `Declared natives without implementation` 诊断中不再点名这些启动 native
- [ ] 2.2 在 melee 初始化（`config()` / `main()` 之后）装配 `JassAIEnvironment` 并调用其 `main()` 排队 `main` 线程；验证 `Initialization thread` 诊断出现 AI main 线程且地图仍可进入对战
- [ ] 2.3 为 `COMPUTER_*` 槽位按 `AIDifficulty` 启动 AI 线程，`USER` 槽位不启动；验证同 seed 两次冒烟的 AI 决策序列一致、20 Hz 步进不变

## 3. 确定性与回归验证

- [ ] 3.1 在 VM 上跑 `python3 tools/check_all.py`、`openspec validate --strict`、`./gradlew build`，确认 16 检查 / 8 维度 / H1-H4 未受影响；如实记录结果
- [ ] 3.2 在 VM 上用带 3 个 `COMPUTER_INSANE` 槽位的房间走一次完整建房→开始→对战冒烟，核对服务器 `finishedTurn` 与客户端 AI 决策日志，只报实测与相对结论、不虚构通过

## 4. 文档与交付

- [ ] 4.1 更新中文 `docs/` 的 AI 覆盖边界与未实现 native 兜底口径，保持四向 See also 与编码基线；验证 `check_doc_links.py` / `check_encoding.py` 通过
- [ ] 4.2 核对 delta 规格与主规格一致性；每个实现步骤单独本地提交并报告 hash 且明确**未推送**，远端同步由程序员手动执行

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主规格。
- 验证归档后的 `openspec/specs/melee-ai-environment/spec.md`。
