# Design

## Context

项目当前使用 Gradle 7.3.3 + JDK 17，6 个模块的 `sourceCompatibility` 均为 1.17。根 `build.gradle` 在 `allprojects` 块设置 `version = '1.0'`，`desktop` 与 `server` 模块使用 `org.beryx.runtime` 1.12.5 插件提供 `runtime` / `dist` 任务。ANTLR 4.7 生成代码位于各 parser 模块的 `build/generated-src`。详见 [JDK 25 迁移评估](../../../docs/development/jdk25-migration.md) 与 [构建与测试](../../../docs/development/build-and-test.md)。

本变更只涉及构建链与依赖兼容性，不触及模拟逻辑、锁步确定性或运行时行为。动机见 proposal.md 的 Why。

## Goals / Non-Goals

**Goals:**

- 在 JDK 25 + Gradle 9.x 下完成全项目编译与游戏启动
- 让所有现有开发任务（`runGame`、`runViewer`、`debug`、`server:run`）保持可用
- 验证 ANTLR 生成代码与关键第三方依赖在 JDK 25 下正常工作
- 更新文档，使构建要求与实际配置一致

**Non-Goals:**

- 不引入虚拟线程（Netty 迁移后无适用场景，已从路线图移除）
- 不改变源码的 Java 8 语法约束
- 不改Lockstep、模拟、JASS 或资产格式
- 不实现日志、CI 或网络栈改造（属于 v0.0.2 / v0.0.3）

## Decisions

### 1. Gradle 9.3.x 作为 wrapper 版本

Gradle 官方兼容性矩阵显示 JVM 25 需要 Gradle 9.x（JetBrains 2026.2 教程使用 9.3.0 + JDK 25）。选择 9.3.x 而非 9.0，以获得对 Java 25 更完整的支持。替代方案：Gradle 8.14（仅支持到 JVM 24，不满足要求）。

### 2. sourceCompatibility 从 1.17 提升到 25，但保留 Java 8 语法

两阶段处理：先把编译工具链切到 JDK 25（`sourceCompatibility = 25` 或 `java.toolchain`），源码本身不改——项目只用 Java 8 语法，向后兼容编译无压力。这样避免了一次性大规模代码改动。

### 3. `org.beryx.runtime` 插件分级处理

该插件基于 jlink，对 JDK 版本敏感。策略：

1. 先尝试升级到兼容 Gradle 9 / JDK 25 的新版本
2. 若仍不兼容，暂时移除 `desktop:runtime` 与 `server:dist` 中的 jlink 相关配置，保留 `desktop:dist`（单 jar），并在文档中标注发布镜像任务暂不可用
3. 后续 v0.0.x 阶段再改用 jlink 官方方案

这是唯一可能影响开发流程的取舍点，已在 proposal 中标记为 **BREAKING**。

### 4. ANTLR 4.7 保留，只验证不升级

ANTLR 4.7 运行时库在 JDK 25 下预期可用（纯 Java）。先验证生成代码编译通过；若失败再考虑升级到 4.13，但那会改变生成代码风格，属于更大变更，不在本范围内。

### 5. 强封装用 `--add-opens` 按需处理

XStream 1.4.19 在 JDK 17+ 可能需要 `--add-opens java.base/java.lang=ALL-UNNAMED`。当前 `applicationDefaultJvmArgs = []` 为空。先实测；仅在出现 `InaccessibleObjectException` 时添加最小必要参数，不预防性堆砌。

## Risks / Trade-offs

| 风险 | 缓解 |
|---|---|
| `org.beryx.runtime` 不兼容 Gradle 9 / JDK 25 | 按决策 3 分级处理；最坏情况移除 runtime 任务，保留 dist |
| LibGDX 1.12.1 / LWJGL 3.x native 在 JDK 25 下加载失败 | 实测 `desktop:runGame`；必要时调整 native 依赖或增加 JVM 参数 |
| XStream 强封装异常 | 按决策 5 按需 `--add-opens` |
| Gradle 7 → 9 两个大版本的破坏性变更（废弃 API、Groovy 4、配置缓存） | 先跑 `./gradlew build` 收集错误，逐个修复；不一次性重写脚本 |
| 团队成员尚未安装 JDK 25 | 文档明确要求；wrapper 仍可用但需匹配 JDK |

## Migration Plan

1. 备份当前 `gradle/wrapper/gradle-wrapper.properties` 与各 `build.gradle`
2. 升级 wrapper 到 9.3.x，用 JDK 25 运行 `./gradlew build`，记录所有错误
3. 按错误类型逐个修复：废弃 API → 插件兼容 → 依赖兼容
4. 验证 `desktop:runGame -Pargs="-loadfile <map> -window"` 能加载测试地图
5. 验证 `server:run` 能启动
6. 更新 `docs/development/build-and-test.md` 与 `docs/development/jdk25-migration.md`
7. 回滚策略：保留步骤 1 的备份；若关键任务无法恢复，回退 wrapper 与 JDK 要求

## Open Questions

无。所有影响 specs 与任务拆分的问题已在决策中解决；`org.beryx.runtime` 的具体兼容性结果需在执行阶段实测后按决策 3 处理，不改变本变更的范围。
