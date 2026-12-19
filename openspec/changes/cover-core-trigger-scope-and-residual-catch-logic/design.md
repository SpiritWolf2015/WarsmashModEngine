# Design

## Context

见 `proposal.md` 的 Why：`cover-core-mdx-static-dispatch-and-io-failure-logic` 归档并推送后，本机 HEAD `620b3ac6` 同步到 VM 并重建 git 基线，复核 VM 最新 JaCoCo XML 与两套覆盖率命令，六模块含生成源码总行 24.80%（29399/118563）、总分支 17.82%（8503/47711），`core` 行 19.98%（16475/82441）/ 分支 14.10%（4826/34222）。逐模块含生成源码行/分支实测：`shared` 26.99%（5830/21603）/ 19.80%（1651/8337）、`server` 85.07%（940/1105）/ 79.39%（262/330）、`jassparser` 50.66%（3485/6879）/ 33.24%（743/2235）、`fdfparser` 83.07%（1320/1589）/ 72.55%（185/255）、`desktop` 27.27%（1349/4946）/ 35.85%（836/2332）。`coverageMinimums` 对 core 取 `8.8`，`COVERAGE_MIN` 为 5.2%，`changed-line-coverage-gate` 分母仍为 0/0 并 `SKIP`。六模块「干净文件 + 未被测试引用 + 未覆盖行 ≥8」复核：`core` 140 文件 / 3592 行 / 1841 分支、`desktop` 12 / 658 / 325、`shared` 8 / 88 / 0、`server` 1 / 15 / 0、`jassparser` 5 / 1192 / 826（ANTLR 生成源码主导）、`fdfparser` 0；按行反查所属方法后本批主选三组约 320 行 / 10 分支：

| 目标 | 未覆盖行/分支 | 主导未覆盖方法或文件 | 装配评估 |
| --- | --- | --- | --- |
| `CommonTriggerExecutionScope` | 297/1 | 约 70 个默认字段 getter、`copyFrom` 拷贝构造、约 40 个静态作用域工厂 | 低，内存 `Trigger` 与 `TriggerExecutionScope.EMPTY`，反射枚举 getter 与工厂逐个断言；此前批次记为「需 GameUI」属误判 |
| `MutableObjectData` 残余 | 38/10 | `copySelectedObjects` 的 original/custom/变更复制分支、`get` 的未知父对象与 original 分支、`mergeChangset` 技术树替换 | 中，既有 `MutableObjectDataFixture` 与 `changeset.getOriginal()` / `getCustom()` 放 `ObjectDataChangeEntry` |
| `JSONObject` / `JSONArray` 残余 | 约 20/10 | `optEnum` / `optNumber` / `optQuery` / `optBigInteger` 的 catch 与 default、`similar` 的 catch(Throwable)、`write` 的 `JSONException` 包装 | 低，内存文本、具名 `ThrowingEqualsObject`、既有 `NamedJsonString` |
| 明确排除 | 约 5500/3000 | `core` 的 `LocalDataFiles`、`Storage`、`CascDataSource`、`MPQArchive`、`War3Map`、`SdSequence` / `AnimatedObject`、`CUnitMethodsPart2`、`CommonEnvironmentInitPart3`、`MdxModel` 图形上下文链、`parsers/jass` 的 `JassNative*` 拆分零件、`behaviors/build` 两个 Visitor；`desktop` 的 FLAC app 工具与 brainstorm（真实文件/GUI）；`shared` 的 `WarsmashServerAnon*`（UDP 端口）；`jassparser` 的 ANTLR 生成源码与 `JassLog`（`Logs/` 文件副作用） | 需真实路径、TVFS 二进制根、图形上下文、`CSimulation` 状态、JASS 运行时、真实文件/端口或约 30 个能力类型，按既有口径排除 |

重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写、只读 git 查看与 `openspec validate` 等轻量门禁。

## Goals / Non-Goals

**Goals:**

- 在 `core/test/` 新增一批断言型、无设备、无窗口、无资产、无真实文件的触发执行作用域默认值/静态工厂、可变对象数据残余分派与 JSON 异常回退回归单测。
- 让 `core` 的覆盖数在六模块汇总与手写源码诊断视图下如实增长，两套分母同时实测并只报相对结论。
- 保持 16 项门禁、8 维度、CI 步骤、`COVERAGE_MIN`、`coverageMinimums`、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不抬升 `core` 的按模块行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `rms/parsers/mdlx` 拆分死代码、`MdxModel` 图形上下文链、`parsers/jass` 拆分零件、`CUnitMethodsPart2`、`GameUI` 链、真实文件路径与 TVFS 二进制根路径，也不补 `behaviors/build` 两个 Visitor 的高成本装配；不重复前十九批已覆盖的等价类。
- 不改生产 Java 源码，不加载正版 War3 资产与地图。

## Decisions

### D1：选 `core` 第二十批的触发执行作用域与残余 catch 面，而非换到其它模块或继续零散凑数

按 VM 复核，六模块未引用干净文件里剩余多数是高成本包，而 `CommonTriggerExecutionScope` 是此前批次误判为「需 GameUI」的纯 Java 大面（297 行顺序代码），构造只需内存 `Trigger`；本批以默认值契约与静态工厂为主，约 320 行 / 10 分支。替代方案：换到 `desktop`（FLAC app 工具与 brainstorm 需真实文件/GUI）、`server`（`users.db` 与真实端口）、`shared`（UDP 端口与 protoc 生成源码）、`jassparser`（ANTLR 生成源码主导）、`fdfparser`（手写 98.56%）；或继续零散小值对象凑数（第十六批已把低成本面收口）。

### D2：只新增 `core/test/` 源码，复用既有测试接线与六模块汇总

`core/build.gradle` 已有 JUnit 5.10.2 的 `sourceSets.test.java.srcDirs` 与 `useJUnitPlatform()`；根 `build.gradle` 的 `allprojects` 已给 core 应用 jacoco，`coverageMinimums` 取 `8.8`；`tools/warsmash.py` 的 `COVERAGE_MODULES` 已含 core。替代方案：改接线、改模块清单或改阈值常量——都会改动版本化口径并需人拍板，本轮不做。

### D3：用反射枚举公开契约并逐项断言，而不是只触达行

作用域侧反射枚举全部无参 getter 并断言 null/0 默认值，反射枚举全部静态工厂并断言返回非 null scope 或按公开契约抛 `NullPointerException`；对象数据侧用既有 fixture 的 changeset 映射触发 original/custom 分支；JSON 侧用固定文本与具名异常协作对象断言 default、null 与英文失败原因。替代方案：加载真实资产——违反无文件副作用、无设备与可复现约束；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：两套分母实测，阈值常量全部不动

在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`core` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都保持不变、总行百分比变化只来自新增测试覆盖的行；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 core 仍取 8.8，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。替代方案：按实测抬升 core 下限——需人拍板，本轮不做；也不把门禁通过写成整体覆盖率达标。

### D5：不引入新依赖、新脚本与新门禁

JUnit 5.10.2 已是仓库版本化稳定线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内既有子命令上跑。新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写，`else` 与 `}` 同行，续行不以字符串字面量开头，具名装配辅助类独立文件以守 H1。

## Architecture Principles Compliance

本轮只新增测试源码，不改生产 Java：SRP（每个测试文件聚焦一组同契约方法）、OCP（复用既有 fixture 与具名装配辅助类，不改被测类）、LSP / DIP / ISP（断言走公开接口与内存实现，不引入新抽象）、LoD（只调用被测类公开方法与固定输入）、CARP（固定输入与具名记录器组合，不用继承桩）均不被破坏；正确性 > 可读性 > 为原则而抽象，项目级硬约束（H1/H2/H3/H4、2000/200 有效行、中文注释、增量格式 ratchet、20 Hz 锁步与渲染线程状态归属）不借原则放宽。

## Risks / Mitigations

- [等价类真红可能来自测试构造错误] → 逐条核对被测类公开契约与前十九批 `cover-core-*-logic` 的断言口径，属构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按本轮「只新增测试源码」口径不改生产 Java。本批实测真红均为测试构造错误：`copySelectedObjects` 的 UNITS 分支请求 `utra` / `uupt` / `ubui` 技术树字段需按既有 `addTechMeta` 手法补元数据、`getCode()` 返回 `War3ID` 而非 String、静态作用域工厂 `unitOrderTargetScope` 需非 null `CWidget`（按公开契约断言 `NullPointerException`）、`unitResearchFinishScope` 需非 null `War3ID`（反射参数补 `War3ID.fromString("A000")`）。
- [反射枚举可能掩盖未覆盖的工厂] → 断言枚举到的 getter 数与工厂数下限，并逐个断言返回值或失败原因，不做只触达行的空测试。
- [`CommonTriggerExecutionScope` 此前被误判需 GameUI] → 复核其构造与静态工厂只需内存 `Trigger` / `TriggerExecutionScope.EMPTY`，不含 `com.badlogic` / `Gdx` / `CSimulation` 引用，按实测更正选点口径。
- [增量格式 ratchet 与编码基线] → 每批同步到 VM 后跑 `python tools/checks/check_java_format.py --base` 与 `python tools/check_all.py`，续行不以字符串字面量开头、TAB 缩进、`else` 与 `}` 同行、import 组内字典序、无未使用 import。
