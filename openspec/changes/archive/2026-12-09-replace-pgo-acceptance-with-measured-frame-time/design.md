# Design

## Context

见 proposal.md 的 Why。补充现状约束：

- `native-image-distribution` 是 `graalvm-native-image` 活动 change 的 ADDED delta，主 `openspec/specs/` 下尚无该 capability；其 `### Requirement: Acceptance and rollback` 明确要求 "after profile-guided builds show acceptable frame times and 20 Hz step stability relative to HotSpot"，`#### Scenario: Performance regression` 的 WHEN 也以 PGO 比较为前提。
- 同口径文本分布在 `tasks.md:28`（5.3）、`design.md:48`（D8）、`design.md:69`（无 JIT 峰值吞吐风险）、`proposal.md:18`、`CODEBUDDY.md:140`、`docs/development/build-and-test.md`、`docs/development/roadmap.md:96`、`docs/explanation/decisions/0003-graalvm-native-image.md:27`。
- 主规格 `openspec/specs/native-image-awt-raster-jni/spec.md:78` 与 `openspec/specs/native-image-reflection-pool-metadata/spec.md:78` 的「Performance thresholds remain inherited」场景，THEN 已是「只报实测曲线与相对结论、措辞继承活动 delta 与权威 AOT 小节、数值阈值列为待人拍板」；改口径后 THEN 仍成立，仅 WHEN 中的 `--pgo-instrument` / `--pgo` 成为历史措辞。
- `tools/checks/check_native_image_config.py:43` 只校验 `CODEBUDDY.md` 含「验收与回退口径」小节，`:65` 静态校验 `desktop/build.gradle` 含 `'-O3'`（optimization argument）；脚本不校验 PGO 字样，AUTHORITY_MARKERS / BUILD_MARKERS / 内嵌自测与 8 维度、16 项检查数、`check_all.py` 自动发现机制同属冻结面。
- 本机工具链为 GraalVM CE 25.6.5.1 + VS 2022 cl 19.44，实测 `native-image --pgo-instrument` 报 `Unrecognized option`；`nativeCompile` 带 `--no-fallback` 可成功产出无 JRE 可执行文件。
- 用户拍板（2026-12-09）：只用开源工具链、峰值吞吐不是硬指标、数值阈值按「只报实测曲线与相对结论」口径。

## Goals / Non-Goals

**Goals:**

- 让验收闭环不再依赖开源工具链中不存在的 PGO 参数，改为可直接执行的 native / HotSpot 帧时间与 20 Hz 步进稳定性实测对比。
- 把「开源工具链无 PGO / 无 GraalNN、CE 下 `-O3`≡`-O2`」作为事实写入规格与文档，避免后人再把不可达参数当阻塞项或把 `-O3` 误当 PGO 平替。
- 保持第 16 项门禁、既有 15 项门禁与 CI 检查步骤、`--no-fallback`、版本化元数据、三平台 native job、默认产物与 ADR 状态完全不变。

**Non-Goals:**

- 不引入 Oracle GraalVM、Mandrel、Liberica NIK、G1 GC、GraalNN / ML 静态 profile 推断或 Leyden AOT Cache；不为峰值吞吐换赛道。
- 不删 `desktop/build.gradle` 的 `'-O3'` 参数、不改 `check_native_image_config.py` 的 BUILD_MARKERS 与内嵌自测。
- 不回溯整改已完成 / 已归档 change 的 PGO 措辞与 `docs/development/build-and-test.md:44` 的失败分支措辞，按项目惯例只作为规格解锁后续项如实披露。
- 不设帧时间 / 20 Hz 步进稳定性的数值阈值，不虚构通过结论，不自动把 native 产物升为默认。
- 不改 Java 源码、20 Hz 固定步长、随机数来源、渲染线程状态所有权、每文件版权头与 War3 资产版本范围。

## Decisions

**D1 以「直接实测」替代「PGO 两阶段构建」作为验收手段。** 验收真正需要的是帧时间与 20 Hz 步进稳定性的可观察对比，PGO 只是原设计里取得该对比的构建参数；在开源工具链下直接对 native 与 HotSpot 跑同样的代表性负载、记录曲线与相对结论即可，不需要任何新工具或新依赖。依据：D8 的风险是「无 JIT 的峰值吞吐下降吃掉 50 ms 帧预算」，而用户明确峰值吞吐不是硬指标，故只需相对结论而非 PGO 优化后的绝对吞吐。备选：换 Oracle GraalVM 取得 PGO（闭源，用户否决）、继续保留 PGO 硬条件并永久判定验收不达标（阻塞项不消失）、用 `-O3` 冒充 PGO 平替（CE 下与 `-O2` 等价，事实错误，已否决）。

**D2 新增 `native-image-measured-acceptance` capability，而不是给不存在的 capability 写 MODIFIED delta。** 主 `openspec/specs/` 无 `native-image-distribution`，其验收条件只存在于 `graalvm-native-image` 活动 ADDED delta；新 change 若声明同名 ADDED 或 MODIFIED delta，会与活动 delta 产生同 capability 冲突或指向不存在的主规格。新增 capability 承载「怎么测」，活动 delta 的 `Acceptance and rollback` 继续承载「测完怎么判」，由 tasks 直接修订其文本。依据：项目既有「避免同 requirement 的活动 delta 冲突」与「规格解锁须人拍板后重走规格门」惯例。备选：把 requirement 硬塞进 `build-toolchain` 主规格（边界错位，已否决）、`skip_specs: true`（验收口径是 spec 级行为变更，不适用）。

**D3 数值阈值按「只报实测曲线与相对结论」口径，不设阈值。** 用户已拍板峰值吞吐非硬指标且选择该口径；主规格两个「Performance thresholds remain inherited」场景的 THEN 与本口径完全一致，无需改主 specs。依据：避免虚构数值通过结论，与各 fix-* change 的 3.3/3.4 口径一致；回退判据改为「无可观察输出或相对结论劣于 HotSpot 时保留 jlink 默认」。备选：设定明确帧时间上限与步进抖动数值（需要人给具体数值且把峰值吞吐重新变成硬指标，已否决）。

**D4 保留 `'-O3'` 参数，只改文档标注。** `check_native_image_config.py:65` 静态校验该参数存在，删除会触发第 16 项门禁 FAIL，并牵连 BUILD_MARKERS 与内嵌自测；而门禁脚本属于改动成本高的冻结面。保留参数、在文档写明「CE 下与 `-O2` 等价、不构成 PGO 平替」即可消除误解且门禁零改动。依据：门禁只做静态文本一致性检查，不判定优化级别实际效果。备选：删参数并同步改门禁（改动面扩散到 16 项检查数与 8 维度口径，已否决）。

**D5 优化旋钮限定为开源可达项。** Serial GC 堆调优（`-Xms` / `-Xmn` / `-XX:MaximumHeapSizePercent` / `-H:MaxSurvivorSpaces`）与 `-march=native` 只影响运行时堆策略与指令集选择，不涉及闭源发行版或编译期 profile，且与 20 Hz 帧预算的停顿来源直接相关。依据：官方 Serial GC 默认起始堆约 128 MB，已有社区实测显式 `-Xms` 可显著降低 GC 占比；是否换 Liberica NIK（Parallel GC / AWT 支持）另案评估。备选：引入 NIK `--gc=parallel` 作为本变更的一部分（收益温和却带来工具链与许可复核成本，已否决）、G1 / GraalNN / Leyden（闭源或非硬指标，已否决）。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | 新 capability 只定义「怎么测」，活动 delta 的 `Acceptance and rollback` 只定义「怎么判」，门禁与构建接线各自独立 |
| OCP | 是 | 以规格文本与场景扩展验收口径，不改 `check_all.py` 自动发现机制与任何门禁脚本 |
| LSP | 否 | 不引入类型层次或可替换实现 |
| DIP | 是 | 验收依赖可观察输出与权威文本口径，不假设具体 GraalVM 发行版或平台 |
| ISP | 是 | 新增 requirement 只约束验收方式与回退判据，不扩大到构建、元数据或 CI 契约 |
| LoD | 是 | 只与仓库内规格、任务、docs 与权威小节交互 |
| CARP | 是 | 复用既有实测口径、回退结论与门禁形态，不继承、不复制参考项目实现 |

以上原则**不放宽、不改写** Java 热更结构门禁（H1 一文件一主体与 H1/H2/H3/H4）、源码规模门禁、Java 格式门禁、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头；这些门禁脚本与 CI 检查步骤在本变更中一律冻结。本变更不触及 Java 源码，故可热更 Java 25 语法子集与 H1/H2/H3/H4 保持硬门禁不变；`--no-fallback`、版本化 reachability 元数据、三平台 native CI job、既有 15 项检查与 16 项检查数、8 维度、`check_all.py` 自动发现机制亦不变。无模拟语义与状态推进改动，随机数仍用 `simulation.getSeededRandom()`，游戏状态仍只在渲染线程访问，网络线程仍经 `Gdx.app.postRunnable()` 回交。

## Risks / Trade-offs

- [验收仍无法进入代表性对局] → 双路径阻断修复属 `fix-jass-set-hero-level-null-unit` 等前置 change；本变更的规格要求把缺失的可观察输出记为失败分支，不虚构数值与通过结论
- [活动 delta 与新 capability 语义重叠] → 由 D2 明确分工（怎么测 vs 怎么判），tasks 修订活动 delta 时只删 PGO 硬条件、不新增 requirement
- [主规格与已归档 change 残留 `--pgo-instrument` / `--pgo` 历史措辞] → 按项目惯例不回溯整改，列入 Open Questions 与验收报告如实披露，THEN 口径仍成立
- [`-O3` 被误读为性能增益] → D4 的文档标注 + 新 capability 的「PGO absence is documented」场景 + tasks 核对门禁 marker
- [文本改动触发第 16 项门禁或中文文档链接检查] → 保留 `'-O3'` 与「验收与回退口径」小节，apply 前跑 `python tools/check_all.py` 与 `openspec validate --strict`
- [规格解锁被误读为默认产物切换] → 新 capability 的「Promotion remains a separate decision」场景与 ADR 0003 `proposed` 状态共同兜底

## Migration Plan

无数据、API 或二进制迁移；仅规格与文档文本同口径修订。上线顺序：新 change 四件套通过规格门 → 按 tasks 修订活动 delta 与权威文本 → 运行第 16 项门禁与 `openspec validate --strict` → 在验收复测中按新口径产出实测曲线与相对结论 → 归档时把 `native-image-measured-acceptance` 同步进主 specs，并把 `native-image-distribution` 的最终 delta 一并同步。回滚只需还原文本，native 产物、jlink 与 fat jar 产物线、门禁与 CI 均不受影响；`desktop:runtime`（jlink）仍为默认产物。本变更不执行任何远端同步动作。

## Open Questions

- 代表性对局的具体采集方式（日志计时点、帧时间窗口长度与 20 Hz 步进抖动的呈现形式）可在验收复测阶段确定，不改变本规格的口径与任务拆分。
- 是否把工具链换成 Liberica NIK（Parallel GC 与 AWT / JavaFX 支持）留待独立变更评估，本变更不引入。
- 已完成 / 已归档 change 与主 specs 中 `--pgo-instrument` / `--pgo` 历史措辞是否回溯整改，属规格解锁后续项，按项目惯例本变更不动。
