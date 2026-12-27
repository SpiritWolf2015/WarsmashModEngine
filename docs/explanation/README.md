---
title: 设计原理
last_updated: 2026-12-27
---

# 设计原理（Explanation）

面向"理解为什么"的读者。不教步骤，只讲设计、权衡与内部机制。

- [架构总览](architecture.md) — 启动流程、屏幕切换、各层如何粘合
- [虚拟文件系统](virtual-filesystem.md) — `DataSource` 叠加设计
- [渲染管线](rendering-pipeline.md) — viewer5 渲染引擎
- [开局镜头链与单位朝向](opening-camera-and-unit-facing.md) — 六档真值 → 四元数姿态 → 视图 / 投影矩阵、权威 `facing` → 呈现旋转，含移植文档 `[待核]` 项的源码核实结论
- [游戏逻辑层](simulation.md) — `CSimulation` / `CUnit` / `rendersim`
- [单位技能的注册链路与覆盖现状](ability-registration.md) — 三条注册路径、`code` 查表口径、未注册表现与近似移植边界
- [JASS 运行时](jass-runtime.md) — 解释器与触发器
- [FDF UI 系统](ui-fdf.md) — 帧定义与渲染
- [网络架构](networking.md) — 底层通道与大厅协议
- [帧同步实现](lockstep-simulation.md) — 回合 barrier、订单调度、可靠 UDP
- [自研网络栈 vs Netty](network-vs-netty.md) — 与通用网络框架的区别、优缺点、选择原因
- [游戏业务逻辑架构](game-logic-architecture.md) — Java 内核、JASS VM、地图数据三层分工
- [资源加载管线](asset-pipeline.md) — MPQ/CASC 直接读取与内存解析
- [线程模型](thread-model.md) — 单线程状态、postRunnable 回投与网络线程 I/O
- [确定性与跨平台一致性](determinism-and-platforms.md) — 无定点数、浮点风险与平台支持矩阵
- [功能完成度](feature-completeness.md) — 核心已实现、录像/重连/存档未实现、战役框架可用
- [帧同步的活性与卡死风险](lockstep-liveness.md) — 悲观锁 barrier、无超时/踢人、永久卡死风险
- [碰撞检测](collision-detection.md) — 四叉树 AABB、PathingGrid 九宫格与投射物 tick 采样
- [寻路与多单位移动](pathfinding.md) — 逐单位 A*、时间分片、动态避让与无编队队形
- [快捷键系统](hotkeys.md) — 原生热键与 QWER 网格双模式、无自定义绑定 UI
- [快捷键分发链路源码分析](hotkey-source-analysis.md) — 按键到命令卡的调用链、热键数据来源与 B/A 失效案例
- [自定义 RPG 地图支持](custom-maps.md) — Dota/3C 类地图的格式支持、JASS 兼容性限制与版本约束
- [参考 RTS 项目的帧同步实现](reference-rts-sync.md) — ConcordRTS 悲观 barrier 与 vera20k 乐观 MaxAhead 对比
- [参考项目 openwar3 源码的只读分析](openwar3-source-analysis.md) — 能力数据链、逐 code handler 分派与五套画面表现机制
- [本项目与 openwar3 的技能完成度对比](ability-completeness-vs-openwar3.md) — 414 个 code 的落地形态台账与剩余缺口口径
- [架构决策记录](decisions/README.md) — ADR

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [how-to 索引](../how-to/README.md)
- Reference → [reference 索引](../reference/README.md)
- Development → [development 索引](../development/README.md)
