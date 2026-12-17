# Design

## Context

动机与范围见 `proposal.md` 的 Why，需求契约见 `specs/core-parser-helper-regression-tests/spec.md`。现状与约束（归档 `cover-core-data-logic-packages` 后的只读实测与源码核对）：

- `python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 实测：总行 16.63%（18893/113617）、总分支 9.94%（4511/45379）；手写源码总行 14.75%（13458/91241）、总分支 8.39%（3055/36405）。逐模块含生成源码行：core 9.84%（8110/82441）、shared 26.99%、server 85.07%、jassparser 39.15%、fdfparser 83.07%；手写源码行：core 9.84%、shared 82.31%、server 85.07%、jassparser 46.96%、fdfparser 98.56%。`core` 无 `GENERATED_COVERAGE_FILES` / `GENERATED_COVERAGE_PACKAGES` 排除项，两套口径下分母同为 82441 行 / 34222 分支；按模块下限 `coverageMinimums` 的 `core` 现为 8.8%（经人拍板抬升）。
- `core` 的 JaCoCo XML 有 227 个包、3589 个 `sourcefile`；三批补测候选平台无关低覆盖包（已覆盖行 / 总行、已覆盖分支 / 总分支）：`com/hiveworkshop/rms/parsers/mdlx` 1170/2973、230/4600、63 文件，`com/hiveworkshop/json` 682/1363、374/922、13 文件，`com/etheller/warsmash/util` 835/1345、248/554、37 文件（其中 14 个含 `com.badlogic` / `CSimulation` / LWJGL / AWT 导入，按平台无关判据逐文件排除），`com/etheller/warsmash/units/manager` 394/670、201/458，`abilitybuilder/parser` 158/432、8/12，`units/custom` 409/681、90/364，`datasources` 202/429、89/188，`parsers/w3x/objectdata` 81/322、8/154，`mpq` 44/364、22/206，`casc/trash` 88/312、9/84，`casc/storage` 176/395、54/146，`casc/vfs` 237/436、45/164，`parsers/w3x/doo` 14/161、1/36，`w3e` 22/135、1/36，`unitsdoo` 184/281、23/66。主导洼地 `parsers/jass`（10176 行）与 `viewer5/handlers/w3x/ui`（6763 行）等强依赖 Gdx / OpenGL / `CSimulation` 状态，按 `module-coverage-convergence` 的「高成本模块留待后续批次」排除。
- `core/build.gradle` 已配 `sourceSets.test.java.srcDirs = ["test/"]`、`testImplementation "org.junit.jupiter:junit-jupiter:5.10.2"`、`useJUnitPlatform()`；`core/test/` 现有 62 个 Java 文件（54 个 `*Test.java`），其中 `JSONObjectTest` / `JSONArrayContractTest`、`War3ObjectDataChangesetTest`、`HashLookupTest` / `CompressionContractTest`、`War3MapDooTest` / `War3MapW3eTest` / `War3MapUnitsDooTest`、`MdlxBinaryRoundTripTest`、`W3iValueObjectRoundTripTest`、`TVFSDecoderTest`、`StorageContainerAndBankStreamTest` 等已示范内存流、等价类装配、具名记录器与 `BinaryWriter` / `BinaryReader` / `MdlTokenOutputStream` / Guava 小端流往返断言。
- 可单测性核对：候选包的 `JSONTokener` / `JSONWriter` / `JSONStringer` / `JSONPointer`、`War3ObjectDataChangeset` / `ObjectMap` / `Change` / `ChangeMap` / `WTSFile`、`mpq` 的 `BlockTableEntry` / `HashTableEntry` / `HashLookup`、w3x 的 `Doodad` / `Corner` / `Unit` / `DroppedItem` 等均为具名顶层类，无 Gdx / LWJGL / AWT 导入；可用 `ByteBuffer`、`ByteArrayInputStream` / `ByteArrayOutputStream`、Guava `LittleEndianDataInputStream` / `LittleEndianDataOutputStream` 与内存 `String` 装配并断言字段、写出字节数、token 序列、路径解析结果与失败原因。具名记录器实现既有接口契约即可断言回调次数与顺序。
- 既有门禁：`build.gradle` 的按模块 `coverageMinimums`（core 8.8%、shared 24%、server 75%、jassparser 35%、fdfparser 75%）、`tools/warsmash.py` 的 `COVERAGE_MIN = 0.052` 与 `CHANGED_LINE_MIN = 0.80` / `CHANGED_LINE_MIN_COVERABLE = 20`。新增测试源码位于 `core/test/`，不在 `<module>/src/<package>/<sourcefile>` 的 JaCoCo 映射内，不进入变更行分母。
- 硬约束：可热更 Java 25 语法子集（禁 record / sealed / permits / 紧凑源文件 / 模块导入 / 预览特性）、H1/H2/H3/H4、2000/200 有效行、中文注释、`check_java_format.py` 增量 ratchet（`--base origin/main`）、`check_java_hotswap_shape.py` 与 `check_java_size.py` 全量硬门禁；`assertThrows` 用 try/catch 替代，不用 lambda 与匿名类。不新增 `tools/checks/check_*.py`、不改 CI 步骤、不改 16 项检查数 / 8 维度 / AOT 权威文本与依赖版本线；`git fetch` / `pull` 等远端同步仅程序员手动。
- 用户工作方式偏好：阈值数值逐次人拍板；先起 OpenSpec change 规划、评审后再 apply；运维能力一律收敛到 `tools/warsmash.py`；本地提交后报告 hash 并明确未推送；日常重负载开发在 VirtualBox Debian 13 XFCE VM 上做，本机只做轻量只读查看与文件读写（VM 副本需按 `git ls-files` 清单归一化 LF 并建最小 git 基线，否则门禁全红）。

## Goals / Non-Goals

**Goals:**

- 把 `core` 内剩余平台无关手写逻辑包的行/分支覆盖率显著抬升，形成「按包选点可重复推进」的第三批次样例；用内存字节数组、文本流与具名记录器断言往返字段、默认值、分派结果、回调次数与失败原因。
- 以测促修：等价类真红先核对契约，确认生产缺陷才做最小等价改写并逐个本地提交。
- 同时实测含生成源码与手写源码两套分母，只报实测与相对结论，明确两套分母差异来自其它模块的生成源码；冻结面、既有门禁与确定性不变。

**Non-Goals:**

- 不为凑行数补无断言的「触达型」测试，不给需图形上下文、OpenGL 扩展、`Gdx.input`、`CSimulation` 状态、真实端口或正版资产的包补测，不改生产 Java 源码以外的实现（缺陷修复除外）。
- 不设「项目整体 80%」目标，不改 `GENERATED_COVERAGE_FILES` 或按模块门禁分母，不把 `core` 整模块收敛写成已达成的目标。
- 不新增框架或依赖，不改 `build.gradle` 的 JaCoCo 配置、不新增 CI 步骤、`tools/checks/` 脚本或 AOT 元数据；不为新增测试启动真实网络服务或加载地图资产。

## Decisions

### D1 沿用前两轮的按包选点判据，把选点面收口到解析辅助与存档 / 压缩辅助包

判据：排除生成源码后的零覆盖 / 低覆盖手写包、按未覆盖行数排序、平台无关（无 Gdx / LWJGL / AWT / `CSimulation` 导入）、`core/test/` 已有 JUnit 5 与内存装配基建。主选 `com/hiveworkshop/json`、`units/custom`、`mpq`、`parsers/w3x/doo` / `w3e` / `unitsdoo` / `objectdata`、`casc/trash` / `storage` / `vfs` 与 `abilitybuilder/parser` 的剩余分支，辅以 `mdlx` 剩余模型块与 `util` 中平台无关文件；这些包合计未覆盖行逾 4000 行且已有 9 个相关测试文件可复用装配手法。
- 备选：把 `core` 作为第五个收敛模块。**不采纳**——82441 行手写源码、主导洼地强依赖图形上下文与 `CSimulation` 状态，违背主规格「高成本模块留待后续批次」，且需人拍板放宽规格。
- 备选：只在 `com/hiveworkshop/rms/parsers/mdlx` 内深挖剩余 1803 行。**不采纳为主选**——剩余多为机械拆分大类（`MdlxParticleEmitter2.java` 约 69KB 等）装配成本高，上一轮已覆盖 1170/2973 行与 230/4600 分支；按 D3 分三批、以实测决定深度，只把低装配成本的剩余块列为辅助。

### D2 用内存字节数组、文本流与具名记录器断言语义

用 `BinaryWriter` / `BinaryReader`、`MdlTokenOutputStream` / `MdlTokenInputStream`、`ByteBuffer`、Guava 小端流与内存 `String` 装配 JSON 值、w3x 值对象、压缩 / 存档辅助类，断言字段往返、写出字节数、token 序列、路径解析结果、默认值与失败原因；具名记录器实现既有接口契约即可断言回调次数与顺序。不加载 `.w3x` 或正版资产、不启动 `WarsmashGdxMapScreen`、不引入线程调度或图形上下文。
- 备选：用 Mockito 等新框架生成记录器。**不采纳**——需新增依赖、许可与 roadmap 记录，且具名顶层类已足够覆盖契约并满足 H1 一文件一主体。
- 备选：从真实 MPQ / CASC / `.w3x` 资产走完整解析链做集成测试。**不采纳**——需正版资产与文件 IO，且断言的是资产内容而非本轮目标的平台无关逻辑语义。

### D3 三批推进，每批以门禁与构建验证

1. 文本流与 JSON 批：`JSONTokener` / `JSONWriter` / `JSONStringer` / `JSONPointer` 的 token 序列、写出文本与失败原因，`com/hiveworkshop/json` 剩余值对象分支。
2. 值对象与存档 / 压缩批：`units/custom` 的 changeset / `ObjectMap` / `WTSFile`、`mpq` 的块表 / 哈希表 / `HashLookup` 与压缩分支、`parsers/w3x/doo` / `w3e` / `unitsdoo` 值对象的小端流往返与默认值。
3. 剩余平台无关洼地批（视实测决定深度）：`casc/trash` / `storage` / `vfs`、`abilitybuilder/parser` 与 `util` 中无需图形状态的分支，`mdlx` 低装配成本剩余块。
每批结束跑 `./gradlew core:test`、`python tools/checks/check_java_format.py --base origin/main`、`python tools/check_all.py`、`./gradlew build` 与 `python tools/warsmash.py coverage --exclude-generated`。

### D4 真红按契约核对，生产缺陷最小等价改写并逐个提交

断言失败先核对被测类的公开契约与上游语义：属测试构造错误的按契约修正断言，不放宽；确认为生产缺陷的做最小等价改写（不改 20 Hz 步长、不引入未播种 RNG / 墙钟时间 / 线程调度），每个缺陷一个中文本地提交并报告 hash（明确未推送）。触及生产 Java 源码时按增量 ratchet「改动到哪个文件就收敛哪个文件」一并收敛存量格式问题。

### D5 两套分母实测与阈值拍板

收敛后同时记录 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 的逐模块与总行/分支数值，只报实测与相对变化；明确 `core` 在两套口径下分母同为 82441 行 / 34222 分支，两套总行分母（113617 / 91241）与总分支分母（45379 / 36405）的差异来自其它模块的生成源码，不是本模块的质量变化。`core` 按模块下限（现 8.8%）是否抬升**待人拍板**；拍板则同步 `coverageMinimums` 与 `docs/development/build-and-test.md` 并重新实测，未拍板则保持常量并在文档如实说明待拍板状态。不把门禁通过写成覆盖率达标，也不改 `COVERAGE_MIN` 与变更行门禁常量。

### D6 文档与冻结面口径

`docs/development/build-and-test.md` 的「测试现状」与「测试覆盖率」小节补本轮选点口径、三批补测、两套分母实测与「分母差异不是质量变化」口径、变更行门禁分母不受影响、CI 不自动执行 ops 链门禁的披露，维护 `last_updated` 与四向 See also。`git diff --stat` 不得含 `tools/checks/`、`.github/workflows/`、冻结脚本、AOT 元数据与依赖版本线。

## Risks / Trade-offs

- [选点面仍大：主选包合计未覆盖行逾 4000 行，`JSONTokener.java`、`War3ObjectDataChangeset.java`、`MPQArchive.java` 等转写产物装配成本较高] → 按 D3 分三批、以实测决定补测深度，不强行覆盖每个分支；单类 ≤2000 / 单方法 ≤200 有效行仍适用于测试源码。
- [部分辅助包（mpq / casc / datasources）需要文件路径或真实文件 IO] → 只用内存字节数组、`ByteArrayInputStream` 与已有 stub 装配，涉及真实端口或资产的路径如实留为未覆盖，不伪造通过。
- [记录器规模：具名顶层类各自独立文件、体量较大但属测试源码，不进生产行分母] → H1 一文件一主体与中文注释、增量 ratchet 仍适用。
- [变更行门禁：只加测试源码不进分母，`verify` 链仍会跑既有 `COVERAGE_MIN` 与变更行判定] → 若将来改动生产源码，需按 `CHANGED_LINE_MIN = 0.80` 补测相应变更行。
- [脚本与门禁冻结：CI 现有 14 个 run 步骤不跑 `warsmash.py coverage` / `verify`] → 本轮文档与门禁口径与既有 `COVERAGE_MIN` 一致，属于本地 ops 链的实测记录。

## Migration Plan

无数据或配置迁移。实施顺序：选点复核（D1）→ 三批内存装配测试（D2/D3）→ 真红核对与逐个提交（D4）→ 两套分母实测与阈值拍板（D5）→ 文档同步（D6）→ 集成验收（`python tools/check_all.py`、`python tools/warsmash.py check` / `verify`、`./gradlew build`、`openspec validate --strict cover-core-remaining-logic-packages`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`）→ 本地提交（不推送）。回退策略：三批测试与文档同步分别是独立本地提交，可分别 revert；无生产缺陷时不产生缺陷提交。

## Open Questions

- `core` 按模块下限的抬升值待人拍板；拍板前不改 `coverageMinimums`，该数值不影响测试内容、方案与任务拆分。

## Architecture Principles Compliance

- **SRP**：测试按文本流 / JSON、值对象与存档压缩、剩余洼地三批分组，每组只断言一类语义；不修改生产类的职责边界，触及且方向正确。
- **OCP**：通过新增测试源码扩展验证面，不改 `core/build.gradle` 的测试接线与 JaCoCo 配置，触及。
- **LSP**：不新增生产继承层次，具名记录器实现既有接口契约，未触及。
- **DIP**：测试依赖内存字节数组与文本流抽象，不依赖具体图形上下文或资产，触及且方向正确。
- **ISP**：不新增或拆分接口，未触及。
- **LoD**：断言只取装配结果与记录器事件值，不深入被测类内部协作对象，触及。
- **CARP**：复用既有 `JSONObjectTest` / `War3ObjectDataChangesetTest` / `HashLookupTest` / `War3MapDooTest` / `MdlxBinaryRoundTripTest` 的装配手法，不引入新框架，触及且方向正确。
- 以上原则均不用于放宽 Java 源码门禁（可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行）、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。
