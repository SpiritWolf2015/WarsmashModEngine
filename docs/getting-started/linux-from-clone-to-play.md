---
title: 在 Linux 上从克隆到启动
last_updated: 2026-12-20
status: complete
---

# 在 Linux 上从克隆到启动

**目标**：在一台 Linux 机器（含 Debian 13 XFCE 虚拟机）上，从克隆仓库开始，编译、配置正版 War3 资产目录，最后启动客户端与联机服务器。通用口径见 [快速开始](quickstart.md)，本文聚焦 Linux 专属差异；以下以克隆路径 `/srv/WarsmashModEngine` 与 1.27a 资产目录 `/root/Public/war3-1.27a` 为例，实际使用时替换成你的绝对路径。

## 1. 前置条件

- **JDK 25**（推荐 Eclipse Temurin JDK 25），`JAVA_HOME` 指向它；若要构建 native 产物线，另需匹配 JDK 25 的 GraalVM CE 25.x 与 gcc/glibc
- Gradle 9.3.0 wrapper（仓库自带，无需单独安装）
- **Python 3**：Debian 13 只有 `python3`，没有 `python` 别名；一站式脚本只用标准库
- Git、根目录 `jars/`（随仓库提供，缺少会导致编译失败）
- **X11 图形会话**：Linux 侧只支持 X11（Xorg 会话，或 Wayland 会话里由 XWayland 提供的 X11 display），没有原生 Wayland 支持；`DISPLAY` / `XAUTHORITY` 需由会话正确给出，ssh 内跑 X 程序常见 `export XAUTHORITY=/var/run/lightdm/root/:0`。详见 [构建与测试](../development/build-and-test.md) 的「Linux 图形会话（X11 / Wayland）」
- 正版《魔兽争霸 III》资产（支持 1.22–1.32.10；CASC 仅 1.32.10+，1.33+ 模型不支持）

## 2. 克隆与自检

```bash
git clone https://github.com/Retera/WarsmashModEngine.git
cd WarsmashModEngine
ls jars/
python3 tools/warsmash.py doctor
```

`doctor` 只读自检 JDK 25、Gradle wrapper、`jars/` 与资产 ini，并如实报出 `[DataSources]` 中不存在的路径，不修改任何配置。正常 `git clone` 得到的 `gradlew` 已是 LF 行尾且可执行。

## 3. 编译

```bash
python3 tools/warsmash.py build --full     # 隔离的 VM 可用 --full；默认 --lite 低影响
# 或 ./gradlew build
```

要产出**不带 JRE** 的 native 单可执行文件（Linux 上完整可玩的路径）：

```bash
python3 tools/warsmash.py native --full
```

产物在 `desktop/build/native/nativeCompile/warsmash`。`--diagnostics` 可显式开启 `--diagnostics-mode` 诊断报告用于构建后处理；默认构建不启用（Debian 13 VM 上默认开启会拖死 native-image 编译阶段）。构建成功后脚本自动解析诊断报告与命令行记录，报告缺失时给出英文 WARN / SKIP 且不阻断。

## 4. 设置 War3 游戏目录与 ini

仓库自带的 `core/assets/warsmash.ini` 里 `[DataSources]` 是 Windows 路径，Linux 上无效。新建一份 Linux ini（可放在仓库根或任意绝对路径），**所有路径用正斜杠与绝对路径**，且必须包含仓库根 `resources`（提供补丁无关的必需资产）。以 1.27a 为例：

```ini
[DataSources]
Count=8
Type00=MPQ
Path00="/root/Public/war3-1.27a/war3.mpq"
Type01=MPQ
Path01="/root/Public/war3-1.27a/War3Patch.mpq"
Type02=MPQ
Path02="/root/Public/war3-1.27a/War3x.mpq"
Type03=MPQ
Path03="/root/Public/war3-1.27a/War3xLocal.mpq"
Type04=Folder
Path04="/srv/WarsmashModEngine/resources"
Type05=Folder
Path05="/root/Public/war3-1.27a/Maps"
Type06=Folder
Path06="/srv/WarsmashModEngine/core/assets"
Type07=Folder
Path07="/root/Public/war3-1.27a/"

[GamingNetwork]
Server=127.0.0.1

[Emulator]
MaxPlayers=16
GameVersion=1
```

要点：

- `MaxPlayers`：1.22–1.28 用 `16`，1.29 及以后用 `28`；`GameVersion=1` 为 TFT
- `[GamingNetwork] Server`：默认是 `warsmash.net`；本地联机改成 `127.0.0.1`（客户端在宿主机时填 VM 的 host-only IP）
- `run` 的工作目录是 `core/assets`，而 `run-native` / `play` 以产物目录为工作目录，故 ini 内 `[DataSources]` 一律写绝对路径，命令行 `--ini` 也传绝对路径
- 完整字段见 [ini 字段大全](../reference/ini-reference.md)，更多资产配置示例见 [准备游戏资产与 ini](setup-assets.md) 与 [配置数据源](../how-to/configure-data-sources.md)

## 5. 启动客户端

HotSpot 路径（若 `JAVA_HOME` 指向 GraalVM CE，其 `libjawt.so` 缺 `SUNWprivate_1.1` 版本符号，需把仓库的 stub 加入 `LD_LIBRARY_PATH`；换成 libjawt 匹配的 JDK 则不需要）：

```bash
cd /srv/WarsmashModEngine
LD_LIBRARY_PATH=/srv/WarsmashModEngine/native-run-lib:$LD_LIBRARY_PATH \
  python3 tools/warsmash.py run --window --nolog --ini /srv/WarsmashModEngine/warsmash-linux.ini
```

native 路径（推荐完整可玩，脚本自动补齐 stub、`DISPLAY` / `XAUTHORITY`）：

```bash
python3 tools/warsmash.py run-native --window --nolog --ini /srv/WarsmashModEngine/warsmash-linux.ini
```

自动玩一局自测（断言日志无异常且地图加载标记出现，日志与截图落 `--out`）：

```bash
python3 tools/warsmash.py play --mode native \
  --ini /srv/WarsmashModEngine/warsmash-linux.ini \
  --loadfile "/root/Public/war3-1.27a/Maps/FrozenThrone/(4)LostTemple.w3x" \
  --display :0 --out /tmp/autoplay --wait 60 --steps 30
```

## 6. 联机：大厅、对局服务器与客户端

三者的关系要先分清，详见 [运行联机服务器](../how-to/run-server.md)：

| 角色 | 命令 / 机制 | 端口 |
|---|---|---|
| 大厅服务器 | `python3 tools/warsmash.py lobby`（转发 `server:runLobby`，主类 `GamingNetworkServerMain`） | TCP 6119 |
| 对局/战斗服务器 | 房主点「开始游戏」时由大厅**自动内嵌创建** `WarsmashServer`（`HostedGame.onStartGame()`，并按会话令牌映射槽位） | 动态 UDP 端口，由大厅下发 |
| 独立旧式对局服务器 | `./gradlew server:run` 或 `python3 tools/warsmash.py server` | UDP 6115，stdin 输 `start` |

大厅开房时会自动起对局服务器并把 `host_ip_address` / `host_udp_port` / `your_server_player_slot` 下发给客户端，因此**不需要**单独启动 `server:run`；那个独立服务器预置 `1337001/1337002` 令牌，与大厅下发的令牌不共用。

完整联机流程：

```bash
# 终端 1：大厅（进度条停在 91% 是前台 JavaExec 正常运行，不是卡住）
python3 tools/warsmash.py lobby

# 终端 2：客户端（ini 的 [GamingNetwork] Server 已指向 127.0.0.1）
python3 tools/warsmash.py run-native --window --nolog --ini /srv/WarsmashModEngine/warsmash-linux.ini
```

在 UI 里：菜单 → Battle.net → 新建账号/登录 → 自定义游戏 → 创建游戏（选地图）→ 开始游戏；地图由房主分片上传、加入者从大厅下载。要验证联机，再开一个客户端用另一账号加入同一房间。自动化断言可用联机入口场景：

```bash
python3 tools/warsmash.py play --scenario lobby --mode native --window --nolog \
  --ini /srv/WarsmashModEngine/warsmash-linux.ini --display :0 \
  --out /tmp/autoplay-lobby --wait 60 --steps 10
```

它会点击 Battle.net 入口，断言日志无 `NoClassDefFoundError` / `Exception in thread` 且 TCP 6119 建立连接；无 X11 自动化工具时英文 WARN / SKIP，不伪装通过。

## 常见问题

**`python: command not found`** — Debian 13 只有 `python3`，所有命令用 `python3 tools/warsmash.py ...`。

**`FileNotFoundException: warsmash-linux.ini`** — `run` 的 `-ini` 相对工作目录 `core/assets` 解析；Linux ini 放仓库根时必须传绝对路径。

**`NoClassDefFoundError: java/awt/GraphicsEnvironment` 或 `io.netty.buffer.ByteBufAllocator`** — 属 native 元数据缺口，仓库已版本化 Linux AWT/X11 条目与 Netty `excludedModules` 排除项；若自行同步或覆盖过 `reachability-metadata.json` / `desktop/build.gradle`，用 `python3 tools/warsmash.py native --full` 重建。

**协议版本不匹配 / 连接被拒绝** — 客户端与服务器必须同版本部署；用户库 `users.db` 为 Gson JSON 数组，旧 XStream XML 会让大厅拒绝启动。

**Wayland 会话黑屏或起不来** — 纯 Wayland 无 X11 display 时不支持；带 XWayland 的会话可作为 X11 客户端运行，但项目无实测记录，不声称支持。

**大厅下发的对局地址连不上** — `getLocalHost()` 遍历非 loopback 网卡取最后一个地址，VM 上可能选中 NAT / docker0 地址；同一 VM 内客户端通常可达，宿主机客户端建议用 host-only 网卡地址。

## See also

- Tutorial → [快速开始](quickstart.md)
- How-to → [使用一站式运维脚本](../how-to/use-ops-script.md)
- Reference → [CLI 参数](../reference/cli-arguments.md)
- Explanation → [确定性与跨平台一致性](../explanation/determinism-and-platforms.md)
