# Design

## Context

见 proposal.md 的 Why。补充只读核实过的现状事实与约束：

- `core/src/mpq/compression/Compression.java` 共 402 行。第 44–55 行常量：`FLAG_HUFFMAN = 0x01`、`FLAG_DEFLATE = 0x02`、`FLAG_IMPLODE = 0x08`、`FLAG_BZIP2 = 0x10`、`FLAG_SPARSE = 0x20`、`FLAG_ADPCM1C = 0x40`、`FLAG_ADPCM2C = -0x80`、`FLAG_LZMA = 0x12`、`FLAG_SPARSE_DEFLATE = FLAG_SPARSE | FLAG_DEFLATE`、`FLAG_SPARSE_BZIP2 = FLAG_SPARSE | FLAG_BZIP2`；前 30 行内没有版权头，不得凭空新增或伪造。`blockDecompress3()`（第 71–141 行）读 `byte mask = in.get();`（第 72 行）、`ByteBuffer out = fetchBuffer(size);`、`boolean flip = true;`，第 79 行 `final Object _sw160 = mask;` 后接 7 处 `((Enum<?>) _sw160).name().equals("FLAG_...")` 判定与 `else`；byte 自动装箱为 `Byte` 后强转 `Enum` 必然抛 `ClassCastException: java.lang.Byte cannot be cast to java.lang.Enum`，因此该路径从未正常工作。
- 现有分支语义（必须等价保留）：`FLAG_DEFLATE` → `sectorInflate(in, out)`；`FLAG_IMPLODE` → `sectorExplode(in, out)`；`FLAG_BZIP2` / `FLAG_SPARSE` / `FLAG_LZMA` / `FLAG_SPARSE_DEFLATE` / `FLAG_SPARSE_BZIP2` → 各抛 `throw new DecompressionException(in, "unsupported compression type: BZIP2" / "SPARSE" / "LZMA" / "SPARSE" / "SPARSE")`（`"unsupported compression type: SPARSE"` 在部分行被折行显示，实际字符串完整）；`else` → `throw new DecompressionException(in, "sector has unknown compression")`。第 129–140 行 `if (size >= 0) { if (flip) { in.clear(); bufferCache[size] = in; } else { out.clear(); out = in; } } else { if (!flip) out = in; } return out;` 的 flip / 缓冲区缓存逻辑不变。
- 范围证据：`grep -n "_sw160\|(Enum<?>)" core/src/mpq/compression/Compression.java` 仅命中该文件第 79–116 行；`blockDecompress3` 的唯一调用方是 `core/src/mpq/ArchivedFileExtractor.java:61`，按 `file.compression >= 3` 分派，等于 2 走 `blockDecompress2`、否则 `blockDecompress1`。`blockDecompress2` 已正确使用 `(mask & FLAG_XXX) != 0` 位掩码求值；其它文件的 `final Object _swN` 模板作用于真正的枚举或 `Character`，故「把 byte 当枚举」的误套限于本文件，不扩散整改。本机 1.27a 资产走 `blockDecompress1/2`，未触发本路径，属尚未观测的存量 bug（`fix-pkexploder-compression-mode/tasks.md` 的 R1 留待后续独立变更处理）。
- **格式增量 ratchet 的硬事实**：`tools/checks/check_java_format.py` 默认基线 `origin/main`，`run()` 用 `git merge-base` + `git diff --name-only` 与 `java_source_common.java_source_files()` 取交集，只检查变更过的手写 Java 文件，并对 `_check_text` 的全部规则出英文诊断。本会话以 `check_java_format._check_text(text, clean_java(text), rel)` 复核 `Compression.java` 基线为 **102 项**：FMT_TRAILING 58、FMT_NAMING 21、FMT_BRACES 16、FMT_LINE_LENGTH 3、FMT_COMMENT_GAP 2、FMT_IMPORT_ORDER 1、FMT_FINAL_NEWLINE 1。（旧记录 114 项为不同计数口径，以门禁实际输出为准。）一旦改动该文件，`python tools/checks/check_java_format.py --base origin/main` 与 CI `conventions` job 会对这些存量项转红；`docs/development/java-code-format.md` 要求「改动到哪个文件就收敛哪个文件」，且门禁脚本属冻结的既有 15 项，不得改门禁本身。
- **FMT_NAMING 21 项明细与书写层解法**：全部是 `new X(...)` 被 `METHOD_DECL` 词法规则误判为方法声明（行号／名称：34 PKExploder、35 Huffman、36 ADPCM、95/101/107/113/119/124/154/203/216/226/236/301/309/329/390/394 DecompressionException、212/325 Inflater）。已实测的等价解法是把 `new X(...)` 改为完全限定类名（不改类型、不新增 import、不改签名）：`'\t\tthrow new mpq.compression.DecompressionException(null, "x");\n'` → 0 条 FMT_NAMING，`'\tprivate mpq.compression.pkware.PKExploder p = new mpq.compression.pkware.PKExploder();\n'` → 0 条，对照 `'\t\tthrow new DecompressionException(null, "x");\n'` → 1 条。对应完全限定写法：`DecompressionException`→`mpq.compression.DecompressionException`、`Inflater`→`java.util.zip.Inflater`、`PKExploder`→`mpq.compression.pkware.PKExploder`、`Huffman`→`mpq.compression.huffman.Huffman`、`ADPCM`→`mpq.compression.adpcm.ADPCM`；这与 `fix-pkexploder-compression-mode` 实施时对 6 处 `new PKException(...)` 的处理同构。`check_java_hotswap_shape.scan(cleaned)` 与 `check_java_size.violations_of(text)` 对样本均返回空列表，证明只做书写层改写、未产生结构变化、未违反规模红线。其余基线明细：FMT_IMPORT_ORDER 1（现有 `org.apache.logging.log4j.*` 排在 `java.nio.*` 之前，需调整分组顺序）、FMT_LINE_LENGTH 3（第 69/143/189 行的 Javadoc）、FMT_COMMENT_GAP 2、FMT_FINAL_NEWLINE 1、FMT_BRACES 16（含 K&R、`} else` 同行、控制体大括号）、FMT_TRAILING 58。
- 主规格 `openspec/specs/` 为扁平 capability 布局，无 MPQ / 资产压缩 capability。经 `openspec/changes/*/specs/` 只读核实：`graalvm-native-image` 持有 `build-toolchain`（ADDED 一条 requirement）与 `native-image-distribution`（ADDED 整个 capability）两份活动 delta；`repository-checks` 的 MODIFIED delta 位于 `openspec/changes/subagent-workflow/specs/repository-checks/spec.md`（同 change 另有 `subagent-workflow` ADDED capability delta）；`openspec/changes/remove-gdx-svmhelper/specs/native-image-libgdx-metadata/spec.md` 与 `openspec/changes/fix-pkexploder-compression-mode/specs/pkware-compression-mode/spec.md` 是另外两份活动 delta；并行 change `fix-vsparticles-light-system` 用 `mdx-particle-lighting`。`java-hotswap-shape` 主规格 Purpose、ADR 0002 修订段、H1/H2/H3/H4、2000/200 有效行红线、既有 15 项门禁脚本与 CI 检查步骤、`check_all.py` 自动发现机制一律冻结。
- `openspec/config.yaml` 的 context 已复核：其 Java 25 可热更语法子集、H1/H2/H3/H4 硬门禁、20 Hz 锁步 / 渲染线程、`check_all.py` 与英文诊断、架构原则、AOT 产物线（helper-free、版本化元数据、三平台 CI、第 16 项门禁、16 项检查与 8 维）等口径与本次新增 capability 不矛盾；`rules.design` 要求「Architecture Principles Compliance」表、`rules.proposal` 要求声明模拟逻辑与资产版本影响，均已按注入口径落入制品。因此本变更**不改** `config.yaml`：新增 capability 不需要新 context 行，且其 AOT「target state」措辞与第 16 项门禁 `AUTHORITY_MARKERS` 绑定，擅自改会破坏权威文本一致性。
- 本机验证条件：GraalVM CE 25.6.5.1 + VS 2022 BuildTools（cl 19.44）已装，`D:/soft/green/jdk/native_build.bat` 为 native 构建入口；正版 1.27a 资产在 `D:/soft/game/war3/1.27a`。仓库默认 `core/assets/warsmash.ini` 的 `[DataSources]` 指向不存在的路径，必须另配正斜杠临时 ini 且包含仓库根目录 `resources` 文件夹；1.22–1.28 的 `[Emulator] MaxPlayers` 填 `16`。当前另一存量 `Bad shader`（`IllegalStateException`，vertex shader GLSL 语法错误）阻断音频与 `.w3x`，由并行变更 `fix-vsparticles-light-system` 处理，属本变更验收时的已知并行阻塞、非本变更引入。

## Goals / Non-Goals

**Goals:**

- 用 byte 常量等值比较替换误套的枚举模板，恢复 `FLAG_DEFLATE` / `FLAG_IMPLODE` 正常扇区解压路径，同时保持 5 个不支持类型的报错、未知类型报错、`fetchBuffer` / flip / 缓存与 `return out` 的历史行为。
- 把「该文件全部格式收敛」与修复放在同一原子步，使增量 `check_java_format.py --base origin/main` 与 CI `conventions` 可绿，且不改任何门禁脚本。
- 以 `desktop:runGame` 与重建后的 helper-free native exe 两条路径验证不回归（无压缩掩码 cast failure、无新增回归），并如实披露 1.27a 资产不触发 `blockDecompress3`、`Bad shader` 为已知并行阻塞。
- 保持 16 项检查数、`GATE_DIMENSIONS` 8 维与全部冻结约束不变；新 capability 的规格契约与 `openspec/config.yaml` context 一致。

**Non-Goals:**

- 不实现 BZIP2 / SPARSE / LZMA 解压、不新增压缩模式枚举 / 类型 / 字段 / 方法、不改 `sectorInflate` / `sectorExplode`、不改 `blockDecompress1/2` 或 `blockDecompress` / `blockExplode` / `ArchivedFileExtractor`，不整改其它文件的 `_swN` 模板。
- 不改 `java-hotswap-shape` 主规格 Purpose、ADR 0002 修订段、既有 15 项门禁脚本 / CI 检查步骤、`check_all.py` 自动发现、`config.yaml`、根构建脚本与权限配置；不新增依赖或框架（因此无需登记 reason / license / roadmap 依据）。
- 不擅自更新 `docs/development/build-and-test.md:44` 的回退记录与已完成 change 的失败分支措辞，不擅自归档或同步 `openspec/specs/`，不执行提交与任何远端同步；不把用户沉默当规格门授权。
- 不改 20 Hz 锁步固定步长、渲染线程状态所有权、`simulation.getSeededRandom()`、AGPL 逐文件版权头；不扩大 War3 资产版本范围；不把资产、地图或临时 ini 入库；不新增测试 sourceSet 或测试资产。

## Decisions

**D1 用 byte 常量等值比较，不引入枚举或辅助类型。** 判定统一为 `if (mask == FLAG_DEFLATE) ... else if (mask == FLAG_IMPLODE) ...` 并延续 `else if` 链与 `else`，删除 `_sw160` 与所有 `(Enum<?>) ... .name()` 强转。依据：`mask` 是从 MPQ 压缩头读出的单字节，常量值已是既有契约；H3 明确要求禁 switch 后以「`if-else` / 等值比较 / 命名策略类」替代，等值比较正是权威口径给出的替代写法。备选并否决：把 `mask` 改成枚举（改动字段类型与类 schema，违反可热更语法子集且需改 `in.get()` 解析与 native 元数据）、恢复 `switch`（H3 冻结）、用 `Byte.valueOf(...).equals(...)`（引入装箱与对象比较语义，且与现有 byte 字段不一致）、改成 `blockDecompress2` 的 `(mask & FLAG_XXX) != 0` 位掩码求值（该写法适用于可叠加标志的规范 2；规范 3 是互斥类型查找表，改动会破坏分支链与不支持类型报错语义）、抽独立的模式判定策略类（新增类型，违反 H1 一文件一主体与「不新增类型」约束，且正确性不需要额外抽象）。

**D2 结构等价改写，分支与控制流逐个对齐。** `FLAG_DEFLATE` 仍 `sectorInflate(in, out)`、`FLAG_IMPLODE` 仍 `sectorExplode(in, out)`；5 个不支持类型分支保持原顺序与原英文错误文本（BZIP2 / SPARSE / LZMA / SPARSE / SPARSE）；`else` 仍抛 `"sector has unknown compression"`；第 129–140 行 `if (size >= 0)` 双分支、`in.clear()` / `bufferCache[size] = in` / `out.clear()` / `out = in` / `if (!flip) out = in` 与 `return out;` 一律不变，`boolean flip = true;` 初值不变。依据：spec 的 `Implode branch and mask constants retained`、`Unsupported and unknown masks rejected with existing failures`、`Sector buffer lifecycle preserved` 要求可观察行为等价，且 `openspec/config.yaml` context 明确「等价改写与确定性」。备选：顺手补某类解压（改变行为且需新测试资产，已否决）、把错误信息改成中文（运行输出须英文，且破坏既有错误文本，已否决）。**验证风格**：`CODEBUDDY.md:60` 确认 `core` 没有 `testImplementation` 依赖也未配置 `sourceSets.test`，本变更又否决新增测试资产与 `<module>/src` 之外的注入步骤，故运行时不能被 1.27a 资产触发的分支采用源码检查 / 门禁契约的可观察验证风格：由 tasks 2.2 的 `git diff` 与静态文本检查点名两处等值比较、5 个不支持分支、`else` 分支与 flip / 缓存逻辑，命令输出即证据；`HotSpot and native parity` 仍由 1.27a 资产 + 临时 ini 的双路径冒烟覆盖不回归。17 条场景到证据的 1:1 明确映射见 tasks 4.4，不聚合、不虚构运行时注入、不声称在真实资产上复现该路径。

**D3 格式收敛与修复同原子步，且只做书写层等价改写。** 因为增量 ratchet 只按「相对基线的变更文件」检查，任何拆分都会产生门禁转红的中间状态；tasks 2.1 要求同一原子步内完成：TAB 缩进且缩进前缀无空格（FMT_INDENT）、去行尾空白与恰好一个末尾换行（FMT_TRAILING 58 / FMT_FINAL_NEWLINE 1）、单行 ≤120（FMT_LINE_LENGTH 3，含长 Javadoc）、import 分组 `java.` 先于其它组且组内字典序（现有 `org.apache.logging.log4j.*` 在 `java.nio.*` 之前，FMT_IMPORT_ORDER 1）、K&R 且控制体必带大括号、`} else` 同行（FMT_BRACES 16）、注释紧贴元素（FMT_COMMENT_GAP 2）、命名与词法误判（FMT_NAMING 21）。**FMT_NAMING 的 21 项逐类钉死（只做书写层等价改写，不改签名、不削弱冻结门禁）**：全部是 `new X(...)` 被 `METHOD_DECL` 词法规则误判为方法声明，行号／名称见 Context；解法是把 `new X(...)` 改为完全限定类名——`DecompressionException`→`mpq.compression.DecompressionException`、`Inflater`→`java.util.zip.Inflater`、`PKExploder`→`mpq.compression.pkware.PKExploder`、`Huffman`→`mpq.compression.huffman.Huffman`、`ADPCM`→`mpq.compression.adpcm.ADPCM`。本角色已用 `_check_text` 复核 `'\t\tthrow new mpq.compression.DecompressionException(null, "x");\n'` 与 `'\tprivate mpq.compression.pkware.PKExploder p = new mpq.compression.pkware.PKExploder();\n'` 均为 0 诊断、对照简单写法为 1 条 FMT_NAMING；`check_java_hotswap_shape.scan(cleaned)` 与 `check_java_size.violations_of(text)` 对样本均返回空列表，证明未改签名、未违反热更形态与规模红线。这与 `fix-pkexploder-compression-mode/design.md` 的 D3 完全限定写法同构。**不得**重命名任何方法 / 字段、不得改签名 / 错误文本 / 新增类型 / 新增 import、不得改冻结门禁；实现期只能用上述书写层写法消除误判，并以 `python tools/checks/check_java_format.py --base origin/main` 零诊断为验收依据。依据：`docs/development/java-code-format.md` 的「改动到哪个文件就收敛哪个文件」与 `CODEBUDDY.md` 的增量 ratchet 口径；门禁脚本属冻结的既有 15 项，不能改。备选：只改判定不收敛格式（CI `conventions` 必红，用户点名的关键风险）、建一次性格式基线 commit（文档明确禁止）、改门禁放宽规则（冻结约束，已否决）。

**D4 只新增一个 capability 的 ADDED delta，规避活动 delta 冲突。** 新建 `mpq-sector-compression-mask`（8 条 requirement、17 条场景）承载「压缩规范 3 扇区掩码如何被判定、各分支行为、缓冲区生命周期、可热更形态、格式 ratchet 与冻结清单」的契约；不写 `native-image-distribution` / `build-toolchain` / `repository-checks` / `native-image-libgdx-metadata` / `pkware-compression-mode` / `mdx-particle-lighting` 的 delta，也不改写 `java-hotswap-shape` / `java-source-format` / `java-source-size` 的既有 requirement。依据：proposal 的 Capabilities 已列出活动 delta 清单；历史上同 capability 冲突被多次特意规避。新 delta 与 `openspec/config.yaml` 的 context 是互补关系（context 管全局硬约束，capability 管扇区掩码的局部行为契约），无需改 context。备选：`skip_specs: true`（本次确有可观察行为契约，不成立）、把契约并进 `pkware-compression-mode`（主题相近但属已完成 change 的活动 delta，直接与另一 change 冲突，已否决）。

**D5 双路径运行时验收，阈值不虚构，已知并行阻塞如实写为失败分支留痕。** 修复后用 `desktop:runGame`（HotSpot）与经 `D:/soft/green/jdk/native_build.bat` 重建的 helper-free native exe 分别验证不回归（无压缩掩码 `ClassCastException`、无新增回归）；临时 ini 用正斜杠列出 1.27a 资产目录与仓库 `resources`，必要时用 `-window` / `-nolog` / `-loadfile` / `-ini` 观察输出；`[Emulator] MaxPlayers=16`。由于 1.27a 资产走 `blockDecompress1/2`，`blockDecompress3` 路径的验收是「源码 / 门禁契约 + 双路径冒烟不回归」，不声称在真实资产上复现；并如实把当前存量 `Bad shader`（由并行变更 `fix-vsparticles-light-system` 处理、非本变更引入、阻断音频与 `.w3x`）列为已知并行阻塞与失败分支留痕，不得虚构通过结论。PGO / 帧时间与 20 Hz 步进稳定性口径显式继承活动 delta `openspec/changes/graalvm-native-image/specs/native-image-distribution/spec.md` 的 `### Requirement: Acceptance and rollback` 与 `CODEBUDDY.md`「验收与回退口径」；该处只给口径、未给可观察数值阈值，故 tasks 只要求报告实测曲线与相对结论，数值阈值须人拍板或后续独立变更定义。AOT 相关冻结项在本变更中只复核不改写：冻结的 `--no-fallback` 参数、`fallback = false`、版本化 `META-INF/native-image/...` 可达性元数据、三平台 CI job、既有 15 项门禁脚本与 CI 检查步骤、16 项检查数与 8 维均保持不变；本变更不新增依赖、不改 `nativeCompile` 接线。

**D6 回退记录与已完成 change 措辞的更新属规格解锁，须人拍板，如实披露且不擅自改。** 若 3.x 冒烟通过，`docs/development/build-and-test.md:44` 的「故按口径记录回退 `desktop:runtime`（jlink）为默认产物，待该存量问题另行处理」与 `openspec/changes/remove-gdx-svmhelper` 的失败分支留痕、其 `native-image-libgdx-metadata` delta 中「Smoke test passes」/「Startup metadata failure」两条未被本次失败分支复现的记录即成为失效措辞。须把两层陈述拆开：**回退结论**（`desktop:runtime`（jlink）仍为默认产物）因当前 `Bad shader` 仍阻断音频与 `.w3x` 而依然成立；**回退原因措辞**（PKExploder `ClassCastException` 与 `docs/development/build-and-test.md:44` 的相应表述）按已完成 change `openspec/changes/fix-pkexploder-compression-mode/tasks.md:48` 的「『回退记录措辞已失效』结论」记录已失效，只是 4.3 未获人拍板规格解锁，故未改 `docs/` 与已完成 change 的制品。按 Subagent 工作流单一权威口径，改动已提交 / 已完成 change 的任一 artifact 视为规格解锁，须人拍板后重走规格门；「用户没有反对」不构成授权，不能把无证据项写成用户已确认。本角色只在 design / tasks 中列出待决事项与验证命令，不动这些文件，也不执行 `openspec archive`、delta spec 同步或提交；归档与 `openspec/specs/` 同步由 leader 串行执行。备选：擅自改（越权且口径失真）、把观察写成「用户已确认解锁」（无证据项，已否决）。

**D7 冻结清单以门禁机械兜底，热更子集与确定性显式确认。** 确认可热更 Java 25 语法子集：不引入 record / sealed / `permits` / `import module` / 紧凑源文件实例 main / 预览特性，不增删字段、方法或类型，不改类 schema；H1/H2/H3/H4 与 2000/200 有效行红线仍是硬门禁。本变更不触及模拟逻辑：不碰 `CSimulation`、能力、行为、寻路、JASS，20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与网络线程 `Gdx.app.postRunnable()` 回交不变；解压发生在资源加载期于渲染线程进行，无 UI 状态变更由本变更触发，也不引入未播种 RNG、墙钟时间或线程调度。依据：`openspec/config.yaml` context 与 `CODEBUDDY.md`「Java 源码与架构原则」。验收以 `check_java_hotswap_shape.py`、`check_java_size.py`、`check_java_format.py`、`check_comment_language.py`、`check_encoding.py`、`check_openspec.py`、`python tools/check_all.py`（leader 单点）、`./gradlew build`（leader 单点）、`openspec validate --all --strict --no-interactive` 兜底，检查数仍 16、`GATE_DIMENSIONS` 仍 8 维。

### Architecture Principles Compliance（架构原则合规）

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | `Compression` 仍只承担扇区解压；类型判定、扇区解压助手与缓冲区缓存各自保留原职责，不把格式收敛或验收逻辑塞进该类 |
| OCP | 是 | 以等值比较分支表达类型判定，未来若新增类型只需扩分支与常量，不改判定机制；但不为「为原则而抽象」引入策略类或枚举 |
| LSP | 否 | 不引入类型层次、子类或可替换实现；`DecompressionException` 与各助手的既有关系不变 |
| DIP | 否 | 不涉及抽象注入；解压仍由 `Compression` 直接持有 `PKExploder` / `Huffman` / `ADPCM` 实例，本变更不改该依赖方向 |
| ISP | 是 | `blockDecompress3(ByteBuffer, int)` 的公开调用契约不变，`ArchivedFileExtractor.java:61` 的调用方无需改动 |
| LoD | 是 | 只读取自身 `mask` 与常量、操作自身 `in` / `out` 缓冲区与 `bufferCache`，不穿透新增中介对象或第三方类型 |
| CARP | 是 | 复用既有 byte 常量、`fetchBuffer` / `sectorInflate` / `sectorExplode` 与 `DecompressionException`，以组合式控制流改写，不继承、不生成新类型 |

无刻意偏离。正确性 > 可读性 > 为原则而抽象：本次是缺陷修复，不借原则引入抽象。以上原则**不放宽、不改写** Java 源码门禁（H1 一文件一主体与 H1/H2/H3/H4、2000/200 有效行、增量 Java 格式门禁）、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头；既有 15 项门禁脚本与 CI 检查步骤在本变更中一律冻结。

**确定性 / UI 线程说明**：不触及模拟语义与 20 Hz 固定步长，随机数仍用 `simulation.getSeededRandom()`；解压只在资源加载期的渲染线程上发生，OpenGL 上下文、能力解析与游戏状态访问仍只在渲染线程，网络线程仍经 `Gdx.app.postRunnable()` 回交；无 UI 状态变更由本变更触发。

## Risks / Trade-offs

- [增量格式 ratchet 一旦改动文件即暴露 102 项存量格式问题，导致 `check_java_format.py --base origin/main` 与 CI `conventions` 转红] → 格式收敛与修复同原子步（D3、tasks 2.1），按 `docs/development/java-code-format.md` 逐类处理（FMT_TRAILING 58 / FMT_NAMING 21 / FMT_BRACES 16 / FMT_LINE_LENGTH 3 / FMT_COMMENT_GAP 2 / FMT_IMPORT_ORDER 1 / FMT_FINAL_NEWLINE 1），零诊断为验收依据；门禁脚本冻结、不改白名单与基线
- [FMT_NAMING 21 项可能诱使实施者重命名方法 / 字段或削弱冻结门禁] → D3 已逐类钉死完全限定类名写法并附 `_check_text` 真红 / 真绿样本结果、行号与名称清单，`check_java_hotswap_shape.scan` / `check_java_size.violations_of` 样本均为空；不改方法签名、不新增类型 / import、不改门禁，与 `fix-pkexploder-compression-mode/design.md` 的 D3 同构
- [格式收敛幅度较大，可能顺手改到控制流、错误文本或 flip / 缓存逻辑] → tasks 2.2 用「分支 / 错误文本 / 缓冲区操作逐项对照」与 `./gradlew build`（leader 单点）+ 双路径冒烟验证等价；注释仍用简体中文、运行诊断仍用英文，由 `check_comment_language.py` 兜底
- [与 `graalvm-native-image` / `subagent-workflow` / `remove-gdx-svmhelper` / `fix-pkexploder-compression-mode` / `fix-vsparticles-light-system` 的活动 delta 冲突] → 只写新 capability `mpq-sector-compression-mask` 的 ADDED delta（D4），`openspec validate --all --strict --no-interactive` 与 `check_openspec.py` 验证；归档与 delta 同步由 leader 串行执行
- [1.27a 资产不触发 `blockDecompress3`，误把源码 / 门禁契约写成运行时复现] → 场景与 tasks 4.4 明确「源码 / 门禁契约 + 双路径冒烟不回归」证据风格，不虚构运行时注入、不新增测试 sourceSet 或测试资产
- [当前存量 `Bad shader` 阻断音频与 `.w3x`，被误当作本变更引入或虚构通过结论] → D5 / tasks 3.x / 观察留痕如实写为已知并行阻塞（由 `fix-vsparticles-light-system` 处理）并留失败分支留痕；不擅自改 `docs/` 与已完成 change 的制品
- [冒烟通过使回退记录与活动 change 措辞失效，被误当作已授权规格解锁] → D6 如实披露、列为开放问题，tasks 只记录观察结果与待决事项；不拿用户沉默当授权
- [依赖本机 1.27a 资产与临时 ini，仓库默认 ini 路径不存在] → 用正斜杠临时 ini 显式列资产目录与 `resources`，仅做只读验证，不改资产与默认 ini；`[Emulator] MaxPlayers` 按 1.22–1.28 填 `16`
- [native 验收路径可能暴露其它尚未观测的反射 / 资源缺失] → 本变更只判定「无压缩掩码 cast failure」与不回归；若出现新的 AOT 元数据缺失，按既有回退口径保留 jlink 为默认产物并另立变更，不扩大本次范围
- [改动 16 项检查数、8 维或冻结清单] → 冻结清单复核（tasks 4.2 / 4.3）与 `check_all.py`（leader 单点）、`check_native_image_config.py` 的 `FROZEN_MARKERS` / `_frozen_diff_errors` 机械兜底

## Migration Plan

无数据或 API 迁移，无依赖变化，无构建配置变化。上线顺序：人拍板四件套 → tasks 1 复核基线与规格门 → **原子步 tasks 2.1**：byte 等值比较 + 该文件全部格式收敛 → tasks 2.2 等价性与门禁复核 → tasks 3 双路径运行时冒烟（HotSpot 与重建 native）→ tasks 4 全量门禁与冻结清单复核（leader 单点副作用）→ 记录观察结果并把回退记录 / 已完成 change 措辞的失效更新留给人拍板。回滚：把 `Compression.java` 恢复到基线即回到 `ClassCastException` 失败分支，代价是压缩规范 >= 3 的扇区解压仍不可用；实际回退口径仍是「保留 `desktop:runtime`（jlink）为默认产物」，与现有记录一致，不产生新的产物迁移。归档与 `openspec/specs/` delta 同步由 leader 串行执行；本变更不执行提交、归档或任何远端同步动作。

## Open Questions

- 冒烟通过后（且并行 `Bad shader` 变更解除音频与 `.w3x` 阻断后），`docs/development/build-and-test.md:44` 的回退记录与 `openspec/changes/remove-gdx-svmhelper` 的失败分支措辞是否按「规格解锁、重走规格门」更新，由人拍板；本变更不擅自改，也不把沉默当授权。
- `--pgo-instrument` / `--pgo` 的帧时间与 20 Hz 步进稳定性数值阈值仍无权威数值，须人拍板或后续独立变更定义；本变更只报告实测曲线与相对结论。
- 若需要以真实资产复现 `blockDecompress3` 路径，触发 `file.compression >= 3` 的 MPQ 资产来源与相应临时 ini 配置由人拍板或后续独立变更定义；本变更只做源码 / 门禁契约与双路径冒烟不回归。
