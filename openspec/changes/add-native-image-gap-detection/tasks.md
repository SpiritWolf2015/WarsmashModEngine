# Tasks

## 1. 静态门禁扩展（第 16 项内部）

- [x] 1.1 在 `tools/checks/check_native_image_config.py` 内新增「依赖版本 × 元数据仓库版本」兼容矩阵（Netty 4.2.x + 1.0.24 → 四个冲突模块必须排除、版本线组合未覆盖时要求复核）、agent 路径覆盖清单与关键类白名单的 marker / 断言，保持 `FROZEN_CHECKS`、`GATE_DIMENSIONS`、16 检查数、13 CI 步骤与 `check_all.py` 自动发现不变；验证 `python tools/checks/check_native_image_config.py` 输出中 marker / 自测计数增加且 8 维度与 15 冻结检查数不变
- [x] 1.2 为上述每个维度补 `_self_test` 真红 / 真绿案例（去掉排除项、只声明单一路径、删白名单条目时必须被点名），与所校验的 marker 原子提交；验证注入削弱样本后自测按维度报出英文诊断、完整样本通过
- [x] 1.3 跑 `python tools/check_all.py` 与 `openspec validate --strict`，确认 16 检查全 PASS / SKIP 且 `check_subagent_workflow.py` 等既有脚本不受影响

## 2. 构建期诊断与后处理

- [x] 2.1 给 `desktop/build.gradle` 的 `buildArgs` 增加由 `-PnativeDiagnostics` 控制的可选 `--diagnostics-mode`（不动 `--no-fallback`、`-O3`、`--initialize-at-run-time` 与其余 buildArgs）；验证 `python tools/checks/check_native_image_config.py` 仍全绿、构建参数清单与门禁 marker 一致
- [x] 2.2 扩展 `tools/warsmash.py` 的 `native` 子命令：构建成功后读取实际构建命令行记录与 diagnostics 报告，解析 `--exclude-config` 与类初始化清单，断言关键类不在 build-time 初始化、上游库自带配置未被排除，输出英文 `OK:` / `ERROR:` 与检查项计数、失败非零退出；诊断报告缺失或格式不可解析时英文 `WARN:` / `SKIP:` 且不阻断；验证 `--dry-run` 不触发解析、注入削弱样本时返回非零并点名条目
- [x] 2.3 更新 `docs/development/build-and-test.md` 的 AOT 元数据章节与 `docs/how-to/use-ops-script.md` 的 `native` 用法，写明诊断后处理口径与命令；验证 `python tools/checks/check_doc_links.py` 与 `python tools/checks/check_encoding.py` 通过、文档命令可在 VM 上按字面执行
- [x] 2.4 在 Debian 13 VM 上执行 `python3 tools/warsmash.py native --full`，核对构建成功、诊断报告落盘且后处理输出 `OK:`（诊断构建卡死时如实记录并改用已有 `reports/` 报告验证守卫）、二进制仍可用 `--no-fallback` 产出；留痕 VM 侧日志路径

## 3. 联机路径自动化前移

- [x] 3.1 扩展 `desktop/build.gradle` 的 `tasksToInstrumentPredicate` 与 `metadataCopy.inputTaskNames`，使声明覆盖菜单 / 加载地图 / 联机 / 存档四路径并与 1.1 的静态清单一致，仍排除 `test` 任务；验证 `python tools/checks/check_native_image_config.py` 的路径清单断言通过且 `./gradlew build` 可编译（VM 上执行）
- [x] 3.2 给 `tools/warsmash.py play` 增加联机入口场景：复用 `play_window_id()` / `play_scale()` / `play_input()` 与 `PLAY_ERROR_MARKERS`，激活窗口后点击 Battle.net 入口，断言日志无 `NoClassDefFoundError` / `Exception in thread` 且大厅 TCP 6119 建立连接，日志与截图写入 `--out`；无 xdotool 时英文 `WARN:` 跳过且不伪装通过；验证 `--dry-run` 与无 X11 工具分支行为
- [x] 3.3 更新 `docs/how-to/use-ops-script.md` 的 `play` 用法与 `docs/development/build-and-test.md` 的自动玩一局自测章节，补联机场景命令与断言口径；验证 `python tools/checks/check_doc_links.py` 与 `python tools/checks/check_encoding.py` 通过
- [x] 3.4 在 Debian 13 VM 上启动 `./gradlew server:runLobby`（TCP 6119 监听）并跑联机场景，核对 `ss -tnp` 出现 ESTAB 连接、日志无类初始化失败、`OK:` 报告与截图落盘；如实记录实测结果，不虚构通过结论

## 4. 集成验证与交付

- [x] 4.1 在 VM 上跑 `python3 tools/warsmash.py verify`（或 `python tools/check_all.py` + `openspec validate --strict` + `./gradlew build`），确认 16 检查 / 8 维度 / 13 CI 步骤 / H1-H4 与 20 Hz 锁步相关门禁均未受影响
- [x] 4.2 核对 delta 规格与主规格一致性、文档四向 See also 与编码基线；每个实现步骤单独本地提交并报告 hash 且明确**未推送**，远端同步由程序员手动执行

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主规格。
- 验证归档后的 `openspec/specs/native-image-gap-detection/spec.md` 与 `native-image-distribution` 主规格内容。
