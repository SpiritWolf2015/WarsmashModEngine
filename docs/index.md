---
title: Warsmash Mod Engine 文档
last_updated: 2026-12-27
---

# Warsmash Mod Engine 文档

本目录是项目的知识库，采用 [Diátaxis](https://diataxis.fr/) 四象限组织，并结合 Linux 内核的"按读者角色导航"入口设计。根目录 `README.md` 负责 30 秒快速上手，这里负责深度内容。

> 说明：本知识库按真实配置与源码整理，各分区内容已补齐。未完成的条目可用 `status: draft` 标记。

## 我要……

### 第一次运行

- [快速开始](getting-started/quickstart.md) — 编译并启动游戏
- [准备游戏资产与 ini](getting-started/setup-assets.md) — 本项目最大的门槛
- [选择 War3 版本](getting-started/choosing-a-version.md) — 1.22–1.32.10 的取舍
- [加载测试地图](getting-started/run-a-map.md) — 窗口模式自动加载 `.w3x`

### 完成某个具体任务

- [how-to 索引](how-to/README.md) — 配置数据源、运行模型查看器、联机、构建发布版、排障

### 查一个事实

- [reference 索引](reference/README.md) — CLI 参数、ini 字段、版本支持矩阵、模块职责

### 理解设计

- [explanation 索引](explanation/README.md) — 架构、虚拟文件系统、渲染、JASS、UI、网络
- [开局镜头链与单位朝向](explanation/opening-camera-and-unit-facing.md) — 六档真值 → 相机姿态、`CUnit.facing` → 呈现旋转，含移植文档 `[待核]` 项的源码核实结论
- [帧同步实现](explanation/lockstep-simulation.md) — 回合 barrier、订单调度、可靠 UDP
- [自研网络栈 vs Netty](explanation/network-vs-netty.md) — 区别、优缺点与选择原因
- [游戏业务逻辑架构](explanation/game-logic-architecture.md) — Java 内核、JASS VM、地图数据三层分工
- [单位技能的注册链路与覆盖现状](explanation/ability-registration.md) — 三条注册路径、未注册时的黄色 `NOTEXTERN` 警告来源与分批接线边界
- [资源加载管线](explanation/asset-pipeline.md) — MPQ/CASC 直接读取与内存解析，无导出中间文件
- [线程模型](explanation/thread-model.md) — 单线程状态、postRunnable 回投与网络线程 I/O
- [确定性与跨平台一致性](explanation/determinism-and-platforms.md) — 无定点数、浮点风险与平台支持矩阵
- [功能完成度](explanation/feature-completeness.md) — 核心已实现、录像/重连/存档未实现、战役框架可用
- [帧同步的活性与卡死风险](explanation/lockstep-liveness.md) — 悲观锁 barrier、无超时/踢人、永久卡死风险
- [碰撞检测](explanation/collision-detection.md) — 四叉树 AABB、PathingGrid 九宫格与投射物 tick 采样
- [寻路与多单位移动](explanation/pathfinding.md) — 逐单位 A*、时间分片、动态避让与无编队队形
- [快捷键系统](explanation/hotkeys.md) — 原生热键与 QWER 网格双模式、无自定义绑定 UI
- [快捷键分发链路源码分析](explanation/hotkey-source-analysis.md) — 按键到命令卡的调用链、热键数据来源与 B/A 失效案例
- [自定义 RPG 地图支持](explanation/custom-maps.md) — Dota/3C 类地图的格式支持、JASS 兼容性限制与版本约束
- [参考 RTS 项目的帧同步实现](explanation/reference-rts-sync.md) — ConcordRTS 悲观 barrier 与 vera20k 乐观 MaxAhead 对比
- [技能完成度与 openwar3 对照](porting/comparison/01-技能完成度与openwar3对照.md) — 414 个 code 的落地形态台账与剩余缺口
- [架构决策记录](explanation/decisions/README.md) — 为什么做这些技术选择

### 查参考项目与只读推导

- [只读参考项目清单与任务矩阵](references/UPSTREAM.md) — ConcordRTS / vera20k / openwar3 的固定定位、许可证与按任务类型的强制参考矩阵
- [参考项目知识库索引](porting/00-索引.md) — 按 token 分目录的推导层知识库、写作约定与状态标记
- [openwar3 技能语义注册表与分派](porting/openwar3/details/01-技能语义注册表与分派.md) — 逐 code handler、`SpellApi` 与五套画面表现机制

### 参与开发

- [development 索引](development/README.md) — 贡献流程、构建测试、代码风格、ANTLR 工作流
- [JDK 25 迁移与虚拟线程评估](development/jdk25-migration.md) — 构建链障碍、难度评级与分阶段路径
- [开源许可与 Fork 限制](development/licensing.md) — AGPL-3.0 与 MIT/GPL 的区别、分发与网络服务义务
- [版本里程碑规划](development/roadmap.md) — Phase 0 基础设施、乐观帧同步改造与功能补全路线图

## 其他语言

- [中文 (zh-CN)](translations/zh-CN/README.md)

## 文档规约

- [如何撰写文档](development/writing-docs.md) — front matter、四向页脚、命名与治理规则

## See also

- Tutorial → [快速开始](getting-started/quickstart.md)
- How-to → [排查资产缺失](how-to/troubleshoot-assets.md)
- Reference → [版本支持矩阵](reference/supported-versions.md)
- Explanation → [架构总览](explanation/architecture.md)
