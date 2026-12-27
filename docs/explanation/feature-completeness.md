---
title: 功能完成度
last_updated: 2026-12-27
status: complete
---

# 功能完成度

本文梳理 War3 对战相关功能的实现程度。结论：**核心对战模拟已实现相当程度，但录像、断线重连、追帧、存档等周边功能未实现，只有战役 UI 框架可用。**

## 一、总表

| 功能 | 实现程度 | 关键证据 |
|---|---|---|
| 保存 / 播放录像 | **未实现** | 无 `.w3g` 解析器；`ViewReplayButton` 受 `ENABLE_NOT_YET_IMPLEMENTED_BUTTONS = false` 禁用 |
| 对战断线重连 | **未实现** | 全项目无 `reconnect` / `resync` / `rejoin` 代码；断线仅有 `disconnected()` 回调关闭连接 |
| 加速重连到最新进度 | **未实现** | `framesSkipped` 只是上报跳帧数，服务端注释 `// dont care for now`，客户端直接 `updateTime = 0` 丢弃累积时间，**没有快进追帧** |
| 保存 / 加载对战游戏 | **未实现** | `MeleeUI.java:609,612` 把 SaveGame/LoadGame 按钮 `setEnabled(false)`；`LoadSavedButton` 受未实现开关禁用；无 `.w3s` 解析器 |
| TFT / ROC 单人战役 | **框架可用，内容需自备** | 见第四节 |

## 二、录像

`MenuUI.java:1783`：`viewReplayButton.setEnabled(b && ENABLE_NOT_YET_IMPLEMENTED_BUTTONS)`，而该开关在 `MenuUI.java:118` 固定为 `false`。源码中没有任何 `.w3g`（War3 录像格式）解析器。

网络层的 `requestReplay()` / `sentFrames` 是 UDP 丢包重传，与游戏录像无关，见 [帧同步实现](lockstep-simulation.md#传输层可靠有序-udp)；旧实现的 `cantReplay()` 回调已随 v0.0.3 重构移除。

## 三、断线重连与追帧

`GamingNetworkConnectionImpl` 的 `disconnected()` 回调只是把 `tcpChannel` 置空并 `stop()`。锁步体系里没有"重连后同步到当前回合"的机制——客户端一旦掉线，回合 barrier 会永久卡住（服务器等待所有已知客户端的 `finishedTurn`）。

`framesSkipped` 的实现路径：

- 客户端 `War3MapViewer.java:1176-1178` 在落后超过 3 个步长时上报并 `updateTime = 0`
- 服务端 `WarsmashServer.java:211-223` 注释 `// 暂时不关心`，只用这个信号维持心跳
- 因此"加速重连到最新进度"完全没有实现

## 四、战役：唯一有实质进展的一项

战役 UI 链路是真实实现的：

- `CampaignMenuUI` / `CampaignMenuData` / `CampaignMission` / `CampaignButtonUI` 四个类
- `campaignButton.setEnabled(b)`（`MenuUI.java:1781`）**不受**未实现开关限制
- 点击后进入 `GOING_TO_CAMPAIGN` 状态，展示战役与任务列表
- 点击任务执行 `loadAndCacheMapConfigs(mission.getMapFilename())` 加载地图并进入游戏

两个重要限制：

1. **战役列表来自 ini 配置**：`MenuUI.java:1289` 从 `CampaignIndex` 元素的 `CampaignList` 字段读取，不是内置数据
2. **项目不捆绑战役地图**：`core/assets` 与 `resources` 下没有任何 `.w3m`/`.w3x` 战役地图，必须由用户从正版 War3 资产提供并在 ini 中配置，见 [资源加载管线](asset-pipeline.md)

因此项目实现的是"**可加载自定义战役的框架**"，而不是"开箱即用的 TFT/ROC 内置战役"。

## 五、整体判断

**已实现（核心）**：单位 / 技能 / 行为 / 寻路 / 投射物 / 迷雾 / 昼夜的 Java 模拟内核、JASS VM 与触发器、20Hz 确定性锁步、虚拟文件系统、MPQ/CASC/SLK/WTS 加载、FDF UI、大厅协议。分别见 [游戏逻辑架构](game-logic-architecture.md)、[帧同步实现](lockstep-simulation.md)、[资源加载管线](asset-pipeline.md)、[网络架构](networking.md)。

技能注册在 D5 七族后已覆盖以 1.27a 资产清单为输入的 414 个不同 code（`audit-abilities` 的 `todo=0`），但注册覆盖不等于行为实现：其中 112 个是 Java 硬编码行为、205 个是字段近似接线、97 个是限时状态骨架。逐批补齐的口径与近似边界见 [单位技能的注册链路与覆盖现状](ability-registration.md)，与参考项目的逐项对比见 [技能完成度与 openwar3 对照](../porting/comparison/01-技能完成度与openwar3对照.md)。

**未实现（周边）**：录像、断线重连与追帧、存档、内置战役内容，以及其他被 `ENABLE_NOT_YET_IMPLEMENTED_BUTTONS` 关掉的入口（局域网按钮、选项、制作人员名单等）。战网账号面板（改邮箱 / 改密码 / 找回密码 / 邮箱绑定）同样如此：FDF 帧定义未提供对应面板，`BattleNetUI` 构造期跳过这些缺失面板、不实现其业务，菜单构建不再因空面板中断。

这个分布符合"模拟器核心优先"的定位——能把一张地图跑起来并联网对战，但缺少 War3 客户端的完整外围功能。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [加载测试地图](../getting-started/run-a-map.md)
- Reference → [版本支持矩阵](../reference/supported-versions.md)
- Explanation → [游戏业务逻辑架构](game-logic-architecture.md)
