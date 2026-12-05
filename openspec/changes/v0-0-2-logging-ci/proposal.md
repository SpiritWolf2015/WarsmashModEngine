# Proposal

## Why

v0.0.1 已让构建链稳定在 JDK 25 + Gradle 9.3.0，但日志仍是散落的 `System.out/err`（123 个文件、415 处）与 106 处 `printStackTrace`，且仓库没有任何自动化校验：文档断链、ini 配置错误、第三方版权头缺失只能靠人工发现。按 [版本里程碑规划](../../../docs/development/roadmap.md) 的"基础设施先行"原则，这是 v0.0.3 网络栈替换与 Phase 1 帧同步改造前的地基阻塞项。

## What Changes

- 引入 log4j2（api + core）与统一配置文件；**全量替换** 415 处 `System.out`/`System.err` 输出调用与 106 处 `printStackTrace`，覆盖全部 6 个模块、123 个文件（`System.setOut`/`setErr` 等运行时重定向配置调用与 `System.in` 不属于替换范围）
- **BREAKING**：控制台输出格式、目标与 `-nolog` 语义由 log4j2 appender 接管；依赖 `Logs/` 下固定格式日志的脚本或人工流程需复核
- 新增仅依赖 Python 标准库的校验脚本，覆盖 ini 配置、协议定义、文档链接、版权头；并为后续 v0.0.3 新增的 `.proto` 预留检查能力（当前仓库无 `.proto`，脚本在无文件时报告跳过）
- 新增 GitHub Actions workflow：PR 上自动运行校验脚本与 `./gradlew build`（JDK 25）
- 更新 `docs/development/` 下相关页面（`contributing.md` 仍写着 JDK 17 / Gradle 7.3.3），并补记 log4j2 的 Apache-2.0 依赖许可说明

## Capabilities

### New Capabilities

- `logging`: 应用运行时日志的统一行为——诊断输出经统一日志门面、级别与输出目标可配置、启动与 `-nolog` 行为不退化，且不把日志内容引入模拟状态。
- `repository-checks`: 仓库静态校验与 PR 自动检查——ini 配置、协议定义、文档链接、版权头（含后续 `.proto`）的检查能力，以及在 PR 上自动触发并阻断不合规改动。

### Modified Capabilities

无。现有 `build-toolchain` capability 的 6 条 Requirement 不变；本变更不改变 JDK / Gradle 版本要求，也不修改其场景。

## Impact

- 源码：6 个模块共 123 个 Java 文件被修改；其中大量文件转写自 mdx-m3-viewer、HiveWE、Project Nayuki 等第三方项目，**必须逐文件保留原有版权头**
- 构建：根 `build.gradle` 增加 `log4j2Version` 与各模块依赖；新增 log4j2 配置资源
- 新增文件：`tools/` 下的 Python 校验脚本、`.github/workflows/` 下的 workflow、log4j2 配置
- 运行时：`DesktopLauncher` 的 `Logs/` 重定向与 `-nolog` 需与 log4j2 appender 共存并实测
- 文档：`contributing.md`、`build-and-test.md`、`writing-docs.md`、`licensing.md`
- **模拟逻辑与锁步确定性**：本变更**不改变** `CSimulation`、技能、寻路、JASS 的语义、数值或控制流。但全量日志替换会触及包含模拟逻辑的文件，因此只允许替换日志语句本身：不得引入挂钟时间、线程调度或未播种随机到模拟状态，不得把日志级别或日志输出作为模拟分支条件，20 Hz 固定步长不变。
- **War3 资产版本**：**不影响**支持范围，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）；不改资产解析、CASC 前缀与 ini 的路径格式约定。
