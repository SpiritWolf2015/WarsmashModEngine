# Design

## Context

见 proposal.md 的 Why。补充现状约束：

- `AbilityDataUI.java:141-143` 在 `for (final String alias : abilityData.keySet())` 内构造 `AbilityDataUIAbilityDataUIPart1(this, ICON_TURN_OFF, ICON_RESEARCH, gameUI, abilityTypeData, ICON_NORMAL)` 并立即 `run()`；同作用域可用 `allObjectData`、`abilityData`、`gameUI`、`alias` 与本类的全部 `private static final` 字段键名常量。
- `AbilityDataUIAbilityDataUIPart1.java` 的构造函数有约 30 处 `this.X = X` 自赋值：右侧 `X` 解析为该类自身的同名字段（初值 null），不是 `AbilityDataUI` 的常量。因此 `ABILITY_HOTKEY_NORMAL` 为 null，`run():104` 调用 `getHotkey(abilityTypeData, null)` → `GameObject.getFieldAsString` → `HashedGameObject.hasField` → `StringKey.hashCode` 抛 NPE。
- `AbilityDataUI` 的字段键名常量是 `private static final`，拆分部分是独立顶层类，无法用 `outer.X` 读取；改动可见性会触碰类 schema（修饰符变更），不符合热更友好约束。
- 双路径日志：2026-12-09 HotSpot `/tmp/apply_hotspot_smoke.log` 与 native `/tmp/apply_native_smoke2.log` 都在 `AbilityDataUIAbilityDataUIPart1.run:104` → `AbilityDataUI.getHotkey:323/327` → `GameObject.getFieldAsString:34` → `WarcraftObject.getField` 崩溃；两路均有 OpenGL 3.3 上下文、`About to run loading file`、`Loaded` 与地形装饰物模型加载。
- `check_java_format._check_text` 预检：`AbilityDataUI.java` 34 条、`AbilityDataUIAbilityDataUIPart1.java` 26 条格式诊断（import 分组与未使用 import、空格缩进、折行、命名等）；`check_java_format.py` 是 `--base origin/main` 增量 ratchet，改动到哪个文件就要收敛哪个文件。
- AOT 冻结清单：`--no-fallback`、`fallback = false`、版本化 `META-INF/native-image/...` 元数据、三平台 CI job、既有 15 项门禁与 CI 检查步骤、16 项检查数与 8 维、`java-hotswap-shape` 主规格与 ADR 0002 修订段。

## Goals / Non-Goals

**Goals:**

- 让拆分部分在 `run()` 前获得非空上下文，解除双路径共有的 NPE，使 `graalvm-native-image` 的冒烟与 PGO 验收不再被该缺陷阻断。
- 修复限于两处 Java 文件与一页中文文档，收敛两文件全量格式诊断，不改签名、字段、类型、依赖与 `run()` 逻辑。

**Non-Goals:**

- 不改 `StringKey.hashCode` 的空值防御、不改 `WarcraftObject` / `HashedGameObject` 的字段查找语义、不改技能数值 / 提示文本 / 图标 / 热键解析结果。
- 不引入新 capability 之外的规格变更、不改 `nativeCompile` 接线与任何元数据 / CI / 门禁配置，不把 native 产物设为默认。
- 不处理 PGO 工具链选择（GraalVM CE 25.6.5.1 不接受 `--pgo-instrument`，属 Oracle GraalVM GFTC 路径与 ADR 0003 许可复核事项）。

## Decisions

**D1 复用 `fix-terrain-part-context` 的「调用点注入」形态。** 在 `AbilityDataUI` 构造函数中先构造拆分部分，再用 public 字段逐项赋值，最后 `run()`；删除拆分部分构造函数中的自赋值。依据：该形态已在同一代码库的 `Terrain` / `TerrainTerrainPart1` 上验证过，`private static final` 常量只能在 `AbilityDataUI` 内部读取，注入是最小且不改 schema 的路径。备选：把常量改为 `public static final`（改修饰符，触碰类 schema，已否决）、在拆分部分重复声明同名常量（重复定义、易漂移，已否决）、把常量打包成上下文类型（新增类型，违反 H1 与最小改动，已否决）。

**D2 注入值只来自调用点当前作用域可用的常量与变量。** `ABILITY_HOTKEY_*`、`ICON_*`、`EFFECT_ART`、`*_ATTACHMENT_POINT` 等来自 `AbilityDataUI` 的 `private static final` 字面量；`allObjectData`、`alias`、`gameUI`、`abilityTypeData`、`ICON_*` 来自构造函数参数与循环变量；不重新计算、不引入默认值、不改大小写。依据：`run()` 依赖这些键名去对象数据表查字段，任何取值变化都会改变 UI 行为。备选：给空字段兜底空串（掩盖缺陷且改变失败语义，已否决）。

**D3 修复与格式收敛在同一原子步。** 两文件共 60 条预检诊断在改动落地时一并收敛为 0，按仓库既有惯例处理 import 分组与未使用 import、TAB 缩进、`} else` 同行、折行与常量命名。依据：`check_java_format.py` 是相对 `origin/main` 的增量 ratchet，改动文件不收敛会直接阻断 `check_all.py`。备选：只改必要行并跳过格式（门禁 FAIL，已否决）、扩白名单（违反冻结约束，已否决）。

**D4 验收沿用双路径冒烟与冻结清单复核。** 用 1.27a 资产 + 正斜杠临时 ini + `-loadfile OrcX02.w3x` 跑 `desktop:runGame`（HotSpot）与经 `D:/soft/green/jdk/native_build.bat` 重建的 helper-free native exe，检查 OpenGL 3.3 / `Loaded` 仍在、null-hotkey 栈与 `Exception in thread` 归零、AOT 元数据异常零新增；再按 CI 顺序跑 16 项门禁、`openspec validate --all --strict --no-interactive` 与 `./gradlew build`。依据：缺陷由双路径冒烟暴露，须用同一套工具链与资产证明解除；native exe 需重建才能包含新字节码。备选：只跑 HotSpot（无法证明 native 解阻，已否决）、只跑静态门禁（无运行时证据，已否决）。

**D5 AOT 冻结清单只复核不改写。** 本变更不新增字段 / 类型，因此无需同步可达性元数据；`check_native_image_config.py` 的 161 项被检项与 29 组自测、`check_all.py` 的 16 项自动发现、`GATE_DIMENSIONS` 8 维、三平台 CI job 与既有 15 项门禁脚本 / CI 检查步骤保持原样；`desktop:runtime`（jlink）仍为默认产物。依据：proposal 与 `graalvm-native-image` 的「源码规范与既有 CI 检查冻结」单一权威。备选：顺手调整元数据（无依据且扩大范围，已否决）。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | `AbilityDataUI` 负责组装上下文，拆分部分只负责用已注入的键名执行 UI 构造 |
| OCP | 否 | 不引入可替换实现或扩展点 |
| LSP | 否 | 不引入类型层次 |
| DIP | 否 | 不引入新抽象，注入的是既有 public 字段值 |
| ISP | 否 | 不新增接口 |
| LoD | 是 | 调用点只与拆分部分的 public 字段交互，不深入其内部解析 |
| CARP | 是 | 复用既有常量与运行期值，不继承、不新增上下文类型 |

以上原则**不放宽、不改写** Java 热更结构门禁（H1 一文件一主体与 H1/H2/H3/H4）、源码规模门禁、Java 格式增量 ratchet、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头；门禁脚本与 CI 检查步骤在本变更中一律冻结。

**确定性 / UI 线程说明**：技能数据 UI 构造在 `LwjglApplication` 渲染线程执行，注入只是把已存在的常量与局部变量写入 public 字段，不引入墙钟时间、随机数、线程调度或状态推进；20 Hz 固定步长与 `simulation.getSeededRandom()` 不变，网络线程仍经 `Gdx.app.postRunnable()` 回交。Java 源码仍限于可热更 Java 25 语法子集，不使用 record / sealed / permits / import module / 紧凑源文件与预览特性，H1/H2/H3/H4 保持硬门禁。

## Risks / Trade-offs

- [注入字段遗漏导致后续 `run()` 读到 null] → 以构造函数自赋值清单逐项对照，双路径冒烟覆盖 `run()` 全程，`Exception in thread` 计数为 0 才算解除
- [格式收敛波及语义] → `check_java_format.py --base origin/main` 0 诊断、`check_java_hotswap_shape.py` / `check_java_size.py` PASS、`./gradlew build` 成功，并逐条核对 `run()` 调用顺序与 `git diff` 无签名 / 常量变更
- [native exe 未包含新字节码导致误判] → 用 `D:/soft/green/jdk/native_build.bat` 重建后冒烟，构建日志与 exe 时间戳可检索
- [修复后暴露下一个双路径共有缺陷] → 按既有惯例如实记为失败分支留痕并另起变更，不虚构通过结论、不扩大本变更范围
- [PGO 仍不可跑] → 明确记录 CE 无 `--pgo-instrument`，数值阈值待人拍板或后续独立变更定义，默认产物不切换

## Migration Plan

无数据、API 或存档格式迁移。上线顺序：只读基线留痕 → 原子步修复与格式收敛 + 文档同步 → 门禁 / 构建 / 冻结清单复核 → 双路径冒烟与场景对照。回滚只需还原两个 Java 文件与一页文档；本变更不执行任何远端同步动作，归档与 delta 同步按项目工作流由人确认后进行。
