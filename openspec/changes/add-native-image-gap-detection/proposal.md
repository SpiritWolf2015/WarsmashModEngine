# Proposal

## Why

`metadataRepository` 1.0.24 只有 Netty 4.1.x 旧元数据，Native Build Tools 在构建期对 Netty 4.2.21 加 `--exclude-config`，连带排除 netty jar 自带的 `native-image.properties`（运行时初始化类）；这个缺口直到用户在 Debian 13 VM 点击 Battle.net 按钮才以 `NoClassDefFoundError: Could not initialize class io.netty.buffer.ByteBufAllocator` 暴露。现有第 16 项配置门禁只做静态 marker 校验，agent 插桩也只覆盖 `runGame` 一个任务，与权威文本「菜单 / 加载地图 / 联机 / 存档四路径」不符，因此既没有静态防回归也没有构建期证据。需要把发现点从"用户手动运行时"提前到"提交前静态检查 / 构建完成后处理 / 自动化冒烟"。

## What Changes

- **静态门禁扩展（不新增检查脚本）**：在第 16 项 `check_native_image_config.py` 内部新增「依赖版本 × 元数据仓库版本」兼容矩阵（Netty 4.2.x + 1.0.24 → 必须排除 `netty-common` / `netty-buffer` / `netty-transport` / `netty-resolver`）、tracing agent 路径覆盖清单与关键类白名单，并配真红/真绿自测；保持 16 项检查数、8 维度、`check_all.py` 自动发现与既有 CI 步骤不变。
- **构建期参数与诊断报告后处理**：给 `desktop` 的 `nativeCompile` 加 `--diagnostics-mode`（只多产出报告、不改二进制语义），在 `tools/warsmash.py` 的 `native` 子命令构建成功后用 Python 标准库解析实际构建命令行中的 `--exclude-config` 与 diagnostics 报告里的类初始化清单，核对关键类不得在 build-time 初始化、netty 官方配置不得被排除；输出英文诊断、失败非零退出。运维能力一律收敛到 `warsmash.py`，不新增平台专属脚本。
- **运行时路径自动化前移**：把联机入口纳入 `graalvmNative.agent` 插桩与 `metadataCopy` 路径清单（与权威文本及 `native-image-libgdx-metadata` 的四路径要求对齐）；给 `warsmash.py play` 增加 Battle.net 场景，用 xdotool 点击入口并断言日志无 `NoClassDefFoundError` / `Exception in thread` 且大厅 TCP 6119 建立连接，截图与日志留痕。
- **文档同步**：`docs/development/build-and-test.md` 与 `docs/how-to/use-ops-script.md` 补充这三层检测的口径与命令；中文 docs 不受运行输出语言规则约束。

**不做**：不新增第 17 项 `check_*.py` 门禁、不新增 CI run step（改 16 检查数 / 13 CI 步骤属 `CODEBUDDY.md` 冻结口径，须逐次人拍板）；不改写 `CODEBUDDY.md` 的 AOT 权威表述与既有 15 项门禁 / CI 检查步骤；不新增第三方依赖；不引入平台专属脚本；不把后处理做成 Gradle 插件或 shell 脚本。

## Capabilities

### New Capabilities

- `native-image-gap-detection`: 在提交前静态检查、构建完成后处理与自动化冒烟三个层次提前发现 native image 元数据 / 配置缺口，覆盖构建期动态生成的 `--exclude-config`、类初始化边界与联机入口路径。

### Modified Capabilities

- `native-image-distribution`: 保留「Native image configuration gate」 requirement 整块，并新增「Extended configuration consistency checks」 requirement，要求门禁机械校验依赖版本兼容矩阵、agent 路径覆盖清单与关键类白名单且检查数 / 维度 / CI 步骤不变；「Reachability metadata and resources」 的 tracing agent 四路径覆盖由本 change 的路径清单静态校验与联机 agent 插桩落地。

## Impact

- 代码 / 配置：`tools/checks/check_native_image_config.py`（marker、自测、兼容矩阵）、`tools/warsmash.py`（`native` 后处理、`play` 联机场景）、`desktop/build.gradle`（`--diagnostics-mode`、`tasksToInstrumentPredicate` 与 `metadataCopy` 路径清单）、`docs/development/build-and-test.md`、`docs/how-to/use-ops-script.md`。
- 规格：`openspec/specs/native-image-gap-detection/spec.md`（新增主规格，归档时同步）、`native-image-distribution` 的 delta；`openspec validate --strict` 与 `python tools/check_all.py` 为制品门禁。
- 依赖 / 系统：复用 Python 标准库、GraalVM CE 25 已有诊断选项与 `xdotool` / `scrot`（VM 已具备）；不改 `graalVmVersion`、`nativeBuildToolsVersion`、`reachabilityMetadataVersion`、`nettyVersion` 版本线，不改 ADR 0003 许可复核结论。
- 明确不触及：不修改 `CSimulation`、技能、寻路、JASS 等模拟逻辑，不改变 20 Hz 锁步确定性、渲染线程状态所有权与网络线程回交方式；不影响支持的 War3 资产版本口径（1.22–1.32.10，CASC 仅 1.32.10+，1.33+ 模型不支持），不改写 ini 资产路径规则。
