# Design

## Context

见 proposal.md 的 Why。补充只读核实结论：

- `BattleNetUI` 构造期连续调用 `rootFrame.getFrameByName(...)` 取战网面板并立即 `setVisible(false)`；其中 `ChangeEmailPanel` / `ChangePasswordPanel` / `PasswordRecoveryPanel` / `EmailBindPanel` 在仓库 FDF/TOC 与本机 1.27a 资产中均无定义，返回 null。`MenuUIMainPart1.run` 构造 `BattleNetUI` 时因此抛 `NullPointerException`，栈链为 `MenuUI.main` → `WarsmashGdxMenuScreen.show`。
- HotSpot 与 helper-free native 双路径复现同一 NPE；native 侧已通过版本化元数据解除 `JPEGImageReader` / `JPEGQTable` / `SampleModel` / `ByteComponentRaster` / `BufferedImage` / 音频反射构造等全部 AOT 元数据缺口，日志中 `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` 计数均为 0，OpenGL 3.3 上下文与 `WarsmashGdxMenuScreen - Loaded` 均存在。该 NPE 是 `graalvm-native-image` 2.1 / 5.3 验收的最后阻断项。
- 主规格 `fdf-frame-inflation` 只约束 `GameUI.inflate` 的返回传播与 `getFrameByName` 的返回语义，不覆盖「调用方对未定义帧的容错」；本变更用新 capability 承载，不改其 requirement。
- `check_java_format.py` 是相对 `origin/main` 的增量 ratchet，改动 `BattleNetUI.java` 会触发该文件全量格式诊断收敛；`check_java_hotswap_shape.py` / `check_java_size.py` / `check_comment_language.py` 是全量硬门禁。
- AOT 产物线权威文本、第 16 项门禁、三平台 CI 与 15 项既有门禁脚本均按冻结口径不变；`--no-fallback` 在 GraalVM 25 已废弃，封闭世界由 `fallback = false` + 版本化元数据 + 冒烟/门禁检查暴露缺失。

## Goals / Non-Goals

**Goals:**

- 让菜单构造在未定义战网面板存在时继续完成，HotSpot 与 native 双路径都不再以 NPE 中断，且已解析帧的行为不变。
- 保持可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行红线与增量格式 ratchet 全绿。
- 为 `graalvm-native-image` 的冒烟与 PGO 验收解除最后阻断，不改变其默认产物结论。

**Non-Goals:**

- 不补写 FDF/TOC 帧定义、不改 `GameUI` / `GameUIInflatePartN` / `MenuUI.java` / ini / War3 资产。
- 不实现战网账号面板的业务功能（改邮箱、找回密码等），不新增类型、方法、字段或依赖。
- 不改 `desktop/build.gradle`、`META-INF/native-image/...`、CI、第 16 项门禁标记与自测、`openspec/config.yaml` 与 CODEBUDDY.md；`docs/` 仅在 `docs/explanation/feature-completeness.md` 补一句战网账号面板未实现的现状说明，按 `writing-docs.md` 保持四向 See also 与链接有效。
- 不触及 20 Hz 锁步确定性、`simulation.getSeededRandom()`、渲染线程状态所有权与 `Gdx.app.postRunnable()` 回交。

## Decisions

**D1 判空容错而不是补齐 FDF 帧定义。** 构造期仅在 `getFrameByName` 返回非 null 时设置初始可见性，缺失面板跳过。依据：这些面板在仓库与 1.27a 资产中从未定义，补齐需要臆造帧层级、锚点与布局，属于未完成的战网 UI 功能而非回归；现状下它们本就不存在，跳过 `setVisible` 不改变可观察 UI。备选：在 `SmashFrameDef.toc` 或 FDF 中补四个面板（需猜布局，破坏 FDF 不变式，已否决）、让 `getFrameByName` 返回占位帧（改变 `fdf-frame-inflation` 的返回语义，已否决）。

**D2 改动限定在 `BattleNetUI.java` 的构造期语句。** 只用等价的显式 for 循环 / 判空语句，不引入 lambda、方法引用、嵌套类、switch 或新类型；不调整方法签名与字段。依据：H1/H2/H3/H4 与热更结构冻结，且 `fdf-frame-inflation` 的 requirement 明确要求 `getFrameByName` / `createFrame` 签名与返回语义不变。备选：把容错抽成公共工具方法（新增抽象且改变类 schema，已否决）。

**D3 格式 ratchet 与代码修复同一原子步收敛。** 先用 `check_java_format._check_text` 预检全文件诊断，再把 TAB 缩进、`} else` 同行、未使用 import 与全限定构造名等收敛到 0 诊断，落地后立即跑 `python tools/check_all.py`、`./gradlew build` 与 `openspec validate --strict`。依据：`check_java_format.py` 只检查相对基线有变更且在手写范围内的 Java 文件，改动即触发全文件检查；门禁脚本本身冻结不得削弱。备选：只改一行并放任门禁转红（违反统一入口，已否决）。

**D4 验收用双路径冒烟，不动 AOT 配置。** 用本机 1.27a 资产 + 正斜杠临时 ini 复现 HotSpot（`desktop:runGame`）与 native exe，检查 `Loaded` 之后 `BattleNetUI` NPE 计数为 0、AOT 元数据异常计数仍为 0；随后回到 `graalvm-native-image` 继续 2.1 / 5.3。依据：本变更不引入任何新的反射 / JNI / 资源目标，版本化元数据与三平台 CI 无需改动；按制品沿用，`desktop:runtime`（jlink）仍是默认产物。备选：为四个面板登记反射元数据（面板类都不存在，无意义，已否决）。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | 容错只负责构造期可见性初始化，不承载 FDF 解析或战网业务 |
| OCP | 是 | 以判空扩展「缺失帧」情形，不改既有帧创建与查找接口 |
| LSP | 否 | 不引入类型层次 |
| DIP | 否 | 不新增抽象依赖 |
| ISP | 是 | 只依赖既有的帧查找契约 |
| LoD | 是 | 只与 `rootFrame` 的既有查找结果与可见性接口交互 |
| CARP | 是 | 不继承、不新增工具类，只用组合式语句 |

以上原则**不放宽** H1 一文件一主体、H1/H2/H3/H4、2000/200 有效行红线、Java 格式门禁、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头。

## Risks / Trade-offs

- [判空后四个战网面板始终不可见，等于把未完成功能静默跳过] → 与「帧定义不存在」的现状等价；不新增占位帧，不宣称这些面板可用，留待专门变更实现
- [格式收敛牵动多行布局] → 只做结构等价改写，预检与落地两次校验 0 诊断，`git diff` 复核无签名 / 字段名变化
- [HotSpot 与 native 行为差异] → 双路径同一 ini 与同一资产集冒烟，各自检查 NPE 与 AOT 元数据异常计数
- [误改冻结清单] → 落地后 `git diff --name-only origin/main -- <冻结文件>` 为空，第 16 项门禁仍报 161 项、16 checks / 0 issues

## Migration Plan

无数据或 API 迁移。上线顺序：四件套与规格门 → 原子步修复 + 格式收敛 → 全量门禁 / 构建 / strict → 双路径冒烟 → 回到 `graalvm-native-image` 继续验收。回滚只需还原 `BattleNetUI.java` 的构造期语句；两条既有产物线与 16 项门禁不受影响；本变更不执行任何远端同步动作。
