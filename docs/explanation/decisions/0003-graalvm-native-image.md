---
title: 引入 GraalVM Native Image AOT 产物与许可复核
last_updated: 2026-12-06
status: proposed
---

# 0003 — 引入 GraalVM Native Image AOT 产物与许可复核

## 背景

项目现有两条产物线都带 JRE：`desktop:runtime` 用 `org.beryx.runtime` 2.0.1 经 jlink 产出精简 JRE 镜像（`desktop/build/image`），`desktop:dist` 产出 fat jar；玩家机器上必须有可运行的 JVM。用户拍板「去 JRE 分发」是硬需求，并接受 native 产物上放弃 JVM 热更与 APM、承担三平台 native 构建与 reachability metadata 的持续维护成本。

GraalVM for JDK 25 与 JDK 25 同步 GA，Native Build Tools 1.1.x 兼容 Gradle 9.3，LWJGL 3.3.3+ 官方支持 Native Image，技术上可把应用与裁剪 JDK 运行时静态链接成单个可执行文件。但封闭世界 AOT 会引入新的**许可与分发边界**：项目自身是 AGPL-3.0（见 [ADR 0001](0001-agpl-license.md)），而 GraalVM CE 为 GPLv2 + Classpath Exception、Oracle GraalVM 为 GFTC，静态链接的 SubstrateVM 运行时、`gdx-svmhelper`、LWJGL 及其原生库各有独立许可与版权声明；同时 native 产物不再具备 JVMTI / `java.lang.instrument` / attach / javaagent APM / 类重定义能力。

用户另行明确：本项目 Java 源码仍严格符合 JVM 热更规范、一个 `.java` 只允许声明一个语法主体，现有项目规范与 CI 检查不变。因此 AOT 只是并存的第三类产物属性，不构成 [ADR 0002](0002-why-java17.md) 修订段所述热更依据的退役或改写。

## 决策

新增并存的**第三类产物** `nativeCompile`：用 `--no-fallback` 产出不带 JRE 的可执行文件，保留 `desktop:runtime` 与 `desktop:dist` 作为回退；依赖取当前最新稳定线（GraalVM 25.x、Native Build Tools 1.1.x、LWJGL 3.3.3+ 的最新 3.3.x、reachability metadata repository 1.0.24）；依赖线为 helper-free，不再包含 `gdx-svmhelper`，LibGDX 内部反射由 `graalvmNative.agent` 的 tracing agent 覆盖四路径并与 `metadataRepository` 1.0.24 合并，反射 / JNI / 资源 / ServiceLoader / 动态代理目标版本化登记在 `META-INF/native-image/...`；每个目标平台用匹配 runner 与 C 工具链单独构建，由第 16 项配置一致性门禁校验同口径。

**许可复核结论与约束**（本文为条款与事实梳理，**非法律建议**，与 [开源许可与 Fork 限制](../../development/licensing.md) 同口径）：

- 新增依赖与 GraalVM 发行版的许可、版权声明与第三方 NOTICE 逐项登记在 `docs/development/licensing.md` 与发布产物中，不得移除任何既有版权头。
- GraalVM CE 的 GPLv2 + Classpath Exception 与 Oracle GraalVM 的 GFTC 是两条不同分发路径，选择哪条须在对外发布前明确记录；与 AGPL-3.0 项目静态链接 SubstrateVM 运行时的分发边界须咨询法律专业人士复核。
- 不再随 AOT 产物分发 `gdx-svmhelper`；LWJGL 及其 `.*\.(so|dll|dylib)` 原生库按各自许可随包分发并保留声明。
- reachability metadata repository（`graalvm-reachability-metadata` 1.0.24）与 GraalVM Native Image tracing agent（`graalvmNative.agent`）按 [开源许可与 Fork 限制](../../development/licensing.md) 登记为构建期元数据源 / 采集工具，不进入分发产物；1.0.24 对照 release metadata 核实为最新稳定线（排除 RC / 预览）。
- **未复核完成前，native 产物不作为对外默认发布物**，本 ADR 状态保持 `proposed`，`desktop:runtime` 仍是默认产物；直接实测的帧时间与 20 Hz 步进稳定性验收不达标同样回退 jlink（开源工具链无 PGO 与 GraalNN / ML 静态 profile 推断，峰值吞吐不是硬指标，只报实测曲线与相对结论、不设数值阈值）。

## 后果

- 正面：得到无需 JRE 的单可执行文件分发能力；jlink 与 fat jar 保留，回退路径明确；H1 一文件一主体与 H1/H2/H3/H4 恰好降低 AOT 静态分析的不确定性，无需改源码规范即可获益。
- 负面：反射、JNI、资源与 ServiceLoader 元数据需持续维护，新增字段 / 类型可能要同步；两平台各自构建带来 CI 成本，macOS 因 hosted runner 长期无法获取暂不纳入 CI；native 产物上热更、Arthas、attach 诊断与 javaagent APM 不可用，只能重新发版；无 JIT 的峰值吞吐下降可能吃掉 50 ms 帧预算；静态链接运行时的许可边界带来法务复核义务。
- 上述能力缺失仅为**产物属性**，不改写 `java-hotswap-shape` 主规格 Purpose、ADR 0002 修订段、`CODEBUDDY.md` 既有小节与既有 15 项门禁 / CI 检查步骤。

## 备选方案

- 直接以 native 产物替换 `desktop:runtime` — 无回退路径，且许可未复核前不可对外默认发布，已否决。
- 只做一次性 spike 不落仓库产物 — 不满足「去 JRE 分发」硬需求，已否决。
- 长期依赖 `-H:Preserve=all` 代替版本化元数据 — 镜像膨胀且不可审计，已否决。
- 沿用社区示例的 GraalVM 22.3.1 / Native Build Tools 0.9.x / LibGDX 默认 LWJGL — 不满足 JDK 25 与 native-image 兼容，且违反最新稳定线偏好，已否决。

## See also

- Tutorial → [快速开始](../../getting-started/quickstart.md)
- How-to → [构建发布版镜像](../../how-to/build-release.md)
- Reference → [模块职责](../../reference/modules.md)
- Explanation → [架构决策记录](README.md)
- Development → [开源许可与 Fork 限制](../../development/licensing.md)
