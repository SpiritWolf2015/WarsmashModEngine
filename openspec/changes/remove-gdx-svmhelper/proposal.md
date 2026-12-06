# Proposal

## Why

`graalvm-native-image` 活动变更引入的 `gdx-svmhelper` 1.12.1 与升级后的 2.0.1 均不兼容 GraalVM 25：其 `AnnotationFeature.beforeAnalysis` 仍调用 GraalVM 22.3.1 内部 API `FeatureImpl$FeatureAccessImpl.findAnnotatedClasses(java.lang.Class)`，该签名在 GraalVM 25 已移除，`./gradlew nativeCompile` 抛 `java.lang.NoSuchMethodError` 并 BUILD FAILED（2.0.1 只是把 Feature 从 3 个减到 2 个）。对照实验临时从根 `build.gradle` 移除该依赖后，`nativeCompile` 成功产出 84.06 MiB 的 `warsmash.exe`（11,314 types / 1,036 reflection types / 152 resources），证明阻塞只在这个 Feature；该 exe 直接启动到 `DesktopLauncher.main` 无需 JRE，随后因 AWT JNI 元数据缺失报 `NoSuchMethodError: java.awt.Toolkit.getDefaultToolkit()`，构建输出建议 `AWT: Use the tracing agent to collect metadata for AWT`。用户已明确拍板：**另起变更并走规格门；移除/替换 gdx-svmhelper，LibGDX 反射改由 tracing agent + reachability metadata repository 覆盖**。本变更把该方向固化为可实施、可验证的元数据策略，不触碰既有 Java 源码规范。

## What Changes

- **移除阻塞依赖**：从根 `build.gradle` 删去 `implementation("io.github.berstanio:gdx-svmhelper:$svmHelperVersion") { ... }` 与 `svmHelperVersion = '2.0.1'` 常量，并删去针对其内置 GraalVM `svm:22.3.1` 的 `exclude` 注释；不再引入任何依赖已移除 GraalVM 内部 API 的第三方 `Feature` 实现
- **LibGDX / LWJGL / AWT 反射改用两条可审计来源**：`graalvmNative.agent`（tracing agent，覆盖菜单 / 加载地图 / 联机 / 存档路径，`config-merge-dir` 合并）与 `metadataRepository`（`reachabilityMetadataVersion = '1.0.24'`）承担库自身内部用法；业务类型、自定义 SPI 与 AWT Toolkit 相关条目版本化登记在 `META-INF/native-image/...` 的 `reachability-metadata.json` / `reflect-config.json` / `resource-config.json` / `jni-config.json` / `proxy-config.json` 与资源清单中
- **验收口径**：以带冻结 `--no-fallback` 参数的 native 冒烟与启动验证（能启动、能出 OpenGL 3.3 画面、能出声、能加载 `.w3x`，用本机 1.27a 资产 + 临时 ini，路径用正斜杠）证明 `java.awt.Toolkit.getDefaultToolkit()` 与 LibGDX / LWJGL 反射目标在封闭世界内可解析；`--no-fallback` 在 GraalVM 25 已废弃且无效果，仅作为冻结的构建参数保留，缺失暴露机制是封闭世界 AOT + `fallback = false` + 版本化元数据门禁 + 启动冒烟；PGO/帧时间验收阈值继承自活动 delta `openspec/changes/graalvm-native-image/specs/native-image-distribution/spec.md` 的「Acceptance and rollback」requirement，不达标则保留 `desktop:runtime`（jlink）为默认产物
- **同步权威文本与配置**：`CODEBUDDY.md` AOT 小节的依赖线、`docs/development/licensing.md` 许可表、ADR 0003 决策段、`tools/checks/check_native_image_config.py` 的 `VERSION_MARKERS`（移除 `svmHelperVersion` 条目，与根 `build.gradle` 删依赖原子同步，并相应调整内嵌自测）、`AUTHORITY_MARKERS` / `BUILD_MARKERS` / `METADATA_MARKERS` 与自测注入维度（扩展，仍为同一第 16 项门禁、8 维、16 项检查数）、`openspec/config.yaml` 的 context / rules，以及 `openspec/changes/graalvm-native-image/` 四件套内提到 `gdx-svmhelper` 与 D2 版本线的文本（该 change 仍为活动 in-progress，7/13；同步其制品属于**规格解锁**，须由人拍板后重走规格门，详见 design.md）
- **冻结约束不变**：不改 `java-hotswap-shape` 主规格 Purpose、ADR 0002 修订段、既有 15 项门禁脚本与 CI 检查步骤；Java 源码仍严格符合 JVM 热更规范与 H1/H2/H3/H4；20 Hz 锁步固定步长、渲染线程状态所有权、AGPL 版权头不变；`check_all.py` 自动发现机制不改，门禁检查数仍为 16
- **BREAKING（构建与运维层面）**：不再有第三方 Feature 自动注册 LibGDX 内部反射；反射覆盖变为仓库自有的版本化元数据，新增字段/类型或升级 LibGDX / LWJGL 时必须重跑 tracing agent 并同步配置，否则封闭世界 AOT + `fallback = false` + 版本化元数据门禁与启动冒烟会暴露缺失（`--no-fallback` 不承担该职责）

## Capabilities

### New Capabilities

- `native-image-libgdx-metadata`: 无第三方 Feature 的 Native Image 反射覆盖策略——tracing agent 多路径采集与 `config-merge-dir` 合并、`metadataRepository` 版本线、AWT / LibGDX / LWJGL 版本化可达性元数据、版本标记一致性门禁与封闭世界冒烟验收（保留冻结的 `--no-fallback` 参数）。

### Modified Capabilities

无。理由：`graalvm-native-image` 已有活动 delta `specs/native-image-distribution/spec.md`（ADDED 整个 capability）与 `specs/build-toolchain/spec.md`（ADDED 一条 requirement），且主规格 `openspec/specs/` 里尚无 `native-image-distribution`；再为这两个 capability 写活动 delta 会造成同 capability 的 delta 冲突（`subagent-workflow` 与 `repository-checks` 曾因此特意规避）。本变更的规格契约全部放进新的 `native-image-libgdx-metadata` capability，与既有活动 delta 是**互补而非改写**关系：既有 delta 仍声明第三类产物、可达性元数据与验收/回退口径，新 capability 声明「这些元数据由谁产生、如何被校验、为何不再依赖 helper Feature」。归档 `graalvm-native-image` 时按 leader 串行的 delta 同步流程处理。

> 不新增 `repository-checks`、`java-hotswap-shape` 或 `build-toolchain` 的 delta：第 16 项门禁仍是同一脚本，检查数与自动发现机制不变，行为契约写入新 capability。

## Impact

- 构建：根 `build.gradle`（删依赖、常量、exclude 注释）、`desktop/build.gradle`（`graalvmNative.agent` 与 `metadataRepository` 接线）、`META-INF/native-image/...` 配置；不改六个模块 `sourceCompatibility` 与 Java 25 可热更语法子集，不改任何 Java 源码
- 门禁：`check_native_image_config.py` 的 `VERSION_MARKERS` 由 5 条减为 4 条，该移除与根 `build.gradle` 删依赖是同一原子步骤；`_self_test` 保留削弱 `VERSION_MARKERS[0]` 的真红样本并新增「注入 `svmHelperVersion` 必须被点名」的样本，`_version_errors` 增加 helper 残留的英文诊断；另在对应内容已就位后原子扩展 `AUTHORITY_MARKERS`（helper-free 依赖线、tracing agent 元数据线）、`BUILD_MARKERS`（agent 覆盖/合并接线）、`METADATA_MARKERS`（AWT/Toolkit、LibGDX、LWJGL、代表性路径）与自测注入维度；仍是第 16 项，`GATE_DIMENSIONS` 8 维、`check_all.py` 自动发现与检查数 16 不变，不改既有 15 项门禁脚本与 CI 检查步骤
- 规范与文档：`CODEBUDDY.md` AOT 小节、`docs/development/licensing.md`、`docs/development/build-and-test.md`、ADR 0003、`openspec/config.yaml`、`openspec/changes/graalvm-native-image/` 四件套文本；`docs/` 中文文档受编码基线与链接检查约束
- CI：Windows / Linux / macOS 三条 native job 与 `conventions` 的 `Run native image config gate` 显式步骤保持；不新增 CI 检查步骤、不改 `verify-windows` 的自动覆盖
- 源码与产物：不改 `CSimulation`、技能、行为、战斗、投射物、寻路、JASS 触发器；`desktop:runtime`（jlink）与 `desktop:dist`（fat jar）原样保留为回退产物
- **模拟逻辑与锁步确定性**：不触及 20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与 `Gdx.app.postRunnable()` 回交；tracing agent 只在构建/采集阶段运行，不进入游戏运行时的状态推进路径
- **War3 资产版本**：不影响，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）；本机 1.27a 资产 + 临时 ini 仅用于 native 冒烟，外部 MPQ / CASC / Folder 资产仍在封闭世界之外
- **依赖与版权**：净移除一个第三方依赖，需在许可表与 ADR 0003 中登记「不再随 AOT 产物分发 `gdx-svmhelper`」；GraalVM CE（GPLv2 + CPE）/ Oracle GraalVM（GFTC）与 AGPL-3.0 的复核结论不变；不改动任何转写文件版权头
