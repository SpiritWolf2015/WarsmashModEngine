# Tasks

## 1. 规范文本与项目上下文

- [x] 1.1 **仅新增** `CODEBUDDY.md` 的「GraalVM Native Image AOT 产物」小节（第三类产物、去 JRE、native 产物不具备热更/APM 的产物属性、三平台构建、元数据维护、回退口径），在 `openspec/config.yaml` 的 context / rules 追加 AOT 约束，新增 ADR 记录许可复核；**不改**「Java 源码与架构原则」「注意事项」既有表述、`java-hotswap-shape` 主规格 Purpose、ADR 0002 修订段与任何既有 15 项门禁脚本 / CI 检查步骤；验证 `git diff` 不含上述冻结文件、`python tools/checks/check_encoding.py`、`python tools/checks/check_doc_links.py`、`python tools/checks/check_subagent_workflow.py` 通过
- [x] 1.2 更新 `docs/development/build-and-test.md`（native 任务与平台要求）、`contributing.md`（检查清单与 CI 分层）、`code-style.md`（AOT 友好形态说明）、`roadmap.md`（AOT 条目）与许可登记文件；验证 `python tools/checks/check_doc_links.py`、`python tools/checks/check_encoding.py` 通过且描述与 `CODEBUDDY.md` 无冲突

## 2. 构建接线与依赖版本线

- [ ] 2.1 在 `desktop/build.gradle` 接入 `org.graalvm.buildtools.native` 最新稳定 1.1.x，在根 `build.gradle` 登记 GraalVM 25.x / Native Build Tools / LWJGL 3.3.3+ 最新 3.3.x / `reachabilityMetadataVersion` 1.0.24 版本常量并显式覆盖 LibGDX 默认 LWJGL（LibGDX 反射由 `graalvmNative.agent` 与版本化元数据覆盖，不再依赖 `gdx-svmhelper`，详见 `remove-gdx-svmhelper`）；`./gradlew nativeCompile` 用 `-H:Preserve=all --no-fallback` 跑通首版 spike（能启动、能出 OpenGL 3.3 画面、能出声、能加载 `.w3x`，用本机 1.27a 资产与临时 ini）；验证 `./gradlew build` 与 `python tools/checks/check_encoding.py` 通过
- [x] 2.2 固化构建参数（`--no-fallback`、`-O3`、`-H:+AddAllCharsets`、按平台 `.*\.(so|dll|dylib)`、`--initialize-at-run-time` 清单），把 `jars/*.jar` 显式纳入 native-image classpath 并把 `resources/Icon*.png` 与 log4j2 配置纳入 resources；验证 `./gradlew nativeCompile --dry-run` 或实际构建列出参数、`python tools/checks/check_encoding.py` 通过、`desktop:runtime` 与 `desktop:dist` 仍可产出

## 3. 元数据与运行形态适配

- [x] 3.1 用 tracing agent 覆盖菜单 / 加载地图 / 联机 / 存档路径，`config-merge-dir` 合并后落版本化 `META-INF/native-image/...` 配置：`BLPReaderSpi` / `BLPWriterSpi` 与 `META-INF/services`、Gson 注册类型、JNI / 动态代理、资源清单；逐项收缩 `-H:Preserve`；验证 `--no-fallback` 的 native 冒烟测试仍通过、`python tools/checks/check_encoding.py` 通过
- [x] 3.2 为 `WarsmashConstants` 等 ini / `java.io.tmpdir` 驱动的类指定 `--initialize-at-run-time`，把 `SharedLibraryLoader` 路径改为随可执行文件分发原生库并在 `LwjglApplication` 初始化前设 `org.lwjgl.librarypath`；验证用两份不同 `[Emulator]` 值的 ini 启动得到对应行为、`GL.createCapabilities()` 在渲染线程成功、`./gradlew build` 与 `python tools/checks/check_java_hotswap_shape.py` 通过
- [x] 3.3 把 `InRAMUserManager` 的 XStream 用户持久化迁移到 Gson/Protobuf 并给出存档兼容或迁移说明，逐条核对 ANTLR 4.7 在 `graalvm-reachability-metadata` 的精确版本条目（必要时升级或显式注册）；验证 `server` 相关测试与 `./gradlew build` 通过、`python tools/checks/check_proto.py`、`python tools/checks/check_protocol.py` 通过

## 4. 机械门禁与真红验证

- [x] 4.1 新增 `tools/checks/check_native_image_config.py`：`run(root) -> (errors, notes)`，校验权威文本与引用、`nativeCompile` 接线与 `--no-fallback`、依赖版本线、元数据与资源清单、CI 三平台 job 与显式步骤、Git 边界未被削弱、新增配置编码基线，并额外校验既有 15 项门禁脚本、`java-hotswap-shape` 主规格与 H1/H2/H3/H4 依据表述未被改动，内嵌每维度通过/失败自测；验证 `python tools/check_all.py` 自动发现为 16 项且 `[PASS] check_native_image_config`、`python tools/checks/check_script_conventions.py` 通过
- [x] 4.2 做真红注入：临时删一个元数据模式、去掉 `--no-fallback`、断开一个 CI native job 或削弱 deny 条目，运行 `python tools/check_all.py` 确认 `[FAIL] check_native_image_config` 且英文诊断点名缺失项，恢复后确认检查数与被检项数值不变；验证 `git status --porcelain` 无注入残留

## 5. CI 与验收

- [x] 5.1 在 `.github/workflows/ci.yml` 新增 Windows / Linux（及 macOS）native 构建 job（各用匹配 runner 与 C 工具链），`conventions` job 增加显式 `Run native image config gate` 步骤并保留 `fetch-depth: 0` 说明注释；验证 YAML 可解析、`check_encoding` 通过，且 `verify-windows` job 经 `check_all.py` 自动覆盖同一脚本
- [x] 5.2 按 CI 顺序复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`，验证全绿且 `git status --porcelain` 无意外未跟踪产物
- [ ] 5.3 直接实测 native 与 HotSpot 的帧时间与 20 Hz 步进稳定性（只报实测曲线与相对结论、不设数值阈值、不虚构通过结论），并用本机 1.27a 资产 + 临时 ini 复现「启动 / OpenGL 3.3 / 音频 / 加载地图」冒烟；开源工具链无 PGO 与 GraalNN / ML 静态 profile 推断，CE 下 `-O3`≡`-O2`，优化旋钮只用 Serial GC 堆调优与 `-march=native`；验证有可观察的输出与明确结论，不达标时记录回退到 jlink 为默认产物
- [x] 5.4 对照两份 delta spec 逐条复现场景：无 JRE 启动、fallback 拒绝、既有产物保留、元数据真红/自测、ini 常量与外部资产、OpenGL 能力与原生库、三平台 CI 与显式步骤、依赖版本线与许可复核、冒烟与性能回退，并显式复现「H1 一文件一主体、H1/H2/H3/H4、2000/200 有效行红线与既有 15 项门禁脚本 / CI 检查步骤完全未改动」；验证每个场景有对应检查或可观察输出

## Workflow follow-up

- 归档前确认 `openspec/specs/` 已反映最终规范；`native-image-distribution` 为新增 capability，`build-toolchain` 的 delta 为 ADDED 且需保留其 7 条原有 requirement 与全部场景；`java-hotswap-shape` 主规格按用户要求冻结、无 delta。
- `subagent-workflow` 尚有一个针对 `repository-checks` 的活动 MODIFIED delta；建议先归档它，再由后续独立变更同步 `repository-checks` 的覆盖清单到 16 项，避免同 requirement 的 delta 冲突。
- native 产物不具备热更 / attach 诊断 / javaagent APM，仅作为产物属性在新增 AOT 权威小节与运维说明中如实标注；本项目 Java 源码仍严格符合 JVM 热更规范、一个 `.java` 只允许声明一个语法主体，现有规范与全部 CI 检查保持不变，不把产物属性写成规范退役。
