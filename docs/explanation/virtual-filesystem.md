---
title: 虚拟文件系统
last_updated: 2026-12-04
status: complete
---

# 虚拟文件系统

## 为什么需要它

War3 在 2017–2019 年间多次重构安装目录结构：旧版是 MPQ 归档，新版是 CASC 存储与 `w3mod` 子目录，中间还有手动解包的文件夹。自动检测安装位置已不可靠。Warsmash 的答案是把"去哪找文件"完全交给用户，用 ini 描述一个按优先级叠加的虚拟文件系统。

## 核心抽象

`core/src/com/etheller/warsmash/datasources/` 下：

| 类型 | 职责 |
|---|---|
| `DataSource` | 数据源接口：按路径查找文件 |
| `DataSourceDescriptor` | 描述如何从配置构造数据源 |
| `MpqDataSource` / `MpqDataSourceDescriptor` | MPQ 归档 |
| `CascDataSource` / `CascDataSourceDescriptor` | CASC 存储 |
| `FolderDataSource` / `FolderDataSourceDescriptor` | 普通文件夹 |
| `SubdirDataSource` | 把某个子目录映射为独立视图 |
| `CompoundDataSource` / `CompoundDataSourceDescriptor` | 多个数据源的组合 |

## 叠加语义

`[DataSources]` 中的 `Count` 与编号 `00..N-1` 定义了一组有序数据源。解析任意路径时，从编号小的源开始查找，**先命中者生效**。这带来两个直接后果：

1. 本地文件夹若放在 MPQ 之前，就能覆盖归档中的同名文件。
2. 每个配置都必须包含 `../../resources`——它提供补丁无关的必需自定义资产（UI、脚本等），无论使用哪个 War3 版本。

## CASC 与前缀

CASC 数据源不是单个归档，而是一组 `w3mod` 子目录。`PrefixesNN` 用逗号列出要加载的前缀，例如：

```
war3.w3mod,war3.w3mod\_deprecated.w3mod,war3.w3mod\_locales\enus.w3mod
```

高清模型需追加 `war3.w3mod\_hd.w3mod` 与其语言目录。这在 ini 层就把"图形选项"表达为数据源选择，而不需要游戏运行时切换。

注意：CASC 解析器仅支持 1.32.10+。

## 装配过程

1. `DesktopLauncher.loadWarsmashIni()` 把 ini 读成 `DataTable`
2. `WarsmashConstants.loadConstants()` 读取 `[Emulator]`
3. 屏幕/查看器构造时，`DataSourceDescriptor` 根据 `[DataSources]` 生成实际的 `DataSource` 实例
4. 下游（单位数据、模型加载、纹理加载、地图加载）只面对统一的 `DataSource` 接口

## 设计权衡

- **优点**：一套 API 屏蔽 MPQ/CASC/文件夹差异；用户可自由组合补丁资产；本地覆盖归档变得简单。
- **代价**：配置负担转嫁给用户；路径必须手写且只能用正斜杠；版本不兼容时错误可能延迟到资源加载时才暴露。

配置步骤见 [配置 DataSources](../how-to/configure-data-sources.md)，字段全集见 [ini 字段大全](../reference/ini-reference.md)。

## See also

- Tutorial → [准备游戏资产与 ini](../getting-started/setup-assets.md)
- How-to → [配置 DataSources](../how-to/configure-data-sources.md)
- Reference → [ini 字段大全](../reference/ini-reference.md)
- Explanation → [架构总览](architecture.md)
