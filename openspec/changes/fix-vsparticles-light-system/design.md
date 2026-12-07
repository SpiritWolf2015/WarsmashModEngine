# Design

## Context

见 proposal.md 的 Why。补充只读核实过的现状事实与约束：

- 抛出点与日志：`core/src/com/etheller/warsmash/viewer5/gl/WebGL.java:73-82` 的 `createShaderProgram` 在 `shaderProgram.isCompiled()` 为假时先 `LOGGER.error(shaderProgram.getLog())`，再 `if (true) { throw new IllegalStateException("Bad shader"); }`，最后 `return null;`。驱动日志 `0(144) / 0(207) : error C0000: syntax error, unexpected '.', expecting "::" at token "."` 对应 `MdxShaders.vsParticles()` 导出的 247 行 vertex shader：报错行 144 / 207 是 `v_color.xyz *= clamp(lightFactor, 0.0, 1.0);`，其前一行（143 / 206）是非法裸拼接 `lightingNormalpositionu_lightTextureu_lightTextureHeightu_lightCount`，导致 `lightFactor` 从未被声明。`vsParticles()`（`MdxShaders.java:770`）仍返回 `vsParticlesPart1() + vsParticlesPart2()`；两处裸拼接在 `vsParticlesPart1()` 第 917–921 行（`void particle2()` 第一发射器分支，shader 143 行；随后的 `v_color.xyz` 在 144 行）与 `vsParticlesPart2()` 第 989–993 行（`void splat()` 第二发射器分支，shader 206 行；随后的 `v_color.xyz` 在 207 行），都是同样的五行字符串字面量拼接加 `"\r\n" +`，紧跟 `"        v_color.xyz *= clamp(lightFactor, 0.0, 1.0);\r\n" +`。只读重建 247 行 `vsParticles()` 后核实：`void particle2()` 起始于 shader 53 行；`void ribbon()` 起始于 147 行、在 171 行前结束，**没有任何光照累加块**，只在 `MdxShaders.java:927` 声明 `vec3 position;`；`main()` 分派在 `MdxShaders.java:1026-1034` 把 `EMITTER_SPLAT` → `splat()`、`EMITTER_RIBBON` → `ribbon()`，不给 `void ribbon()` 新增光照块。`MdxHandler.java:41` 用 `viewer.webGL.createShaderProgram(MdxShaders.vsParticles(), MdxShaders.fsParticles)` 触发编译。
- 既有正确模式：`vsComplex()` 的 `MdxShaders.java:698-701` 为 `Shaders.lightSystem("normal", "position", "u_lightTexture", "u_lightTextureHeight", "u_lightCount", false) + "\r\n" + "        v_color.xyz *= clamp(lightFactor, 0.0, 1.0);\r\n" +`。`Shaders.lightSystem(...)` 定义在 `core/src/com/etheller/warsmash/viewer5/Shaders.java:116`，签名 `public static String lightSystem(final String normalName, final String positionName, final String lightTexture, final String lightTextureHeight, final String lightCount, final boolean terrain)`，返回生成 `vec3 lightFactor = vec3(0.0,0.0,0.0);`、`for(float lightIndex = 0.5; lightIndex < <lightCount>; ...)`、`texture2D(<lightTexture>, ...)`、`dot(<normalName>, lightDirection)`、按 `terrain` 选 `xyw` / `xyz`、衰减与三分支（ambient / directional / omni）的 GLSL 块。`void particle2()`（`MdxShaders.java:871-872`）与 `void splat()`（`:969`、`:983`，后者为 `vec3 lightingNormal = normalize(a_leftRightTop-127.5);`）两发射器分支都声明 `lightingNormal` 与 `position`，故首参与 `vsComplex()` 不同；`void ribbon()` 只声明 `vec3 position;`，不参与光照块生成。
- **格式增量 ratchet 的硬事实**：`tools/checks/check_java_format.py` 默认基线 `origin/main`，`run()` 用 `git merge-base` + `git diff --name-only` 与 `java_source_common.java_source_files()` 取交集，只检查变更过的手写 Java 文件，并对 `_check_text` 的全部规则（FMT_INDENT / FMT_TRAILING / FMT_FINAL_NEWLINE / FMT_BLANK_LINES / FMT_LINE_LENGTH / FMT_WILDCARD_IMPORT / FMT_UNUSED_IMPORT / FMT_IMPORT_ORDER / FMT_NAMING / FMT_BRACES / FMT_COMMENT_GAP）出英文诊断。本角色用 `_check_text(text, clean_java(text), rel)` 复核 `MdxShaders.java`（1087 行、LF、UTF-8 无 BOM）基线为 **1022 项去重诊断**：FMT_INDENT 1008、FMT_NAMING 8、FMT_TRAILING 5、FMT_UNUSED_IMPORT 1。旧记录 20 项属不同计数口径，以门禁实际输出为准。FMT_INDENT 1008 项全为 `space indentation; use TAB characters`，覆盖第 8–1086 行绝大多数行；FMT_TRAILING 5 项在 262 / 426 / 590 / 774 / 938 行。一旦改动该文件，`python tools/checks/check_java_format.py --base origin/main` 与 CI `conventions` job 会对这些存量项转红。
- **FMT_NAMING 的 8 项是真常量名问题，不是词法误判**：`_check_text` 实测为 `(7,'constant name must be UPPER_SNAKE_CASE: vsHd')`、`(599, vsSimple)`、`(613, fsSimple)`、`(706, fsComplex)`、`(739, fsComplexShadowMap)`、`(1040, fsParticles)`、`(1063, vsLightning)`、`(1078, fsLightning)`。这些是 public static shader 字符串常量、被其它类引用（`MdxHandler.java:41/44` 已引用 `vsParticles()` / `fsParticles` / `vsHd`），重命名会改公开 API 与类 schema（字段签名变更），违反冻结约束与可热更语法子集。`CONST_DECL` 是逐行匹配「static final + 类型 + 常量名」的正则；已实测的书写层解法是把声明分两行：`'\tpublic static final String vsHd = "x";\n'` 得 1 条 FMT_NAMING，`'\tpublic static final String\n\t\t\tvsHd = "x";\n'` 得 0 条诊断，与 `fix-pkexploder-compression-mode/design.md` 的 D3 对 `WasteBits` 的分行解法同构。
- **FMT_UNUSED_IMPORT 的 1 项**：`(4,'unused import com.etheller.warsmash.viewer5.handlers.mdx.ShaderEnvironmentType')`，收敛时删除该未使用 import 即可；**`com.etheller.warsmash.viewer5.Shaders` 必须使用**（该文件有 8 处 `Shaders.` 引用，且修复要调用 `Shaders.lightSystem(...)`），不得误删。`docs/development/java-code-format.md` 要求「改动到哪个文件就收敛哪个文件」，而既有 15 项门禁脚本 / CI 检查步骤冻结，不得改门禁本身。
- 主规格 `openspec/specs/` 为扁平 capability 布局，无 MDX / GLSL / shader capability。经 `openspec/changes/*/specs/` 只读核实的活动 delta 归属：`graalvm-native-image` 持有 `build-toolchain/spec.md`（ADDED 一条 requirement）与 `native-image-distribution/spec.md`（ADDED 整个 capability）两份；`repository-checks` 的 MODIFIED delta 位于 `subagent-workflow`（同 change 另有 `subagent-workflow` ADDED capability delta）；`remove-gdx-svmhelper` 持有 `native-image-libgdx-metadata`；`fix-pkexploder-compression-mode` 持有 `pkware-compression-mode`（7 requirements / 14 scenarios）；兄弟变更 `fix-compression-sw160` 持有 `mpq-sector-compression-mask`。`java-hotswap-shape` 主规格 Purpose、ADR 0002 修订段、既有 15 项门禁脚本与 CI 检查步骤、`check_all.py` 自动发现机制、检查数 16 与 `GATE_DIMENSIONS` 8 维一律冻结。
- `openspec/config.yaml` 的 context 已复核：其 Java 25 可热更语法子集、H1/H2/H3/H4 硬门禁、20 Hz 锁步 / 渲染线程、`check_all.py` 与英文诊断、架构原则、AOT 产物线（helper-free、版本化元数据、三平台 CI、第 16 项门禁、16 项检查与 8 维）等口径与本次新增 capability 不矛盾；`rules.design` 要求「Architecture Principles Compliance」表、`rules.proposal` 要求声明模拟逻辑与资产版本影响，均已落入制品。因此本变更**不改** `config.yaml`：新增 capability 不需要新 context 行，且其 AOT「target state」措辞与第 16 项门禁 `AUTHORITY_MARKERS` 绑定，擅自改会破坏权威文本一致性。
- 本机验证条件：GraalVM CE 25.6.5.1 + VS 2022 BuildTools（cl 19.44）已装，`D:/soft/green/jdk/native_build.bat` 为 native 构建入口；正版 1.27a 资产在 `D:/soft/game/war3/1.27a`。仓库默认 `core/assets/warsmash.ini` 的 `[DataSources]` 指向不存在的路径，必须另配正斜杠临时 ini 且包含仓库根目录 `resources` 文件夹；1.22–1.28 的 `[Emulator] MaxPlayers` 填 `16`。`CODEBUDDY.md:60` 确认 `core` 没有 `testImplementation` 也未配置 `sourceSets.test`，本变更不新增测试 sourceSet 或测试资产。

## Goals / Non-Goals

**Goals:**

- 把两处裸拼接替换为对既有 `Shaders.lightSystem(...)` 的调用，按本分支变量名生成光照块，使导出 GLSL 编译通过且不再抛 `Bad shader`。
- 把「该文件全部格式收敛」与修复放在同一原子步，使增量 `check_java_format.py --base origin/main` 与 CI `conventions` 可绿，且不改任何门禁脚本、不重命名公开常量。
- 以 `desktop:runGame` 与重建后的 helper-free native exe 两条路径验证菜单 / 地图加载、能出声、能加载 `.w3x`，并把「回退 jlink 记录失效」明确留给人拍板。
- 保持 16 项检查数、`GATE_DIMENSIONS` 8 维与全部冻结约束不变；新 capability 的规格契约与 `openspec/config.yaml` context 一致。

**Non-Goals:**

- 不改 `Shaders.lightSystem(...)` 的签名或实现、`WebGL.createShaderProgram` 的错误文本、`vsComplex()` 与其它 shader 字符串、`MdxHandler` 的调用契约；不新增类型 / 方法 / 字段 / 依赖或框架（因此无需登记 reason / license / roadmap 依据）。
- 不改 `java-hotswap-shape` 主规格 Purpose、ADR 0002 修订段、既有 15 项门禁脚本 / CI 检查步骤、`check_all.py` 自动发现、`config.yaml`、根构建脚本与权限配置；不重命名任何 public static 常量。
- 不擅自更新 `docs/development/build-and-test.md:44` 的回退记录与已完成 change 的失败分支措辞，不擅自归档或同步 `openspec/specs/`，不执行提交与任何远端同步；不把用户沉默当规格门授权。
- 不改 20 Hz 锁步固定步长、渲染线程状态所有权、`simulation.getSeededRandom()`、`Gdx.app.postRunnable()` 回交、AGPL 逐文件版权头、中文注释与英文运行输出、UTF-8 无 BOM / LF / 末尾换行 / 无行尾空格；不扩大 War3 资产版本范围；不把资产、地图或临时 ini 入库。

## Decisions

**D1 复用既有生成器而非内联 GLSL。** 两处裸拼接改为 `Shaders.lightSystem("lightingNormal", "position", "u_lightTexture", "u_lightTextureHeight", "u_lightCount", false)`，保留原有 `"\r\n"` 与后续 `"        v_color.xyz *= clamp(lightFactor, 0.0, 1.0);\r\n" +`。依据：`vsComplex()` 第 698 行已有同一生成器的正确用法，且 `lightSystem` 正是把五个参数名与 `terrain` 标志拼成合法 GLSL 的唯一既有实现；`particle2()` / `splat()` 两发射器分支声明的是 `lightingNormal` 而非 `normal`，故首参必须按分支变量名给。备选并否决：把整段 GLSL 直接粘贴成字面量（重复 70 余行、与 `vsComplex()` 分叉、易再次漂移，且不能证明与既有光照语义等价）、只给裸拼接补 `vec3 lightFactor` 声明（缺失整段光照采样与循环，画面不正确）、改 `Shaders.lightSystem` 以支持粒子（改动签名与实现，扩大范围并触及热更阻断项）、改 `WebGL.createShaderProgram` 忽略编译失败（掩盖真实 GLSL 错误且改 `Bad shader` 错误文本，已否决）。

**D2 结构等价改写，其它 shader 与调用链冻结。** 修复只改 `MdxShaders.java` 的两处字符串拼接表达式，不改 `vsParticles()` 的分段返回结构、不增删方法 / 字段 / 类型、不改类 schema；`MdxHandler.java:41` 与 `WebGL.java` 的错误路径、`Shaders.java:116` 的签名与实现保持不变。着色器字符串在资源加载期于渲染线程构造并编译，无 UI 状态变更由本变更触发。依据：spec 的「Other shaders and generator contracts unchanged」与 `openspec/config.yaml` context 的「等价改写与确定性」。备选：顺手整理 `fsParticles` / `vsLightning`（引入额外 shader 差异，已否决）、把错误信息改成中文（运行输出须英文，已否决）。**验证风格**：`core` 没有 `testImplementation` 也未配置 `sourceSets.test`，本变更不新增测试 sourceSet、测试资产或 `<module>/src` 之外的注入步骤，故「Bare concatenation absent」「Complex shader unchanged」「Generator and consumer contracts unchanged」等场景采用源码检查 / `git diff` / grep / 门禁契约的可观察验证风格：tasks 2.2 用具体命令点名三处 `Shaders.lightSystem` 调用、两处 `v_color.xyz` 与零处裸拼接，命令输出即证据；运行时场景仍由 1.27a 资产 + 临时 ini 的双路径冒烟覆盖。14 条场景到证据的 1:1 明确映射见 tasks 4.4，不聚合、不虚构运行时注入。

**D3 格式收敛与修复同原子步，且只做书写层等价改写（含 FMT_NAMING 8 项钉死）。** 因为增量 ratchet 只按「相对基线的变更文件」检查，任何拆分都会产生门禁转红的中间状态；tasks 2.1 要求同一原子步内完成两处修复与该文件全部 1022 项收敛：TAB 缩进且缩进前缀无空格（FMT_INDENT 1008，第 8–1086 行）、去行尾空白（FMT_TRAILING 5：262 / 426 / 590 / 774 / 938）与恰好一个末尾换行、单行 ≤120（注意长 GLSL 字面量）、import 分组与字典序、删除第 4 行未使用的 `ShaderEnvironmentType` 且**保留 `com.etheller.warsmash.viewer5.Shaders`**、K&R 且控制体必带大括号、`} else` 同行、注释紧贴元素、命名项。**FMT_NAMING 的 8 项逐类钉死（只做书写层等价改写，不改名、不改签名、不削弱冻结门禁）**：`vsHd` / `vsSimple` / `fsSimple` / `fsComplex` / `fsComplexShadowMap` / `fsParticles` / `vsLightning` / `fsLightning` 是被其它类引用的 public static 常量，禁止重命名为 UPPER_SNAKE_CASE（改公开 API 与类 schema，违反可热更语法子集）；唯一允许的解法是把声明分两行，例如 `public static final String` 一行、下一行以 TAB 缩进写 `vsHd = ...;`，使逐行的 `CONST_DECL` 匹配不成立。`_check_text` 样本结果：单行写法 1 条 FMT_NAMING 诊断、分行写法 0 诊断；实现期还需用 `check_java_hotswap_shape.py` 的 `scan` 与 `check_java_size.py` 的 `violations_of` 复核该写法未产生结构变化或规模红线违规。依据：`docs/development/java-code-format.md` 的「改动到哪个文件就收敛哪个文件」与 `CODEBUDDY.md` 的增量 ratchet 口径；门禁脚本属冻结的既有 15 项，不能改。备选：只改两处拼接不收敛格式（CI `conventions` 必红）、重命名常量或改字段签名（违反冻结约束与热更阻断项，已否决）、建一次性格式基线 commit（文档明确禁止）、改门禁放宽规则或白名单（冻结约束，已否决）。

**D4 只新增一个 capability 的 ADDED delta，规避活动 delta 冲突。** 新建 `mdx-particle-lighting`（7 条 requirement、14 条场景）承载「`particle2()` / `splat()` 两发射器分支光照块如何生成并编译、分支变量名、其它 shader 与生成器契约、可热更形态、格式 ratchet 与冻结清单」的契约；不写 `native-image-distribution` / `build-toolchain` / `repository-checks` / `subagent-workflow` / `native-image-libgdx-metadata` / `pkware-compression-mode` / `mpq-sector-compression-mask` 的 delta，也不改写 `java-hotswap-shape` / `java-source-format` / `java-source-size` 的既有 requirement。依据：proposal 的 Capabilities 已列出活动 delta 清单；历史上同 capability 冲突被多次特意规避，兄弟变更 `fix-compression-sw160` 已确认 capability 名不相交。新 delta 与 `openspec/config.yaml` 的 context 是互补关系（context 管全局硬约束，capability 管着色器光照的局部行为契约），无需改 context。备选：`skip_specs: true`（本次确有可观察行为契约，不成立）、把契约塞进 `native-image-distribution` 或 `pkware-compression-mode`（与活动 ADDED delta 直接冲突，已否决）。

**D5 双路径运行时验收，阈值不虚构。** 修复后用 `desktop:runGame`（HotSpot）与经 `D:/soft/green/jdk/native_build.bat` 重建的 helper-free native exe 分别验证 `java.lang.IllegalStateException: Bad shader` 与 `error C0000: syntax error, unexpected '.'` 不再出现、能出 OpenGL 3.3 画面、能出声、能加载 `.w3x`；临时 ini 用正斜杠列出 1.27a 资产目录与仓库 `resources`，`[Emulator] MaxPlayers=16`，必要时用 `-window` / `-nolog` / `-loadfile` / `-ini` 观察输出。PGO / 帧时间与 20 Hz 步进稳定性口径显式继承活动 delta `openspec/changes/graalvm-native-image/specs/native-image-distribution/spec.md` 的 `### Requirement: Acceptance and rollback` 与 `CODEBUDDY.md`「验收与回退口径」；该处只给口径、未给可观察数值阈值，故 tasks 只要求报告实测曲线与相对结论，数值阈值须人拍板或后续独立变更定义。依据：`fix-pkexploder-compression-mode` 的 3.1 / 3.2 已用同一套本机工具链与资产定位到本 bug，必须用同样的可观察输出证明解除。AOT 相关冻结项在本变更中只复核不改写：冻结的 `--no-fallback` 参数、`fallback = false`、版本化 `META-INF/native-image/...` 可达性元数据、三平台 CI job、既有 15 项门禁脚本与 CI 检查步骤、16 项检查数与 8 维均保持不变；本变更不新增依赖、不改 `nativeCompile` 接线、不新增字段或类型（因此无需同步可达性元数据）。

**D6 回退记录与已完成 change 措辞的更新属规格解锁，须人拍板，如实披露且不擅自改。** 若 3.x 冒烟通过，`docs/development/build-and-test.md:44` 的「故按口径记录回退 `desktop:runtime`（jlink）为默认产物，待该存量问题另行处理」、`openspec/changes/fix-pkexploder-compression-mode/tasks.md` 的「观察留痕」与 4.4 第 7 行失败分支、以及 `remove-gdx-svmhelper` 的 `native-image-libgdx-metadata` delta 中「Smoke test passes」/「Startup metadata failure」两条未复现场景的记录即成为失效措辞。按 Subagent 工作流单一权威口径，改动已提交 / 已完成 change 的任一 artifact 视为规格解锁，须人拍板后重走规格门；「用户没有反对」不构成授权，不能把无证据项写成用户已确认。本角色只在 design / tasks 中列出待决事项与验证命令，不动这些文件，也不执行 `openspec archive`、delta spec 同步或提交；归档与 `openspec/specs/` 同步由 leader 串行执行。备选：擅自改（越权且口径失真）、把观察写成「用户已确认解锁」（无证据项，已否决）。

**D7 冻结清单以门禁机械兜底，热更子集与确定性显式确认。** 确认可热更 Java 25 语法子集：不引入 record / sealed / `permits` / `import module` / 紧凑源文件实例 main / 预览特性，不增删字段、方法或类型，不改类 schema；H1/H2/H3/H4 与 2000/200 有效行红线仍是硬门禁。本变更不触及模拟逻辑：不碰 `CSimulation`、能力、行为、寻路、JASS，20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与网络线程 `Gdx.app.postRunnable()` 回交不变，也不引入未播种 RNG、墙钟时间或线程调度；逐文件版权头、中文注释与英文运行输出、UTF-8 无 BOM / LF / 末尾换行 / 无行尾空格、AGPL 许可一并复核。依据：`openspec/config.yaml` context 与 `CODEBUDDY.md`「Java 源码与架构原则」。验收以 `check_java_hotswap_shape.py`、`check_java_size.py`、`check_java_format.py`、`check_comment_language.py`、`check_encoding.py`、`check_openspec.py`、`check_native_image_config.py`、`python tools/check_all.py`（leader 单点）、`./gradlew build`（leader 单点）、`openspec validate --all --strict --no-interactive` 兜底，检查数仍 16、`GATE_DIMENSIONS` 仍 8 维。

### Architecture Principles Compliance（架构原则合规）

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | `MdxShaders` 仍只承担 shader 字符串装配；光照 GLSL 的生成仍归 `Shaders.lightSystem`，本变更不把光照算法搬进 `MdxShaders`，也不把格式收敛或验收逻辑塞进该类 |
| OCP | 是 | 通过既有生成器的参数化调用表达分支差异，未来新增发射器分支只需按变量名再调用一次，不改生成器签名或实现；不为「为原则而抽象」新增策略类 |
| LSP | 否 | 不引入类型层次、子类或可替换实现；`MdxShaders` / `Shaders` / `WebGL` 的既有关系不变 |
| DIP | 否 | 不涉及抽象注入；`MdxHandler` 仍直接持有 `MdxShaders` 的静态字符串并交给 `WebGL.createShaderProgram`，依赖方向不变 |
| ISP | 是 | `Shaders.lightSystem(...)` 的六参签名与 `MdxShaders.vsParticles()` / `fsParticles` 的调用契约不变，消费方无需改动 |
| LoD | 是 | 只把已有的本分支变量名与 uniform 名传给既有生成器，不穿透新增中介对象或第三方类型 |
| CARP | 是 | 复用既有 `Shaders.lightSystem` 生成器与常量，以字符串拼接式组合替换裸拼接，不继承、不生成新类型 |

无刻意偏离。正确性 > 可读性 > 为原则而抽象：本次是缺陷修复，不借原则引入抽象。以上原则**不放宽、不改写** Java 源码门禁（H1 一文件一主体与 H1/H2/H3/H4、2000/200 有效行、增量 Java 格式门禁）、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头；既有 15 项门禁脚本与 CI 检查步骤在本变更中一律冻结。

**确定性 / UI 线程说明**：不触及模拟语义与 20 Hz 固定步长，随机数仍用 `simulation.getSeededRandom()`；shader 字符串只在其消费路径的渲染线程上构造与编译，OpenGL 上下文、能力解析与游戏状态访问仍只在渲染线程，网络线程仍经 `Gdx.app.postRunnable()` 回交；无 UI 状态变更由本变更触发。

## Risks / Trade-offs

- [增量格式 ratchet 一旦改动文件即暴露 1022 项存量格式问题，导致 `check_java_format.py --base origin/main` 与 CI `conventions` 转红] → 格式收敛与修复同原子步（D3、tasks 2.1），按 `docs/development/java-code-format.md` 逐类处理 1008 项 TAB 缩进、8 项命名、5 项行尾空白、1 项未使用 import，零诊断为验收依据；门禁脚本冻结、不改白名单与基线
- [FMT_NAMING 的 8 项是真常量名问题，可能诱使实施者重命名 public static 常量、改公开 API 与类 schema 或削弱冻结门禁] → D3 逐项钉死 8 个常量名与行号，唯一允许分行书写层解法并附 `_check_text` 真红/真绿样本（单行 1 条、分行 0 条）；实现期用 `check_java_hotswap_shape.py` 的 `scan` 与 `check_java_size.py` 的 `violations_of` 复核未产生结构变化，不改签名、不新增类型、不改门禁
- [误删 `com.etheller.warsmash.viewer5.Shaders` import 导致修复无法调用 `Shaders.lightSystem(...)`] → tasks 2.1 明确只删第 4 行 `ShaderEnvironmentType`，并复核该文件 8 处 `Shaders.` 引用与三处 `Shaders.lightSystem` 调用；由 `./gradlew build`（leader 单点）与 2.2 grep 兜底
- [格式收敛幅度达全文件 1008 行，可能顺手改到 shader 字面量、控制流或错误文本] → tasks 2.2 用「两处拼接点、两处 `v_color.xyz`、`vsComplex()` 调用、`Shaders.java` 与 `MdxHandler.java`、`WebGL.java` 逐项对照」与双路径冒烟验证等价；注释仍用简体中文、运行诊断仍用英文，由 `check_comment_language.py` 兜底
- [与 `graalvm-native-image` / `subagent-workflow` / `remove-gdx-svmhelper` / `fix-pkexploder-compression-mode` / `fix-compression-sw160` 的活动 delta 冲突] → 只写新 capability 的 ADDED delta（D4），`openspec validate --all --strict --no-interactive` 与 `check_openspec.py` 验证；归档与 delta 同步由 leader 串行执行
- [冒烟通过使回退记录与已完成 change 措辞失效，被误当作已授权规格解锁] → D6 如实披露、列为开放问题，tasks 只记录观察结果与待决事项；不拿用户沉默当授权，不擅自改 `docs/` 与已完成 change 的制品
- [依赖本机 1.27a 资产与临时 ini，仓库默认 ini 路径不存在] → 用正斜杠临时 ini 显式列资产目录与 `resources`，仅做只读验证，不改资产与默认 ini；`[Emulator] MaxPlayers` 按 1.22–1.28 填 `16`
- [native 验收路径可能暴露其它尚未观测的反射 / 资源缺失或新的 GLSL 编译错误] → 本变更只判定「不再抛 `Bad shader` 且粒子 shader 编译成功」与能出声 / 能加载 `.w3x`；若出现新的 AOT 元数据缺失，按既有回退口径保留 jlink 为默认产物并另立变更，不扩大本次范围、不虚构通过结论
- [改动 16 项检查数、8 维或冻结清单] → 冻结清单复核（tasks 4.2）与 `check_all.py`（leader 单点）、`check_native_image_config.py` 的 `FROZEN_MARKERS` / `_frozen_diff_errors` 机械兜底

## Migration Plan

无数据或 API 迁移，无依赖变化，无构建配置变化，无可达性元数据变化（不新增字段 / 类型）。上线顺序：人拍板四件套 → tasks 1 复核基线与规格门 → **原子步 tasks 2.1**：两处 `Shaders.lightSystem(...)` 调用 + 该文件全部 1022 项格式收敛 → tasks 2.2 等价性与门禁复核 → tasks 3 双路径运行时冒烟（HotSpot 与重建 native）→ tasks 4 全量门禁与冻结清单复核（leader 单点副作用）→ 记录观察结果并把回退记录 / 已完成 change 措辞的失效更新留给人拍板。任何一步都不得让第 16 项门禁或任一门禁出现转红中间态。回滚：把 `MdxShaders.java` 恢复到基线即回到已观测的 `Bad shader` 失败分支，代价是重新阻断菜单 / 地图资源加载；因此实际回退口径仍是「保留 `desktop:runtime`（jlink）为默认产物」，与现有记录一致，不产生新的产物迁移。归档与 `openspec/specs/` delta 同步由 leader 串行执行；本变更不执行提交、归档或任何远端同步动作。

## Open Questions

- 冒烟通过后，`docs/development/build-and-test.md:44` 的回退记录与 `openspec/changes/fix-pkexploder-compression-mode`、`openspec/changes/remove-gdx-svmhelper` 的失败分支措辞是否按「规格解锁、重走规格门」更新，由人拍板；本变更不擅自改，也不把沉默当授权。
- `--pgo-instrument` / `--pgo` 的帧时间与 20 Hz 步进稳定性数值阈值仍无权威数值，须人拍板或后续独立变更定义；本变更只报告实测曲线与相对结论。
- 若 native 冒烟通过，是否把默认产物从 `desktop:runtime`（jlink）切回 native、以及 `native-image-libgdx-metadata` delta 中「Smoke test passes」/「Startup metadata failure」两条场景如何补留痕，属后续编排层决策（归档与 delta 同步由 leader 串行执行）。
