---
title: 资源加载管线
last_updated: 2026-12-04
status: complete
---

# 资源加载管线

本文回答"项目如何使用 War3 资源"：**直接读取原始文件并在内存中解析，没有导出成 JSON/XML 中间文件的步骤**。

> 术语澄清：SLK 本身不是二进制格式，它是分号分隔的文本（Sylk）。二进制的是 MPQ/CASC 容器和地图内部文件（W3I/W3E/W3D/WPM/DOO）。INI/TXT/WTS 也都是文本。

## 总体链路

```
warsmash.ini [DataSources]
  └─ CompoundDataSource（MPQ / CASC / Folder / Subdir 叠加）
       └─ DataSource.getResourceAsStream(path)   ← 统一入口
            ├─ SLK / INI / TXT → DataTable / Element（内存表）
            ├─ 地图内部文件 → War3MapW3i / W3e / Wpm / Doo 等专用解析器
            ├─ WTS → WTSFile 字符串表
            ├─ JASS → SmashJassParser
            └─ MDX / BLP / DDS / TGA → viewer5 handlers（直接渲染）
```

## 1. 容器层：虚拟文件系统

MPQ/CASC/Folder 通过 `DataSource` 抽象统一，入口是 `getResourceAsStream(path)`。`WarsmashGdxMapScreen.parseDataSources()`（`:225-263`）根据 ini 的 `[DataSources]` 装配 `CompoundDataSource`：

- `MpqDataSource` — MPQ 归档
- `CascDataSource` — CASC 存储（配合 `Prefixes` 选择 `w3mod` 子目录）
- `FolderDataSource` / `SubdirDataSource` — 文件夹与子目录视图
- 上层只面向统一接口，不关心资产来自哪种容器

详见 [虚拟文件系统](virtual-filesystem.md)。

## 2. 数据表（SLK / INI / TXT）

```
War3MapViewer.loadMapGeneric("Units\\UnitData.slk", SLK, stringDataCallback)
  └─ ModelViewer.loadGeneric()  → dataSource.getResourceAsStream(path)   [ModelViewer.java:264]
       └─ GenericResource.data = callback.call(原始流)
            └─ DataTable.load() / readSLK()                              [DataTable.java:151]
                 └─ BufferedReader(InputStreamReader(stream, "utf-8"))   直接解析文本
```

`War3MapViewer.java:329-375` 一次性加载：

- `Units\UnitData.slk`、`Units\unitUI.slk`、`Units\ItemData.slk`、`Units\UnitMetaData.slk`
- `UI\SoundInfo\*.slk`、`Splats\LightningData.slk`
- `UI\MiscData.txt`、`Units\MiscData.txt`、`Units\MiscGame.txt`、`UI\MiscUI.txt`、`war3mapMisc.txt`

全部进入 `DataTable` / `Element` 内存表。没有落盘中间文件。

## 3. 地图内部文件

`War3Map.java:99-150` 直接从数据源读取地图内部二进制文件：

```java
dataSource.getResourceAsStream("war3map.w3i")
dataSource.getResourceAsStream("war3map.w3e")
dataSource.getResourceAsStream("war3map.wpm")
dataSource.getResourceAsStream("war3map.doo")
dataSource.getResourceAsStream("war3mapUnits.doo")
dataSource.getResourceAsStream("war3map.w3r")
```

分别交给 `War3MapW3i`、`War3MapW3e` 等专用解析器。此外：

- `readModifications()` — 读 Object Editor 变更集
- `war3map.wts` → `WTSFile` 直接解析（`Warcraft3MapObjectData.java:108-113`）
- `war3map.j` → `SmashJassParser`，见 [JASS 运行时](jass-runtime.md)

## 4. 模型 / 纹理 / 音频

viewer5 的 handlers 直接从 `DataSource` 流读取 MDX 模型与 BLP/TGA/DDS 纹理，无中间转换落盘。渲染管线见 [渲染管线](rendering-pipeline.md)。

唯一的运行时转码是 **FLAC → WAV**，也在内存中完成（`desktop/src/io/nayuki/flac`），对应 1.32+ 资产的音频格式差异。

## 5. 项目自己的 JSON：不是 War3 导出

`core/assets/abilityBehaviors/*.json`（约 14 个）确实是 JSON，但读取方式是：

```java
// AbilityBuilderParserUtil.java:15-19, 39-40
final File abilityBehaviorsDir = new File("abilityBehaviors");
gson.fromJson(new FileReader(abilityBehaviorFile), AbilityBuilderFile.class);
```

从工作目录直接读文件，用 Gson 解析。这是 **AbilityBuilder 系统手写的技能行为定义（DSL）**，配套 `AbilityBuilderUIPanel` 编辑。它是对 War3 数据的**补充**，不是从 War3 资源导出的缓存。

## 为什么这样设计

- **版权约束**：资产属于正版 War3，项目不拥有也不能重新分发，所以运行时从用户配置的归档直接读
- **优先级叠加**：虚拟文件系统按优先级叠加，运行时才决定从哪个 MPQ/CASC/文件夹取文件——预先导出会破坏这套机制
- **确定性**：全内存解析避免落盘，符合锁步对确定性的要求，见 [帧同步实现](lockstep-simulation.md)

## 代码索引

| 环节 | 位置 |
|---|---|
| 数据源装配 | `WarsmashGdxMapScreen.java:225-263` |
| 通用资源读取 | `ModelViewer.java:245-270` |
| SLK 解析 | `DataTable.java:151` |
| 数据表加载 | `War3MapViewer.java:329-375` |
| 地图二进制读取 | `War3Map.java:99-150` |
| WTS 加载 | `Warcraft3MapObjectData.java:108-113` |
| 手写 JSON DSL | `AbilityBuilderParserUtil.java:12-40` |

## See also

- Tutorial → [准备游戏资产与 ini](../getting-started/setup-assets.md)
- How-to → [配置 DataSources](../how-to/configure-data-sources.md)
- Reference → [版本支持矩阵](../reference/supported-versions.md)
- Explanation → [游戏业务逻辑架构](game-logic-architecture.md)
