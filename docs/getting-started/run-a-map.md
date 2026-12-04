---
title: 加载测试地图
last_updated: 2026-12-04
status: complete
---

# 加载测试地图

**目标**：以窗口模式自动加载一张 `.w3x` 地图，便于反复调试。

## 命令

```bash
./gradlew desktop:runGame -Pargs="-loadfile WorldEditTestMap.w3x -window"
```

Windows 下用 `gradlew.bat` 替换 `./gradlew`。

## 参数说明

- `-loadfile <路径>` — 启动时加载的地图（`.w3x` / `.w3m`）或 `.toc` FDF 测试文件
- `-window` — 窗口模式（默认全屏）
- `-nolog` — 不把 stdout/stderr 重定向到 `Logs/`，便于实时看日志
- `-ini <路径>` — 指定 ini 文件（默认是工作目录下的 `warsmash.ini`）

参数全集见 [CLI 参数](../reference/cli-arguments.md)。

## Windows 快捷方式

根目录的 `welaunch.bat` 等价于：

```bat
gradlew.bat desktop:runGame -Pargs="%*"
```

可以直接双击带参数启动，例如把 `-loadfile WorldEditTestMap.w3x -window` 作为命令行参数传入。

## 加载流程

`DesktopLauncher` 根据 `-loadfile` 的扩展名分流：

- `.toc` → `WarsmashGdxFDFTestRenderScreen`（FDF UI 测试）
- 其他（`.w3x` / `.w3m`）→ 进入 `WarsmashGdxMenuScreen`，再调用 `startMap()` 加载地图

详见 [架构总览](../explanation/architecture.md)。

## 调试建议

- 用 `-nolog` 让错误直接输出到控制台
- 地图加载失败先检查资产配置，见 [排查资产缺失](../how-to/troubleshoot-assets.md)
- 也可在 ini 的 `[Map]` 段用 `FilePath` 指定默认地图（示例见 `core/assets/warsmashRF.ini`）

## See also

- Tutorial → [快速开始](quickstart.md)
- How-to → [排查资产缺失](../how-to/troubleshoot-assets.md)
- Reference → [CLI 参数](../reference/cli-arguments.md)
- Explanation → [架构总览](../explanation/architecture.md)
