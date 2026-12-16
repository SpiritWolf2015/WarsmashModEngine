# Design

## Context

动机与范围见 `proposal.md` 的 Why，需求契约见 `specs/core-mdlx-logic-regression-tests/spec.md`。现状与约束（本机只读实测与源码核对）：

- `python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 实测：总行 13.43%（15258/113617）、总分支 7.83%（3555/45379）；手写源码总行 10.77%（9823/91241）、总分支 5.77%（2099/36405）。逐模块含生成源码行：core 5.43%（4475/82441）、shared 26.99%、server 85.07%、jassparser 39.15%、fdfparser 83.07%；手写源码行：core 5.43%、shared 82.31%、server 85.07%、jassparser 46.96%、fdfparser 98.56%。`core` 无 `GENERATED_COVERAGE_FILES` / `GENERATED_COVERAGE_PACKAGES` 排除项，两套口径下分母同为 82441 行 / 34222 分支。
- `core` 的 JaCoCo XML 有 227 个包、3589 个 `sourcefile`，其中 185 个包零行覆盖；主导洼地 `com/etheller/warsmash/parsers/jass` 0/10176 行（1029 个文件、5766 处 `com.badlogic` / `CSimulation` 导入）、`viewer5/handlers/w3x/ui` 9/6763、`viewer5/handlers/w3x/simulation` 331/6451、`viewer5/handlers/mdx` 0/3330、`viewer5/handlers/w3x` 0/3107、`parsers/fdf/frames` 0/2185 等，强依赖 Gdx / OpenGL / `CSimulation` 状态，按 `module-coverage-convergence` 的「高成本模块留待后续批次」排除。
- 按「图形 / 状态导入数为 0」筛出的平台无关洼地（按未覆盖行数降序）：`com/hiveworkshop/rms/parsers/mdlx` 69/2973 行、13/4600 分支（63 个文件）、`com/hiveworkshop/json` 432/1363 行、258/922 分支、`com/etheller/warsmash/units/manager` 109/670、`simulation/abilitybuilder/parser` 7/432、`com/hiveworkshop/blizzard/casc/vfs` 30/436、`com/hiveworkshop/blizzard/casc/storage` 18/395、`com/etheller/warsmash/datasources` 60/429、`parsers/w3x/w3i` 27/388、`parsers/w3x/objectdata` 40/322、`com/hiveworkshop/blizzard/casc/trash` 0/312、`mpq/compression` 0/187、`mpq/compression/huffman` 0/180、`com/hiveworkshop/rms/parsers/mdlx/mdl` 39/216、`com/hiveworkshop/rms/parsers/mdlx/timeline` 0/128；平台无关零覆盖包共 31 个。
- `core/build.gradle` 已配 `sourceSets.test.java.srcDirs = ["test/"]`、`testImplementation "org.junit.jupiter:junit-jupiter:5.10.2"`、`useJUnitPlatform()`；`core/test/` 现有 35 个测试文件，其中 `MdlxBinaryRoundTripTest` 已示范用 `BinaryWriter` / `BinaryReader` / `MdlTokenOutputStream` 做 `MdlxExtent` / `MdlxSequence` 的内存字节数组与 MDL 文本往返断言，`War3ObjectDataChangesetTest`、`JSONObjectTest`、`SlkFileTest` 等示范内存流与等价类装配。
- 可单测性核对：`MdlxBlockDescriptor` / `MdlxModel` / 各 `Mdlx*` 块、`Mdlx*Timeline` 与 descriptor、`MdlTokenInputStream` / `MdlTokenOutputStream` / `MdlUtils`、`com/hiveworkshop/json`、`mpq/compression`、`casc/vfs` 与 `storage` 均为具名顶层类，无 Gdx / LWJGL / AWT 导入；可用 `BinaryWriter` 内存缓冲、`ByteBuffer` 与 `String` 文本流装配并断言字段、写出字节数、token 序列与失败原因。具名记录器实现既有接口契约即可断言回调次数与失败原因。
- 既有门禁：`build.gradle` 的按模块 `coverageMinimums`（core 4.9%、shared 24%、server 75%、jassparser 35%、fdfparser 75%）、`tools/warsmash.py` 的 `COVERAGE_MIN = 0.052` 与 `CHANGED_LINE_MIN = 0.80` / `CHANGED_LINE_MIN_COVERABLE = 20`。新增测试源码位于 `core/test/`，不在 `<module>/src/<package>/<sourcefile>` 的 JaCoCo 映射内，不进入变更行分母。
- 硬约束：可热更 Java 25 语法子集（禁 record / sealed / permits / 紧凑源文件 / 模块导入 / 预览特性）、H1/H2/H3/H4、2000/200 有效行、中文注释、`check_java_format.py` 增量 ratchet（`--base origin/main`）、`check_java_hotswap_shape.py` 与 `check_java_size.py` 全量硬门禁；`assertThrows` 用 try/catch 替代，不用 lambda 与匿名类。不新增 `tools/checks/check_*.py`、不改 CI 步骤、不改 15 项冻结脚本 / 16 项检查数 / 8 维度 / AOT 权威文本与依赖版本线；`git fetch` / `pull` 等远端同步仅程序员手动。
- 用户工作方式偏好：阈值数值逐次人拍板；先起 OpenSpec change 规划、评审后再 apply；运维能力一律收敛到 `tools/warsmash.py`；本地提交后报告 hash 并明确未推送；日常重负载开发在 VirtualBox Debian 13 XFCE VM 上做，本机只做轻量只读查看与文件读写（VM 副本需按 `git ls-files` 清单归一化 LF 并建最小 git 基线，否则门禁全红）。

## Goals / Non-Goals

**Goals:**

- 把 `core` 内平台无关手写逻辑包的行/分支覆盖率显著抬升，形成「高成本模块内部按包选点」的可复现样例；用内存字节数组、文本流与具名记录器断言往返字段、默认值、分派结果与失败原因。
- 以测促修：等价类真红先核对契约，确认生产缺陷才做最小等价改写并逐个本地提交。
- 同时实测含生成源码与手写源码两套分母，只报实测与相对结论，明确两套分母差异来自其它模块的生成源码；冻结面、既有门禁与确定性不变。

**Non-Goals:**

- 不为凑行数补无断言的「触达型」测试，不给需图形上下文、OpenGL 扩展、`Gdx.input`、`CSimulation` 状态或正版资产的包补测，不改生产 Java 源码以外的实现（缺陷修复除外）。
- 不设「项目整体 80%」目标，不改 `GENERATED_COVERAGE_FILES` 或按模块门禁分母，不把 `core` 整模块收敛写成已达成的目标。
- 不新增框架或依赖，不改 `build.gradle` 的 JaCoCo 配置、不新增 CI 步骤、`tools/checks/` 脚本或 AOT 元数据；不为新增测试启动真实网络服务或加载地图资产。

## Decisions

### D1 沿用 `zero-coverage-logic-regression-tests` 的选点判据，在 `core` 内部按包选点

判据：排除生成源码后的零覆盖 / 低覆盖手写包、按未覆盖行数排序、平台无关（无 Gdx / LWJGL / AWT / `CSimulation` 导入）、`core/test/` 已有 JUnit 5 与内存装配基建。主选 `com/hiveworkshop/rms/parsers/mdlx`（2973 行、63 文件、0 处图形 / 状态导入、已有往返测试），辅以同族 `mdl` / `timeline` 包与 `json` / `mpq/compression` / `casc` 等平台无关洼地。
- 备选：按 `module-coverage-convergence` 判据把 `core` 作为第五个收敛模块。**不采纳**——82441 行手写源码、185 个零覆盖包、主导洼地强依赖图形上下文与 `CSimulation` 状态，违背主规格「高成本模块留待后续批次」与场景，且需要人拍板放宽规格。
- 备选：同时改写 `GENERATED_COVERAGE_FILES` 让分母更好看。**不采纳**——属于改 `tools/warsmash.py` 常量与冻结面，会把口径调整写成质量变化；本轮只如实披露。

### D2 用内存字节数组、文本流与具名记录器断言语义

用 `BinaryWriter` / `BinaryReader`、`MdlTokenOutputStream` / `MdlTokenInputStream`、`ByteBuffer` 与内存 `String` 装配模型块、时间线、token 流与压缩 / 虚拟文件系统辅助类，断言字段往返、写出字节数、token 序列、默认值与失败原因；具名记录器实现既有接口契约即可断言回调次数。沿用 `MdlxBinaryRoundTripTest` 的装配手法，不加载 `.w3x` 或正版资产、不启动 `WarsmashGdxMapScreen`、不引入线程调度或图形上下文。
- 备选：用 Mockito 等新框架生成记录器。**不采纳**——需新增依赖、许可与 roadmap 记录，且具名顶层类已足够覆盖契约并满足 H1 一文件一主体。
- 备选：从真实 MDX/MDL 资产走完整解析链做集成测试。**不采纳**——需正版资产与文件 IO，且断言的是资产内容而非本轮目标的平台无关逻辑语义。

### D3 三批推进，每批以门禁与构建验证

1. MDLX 块与描述符批：各 `Mdlx*Descriptor` 的块标识与分派、`MdlxModel` 的 chunk 装配、`MdlxExtent` / `MdlxSequence` 之外的模型块（bone / helper / camera / light / attachment / event object / collision shape / texture / material / geoset 等）的 `readMdx` / `writeMdx` 往返与默认值。
2. 时间线与 MDL 文本流批：`Mdlx*Timeline` 与 descriptor、`MdlxAnimatedObject`、`MdlTokenInputStream` / `MdlTokenOutputStream` / `MdlUtils` 的 token 读写、块迭代与非法输入等价类，以及 `com/hiveworkshop/rms/parsers/mdlx/mdl` / `timeline` 子包。
3. 平台无关辅助包批（视实测决定深度）：`com/hiveworkshop/json`、`mpq/compression` 与 `huffman`、`com/hiveworkshop/blizzard/casc/vfs` / `storage` / `trash`、`com/etheller/warsmash/datasources` / `units/manager` 中无需真实文件或端口的分支。
每批结束跑 `./gradlew core:test`、`python tools/checks/check_java_format.py --base origin/main`、`python tools/check_all.py`、`./gradlew build` 与 `python tools/warsmash.py coverage --exclude-generated`。

### D4 真红按契约核对，生产缺陷最小等价改写并逐个提交

断言失败先核对被测类的公开契约与上游语义：属测试构造错误的按契约修正断言，不放宽；确认为生产缺陷的做最小等价改写（不改 20 Hz 步长、不引入未播种 RNG / 墙钟时间 / 线程调度），每个缺陷一个中文本地提交并报告 hash（明确未推送）。触及生产 Java 源码时按增量 ratchet「改动到哪个文件就收敛哪个文件」一并收敛存量格式问题。

### D5 两套分母实测与阈值拍板

收敛后同时记录 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated` 的逐模块与总行/分支数值，只报实测与相对变化；明确 `core` 在两套口径下分母同为 82441 行 / 34222 分支，两套总行分母（113617 / 91241）与总分支分母（45379 / 36405）的差异来自其它模块的生成源码，不是本模块的质量变化。`core` 按模块下限（现 4.9%）是否抬升**待人拍板**；拍板则同步 `coverageMinimums` 与 `docs/development/build-and-test.md` 并重新实测，未拍板则保持常量并在文档如实说明待拍板状态。不把门禁通过写成覆盖率达标，也不改 `COVERAGE_MIN` 与变更行门禁常量。

### D6 文档与冻结面口径

`docs/development/build-and-test.md` 的「测试现状」与「测试覆盖率」小节补本轮选点口径、三批补测、两套分母实测与「分母差异不是质量变化」口径、变更行门禁分母不受影响、CI 不自动执行 ops 链门禁的披露，维护 `last_updated` 与四向 See also。`git diff --stat` 不得含 `tools/checks/`、`.github/workflows/`、冻结脚本、AOT 元数据与依赖版本线。

## Risks / Trade-offs

- [收敛面仍大：`com/hiveworkshop/rms/parsers/mdlx` 单包 2973 行 / 4600 分支、`MdlxModel.java` 约 31KB、`MdlxParticleEmitter2.java` 约 69KB、`MdlxLayer.java` 约 22KB 等机械拆分 / 转写产物装配成本较高] → 按 D3 分三批、以实测决定补测深度，不强行覆盖每个分支；单类 ≤2000 / 单方法 ≤200 有效行仍适用于测试源码。
- [部分辅助包（casc / mpq / datasources）需要文件路径或真实文件 IO] → 只用内存字节数组、`ByteArrayInputStream` 与已有 stub 装配，涉及真实端口或资产的路径如实留为未覆盖，不伪造通过。
- [记录器规模：具名顶层类各自独立文件、体量较大但属测试源码，不进生产行分母] → H1 一文件一主体与中文注释、增量 ratchet 仍适用。
- [变更行门禁：只加测试源码不进分母，`verify` 链仍会跑既有 `COVERAGE_MIN` 与变更行判定] → 若将来改动生产源码，需按 `CHANGED_LINE_MIN = 0.80` 补测相应变更行。
- [脚本与门禁冻结：CI 现有 14 个 run 步骤不跑 `warsmash.py coverage` / `verify`] → 本轮文档与门禁口径与既有 `COVERAGE_MIN` 一致，属于本地 ops 链的实测记录。

## Migration Plan

无数据或配置迁移。实施顺序：选点复核（D1）→ 三批内存装配测试（D2/D3）→ 真红核对与逐个提交（D4）→ 两套分母实测与阈值拍板（D5）→ 文档同步（D6）→ 集成验收（`python tools/check_all.py`、`python tools/warsmash.py check` / `verify`、`./gradlew build`、`openspec validate --strict cover-core-mdlx-logic-packages`、`check_java_format.py --base origin/main`、`check_commit_messages.py --base origin/main`）→ 本地提交（不推送）。回退策略：三批测试与文档同步分别是独立本地提交，可分别 revert；无生产缺陷时不产生缺陷提交。

## Open Questions

- `core` 按模块下限的抬升值待人拍板；拍板前不改 `coverageMinimums`，该数值不影响测试内容、方案与任务拆分。

## Architecture Principles Compliance

- **SRP**：测试按 MDLX 块、时间线 / 文本流、平台无关辅助包三批分组，每组只断言一类语义；不修改生产类的职责边界，触及且方向正确。
- **OCP**：通过新增测试源码扩展验证面，不改 `core/build.gradle` 的测试接线与 JaCoCo 配置，触及。
- **LSP**：不新增生产继承层次，具名记录器实现既有接口契约，未触及。
- **DIP**：测试依赖内存字节数组与文本流抽象，不依赖具体图形上下文或资产，触及且方向正确。
- **ISP**：不新增或拆分接口，未触及。
- **LoD**：断言只取装配结果与记录器事件值，不深入被测类内部协作对象，触及。
- **CARP**：复用既有 `MdlxBinaryRoundTripTest` 与 `War3ObjectDataChangesetTest` 的装配手法，不引入新框架，触及且方向正确。
- 以上原则均不用于放宽 Java 源码门禁（可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行）、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。
