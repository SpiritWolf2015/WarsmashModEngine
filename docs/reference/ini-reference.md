---
title: ini 字段大全
last_updated: 2026-12-04
status: complete
---

# ini 字段大全

`warsmash.ini` 的完整配置参考。字段从 `core/assets/warsmash.ini`（1.29 示例）与 `core/assets/warsmashRF.ini`（1.32 CASC 示例）整理。

## 路径规则

- 所有路径使用正斜杠 `/`
- 相对路径以工作目录 `core/assets` 为基准
- `//` 开头的行为注释

## `[DataSources]`

定义按优先级叠加的虚拟文件系统。

| 字段 | 含义 |
|---|---|
| `Count=N` | 数据源数量，编号 `00` ～ `N-1` |
| `TypeNN` | 类型：`MPQ` / `CASC` / `Folder` |
| `PathNN` | 归档文件或文件夹路径 |
| `PrefixesNN` | 仅 CASC：逗号分隔的 `w3mod` 前缀列表 |

解析文件时从编号小的源开始查找，先命中者生效。每个配置都必须包含一个指向仓库根目录 `resources` 的 Folder 源（相对路径 `../../resources`）。

示例：

```ini
[DataSources]
Count=5
Type00=CASC
Path00="C:/Program Files/Warcraft III"
Prefixes00=war3.w3mod,war3.w3mod\_deprecated.w3mod,war3.w3mod\_locales\enus.w3mod
Type01=Folder
Path01="../../resources"
Type02=Folder
Path02="."
```

## `[Emulator]`

| 字段 | 默认值 | 含义 |
|---|---|---|
| `MaxPlayers` | 16 | 玩家数上限（含中立）。1.22–1.28 用 `16`，1.29+ 用 `28` |
| `GameVersion` | 1 | `0`=RoC（支持不佳），`1`=TFT（充分支持），`2`=注释称可用于 mods，暂不要用 |
| `CatchCursor` | 1 | 捕获鼠标 |
| `FixFlatFilesTilesetLoading` | 0 | 让本地文件优先于内置地砖加载的 workaround |
| `EnableMusic` | 0 | 是否启用音乐 |
| `LoadUnitsFromWorldEditData` | 0 | 从地图编辑器数据而非地图脚本加载单位；未充分测试，建议关闭 |
| `CrashOnIncompatible132Features` | 0 | 目前无效果 |
| `InputHotkeyMode` | 1 | `0`=地图编辑器/单位快捷键；`1`=强制 QWER/ASDF/ZXCV 网格 |
| `ParseReignOfChaosBetaModelsInstead` | 0 | 接受 RoC Beta 模型；仅影响 MDX 解析，普通用户不要开启 |

## `[GamingNetwork]`

| 字段 | 含义 |
|---|---|
| `Server` | 大厅服务器地址，如 `warsmash.net` |

## `[Map]`

| 字段 | 含义 |
|---|---|
| `FilePath` | 启动时默认加载的地图路径（示例见 `warsmashRF.ini`） |

## 字段到代码的映射

- `[Emulator]` 由 `WarsmashConstants.loadConstants(emulatorConstants, warsmashIni)` 载入
- CLI 默认 ini 路径与ini读取在 `DesktopLauncher.loadWarsmashIni()`
- ini 以 `DataTable.readTXT()` 解析

## See also

- Tutorial → [准备游戏资产与 ini](../getting-started/setup-assets.md)
- How-to → [配置 DataSources](../how-to/configure-data-sources.md)
- Reference → [版本支持矩阵](supported-versions.md)
- Explanation → [虚拟文件系统](../explanation/virtual-filesystem.md)
