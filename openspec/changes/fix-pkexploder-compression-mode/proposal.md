# Proposal

## Why

`remove-gdx-svmhelper` 变更的 6.1 helper-free native 冒烟（17/17，本地提交 `7846428b`、未推送）已证明可执行文件能启动、创建 OpenGL 3.3 上下文且 `java.awt.Toolkit.getDefaultToolkit()` 不再报错，但菜单 / 地图资源加载被存量 `ClassCastException: class java.lang.Byte cannot be cast to class java.lang.Enum`（`mpq.compression.pkware.PKExploder.explode(PKExploder.java:200)`）阻断，音频与 `.w3x` 未达验收，故按口径记录回退 `desktop:runtime`（jlink）为默认产物（见 `docs/development/build-and-test.md:44`、`openspec/changes/remove-gdx-svmhelper/tasks.md:34`）。根因是历史 H3（禁 switch）整改把「枚举名比较」模板误套到 `ctype` 这个 `byte` 字段（`CMP_BINARY = 0`、`CMP_ASCII = 1`）上：`explode()` 第 198–215 行与 `expand()` 第 152–176 行各有一份 `final Object _sw162` / `_sw163` 加 `((Enum<?>) ...).name().equals("CMP_BINARY")` / `"CMP_ASCII"` 判定，运行期必然抛 `ClassCastException`。该 bug 是当前 AOT 验收路径唯一已观测的剩余阻塞，且「按压缩头字节判定模式」属于可观察的行为契约，需要独立 capability 固化后再实施。

## What Changes

- **修正模式判定**：两处判定改为 byte 常量等值比较 `if (ctype == CMP_BINARY) ... else if (ctype == CMP_ASCII) ... else throw new PKException("invalid compression mode");`，删除 `final Object _sw162` / `_sw163` 与全部 `(Enum<?>) ... .name()` 强转。
- **语义完全等价**：CMP_BINARY 分支在 `explode()` 中仍为空（准备数据）、在 `expand()` 中仍写原始字节；CMP_ASCII 分支仍 `LOGGER.error("pkware ascii compression not supported")` 后 `return`；非法模式仍抛 `PKException("invalid compression mode")`。不改控制流、解压语义、输入 / 输出缓冲区行为、错误文本与日志文本。
- **格式收敛与修复同原子步**：`check_java_format.py` 是以 `origin/main` 为基线的增量 ratchet，改动该文件即触发全文件检查；实测该文件存量格式问题约百项（详见 design.md 的 D3），因此必须按 `docs/development/java-code-format.md` 把该文件全部格式项与修复在**同一原子步**收敛，并要求 `python tools/checks/check_java_format.py --base origin/main` 通过；格式收敛只做书写层等价改写，不得改语义或改门禁脚本。
- **验收留痕的规格解锁如实披露、不擅自改**：若修复后 native / `desktop:runGame` 冒烟通过，`docs/development/build-and-test.md:44` 的回退记录与 `openspec/changes/remove-gdx-svmhelper` 中相关失败分支措辞即失效；只改失效措辞属于**规格解锁，须由人拍板后重走规格门**。本变更不擅自修改它们，也不把沉默当授权；归档与 delta 同步由 leader 串行执行。
- **冻结约束不变**：H1 一文件一主体 / H2 无 lambda 与方法引用 / H3 无 switch / H4 无结构生成型语法、2000/200 有效行红线与可热更 Java 25 语法子集；`java-hotswap-shape` 主规格 Purpose、ADR 0002 修订段、既有 15 项门禁脚本 / CI 检查步骤、`check_all.py` 自动发现机制、检查数 16 与 `GATE_DIMENSIONS` 8 维；20 Hz 锁步固定步长、渲染线程状态所有权、`simulation.getSeededRandom()`、逐文件版权头；不改其它 Java 文件的语义。
- **BREAKING**：无。不新增依赖、不改公开 API 与产物线（`desktop:runtime` / `desktop:dist` / native 三产物均保留）。

## Capabilities

### New Capabilities

- `pkware-compression-mode`: PKWARE implode 解压模式判定的行为契约——按压缩头字节区分二进制 / ASCII / 非法模式，禁止对 byte 做枚举式判定，保持各分支的解压语义、错误行为与可热更源码形态，并在该文件被改动时满足 Java 格式增量门禁。

### Modified Capabilities

无。理由：主规格 `openspec/specs/` 目前没有 MPQ / 资产压缩相关 capability；经 `openspec/changes/*/specs/` 只读核实的活动 delta 清单为：`graalvm-native-image` 持有 `native-image-distribution`（ADDED 整个 capability）与 `build-toolchain`（ADDED 一条 requirement）**两份**活动 delta；`subagent-workflow` 持有 `repository-checks` 的 MODIFIED delta（另有其 `subagent-workflow` ADDED capability delta）；`remove-gdx-svmhelper` 持有 `native-image-libgdx-metadata` 活动 delta。即 `repository-checks` 的 MODIFIED delta 归属 `subagent-workflow`，不属于 `graalvm-native-image`；再为这些 capability 写 delta 会造成同 capability 冲突。`java-hotswap-shape`、`java-source-format`、`java-source-size` 的既有 requirement / Purpose 属冻结项，也不以 MODIFIED delta 改写。新 capability 与上述活动 delta 是**互补而非改写**关系：本变更只声明「压缩模式如何被判定」，不声明 AOT 产物、元数据或门禁计数口径。

## Impact

- **源码**：仅 `core/src/mpq/compression/pkware/PKExploder.java` 的 `explode()` / `expand()` 两处判定与该文件全文件格式收敛；`mpq/compression/Compression.java` 第 34 行持有 `pkexploderDecompress` 字段声明、第 201、272、307 行共 3 处 `explode(...)` 调用，调用契约不变，其它 Java 文件语义不变。调用链 `WorldEditStrings` → `MdxViewer` → `WarsmashGdxMenuScreen.show` 与 `Compression` 的扇区解压路径受益但无需改动。
- **证据口径**：`grep -rn "final Object _sw" --include=*.java` 共 181 处模板；其它文件的 `_swN`（如 `AbstractRenderableFrame`、`StringFrame`、`SingleStringFrame`）作用于真正的枚举或 `Character` 强转，而 `CMP_BINARY` / `CMP_ASCII` 与 `_sw162` / `_sw163` 只出现在 `PKExploder.java`，即「byte 被当枚举」的误套限于本文件，本变更不扩散整改。
- **门禁与构建**：`check_java_hotswap_shape.py`、`check_java_size.py`、`check_java_format.py --base origin/main`、`check_comment_language.py`、`check_encoding.py`、`check_openspec.py`、`python tools/check_all.py`（leader 单点）、`./gradlew build`（leader 单点）、`openspec validate --all --strict --no-interactive`；检查数仍 16、`GATE_DIMENSIONS` 仍 8 维。
- **运行时验收**：用本机 1.27a 资产（`D:/soft/game/war3/1.27a`）+ 正斜杠路径临时 ini（含仓库 `resources` 文件夹）与 `desktop:runGame`、重建后的 helper-free native exe 验证菜单 / 地图加载不再抛 `ClassCastException`、能出声、能加载 `.w3x`；本机 GraalVM CE 25.6.5.1 + VS 2022 BuildTools（cl 19.44）与 `D:/soft/green/jdk/native_build.bat` 入口已就绪。
- **文档**：本角色只写 `openspec/`；`docs/development/build-and-test.md:44` 与已完成 change 的留痕只在人拍板规格解锁后由相应角色更新，tasks 中显式列为待决事项。
- **模拟逻辑与锁步确定性**：不触及。不改 20 Hz 固定步长、不引入未播种 RNG / 墙钟时间 / 线程调度；解压在资源加载期于渲染线程进行，游戏状态所有权与 `Gdx.app.postRunnable()` 回交不变。
- **War3 资产版本**：不影响，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）；本机 1.27a 资产与临时 ini 仅用于冒烟验证，不入库、不改默认 ini。
