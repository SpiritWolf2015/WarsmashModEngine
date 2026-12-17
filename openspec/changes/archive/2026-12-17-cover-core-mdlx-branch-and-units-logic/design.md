# Design

## Context

见 `proposal.md` 的 Why：`cover-jassparser-ast-remaining-logic` 归档后六模块含生成源码总行 18.18%（21554/118563）、总分支 12.26%（5850/47711），手写源码总行 16.76%（16119/96187）、总分支 11.34%（4394/38737）。`core` 含生成源码（无排除项）行 10.52%（8675/82441）、分支 6.43%（2199/34222）；`coverageMinimums` 对 core 为 8.8%，`COVERAGE_MIN` 为 5.2%，`changed-line-coverage-gate` 分母仍为 0/0 并 `SKIP`。

在 VM 的 `core/build/reports/jacoco/test/jacocoTestReport.xml` 上按包与 `sourcefile` 复核，四个候选包共 124 个纯 Java 文件、3674 行 / 5598 个分支未覆盖，无 `com.badlogic` / `org.lwjgl` / `java.awt` / `javax.swing` 导入：

| 包 | 文件 | 未覆盖行 | 未覆盖分支 |
| --- | --- | --- | --- |
| `com/hiveworkshop/rms/parsers/mdlx` | 63 | 1803 | 4370 |
| `com/etheller/warsmash/units` | 11 | 855 | 507 |
| `com/hiveworkshop/json` | 13 | 540 | 439 |
| `com/etheller/warsmash/util` | 37 | 476 | 282 |

按 `sourcefile` 复核主导洼地：`MdlxParticleEmitter2.java` 330 行 / 2286 分支、`MdlxGeoset.java` 330 行 / 466 分支、`MdlxLayer.java` 143 行 / 655 分支、`JSONObject.java` 379 行 / 328 分支、`StandardObjectData.java` 216 行、`DataTable.java` 192 行 / 149 分支、`WarcraftObject.java` 167 行 / 140 分支、`MdlxRibbonEmitter.java` 128 行、`HashedGameObject.java` 115 行 / 100 分支、`MdlxParticleEmitter.java` 105 行 / 240 分支、`Element.java` 96 行 / 80 分支。`core/test/` 已有 `MdlxBlockBinaryRoundTripTest` 的 `MdlxBlockDescriptor.create()` → `writeMdx(BinaryWriter, version)` → `readMdx(BinaryReader, version)` 内存链路、`MdlTokenStreamContractTest` 的内存文本流、`DataTableTest` / `ElementTest`、`JSONObjectTest` / `JSONArrayContractTest` 与 `RenderMathUtilsTest` 的装配手法。

其余模块：`desktop` 剩余包需音频设备、窗口或真实文件；`shared` 剩余主要是 protoc 生成源码（手写口径 82.31%）；`server` 165 行、`fdfparser` 269 行需文件副作用、端口或生成源码；`jassparser` 剩余约 590 手写行中主导类上批已深挖。重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写、只读 git 查看与 `openspec validate` / `warsmash.py check` 等轻量门禁。

## Goals / Non-Goals

**Goals:**

- 在 `core/test/` 新增一批断言型、无设备、无窗口、无资产、无真实文件的 core 剩余平台无关逻辑回归单测，覆盖 MDLX 块版本与 token 分派、单位数据表、JSON 剩余分支与 util 洼地。
- 让 `core` 的覆盖数在六模块汇总与手写源码诊断视图下如实增长，两套分母同时实测并只报相对结论。
- 保持 16 项门禁、8 维度、CI 步骤、`COVERAGE_MIN`、`coverageMinimums`、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不给 `core` 抬升按模块行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `parsers/jass`、`viewer5/handlers/w3x/ui`、`viewer5/handlers/w3x/simulation` 等需图形上下文或 `CSimulation` 状态的高成本洼地，也不为 protoc / ANTLR 生成源码补测。
- 不改生产 Java 源码，不加载正版 War3 资产与地图，不启动对局。

## Decisions

### D1：选 `core` 四包剩余平台无关洼地作为下一批，而非设备/端口依赖洼地或已收敛模块

四包共 3674 行 / 5598 个分支未覆盖，占 core 剩余平台无关可断言洼地的主体，且全部无图形/设备导入、已有成熟内存装配基建；`MdlxParticleEmitter2` 等块的 2286 个未覆盖分支主要来自 `readMdl` 的 token 分派与 `readMdx` / `writeMdx` 的 version 和可选字段分支，都可用固定内存字节数组与文本流逐项断言。替代方案：续做 `desktop` 第三批（需音频设备、窗口、真实文件）；重复收敛 `shared` / `server` / `fdfparser`（剩余行需真实端口或文件副作用、或为生成源码）；`jassparser` 第二批深挖（剩余 590 手写行中主导类需高成本装配，上轮已覆盖低垂果实）；`core` 主导高成本包（需图形上下文与 `CSimulation` 状态）。`core` 前三批按包补测已覆盖值对象、虚拟文件系统与文本流的基础契约，本轮是针对剩余大块分支与数据表逻辑的第四批深挖，不重复既有断言。

### D2：只新增 `core/test/` 源码，复用既有测试接线与六模块汇总

`core/build.gradle` 已有 JUnit 5.10.2 的 `sourceSets.test.java.srcDirs` 与 `useJUnitPlatform()`；根 `build.gradle` 的 `allprojects` 已给 core 应用 jacoco，`coverageMinimums` 取 8.8%；`tools/warsmash.py` 的 `COVERAGE_MODULES` 已含 core。替代方案：改接线、改模块清单、改生成源码排除清单或改阈值常量——都会改动版本化口径并需人拍板，本轮不做。

### D3：用内存往返 + 失败等价类断言，而不是只触达行或加载文件

MDLX 侧：沿用 `MdlxBlockDescriptor.create()` → 设字段 → `getByteLength(version)` → `writeMdx(BinaryWriter, version)` → `readMdx(BinaryReader, version)` 链路，对 800 / 1000 版本、可选时间线为 null / 非 null、数组长度与标志位分别断言字段名、数值、写出字节数、默认值与英文失败原因；`readMdl` / `writeMdl` 用 `MdlTokenInputStream` / `MdlTokenOutputStream` 的固定 token 序列断言分派结果与未知 token 失败原因。数据表侧：`DataTable` 用 `StringBundle` 与内存 TXT / SLK 流断言 `keySet`、`getLocalizedString`、字段继承、别名与失败原因，`Element` / `HashedGameObject` / `StringKey` 断言字段往返、默认值、等值判定与顺序回调次数。JSON 侧：`JSONObject` / `JSONArray` 用固定值组合断言 `opt*` / `get*` 的类型转换、默认值、无效输入英文失败原因与 `JSONWriter` 写出文本。util 侧：`ImageUtils` / `WorldEditStrings` / `FixedIntersector` / `WarsmashConstants` / `Quadtree` / `Vector4` 用固定数组、内存文本与具名记录器断言边界。替代方案：加载真实 `.mdx` / `.w3x` 或正版资产——违反无文件副作用、无设备与可复现约束；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：两套分母实测，阈值常量全部不动

在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`core` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都保持不变、总行百分比变化只来自新增测试覆盖的行；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 core 仍取 8.8%，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。替代方案：按实测约九折抬升 core 下限——需人拍板，本轮不做；也不把门禁通过写成整体覆盖率达标。

### D5：不引入新依赖、新脚本与新门禁

JUnit 5.10.2 已是仓库版本化稳定线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内既有子命令上跑。新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写，具名装配辅助类独立文件以守 H1。

## Risks / Trade-offs

- [MDLX 大块为机械拆分/转写产物，分支面极宽] → 用固定字节数组、固定 token 序列与版本参数分三批推进，单类 ≤2000 / 单方法 ≤200 有效行仍适用于测试源码，视实测决定补测深度，不强行覆盖每个分支。
- [等价类真红可能来自测试构造错误] → 逐条核对被测类公开契约与既有三批 `cover-core-*-logic-packages` 的断言口径，属构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按本轮「只新增测试源码」口径不改生产 Java。已确认的机械拆分遗留缺陷：`MdlxCamera` / `MdlxGeoset` / `MdlxLayer` / `MdlxParticleEmitter` / `MdlxParticleEmitter2` 的 `readMdl` 在解析完任一 token 后无条件 `throw new IllegalStateException("unreachable")`，且 `MdlxParticleEmitterPopcorn.writeMdl` 写出 `ParticleEmitter2` token 与 `MdlxModel.loadMdl` 的 `ParticleEmitterPopcorn` 分派不一致；本轮把 `writeMdl` 全块文本断言与 `readMdl` 安全块往返分开装配，如实在文档记录，不改生产 Java、不虚构通过结论。
- [本机 Windows 上的重负载会拖到无响应] → Gradle 构建、单测、覆盖率与 `check_all.py` 一律在 Debian 13 VM 上执行；本机只编辑四件套、测试源码与文档，并做只读查看与轻量门禁。
- [同步到 VM 的副本需保持 LF 与最小 git 基线] → 沿用既有 `git archive` + 行尾归一化 + `git init` 基线的同步口径，单文件改动用 `scp`；`openspec validate --strict` 在本机跑。
- [增量格式 ratchet、注释语言与 H1/H2/H3/H4 门禁覆盖 `core/test/`] → 新增测试源码按 D5 的排版与语法约束编写，用 `check_java_format.py --base` 与 `python tools/check_all.py` 验证。

## Migration Plan

无运行时迁移：改动只涉及测试源码、中文文档与本变更制品。回退路径是撤掉本批新增的 `core/test/` 文件，回退后 `core` 覆盖率恢复上一批 8675/82441 行、2199/34222 分支，六模块汇总口径与生产产物（`desktop:runtime` / `desktop:dist` / `nativeCompile`）不受影响。

## Architecture Principles Compliance

- **SRP**：每个测试类只覆盖一个被测关注面（MDLX 块版本往返、MDL token 分派、数据表与对象值、JSON 剩余分支、util 洼地），装配工具集中在独立具名辅助类；不触及生产类职责。
- **OCP**：通过新增 `core/test/` 源码扩展，不修改既有判定逻辑、门禁脚本与汇总口径。
- **LSP**：不新增继承层次、不替换既有实现，无替换型风险。
- **DIP**：测试依赖 JDK 流/集合 API 与既有类的公开/包级构造与方法，不引入容器、注入框架或新抽象层。
- **ISP**：只使用被测类的实际接口，不通过反射访问私有成员。
- **LoD**：测试直接调用被测类的公开方法，不穿透到内部结构；ops 脚本仍只按模块名读取 XML。
- **CARP**：用内存字节数组、文本流与具名记录器组合完成装配，不用继承或克隆生产类构造夹具。
- 上述原则均不凌驾于 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态归属与各文件版权头；本轮不改生产源码，故不涉及这些硬约束的宽限。
