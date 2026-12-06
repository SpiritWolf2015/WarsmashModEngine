---
title: 架构总览
last_updated: 2026-12-04
status: complete
---

# 架构总览

本文回答"系统由哪些层组成、它们如何连接"。具体子系统设计见各专题文档。

## 启动链路

```
DesktopLauncher.main()
  └─ 解析 CLI 参数（-window / -nolog / -loadfile / -ini）
  └─ 设置日志重定向（Logs/，可用 -nolog 关闭）
  └─ loadExtensions() 绑定 OpenGL/OpenAL 扩展
  └─ loadWarsmashIni() 读取 DataTable
  └─ WarsmashConstants.loadConstants() 载入 [Emulator]
  └─ new WarsmashGdxMultiScreenGame()
  └─ new LwjglApplication(game, config)
  └─ 按 -loadfile 扩展名分流屏幕
```

渲染目标为 OpenGL 3.3，默认全屏、分辨率等于桌面显示模式。

## 屏幕切换

`WarsmashGdxMultiScreenGame` 是 LibGDX `Game` 的子类，管理屏幕栈：

- 无 `-loadfile` → `WarsmashGdxMenuScreen`
- `.w3x` / `.w3m` → `WarsmashGdxMenuScreen`，随后调用 `startMap()`
- `.toc` → `WarsmashGdxFDFTestRenderScreen`（FDF UI 测试）

`WarsmashGdxMapScreen` 是游戏主屏幕，负责把以下四部分粘合到 LibGDX 渲染循环：

| 部分 | 职责 |
|---|---|
| `War3MapViewer` | 地图场景（地形、模型、特效、寻路） |
| `GameUI` | FDF 帧层次与 UI |
| `Jass2` | JASS 运行时与触发器 |
| LibGDX 渲染循环 | 帧调度与输入 |

## 分层视图

```
┌─────────────────────────────────────┐
│  desktop    平台入口 / 编辑器        │
├─────────────────────────────────────┤
│  屏幕层      Menu / Map / FDFTest    │
├──────────────┬──────────────────────┤
│  UI (FDF)    │  渲染引擎 (viewer5)   │
│  GameUI      │  War3MapViewer        │
├──────────────┼──────────────────────┤
│  JASS 运行时 │  游戏逻辑 (simulation) │
│  Jass2       │  CSimulation / CUnit   │
├──────────────┴──────────────────────┤
│  数据加载    SLK / INI / 变更集 / WTS │
├─────────────────────────────────────┤
│  虚拟文件系统  DataSource 叠加        │
│  MPQ / CASC / Folder                 │
└─────────────────────────────────────┘
```

网络栈（`shared` / `server`）横切在旁，负责大厅与对局同步。

## 关键设计决策

- **数据与代码分离**：仓库不含游戏资产，全部通过 ini 的虚拟文件系统注入
- **多层转写**：渲染引擎转写自 mdx-m3-viewer，地形转写自 HiveWE，需保留各文件版权声明
- **JDK 25 编译，源码限于可热更 Java 25 语法子集**：见 [ADR 0002](decisions/0002-why-java17.md) 的末尾修订段，单一权威为 `CODEBUDDY.md`
- **AGPL 授权**：见 [ADR 0001](decisions/0001-agpl-license.md)

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [配置 DataSources](../how-to/configure-data-sources.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [虚拟文件系统](virtual-filesystem.md)
