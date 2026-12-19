# Design

## Context

见 `proposal.md` 的 Why：`cover-core-trigger-scope-and-residual-catch-logic` 归档并推送后，本机 HEAD `38502fbb` 同步到 VM 并重建 git 基线，复核 VM 最新 JaCoCo XML 与两套覆盖率命令，六模块含生成源码总行 25.06%（29715/118563）、总分支 17.84%（8512/47711），`core` 行 20.37%（16791/82441）/ 分支 14.13%（4835/34222）。逐模块含生成源码行/分支实测：`shared` 26.99%（5830/21603）/ 19.80%（1651/8337）、`server` 85.07%（940/1105）/ 79.39%（262/330）、`jassparser` 50.66%（3485/6879）/ 33.24%（743/2235）、`fdfparser` 83.07%（1320/1589）/ 72.55%（185/255）、`desktop` 27.27%（1349/4946）/ 35.85%（836/2332）。`coverageMinimums` 对 core 取 `8.8`，`COVERAGE_MIN` 为 5.2%，`changed-line-coverage-gate` 分母仍为 0/0 并 `SKIP`。用「干净文件 + 未被既有测试引用 + 未覆盖行 ≥8」与「未覆盖行多、未覆盖分支少」反查，本批主选三组约 200 行 / 0 分支：

| 目标 | 未覆盖行/分支 | 主导未覆盖方法或文件 | 装配评估 |
| --- | --- | --- | --- |
| `CUnitType` | 174/4 | 85 参数构造与约 70 个 getter；`getCargoCapacity` 是唯一计算型 getter | 低，反射按参数类型生成固定输入（String/War3ID/int/float/boolean/List/EnumSet/EnumMap/枚举/BufferedImage=null），再反射枚举 getter 断言往返 |
| 两个建造能力禁用访问器 | 155/6 | `AbilityDisableWhileUpgradingVisitor` / `AbilityDisableWhileUnderConstructionVisitor` 各 26 个 `accept` 重载 | 低，反射枚举 `accept` 重载传 null，断言平凡重载返回 null、读取能力的重载抛 `NullPointerException` |
| `MdlxParticleEmitter` 值对象 | 约 20/0 | 7 个 setter/getter 与默认值 | 低，固定浮点与字符串断言默认值与往返；`readMdl` 机械拆分死代码排除 |
| 明确排除 | 约 6000/3500 | `CommonEnvironment` / `CommonEnvironmentInitPart*` / `ConfigEnvironment` / `JassAIEnvironment`（JASS 运行时注册）、`MeleeUIMainPart*` 与 `GameUI` 链、`WarsmashTestGame*`（GL 演示）、`CUnitMethodsPart*` / `CUnit` / `CSimulation`、`MdlxParticleEmitter2` / `MdlxLayer` / `MdlxGeoset`（拆分死代码）、`VirtualFileSystem` / `LocalDataFiles`、生成源码、`WarsmashServerAnon*`（UDP 端口）、`JassLog`（`Logs/` 文件副作用）、`desktop` 的 FLAC app 工具与 brainstorm | 需 JASS 运行时、图形上下文、游戏状态、真实路径/TVFS 二进制根、真实文件/GUI/端口，按既有口径排除 |

重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写、只读 git 查看与 `openspec validate` 等轻量门禁。

## Goals / Non-Goals

**Goals:**

- 在 `core/test/` 新增一批断言型、无设备、无窗口、无资产、无真实文件的单位类型值对象、建造能力访问器分派与 MDLX 粒子发射器值对象回归单测。
- 让 `core` 的覆盖数在六模块汇总与手写源码诊断视图下如实增长，两套分母同时实测并只报相对结论。
- 保持 16 项门禁、8 维度、CI 步骤、`COVERAGE_MIN`、`coverageMinimums`、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不抬升 `core` 的按模块行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `rms/parsers/mdlx` 拆分死代码、`MdxModel` 图形上下文链、`parsers/jass` 拆分零件、`CUnitMethodsPart2`、`GameUI` 链、真实文件路径与 TVFS 二进制根路径；不重复前二十批已覆盖的等价类。
- 不改生产 Java 源码，不加载正版 War3 资产与地图。

## Decisions

### D1：选 `core` 第二十一批的值对象契约面，而非换到其它模块或继续零散凑数

按 VM 复核，六模块未引用干净文件里剩余多数是高成本包，而按「未覆盖行多、未覆盖分支少」反查可发现 `CUnitType` 这类纯 Java 顺序大面（第二十批 `CommonTriggerExecutionScope` 的同型面）；本批约 200 行 / 0 分支，以字段契约为主。替代方案：换到 `desktop`（FLAC app 工具与 brainstorm 需真实文件/GUI）、`server`（`users.db` 与真实端口）、`shared`（UDP 端口与 protoc 生成源码）、`jassparser`（ANTLR 生成源码主导）、`fdfparser`（手写 98.56%）；或继续零散小值对象凑数。

### D2：只新增 `core/test/` 源码，复用既有测试接线与六模块汇总

`core/build.gradle` 已有 JUnit 5.10.2 的 `sourceSets.test.java.srcDirs` 与 `useJUnitPlatform()`；根 `build.gradle` 的 `allprojects` 已给 core 应用 jacoco，`coverageMinimums` 取 `8.8`；`tools/warsmash.py` 的 `COVERAGE_MODULES` 已含 core。替代方案：改接线、改模块清单或改阈值常量——都会改动版本化口径并需人拍板，本轮不做。

### D3：用反射生成固定构造参数并逐项断言，而不是只触达行

`CUnitType` 侧按参数类型生成固定输入并反射枚举全部 getter 断言往返（含 `getCargoCapacity` 返回 1 的计算型特例）；访问器侧反射枚举全部 `accept` 重载并断言 null 返回或 `NullPointerException`；粒子发射器侧用固定浮点与字符串断言默认值与往返。替代方案：加载真实资产——违反无文件副作用、无设备与可复现约束；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：两套分母实测，阈值常量全部不动

在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`core` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都保持不变、总行百分比变化只来自新增测试覆盖的行；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 core 仍取 8.8，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。替代方案：按实测抬升 core 下限——需人拍板，本轮不做；也不把门禁通过写成整体覆盖率达标。

### D5：不引入新依赖、新脚本与新门禁

JUnit 5.10.2 已是仓库版本化稳定线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内既有子命令上跑。新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写，`else` 与 `}` 同行，续行不以字符串字面量开头。

## Architecture Principles Compliance

本轮只新增测试源码，不改生产 Java：SRP（每个测试文件聚焦一组同契约方法）、OCP（复用既有 fixture，不改被测类）、LSP / DIP / ISP（断言走公开接口与内存实现，不引入新抽象）、LoD（只调用被测类公开方法与固定输入）、CARP（固定输入组合，不用继承桩）均不被破坏；正确性 > 可读性 > 为原则而抽象，项目级硬约束（H1/H2/H3/H4、2000/200 有效行、中文注释、增量格式 ratchet、20 Hz 锁步与渲染线程状态归属）不借原则放宽。

## Risks / Mitigations

- [等价类真红可能来自测试构造错误] → 逐条核对被测类公开契约与前二十批 `cover-core-*-logic` 的断言口径，属构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按本轮「只新增测试源码」口径不改生产 Java。本批实测真红为 `CUnitType.getCargoCapacity()` 是唯一计算型 getter（固定返回 1 而非构造参数），按公开契约单独断言。
- [`CUnitType` 含 `BufferedImage` 字段] → 构造参数传 null，不初始化 AWT，不启动图形上下文；`EnumSet` / `EnumMap` 参数用固定的 `CBuildingPathingType` / `CUpgradeClass` 空集合，构造只赋值不做元素检查。
- [两个建造能力访问器此前按「依赖约 30 个能力类型」排除] → 按公开契约用反射传 null 参数，逐个断言平凡重载返回 null、读取能力的重载抛 `NullPointerException`，不为约 30 个能力类型造桩。
- [增量格式 ratchet 与编码基线] → 每批同步到 VM 后跑 `python tools/checks/check_java_format.py --base` 与 `python tools/check_all.py`，续行不以字符串字面量开头、TAB 缩进、`else` 与 `}` 同行、import 组内字典序、无未使用 import。
