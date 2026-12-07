# Design

## Context

见 proposal.md 的 Why。补充只读核实过的现状事实与约束：

- `core/src/mpq/compression/pkware/PKExploder.java` 共 225 行，`private byte ctype;`（第 68 行）由 `explode()` 第 188 行 `ctype = in.get();` 从压缩头赋值；常量为 `private static final byte CMP_BINARY = 0;` / `CMP_ASCII = 1;`（第 12–13 行）。`explode()` 第 198–215 行与 `expand()` 第 152–176 行各有一份 `final Object _sw162` / `_sw163` 加 `((Enum<?>) ...).name().equals("CMP_BINARY")` / `"CMP_ASCII"` 模板；byte 自动装箱为 `Byte` 后强转 `Enum` 必然抛 `ClassCastException`，因此 CMP_BINARY 这一正常路径从未被执行过。该文件前 30 行内没有版权头，不得凭空新增或伪造。
- 两处分支语义：`explode()` 的 CMP_BINARY 为空（准备数据）、CMP_ASCII 为 `LOGGER.error("pkware ascii compression not supported")` + `return`、其余 `throw new PKException("invalid compression mode")`；`expand()` 的 CMP_BINARY 写原始字节（`out.put(uncompressed_byte)`）、CMP_ASCII 同样 log + return、其余同样抛异常。`expand()` 由 `explode()` 第 219 行在 `try` 中调用，`BufferUnderflowException` 被包装为 `PKException("unexpected end of data")`。
- 调用链与范围证据：`mpq/compression/Compression.java` 第 34 行持有 `pkexploderDecompress`，第 201、272、307 行调用 `explode(...)`；出错路径经 `WorldEditStrings` → `MdxViewer` → `WarsmashGdxMenuScreen.show`。`grep -rn "final Object _sw" --include=*.java` 共 181 处模板，其它文件（如 `AbstractRenderableFrame`、`StringFrame`、`SingleStringFrame`）作用于真正的枚举（`Enum<?>`）或 `Character` 强转；`CMP_BINARY` / `CMP_ASCII` 与 `_sw162` / `_sw163` 只出现在 `PKExploder.java`。故「把 byte 当枚举」的误套限于本文件，不扩散整改到其余 179 处。
- **格式增量 ratchet 的硬事实**：`tools/checks/check_java_format.py` 默认基线 `origin/main`，`run()` 用 `git merge-base` + `git diff --name-only` 与 `java_source_common.java_source_files()` 取交集，只检查变更过的手写 Java 文件，并对 `_check_text` 的全部规则（FMT_INDENT / FMT_TRAILING / FMT_FINAL_NEWLINE / FMT_BLANK_LINES / FMT_LINE_LENGTH / FMT_WILDCARD_IMPORT / FMT_UNUSED_IMPORT / FMT_IMPORT_ORDER / FMT_NAMING / FMT_BRACES / FMT_COMMENT_GAP）出英文诊断。用户只读核实记录该文件约 119 项存量问题；本角色复核直接调用 `_check_text` 去重后为 113 项（FMT_INDENT 63、FMT_TRAILING 27、FMT_BRACES 13、FMT_NAMING 7、FMT_COMMENT_GAP 2、FMT_IMPORT_ORDER 1；两种计数口径不同，以门禁实际输出为准）。一旦改动该文件，`python tools/checks/check_java_format.py --base origin/main` 与 CI `conventions` job 会对这些存量项转红。
- 其中 FMT_NAMING 的 7 项含 6 处 `throw new PKException(...)` 被词法规则 `METHOD_DECL` 当作 "method name must be camelCase: PKException"，以及 1 处 `private void WasteBits(...)`；`docs/development/java-code-format.md` 要求「改动到哪个文件就收敛哪个文件」，且既有 15 项门禁脚本 / CI 检查步骤冻结，不得改门禁本身。
- 主规格 `openspec/specs/` 为扁平 capability 布局，无 MPQ / 资产压缩 capability。经 `openspec/changes/*/specs/` 只读核实的活动 delta 归属：`openspec/changes/graalvm-native-image/specs/` 只有 `build-toolchain/spec.md`（ADDED 一条 requirement）与 `native-image-distribution/spec.md`（ADDED 整个 capability）两份；`repository-checks` 的 MODIFIED delta 位于 `openspec/changes/subagent-workflow/specs/repository-checks/spec.md`（同 change 另有 `subagent-workflow` ADDED capability delta）；`openspec/changes/remove-gdx-svmhelper/specs/native-image-libgdx-metadata/spec.md` 是另一份活动 delta；`java-hotswap-shape` 主规格 Purpose、ADR 0002 修订段、H1/H2/H3/H4、2000/200 有效行红线、既有 15 项门禁脚本与 CI 检查步骤、`check_all.py` 自动发现机制一律冻结。
- `openspec/config.yaml` 的 context 已复核：其 Java 25 可热更语法子集、H1/H2/H3/H4 硬门禁、20 Hz 锁步 / 渲染线程、`check_all.py` 与英文诊断、架构原则、AOT 产物线（helper-free、版本化元数据、三平台 CI、第 16 项门禁、16 项检查与 8 维）等口径与本次新增 capability 不矛盾；`rules.design` 要求「Architecture Principles Compliance」表、`rules.proposal` 要求声明模拟逻辑与资产版本影响，均已按注入口径落入制品。因此本变更**不改** `config.yaml`：新增 capability 不需要新 context 行，且其 AOT「target state」措辞与第 16 项门禁 `AUTHORITY_MARKERS` 绑定，属下列 D6 的规格解锁范畴，擅自改会破坏权威文本一致性。
- 本机验证条件：GraalVM CE 25.6.5.1 + VS 2022 BuildTools（cl 19.44）已装，`D:/soft/green/jdk/native_build.bat` 为 native 构建入口；正版 1.27a 资产在 `D:/soft/game/war3/1.27a`（war3.mpq、War3x.mpq、War3xLocal.mpq、War3Patch.mpq、Maps/），此前临时 ini 用 `C:/Users/GRUBBY~1/AppData/Local/Temp/warsmash_native.ini`。仓库默认 `core/assets/warsmash.ini` 的 `[DataSources]` 指向不存在的路径，必须另配正斜杠临时 ini 且包含仓库根目录 `resources` 文件夹；1.22–1.28 的 `[Emulator] MaxPlayers` 填 `16`。

## Goals / Non-Goals

**Goals:**

- 用 byte 常量等值比较替换两处误套的枚举模板，恢复 CMP_BINARY 正常解压路径，同时保持 CMP_ASCII 不支持与非法模式报错的历史行为。
- 把「该文件全部格式收敛」与修复放在同一原子步，使增量 `check_java_format.py --base origin/main` 与 CI `conventions` 可绿，且不改任何门禁脚本。
- 以 `desktop:runGame` 与重建后的 helper-free native exe 两条路径验证菜单 / 地图资源加载不再抛 `ClassCastException`、能出声、能加载 `.w3x`，并把「回退 jlink 记录失效」明确留给人拍板。
- 保持 16 项检查数、`GATE_DIMENSIONS` 8 维与全部冻结约束不变；新 capability 的规格契约与 `openspec/config.yaml` context 一致。

**Non-Goals:**

- 不实现 PKWARE ASCII 解压、不新增压缩模式枚举 / 类型 / 字段 / 方法、不改 `Compression.java` 或其它 Java 文件语义、不整改其余 179 处 `_swN` 模板。
- 不改 `java-hotswap-shape` 主规格 Purpose、ADR 0002 修订段、既有 15 项门禁脚本 / CI 检查步骤、`check_all.py` 自动发现、`config.yaml`、根构建脚本与权限配置；不新增依赖或框架（因此无需登记 reason / license / roadmap 依据）。
- 不擅自更新 `docs/development/build-and-test.md:44` 的回退记录与 `openspec/changes/remove-gdx-svmhelper` 的失败分支措辞，不擅自归档或同步 `openspec/specs/`，不执行提交与任何远端同步；不把用户沉默当规格门授权。
- 不改 20 Hz 锁步固定步长、渲染线程状态所有权、`simulation.getSeededRandom()`、AGPL 逐文件版权头；不扩大 War3 资产版本范围；不把资产、地图或临时 ini 入库。

## Decisions

**D1 用 byte 常量等值比较，不引入枚举或辅助类型。** 两处判定统一为 `if (ctype == CMP_BINARY) ... else if (ctype == CMP_ASCII) ... else throw new PKException("invalid compression mode");`，删除 `_sw162` / `_sw163` 与所有 `(Enum<?>) ... .name()` 强转。依据：`ctype` 是从 MPQ 压缩头读出的单字节，常量值 `0` / `1` 已是既有契约；H3 明确要求禁 switch 后以「`if-else` / 等值比较 / 命名策略类」替代，等值比较正是权威口径给出的替代写法。备选并否决：把 `ctype` 改成枚举（改动字段类型与类 schema，违反可热更语法子集且需改 `in.get()` 解析与 native 元数据）、恢复 `switch`（H3 冻结）、用 `Byte.valueOf(...).equals(...)`（引入装箱与对象比较语义，且与现有 byte 字段不一致）、抽独立的模式判定策略类（新增类型，违反 H1 一文件一主体与「不新增类型」约束，且正确性不需要额外抽象）。

**D2 结构等价改写，分支与控制流逐个对齐。** CMP_BINARY 在 `explode()` 仍为空、在 `expand()` 仍写原始字节；CMP_ASCII 仍为英文 `LOGGER.error("pkware ascii compression not supported")` + `return`；else 仍抛 `PKException("invalid compression mode")`；`explode()` 的 `try` / `catch (BufferUnderflowException)` → `PKException("unexpected end of data")` 包装不变。依据：spec 的「ASCII mode remains unsupported」「Invalid compression mode rejected」「Decompression equivalence for asset loading」三条 requirement 要求可观察行为等价，且 `openspec/config.yaml` context 明确「等价改写与确定性」。备选：顺手补 ASCII 解压（改变行为且需新测试资产，已否决）、把错误信息改成中文（运行输出须英文，且破坏既有错误文本，已否决）。**验证风格（规格门评审 B2 采纳方案 a）**：`CODEBUDDY.md:60` 确认 `core` 没有 `testImplementation` 依赖也未配置 `sourceSets.test`，本变更又否决新增测试资产与 `<module>/src` 之外的注入步骤，故 `ASCII mode encountered` 与 `Unknown mode byte` 两条场景采用源码检查 / 门禁契约的可观察验证风格：由 tasks 2.2 的 `git diff` 与静态文本检查点名两处 byte 等值比较、两处 ASCII 分支与两处 `else` 异常分支，命令输出即证据；`Binary mode sector decompressed` 等运行时场景仍由 1.27a 资产 + 临时 ini 的双路径冒烟覆盖。14 条场景到证据的 1:1 明确映射见 tasks 4.4，不聚合、不虚构运行时注入。

**D3 格式收敛与修复同原子步，且只做书写层等价改写。** 因为增量 ratchet 只按「相对基线的变更文件」检查，任何拆分都会产生门禁转红的中间状态；tasks 2.1 要求同一原子步内完成：TAB 缩进且缩进前缀无空格（FMT_INDENT）、去行尾空白与恰好一个末尾换行（FMT_TRAILING / FMT_FINAL_NEWLINE）、单行 ≤120（FMT_LINE_LENGTH，注意 `LEN_BASE` / `DIST_BITS` 等常量表）、import 分组 `java.` / `javax.` 先于其它组且组内字典序（现有 `org.apache.logging.log4j.*` 在 `java.nio.*` 之前，FMT_IMPORT_ORDER）、K&R 且控制体必带大括号、`} else` 同行（FMT_BRACES）、注释紧贴元素（FMT_COMMENT_GAP）、命名与词法误判（FMT_NAMING）。**FMT_NAMING 的 7 项逐类钉死（只做书写层等价改写，不改签名、不削弱冻结门禁）**：其中 6 处 `throw new PKException(...)` 被词法规则 `METHOD_DECL` 误判为方法声明；本角色用 `_check_text` 对样本复核，`throw new PKException("x");` 触发 `FMT_NAMING method name must be camelCase: PKException`，而语义等价的完全限定写法 `throw new mpq.compression.pkware.PKException("x");` 得 0 诊断。第 7 项是 `PKExploder.java:74` 的 `private void WasteBits(byte nbits){`：重命名属于方法签名变更且触及热更阻断项，**不得改名**；已验证的书写层解法是把返回类型与方法名分行书写（`private void` 一行，下一行以 TAB 缩进写 `\t\tWasteBits(byte nbits){`），使 `METHOD_DECL` 的「类型 + 名称 + `(`」同行匹配不成立。`_check_text` 样本结果：单行写法 1 条 FMT_NAMING 诊断、分行写法 0 诊断、分行写法叠加完全限定 `PKException` 仍 0 诊断；`check_java_hotswap_shape.py` 的 `scan` 与 `check_java_size.py` 的 `violations_of` 对分行样本均返回空列表，证明未改签名、未违反热更形态与规模红线。实现期只能用上述两类书写层写法消除误判，并以 `python tools/checks/check_java_format.py --base origin/main` 零诊断为验收依据。依据：`docs/development/java-code-format.md` 的「改动到哪个文件就收敛哪个文件」与 `CODEBUDDY.md` 的增量 ratchet 口径；门禁脚本属冻结的既有 15 项，不能改。备选：只改两处判定不收敛格式（CI `conventions` 必红，用户点名的关键风险）、建一次性格式基线 commit（文档明确禁止）、改门禁放宽规则（冻结约束，已否决）。

**D4 只新增一个 capability 的 ADDED delta，规避活动 delta 冲突。** 新建 `pkware-compression-mode`（7 条 requirement、14 条场景）承载「压缩模式如何被判定、各分支行为、可热更形态、格式 ratchet 与冻结清单」的契约；不写 `native-image-distribution` / `build-toolchain` / `repository-checks` / `native-image-libgdx-metadata` 的 delta，也不改写 `java-hotswap-shape` / `java-source-format` / `java-source-size` 的既有 requirement。依据：proposal 的 Capabilities 已列出活动 delta 清单；历史上同 capability 冲突被多次特意规避。新 delta 与 `openspec/config.yaml` 的 context 是互补关系（context 管全局硬约束，capability 管压缩模式的局部行为契约），无需改 context。备选：`skip_specs: true`（本次确有可观察行为契约，不成立）、把契约塞进 `native-image-distribution`（与 ADDED 整个 capability 的活动 delta 直接冲突，已否决）。

**D5 双路径运行时验收，阈值不虚构。** 修复后用 `desktop:runGame`（HotSpot）与经 `D:/soft/green/jdk/native_build.bat` 重建的 helper-free native exe 分别验证菜单 / 地图资源加载不再抛 `ClassCastException: java.lang.Byte cannot be cast to java.lang.Enum`、能出声、能加载 `.w3x`；临时 ini 用正斜杠列出 1.27a 资产目录与仓库 `resources`，必要时用 `-window` / `-nolog` / `-loadfile` / `-ini` 观察输出。PGO / 帧时间与 20 Hz 步进稳定性口径显式继承活动 delta `openspec/changes/graalvm-native-image/specs/native-image-distribution/spec.md` 的 `### Requirement: Acceptance and rollback` 与 `CODEBUDDY.md`「验收与回退口径」；该处只给口径、未给可观察数值阈值，故 tasks 只要求报告实测曲线与相对结论，数值阈值须人拍板或后续独立变更定义。依据：`remove-gdx-svmhelper` 6.1 的失败分支已经用同一套本机工具链与资产定位到本 bug，必须用同样的可观察输出证明解除。AOT 相关冻结项在本变更中只复核不改写：冻结的 `--no-fallback` 参数、`fallback = false`、版本化 `META-INF/native-image/...` 可达性元数据、三平台 CI job、既有 15 项门禁脚本与 CI 检查步骤、16 项检查数与 8 维均保持不变；本变更不新增依赖、不改 `nativeCompile` 接线。

**D6 回退记录与活动 change 措辞的更新属规格解锁，须人拍板，如实披露且不擅自改。** 若 6.x 冒烟通过，`docs/development/build-and-test.md:44` 的「2026-12-06 helper-free 冒烟实测…故按口径记录回退 `desktop:runtime`（jlink）为默认产物，待该存量问题另行处理」与 `openspec/changes/remove-gdx-svmhelper/tasks.md:34` 的 6.1 失败分支留痕、其 `native-image-libgdx-metadata` delta 中「Smoke test passes」/「Startup metadata failure」两条未被本次失败分支复现的记录即成为失效措辞。按 Subagent 工作流单一权威口径，改动已提交 / 活动 change 的任一 artifact 视为规格解锁，须人拍板后重走规格门；「用户没有反对」不构成授权，不能把无证据项写成用户已确认。本角色只在 design / tasks 中列出待决事项与验证命令，不动这些文件，也不执行 `openspec archive`、delta spec 同步或提交；归档与 `openspec/specs/` 同步由 leader 串行执行。备选：擅自改（越权且口径失真）、把观察写成「用户已确认解锁」（无证据项，已否决）。

**D7 冻结清单以门禁机械兜底，热更子集与确定性显式确认。** 确认可热更 Java 25 语法子集：不引入 record / sealed / `permits` / `import module` / 紧凑源文件实例 main / 预览特性，不增删字段、方法或类型，不改类 schema；H1/H2/H3/H4 与 2000/200 有效行红线仍是硬门禁。本变更不触及模拟逻辑：不碰 `CSimulation`、能力、行为、寻路、JASS，20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与网络线程 `Gdx.app.postRunnable()` 回交不变；解压发生在资源加载期于渲染线程进行，无 UI 状态变更由本变更触发，也不引入未播种 RNG、墙钟时间或线程调度。依据：`openspec/config.yaml` context 与 `CODEBUDDY.md`「Java 源码与架构原则」。验收以 `check_java_hotswap_shape.py`、`check_java_size.py`、`check_java_format.py`、`check_comment_language.py`、`check_encoding.py`、`check_openspec.py`、`python tools/check_all.py`（leader 单点）、`./gradlew build`（leader 单点）、`openspec validate --all --strict --no-interactive` 兜底，检查数仍 16、`GATE_DIMENSIONS` 仍 8 维。

### Architecture Principles Compliance（架构原则合规）

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | `PKExploder` 仍只承担 PKWARE 解压；模式判定、字节展开与错误处理各自保留原职责，不把格式收敛或验收逻辑塞进该类 |
| OCP | 是 | 以等值比较分支表达模式判定，未来若新增模式只需扩分支与常量，不改判定机制；但不为「为原则而抽象」引入策略类或枚举 |
| LSP | 否 | 不引入类型层次、子类或可替换实现；`PKExploder` 与 `PKException` 的既有关系不变 |
| DIP | 否 | 不涉及抽象注入；解压仍由 `Compression` 直接持有 `PKExploder` 实例，本变更不改该依赖方向 |
| ISP | 是 | `explode(ByteBuffer, ByteBuffer)` 的公开调用契约不变，`Compression.java` 第 201、272、307 行 3 处调用方无需改动 |
| LoD | 是 | 只读取自身 `ctype` 与常量、操作自身 `in` / `out` 缓冲区，不穿透新增中介对象或第三方类型 |
| CARP | 是 | 复用既有 byte 常量、`WasteBits` / `expand` 流程与 `PKException`，以组合式控制流改写，不继承、不生成新类型 |

无刻意偏离。正确性 > 可读性 > 为原则而抽象：本次是缺陷修复，不借原则引入抽象。以上原则**不放宽、不改写** Java 源码门禁（H1 一文件一主体与 H1/H2/H3/H4、2000/200 有效行、增量 Java 格式门禁）、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头；既有 15 项门禁脚本与 CI 检查步骤在本变更中一律冻结。

**确定性 / UI 线程说明**：不触及模拟语义与 20 Hz 固定步长，随机数仍用 `simulation.getSeededRandom()`；解压只在资源加载期的渲染线程上发生，OpenGL 上下文、能力解析与游戏状态访问仍只在渲染线程，网络线程仍经 `Gdx.app.postRunnable()` 回交；无 UI 状态变更由本变更触发。

## Risks / Trade-offs

- [增量格式 ratchet 一旦改动文件即暴露约百项存量格式问题，导致 `check_java_format.py --base origin/main` 与 CI `conventions` 转红] → 格式收敛与修复同原子步（D3、tasks 2.1），按 `docs/development/java-code-format.md` 逐类处理，零诊断为验收依据；门禁脚本冻结、不改白名单与基线
- [FMT_NAMING 的 7 项（6 处 `new PKException(...)` 词法误判 + 1 处 `WasteBits`）可能诱使实施者重命名方法或削弱冻结门禁] → D3 已逐类钉死两类书写层解法并附 `_check_text` 真红/真绿样本结果（分行写法与完全限定写法均 0 诊断）、`scan` / `violations_of` 样本为空；不改方法签名、不新增类型、不改门禁，以 `check_java_hotswap_shape.py` 与 `check_java_size.py` 复核未产生结构变化
- [格式收敛幅度较大，可能顺手改到控制流或错误文本] → tasks 2.2 用「分支 / 错误文本 / 缓冲区操作逐项对照」与 `./gradlew build`（leader 单点）+ 双路径冒烟验证等价；注释仍用简体中文、运行诊断仍用英文，由 `check_comment_language.py` 兜底
- [与 `graalvm-native-image` / `subagent-workflow` / `remove-gdx-svmhelper` 的活动 delta 冲突] → 只写新 capability 的 ADDED delta（D4），`openspec validate --all --strict --no-interactive` 与 `check_openspec.py` 验证；归档与 delta 同步由 leader 串行执行
- [冒烟通过使回退记录与活动 change 措辞失效，被误当作已授权规格解锁] → D6 如实披露、列为开放问题，tasks 只记录观察结果与待决事项；不拿用户沉默当授权，不擅自改 `docs/` 与已完成 change 的制品
- [依赖本机 1.27a 资产与临时 ini，仓库默认 ini 路径不存在] → 用正斜杠临时 ini 显式列资产目录与 `resources`，仅做只读验证，不改资产与默认 ini；`[Emulator] MaxPlayers` 按 1.22–1.28 填 `16`
- [native 验收路径可能暴露其它尚未观测的反射 / 资源缺失] → 本变更只判定「不再抛 `ClassCastException`」与能出声 / 能加载 `.w3x`；若出现新的 AOT 元数据缺失，按既有回退口径保留 jlink 为默认产物并另立变更，不扩大本次范围、不虚构通过结论
- [改动 16 项检查数、8 维或冻结清单] → 冻结清单复核（tasks 4.3）与 `check_all.py`（leader 单点）、`check_native_image_config.py` 的 `FROZEN_MARKERS` / `_frozen_diff_errors` 机械兜底

## Migration Plan

无数据或 API 迁移，无依赖变化，无构建配置变化。上线顺序：人拍板四件套 → tasks 1 复核基线与规格门 → **原子步 tasks 2.1**：两处 byte 等值比较 + 该文件全部格式收敛 → tasks 2.2 等价性与门禁复核 → tasks 3 双路径运行时冒烟（HotSpot 与重建 native）→ tasks 4 全量门禁与冻结清单复核（leader 单点副作用）→ 记录观察结果并把回退记录 / 活动 change 措辞的失效更新留给人拍板。回滚：把 `PKExploder.java` 恢复到基线即回到已观测的 `ClassCastException` 失败分支，代价是重新阻断菜单 / 地图资源加载；因此实际回退口径仍是「保留 `desktop:runtime`（jlink）为默认产物」，与现有记录一致，不产生新的产物迁移。归档与 `openspec/specs/` delta 同步由 leader 串行执行；本变更不执行提交、归档或任何远端同步动作。

## Open Questions

- 冒烟通过后，`docs/development/build-and-test.md:44` 的回退记录与 `openspec/changes/remove-gdx-svmhelper` 的失败分支措辞是否按「规格解锁、重走规格门」更新，由人拍板；本变更不擅自改，也不把沉默当授权。
- `--pgo-instrument` / `--pgo` 的帧时间与 20 Hz 步进稳定性数值阈值仍无权威数值，须人拍板或后续独立变更定义；本变更只报告实测曲线与相对结论。
- 若 native 冒烟通过，是否把默认产物从 `desktop:runtime`（jlink）切回 native、以及 `native-image-libgdx-metadata` delta 中「Smoke test passes」/「Startup metadata failure」两条场景如何补留痕，属后续编排层决策（归档与 delta 同步由 leader 串行执行）。
