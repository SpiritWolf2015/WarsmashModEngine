---
title: CLI 参数
last_updated: 2026-12-19
status: complete
---

# CLI 参数

`DesktopLauncher` 支持的参数全集，解析逻辑在 `desktop/src/com/etheller/warsmash/desktop/DesktopLauncher.java` 的 `main()` 中。

## 参数表

| 参数 | 作用 | 实现位置 |
|---|---|---|
| `-window` | 窗口模式（默认 `config.fullscreen = true`） | `DesktopLauncher.java:69` |
| `-nolog` | 不把 stdout/stderr 重定向到 `Logs/` | `DesktopLauncher.java:72` |
| `-loadfile <路径>` | 启动时加载的地图或 `.toc` 测试文件 | `DesktopLauncher.java:75` |
| `-ini <路径>` | 指定 ini 文件（默认 `warsmash.ini`） | `DesktopLauncher.java:79` |

## 传入方式

参数通过 Gradle 的 `-Pargs` 属性传入，由 `desktop/build.gradle` 的 `args cmdargs.split()` 转给 Java 进程：

```bash
./gradlew desktop:runGame -Pargs="-loadfile WorldEditTestMap.w3x -window -ini my.ini"
```

Windows 根目录的 `welaunch.bat` 等价于：

```bat
gradlew.bat desktop:runGame -Pargs="%*"
```

`tools/warsmash.py` 提供相同能力的跨平台封装（完整用法见 [使用一站式运维脚本](../how-to/use-ops-script.md)）：

```bash
python tools/warsmash.py run --window --nolog --loadfile WorldEditTestMap.w3x --ini my.ini
```

脚本把 `-window -nolog -loadfile WorldEditTestMap.w3x -ini my.ini` 拼成**单个** `-Pargs=` 元素（Windows 下以列表形式传给 `gradlew.bat`，不经过 shell 解释），再由 `desktop/build.gradle` 的 `split()` 还原为 Java 参数；因此参数值不支持空格与 shell 元字符，路径统一用正斜杠。可用 `--dry-run` 只打印拼装结果。`run` / `viewer` 的 `--ini` 既可以是 `core/assets` 下的相对文件名，也可以是绝对路径；Debian 13 VM 的 Linux ini 常放在仓库根，此时**必须传绝对路径**，否则 `DesktopLauncher` 相对工作目录 `core/assets` 会报 `FileNotFoundException`。

`run-native` 直接启动 native 单可执行文件，参数以列表形式传给进程本身，不经 Gradle 属性拼装，因此不受上述 token 限制；`--ini` 相对 `core/assets` 解析或传绝对路径，绝对路径可避免以产物目录为工作目录时的相对路径歧义，ini 内 `[DataSources]` 也应写绝对路径。完整用法见 [运行 Native Image 二进制](../how-to/use-ops-script.md#运行-native-image-二进制) 与 [Linux 图形环境与绝对路径 ini](../how-to/use-ops-script.md#linux-图形环境与绝对路径-ini)。

## 默认行为

- 未指定 `-ini` 时，读取工作目录下的 `warsmash.ini`（`loadWarsmashIni()`）。
- 未指定 `-loadfile` 时，进入菜单屏幕等待用户操作。
- 未指定 `-nolog` 时，创建 `Logs/` 并生成 `<时间戳>.out.log` 与 `<时间戳>.err.log`。
- 渲染目标为 OpenGL 3.3，默认全屏、分辨率等于桌面显示模式。

## `-loadfile` 的分流

`DesktopLauncher` 按扩展名决定进入哪个屏幕：

- `.toc` → `WarsmashGdxFDFTestRenderScreen`（FDF UI 测试）
- 其他 → `WarsmashGdxMenuScreen`，随后调用 `startMap()` 加载地图

## 其他运行任务

| 任务 | 入口类 |
|---|---|
| `desktop:runGame` | `com.etheller.warsmash.desktop.DesktopLauncher` |
| `desktop:runViewer` | `com.etheller.warsmash.desktop.editor.mdx.MdxEditorMain` |
| `desktop:debug` | `DesktopLauncher`（调试模式，`debug = true`） |

## See also

- Tutorial → [加载测试地图](../getting-started/run-a-map.md)
- How-to → [使用 MDX 模型查看器](../how-to/use-model-viewer.md)
- Reference → [ini 字段大全](ini-reference.md)
- Explanation → [架构总览](../explanation/architecture.md)
