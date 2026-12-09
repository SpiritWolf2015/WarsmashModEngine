---
title: 版本里程碑规划
last_updated: 2026-12-06
status: complete
---

# 版本里程碑规划

本文定义 Warsmash Mod Engine 的版本目标与里程碑。规划原则：**先基础设施，再同步内核，最后功能与内容**；每个阶段都有可验证的完成标准。

## 一、规划原则

1. **基础设施先行**：构建链、日志、网络栈、CI 是后续所有改造的地基，必须在帧同步改造前完成。
2. **确定性是乐观锁的前提**：定点数与 checksum 必须随乐观帧同步一起交付，不能拆开上线。
3. **照搬 vera20k 机制**：同步模型不做重新设计，直接采用 `frame_wait` 乐观判定 + MaxAhead + FRAMEINFO checksum + `SimFixed`，见 [参考 RTS 项目的帧同步实现](../explanation/reference-rts-sync.md)。
4. **按功能完成度排序**：结合 [功能完成度](../explanation/feature-completeness.md) 现状，阻断性问题优先。

## 二、阶段总览

```mermaid
flowchart TD
    subgraph P0["Phase 0 基础设施现代化"]
        A1["v0.0.1 构建链升级<br/>JDK25 + Gradle 9.x"]
        A2["v0.0.2 日志与 CI<br/>log4j2 + Python 校验"]
        A3["v0.0.3 网络栈替换<br/>Netty + Protobuf"]
        A4["v0.0.4 开发工作流<br/>subagent"]
        A5["v0.0.5 去 JRE 分发<br/>GraalVM Native Image"]
    end

    subgraph P1["Phase 1 乐观帧同步改造"]
        B1["v0.1 确定性内核<br/>SimFixed + state_hash"]
        B2["v0.2 乐观帧同步<br/>frame_wait + checksum"]
        B3["v0.3 韧性降级<br/>observer + remove_peer"]
    end

    subgraph P2["Phase 2 功能补全"]
        C1["v0.4 持久化<br/>录像 + 存档"]
        C2["v0.5 体验补全<br/>键位 UI + 入口"]
    end

    subgraph P3["Phase 3 内容生态"]
        D1["v1.0 内容生态<br/>RPG 地图 + 战役"]
    end

    A1 --> A2 --> A3 --> A4 --> A5
    A3 --> B1
    B1 --> B2 --> B3
    B2 --> C1
    B2 --> C2
    B3 --> D1
    C1 --> D1
    C2 --> D1
```

## 三、Phase 0：基础设施现代化

### v0.0.1 构建链升级（JDK 25 + Gradle 9.x）

| 项 | 内容 |
|---|---|
| 范围 | Gradle wrapper 7.3.3 → 9.3；JDK 17 → 25；6 个模块的 `sourceCompatibility`；`org.beryx.runtime` 插件处理；ANTLR 4.7 兼容性验证 |
| 完成标准 | `./gradlew build` 在 JDK 25 下通过；`desktop:runGame` 能启动并加载一张测试地图 |
| 风险 | `org.beryx.runtime` 1.12.5 极可能不兼容 Gradle 9 / JDK 25，需准备移除 `desktop:runtime` 或改用 jlink 官方方案；LibGDX/LWJGL native 与 XStream 强封装需实测 |
| 参考 | [JDK 25 迁移与虚拟线程评估](jdk25-migration.md) |

### v0.0.2 日志与 CI（log4j2 + Python 校验脚本）

| 项 | 内容 |
|---|---|
| 范围 | 引入 log4j2 替换散落的 `System.out/err`；编写 Python 校验脚本（ini 配置、协议定义、文档链接、版权头）；GitHub Action 在 PR 上自动运行 |
| 完成标准 | CI 在 PR 上自动触发并通过；关键日志统一经由 log4j2；校验脚本覆盖新增的 `.proto` 与文档链接 |
| 依赖 | v0.0.1（构建链稳定） |

### v0.0.3 网络栈替换（Netty + Protobuf）

| 项 | 内容 |
|---|---|
| 范围 | `shared` 模块自研 UDP/TCP → Netty；手写 `ByteBuffer` 编解码 → Protobuf（`.proto` 定义 + Netty codec）；大厅协议与对局协议同时迁移 |
| 完成标准 | 大厅登录 / 建房 / 进入对局全流程可用；Protobuf 前后兼容测试通过；网络协议文档更新 |
| 风险 | 替换后 [网络消息协议](../reference/network-protocol.md) 与 [帧同步的活性与卡死风险](../explanation/lockstep-liveness.md) 需重写；Netty 的 EventLoop 线程模型会改变现有 [线程模型](../explanation/thread-model.md) |
| 参考 | [自研网络栈与 Netty 的对比](../explanation/network-vs-netty.md) |

### v0.0.4 开发工作流（OpenSpec + subagent）

| 项 | 内容 |
|---|---|
| 范围 | OpenSpec 2.x 已初始化；建立 subagent 协作开发流程（多 agent 并行处理独立模块）；把校验脚本接入 subagent 的完成判定 |
| 完成标准 | 形成可复用的多 agent 开发流程；每个版本目标可作为一个 OpenSpec change 管理 |
| 依赖 | v0.0.2（校验脚本） |

### v0.0.5 去 JRE 分发（GraalVM Native Image AOT 产物）

| 项 | 内容 |
|---|---|
| 范围 | 新增 `nativeCompile` 第三类产物（不带 JRE 的可执行文件）；`desktop:runtime`（jlink）与 `desktop:dist`（fat jar）保留作回退；`--no-fallback` + 版本化 reachability metadata；`WarsmashConstants` 运行时初始化与 LWJGL 原生库随包分发；第 16 项配置一致性门禁与三平台 native CI |
| 完成标准 | 用本机 1.27a 资产 + 临时 ini 能启动、能出 OpenGL 3.3 画面、能出声、能加载 `.w3x`；直接实测 native 与 HotSpot 的帧时间与 20 Hz 步进稳定性，只报实测曲线与相对结论，不设数值阈值、不虚构通过结论 |
| 风险 | 无 JIT 的峰值吞吐下降可能吃掉 50 ms 帧预算；无交叉编译需三平台各自构建；反射 / JNI / 资源 / ServiceLoader 元数据需持续维护；静态链接 SubstrateVM 运行时的许可边界待复核 |
| 回退 | 验收不达标或许可复核未完成前，`desktop:runtime` 仍为默认产物，本 ADR 保持 `proposed` |
| 参考 | [构建与测试](build-and-test.md)、[ADR 0003](../explanation/decisions/0003-graalvm-native-image.md)、[开源许可与 Fork 限制](licensing.md) |

**用户拍板依据**：「去 JRE 分发」是硬需求，接受 native 产物上放弃 JVM 热更与 APM、承担三平台构建与元数据维护；同时明确本项目 Java 源码仍严格符合 JVM 热更规范、一个 `.java` 只允许声明一个语法主体，现有规范与 CI 检查不变。因此 AOT 不是热更规范退役，H1/H2/H3/H4 反而降低 AOT 静态分析的不确定性。

## 四、Phase 1：乐观帧同步改造

### v0.1 确定性内核

| 项 | 内容 |
|---|---|
| 范围 | 引入 `SimFixed`(Q16.16) 替换模拟层约 1130 个 `float`/`double` 字段；`sin_q16/cos_q16` 替代约 114 处 `Math` 超越函数；确定性随机收口到 `simulation.getSeededRandom()`；新增 `state_hash()` 覆盖模拟状态 |
| 完成标准 | 同一地图 + 同一指令序列，两个进程每 tick 的 `state_hash` 一致；现有玩法不退化 |
| 风险 | 定点数改造量极大，可能需拆子阶段：核心数值类型 → 技能/寻路 → UI/渲染 |
| 参考 | [确定性与跨平台一致性](../explanation/determinism-and-platforms.md) |

### v0.2 乐观帧同步

| 项 | 内容 |
|---|---|
| 范围 | 服务端 barrier → `frame_wait`（`frame < min_peer_frame + max_ahead`）；协议增加回合号/checksum（FRAMEINFO 等价物，借 v0.0.3 的 Protobuf）；客户端 `execute_frame = current + max_ahead` 乐观推进；256 帧环形 checksum 历史 + `ChecksumMismatch` |
| 完成标准 | 一个客户端人为暂停 N 帧（N < max_ahead）时其余客户端继续推进且无 desync；超过窗口才等待 |
| 参考 | [参考 RTS 项目的帧同步实现](../explanation/reference-rts-sync.md)、[帧同步实现](../explanation/lockstep-simulation.md) |

### v0.3 韧性降级

| 项 | 内容 |
|---|---|
| 范围 | 超过 `max_ahead` 的 peer 降级为 observer、用空输入填补；`remove_peer`；区分网络错误与 desync |
| 完成标准 | 一个客户端掉线后其余客户端继续对局并给出明确提示，不永久卡死 |
| 说明 | vera20k 的 `frame_wait` 超过窗口仍等待，**没有"永久跳过"现成实现**，observer 降级需自行设计（属边界情况处理，非同步模型重设计） |
| 参考 | [帧同步的活性与卡死风险](../explanation/lockstep-liveness.md) |

## 五、Phase 2：功能补全

### v0.4 持久化

- 录像：指令批 + checksum 记录，`.w3g` 格式
- 存档：`.w3s` 格式，序列化模拟状态
- 完成标准：录一局可回放；存档可恢复并继续

### v0.5 体验补全

- 自定义键位 UI（当前只有 ini 模式切换与硬编码 QWER 网格，见 [快捷键系统](../explanation/hotkeys.md)）
- 启用 `ENABLE_NOT_YET_IMPLEMENTED_BUTTONS` 相关入口
- 完成标准：被禁用的入口可用

## 六、Phase 3：内容生态（v1.0）

- 自定义 RPG 地图兼容（Dota/3C 旧版），见 [自定义 RPG 地图支持](../explanation/custom-maps.md)
- 内置战役内容
- 跨平台验证（x86-64 / ARM、Windows / Linux）
- 完成标准：一张经典 RPG 地图可完整游玩；战役可开局

## 七、关键决策与风险

| 决策点 | 说明 |
|---|---|
| **不采用虚拟线程** | Netty 是异步非阻塞 EventLoop，替换后"每连接阻塞线程"消失，[此前评估](jdk25-migration.md)中"唯一适合虚拟线程的 UDP 接收线程"不复存在，虚拟线程无适用场景，已从规划中移除 |
| **Netty 替换范围** | 大厅协议与对局协议同时替换，工作量大；可分两个子阶段 |
| **定点数改造量** | 约 1130 个字段 + 114 处 `Math`，v0.1 可能需拆子阶段 |
| **v0.1 与 v0.2 不可拆** | 无确定性基础就上乐观推进等于放大 desync 风险 |
| **AGPL 合规** | 引入 Netty(Apache-2.0)、Protobuf(BSD)、log4j2(Apache-2.0) 需确认许可证兼容，见 [开源许可与 Fork 限制](licensing.md) |
| **AOT 不替换既有产物** | `nativeCompile` 与 jlink / fat jar 并存；GraalVM CE（GPLv2 + CPE）或 Oracle GraalVM（GFTC）与 AGPL-3.0 静态链接分发的边界按 [ADR 0003](../explanation/decisions/0003-graalvm-native-image.md) 复核，未复核前不作为对外默认发布物 |

## 八、OpenSpec 落地

每个版本目标作为一个 OpenSpec change 管理：

```
openspec/changes/v0-0-1-buildchain/
openspec/changes/v0-0-3-netty-protobuf/
openspec/changes/graalvm-native-image/
openspec/changes/v0-1-determinism/
openspec/changes/v0-2-optimistic-lockstep/
...
```

完成一个归档一个，增量规范合并进 `openspec/specs/`。项目专属约束（可热更 Java 25 语法子集、锁步确定性、AGPL 版权头、中文 docs）已写入 `openspec/config.yaml`。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建与测试](build-and-test.md)
- Reference → [模块职责](../reference/modules.md)
- Development → [贡献指南](contributing.md)
