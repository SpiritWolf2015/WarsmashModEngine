# Proposal

## Why

`core/src/mpq/compression/Compression.java` 的 `blockDecompress3(ByteBuffer in, int size) throws DecompressionException`（第 71 行起）是 MPQ 版本 2 及以后（`file.compression >= 3`）扇区解压的唯一路径，但它从未正常工作：第 72 行读出 `byte mask = in.get();`，第 79 行却写 `final Object _sw160 = mask;`，并用 `((Enum<?>) _sw160).name().equals("FLAG_DEFLATE")` 等 7 处枚举名比较判定压缩类型。`byte` 自动装箱为 `Byte` 后强转 `Enum` 必然抛 `ClassCastException: java.lang.Byte cannot be cast to java.lang.Enum`。这是与已修复的 `PKExploder`（`fix-pkexploder-compression-mode`，把 `ctype` byte 误套枚举模板）**同类**的历史 H3（禁 switch）整改误套模板；本机 1.27a 资产走 `blockDecompress1/2` 未触发此路径，故属尚未观测的存量 bug，由 `fix-pkexploder-compression-mode/tasks.md` 的「已知范围限制（R1，非本变更范围）」明确留待后续独立变更处理。用户最新要求「各另起变更修复 Bad shader 与 _sw160」，本变更即其中 `_sw160` 的独立变更，需先把「按压缩掩码字节判定扇区压缩类型」固化为独立 capability 的可观察行为契约再实施。

## What Changes

- **修正类型判定**：删除 `final Object _sw160` 与全部 `(Enum<?>) ... .name()` 强转，改为 byte 常量等值比较 `if (mask == FLAG_DEFLATE) ... else if (mask == FLAG_IMPLODE) ...`（H3 权威口径给出的替代写法正是 `if-else` / 等值比较），后续各分支与 `else` 同样以 `if-else if` 链表达。
- **语义完全等价**：`FLAG_DEFLATE` 仍 `sectorInflate(in, out)`；`FLAG_IMPLODE` 仍 `sectorExplode(in, out)`；`FLAG_BZIP2` / `FLAG_SPARSE` / `FLAG_LZMA` / `FLAG_SPARSE_DEFLATE` / `FLAG_SPARSE_BZIP2` 仍各抛 `DecompressionException`（`"unsupported compression type: BZIP2"` / `"SPARSE"` / `"LZMA"` / `"SPARSE"` / `"SPARSE"`）；`else` 仍抛 `"sector has unknown compression"`。常量值（`FLAG_HUFFMAN=0x01`、`FLAG_DEFLATE=0x02`、`FLAG_IMPLODE=0x08`、`FLAG_BZIP2=0x10`、`FLAG_SPARSE=0x20`、`FLAG_ADPCM1C=0x40`、`FLAG_ADPCM2C=-0x80`、`FLAG_LZMA=0x12`、`FLAG_SPARSE_DEFLATE`、`FLAG_SPARSE_BZIP2`）、`fetchBuffer(size)`、`boolean flip = true;`、第 129–140 行的 flip / `bufferCache[size]` 缓存逻辑与 `return out;` 均不变。
- **格式收敛与修复同原子步**：`check_java_format.py` 是以 `origin/main` 为基线的增量 ratchet，改动该文件即触发全文件检查；实测基线 102 项（两种计数口径见 design.md 的 Context / D3），因此必须按 `docs/development/java-code-format.md` 把该文件全部格式项与修复在**同一原子步**收敛，以 `python tools/checks/check_java_format.py --base origin/main` 零诊断为准；只做书写层等价改写，不得改门禁脚本本身（属冻结的既有 15 项）。
- **不扩散范围**：不新增类型、方法、字段、枚举，不改 `sectorInflate` / `sectorExplode`，不改 `blockDecompress1/2`（`blockDecompress2` 已正确使用 `(mask & FLAG_XXX) != 0` 位掩码写法，可作对照但不改它），不整改其它文件的 `_swN` 模板。
- **验收口径如实披露、不虚构通过**：运行时验收用本机 1.27a 资产 + 正斜杠路径临时 ini 的 HotSpot / helper-free native 双路径冒烟；由于 1.27a 资产不触发 `blockDecompress3`，本变更的场景采用「源码 / 门禁契约 + 双路径冒烟不回归」证据风格，不声称在真实资产上复现了该路径。当前另一存量 `Bad shader` 阻断音频与 `.w3x`，由并行变更 `fix-vsparticles-light-system` 处理，制品中如实写为「本变更验收时的已知并行阻塞、非本变更引入」并留失败分支留痕。
- **冻结约束不变**：`java-hotswap-shape` 主规格 Purpose、ADR 0002 修订段、H1 一文件一主体 / H2 无 lambda 与方法引用 / H3 无 switch / H4 无结构生成型语法、2000/200 有效行红线与可热更 Java 25 语法子集、既有 15 项门禁脚本与 CI 检查步骤、`check_all.py` 自动发现机制、检查数 16、`GATE_DIMENSIONS` 8 维、`openspec/config.yaml`、20 Hz 锁步固定步长、渲染线程状态所有权、`simulation.getSeededRandom()`、逐文件版权头、中文注释与英文运行输出、UTF-8 无 BOM / LF / 末尾换行 / 无行尾空格、AGPL 许可。
- **BREAKING**：无。不新增依赖、不改公开 API 与产物线（`desktop:runtime` / `desktop:dist` / native 三产物均保留）。

## Capabilities

### New Capabilities

- `mpq-sector-compression-mask`: MPQ 压缩规范 3 的扇区压缩掩码判定行为契约——按单字节压缩掩码等值比较选择解压方式并保留各分支的既有语义、不支持类型行为与错误文本，禁止对 byte 做枚举式判定，保持 `fetchBuffer` / flip / 缓冲区缓存的可热更源码形态，并在该文件被改动时满足 Java 格式增量门禁。

### Modified Capabilities

无。理由：主规格 `openspec/specs/` 目前没有 MPQ / 资产压缩相关 capability；经 `openspec/changes/*/specs/` 只读核实的活动 delta 清单为：`graalvm-native-image` 持有 `native-image-distribution`（ADDED 整个 capability）与 `build-toolchain`（ADDED 一条 requirement）**两份**活动 delta；`subagent-workflow` 持有 `repository-checks`（MODIFIED）与其 `subagent-workflow`（ADDED capability）；`remove-gdx-svmhelper` 持有 `native-image-libgdx-metadata`（ADDED capability）；`fix-pkexploder-compression-mode` 持有 `pkware-compression-mode`（ADDED capability，7 requirements / 14 scenarios，与本变更主题相近但**不同 capability**）；并行 change `fix-vsparticles-light-system` 由另一 agent 创建，capability 为 `mdx-particle-lighting`。再为这些 capability 写 delta 会造成同 capability 冲突；`java-hotswap-shape`、`java-source-format`、`java-source-size` 的既有 requirement / Purpose 属冻结项，也不以 MODIFIED delta 改写。新 capability 与上述活动 delta 是**互补而非改写**关系：本变更只声明「压缩规范 3 的扇区掩码如何被判定」，不声明 AOT 产物、元数据、门禁计数口径或粒子光照。

## Impact

- **源码**：仅 `core/src/mpq/compression/Compression.java` 的 `blockDecompress3()` 判定链与该文件全文件格式收敛；调用方 `core/src/mpq/ArchivedFileExtractor.java:61` 的 `decompress.blockDecompress3(bufferold, file.blockShift)` 与 `file.compression >= 3` 分派契约不变，其它 Java 文件语义不变。
- **证据口径**：`grep -n "_sw160\|(Enum<?>)" core/src/mpq/compression/Compression.java` 仅命中该文件；其它文件的 `final Object _swN` 模板作用于真正的枚举或 `Character`，本变更不扩散整改。对照 `blockDecompress2()` 的 `(mask & FLAG_XXX) != 0` 位掩码写法只读参考、不改。
- **门禁与构建**：`check_java_hotswap_shape.py`、`check_java_size.py`、`check_java_format.py --base origin/main`、`check_comment_language.py`、`check_encoding.py`、`check_openspec.py`、`python tools/check_all.py`（leader 单点）、`./gradlew build`（leader 单点）、`openspec validate --all --strict --no-interactive`；检查数仍 16、`GATE_DIMENSIONS` 仍 8 维。
- **运行时验收**：用本机 1.27a 资产（`D:/soft/game/war3/1.27a`）+ 正斜杠路径临时 ini（含仓库根目录 `resources`，`[Emulator] MaxPlayers=16`）与 `desktop:runGame`、经 `D:/soft/green/jdk/native_build.bat` 重建的 helper-free native exe 做双路径冒烟不回归；仓库默认 `core/assets/warsmash.ini` 的 `[DataSources]` 指向不存在的路径，不可直接用。PGO / 帧时间口径只继承活动 delta 与 `CODEBUDDY.md`，不臆造数值阈值。
- **文档**：本角色只写 `openspec/`；`docs/development/build-and-test.md:44` 的回退记录与已完成 change 的失败分支措辞若失效，属规格解锁须人拍板，tasks 中显式列为待决事项。
- **模拟逻辑与锁步确定性**：不触及。不改 20 Hz 固定步长、不引入未播种 RNG / 墙钟时间 / 线程调度；解压在资源加载期于渲染线程进行，游戏状态所有权与 `Gdx.app.postRunnable()` 回交不变。
- **War3 资产版本**：不影响，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua；CASC 仅 1.32.10+）；本机 1.27a 资产与临时 ini 仅用于冒烟验证，不入库、不改默认 ini。
