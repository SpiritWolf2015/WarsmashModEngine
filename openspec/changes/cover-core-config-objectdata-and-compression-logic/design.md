# Design

## Context

见 `proposal.md` 的 Why：`cover-core-remaining-value-and-archive-logic` 归档后六模块含生成源码总行 19.67%（23317/118563）、总分支 14.19%（6771/47711），手写源码总行 18.59%（17882/96187）、总分支 13.72%（5315/38737）。`core` 含生成源码（无排除项）行 12.66%（10438/82441）、分支 9.12%（3120/34222）；`coverageMinimums` 对 core 为 8.8%，`COVERAGE_MIN` 为 5.2%，`changed-line-coverage-gate` 分母仍为 0/0 并 `SKIP`。

在 VM 的 `core/build/reports/jacoco/test/jacocoTestReport.xml` 上按包与 `sourcefile` 复核，候选包共约 2912 行 / 1812 个分支未覆盖，全部无 `com.badlogic` / `org.lwjgl` / `java.awt` / `javax.swing` 导入、无 `Gdx` / `CSimulation` 引用：

| 包 | 未覆盖行 | 未覆盖分支 |
| --- | --- | --- |
| `com/etheller/warsmash/units` | 446 | 328 |
| `com/hiveworkshop/json` | 376 | 336 |
| `mpq` | 291 | 174 |
| `abilitybuilder/parser` | 274 | 4 |
| `parsers/w3x/objectdata` | 241 | 146 |
| `com/etheller/warsmash/datasources` | 227 | 99 |
| `casc/trash` | 224 | 75 |
| `casc/storage` | 219 | 92 |
| `casc/vfs` | 199 | 119 |
| `units/manager` | 195 | 215 |
| `mpq/compression` | 124 | 81 |
| `units/custom` | 96 | 143 |

按 `sourcefile` 复核本批主选：`AbilityBuilderConfiguration.java` 70 行 / 0 分支、`AbilityBuilderParser.java` 63 行 / 0 分支、`AbilityBuilderSpecialConfigFields.java` 60 行 / 0 分支、`AbilityBuilderSpecialDisplayFields.java` 33 行、`AbilityBuilderOverrideFields.java` 27 行、`Warcraft3MapObjectData.java` 98 行 / 54 分支、`Warcraft3MapRuntimeObjectData.java` 97 行 / 54 分支、`MakeMeTFTBeROC.java` 46 行 / 38 分支、`StandardObjectData.java` 128 行 / 8 分支、`WarcraftObject.java` 130 行 / 121 分支、`Compression.java` 121 行 / 81 分支、`DataTable.java` 70 行 / 85 分支。`core/test/` 已有 `AbilityBuilderParserContractTest` 与 `AbilityBuilderParserCallbackRecorder`、`Warcraft3MapObjectDataContractTest` / `Warcraft3MapRuntimeObjectDataTest`、`CompressionContractTest`、`StandardObjectDataInMemoryTest` 与 `MemoryDataSource` 的装配手法。

其余模块：`desktop` 剩余包需音频设备、窗口或真实文件，FLAC 三包仅剩 314 行 / 331 分支且高阶编码器需真实文件或显著拉长单测耗时；`shared` 剩余主要是 protoc 生成源码（手写口径 82.31%）；`server` 165 行、`fdfparser` 269 行需文件副作用、端口或生成源码；`jassparser` 剩余约 590 手写行上批已深挖。重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写、只读 git 查看与 `openspec validate` / `warsmash.py check` 等轻量门禁。

## Goals / Non-Goals

**Goals:**

- 在 `core/test/` 新增一批断言型、无设备、无窗口、无资产、无真实文件的 core 剩余配置值对象、对象数据容器、标准数据变体与解压分派回归单测。
- 让 `core` 的覆盖数在六模块汇总与手写源码诊断视图下如实增长，两套分母同时实测并只报相对结论。
- 保持 16 项门禁、8 维度、CI 步骤、`COVERAGE_MIN`、`coverageMinimums`、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不给 `core` 抬升按模块行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `parsers/jass`、`viewer5/handlers/w3x/ui`、`viewer5/handlers/w3x/simulation` 等需图形上下文或 `CSimulation` 状态的高成本洼地，也不为 protoc / ANTLR 生成源码补测。
- 不补 `VirtualFileSystem` / `LocalDataFiles` / `Storage` / `CascDataSource` / `MpqDataSource` / `MPQArchive` 等需真实文件路径、内存 `Storage` 桩与合法 TVFS 二进制根内容的高装配成本分支；不改生产 Java 源码，不加载正版 War3 资产与地图，不启动对局。

## Decisions

### D1：选 `core` 第六批的配置值对象、对象数据容器、标准数据变体与解压分派

`abilitybuilder/parser` 的 274 行几乎全是无分支的顺序字段与构造，`parsers/w3x/objectdata` 的 241 行 / 146 分支、`StandardObjectData` 的 128 行与 `WarcraftObject` 的 130 行 / 121 分支、`Compression` 的 124 行 / 81 分支都可用固定内存字节数组与文本流逐项断言，且已有成熟装配基建；合计可断言洼地约 800 行 / 350 分支。替代方案：续做 `desktop` FLAC 第三批（314 行 / 331 分支，高阶编码器需真实文件或长耗时搜索）；重复收敛 `shared` / `server` / `fdfparser`（剩余行需真实端口、文件副作用或为生成源码）；`jassparser` 第二批深挖（剩余 590 手写行中主导类上批已覆盖低垂果实）；`core` 主导高成本包与需真实文件/TVFS 二进制根的 CASC 存储层。`core` 前五批按包补测已覆盖值对象、虚拟文件系统、MDLX 块、数据表与 JSON 的基础契约，本轮是针对剩余配置类与对象数据容器的第六批深挖，不重复既有断言。

### D2：只新增 `core/test/` 源码，复用既有测试接线与六模块汇总

`core/build.gradle` 已有 JUnit 5.10.2 的 `sourceSets.test.java.srcDirs` 与 `useJUnitPlatform()`；根 `build.gradle` 的 `allprojects` 已给 core 应用 jacoco，`coverageMinimums` 取 8.8%；`tools/warsmash.py` 的 `COVERAGE_MODULES` 已含 core。替代方案：改接线、改模块清单、改生成源码排除清单或改阈值常量——都会改动版本化口径并需人拍板，本轮不做。

### D3：用内存往返 + 失败等价类断言，而不是只触达行或加载文件

配置侧：用固定字段组合构造 `AbilityBuilderConfiguration` / `AbilityBuilderParser` 与 `AbilityBuilderSpecialConfigFields` / `AbilityBuilderSpecialDisplayFields` / `AbilityBuilderOverrideFields`，逐项断言 getter/setter、默认值、列表字段与枚举/字段分派。对象数据侧：沿用 `Warcraft3MapObjectDataContractTest` 的内存小端流与具名记录器，断言容器构造、变更集载入、字段往返与英文失败原因；`StandardObjectData` 用 `MemoryDataSource` 提供固定 TXT / SYLK 载荷，断言剩余 `getStandard*` 变体的表数量与字段；`WarcraftObject` / `DataTable` / `HashedGameObject` 用固定字段与内存表断言剩余字段分支。解压侧：用固定内存字节缓冲构造各压缩掩码扇区，断言 `Compression` 的分派、解压往返与英文失败原因。替代方案：加载真实 `.w3x` / MPQ 或正版资产——违反无文件副作用、无设备与可复现约束；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：两套分母实测，阈值常量全部不动

在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`core` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都保持不变、总行百分比变化只来自新增测试覆盖的行；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 core 仍取 8.8%，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。替代方案：按实测约九折抬升 core 下限——需人拍板，本轮不做；也不把门禁通过写成整体覆盖率达标。

### D5：不引入新依赖、新脚本与新门禁

JUnit 5.10.2 已是仓库版本化稳定线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内既有子命令上跑。新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写，具名装配辅助类独立文件以守 H1。

## Risks / Trade-offs

- [候选包已有基础契约测试] → 只针对剩余未覆盖分支与失败等价类补测，不重复既有断言；用 JaCoCo XML 的文件级未覆盖数复核选点。
- [等价类真红可能来自测试构造错误] → 逐条核对被测类公开契约与前五批 `cover-core-*-logic-packages` 的断言口径，属构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按本轮「只新增测试源码」口径不改生产 Java。
- [高装配成本 CASC 存储层未纳入本批] → 如实记录 `VirtualFileSystem` / `LocalDataFiles` / `Storage` 与 `CascDataSource` / `MpqDataSource` / `MPQArchive` 的剩余未覆盖行，不虚构通过结论。
- [本机 Windows 上的重负载会拖到无响应] → Gradle 构建、单测、覆盖率与 `check_all.py` 一律在 Debian 13 VM 上执行；本机只编辑四件套、测试源码与文档，并做只读查看与轻量门禁。
- [增量格式 ratchet、注释语言与 H1/H2/H3/H4 门禁覆盖 `core/test/`] → 新增测试源码按 D5 的排版与语法约束编写，用 `check_java_format.py --base` 与 `python tools/check_all.py` 验证。

## Migration Plan

无运行时迁移：改动只涉及测试源码、中文文档与本变更制品。回退路径是撤掉本批新增的 `core/test/` 文件，回退后 `core` 覆盖率恢复上一批 10438/82441 行、3120/34222 分支，六模块汇总口径与生产产物（`desktop:runtime` / `desktop:dist` / `nativeCompile`）不受影响。

## Architecture Principles Compliance

- **SRP**：每个测试类只覆盖一个被测关注面（配置值对象、对象数据容器、标准数据变体、解压分派），装配工具集中在独立具名辅助类；不触及生产类职责。
- **OCP**：通过新增 `core/test/` 源码扩展，不修改既有判定逻辑、门禁脚本与汇总口径。
- **LSP**：不新增继承层次、不替换既有实现，无替换型风险。
- **DIP**：测试依赖 JDK 流/集合 API 与既有类的公开/包级构造与方法，不引入容器、注入框架或新抽象层。
- **ISP**：只使用被测类的实际接口，不通过反射访问私有成员。
- **LoD**：测试直接调用被测类的公开方法，不穿透到内部结构；ops 脚本仍只按模块名读取 XML。
- **CARP**：用内存字节数组、文本流与具名记录器组合完成装配，不用继承或克隆生产类构造夹具。
- 上述原则均不凌驾于 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态归属与各文件版权头；本轮不改生产源码，故不涉及这些硬约束的宽限。
