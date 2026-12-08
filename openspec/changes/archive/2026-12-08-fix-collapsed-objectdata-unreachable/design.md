# Design

## Context

见 proposal.md 的 Why。补充只读核实结论：

- `CollapsedObjectData.applyChange`（`:81-221`）是 H3 禁 switch 下把 `switch` 转写为 `do { ... } while (false)` + 累积 `if` 链的实现：`_sw20` 取 `change.getVartype()`，`_swMatched20` 是 5 个 `VAR_TYPE_*` 常量的或（`INT=0` / `REAL=1` / `UNREAL=2` / `STRING=3` / `BOOLEAN=4`），每个分支以 `break` 跳出循环。该形态与已归档 `fix-geometry-emitter-type-dispatch` 的「整数误套 Enum 模板」同属拆分转写遗留。
- 循环体内最后的 `if (... || !_swMatched20)`（`:212`）抛出 `"Unsupported type: " + change.getVartype()`（`:214`），是既有诊断；`} while (false);`（`:217`）之后无条件执行 `throw new IllegalStateException("unreachable");`（`:218`），因此任何一次成功 `break` 都会落到该行抛异常，正常路径必然中断。
- 双路径栈完全一致：`terrain_hotspot_after.log:346` 与 `terrain_native_after.log:2673` 均为 `runTask11`（`War3MapViewerMapLoader:356`）→ `War3Map.readModifications:156` → `Warcraft3MapRuntimeObjectData.load:277,136` → `CollapsedObjectData.apply:54` → `applyChange:218`；两份日志的 `Loaded` / OpenGL 3.3 / TOC 行都在，异常发生在地形之后的 Object Editor 变更集阶段，而非 FDF 帧或 AOT 元数据阶段。
- `check_java_format._check_text` 对目标文件的全量基线为 26 项诊断：13 项 `FMT_BRACES`、9 项 `FMT_INDENT`、2 项 `FMT_NAMING`（`throw new IllegalStateException(...)` 的方法名误报）、1 项 `FMT_IMPORT_ORDER`、1 项 `FMT_LINE_LENGTH`。其中 `:217` 的 `FMT_BRACES` 是 `do-while` 尾部被 CONTROL 正则误判为控制体；改动该文件即触发相对 `origin/main` 的增量 ratchet，必须同落地收敛。
- 仓库内另有 6 处 `IllegalStateException("unreachable")` 哨兵（`CAbilityAttack.java` 与 5 个 `Mdlx*` 转写文件），本变更不批量整改。
- 可热更 Java 25 语法子集与 H1 一文件一主体 / H2 无 lambda 与方法引用 / H3 无 switch / H4 无结构生成型语法、2000/200 有效行红线是全量硬门禁，不因本变更放宽；`check_java_hotswap_shape.py` / `check_java_size.py` / `check_java_format.py` 与既有 15 项门禁脚本 / CI 检查步骤冻结。
- AOT 产物线：`--no-fallback` 在 GraalVM 25 已废弃、仅作为冻结无效参数保留，封闭世界由 `fallback = false` + 版本化 `META-INF/native-image/...` + 冒烟 / 第 16 项门禁暴露缺失；三平台 CI job、`metadataRepository` 1.0.24、`graalvmNative.agent` 采集口径与 16 checks / 8 维度 / 自动发现不变。本变更不引入新的反射 / JNI / 资源目标。

## Goals / Non-Goals

**Goals:**

- 让成功应用一条 Object Editor 变更的控制流正常结束，使 HotSpot 与 native 双路径的 `-loadfile` 地图加载不以 `IllegalStateException: unreachable` 中断，且分派判定顺序与取值表达式不变。
- 保持可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行红线与增量格式 ratchet 全绿。
- 为 `graalvm-native-image` 的冒烟与 PGO 验收解除最后阻断，不改变其默认产物结论。

**Non-Goals:**

- 不改任何方法 / 字段 / 类签名、`run()` 或 `apply()` 签名、字段声明、类型与依赖；不改着色器、SLK/INI 单位数据语义与地图 Object Editor 变更集结构。
- 不批量整改其它 6 处 unreachable 哨兵与拆分类；不改 FDF/TOC、ini、War3 资产、构建文件与 CI；`docs/` 至多在相关页面补一句现状说明，按 `writing-docs.md` 保持四向 See also 与链接有效。
- 不触及 20 Hz 锁步确定性、`simulation.getSeededRandom()`、渲染线程状态所有权与 `Gdx.app.postRunnable()` 回交；不引入墙钟时间或线程调度。
- 不改 `desktop:runtime`（jlink）默认产物结论、ADR 0003 状态、`desktop/build.gradle`、版本化元数据与第 16 项门禁标记 / 自测。

## Decisions

**D1 以结构等价改写收敛终止控制流。** 把 `_sw20` 的 `do-while` + `break` 转写改为等价的 `if` / `else if` 链（分支谓词由累积前缀条件推得，取值表达式与 `setField` 调用顺序逐条保留），删除循环体外无条件的 unreachable 哨兵，保留 `Unsupported type` 诊断作为未命中分支的失败路径。依据：既满足 H3 无 switch 与热更语法子集，又能在同一落地收敛 `:217` 的 `FMT_BRACES` 误报与 26 项格式诊断；改动只发生在方法体，不改任何签名。备选：仅把 `:218` 的 throw 移入循环体内（`:217` 的 do-while 尾部误报仍无法收敛，已否决）、改 `break` 语义或吞掉异常（改变可观察行为，已否决）、恢复 switch 语法（违反 H3，已否决）。

**D2 单文件与格式收敛同一原子步。** 只用等价语句与显式分支，不引入 switch、lambda、方法引用、嵌套 / 匿名类型、record / sealed / `import module`；`throw new` 的 `FMT_NAMING` 误报沿用仓库既有惯例改为 `new java.lang.IllegalStateException(...)` 的全限定构造名，import 组按字典序与分组空行调整但不新增 / 删除依赖，缩进改 TAB、`} else` 同行、超长行折行。先用 `check_java_format._check_text` 预检，再与代码修复同一落地收敛到 0 诊断，落地后立即跑 `python tools/check_all.py`、`./gradlew build`、`openspec validate --strict`。依据：H1/H2/H3/H4 与增量 ratchet 冻结，门禁脚本本身不得削弱。备选：只改控制流并放任门禁转红（违反统一入口，已否决）。

**D3 双路径带地图冒烟验收，不动 AOT 配置。** 用本机 1.27a 资产 + 正斜杠临时 ini + `OrcX02.w3x` 复现 HotSpot（`desktop:runGame -Pargs="-loadfile ..."`）与重建后的 native exe，检查 `IllegalStateException: unreachable` 计数为 0、OpenGL 3.3 / `Loaded` / 地形之后的正向行仍在、AOT 元数据异常计数仍为 0；随后回到 `graalvm-native-image` 继续 2.1 / 5.3。依据：本变更不引入新反射 / JNI / 资源目标，版本化元数据与三平台 CI 无需改动；按制品沿用，`desktop:runtime`（jlink）仍是默认产物。备选：为该类登记反射元数据（纯字段写入，无意义，已否决）。

**D4 渲染线程、确定性与资产范围不变。** 变更集应用仍在 LwjglApplication 渲染线程的地图加载链上；不把状态或绑定移到网络线程，不新增 `postRunnable` 回调；不碰 `CSimulation`、技能、行为、战斗、投射物、寻路与 JASS；资产版本仍为 1.22–1.32.10，不引入 1.33+ 模型与 Lua。依据：20 Hz 锁步确定性与渲染线程状态所有权是项目硬约束，且此修复只补齐转写控制流。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | `applyChange` 只负责按变量类型写入字段，失败诊断与循环推进职责不混 |
| OCP | 是 | 以既有分支谓词扩展等价控制流，不改签名、常量或数据结构接口 |
| LSP | 否 | 不引入类型层次 |
| DIP | 否 | 不新增抽象依赖 |
| ISP | 是 | 只依赖既有的 `GameObject` / `Change` 接口与元数据字段 |
| LoD | 是 | 只与传入的游戏对象、变更列表与元数据字段交互 |
| CARP | 是 | 不继承、不新增工具类，只做等价语句改写 |

以上原则**不放宽** H1 一文件一主体、H1/H2/H3/H4、2000/200 有效行红线、Java 格式门禁、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头。

## Risks / Trade-offs

- [累积 `if` 条件与 `if` / `else if` 链并非严格等价] → 逐条核对 `_swMatched20` 与 5 个 `VAR_TYPE_*` 常量的前缀关系，保证首个命中分支与 `break` 语义一致，并用双路径地图加载正向行复核
- [格式收敛牵动多行布局与 import 分组] → 只做结构等价改写，预检与落地两次校验 0 诊断，`git diff` 复核无签名 / 常量值 / 调用顺序变化
- [HotSpot 与 native 行为差异] → 双路径同一 ini、同一资产集与同一地图冒烟，各自检查 `IllegalStateException: unreachable` 与 AOT 元数据异常计数；native 栈行号不精确时以异常类型与链为准
- [误改冻结清单或 AOT 配置] → 落地后 `git diff --name-only origin/main -- <15 项门禁脚本 + java-hotswap-shape 主规格 + ADR 0002>` 为空，第 16 项门禁仍报 161 项、16 checks / 0 issues
- [变更集应用之后还有其它存量缺口] → 只修复已定位的 unreachable 哨兵；若冒烟暴露新的下游问题，按「下游存量问题各自另起变更」口径另起变更

## Migration Plan

无数据或 API 迁移。上线顺序：四件套与规格门 → 原子步控制流修复 + 格式收敛 → 全量门禁 / 构建 / strict → 双路径带地图冒烟 → 回到 `graalvm-native-image` 继续 2.1 / 5.3。回滚只需还原 `CollapsedObjectData.java` 的方法体；两条既有产物线与 16 项门禁不受影响；本变更不执行任何远端同步动作。
