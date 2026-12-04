---
title: 配置 Emulator 参数
last_updated: 2026-12-04
status: complete
---

# 配置 Emulator 参数

**目标**：正确设置 `[Emulator]` 段。

## 必设项

### MaxPlayers

```ini
[Emulator]
MaxPlayers=16
```

- **1.22–1.28**（"12 人"补丁）→ `16`
- **1.29+**（"24 人"补丁）→ `28`

注意这个常量**包含中立玩家**，所以数值比玩家数大。

配错的症状：人数上限异常、地图加载失败。

### GameVersion

```ini
GameVersion=1
```

| 值 | 含义 |
|---|---|
| `0` | RoC（支持不佳） |
| `1` | TFT（充分支持） |
| `2` | 注释称可用于 mods，但暂不要使用 |

## 常用可选项

以下字段来自 `core/assets/warsmash.ini`，均有实际用途：

| 字段 | 默认 | 说明 |
|---|---|---|
| `CatchCursor=1` | 1 | 捕获鼠标；注释建议将来按窗口模式决定 |
| `FixFlatFilesTilesetLoading=0` | 0 | 让本地文件优先于内置地砖加载的临时 workaround |
| `EnableMusic=0` | 0 | 是否启用音乐 |
| `LoadUnitsFromWorldEditData=0` | 0 | 开启后可能从地图编辑器数据而非地图脚本加载单位，未经充分测试，建议保持关闭 |
| `CrashOnIncompatible132Features=0` | 0 | 目前无效果 |
| `InputHotkeyMode=1` | 1 | `0`=使用地图编辑器/单位的快捷键；`1`=强制 QWER/ASDF/ZXCV 网格 |
| `ParseReignOfChaosBetaModelsInstead=0` | 0 | 让模型加载器接受 RoC Beta 资产；仅影响 MDX 解析，不影响 BLP0，普通用户不要开启 |

完整字段清单见 [ini 字段大全](../reference/ini-reference.md)。

## 与其他段的关系

- `[DataSources]` 决定资产从哪来，见 [配置 DataSources](configure-data-sources.md)
- `[GamingNetwork] Server` 指向大厅服务器
- `[Map] FilePath` 可指定默认地图

## See also

- Tutorial → [选择 War3 版本](../getting-started/choosing-a-version.md)
- How-to → [配置 DataSources](configure-data-sources.md)
- Reference → [ini 字段大全](../reference/ini-reference.md)
- Explanation → [架构总览](../explanation/architecture.md)
