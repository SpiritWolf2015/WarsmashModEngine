---
title: 游戏业务逻辑架构
last_updated: 2026-12-04
status: complete
---

# 游戏业务逻辑架构

本文回答"War3 的对战逻辑到底写在哪里"：Java 模拟内核、JASS 虚拟机、地图数据三者分工协作，缺一不可。

## 三种常见误解

| 假设 | 判断 |
|---|---|
| 直接用 Java 写游戏业务逻辑 | **部分正确** — 引擎级规则确实是 Java 硬编码 |
| 实现 JASS VM，业务逻辑通过 JASS | **部分正确** — 地图级脚本逻辑确实由 JASS 解释执行 |
| 实现地图编辑器，逻辑通过编辑器实现 | **不成立** — 编辑器是离线工具，运行时不参与 |

## 三层分工

### 1. Java 模拟内核 — 引擎级规则

`CSimulation` / `CUnit` / `abilities` / `behaviors` 用 Java 实现了 War3 的底层规则：

- `CSimulation.update()` 遍历单位、投射物、寻路、战争迷雾、昼夜、计时器（`CSimulation.java:510-605`）
- `CUnit` 持有 `CBehaviorMove` / `CBehaviorAttack` / `CBehaviorPatrol` / `CBehaviorHarvest` 等行为对象，移动、攻击、采集、建造都是 Java 类（`CUnit.java:190-247`）
- 技能类型按类别拆分在 `simulation/abilities/`，例如 `CAbilityBlizzard`、`CAbilityChainLightning`

这一层相当于"游戏引擎"，不是可脚本化的规则。

### 2. JASS VM — 地图级业务逻辑

项目实现了完整的 JASS 解释器：

- ANTLR 语法 `Jass.g4` → `jassparser` 的 AST（作用域、函数、线程、触发器）
- `Jass2.java` 约 10530 行，注册约 1096 个 native，把 JASS 调用桥接到 Java 模拟内核
- 地图加载时读取三个脚本：`Scripts\common.j`、`Scripts\Blizzard.j`、`Scripts\war3map.j`（`WarsmashConstants.java:60`）
- `WarsmashGdxMapScreen.java:220-222` 执行 `Jass2.loadCommon(...)` 然后 `commonEnv.main()`——**地图脚本的 `main()` 被真正执行**

触发器系统是关键桥接：

- JASS 的 `TriggerAddAction` / `TriggerAddCondition` 把脚本函数挂到 `Trigger` 对象（`Jass2.java:9546-9579`）
- `CSimulation.registerGlobalUnitEvent()` 把 JASS 触发器注册为 `CGlobalEvent`（`CSimulation.java:930-935`）
- Java 技能执行时调用 `fireSpellEvents*()` 触发对应 JASS 触发器（`CSimulation.java:948-1000`）
- 每帧 `update()` 中遍历 `onTickTriggers` 执行 `evaluate()`/`execute()`，再 `globalScope.runThreads()` 运行 JASS 线程（`CSimulation.java:588-597`）

地图作者写的"当单位施放技能时做 X"这类逻辑，是 JASS 驱动的。详见 [JASS 运行时](jass-runtime.md) 与 [JASS API](../reference/jass-api.md)。

### Lua 支持现状

**项目不支持 Lua**。War3 从 1.31 起在地图编辑器中加入 Lua 脚本（`war3map.lua`），但 Warsmash 没有实现、也没有嵌入任何 Lua 虚拟机。

源码证据：

| 检查项 | 结果 |
|---|---|
| `.lua` 文件 | 0 个 |
| Lua 依赖（LuaJ / JNLua / lua5x 等） | 无；`jars/` 仅有 `blp-iio-plugin.jar` 与 `gson-2.10.jar` |
| 词边界 `Lua` 代码引用 | 0 处 |
| 脚本加载清单 | `WarsmashConstants.java:60` 固定为 `common.j` / `Blizzard.j` / `war3map.j` |
| 脚本解析器 | `Jass2.readJassFile()` 用 `SmashJassParser`（ANTLR `Jass.g4` 生成），只认 JASS 语法 |

`Jass2.loadCommon()` 只按上述清单读取并 `scanAndParse()`，没有按 `.lua` 扩展名分流的逻辑。Lua 地图的 `war3map.lua` 根本不会被读取。

唯一的 "Lua" 痕迹在 `core/src/com/etheller/warsmash/parsers/w3x/w3i/War3MapW3i.java:49`：

```java
private final short[] unknown2ProbablyLua = new short[4];
```

`version > 27` 时读取（`:116-118`）、写出时原样回写（`:241-243`）。这对应 1.31 的 W3i 格式（version 28 引入 Lua 脚本模式标志），但项目只是把 4 字节原样跳过/保存，没有据此切换脚本加载器——字段名中的 "ProbablyLua" 只是作者的猜测命名，不构成支持。

**常见误解**：项目支持 1.32.10 的 CASC 资产，但那是**资产层**（纹理、模型、音频），与**脚本层**独立。即使使用 1.32.10 资产启动，Lua 地图仍无法运行；1.32+ 的 JASS 地图也未必完整可用（Reforged 常用 `BlzCreateUnitWithSkin` 等新 native，而 `Jass2` 围绕旧版 JASS 编写）。

要支持 Lua 至少需要：嵌入 Lua 运行时并解决锁步确定性（GC、浮点、表遍历顺序都可能导致 desync）、识别 W3i 脚本模式标志、把约 1096 个 JASS native 的语义在 Lua 侧重新暴露、处理 1.31+ 格式差异与 1.33+ 模型格式（后者项目已明确放弃）。

### 3. 地图数据 — 数值定义来自 Object Editor

单位/技能/物品的**数值**不是写死在 Java 或 JASS 里，而是从地图文件读取：

- `War3MapViewer` 加载 `Units\UnitData.slk` 等基础表（`War3MapViewer.java:329`）
- `Warcraft3MapRuntimeObjectData.readModifications()` 读取地图的 Object Editor 变更集与 WTS 字符串表（`War3MapViewer.java:2423-2437`）
- 这些值构成 `allObjectData`，供 Java 模拟层创建单位/技能时使用

但 `WorldEditorMain`（`desktop/src/.../editor/w3m/`）是**独立的离线编辑器程序**，运行时代码没有任何地方调用它。它只负责产出地图数据，不参与游戏逻辑执行。

## 一帧里发生什么

```
LibGDX render → War3MapViewer 固定步长循环（20Hz）
  └─ CSimulation.update()
       ├─ Java: unit.update() → behaviors（移动/攻击/采集）
       ├─ Java: 投射物、寻路、计时器、昼夜、迷雾
       ├─ gameTurnTick++
       ├─ JASS: onTickTriggers.evaluate()/execute()
       └─ JASS: globalScope.runThreads()
  └─ turnCompleted() → 锁步同步
```

Java 与 JASS 在**同一个 update 调用**里交替执行，JASS 通过 native 读写 Java 侧状态。每帧的锁步握手见 [帧同步实现](lockstep-simulation.md)。

## 不完整之处

- 部分触发器 native 标记为 `Not yet implemented`（如 `TriggerRegisterGameStateEvent`、`TriggerRegisterTrackableHitEvent`），JASS 兼容性不完整。
- `TriggerRegisterOnTick` / `TriggerRegisterOnUnitTick` 是项目**扩展**的 native，不是原版 War3 JASS（`Jass2.java:7338-7349`）。
- 随机数使用 `simulation.getSeededRandom()`（`Jass2.java:9588`），这是锁步确定性的关键——所有客户端的 JASS 随机调用基于同一种子。

## 代码索引

| 主题 | 位置 |
|---|---|
| JASS 文件清单 | `core/.../util/WarsmashConstants.java:60` |
| 地图脚本加载与执行 | `core/.../WarsmashGdxMapScreen.java:220` |
| JASS 文件解析 | `core/.../parsers/jass/Jass2.java:259-320` |
| 帧内 JASS 调度 | `core/.../simulation/CSimulation.java:588-597` |
| 事件桥接 | `core/.../simulation/CSimulation.java:930-1000` |
| 触发器 native | `core/.../parsers/jass/Jass2.java:9408-9580` |
| 单位行为（Java） | `core/.../simulation/CUnit.java:190-247` |
| 地图数值加载 | `core/.../w3x/War3MapViewer.java:2423` |

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [加载测试地图](../getting-started/run-a-map.md)
- Reference → [JASS API](../reference/jass-api.md)
- Explanation → [游戏逻辑层](simulation.md)
