# 服务器 Native Image 可达性元数据

本目录是服务器两个具名 binary（`gameServer` / `lobbyServer`）共用的**版本化**配置目录，由
`server/build.gradle` 的 `configurationFileDirectories` 显式引用；构建参数在 `graalvmNative.binaries.all`
与 `native-image.properties` 固化。单一权威为根目录 `CODEBUDDY.md` 的「GraalVM Native Image AOT 产物」小节。

## 文件

- `reachability-metadata.json`：统一格式，登记 Netty channel 构造、Protobuf 生成消息、Gson 注册类型与大厅用户持久化类型，以及 `META-INF/services`、log4j2 插件与配置资源
- `reflect-config.json` / `resource-config.json`：经典格式，与统一格式互为补充
- `jni-config.json` / `proxy-config.json`：服务器路径当前无 JNI 与动态代理目标，保留空清单供 tracing agent 合并补齐
- `native-image.properties`：`--no-fallback` 与字符集参数

## 服务器路径采集标记

`game-server`（对局服务器 `WarsmashServer`，UDP 6115）、`lobby`（大厅服务器 `GamingNetworkServerMain`，TCP 6119）、
`networking`（联机消息编解码）、`save`（大厅用户持久化）。`graalvmNative.agent` 的 `metadataCopy` 绑定
`run` 与 `runLobby` 两个任务，采集输出经 `config-merge-dir` 合并进本目录（`mergeWithExisting = true`）。

## 维护流程

1. `./gradlew :server:run -Pagent=standard` 与 `./gradlew :server:runLobby -Pagent=standard` 覆盖两条服务器路径，产物在 `server/build/native/agent-output/`
2. `server:metadataCopy` 的 `config-merge-dir` 合并结果写入本目录
3. 用 `--no-fallback` 的封闭世界冒烟验证逐项核对反射缺口；新增字段 / 类型可能需同步元数据
4. `tools/checks/check_native_image_config.py` 校验接线与清单完整性

本目录不使用 `-H:Preserve=all`，也不引入依赖 GraalVM 内部 API 的第三方 Feature（helper-free）。

## 与 reachability metadata repository 的关系

`metadataRepository` 1.0.24 对 Netty 4.2.21 只有旧版条目，Native Build Tools 会据此对 netty jar 加 `--exclude-config`，排除 Netty 官方自带的运行时初始化与反射配置，实测会让 `io.netty.buffer.ByteBufAllocator` 初始化失败。因此 `server/build.gradle` 的 `metadataRepository` 用 `excludedModules` 排除 `netty-common` / `netty-buffer` / `netty-transport` / `netty-resolver`，让 jar 内官方配置生效，其余依赖仍由 1.0.24 提供元数据。增删 Netty 依赖模块时需同步复核该排除清单。
