---
title: 自定义 RPG 地图支持
last_updated: 2026-12-04
status: complete
---

# 自定义 RPG 地图支持

结论：项目在架构上支持加载自定义 `.w3x` / `.w3m` 地图（包括 Dota、澄海 3C 这类 RPG），但**没有针对这些地图的兼容性保证**，实际能否跑通取决于地图用了多少 JASS / 数据特性。

## 一、支持自定义地图的证据

通用地图加载路径是存在的：

```java
// MenuUI.java:1718-1759
public void startMap(final String mapFilename) {
    loadAndCacheMapConfigs(mapFilename);
    ...
}
private void loadAndCacheMapConfigs(final String mapFilename) throws IOException {
    final War3Map map = War3MapViewer.beginLoadingMap(MenuUI.this.dataSource, mapFilename);
    final War3MapW3i mapInfo = map.readMapInformation();
    ...
    Jass2.loadConfig(map, ...).config();
}
```

配合 `-loadfile` CLI 参数（README.md:64 的 `WorldEditTestMap.w3x` 示例），任何 `.w3x` 都能作为启动地图。加载流程解析完整的地图格式，包括：

- `war3map.w3i`（地图信息，含各版本字段，`:66-130`）
- 单位/物品/技能/buff/升级/可破坏物的 Object Editor 变更集：`war3map.w3u/.w3t/.w3a/.w3h/.w3q/.w3b/.w3d`
- `war3map.wts` 字符串表、`war3map.w3e`（地形）、`.wpm`（寻路）、`.doo`（装饰物）
- `war3map.j`（JASS 脚本）由 `Jass2.loadCommon()` 解析执行

Dota / 澄海 3C 的核心内容正是"地图内的自定义单位/技能数据 + 大量 JASS 触发器"，这两类数据项目都能读取。详见 [资源加载管线](asset-pipeline.md) 与 [游戏业务逻辑架构](game-logic-architecture.md)。

Object Editor 变更集按变量类型应用后不再落入 unreachable 哨兵，地图加载可越过该阶段继续后续流程。

## 二、支撑 RPG 地图的关键子系统

| 需求 | 项目能力 | 证据 |
|---|---|---|
| 自定义技能逻辑（JASS 触发器） | 有 JASS VM，约 1096 个 native | `Jass2.java` |
| 自定义单位/物品数值 | 有 Object Editor 变更集解析 | `Warcraft3MapObjectData.java:189-266` |
| 多玩家/队伍/ alliance | 有 force、玩家事件、队伍类型 | `Jass2.java:592,1534-1582` |
| 自定义 UI（Dota 式计分板等） | 有 FDF/Frame native | `Jass2.java:447,468,479,526` |
| 原生技能引擎补充 | 608 个 AbilityBuilder 类 + 15 个 JSON 行为配置 | `simulation/abilitybuilder/`、`core/assets/abilityBehaviors/` |

## 三、限制与风险

### 1. 没有兼容性保证或已验证地图列表

仓库里**没有任何 `.w3x` / `.w3m` 文件**（搜索结果为空），README 只提到 `WorldEditTestMap.w3x` 这个示例名。没有证据表明 Dota 或澄海 3C 被实际测试过。

### 2. JASS 兼容性不完整

`Jass2.java` 中约 16 处 `Not yet implemented` / `UnsupportedOperationException`，例如 `GetEventGameState`、`GetWinningPlayer`。Dota 这类地图的 JASS 脚本规模很大（war3map.j 常有数万行），只要用到未实现的 native 就可能报错或行为异常。

### 3. 版本限制

- 1.33+ 地图的模型格式不支持
- 1.31+ 的 Lua 脚本地图不支持——用新版编辑器保存的 Dota 地图若是 Lua 脚本，无法运行
- 即使地图是 1.32.10 资产，Reforged 常用的 `Blz*` 新 native（`BlzCreateUnitWithSkin` 等）项目也未实现

详见 [版本支持矩阵](../reference/supported-versions.md) 与 [确定性与跨平台一致性](determinism-and-platforms.md)。

### 4. 自定义技能的执行路径有两套

- JASS 触发器（`Jass2`）
- 项目自有的 AbilityBuilder JSON DSL（手写配置，非 War3 地图标准）

Dota 的技能逻辑走 JASS 路径，受 JASS 兼容性限制；AbilityBuilder 是项目作者自己补充引擎技能的机制，不是地图作者能直接用的东西。

### 5. 多人同步的脆弱性

RPG 地图通常玩家多、单位多、触发器密集。结合两个已知问题：

- 帧同步是悲观锁 barrier，一人卡住全员卡住，且无超时/踢人，见 [帧同步的活性与卡死风险](lockstep-liveness.md)
- A* 寻路被作者自评为 "naive, slow, unoptimized"，大量单位会卡，见 [寻路与多单位移动](pathfinding.md)

这两点对 Dota / 3C 这种 10 人、上百单位、频繁团战的地图是很大的实际障碍。

### 6. 快捷键模式

Dota 这类地图重度依赖自定义热键（技能快捷键写在地图数据里）。默认模式 0（原生热键，从地图/SLK 读 `Hotkey` 字段）能对应这类需求，但模式 1（QWER 网格）会忽略地图原始热键——在 ini 中设为 `InputHotkeyMode=1` 时需注意，见 [快捷键系统](hotkeys.md)。

## 四、综合判断

| 场景 | 判断 |
|---|---|
| 用 1.24e/1.27 时代编辑器制作、纯 JASS 的 RPG 地图 | **理论可加载**，实际兼容性取决于具体 JASS native 使用情况 |
| Dota 6.x 旧版（1.24/1.26 时代） | 格式上可加载，但没有验证过，风险高 |
| 澄海 3C 等老地图 | 同上 |
| 1.31+ 用 Lua 脚本的地图 | **不支持** |
| 1.33+ 地图 | **不支持**（模型格式） |
| 需要稳定联网对战 | 悲观锁 + 朴素寻路是主要瓶颈 |

要真正跑通一张 Dota 地图，建议路径：用旧版（1.27/1.29）地图文件 → `InputHotkeyMode=0` → 先单机 `-loadfile` 验证 JASS 报错日志 → 再尝试联网。

## See also

- Tutorial → [加载测试地图](../getting-started/run-a-map.md)
- How-to → [配置 Emulator 参数](../how-to/configure-emulator.md)
- Reference → [版本支持矩阵](../reference/supported-versions.md)
- Explanation → [功能完成度](feature-completeness.md)
