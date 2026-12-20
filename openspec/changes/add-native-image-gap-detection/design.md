# Design

## Context

动机见 `proposal.md` 的 Why。当前状态与约束：

- 第 16 项配置门禁 `tools/checks/check_native_image_config.py` 已有 `AUTHORITY_MARKERS` / `BUILD_MARKERS` / `VERSION_MARKERS` / `METADATA_MARKERS` / `FROZEN_CHECKS` / `GATE_DIMENSIONS` 与 `_self_test` 真红真绿自测；`python tools/check_all.py` 自动发现 16 项检查，8 个维度与 13 个 CI run steps 属 `CODEBUDDY.md` 冻结口径。
- `desktop/build.gradle` 的 `graalvmNative.agent` 只把 `runGame` 加入 `tasksToInstrumentPredicate` 与 `metadataCopy.inputTaskNames`，与权威文本及 `native-image-libgdx-metadata`「菜单 / 加载地图 / 联机 / 存档」四路径要求不一致；`metadataRepository` 已按 D3 用 `excludedModules` 排除四个冲突 Netty 模块（本 change 之前的解阻提交）。
- GraalVM CE 25 的 `--diagnostics-mode` 输出类初始化等 image-build 信息到 diagnostics folder，`-H:+PrintClassInitialization` 输出被证明可构建期初始化的类清单，`--exclude-config` 是插件按元数据仓库匹配生成的 non-standard 选项；Debian 13 VM 已具备 `xdotool` / `scrot` 与 1.27a 资产。
- 运维能力一律收敛到 `tools/warsmash.py` 的跨平台 Python 标准库子命令；检查脚本只用标准库、列表形式调用外部命令、运行时输出英文、中文注释与 docstring。

**冻结项确认**：`--no-fallback`、`fallback = false`、版本化 reachability 元数据、Windows / Linux 两条 native CI job、既有 15 项门禁与 CI 检查步骤、H1/H2/H3/H4 与 `java-hotswap-shape` 口径一律不动；不引入依赖已移除 GraalVM 内部 API 的第三方 Feature；helper-free 依赖线不变。本 change 不修改任何 Java 源码，也不触及 `CSimulation` / 技能 / 寻路 / JASS，因此 20 Hz 锁步确定性、渲染线程状态所有权与网络线程 `Gdx.app.postRunnable()` 回交方式不变。

## Goals / Non-Goals

**Goals:**

- 把 native image 元数据 / 配置缺口的发现点提前到提交前静态检查、构建完成后处理与自动化冒烟。
- 让静态门禁能覆盖"依赖版本 × 元数据仓库版本"组合与"agent 路径覆盖清单/关键类白名单"。
- 让后处理能基于构建期实际生成的 `--exclude-config` 与类初始化诊断报告做断言，而不是只读仓库文本。
- 让联机入口成为可自动触发并断言的场景，且 tracing agent 声明与权威文本四路径对齐。

**Non-Goals:**

- 不新增第 17 项检查脚本、不新增 CI run step、不改 `check_all.py` 自动发现。
- 不改写 `CODEBUDDY.md` 的 AOT 权威表述、不新增 OpenSpec 主规格以外的架构决策记录。
- 不把后处理做成 Gradle 插件、Groovy 任务或 `.sh` / `.ps1` 脚本；不引入新框架或第三方库。
- 不承诺"完全不需要运行时验证"：封闭世界 AOT 未覆盖路径仍可能漏，见 Risks。

## Decisions

### D1 静态检测扩展放进第 16 项门禁内部

在 `check_native_image_config.py` 内新增兼容矩阵、agent 路径覆盖清单与关键类白名单的 marker / 断言与 `_self_test` 案例，保持 16 检查、8 维、13 CI 步骤与自动发现不变。理由：`CODEBUDDY.md` 的冻结口径允许第 16 项门禁内部做 marker / 自测窄扩展，且现有 `expect_hit` / `expect_clean` 自测形态可直接复用。备选「新增 `check_native_gap_detection.py`」会改检查数与 CI 步骤，属需逐次人拍板的冻结项，已排除。

### D2 构建期证据用诊断选项 + 后处理，收敛到 `warsmash.py native`

给 `desktop` 的 `buildArgs` 加由 `-PnativeDiagnostics` 控制的**可选** `--diagnostics-mode`，`warsmash.py native --diagnostics` 显式触发诊断构建；`warsmash.py` 的 `native` 子命令在 `nativeCompile` 成功后读取实际构建命令行记录（`command-line_*.txt`）与类初始化报告（`class_initialization_report_*.csv`），解析 `--exclude-config` 与类初始化清单，按"关键类不得 build-time 初始化、上游库自带配置不得被排除"断言，输出英文诊断、失败非零退出。理由：运维功能一律收敛到 `warsmash.py`，Python 标准库跨平台，且 `native` 已经是唯一 native 构建入口；实测 Debian 13 VM 上默认开启 `--diagnostics-mode` 会让 native-image 编译阶段 watchdog 报无活动并卡死，因此默认构建不启用、诊断报告按需产出，后处理对已有 `reports/` 报告仍可解析，缺失时英文 WARN / SKIP 不阻断。备选「在 Gradle 里写 Groovy 后处理」或「新增固化脚本」违反只用跨平台 Python 脚本的约定，已排除。

### D3 后处理断言构建期产物而非静态文本

纯静态读 `desktop/build.gradle` 只能证明"写没写 `excludedModules`"，无法证明插件按 `metadataRepository` 版本动态生成的 `--exclude-config` 没排除 netty 官方 `native-image.properties`；这次事故正是该情形。因此静态层（D1）只负责防已知坑复发，构建期层负责抓未知的插件动态决策，两层互补。备选「只加静态 marker」成本更低但不能覆盖根因，不单独采用。

### D4 联机路径用 `play` 场景 + agent 路径清单对齐

扩展 `graalvmNative.agent` 的插桩任务与 `metadataCopy` 路径清单，使声明覆盖菜单 / 加载地图 / 联机 / 存档四路径，并由 D1 静态校验清单与权威文本一致；给 `warsmash.py play` 增加 Battle.net 场景，复用现有 `play_window_id()` / `play_scale()` / `play_input()` 的 xdotool 输入注入与 `PLAY_ERROR_MARKERS` 日志断言，追加"无 `NoClassDefFoundError` / `Exception in thread` 且大厅 TCP 6119 建立连接"的断言与截图留痕。理由：`play` 已有启动、驱动、等待、日志/截图断言与英文 `OK:` / `ERROR:` / `WARN:` 报告框架，扩展场景比新建子命令更小；agent 扩展仍限定在 `tasksToInstrumentPredicate`，避免普通 JDK 上的 `test` 任务带 native-image-agent 库。备选「新建 `play-lobby` 子命令 / 独立 shell 脚本」被排除。

### D5 文档与命令口径

`docs/development/build-and-test.md` 补 AOT 元数据章节的兼容矩阵与后处理口径、`docs/how-to/use-ops-script.md` 补 `native` 后处理与 `play` 联机场景用法；中文 docs 不受运行输出英文规则约束，脚本新增输出一律英文。

## Risks / Trade-offs

- [GraalVM 诊断报告格式随版本变化] → 后处理只解析稳定字段（类全名、`--exclude-config` 的 jar 与资源模式），报告缺失或格式不可解析时输出英文 `WARN:` / `SKIP:` 且不阻断，不伪造通过结论；版本线升级由 D1 兼容矩阵提示复核。
- [诊断选项默认开启会拖死构建] → 改为由 `-PnativeDiagnostics` 控制的可选开关，默认构建不受影响；诊断构建在低内存 VM 上仍可能卡死，后处理复用已有 `reports/` 报告、缺失时英文 WARN / SKIP 且不阻断，不伪造通过结论。
- [X11 自动化工具缺失或窗口焦点被其它窗口抢占] → 复用 `play` 现有 `windowactivate` / 无工具时英文 WARN 跳过的行为；连接断言用独立的端口检查，不靠截图判断。
- [agent 路径扩展触发 tracing agent 历史限制] → `tasksToInstrumentPredicate` 仍排除 `test` 任务；只增加声明与对应启动路径，不改依赖线。
- [冻结口径被误触] → D1 明确检查数 / 维度 / CI 步骤不变；每步以 `python tools/check_all.py` 与 `openspec validate --strict` 验证。
- [未覆盖路径仍可能漏] → 三层是"提前发现"，不是完备证明；如实记录覆盖的路径，不宣称封闭世界语义已完全可静态证明。

## Migration Plan

无数据迁移。按 D1 → D2 → D4 → D5 顺序实施，每步单独本地提交并报告 hash 未推送；每步运行 `python tools/check_all.py`、`openspec validate --strict`，构建期后处理与联机场景在 Debian 13 VM 上实测（重负载只在 VM）。回滚：逐提交 revert 后处理、场景与门禁扩展即可恢复现状，不影响 `desktop:runtime` / `desktop:dist` / native 三类产物线，也不改 `--no-fallback`。

## Architecture Principles Compliance

- **SRP**：第 16 项门禁仍只做配置一致性校验，构建期后处理与 X11 冒烟分别归属 `warsmash.py` 的 `native` / `play` 子命令，职责不混杂。
- **OCP**：新增检测通过 marker 表、兼容矩阵数据表与自测案例扩展，不改 `run(root)` 分派与既有检查流程。
- **LSP / DIP / ISP**：不新增 Java 类型或接口，不改动模块依赖与抽象，全部不触及。
- **LoD**：后处理只读构建产物与诊断报告，不进入 Gradle 插件内部状态。
- **CARP**：复用 `play` 现有窗口查找、输入注入、日志断言与截图留痕，不新建平行框架。
- 本 change 不触及 Java 源码；上述原则不得覆盖 H1/H2/H3/H4、2000/200 有效行红线、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头。
