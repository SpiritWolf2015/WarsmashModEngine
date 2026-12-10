---
title: 游戏逻辑层
last_updated: 2026-12-04
status: complete
---

# 游戏逻辑层

## 位置

`core/src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/` 是游戏状态层，`rendersim/` 是对应的可视对象层。

## 状态层核心类

| 类 | 职责 |
|---|---|
| `CSimulation` | 全局模拟状态：玩家、单位、时间、事件 |
| `CUnit` | 单位状态 |
| `CWidget` | 可交互对象的公共基类（单位、物品、可破坏物） |
| `CItem` | 物品 |
| `CDestructable` | 可破坏物 |
| `CPlayerStateListener` / `CUnitStateListener` | 状态变化通知 |
| `CWorldCollision` | 世界碰撞与寻路 |
| `CGameplayConstants` |  gameplay 常量 |
| `HandleIdAllocator` | JASS handle id 分配 |

类型定义（`CUnitType`、`CItemType`、`CUpgradeType` 等）与 `CDestructableType` 等同目录。

## 行为与技能

按类别拆分：

- `simulation/abilities/` — 技能
- `simulation/behaviors/` — 单位行为
- `abilitybuilder/`、`abilities/types/` — 技能类型定义与实现

战斗、投射物、寻路、配置数据各有子包。

## 可视对象层

`rendersim/` 下的 `RenderUnit`、`RenderWidget` 等是状态对象的可视化对应物。它们订阅状态层的变化（如 `CUnitStateListener`），驱动 `viewer5` 中的模型更新。

这种**状态 / 可视分离**让逻辑可以独立于渲染推进，也让 JASS 触发器能直接操作状态对象。

## 数据加载

单位数据来自多路：

- `StandardObjectData` / `ObjectData` — SLK / INI 单位数据与地图 Object Editor 变更集
- `units/custom/` — changeset、WTS 字符串表
- `units/manager/MutableObjectData` — 可变单位数据与变更通知
- `DataTable` / `Element` — 通用表数据结构
- `CUnitData` 构造单位类型实例时，`CUnitDataGetUnitTypeInstancePart1` 拆分部分的字段键名与运行期上下文由调用点通过 public 字段注入，不再依赖构造函数自赋值
- `CUnitData.getUnitTypeInstance` 在 `part.run()` 后把拆分部分构造的 `CUnitType` 经 public 字段回写到局部变量再返回，首次构造不会返回 null

README 提到项目有两套 SLK 解析器和两套 INI 解析器（一套来自 ReteraModelStudio，一套转写自查看器），主要使用前者。

## 与 JASS 的连接

JASS 触发器通过 `Jass2` 接入 `CSimulation`，native 函数直接操作状态对象。详见 [JASS 运行时](jass-runtime.md) 与 [JASS API](../reference/jass-api.md)。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [排查资产缺失](../how-to/troubleshoot-assets.md)
- Reference → [JASS API](../reference/jass-api.md)
- Explanation → [JASS 运行时](jass-runtime.md)
