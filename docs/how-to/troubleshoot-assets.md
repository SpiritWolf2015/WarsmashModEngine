---
title: 排查资产缺失
last_updated: 2026-12-04
status: complete
---

# 排查资产缺失

按"症状 → 原因 → 修复"组织。先做通用检查，再看具体症状。

## 通用检查（按顺序）

1. **`resources` 文件夹是否在 `[DataSources]` 中** — 每个配置都必须包含它，相对工作目录是 `../../resources`。
2. **路径是否用了正斜杠 `/`** — Windows 上也必须如此。
3. **`MaxPlayers` 是否与版本匹配** — 1.22–1.28 用 `16`，1.29+ 用 `28`。
4. **ini 是否是被读取的那一个** — 默认读取工作目录 `core/assets/warsmash.ini`；用 `-ini` 可指定其他文件。
5. **看日志** — 首次启动会把 stdout/stderr 重定向到 `Logs/` 的时间戳文件；用 `-nolog` 直接看控制台。

## 症状：启动即崩溃，日志有 OpenGL 错误

渲染需要 OpenGL 3.3 及实例化绘制、动态阴影、线框扩展，绑定代码在 `DesktopLauncher.loadExtensions()`。显卡/驱动不支持时无法运行。

## 症状：黑屏，但没报错

- 检查 `[DataSources]` 是否真的指向了包含地图的资源（MPQ/CASC 路径是否正确）
- 确认地图文件存在，或用 `-loadfile` 明确指定
- 1.32+ 的 DDS 纹理曾因 BLP sRGB 修正被误用而显得极暗；该问题据报已修复，但仍值得比对

## 症状：模型不显示 / 模型是占位符

- 1.33+ 模型格式不受支持，无法解析
- 1.30/1.31 依赖手动解包的文件夹与特有的地砖文件夹名探测
- 检查 MDX 所在数据源是否在工作正确的前缀下

## 症状：单位没有语音，音效发闷

- 1.32+ 音频为 FLAC，运行时转 WAV 有损，音质会下降
- 1.32+ 音效数据表未完整支持，单位语音可能完全不加载（改用 1.29 资产可规避）

## 症状：Reforged 高清模型没出现

CASC 的 `Prefixes00` 需要追加：

```
war3.w3mod\_hd.w3mod,war3.w3mod\_hd.w3mod\_locales\enus.w3mod
```

详见 [准备游戏资产与 ini](../getting-started/setup-assets.md)。

## 症状：编译失败，找不到 jar

根目录缺少 `jars/` 目录。根 `build.gradle` 通过 `api files(fileTree(dir:'../jars', includes: ['*.jar']))` 引入本地依赖。

## 仍然无法解决

对照 [版本支持矩阵](../reference/supported-versions.md) 确认你的版本组合是否受支持；配置字段语义见 [ini 字段大全](../reference/ini-reference.md)。

## See also

- Tutorial → [选择 War3 版本](../getting-started/choosing-a-version.md)
- How-to → [配置 DataSources](configure-data-sources.md)
- Reference → [版本支持矩阵](../reference/supported-versions.md)
- Explanation → [虚拟文件系统](../explanation/virtual-filesystem.md)
