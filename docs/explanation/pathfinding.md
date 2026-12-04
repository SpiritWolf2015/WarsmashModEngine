---
title: 寻路与多单位移动
last_updated: 2026-12-04
status: complete
---

# 寻路与多单位移动

结论：项目实现的是**每个单位各自 A* 寻路 + 单位间动态避让**，**没有 War3 那种真正的编队（formation）算法**。

## 一、整体架构

寻路核心是 `CPathfindingProcessor`（499 行）。关键设计：**每个玩家一个寻路处理器**：

```java
// CSimulation.java:167-169
this.pathfindingProcessors = new CPathfindingProcessor[WarsmashConstants.MAX_PLAYERS];
for (int i = 0; i < MAX_PLAYERS; i++) {
    this.pathfindingProcessors[i] = new CPathfindingProcessor(pathingGrid, this.worldCollision);
}
```

每个处理器持有自己的寻路队列、节点网格与统计计数，按玩家索引分工（`:108`），在 `CSimulation.update()` 中统一 update（`:540`）。

## 二、算法：A* + 时间分片

`findNaiveSlowPath()`（`:69-75`）的源码注释非常坦率：

> "a naive, slow, and unoptimized algorithm. Does not have optimizations yet, do this for a bunch of units and it will probably lag like a walrus... meant only as a first draft to get things working."

算法细节：

- **图**：预建的 `Node[][]` 网格，每格 32 单位，另有 `cornerNodes[][]` 角点图（`:40-49`）
- **8 方向移动**，转向有 `0.25` 额外代价（`:412-423`）
- **启发式**：`h()` 取到目标集的最大距离——注释明确写 "always overestimate"（`:131-139`），这是**故意非可采纳（non-admissible）**的启发式，配合"撞墙权重" `1E9f` / `5E2f`（`:229-234`）做软约束
- **多目标**：`goalSet[4]` 支持目标格 3×3 邻域都可作为终点（`:258-272`）
- **平滑**：`allowSmoothing` 时用 `pathableBetween()` 做视线检测，跳过冗余网格点走直线（`:346-389`）
- **时间分片**：`update()` 每帧最多跑 1500 次迭代（`:448-450`），单任务上限 20000 次（`:445-447`），未完成的任务留在队列下一帧继续。任务队列是 `LinkedList<PathfindingJob>`（`:23`），`jobStarted` 标志位让任务可跨帧恢复（`:220-224`）
- **节点复用**：`pathfindJobId` + `node.touch()` 避免每任务重分配整个网格（`:154`）

## 三、动态避让：这是"多单位一起移动"的实际机制

项目**没有编队算法**。War3 中选中 12 个单位右键，会计算队形并让每个单位去队形中的不同位置；本项目走的是另一条路：

`MeleeUI.java:4136-4158` 的右键处理：

```java
this.unitOrderListener.issuePointOrder(activeCommandUnit.getHandleId(), ...,
        clickLocationTemp2.x, clickLocationTemp2.y, shiftDown);
if (this.selectedUnits.size() > 1) {
    for (final RenderUnit otherSelectedUnit : this.selectedUnits) {
        ...
        this.unitOrderListener.issuePointOrder(otherSelectedUnit..., 
                targetToUse.getX(), targetToUse.getY(), shiftDown);
    }
}
```

**每个单位收到的是同一个目标点**，没有队形偏移计算。

多单位不重叠靠的是 A* 的**动态可通行判定**：

- `pathableBetween()`（`:90-102`）同时检查 `pathingGrid.isPathable()`（静态地形）和 `isPathableDynamically()`（`:104-108`）
- 后者调用 `worldCollision.intersectsAnythingOtherThan(tempRect, ignoreUnit, ignoreSecondUnit, ...)` —— 把其他单位的 AABB 当作动态障碍
- `PathfindingJob` 字段 `ignoreIntersectionsWithThisUnit` / `...SecondUnit`（`:461-462`）让寻路时忽略自身（和成对的另一个单位）

所以效果是：12 个单位各自朝同一点算路，每棵树都把"当前占据其他单位位置"的格子视为高代价/不可通行，于是它们**自然错开、形成松散的簇**，而不是整齐队形。这是"流场式"的涌现行为，不是显式编队。地形与碰撞细节见 [碰撞检测](collision-detection.md)。

## 四、逐帧移动与冲突处理

`CBehaviorMove.java:238-243` 的每步移动先检测再移动：

```java
if ((movementType == null) || (pathingGrid.isPathable(...)
        && !worldCollision.intersectsAnythingOtherThan(tempRect, this.unit, movementType, false))) {
    this.unit.setPoint(nextX, nextY, ...);
}
```

碰撞失败后重新寻路（`searchCycles < 4` 时用不同策略，`:138,151`），而不是物理弹开。`pathFound()`（`:410+`）接收航点列表后逐点推进。

## 五、关键差异总结

| 维度 | War3 | 本项目 |
|---|---|---|
| 编队队形 | 有，按单位排列计算阵型位置 | **无**，所有单位收到相同目标点 |
| 寻路算法 | 专有（含流场/编队优化） | 朴素 A*，作者自称 "naive, slow, unoptimized" |
| 多单位避让 | 编队 + 局部避让 | 仅靠 A* 中把其他单位当动态障碍 |
| 性能 | 针对大量单位优化 | 时间分片（1500 迭代/帧），大量单位会卡 |
| 寻路质量 | 平滑、自然 | 有视线平滑，但启发式非可采纳、依赖软权重约束 |

## 六、已知问题

- 源码注释自承性能差（"lag like a walrus"）
- `h()` 故意高估 + 撞墙权重 `1E9`，属于软约束；代码里有"无限循环"防护（`:391-402`），注释提到启发式可采纳性可能被破坏
- `removeFromPathfindingQueue()` 因 Java 迭代器限制是 O(N)，源码有 TODO（`:77-79`）
- 每玩家一个处理器，但玩家数固定为 `MAX_PLAYERS`（16/28），内存开销固定
- 大量 `System.out.println` 调试输出残留在寻路代码中（`:225,235,246,251,407,455`）

## 代码索引

| 主题 | 位置 |
|---|---|
| 寻路处理器 | `CPathfindingProcessor.java:19-499` |
| 算法入口 | `CPathfindingProcessor.java:53-75`（含坦率注释） |
| 动态避让 | `CPathfindingProcessor.java:90-108` |
| A* 主循环 | `CPathfindingProcessor.java:215-458` |
| 编队命令分发 | `MeleeUI.java:4136-4158` |
| 单单位命令 | `CPlayerUnitOrderExecutor.java:80-91` |
| 航点接收 | `CBehaviorMove.java:410+` |
| 地形通行 | `PathingGrid.java:298-312` |

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [加载测试地图](../getting-started/run-a-map.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [碰撞检测](collision-detection.md)
