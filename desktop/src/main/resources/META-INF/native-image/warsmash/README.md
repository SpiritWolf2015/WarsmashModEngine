# Native Image 可达性元数据

本目录是 `nativeCompile` 的**版本化**配置目录，由 `desktop/build.gradle` 的
`configurationFileDirectories` 显式引用；构建参数另在 `graalvmNative.binaries.main` 固化。
单一权威为根目录 `CODEBUDDY.md` 的「GraalVM Native Image AOT 产物」小节。

## 文件

- `reachability-metadata.json`：统一格式（GraalVM schema v1.2.0），`reflection` 数组与 `resources` 的 `glob` 列表；精确正则资源由 `resource-config.json` 与 `-H:IncludeResources` 提供
- `reflect-config.json` / `resource-config.json` / `jni-config.json` / `proxy-config.json`：经典格式，覆盖 `BLPReaderSpi` / `BLPWriterSpi` 与 `META-INF/services`、Gson 注册类型、JNI 与动态代理、`resources/Icon*.png` 与 log4j2 配置、按平台 `.*\.(so|dll|dylib)`
- `native-image.properties`：`--no-fallback` 等基础参数

## 维护流程

1. `./gradlew -Pagent=standard runGame` 用 tracing agent 覆盖菜单 / 加载地图 / 联机 / 存档路径，产物在 `desktop/build/native/agent-output/`
2. `metadataCopy` 的 `config-merge-dir` 合并结果写入本目录（`mergeWithExisting = true`）
3. 用 `--no-fallback` 的 native 冒烟测试验证，逐项收缩 `-H:Preserve`，删除冗余条目
4. 新增字段 / 类型可能需同步元数据；`tools/checks/check_native_image_config.py` 校验清单完整性

Gson 的 `RuntimeTypeAdapterFactory.registerSubtype` 用 `.class` 字面量注册，静态分析可达；
业务类型由 tracing agent 补齐，不在此手写枚举。
