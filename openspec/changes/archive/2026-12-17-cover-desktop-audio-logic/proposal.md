# Proposal

## Why

上一批 `core` 按包补测已归档；`desktop` 是当前唯一尚未接入 JUnit 的 Java 模块。桌面启动和实际播放需要原生环境，但 WAV 容器读取与 FLAC 编解码可用内存输入独立断言，适合作为首批补测范围。

## What Changes

- 在 `desktop/test/` 接入现有 JUnit 5 版本，为 WAV PCM 的头部、采样数据边界和无效格式，以及 FLAC 的流信息、样本往返、结束状态和校验失败补回归断言。不启动游戏、窗口或音频设备。
- 把 `desktop` 的 JaCoCo XML 纳入现有 `warsmash.py coverage` 汇总、手写源码诊断与变更行映射；分别记录桌面模块结果及汇总分母的变化，不把新旧百分比直接当作覆盖增长。
- 沿用所有既有阈值，不新增桌面模块的正数下限；同步 `docs/development/build-and-test.md` 的执行方式、报告口径和实测数据。

## Capabilities

### New Capabilities

- `desktop-audio-logic-regression-tests`：用确定性内存样本验证桌面 WAV 与 FLAC 的可观察结果和失败边界。

### Modified Capabilities

- `test-coverage-tracking`：桌面模块有测试、正常生成 XML，且纳入统一覆盖率报告；无测试模块仍可跳过报告。

## Impact

- 改动限于 `desktop/build.gradle` 的测试接线、`desktop/test/`、`tools/warsmash.py` 的模块清单、测试文档及本变更制品。预期不改生产 Java、依赖版本线、门禁脚本、CI 步骤或 AOT 元数据。
- 不改变 20 Hz 锁步、随机数或渲染线程状态归属；不改变 War3 资产支持范围（1.22–1.32.10，不增加 1.33+ 模型或 Lua 支持）。测试不依赖正版资产。
