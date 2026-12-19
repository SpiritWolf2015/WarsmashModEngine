---
title: 快速开始
last_updated: 2026-12-19
status: complete
---

# 快速开始

本文带你从零编译并启动 Warsmash。仓库**不包含**《魔兽争霸 III》资源，因此"能跑起来"的前提是自行准备正版资产并配好 ini。

## 1. 前置条件

- **JDK 25**（推荐 Eclipse Temurin JDK 25），`JAVA_HOME` 必须指向它。
- Git
- Gradle 9.3.0 wrapper（仓库自带，无需单独安装）
- Python 3（仅用标准库，供 `tools/warsmash.py` 一站式运维脚本使用）
- 正版《魔兽争霸 III》资产

项目以 JDK 25 编译运行，源码限于**可热更 Java 25 语法子集**（单一权威见 `CODEBUDDY.md` 的「Java 源码与架构原则」小节，工具链口径见 [构建与测试](../development/build-and-test.md)）。

克隆后可先核对环境：

```bash
./gradlew --version                 # 应显示 Gradle 9.3.0 与 Launcher JVM 25
python tools/warsmash.py doctor     # 只读自检：JDK、wrapper、jars/、资产 ini
```

## 2. 获取源码

```bash
git clone https://github.com/Retera/WarsmashModEngine.git
cd WarsmashModEngine
```

确认仓库根目录存在 `jars/` 目录。根 `build.gradle` 通过 `api files(fileTree(dir:'../jars', includes: ['*.jar']))` 引入本地 jar，缺少 `jars/` 会导致编译失败。

## 3. 配置 ini

Gradle 的 `runGame` 任务把工作目录设为 `core/assets`，默认读取该目录下的 `warsmash.ini`。编辑它，把 `[DataSources]` 的路径指向你的 War3 安装。

最小可用配置（1.29 MPQ 示例）：

```ini
[DataSources]
Count=5
Type00=MPQ
Path00="C:/Games/Warcraft III/war3.mpq"
Type01=MPQ
Path01="C:/Games/Warcraft III/War3x.mpq"
Type02=MPQ
Path02="C:/Games/Warcraft III/War3xlocal.mpq"
Type03=Folder
Path03="../../resources"
Type04=Folder
Path04="."

[GamingNetwork]
Server=warsmash.net

[Emulator]
MaxPlayers=28
GameVersion=1
```

要点：

- 路径必须使用正斜杠 `/`，即使在 Windows 上也是如此。
- 必须包含 `../../resources`（相对工作目录 `core/assets`），它提供补丁无关的必需资产。
- 1.22–1.28 用 `MaxPlayers=16`，1.29+ 用 `28`。

完整说明见 [准备游戏资产与 ini](setup-assets.md)。

## 4. 启动

```bash
./gradlew desktop:runGame          # Linux / macOS
gradlew.bat desktop:runGame        # Windows
```

默认全屏。窗口模式、自动加载地图与指定 ini 通过 `-Pargs` 传入：

```bash
./gradlew desktop:runGame -Pargs="-window -loadfile WorldEditTestMap.w3x -ini my.ini"
```

参数全集见 [CLI 参数](../reference/cli-arguments.md)。也可以统一走一站式运维脚本，无需区分操作系统（完整用法见 [使用一站式运维脚本](../how-to/use-ops-script.md)）：

```bash
python tools/warsmash.py run --window
python tools/warsmash.py run --window --nolog --loadfile WorldEditTestMap.w3x --ini my.ini
```

## 5. 验证与下一步

- 出现菜单屏幕 → 启动成功
- 环境与资产配置自检 → `python tools/warsmash.py doctor`
- 编译全项目（默认低影响，不占满本机资源）→ `python tools/warsmash.py build`，详见 [构建与测试](../development/build-and-test.md)
- 加载地图测试 → [加载测试地图](run-a-map.md)
- 黑屏 / 找不到资源 → [排查资产缺失](../how-to/troubleshoot-assets.md)

## 常见问题

**编译失败，提示找不到 jar** — 检查根目录的 `jars/` 是否存在。

**编译报 Gradle / Java 版本相关错误** — 确认 `JAVA_HOME` 指向 JDK 25，并始终使用仓库自带的 `gradlew` / `gradlew.bat`（Gradle 9.3.0），不要换成系统全局 Gradle 或旧版 wrapper。

**启动即崩溃，日志中有 OpenGL 错误** — 渲染需要 OpenGL 3.3 与实例化绘制、动态阴影、线框扩展，绑定代码在 `DesktopLauncher.loadExtensions()`。

**看不到输出** — 首次启动会在工作目录创建 `Logs/` 并把 stdout/stderr 重定向到时间戳日志；用 `-nolog` 关闭重定向以直接查看控制台。

## See also

- Tutorial → [准备游戏资产与 ini](setup-assets.md)
- How-to → [构建发布版镜像](../how-to/build-release.md)
- Reference → [CLI 参数](../reference/cli-arguments.md)
- Explanation → [架构总览](../explanation/architecture.md)
