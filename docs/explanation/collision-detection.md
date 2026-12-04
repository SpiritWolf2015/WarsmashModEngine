---
title: 碰撞检测
last_updated: 2026-12-04
status: complete
---

# 碰撞检测

项目的碰撞检测不是单一算法，而是**按用途分层的三套机制**：

```
空间索引层：Quadtree（四叉树，AABB 矩形）  ← 模拟层的核心
地形通行层：PathingGrid（WPM 网格 + 九宫格采样）  ← 地面单位专用
渲染拾取层：FixedIntersector（射线-三角形）  ← 鼠标选择，不参与模拟
```

## 一、核心：四叉树 + AABB（`CWorldCollision`）

`CWorldCollision.java:11-44` 不是一棵树，而是**8 棵按类别分开的四叉树**：

```java
deadUnitCollision, groundUnitCollision, airUnitCollision,
seaUnitCollision, buildingUnitCollision, anyUnitEnumerableCollision,
destructablesForEnum, itemsForEnum
```

分类依据是 `MovementType`（`CWorldCollision.java:66-88`）：

- `FLY` → 空中树；`FLOAT` → 海面树；`AMPHIBIOUS` → 海面 + 地面两棵树
- `FOOT` / `HOVER` / `HORSE` → 地面树；建筑单独一棵
- 尸体单独一棵；物品、可破坏物各自一棵
- 碰撞形状是**轴对齐矩形（AABB）**，半径来自单位的 `collisionSize`（`:49-53`），并被 `MINIMUM_COLLISION_SIZE = 0.001f` 与 `maxCollisionRadius` 夹住——注释写明这是"防止四叉树爆掉"

**四叉树参数**（`Quadtree.java:9-10`）：

```java
MAX_DEPTH = 9;      // 2^9 = 512，对应最大地图尺寸
SPLIT_THRESHOLD = 6;// 节点数超过 6 才分裂
```

查询用 `node.bounds.overlaps(bounds)`（矩形相交）或 `contains(x, y)`（点查询），回调返回 `true` 可提前终止遍历（`:42-114`）。移动时不是"删除再插入新对象"，而是 `translate()` 原地改矩形再 `add()`（`:35-40`）。

## 二、圆形范围判定：矩形粗筛 + 圆精筛

`enumUnitsInRange()`（`CWorldCollision.java:206-213`）是两阶段：

```java
enumUnitsInRect(new Rectangle(x-radius, y-radius, radius*2, radius*2), (unit) -> {
    if (unit.canReach(x, y, radius)) return callback.call(unit);
    return false;
});
```

先用 AABB 外接矩形粗筛，再用 `canReach()` 做**圆形精确判定**。但 `CUnit.java:3173-3175` 的实现有个明显 TODO：

```java
return distance(x, y) <= range; // TODO use dist squared for performance
```

用的是开方后的 `distance`，没有做平方优化——这是已知的性能欠账。

建筑还有特殊处理：`canReach(target)`（`:3145-3171`）会读取建筑的 `buildingPathingPixelMap`，做**逐像素的占用判定**，因为大建筑的外接矩形远大于实际可攻击范围。

## 三、地形通行：PathingGrid

`PathingGrid` 从 `war3map.wpm` 加载（见 [资源加载管线](asset-pipeline.md)），每格 **32×32 世界单位**（`:212-221` 的 `getCellX/getCellY`）。

`isPathable(x, y, movementType, collisionSize)`（`:298-312`）用 **3×3 九宫格采样**：以单位中心为基准，按 `collisionSize` 偏移采样 9 个格子，全部可通行才返回 true——相当于用正方形足迹近似单位体积。`collisionSize == 0` 时退化为单点判定。

`MovementType` 决定查哪个 flag：`FOOT` 查 `UNWALKABLE`，`FLOAT` 查水域 flag，`FLY` 几乎不受地形限制（`:446-453`）。

## 四、移动碰撞响应：先查地形再查单位

`CBehaviorMove.java:238-243` 的每步移动：

```java
tempRect.set(this.unit.getCollisionRectangle());
tempRect.setCenter(nextX, nextY);
if ((movementType == null) || (pathingGrid.isPathable(nextX, nextY, movementType, collisionSize)
        && !worldCollision.intersectsAnythingOtherThan(tempRect, this.unit, movementType, false))) {
    this.unit.setPoint(nextX, nextY, ...);
}
```

即**双重检查**：地形可通行（`PathingGrid`）**且**目标矩形不与同类单位重叠（四叉树）。

`intersectsAnythingOtherThan()`（`CWorldCollision.java:256-289`）按 `MovementType` 选择对应的树，用 `AnyUnitExceptTwoIntersector` 忽略自身和第二个单位（用于成对移动）。`FOOT_NO_COLLISION` 只查物品树——对应 War3 的"单位碰撞关闭"但物品仍阻挡。

碰撞失败后走寻路搜索（`CPathingProcessor` 的 `findNaiveSlowPath`），没有物理弹开/滑动——是**离散的"下一步是否合法"判定**，不走连续碰撞检测。

## 五、投射物碰撞：时间步长 + 半径

`CCollisionProjectile.java` 采用**按 tick 采样**而非连续检测：

- `collisionInterval` 以 tick 为单位（`:63`：（秒 / SIMULATION_STEP_TIME））
- 碰撞半径随飞行距离线性插值 `startingRadius → finalRadius`（`:105-108`）
- 每到一个碰撞 tick，用当前位置构造矩形 `recycleRect`，调 `enumUnitsInRect` / `enumDestructablesInRect`（`:112-170`）
- `collisions: IntMap<Integer>` 按 handleId 记录命中次数，防止同一目标重复命中
- 二次精筛用 `enumUnit.canReach(loc, collisionRadius)`（圆形判定）

## 六、渲染层拾取（不参与模拟）

`FixedIntersector.java` 实现射线-三角形相交，用于鼠标选中单位/地形，**只在渲染线程、不进模拟状态**，因此与锁步确定性无关，见 [线程模型](thread-model.md)。

## 七、已知问题

- `canReach()` 用开方距离而非平方（`:3174` TODO）
- `CWorldCollision` 的枚举方法多次 `new HashSet<>()` 去重，源码注释 `// NOTE: allocation here seems quite wasteful`（`:172,183`）
- 四叉树 `translate()` 用改坐标再 `add()` 的方式，对建筑要手动恢复旧坐标（`:303-305`），逻辑脆弱
- 投射物是离散 tick 采样，高速投射物理论上可能穿透（tunneling），代码里没有扫掠检测
- 没有空间哈希/网格索引，巨大单位数量下四叉树深度固定为 9

## 八、与确定性的关系

所有碰撞判定都在 `CSimulation.update()` 内、渲染线程上执行，输入只有单位位置与 SLK 数值，不含随机数——因此满足锁步的确定性要求。唯一要注意的是 `Math.sqrt`（投射物碰撞 `:61`）和 `Math.cos/sin`（移动方向 `:225`），属于 [确定性与跨平台一致性](determinism-and-platforms.md) 记录的 114 处普通 `Math` 风险之一。

## 代码索引

| 主题 | 位置 |
|---|---|
| 世界碰撞容器 | `CWorldCollision.java:11-289` |
| 四叉树 | `Quadtree.java:8-120` |
| 圆形范围判定 | `CWorldCollision.java:206-213`、`CUnit.java:3173` |
| 地形通行 | `PathingGrid.java:212-221,298-312` |
| 移动碰撞响应 | `CBehaviorMove.java:238-243` |
| 投射物碰撞 | `CCollisionProjectile.java:63-174` |
| 渲染拾取 | `FixedIntersector.java` |
| 四叉树测试 | `core/test/.../QuadtreeTest.java` |

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [加载测试地图](../getting-started/run-a-map.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [游戏逻辑层](simulation.md)
