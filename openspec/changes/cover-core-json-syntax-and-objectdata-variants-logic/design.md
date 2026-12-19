# Design

## Context

见 `proposal.md` 的 Why：`cover-core-deep-water-branch-and-mdlx-chain-logic` 归档后，本机 HEAD `8256ffb8` 同步到 VM 并重建 git 基线，复核 VM 最新 JaCoCo XML 与两套覆盖率命令，六模块含生成源码总行 24.61%（29180/118563）、总分支 17.57%（8382/47711），`core` 行 19.72%（16256/82441）/ 分支 13.75%（4705/34222）。逐模块含生成源码行/分支实测：`shared` 26.99%（5830/21603）/ 19.80%（1651/8337）、`server` 85.07%（940/1105）/ 79.39%（262/330）、`jassparser` 50.66%（3485/6879）/ 33.24%（743/2235）、`fdfparser` 83.07%（1320/1589）/ 72.55%（185/255）、`desktop` 27.27%（1349/4946）/ 35.85%（836/2332）。`coverageMinimums` 对 core 取 `8.8`，`COVERAGE_MIN` 为 5.2%，`changed-line-coverage-gate` 分母仍为 0/0 并 `SKIP`。用「干净文件 + 未被既有 `core/test/` 文件引用 + 未覆盖行 ≥6」判据复核，得 175 个文件 / 3816 行 / 1868 个分支；低垂果实耗尽后按未覆盖行反查所属方法，本批主选四组约 115 行 / 80 分支：

| 目标 | 未覆盖行/分支 | 主导未覆盖方法或文件 | 装配评估 |
| --- | --- | --- | --- |
| `JSONObject` 语法与写出 | 89/14（其中可装配约 35/10） | `JSONObject(JSONTokener)` 的 begin/end/duplicate/分隔符失败原因、`writeValue` 的 Map/Collection/数组/Enum/Number/JSONString 分派、`JSONObject(Map)` null 键 | 低，内存文本、`StringWriter` 与既有 `FractionNumber` / `NullJsonString` 辅助类 |
| `StandardObjectData` IO 失败 | 32/0 | 16 个 `getStandard*` 的 `catch (IOException) -> RuntimeException` 各 2 行 | 低，具名 `FailingDataSource` 只对 `UI\WorldEditGameStrings.txt` 放行，反射枚举全部加载器 |
| `MutableObjectDataMutableGameObject.getName` 类别分派 | 60/42（其中可装配约 30/20） | 7 种 `MutableObjectDataWorldEditorDataType` 的 `getName` 分支、BUFF 的 `fnam`/`ftip` 回退、WESTRING_UNKNOWN | 中，不同 `expectedKind` 的 `War3ObjectDataChangeset` 与内存 SLK / 元数据表，`getNameField` 随 kind 变化 |
| 两个地图对象数据 `load` 的变更集分支 | 各 41/33 | 约 21 个 `dataSource.has("war3map*.w3*")` 分支及其 `changeset.load` | 中，复用既有 `Warcraft3MapObjectDataLoadContractTest` 的标准数据内存装配，按扩展名构造空 changeset 二进制 |
| 明确排除 | 约 3500/1600 | `LocalDataFiles`、`Storage`、`CascDataSource`、`MPQArchive`、`War3Map`、`SdSequence` / `AnimatedObject`、`CUnitMethodsPart2`、`CommonEnvironmentInitPart3`、`MakeMeTFTBeROC`、`parsers/jass` 的 `JassNative*` 拆分零件、`behaviors/build` 两个 Visitor | 需真实路径、TVFS 二进制根、图形上下文、`CSimulation` 状态、JASS 运行时或约 30 个能力类型，按既有口径排除 |

其余模块与高成本包：`desktop` 剩余需音频设备、LWJGL / Swing 窗口或真实文件；`server` 剩余走 `users.db`、临时文件与真实端口；`shared` 剩余主要是 protoc 生成源码与 UDP 端口；`jassparser` 主导剩余是 ANTLR 生成的 `JassParser.java`；`fdfparser` 手写口径 98.56%。重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写、只读 git 查看与 `openspec validate` 等轻量门禁。

## Goals / Non-Goals

**Goals:**

- 在 `core/test/` 新增一批断言型、无设备、无窗口、无资产、无真实文件的 JSON 语法/写出、标准对象数据 IO 失败、编辑器类别名称与地图变更集文件变体回归单测。
- 让 `core` 的覆盖数在六模块汇总与手写源码诊断视图下如实增长，两套分母同时实测并只报相对结论。
- 保持 16 项门禁、8 维度、CI 步骤、`COVERAGE_MIN`、`coverageMinimums`、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不抬升 `core` 的按模块行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `rms/parsers/mdlx` 拆分死代码、`MdxModel` 图形上下文链、`parsers/jass` 拆分零件、`CUnitMethodsPart2`、`GameUI` 链、真实文件路径与 TVFS 二进制根路径，也不补 `behaviors/build` 两个 Visitor 的高成本装配；不重复前十七批已覆盖的等价类。
- 不改生产 Java 源码，不加载正版 War3 资产与地图。

## Decisions

### D1：选 `core` 第十八批的 JSON 语法与对象数据变体残余，而非继续零散凑数或换其他 Gradle 模块

按 VM 复核，175 个从未被测试引用的干净文件里剩余多数是高成本包，而按未覆盖行反查所属方法可发现四组仍可装配的深水残余；本批约 115 行 / 80 分支。替代方案：换到 `desktop`（需设备/GUI/真实文件）、`server`（`users.db` 与真实端口）、`shared`（生成源码与 UDP 端口）、`jassparser`（ANTLR 生成源码主导且已深挖）、`fdfparser`（手写 98.56%）；或继续零散小值对象凑数（第十六批已把低成本面收口）。

### D2：只新增 `core/test/` 源码，复用既有测试接线与六模块汇总

`core/build.gradle` 已有 JUnit 5.10.2 的 `sourceSets.test.java.srcDirs` 与 `useJUnitPlatform()`；根 `build.gradle` 的 `allprojects` 已给 core 应用 jacoco，`coverageMinimums` 取 `8.8`；`tools/warsmash.py` 的 `COVERAGE_MODULES` 已含 core。替代方案：改接线、改模块清单或改阈值常量——都会改动版本化口径并需人拍板，本轮不做。

### D3：用具名数据源与内存二进制装配断言，而不是只触达行或加载文件

IO 失败侧用 `FailingDataSource` 只放行世界编辑字符串文件，使其余 16 个加载器进入 `catch` 分支；类别名称侧用不同 `expectedKind` 的 changeset 与内存 SLK/元数据表；变更集文件侧按扩展名生成对应 kind 的空 changeset 二进制并断言请求路径。替代方案：加载真实 `.w3x` 或正版资产——违反无文件副作用、无设备与可复现约束；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：两套分母实测，阈值常量全部不动

在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`core` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都保持不变、总行百分比变化只来自新增测试覆盖的行；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 core 仍取 8.8，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。替代方案：按实测抬升 core 下限——需人拍板，本轮不做；也不把门禁通过写成整体覆盖率达标。

### D5：不引入新依赖、新脚本与新门禁

JUnit 5.10.2 已是仓库版本化稳定线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内既有子命令上跑。新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写，`else` 与 `}` 同行，续行不以字符串字面量开头，具名装配辅助类独立文件以守 H1。

## Architecture Principles Compliance

本轮只新增测试源码，不改生产 Java：SRP（每个测试文件聚焦一组同契约方法）、OCP（复用既有 fixture 与具名装配辅助类，不改被测类）、LSP / DIP / ISP（断言走公开接口与内存实现，不引入新抽象）、LoD（只调用被测类公开方法与固定输入）、CARP（固定输入与具名记录器组合，不用继承桩）均不被破坏；正确性 > 可读性 > 为原则而抽象，项目级硬约束（H1/H2/H3/H4、2000/200 有效行、中文注释、增量格式 ratchet、20 Hz 锁步与渲染线程状态归属）不借原则放宽。

## Risks / Mitigations

- [等价类真红可能来自测试构造错误] → 逐条核对被测类公开契约与前十七批 `cover-core-*-logic` 的断言口径，属构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按本轮「只新增测试源码」口径不改生产 Java。本批实测真红均为测试构造错误：`{ "a": 1` 实际抛 `Expected a ',' or '}'` 而非 `A JSONObject text must end with '}'`（后者需输入 `{`）、`getWorldEditStrings` 是无失败分支的普通 getter 须从加载器集合排除、`BUFF_BUFFTIP` 常量为 `ftip` 而非 `fbtt`、`BUFF_EDITOR_NAME` 与 BUFF 类型的 `getNameField()` 同为 `fnam` 故 editorName 回退分支不可达、BUFF 名称为空时需内存 `WorldEditStrings` 才能走 WESTRING_UNKNOWN、续行以字符串字面量开头违反 TAB 缩进基线。
- [BUFF 类别的 editorName 回退分支不可达] → 按公开契约只断言可达的 `ftip` 回退与 WESTRING_UNKNOWN，不虚构通过结论。
- [21 个变更集文件的 changeset 二进制需与 expectedKind 匹配] → 按扩展名末字符构造对应 kind 的空 `War3ObjectDataChangeset` 二进制，避免 `load` 的 kind 校验失败。
- [增量格式 ratchet 与编码基线] → 每批同步到 VM 后跑 `python tools/checks/check_java_format.py --base` 与 `python tools/check_all.py`，续行不以字符串字面量开头、TAB 缩进、`else` 与 `}` 同行、import 组内字典序、无未使用 import。
