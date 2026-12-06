---
title: JDK 25 迁移与虚拟线程评估
last_updated: 2026-12-05
status: implemented
---

# JDK 25 迁移与虚拟线程评估

> **状态：已实施（构建链部分）**。阶段 1–2 已于 2026-12-05 完成并通过 `./gradlew build` 验证；阶段 3（虚拟线程替换）不在本次范围内，未实施。当前工具链配置以 [构建与测试](build-and-test.md) 为准。
>
> 下文「一～六」是升级前的评估记录，其中的版本号与风险判断描述当时的基线，不代表当前配置。

## 实施结果

| 评估项 | 实测结果 |
|---|---|
| Gradle wrapper | 7.3.3 → **9.3.0**；`./gradlew --version` 输出 Gradle 9.3.0、Launcher JVM 25.0.4、Groovy 4.0.29 |
| 编译版本 | 6 个模块改为 `java { sourceCompatibility = JavaVersion.VERSION_25 }`；Gradle 9 移除 `JavaPluginConvention`，顶层 `sourceCompatibility = 1.17` 已不可用。迁移当时源码仍是旧语法口径，现已放宽为可热更 Java 25 语法子集（见 `CODEBUDDY.md`） |
| **`org.beryx.runtime`** | **升级到 2.0.1 即兼容 Gradle 9 / JDK 25，无需移除 `desktop:runtime` 或 `server:dist`**。1.12.5 在 `desktop:jre` 抛 `org/codehaus/groovy/vmplugin/v5/PluginDefaultGroovyMethods`（Groovy 4 已移除该类）；2.0.1 下 `desktop:runtime` 成功产出 `desktop/build/image` |
| Groovy 4 / 废弃 API | `XmlParser`、`XmlNodePrinter` 改为显式 `import groovy.xml.*`；`maven { url ... }` 与 `duplicatesStrategy(...)` 改为赋值语法；`desktop:dist` 改用独立归档名 `warsmash-dist.jar` 以满足 Gradle 9 任务输出校验 |
| ANTLR 4.7 | **保留不升级**。JDK 25 下 `generateGrammarSource` 正常生成 FDF/JASS 解析代码；Gradle 9 需显式 `compileJava.dependsOn generateGrammarSource` |
| XStream 1.4.19 | `InRAMUserManager` 的 `toXML` / `fromXML` 往返在 JDK 25 下正常，**不抛 `InaccessibleObjectException`，无需 `--add-opens`**，`applicationDefaultJvmArgs` 保持为空 |
| LibGDX 1.12.1 / LWJGL native | `desktop:runGame` 在 JDK 25 下成功创建 OpenGL 3.3 core profile 上下文；地图加载仍需正版 War3 资产与测试地图 |
| 当时的旧语法约束 | 2117 个源文件扫描无 `var` / record / 文本块 / switch 表达式；该口径已被可热更 Java 25 语法子集取代 |

设计决策 3 的「分级处理」最终走第 1 级（升级插件），决策 5 的 `--add-opens` 未触发；`desktop:runtime` 与 `desktop:dist` 均保持可用。

（以下为升级前的评估原文，结论是**技术上可行，但投入产出比低**——主要难度在构建链，不在业务代码。）

## 结论摘要

- 升级到 JDK 25 **可行**，但主要障碍是 Gradle 7.3.3 → 9.x 的大版本跳跃与插件兼容性。
- 虚拟线程替换本身**只需改一两行**，但项目几乎没有高并发 I/O 场景，收益微小。
- 渲染主循环**绝对不能改**（OpenGL 上下文绑定、macOS `-XstartOnFirstThread`）。
- 若目标仅是"用虚拟线程"，JDK 21 LTS 已足够，但同样需要升级 Gradle。

## 一、当前线程盘点

| 线程 | 位置 | 运行模式 | 虚拟线程适配性 |
|---|---|---|---|
| UDP 对局接收（客户端） | `WarsmashClient.java:48` | 阻塞 `DatagramChannel.receive()` | **理想** |
| UDP 对局接收（服务端） | `WarsmashServer.java:47` | `Selector` 非阻塞多路复用 | 不适合，已有复用 |
| TCP 大厅轮询 | `GamingNetworkConnectionImpl.java:55` | `select(100)` 轮询 | 不适合，本就非阻塞 |
| 渲染主循环 | `LwjglApplication.java:133` | OpenGL 上下文绑定 | **绝对禁止** |
| 测试 main | `UdpClientTestMain` 等 | 阻塞 | 可改但无意义 |

`UdpClient.java:20,40` 用 `configureBlocking(true)` + `receive()`，是虚拟线程的标准适用场景：

```java
// 当前
new Thread(this.udpClient).start();
// 改为
Thread.ofVirtual().start(this.udpClient);
```

渲染主循环不能动：`fdfparser/build.gradle:18` 有 `-XstartOnFirstThread`（macOS 要求主线程），虚拟线程无法保证载体线程亲和性。

## 二、JDK 25 升级障碍

### 1. Gradle 7.3.3 是硬性阻断

Gradle 官方兼容性矩阵：Gradle 7.3.3 只支持 Java 17；执行 Gradle 的 JVM 目前最高支持到 24，JVM 25 需要 Gradle 9.x（JetBrains 2026.2 教程已用 Gradle 9.3.0 + JDK 25）。

必须修改 `gradle/wrapper/gradle-wrapper.properties`：

```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-9.3.0-bin.zip
```

Gradle 7 → 9 是两个大版本跳跃，涉及废弃 API 移除、Groovy 4、配置缓存默认化等破坏性变更。

### 2. 两个高风险插件

- **`org.beryx.runtime` 1.12.5**（`desktop/build.gradle:2`、`server/build.gradle:2`）— 基于 jlink 的运行时镜像插件，对 JDK 版本敏感，Gradle 9 / Java 25 下大概率不兼容。这是最麻烦的一处，可能需要移除 `desktop:runtime` 任务或改用 jlink 官方方案。
- **ANTLR 4.7**（`build.gradle:23,94,105`）— `antlr` 是 Gradle 核心插件，问题不大；但 `org.antlr:antlr4:4.7` 运行时库偏老，需在 Java 25 下验证。

### 3. 源码本身几乎不用改

6 个模块都是 `sourceCompatibility = 1.17`，改成 25 或改用 toolchain 即可。迁移当时源码仅用旧语法，在 Java 25 下**向后兼容编译无压力**；现行口径为可热更 Java 25 语法子集，见 `CODEBUDDY.md`。

### 4. 依赖兼容性（需验证，非确定阻断）

| 依赖 | 风险 |
|---|---|
| LibGDX 1.12.1 / LWJGL 3.x native | 中 — native 库需实测 |
| XStream 1.4.19（`InRAMUserManager`） | 中 — Java 强封装可能需 `--add-opens`，而 `applicationDefaultJvmArgs = []` 是空的 |
| Guava 23.5 / commons-compress 1.20 | 低 |
| ANTLR 4.7 | 低 |

## 三、虚拟线程的实际收益

**很小**：

- 项目长期只有 3–4 个线程，不是高并发服务，虚拟线程的核心价值（成千上万 I/O 等待任务）用不上
- 唯一可替换的阻塞接收线程只有一个，改成虚拟线程也就是省一个 OS 线程
- 引入新负担：JFR `jdk.VirtualThreadPinned` 监控、ThreadLocal 审计

JDK 25 的优势确实存在——JEP 491 让 `synchronized` 不再 pinning，项目中 CASC `Storage`、`TCPClientKeyAttachment`、`InRAMUserManager` 的 synchronized 块不再是障碍。但剩余 pinning 场景中的 **native 帧**正好命中本项目（LWJGL 是 native），需 JFR 实测验证。

## 四、难度评级

| 维度 | 评级 |
|---|---|
| 源码改动 | 低 |
| Gradle 大版本升级 | **高** |
| 插件替换（`org.beryx.runtime`） | **高** |
| 依赖 / native 验证 | 中 |
| 虚拟线程替换本身 | 极低（1 行） |

## 五、建议实施路径

分三阶段，每阶段可独立验证：

### 阶段 1：只升构建链（不涉及虚拟线程）

1. wrapper → Gradle 9.3.0
2. 用 JDK 21 跑 `./gradlew build`，修复废弃 API 与插件报错
3. 处理 `org.beryx.runtime`：优先尝试新版本；不行就暂时移除 `desktop:runtime` / `server:dist` 相关任务，保留 `desktop:dist`

### 阶段 2：切 JDK 25

1. `sourceCompatibility = 25`（或 `java.toolchain.languageVersion = 25`）
2. 验证 LibGDX/LWJGL native 加载、XStream 强封装（必要时加 `--add-opens java.base/java.lang=ALL-UNNAMED`）
3. 全量跑一次游戏与地图加载

### 阶段 3：替换虚拟线程

1. 只改 `WarsmashClient.java:48` 一处
2. 可选改 `WarsmashServer.java:47`，但建议保留——服务端已是 Selector 单线程复用
3. 启用 JFR：`jdk.VirtualThreadPinned` 阈值 20ms，重点看 LWJGL native 调用路径
4. 压测确认无 pinning 后再扩大范围

**不要做的事**：不要池化虚拟线程；不要动渲染主循环；不要把 `UdpServer` 的 Selector 循环改成虚拟线程。

## 六、选择建议

如果动机是"现代化技术栈"，阶段 1–2 值得做；如果动机只是"用虚拟线程替代原始线程"，性价比不高——改一行代码省一个 OS 线程，却要承担整条构建链的升级风险。

若使用 JDK 21 LTS：依然需要 Gradle 8.5+，且 `synchronized` pinning 仍在；但其 `synchronized` 块内没有长阻塞 I/O（CASC 是文件 I/O，可能有风险；`TCPClientKeyAttachment` 是内存 buffer），影响有限。既然两者都要升级 Gradle，直接 JDK 25 + Gradle 9.3 反而更省事——JEP 491 消除了主要 pinning 风险。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建与测试](build-and-test.md)
- Reference → [模块职责](../reference/modules.md)
- Development → [代码风格](code-style.md)
