# Proposal

## Why

`graalvm-native-image` 的 5.3 验收被 `--pgo-instrument` / `--pgo` 卡死：本机 GraalVM CE 25.6.5.1 实测报 `Unrecognized option '--pgo-instrument'`，而 PGO（连同 GraalNN / ML 静态 profile 推断与 G1 GC）只存在于闭源的 Oracle GraalVM；GraalVM CE、Mandrel、Liberica NIK 三个开源发行版均不含该能力。用户已明确排除 Oracle GraalVM（非开源工具），并拍板「峰值吞吐不是硬指标」，因此需要把不可达的 PGO 参数从验收硬条件中移除，改为开源工具链内可直接执行的实测对比，让验收闭环与默认产物结论有可观察依据。

## What Changes

- 把 `Acceptance and rollback` 的验收条件从「profile-guided builds 显示可接受的帧时间与 20 Hz 步进稳定性」改为「直接实测 native 与 HotSpot 的帧时间与 20 Hz 步进稳定性对比」；`Performance regression` 场景不再以 PGO 比较为 WHEN。
- 新增 `native-image-measured-acceptance` capability，固化实测口径：只报告实测曲线与相对结论、不设数值阈值、不虚构通过结论；回退判据为无可观察输出或相对结论劣于 HotSpot 时保留 jlink 为默认产物。
- 同步修订权威文本与活动 change 四件套：`tasks.md` 5.3、`design.md` D8 与风险项、`proposal.md` 的验收与回退、`CODEBUDDY.md` AOT 小节、`docs/development/build-and-test.md`、`docs/development/roadmap.md`、`docs/explanation/decisions/0003-graalvm-native-image.md`。
- 如实记录开源工具链事实：无 PGO、无 GraalNN / ML 静态 profile 推断、CE 下 `-O3` 与 `-O2` 等价；`-O3` 构建参数保留（第 16 项门禁静态校验），仅标注其不构成 PGO 平替。
- 优化旋钮限定为开源可达项：Serial GC 堆调优（`-Xms` / `-Xmn` / `-XX:MaximumHeapSizePercent` / `-H:MaxSurvivorSpaces`）与 `-march=native`；是否换 Liberica NIK 另案评估。
- **BREAKING**（仅规格文本层面）：验收报告不再要求 `--pgo-instrument` / `--pgo` 两阶段构建；不改任何 Java 源码、构建产物或运行语义。

## Capabilities

### New Capabilities

- `native-image-measured-acceptance`: 开源工具链下的 native 产物性能验收方式——直接实测帧时间与 20 Hz 步进稳定性、只报实测曲线与相对结论、不设数值阈值，以及与之配套的回退判据。

### Modified Capabilities

无。验收条件所在的 `native-image-distribution` 目前仅作为 `graalvm-native-image` 活动 change 的 ADDED delta 存在，主 `openspec/specs/` 下尚无该 capability；其文本修订由本 change 的 tasks 直接落到活动 delta，避免与活动 delta 产生同 capability 冲突，也不新增指向不存在主规格的 MODIFIED delta。

## Impact

- **规格与文档**：上列活动 delta、四件套、权威小节、docs 与 ADR 文本；`openspec/specs/native-image-awt-raster-jni/spec.md:78` 与 `openspec/specs/native-image-reflection-pool-metadata/spec.md:78` 的「Performance thresholds remain inherited」场景仍以「只报实测曲线与相对结论、措辞继承活动 delta 与权威 AOT 小节、数值阈值待人拍板」为口径，改口径后其 THEN 仍成立，仅 WHEN 中的 `--pgo-instrument` / `--pgo` 字样成为历史措辞，按项目惯例不回溯整改已归档文本，作为规格解锁后续项如实披露。
- **门禁**：`tools/checks/check_native_image_config.py` 不校验 PGO 字样，只校验「验收与回退口径」小节存在与 `desktop/build.gradle` 含 `'-O3'`（第 65 行）；因此不删 `-O3`、不改 BUILD_MARKERS 与内嵌自测，16 项检查数、8 维度与 `check_all.py` 自动发现机制不变。
- **构建与运行**：不改 `nativeCompile` 接线、`--no-fallback`、依赖版本线、元数据清单、三平台 CI job、`desktop:runtime` / `desktop:dist` 产物；`desktop:runtime`（jlink）仍为默认产物，ADR 0003 保持 `proposed`。
- **模拟逻辑与锁步确定性**：不触及 `CSimulation`、技能、行为、战斗、投射物、寻路与 JASS 触发器，不改 20 Hz 固定步长、随机数来源、渲染线程状态所有权与 `Gdx.app.postRunnable()` 回交。
- **War3 资产版本**：无影响，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）；`[DataSources]` 外部资产读取路径不变。
- **许可与 Git**：不引入新依赖、不改许可登记结论、不执行任何远端同步动作。
