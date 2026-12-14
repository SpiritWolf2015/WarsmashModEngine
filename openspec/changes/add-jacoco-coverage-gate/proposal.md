# Proposal

## Why

上一轮实测表明项目没有任何持续跟踪的覆盖率指标：仓库未配置 JaCoCo 或同类插件、CI 无覆盖率步骤、也无报告产物；用临时 init script 一次性测得 5 个模块总行覆盖率仅 3.57%（4061/113616），59 个 `@Test` 方法分散在 36 个测试/辅助文件中。要阻止覆盖率静默倒退，必须把「生成报告 + 阈值门禁 + 可复现汇总」并入常规构建与一站式运维入口，而不是依赖一次性探针。

## What Changes

- 在根 `build.gradle` 对全部 Java 子项目应用 Gradle 内置 `jacoco` 插件并显式固定 `toolVersion` 为当前最新稳定线 0.8.16；配置 `jacocoTestReport` 输出 XML 报告，配置 `jacocoTestCoverageVerification` 以按模块的保守最小行覆盖率做 ratchet 式门禁，并让 `check` 依赖该校验。CI 的 `./gradlew build` 步骤因此自动执行覆盖率门禁，不需改动 CI。
- 在 `tools/warsmash.py` 新增 `coverage` 子命令：触发报告生成、用标准库解析 5 个模块的 JaCoCo XML、输出英文的逐模块与汇总行/分支覆盖率、断言总行覆盖率不低于版本化下限，低于下限即非零退出并给出英文诊断；把该子命令接入 `verify` 链与命令分组清单。
- 同步中文 `docs/development/build-and-test.md`（覆盖率口径、命令、实测基线 3.57% 与阈值）、`docs/how-to/use-ops-script.md`（命令速查）与 `docs/development/licensing.md`（JaCoCo 构建期工具登记），并更新 `last_updated`。
- 不新增 `tools/checks/check_*.py`、不改 `tools/check_all.py` 自动发现、不改 `.github/workflows/ci.yml` 步骤、不改 AOT 冻结的 16 项检查数 / 8 个评审维度 / 冻结门禁脚本与依赖版本线；不改主 specs（归档时由本 change 的 delta 同步）。
- 报告产物落在各模块 `build/reports/jacoco/` 下（构建产物，不入库）；不引入新框架、不改游戏运行时代码。

## Capabilities

### New Capabilities

- `test-coverage-tracking`: 单元测试覆盖率作为可重复度量的仓库指标——常规构建产出报告、ratchet 式门禁阻止倒退、运维入口给出可复现的英文汇总。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载覆盖率契约，不改 repository-checks 等主规格的既有需求。 -->

## Impact

- 代码范围：根 `build.gradle`、`tools/warsmash.py`、`docs/development/build-and-test.md`、`docs/how-to/use-ops-script.md`、`docs/development/licensing.md`，以及本 change 的四件套。
- 触及构建与运维工具链，不触及 simulation 逻辑、20 Hz 锁步固定步长、渲染线程状态所有权、`getSeededRandom()` 或任何 `.java` 源码；不改 Java 热更形态、编码基线（UTF-8 无 BOM / LF）与 `check_java_format.py` 增量 ratchet。
- 支持的 War3 资产版本不变：仍为 1.22–1.32.10（1.27a 为 BLP/MPQ、1.32.10 为 DDS/CASC），不假设 1.33+ 模型格式或 Lua；ini 路径继续只用正斜杠。
- 不改 native-image 元数据、jlink / fat jar 回退产物、AOT 冻结的 16 项门禁 / 8 维度 / CI 步骤与依赖版本；JaCoCo 只在构建期使用，不进入分发产物。
