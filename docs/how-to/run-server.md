---
title: 运行联机服务器
last_updated: 2026-12-11
status: complete
---

# 运行联机服务器

**目标**：启动服务器进行联机对局。项目中有两套不同的服务器，先分清它们。

## 两套服务器

| 名称 | 主类 | 所在模块 | 用途 |
|---|---|---|---|
| 对局服务器 | `com.etheller.warsmash.networking.WarsmashServer` | `shared` | 游戏对局同步（回合 / 心跳），UDP 6115 |
| uberserver 大厅服务器 | `com.etheller.warsmash.networking.uberserver.GamingNetworkServerMain` | `server` | 大厅、账号、会话管理，TCP 6119 |

客户端侧大厅代码在 `core/.../networking/uberserver`，对局客户端在 `core/.../networking/WarsmashClient.java`。

v0.0.3 起两套服务器与客户端都走 Netty EventLoop（`NioDatagramChannel` / `NioServerSocketChannel` / `NioSocketChannel`）与 Protobuf 消息，**协议版本不匹配会拒绝连接**，因此客户端与服务器必须同版本部署。

## 启动对局服务器

```bash
python tools/warsmash.py server
```

`server` 子命令转发 `server:run`，其 `mainClass` 在 `server/build.gradle` 中设置为 `com.etheller.warsmash.networking.WarsmashServer`（类源码位于 `shared` 模块）。启动后绑定 UDP 6115，标准输入输入 `start` 可调用 `startGame()`；`--arg` 可重复追加启动 token。

## 大厅服务器

用一站式运维脚本启动（转发 `server:runLobby`，主类 `GamingNetworkServerMain`），不必直接调用 Gradle 任务：

```bash
python tools/warsmash.py lobby
```

`server` 模块的 `applicationName` 为 `warsmashgn`。大厅/账号服务器的会话与用户管理实现在该模块中；启动后绑定 TCP 6119 并等待连接关闭事件。`server:dist` 打包出的 fat jar 主类是对局服务器，若要从中启动大厅需显式指定 `GamingNetworkServerMain`，日常运行统一走上面的脚本入口。

## 容器启动

容器入口是并列的 headless 路径，不替代上述本机命令。基础镜像为 Debian 13，builder 用开源 Eclipse Temurin 25 JDK 与 GraalVM CE 25 产出两个服务器 native 可执行文件，runtime 镜像不含 JRE；编译/校验命令见 [构建与测试](../development/build-and-test.md)。Docker 配置集中在 `tools/docker/`：`Dockerfile`、`docker-compose.yml` 与 `Dockerfile.dockerignore`，命令仍在仓库根目录执行。

```bash
docker build -f tools/docker/Dockerfile --target builder -t warsmash-builder .
docker build -f tools/docker/Dockerfile --target runtime -t warsmash-server .
docker compose -f tools/docker/docker-compose.yml run --rm server     # 对局服务器 WarsmashServer，UDP 6115
docker compose -f tools/docker/docker-compose.yml run --rm lobby      # 大厅服务器 GamingNetworkServerMain，TCP 6119
```

`server` 与 `lobby` 都基于 `runtime` 镜像的 native 可执行文件启动：`server` 运行 `warsmash-game-server`（`WarsmashServer`，端口映射 `6115:6115/udp`），`lobby` 运行 `warsmash-lobby-server`（`GamingNetworkServerMain`，端口映射 `6119:6119/tcp`）；镜像内不含 JRE、fat jar、源码与构建中间物，也不挂载 Gradle 缓存。可执行文件由 `nativeGameServerCompile` / `nativeLobbyServerCompile` 两个任务产出，带 `--no-fallback` 与 `-march=compatibility`，元数据版本化登记在 `server/src/main/resources/META-INF/native-image/warsmash-server/`。容器内不再提供 `./gradlew server:run` 开发入口，本机仍可用上述命令。客户端 ini 的 `[GamingNetwork] Server` 仍指向部署地址，容器不改变协议版本匹配要求。

**回退**：若封闭世界无法闭合或验收不达标，按 AOT 口径记录回退 JRE + fat jar 镜像为默认容器产物；`desktop:runtime`（jlink）与 `desktop:dist` 原样保留。

**标准输入**：`server` 服务保持 `stdin_open` 且不分配 TTY，交互终端输入 `start` 或用管道送入都能调用 `startGame()`，日志会出现 `sending finishedTurn`：

```bash
printf "start\n" | docker compose -f tools/docker/docker-compose.yml run --rm -T server
```

**资产与 ini**：正版 War3 资产不进镜像层，需要时用只读卷挂载并配正斜杠路径的临时 ini；`[DataSources]` 仍须包含仓库根 `resources`：

```bash
docker compose -f tools/docker/docker-compose.yml run --rm \
  -v /path/to/war3:/opt/war3:ro \
  -v /path/to/my.ini:/opt/warsmash.ini:ro \
  server
```

**headless 边界**：容器不提供图形显示栈与画面转发，只覆盖编译、测试、仓库门禁与服务器运行；游戏客户端仍需本机图形环境。

## 客户端配置

ini 的 `[GamingNetwork]` 段指定大厅服务器地址：

```ini
[GamingNetwork]
Server=warsmash.net
```

改成你的服务器地址即可。

## 同步机制

多人游戏同步走 `WarsmashServer` 的回合 / 心跳机制（20 Hz barrier、`MAGIC_DELAY_OFFSET=4`、3 秒心跳、可靠有序重传），这些锁步业务语义在 Netty 迁移后保留在业务层与有序层 handler 中。消息定义见 `shared/proto/`，编解码由 Netty pipeline 完成。详见 [帧同步实现](../explanation/lockstep-simulation.md)、[网络架构](../explanation/networking.md) 与 [网络消息协议](../reference/network-protocol.md)。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [构建发布版镜像](build-release.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [网络架构](../explanation/networking.md)
- Reference → [网络消息协议](../reference/network-protocol.md)
