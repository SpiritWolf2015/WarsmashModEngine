---
title: 准备游戏资产与 ini
last_updated: 2026-12-04
status: complete
---

# 准备游戏资产与 ini

**目标**：把正版 War3 资产配置成 Warsmash 能读取的虚拟文件系统。这是本项目最常见的入门障碍。

## 为什么必须自己配

仓库不含游戏资源。2017–2019 年间 War3 的文件布局在多个补丁中反复重构，自动检测安装位置已不可靠。因此 Warsmash 把"在哪里找文件"完全交给用户：ini 的 `[DataSources]` 描述一个按优先级叠加的虚拟文件系统，解析任意路径时从新到旧遍历每个数据源。

## 路径规则

- **必须使用正斜杠 `/`**，包括 Windows 路径。
- 相对路径以工作目录 `core/assets` 为基准（Gradle `runGame` 已设置好）。
- `../../resources` 指向仓库根目录的 `resources` 文件夹，**每个配置都必须包含它**——它提供补丁无关的必需自定义资产。

## 字段说明

`[DataSources]` 用编号字段定义一组数据源：

| 字段 | 含义 |
|---|---|
| `Count=N` | 数据源数量，编号从 `00` 到 `N-1` |
| `TypeNN` | 类型：`MPQ` / `CASC` / `Folder` |
| `PathNN` | 归档文件或文件夹路径 |
| `PrefixesNN` | 仅 CASC 使用，逗号分隔的 `w3mod` 前缀列表 |

叠加顺序即编号顺序：先定义的优先被查找。

## 示例 A：1.29（MPQ）

```ini
[DataSources]
Count=8
Type00=MPQ
Path00="C:/Warsmash/Files_1.29.2/Warcraft III/war3.mpq"
Type01=MPQ
Path01="C:/Warsmash/Files_1.29.2/Warcraft III/War3Local.mpq"
Type02=MPQ
Path02="C:/Warsmash/Files_1.29.2/Warcraft III/War3x.mpq"
Type03=MPQ
Path03="C:/Warsmash/Files_1.29.2/Warcraft III/War3xlocal.mpq"
Type04=Folder
Path04="../../resources"
Type05=Folder
Path05="C:/Warsmash/Files_1.29.2/Warcraft III/Maps"
Type06=Folder
Path06="."
Type07=Folder
Path07="C:/Warsmash/Files_1.29.2/Warcraft III/"

[GamingNetwork]
Server=warsmash.net

[Emulator]
MaxPlayers=28
GameVersion=1
```

1.29 中 `War3Patch.mpq` 已不存在，不要列入。

## 示例 B：1.32.10+（CASC）

```ini
[DataSources]
Count=5
Type00=CASC
Path00="C:/Program Files/Warcraft III"
Prefixes00=war3.w3mod,war3.w3mod\_deprecated.w3mod,war3.w3mod\_locales\enus.w3mod
Type01=Folder
Path01="../../resources"
Type02=Folder
Path02="D:/Backups/Warsmash/Data"
Type03=Folder
Path03="D:/Games/Warcraft III Patch 1.22/Maps"
Type04=Folder
Path04="."
```

要显示 Reforged 高清模型，在 `Prefixes00` 中追加：

```
war3.w3mod\_hd.w3mod,war3.w3mod\_hd.w3mod\_locales\enus.w3mod
```

完整示例见仓库的 `core/assets/warsmashRF.ini`。

## 其他常用段

- `[Emulator]` — `MaxPlayers`、`GameVersion`、`CatchCursor`、`EnableMusic`、`InputHotkeyMode` 等，见 [ini 字段大全](../reference/ini-reference.md)。
- `[GamingNetwork]` — `Server` 指向大厅服务器。
- `[Map]` — `FilePath` 可指定启动时加载的地图。

## 验证

启动后能进入菜单即表示 ini 至少语法正确；能否加载地图还取决于资产是否齐全。若失败，见 [排查资产缺失](../how-to/troubleshoot-assets.md)。

## See also

- Tutorial → [选择 War3 版本](choosing-a-version.md)
- How-to → [配置 DataSources](../how-to/configure-data-sources.md)
- Reference → [ini 字段大全](../reference/ini-reference.md)
- Explanation → [虚拟文件系统](../explanation/virtual-filesystem.md)
