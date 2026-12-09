# Native Image 可达性元数据

本目录是 `nativeCompile` 的**版本化**配置目录，由 `desktop/build.gradle` 的
`configurationFileDirectories` 显式引用；构建参数另在 `graalvmNative.binaries.main` 固化。
单一权威为根目录 `CODEBUDDY.md` 的「GraalVM Native Image AOT 产物」小节。

## 文件

- `reachability-metadata.json`：统一格式（GraalVM schema v1.2.0），`reflection` 数组与 `resources` 的 `glob` 列表；精确正则资源由 `resource-config.json` 与 `-H:IncludeResources` 提供
- `reflect-config.json` / `resource-config.json` / `jni-config.json` / `proxy-config.json`：经典格式，覆盖 `BLPReaderSpi` / `BLPWriterSpi` 与 `META-INF/services`、Gson 注册类型、JNI 与动态代理、`resources/Icon*.png` 与 log4j2 配置、按平台 `.*\.(so|dll|dylib)`
- `native-image.properties`：`--no-fallback` 等基础参数

## 四路径代表性采集标记

`menu`（菜单）、`map-loading`（加载地图）、`networking`（联机）、`save`（存档）。这四条路径各有独立的 tracing agent 采集输出，经 `config-merge-dir` 合并进本目录；`java.awt.Toolkit` 的 `getDefaultToolkit` JNI/反射条目、LibGDX 内部反射目标与 LWJGL JNI 条目均由采集补齐。

## 维护流程

1. `./gradlew -Pagent=standard desktop:runGame` 用 tracing agent 覆盖菜单 / 加载地图 / 联机 / 存档路径，产物在 `desktop/build/native/agent-output/`
2. `desktop:metadataCopy` 的 `config-merge-dir` 合并结果写入本目录（`mergeWithExisting = true`）
3. 用封闭世界冒烟验证（`--no-fallback` 在 GraalVM 25 已废弃无效果，仅作冻结参数保留），逐项收缩 `-H:Preserve`，删除冗余条目
4. 新增字段 / 类型可能需同步元数据；`tools/checks/check_native_image_config.py` 校验清单完整性

  Gson 的 `RuntimeTypeAdapterFactory.registerSubtype` 用 `.class` 字面量注册，静态分析可达；
  业务类型由 tracing agent 补齐，不在此手写枚举。`AbilityBuilderFile` 是例外：`AbilityBuilderParserUtil`
  直接以 `gson.fromJson(..., AbilityBuilderFile.class)` 解析 `abilityBehaviors` 配置，未登记无参构造器时
  Gson 回退到 `UnsafeAllocator` 并在 native 产物上抛 `unsafeAllocated` 诊断，故在
  `reachability-metadata.json` 与 `reflect-config.json` 精确登记该类型的构造器与字段。

## 依赖元数据核对

`org.antlr:antlr4:4.7` 在 `reachabilityMetadataVersion` 1.0.24 仓库的 `org.antlr` 条目中无精确版本（仅有 `antlr/3.5.2`、`antlr-runtime/3.5.2`、`antlr4-runtime/4.10`、`ST4/4.0.8`）；该依赖只用于 Gradle 构建期生成 `fdfparser` / `jassparser` 的静态 Java 源码，运行时不经 ANTLR 运行时反射，因此无需升级或显式注册。

`jni-config.json` 的 `com.sun.imageio.plugins.jpeg.JPEGImageReader` 条目覆盖 `initReaderIDs` 的 `GetMethodID` 回调；AWT 图像类（`java.awt.image.*` / `sun.awt.image.*` 与 `JPEGQTable` / `JPEGHuffmanTable`）以 `allDeclaredMethods` / `allDeclaredFields` 覆盖 `awt.dll` 的 `initIDs` 与 `ImagingLib` 的 JNI `GetFieldID` / `GetMethodID` 链，`reachability-metadata.json` 同时以 `jniAccessible` 精确登记 `Raster` / `SampleModel` 等字段。`server` 的 `InRAMUserManager` 已从 XStream 迁到 Gson，不再有运行期反射遍历字段的元数据需求。
