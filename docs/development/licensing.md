---
title: 开源许可与 Fork 限制
last_updated: 2026-12-14
status: complete
---

# 开源许可与 Fork 限制

> 说明：以下为条款与源码事实梳理，**非法律建议**（README 的「Legal Stuff」章节也做了同样声明）。如有商用或公开发布计划，请逐文件核查版权头并咨询法律专业人士。

项目使用 **AGPL-3.0**（GNU Affero General Public License v3），这是比 GPL-3.0 更严格的强 copyleft 协议，与 MIT 的宽松模式完全不同。

## 一、项目许可与变更原因

根目录 `LICENSE`（35KB）是完整的 AGPL-3.0 文本。项目早期是 MIT，改为 AGPL 的原因记录在 README「Legal Stuff」与 [ADR 0001](../explanation/decisions/0001-agpl-license.md)：

- 项目包含 **GPL 许可的依赖**，GPL 要求整个项目采用 GPL 兼容许可
- `desktop/src/io/nayuki/flac/README.md:5` 明确警告：该 FLAC 库"may be subject to copyright/copyleft of the GPL"
- 作者不希望第三方拿 Warsmash 代码并入闭源产品而不开源

## 二、与常见协议的对比

| 协议 | 类型 | 核心要求 |
|---|---|---|
| MIT | 宽松（permissive） | 保留版权声明即可，可闭源商用 |
| GPL-2.0 | 强 copyleft | 分发衍生作品须开源，但不覆盖"仅通过网络提供服务" |
| GPL-3.0 | 强 copyleft | GPL-2 + 专利授权、反 tivoization |
| **AGPL-3.0** | **最强 copyleft** | GPL-3 全部条款 **+ 第 13 条：网络交互也须提供源码** |

### 引入的依赖许可

| 依赖 | 许可 | 说明 |
|---|---|---|
| log4j2（`log4j-api` / `log4j-core`） | Apache-2.0 | v0.0.2 起用于统一日志输出 |
| Netty（`netty-all`） | Apache-2.0 | v0.0.3 起用于大厅 TCP / 对局 UDP 的 EventLoop 与 codec pipeline |
| Protobuf（`protobuf-java` 与 `protoc` 生成源码） | BSD-3-Clause | v0.0.3 起用于大厅与对局消息定义及生成源码 |
| GraalVM CE（native-image 与 SubstrateVM 运行时） | GPLv2 + Classpath Exception | v0.0.5 起用于 `nativeCompile`；静态链接运行时的分发边界须复核，见下文 |
| Oracle GraalVM | GFTC | 与 GraalVM CE 二选一，对外发布前须明确记录选用哪条分发路径 |
| `io.github.berstanio:gdx-svmhelper` | 已移除，不再登记 | 不再随 AOT 产物分发；其 AnnotationFeature 依赖 GraalVM 22.3.1 内部 API，LibGDX 内部反射改由 tracing agent 与版本化配置覆盖 |
| reachability metadata repository（`graalvm-reachability-metadata` 1.0.24） | 按上游声明登记 | 构建期元数据版本源，不随运行时产物分发；对照 release metadata 核实为最新稳定线（排除 RC / 预览） |
| GraalVM Native Image tracing agent（`graalvmNative.agent`） | 随 GraalVM CE / Native Build Tools 提供的构建期工具 | 不进入分发产物 |
| LWJGL 3.3.3+ 及其 `.*\.(so|dll|dylib)` 原生库 | 按项目自身声明登记 | 显式覆盖 LibGDX 1.12.1 默认版本，按目标平台随可执行文件分发 |
| Java DDS ImageIO Plugin（`jars/dds-1.0.0.jar`，原坐标 `net.nikr:dds:1.0.0`） | GPL-2.0（按上游 POM 声明） | 1.32+ 纹理解析用，经 `META-INF/services` 注册；原发布仓库 `maven.nikr.net` 已不可达故随仓库自带，与 AGPL-3.0 组合的分发边界随 [ADR 0003](../explanation/decisions/0003-graalvm-native-image.md) 一并复核 |
| JaCoCo（`org.jacoco:org.jacoco.agent` 0.8.16，Gradle 内置 jacoco 插件） | EPL-2.0（按上游声明登记） | 构建期覆盖率采集与报告工具，随 [ADR 0003](../explanation/decisions/0003-graalvm-native-image.md) 的构建期元数据源口径登记，不进入分发产物 |

**AOT 产物的许可复核**（[ADR 0003](../explanation/decisions/0003-graalvm-native-image.md)，`status: proposed`）：GraalVM CE 的 GPLv2 + Classpath Exception 与 Oracle GraalVM 的 GFTC 是两条不同的分发路径；与 AGPL-3.0 项目静态链接 SubstrateVM 运行时的分发边界须在对外发布前逐项复核并咨询法律专业人士。新增依赖与 GraalVM 发行版的许可、版权声明与第三方 NOTICE 随发布产物登记，**不得移除任何既有版权头**。复核完成前 native 产物不作为对外默认发布物，`desktop:runtime` 仍是默认产物。本文仍是条款与源码事实梳理，**非法律建议**。

Apache-2.0 与 BSD-3-Clause 均为 GPL-3.0 兼容的宽松许可，引入它们不改变项目自身的 AGPL-3.0 许可，也不替换任何原有版权头；分发时仍需保留各自的许可与版权声明，并遵守上文「分发修改版」的第 3 条逐文件核查要求。`protoc` 生成的 Java 源码带生成器头，按仓库约定排除在 Java 源码门禁之外，但其许可声明同样随发布产物分发。本文仍是条款与源码事实梳理，**非法律建议**。

**第 13 条（`LICENSE:540-551`）是 AGPL 与 GPL 的关键区别**：

> 若你修改程序，且你的版本支持用户通过网络远程交互，你必须显著地向这些用户提供修改版的"对应源码"（Corresponding Source），通过网络服务器免费提供。

这对本项目尤其相关——项目包含 uberserver 大厅服务器与 `WarsmashServer` 对局服务器，见 [网络架构](../explanation/networking.md)。fork 后若运营公开服务器并改了代码，就触发这条义务。

## 三、Fork 后修改的具体限制

### 不触发义务的情形

- 纯内部使用、学习、研究，不分发也不对外开放服务 → 无开源义务

### 分发修改版（二进制或源码）时必须

1. 整个衍生作品保持 **AGPL-3.0** 许可，不能改为 MIT/Apache/闭源
2. 提供**完整对应源码**（含你的修改与构建脚本），不能只给二进制
3. **保留所有原版权声明与许可声明**——项目有约 52 个文件带第三方版权头
4. **显著标明你做了修改**（AGPL 第 5 条要求标注变更与日期）
5. 若通过网络提供服务 → 第 13 条要求向远程用户提供源码
6. 不能把 AGPL 代码与专有代码混合后闭源分发
7. 不能移除原文件中的版权头

### 第三方版权尤其要注意

- Google（Guava）、JSON.org、Slick 2D、Project Nayuki（FLAC）等都有独立版权声明
- 大量代码转写自 mdx-m3-viewer、HiveWE、wc3data、blp-iio-plugin，以及 OgerLord 的 TGA 解析器、PitzerMike 的 Object Editor 解析器
- `desktop/src/io/nayuki/flac/README.md:5` 明确警告：修改该 FLAC 代码并发布，可能要求发布修改版源码

详见 [架构决策记录](../explanation/decisions/README.md) 与 [代码风格](code-style.md)。

## 四、常见意图对应

| 你想做的事 | 可行性 |
|---|---|
| Fork 后自己玩、内部测试 | 可以，无义务 |
| 发布修改后的 Warsmash 给他人 | 可以，但必须 AGPL + 提供源码 + 保留版权头 |
| 把 Warsmash 代码集成进自己的闭源游戏 | 不行，AGPL 强 copyleft |
| 运营公开的修改版服务器 | 可以，但必须向远程用户提供修改版源码 |
| 只取某几个工具类到 MIT 项目 | 高风险，AGPL 具有传染性，需逐文件核查许可 |

## 五、文档许可的区分

`docs/LICENSE` 声明的是 `docs/` 目录文档的 **CC BY 4.0** 授权，**只适用于文档**，不影响项目代码的 AGPL-3.0。权威代码许可始终是根目录的 `LICENSE`。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建发布版镜像](../how-to/build-release.md)
- Reference → [模块职责](../reference/modules.md)
- Development → [贡献指南](contributing.md)
