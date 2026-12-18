# Design

## Context

见 `proposal.md` 的 Why：`cover-core-mdx-sequence-and-dispatch-logic` 归档后六模块含生成源码总行 21.98%（26055/118563）、总分支 16.39%（7822/47711），手写源码总行 21.44%（20620/96187）、总分支 16.43%（6366/38737）。逐模块含生成源码行/分支实测：`core` 15.93%（13131/82441）/ 12.11%（4145/34222）、`shared` 26.99%（5830/21603）/ 19.80%（1651/8337）、`server` 85.07%（940/1105）/ 79.39%（262/330）、`jassparser` 50.66%（3485/6879）/ 33.24%（743/2235）、`fdfparser` 83.07%（1320/1589）/ 72.55%（185/255）、`desktop` 27.27%（1349/4946）/ 35.85%（836/2332）；手写源码逐模块：`shared` 82.31%（1098/1334）/ 84.70%（310/366）、`server` 85.07%（940/1105）/ 79.39%（262/330）、`jassparser` 60.77%（3485/5735）/ 52.51%（743/1415）、`fdfparser` 98.56%（617/626）/ 97.22%（70/72）、`desktop` 27.27%（1349/4946）/ 35.85%（836/2332）。`coverageMinimums` 对 core 取 `8.8`，`COVERAGE_MIN` 为 5.2%，`changed-line-coverage-gate` 分母仍为 0/0 并 `SKIP`。六模块未覆盖行/分支总数为 `core` 69310/30077、`desktop` 3597/1496、`jassparser` 3394/1492（含 ANTLR 生成源码，手写口径 2250/672）、`server` 165/68、`shared` 236/56、`fdfparser` 269/70（含 ANTLR 生成源码，手写口径 9/2）。

在 VM 的 `core/build/reports/jacoco/test/jacocoTestReport.xml` 上按 `package` 与 `sourcefile` 复核，并按「源码无 Gdx / LWJGL / AWT / Swing / CSimulation / 真实文件/GL 依赖」筛出干净文件，本批主选 13 个包、161 个干净文件、1741 行 / 662 个分支：

| 包 | 干净文件 | 未覆盖行 | 未覆盖分支 | 主导文件 |
| --- | --- | --- | --- | --- |
| `simulation/players` | 25 | 224 | 32 | `CPlayerColor` 30/4、`CRaceManager` 28/22 |
| `simulation/abilities/types/impl`（残余） | 31 | 227 | 0 | 各 `CAbilityType*LevelData` 16~22 行 |
| `simulation/abilities/types/definitions/impl` | 38 | 205 | 4 | `AbstractCAbilityTypeDefinition` 18/4 |
| `units/manager`（残余） | 5 | 172 | 194 | `MutableObjectDataMutableGameObject` 112/135、`MutableObjectData` 59/59 |
| `simulation/behaviors/build` | 2 | 155 | 6 | `AbilityDisableWhileUpgradingVisitor` 78/4、`AbilityDisableWhileUnderConstructionVisitor` 77/2 |
| `com/hiveworkshop/json`（残余） | 13 | 153 | 153 | `JSONObject` 109/114、`JSONArray` 25/21 |
| `simulation/abilities` | 9 | 128 | 24 | `GetAbilityByRawcodeVisitor` 56/24、`COrderButton` 40/0 |
| `simulation/unit` | 9 | 105 | 8 | `CUnitTypeJass` 30/0、`NonStackingStatBuff` 15/0 |
| `units`（残余） | 7 | 85 | 94 | `HashedGameObject` 50/67 |
| `parsers/w3x/objectdata`（残余） | 2 | 82 | 66 | `Warcraft3MapObjectData` / `Warcraft3MapRuntimeObjectData` 各 41/33 |
| `parsers/jass/triggers` | 13 | 81 | 12 | `StringList` 14/4、`TriggerCondition` 8/0 |
| `mpq/compression`（残余） | 2 | 80 | 61 | `Compression` 80/61 |
| `simulation/config`（残余） | 5 | 44 | 8 | `War3MapConfig` 34/8 |

可单测性核对：`CPlayerColor` / `CRaceManager`（`addRace` / `build` / `get` / `tryGet` / `getRacePreference*`）与 `CRaceManagerEntry` 是内存管理器；`StringList` / `TriggerCondition` / `NonStackingStatBuff` / `CUnitTypeJass` / `COrderButton` 与 27 个剩余 LevelData 是纯值对象；`AbilityDisableWhile*Visitor` 与 `GetAbilityByRawcodeVisitor` 可用具名内存记录器断言分派；`MutableObjectData` / `JSONObject` / `JSONArray` / `HashedGameObject` / `Compression` 与对象数据容器已有 `MutableObjectDataFixture`、`RecordingMutableObjectDataChangeListener`、`CompressionContractTest`、`ObjectDataContainersContractTest` 等成熟基建，可在既有断言之外补不同等价类，不重复既有断言。

其余模块：`core` 的 `parsers/jass`（10176 行）、`viewer5/handlers/w3x/ui`（6754 行）、`simulation`（6120 行）、`parsers/fdf`（1424 行的 `GameUI` / `GameUIInflatePart*`）按 `module-coverage-convergence` 主规格记为「高成本模块留待后续批次」；`casc/{trash,storage,vfs}`、`MPQArchive` / `MpqDataSource` / `CascDataSource` 按既有「需真实文件路径、内存 `Storage` 桩与合法 TVFS 二进制根内容」口径排除；`com/hiveworkshop/rms/parsers/mdlx` 剩余分支主要来自 `readMdl` 机械拆分遗留的 `throw new IllegalStateException("unreachable")` 死代码；`viewer5/handlers/mdx` 的 `SdSequence` / `AnimatedObject` / `GenericObject` 经 `Sd` 依赖 `MdxModel` 图形上下文；`simulation/util` 转发类需 `CommandErrorListener` / `UiSoundLookup` / `AudioContext` / `RenderUnit` 多个接口桩且仅 8 个分支，视实测决定深度。`desktop` 剩余需音频设备、LWJGL / Swing 窗口、`io/nayuki/flac/app` 的真实文件与 GUI，且 FLAC app/高阶编码路径已被 `cover-desktop-flac-remaining-logic` 列为 Non-Goals；`server` 剩余 165 行中 `InRAMUserManager` 走 `users.db` 文件副作用、`HostedGame` 走临时文件、main 与 bootstrap 走真实端口；`shared` 剩余主要是 protoc 生成源码与 `WarsmashServer` 的 UDP 端口；`jassparser` 主导剩余是 ANTLR 生成的 `JassParser.java`（1700 行），其余约 550 行已深挖；`fdfparser` 手写口径 98.56%。重负载（Gradle 构建、单测、覆盖率实测、`check_all.py`）按既有约定只在 Debian 13 XFCE VM 上跑；本机只做文件读写、只读 git 查看与 `openspec validate` / `warsmash.py check` 等轻量门禁。

## Goals / Non-Goals

**Goals:**

- 在 `core/test/` 新增一批断言型、无设备、无窗口、无资产、无真实文件的玩家/触发器/技能值对象小包与上批残余深水等价类回归单测。
- 让 `core` 的覆盖数在六模块汇总与手写源码诊断视图下如实增长，两套分母同时实测并只报相对结论。
- 保持 16 项门禁、8 维度、CI 步骤、`COVERAGE_MIN`、`coverageMinimums`、AOT 元数据、依赖版本线与所有既有阈值不变。

**Non-Goals:**

- 不抬升 `core` 的按模块行覆盖率下限；阈值抬升仍须人拍板，本轮只报实测。
- 不补 `parsers/fdf` 的 `GameUI` inflate 链、`casc` 存储层、`MPQArchive` / `MpqDataSource` / `CascDataSource` 的真实文件路径与 TVFS 二进制根路径，也不补 `parsers/jass` / `viewer5` / `simulation` 高成本模块与 `rms/parsers/mdlx` 机械拆分死代码；不重复前九批已覆盖的等价类。
- 不改生产 Java 源码，不加载正版 War3 资产与地图。

## Decisions

### D1：选 `core` 第十批的玩家/触发器值对象小包 + 上批残余深水，而非其他 Gradle 模块

按 VM 复核，此前九批从未选过的 `simulation/players`、`parsers/jass/triggers`、`simulation/unit`、`simulation/abilities` 等小包共约 1169 行 / 94 分支全部为枚举、值对象与内存管理器；上批 12 包残余 572 行 / 568 分支虽是深水等价类，但装配基建成熟、分支价值高。两组合计 1741 行 / 662 分支，且 `core/test/` 已有 `MutableObjectDataFixture`、`CompressionContractTest`、`ObjectDataContainersContractTest` 等成熟基建，是当前边际收益/装配成本比最合理的下一批。替代方案：换到 `desktop`（需设备/GUI/真实文件）、`server`（`users.db` 与真实端口）、`shared`（生成源码与 UDP 端口）、`jassparser`（ANTLR 生成源码主导且已深挖）、`fdfparser`（手写 98.56%）；或继续 `core` 高成本包（需图形上下文、`CSimulation` 状态、真实文件或 TVFS 二进制根）。本轮主选与前九批断言不重叠的值对象与残余等价类。

### D2：只新增 `core/test/` 源码，复用既有测试接线与六模块汇总

`core/build.gradle` 已有 JUnit 5.10.2 的 `sourceSets.test.java.srcDirs` 与 `useJUnitPlatform()`；根 `build.gradle` 的 `allprojects` 已给 core 应用 jacoco，`coverageMinimums` 取 `8.8`；`tools/warsmash.py` 的 `COVERAGE_MODULES` 已含 core。替代方案：改接线、改模块清单或改阈值常量——都会改动版本化口径并需人拍板，本轮不做。

### D3：用内存装配 + 失败等价类断言，而不是只触达行或加载文件

值对象侧：用固定字段、枚举与内存表断言 `CPlayerColor` / `CRaceManager` / `StringList` / `TriggerCondition` / `NonStackingStatBuff` / `CUnitTypeJass` / `COrderButton` / 剩余 LevelData 与技能定义类的字段往返、默认值、分派结果与英文失败原因。残余侧：用既有 fixture 与固定内存输入断言 `MutableObjectData` 的变更通知与等级排序、`JSONObject` / `JSONArray` 的剩余 option 与转换、`HashedGameObject` 索引与列表视图、`Compression` 掩码分派、对象数据容器 `loadWTS` 之外的剩余分支。替代方案：加载真实 `.w3x` 或正版资产——违反无文件副作用、无设备与可复现约束；只调用方法不看结果——不满足既有「断言型回归」契约。

### D4：两套分母实测，阈值常量全部不动

在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`core` 的行/分支覆盖数，明确含生成源码与手写源码两套分母都保持不变、总行百分比变化只来自新增测试覆盖的行；`COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 core 仍取 8.8，`changed-line-coverage-gate` 的分母仍为 0/0 并 `SKIP`。替代方案：按实测抬升 core 下限——需人拍板，本轮不做；也不把门禁通过写成整体覆盖率达标。

### D5：不引入新依赖、新脚本与新门禁

JUnit 5.10.2 已是仓库版本化稳定线；不新增 `.sh` / `.ps1` / `.bat` / `.cmd`，不新增 `tools/checks/check_*.py`，运维能力仍只在 `tools/warsmash.py` 内既有子命令上跑。新测试源码用 TAB 缩进、中文注释、UTF-8 无 BOM / LF / 末尾换行、无 lambda 与方法引用、无匿名类与 switch、一文件一顶层类型、有效行远低于 2000/200；`assertThrows` 用 try/catch 等价改写，具名装配辅助类独立文件以守 H1。

## Architecture Principles Compliance

本轮只新增测试源码，不改生产 Java：SRP（每个测试文件聚焦一个被测类或一组同契约类）、OCP（复用既有 fixture 与具名装配辅助类，不改被测类）、LSP / DIP / ISP（断言走公开接口与内存实现，不引入新抽象）、LoD（只调用被测类公开方法与固定输入）、CARP（固定输入与具名记录器组合，不用继承桩）均不被破坏；正确性 > 可读性 > 为原则而抽象，项目级硬约束（H1/H2/H3/H4、2000/200 有效行、中文注释、增量格式 ratchet、20 Hz 锁步与渲染线程状态归属）不借原则放宽。

## Risks / Mitigations

- [等价类真红可能来自测试构造错误] → 逐条核对被测类公开契约与前九批 `cover-core-*-logic` 的断言口径，属构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按本轮「只新增测试源码」口径不改生产 Java。
- [残余深水等价类与既有断言重叠] → 先复核既有测试文件覆盖的行为，只补未被断言的分支与失败原因，不写只触达行的空测试。
- [`AbilityDisableWhile*Visitor` 与 `GetAbilityByRawcodeVisitor` 可能依赖 CSimulation] → 逐文件复核 import 与构造链，触到 `CSimulation` / 图形上下文的按 D1 排除并记录在 design。
- [增量格式 ratchet 与编码基线] → 每批同步到 VM 后跑 `python tools/checks/check_java_format.py --base` 与 `python tools/check_all.py`，续行不以字符串字面量开头、TAB 缩进、无未使用 import、`else` 与 `}` 同行。
