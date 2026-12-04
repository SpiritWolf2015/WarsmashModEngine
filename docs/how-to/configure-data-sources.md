---
title: 配置 DataSources
last_updated: 2026-12-04
status: complete
---

# 配置 DataSources

**目标**：把不同版本的 War3 资产叠加成虚拟文件系统。

## 步骤

1. 打开 `core/assets/warsmash.ini`（或用 `-ini` 指定其他文件）。
2. 在 `[DataSources]` 中设置 `Count` 为数据源数量。
3. 从 `Type00` / `Path00` 开始逐个定义，编号连续。
4. 把 `../../resources` 作为**其中一个** Folder 数据源加入。
5. 启动游戏验证。

## 可用类型

| `TypeNN` | 说明 | 实现 |
|---|---|---|
| `MPQ` | 单个 MPQ 归档 | `MpqDataSource` |
| `CASC` | CASC 存储目录 | `CascDataSource` |
| `Folder` | 普通文件夹 | `FolderDataSource` |

此外代码中还有 `SubdirDataSource`（子目录视图）与 `CompoundDataSource`（多源组合），通常由上层装配使用，不在 ini 中直接配置。

## 编号即优先级

数据源按编号顺序叠加，解析文件时**从新到旧**依次查找，先命中者生效。因此：

- 想让本地文件覆盖内置文件，把对应 Folder 放在 MPQ/CASC **之前**。
- `resources` 文件夹提供补丁无关的必需资产，不能省略。

## CASC 前缀

CASC 数据源用 `PrefixesNN` 指定要加载哪些 `w3mod` 子目录，逗号分隔：

```ini
Type00=CASC
Path00="C:/Program Files/Warcraft III"
Prefixes00=war3.w3mod,war3.w3mod\_deprecated.w3mod,war3.w3mod\_locales\enus.w3mod
```

高清模型：在末尾追加 `war3.w3mod\_hd.w3mod` 与 `war3.w3mod\_hd.w3mod\_locales\enus.w3mod`。详见 `core/assets/warsmashRF.ini`。

注意 CASC 解析器仅支持 1.32.10+。

## 各版本的配置片段

| 版本 | 数据源组合 |
|---|---|
| 1.22–1.28 | MPQ（4 个）+ `resources` + Maps 文件夹 + 安装根目录 |
| 1.29 | 同上，但移除 `War3Patch.mpq` |
| 1.30/1.31 | 手动解包的文件夹（`.mpq` / `.w3mod`）+ `resources` |
| 1.32.10+ | CASC + `Prefixes` + `resources` |

完整可复制示例见 [准备游戏资产与 ini](../getting-started/setup-assets.md)。

## 路径规则

- 一律使用正斜杠 `/`
- 相对路径以工作目录 `core/assets` 为基准
- Windows 绝对路径写成 `C:/Games/...`

## 排障

配置后仍加载失败，见 [排查资产缺失](troubleshoot-assets.md)。设计原理见 [虚拟文件系统](../explanation/virtual-filesystem.md)。

## See also

- Tutorial → [准备游戏资产与 ini](../getting-started/setup-assets.md)
- How-to → [排查资产缺失](troubleshoot-assets.md)
- Reference → [ini 字段大全](../reference/ini-reference.md)
- Explanation → [虚拟文件系统](../explanation/virtual-filesystem.md)
