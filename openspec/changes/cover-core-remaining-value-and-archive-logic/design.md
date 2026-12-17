# Design

## Context

见 `proposal.md` 的 Why：`cover-core-mdlx-branch-and-units-logic` 归档后六模块含生成源码总行 19.28%（22864/118563）、总分支 13.56%（6471/47711），手写源码总行 18.12%（17429/96187）、总分支 12.95%（5015/38737）。`core` 含生成源码（无排除项）行 12.11%（9985/82441）、分支 8.24%（2820/34222）；`coverageMinimums` 对 core 为 8.8%，`COVERAGE_MIN` 为 5.2%，`changed-line-coverage-gate` 分母仍为 0/0 并 `SKIP`。

在 VM 的 `core/build/reports/jacoco/test/jacocoTestReport.xml` 上按包与 `sourcefile` 复核，八个候选包共 2421 行 / 1842 个分支未覆盖，全部无 `com.badlogic` / `org.lwjgl` / `java.awt` / `javax.swing` 导入、无 `Gdx` / `CSimulation` 引用：

| 包 | 未覆盖行 | 未覆盖分支 |
| --- | --- | --- |
| `com/hiveworkshop/json` | 461 | 393 |
| `com/etheller/warsmash/units/custom` | 252 | 267 |
| `com/etheller/warsmash/units/manager` | 276 | 257 |
| `com/etheller/warsmash/units` | 577 | 405 |
| `mpq` / `mpq/compression` | 415 | 255 |
| `com/hiveworkshop/blizzard/casc/vfs` | 199 | 119 |
| `com/etheller/warsmash/parsers/w3x/objectdata` | 241 | 146 |

按 `sourcefile` 复核主导洼地：`JSONObject.java` 301 行 / 283 分支、`War3ObjectDataChangeset.java` 246 行 / 264 分支、`VirtualFileSystem.java` 173 行 / 101 分支、`MPQArchive.java` 145 行 / 80 分支、`MutableObjectData.java` 141 行 / 102 分支、`JSONArray.java` 141 行 / 92 分支、`MutableObjectDataMutableGameObject.java` 134 行 / 155 分支、`WarcraftObject.java` 130 行 / 121 分支、`StandardObjectData.java` 128 行、`Compression.java` 121 行 / 81 分支、`HashedGameObject.java` 109 行 / 97 分支、`Warcraft3MapObjectData.java` 98 行、`Warcraft3MapRuntimeObjectData.java` 97 行、`Element.java` 96 行 / 80 分支。`core/test/` 已有 `JSONObjectTest` / `JSONObjectOptContractTest` / `JSONArrayContractTest`、`War3ObjectDataChangesetTest` / `ObjectMapValueObjectContractTest`、`MutableObjectDataTest` / `MutableObjectDataMutableGameObjectTest` 与具名记录器、`MpqTableContractTest` / `CompressionContractTest`、`VirtualFileSystemPathConversionTest` / `PathNodeContractTest` 的装配手法。

其余模块：`desktop` 剩余包需音频设备、窗口或真实文件，FLAC 三包仅剩 314 行 / 331 分支且高阶编码器需真实文件与长耗时搜索；`shared` 剩余主要是 protoc 生成源码（手写口径 82.31%）；`server` 165 行、`fdfparser` 269 行需文件副作用、端口或生成源码；`jassparser` 剩余约 590 手写行上批已深挖。重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写、只读 git 查看与 `openspec validate` / `warsmash.py check` 等轻量门禁。

## Goals / Non-Goals

**Goals:**

- 在 `core/test/` 新增一批断言型、无设备、无窗口、无资产、无真实文件的 core 剩余值对象与存档/压缩/虚拟文件系统逻辑回归单测。
- 让 `core` 的覆盖数在六模块汇总与手写源码诊断视图下如实增长，两套分母同时实测并只报相对结论。
- 保持 16 项门禁、8 维度、CI 步骤、`COVERAGE_MIN`、`coverageMinimums`、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不给 `core` 抬升按模块行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `parsers/jass`、`viewer5/handlers/w3x/ui`、`viewer5/handlers/w3x/simulation` 等需图形上下文或 `CSimulation` 状态的高成本洼地，也不为 protoc / ANTLR 生成源码补测。
- 不改生产 Java 源码，不加载正版 War3 资产与地图，不启动对局。

## Decisions

### D1：选 `core` 八包剩余值对象/存档/压缩/虚拟文件系统洼地作为下一批

八包共 2421 行 / 1842 个分支未覆盖，占当前可断言洼地的主体，且全部无图形/设备导入、已有成熟内存装配基建；`JSONObject` 的 `write` / `toString` / `wrap` / `similar`、`War3ObjectDataChangeset` 的 `loadtable` / `saveTable` / `merge`、`MutableObjectData` 的回调与别名、`Compression` 的各压缩模式、`VirtualFileSystem` 的路径分派都可用固定内存字节数组与文本流逐项断言。替代方案：续做 `desktop` FLAC 第三批（314 行 / 331 分支，高阶编码器需真实文件或显著拉长单测耗时）；重复收敛 `shared` / `server` / `fdfparser`（剩余行需真实端口、文件副作用或为生成源码）；`jassparser` 第二批深挖（剩余 590 手写行中主导类上批已覆盖低垂果实）；`core` 主导高成本包（需图形上下文与 `CSimulation` 状态）。`core` 前四批按包补测已覆盖值对象、虚拟文件系统、MDLX 块与数据表的基础契约，本轮是针对剩余大块分支的第五批深挖，不重复既有断言。

### D2：只新增 `core/test/` 源码，复用既有测试接线与六模块汇总

`core/build.gradle` 已有 JUnit 5.10.2 的 `sourceSets.test.java.srcDirs` 与 `useJUnitPlatform()`；根 `build.gradle` 的 `allprojects` 已给 core 应用 jacoco，`coverageMinimums` 取 8.8%；`tools/warsmash.py` 的 `COVERAGE_MODULES` 已含 core。替代方案：改接线、改模块清单、改生成源码排除清单或改阈值常量——都会改动版本化口径并需人拍板，本轮不做。

### D3：用内存往返 + 失败等价类断言，而不是只触达行或加载文件

JSON 侧：用固定值组合断言 `JSONObject` / `JSONArray` 的 `toString(indentFactor)`、`write(Writer, indentFactor, indent)`、`quote`、`valueToString`、`stringToValue`、`wrap`、`similar`、`toJSONArray`、`toMap`，以及各构造入口（`JSONTokener`、`String`、`Map`、`Collection`、bean/数组）与英文失败原因。变更集侧：沿用 `War3ObjectDataChangeset` 的 `LittleEndianDataInputStream` / `LittleEndianDataOutputStream` 内存往返、`ObjectMap` / `Change` / `WTS` 具名记录器，断言 `loadtable` / `saveTable` 的变量类型分派、字段往返、默认值、`detectKind` / `renameids` / `mergetable` / `merge` 与碰撞处理。可变数据侧：复用 `MutableObjectDataChangeListenerRecorder` 断言字段读写、别名、回调次数与失败原因。压缩/虚拟文件系统侧：用固定内存字节数组断言 `Compression` 各模式往返、`MPQArchive` / `ArchivedFile` 值对象、`VirtualFileSystem` 的路径节点与分派结果。替代方案：加载真实 `.w3x` / MPQ 或正版资产——违反无文件副作用、无设备与可复现约束；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：两套分母实测，阈值常量全部不动

在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`core` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都保持不变、总行百分比变化只来自新增测试覆盖的行；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 core 仍取 8.8%，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。替代方案：按实测约九折抬升 core 下限——需人拍板，本轮不做；也不把门禁通过写成整体覆盖率达标。

### D5：不引入新依赖、新脚本与新门禁

JUnit 5.10.2 已是仓库版本化稳定线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内既有子命令上跑。新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写，具名装配辅助类独立文件以守 H1。

## Risks / Trade-offs

- [候选包已有基础契约测试] → 只针对剩余未覆盖分支与失败等价类补测，不重复既有断言；用 JaCoCo XML 的文件级未覆盖数复核选点。
- [等价类真红可能来自测试构造错误] → 逐条核对被测类公开契约与前四批 `cover-core-*-logic-packages` 的断言口径，属构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按本轮「只新增测试源码」口径不改生产 Java。
- [本机 Windows 上的重负载会拖到无响应] → Gradle 构建、单测、覆盖率与 `check_all.py` 一律在 Debian 13 VM 上执行；本机只编辑四件套、测试源码与文档，并做只读查看与轻量门禁。
- [同步到 VM 的副本需保持 LF 与最小 git 基线] → 沿用既有 `git archive` + 行尾归一化 + `git init` 基线的同步口径，单文件改动用 `scp`；`openspec validate --strict` 在本机跑。
- [增量格式 ratchet、注释语言与 H1/H2/H3/H4 门禁覆盖 `core/test/`] → 新增测试源码按 D5 的排版与语法约束编写，用 `check_java_format.py --base` 与 `python tools/check_all.py` 验证。

## Migration Plan

无运行时迁移：改动只涉及测试源码、中文文档与本变更制品。回退路径是撤掉本批新增的 `core/test/` 文件，回退后 `core` 覆盖率恢复上一批 9985/82441 行、2820/34222 分支，六模块汇总口径与生产产物（`desktop:runtime` / `desktop:dist` / `nativeCompile`）不受影响。

## Architecture Principles Compliance

- **SRP**：每个测试类只覆盖一个被测关注面（JSON 序列化与构造、变更集载入写出、可变数据回调、压缩与虚拟文件系统），装配工具集中在独立具名辅助类；不触及生产类职责。
- **OCP**：通过新增 `core/test/` 源码扩展，不修改既有判定逻辑、门禁脚本与汇总口径。
- **LSP**：不新增继承层次、不替换既有实现，无替换型风险。
- **DIP**：测试依赖 JDK 流/集合 API 与既有类的公开/包级构造与方法，不引入容器、注入框架或新抽象层。
- **ISP**：只使用被测类的实际接口，不通过反射访问私有成员。
- **LoD**：测试直接调用被测类的公开方法，不穿透到内部结构；ops 脚本仍只按模块名读取 XML。
- **CARP**：用内存字节数组、文本流与具名记录器组合完成装配，不用继承或克隆生产类构造夹具。
- 上述原则均不凌驾于 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态归属与各文件版权头；本轮不改生产源码，故不涉及这些硬约束的宽限。
