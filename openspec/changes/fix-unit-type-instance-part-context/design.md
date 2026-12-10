# Design

## Context

见 proposal.md 的 Why。补充只读核实结论：

- `CUnitData.java:538` 的 `getUnitTypeInstance(final War3ID typeId, final BufferedImage buildingPathingPixelMap, final GameObject unitType)` 在 `:720` 以 `new CUnitDataGetUnitTypeInstancePart1(this, GOLD_REPAIR_COST, DEFENSE_TYPE, unitType, GOLD_COST, ARMOR_TYPE, REPAIR_TIME, BUILD_TIME, DEATH_TIME, FOOD_USED, LUMBER_REPAIR_COST, LUMBER_COST, DEATH_TYPE, PROJECTILE_IMPACT_Z).run()` 构造并立即执行拆分部分；该行 316 字符，是 `FMT_LINE_LENGTH` 诊断项。
- `CUnitDataGetUnitTypeInstancePart1.java` 的构造函数接收 14 个参数（`outer` + 13 个常量 / 运行期值），但有 **72 处** `this.X = X` 自赋值（右侧解析为同类自身同名、初值 null 的字段），例如 `FOOD_MADE`、`POINT_VALUE`、`typeId`、`attacks`、`life`；`run():262` 的 `unitType.getFieldAsInteger(FOOD_MADE, 0)` 因此把 null 键传入 `HashedGameObject.hasField` → `StringKey.hashCode`，抛出观测到的 NPE。`unitTypeInstance` 虽也在 72 项内，但由 `run():344` 的 `new CUnitType(...)` 自行赋值，不需要注入。
- 调用点作用域可用值已逐项核对：`CUnitData` 有 137 个 `private static final String` 字段键名常量、`REQUIRES_TIER_X` 为 `private static final String[]`（`:184`），`getUnitTypeInstance` 有约 75 个局部变量与 `typeId` / `buildingPathingPixelMap` 两个方法参数；72 个自赋值字段全部能在调用点找到对应常量或值，且与 `run()` 中 72 处引用一一对应，无需要凭空造值或改可见性的项。
- 与已归档的 `fix-terrain-part-context`、`fix-ability-data-ui-hotkey-context` 是同一形态：`private static final` 常量只能在宿主类内部读取，改可见性或改构造函数签名都会触碰类 schema，故只能在调用点注入 public 字段。
- `check_java_format._check_text` 预检：`CUnitDataGetUnitTypeInstancePart1.java` 46 条（40 未使用 import、4 分组、1 行宽、1 大括号）、`CUnitData.java` 40 条（25 `} else` / K&R、7 未使用 import、5 空格缩进、2 分组、1 行宽），共 86 条；`check_java_format.py` 是相对 `origin/main` 的增量 ratchet，改动到哪个文件就收敛哪个文件。
- `check_java_size.analyze` 预检：`CUnitData.java` 类有效行 881、`getUnitTypeInstance` 方法有效行 **174**（红线 200，预算 26）；`CUnitDataGetUnitTypeInstancePart1.java` 类有效行 335、`run()` 96。格式收敛中 `} else` 合并会略减行数、`:720` 折行会略增行数，净变化约 +1；71 条注入语句若逐行书写必然超 200 有效行红线。已用最小样本验证「同一行 2–3 条 `part.X = X;` 赋值（TAB 缩进、≤120 行宽）」不触发任何 `check_java_format` 规则与 `check_java_size` 方法计数。
- 双路径日志：2026-12-10 HotSpot `/tmp/gvm_hotspot_map2.log` 与 native `/tmp/gvm_native_map.log` 都在 `JassNative758_CreateUnitAtLoc.java:278` → `CSimulation.internalCreateUnit:295` → `CUnitData.create:256` → `CUnitDataGetUnitTypeInstancePart1.run:262` → `StringKey.hashCode` 崩溃；两路均有 OpenGL 3.3、`About to run loading file`、`WarsmashGdxMenuScreen - Loaded`、`WarsmashGdxMapScreen - Loaded` 与模型 / TOC 加载正向行，均无音频正向行、无帧时间与 20 Hz 步进稳定性曲线。
- AOT 冻结清单：`--no-fallback` / `fallback = false`、版本化 `META-INF/native-image/...` 元数据、三平台 CI job、既有 15 项门禁与 CI 检查步骤、16 项检查数与 8 维、第 16 项门禁 161 项被检项 / 29 组自测、`java-hotswap-shape` 主规格与 ADR 0002 修订段。

## Goals / Non-Goals

**Goals:**

- 让拆分部分在 `run()` 前获得非空字段键名与运行期上下文，解除双路径共有的 NPE，使 `graalvm-native-image` 的 5.3 实测验收与 2.1 首版 spike 不再被该缺陷阻断。
- 修复限于两处 Java 文件与一页中文文档，收敛两文件全量格式诊断并守住 200 有效行红线，不改签名、字段、类型、依赖与 `run()` 逻辑。

**Non-Goals:**

- 不改 `StringKey.hashCode` 的空值防御、不改 `WarcraftObject` / `HashedGameObject` 的字段查找语义、不改单位类型数值 / 攻击 / 需求 / 分类解析结果。
- 不新增 capability 之外的规格变更、不新增类型或上下文对象、不改 `nativeCompile` 接线与任何元数据 / CI / 门禁配置，不把 native 产物设为默认。
- 不处理 `graalvm-native-image` 的 2.1 / 5.3 复测本身（属该活动 change，本变更只解阻），不评估 PGO / Leyden / Oracle GraalVM。

## Decisions

**D1 复用 `fix-terrain-part-context` / `fix-ability-data-ui-hotkey-context` 的「调用点注入」形态。** 删除拆分部分构造函数中的 72 处自赋值（保留 `this.outer = outer` 与 13 个真实参数赋值），在 `CUnitData.getUnitTypeInstance` 构造后、`run()` 前用 public 字段逐项赋值。依据：该形态已在同一代码库的两个同类拆分缺陷上验证过；`private static final` 常量只能在 `CUnitData` 内部读取。备选：把常量改为包私有（改修饰符、触碰类 schema，已否决）、扩构造函数参数列表（改签名，已否决）、新增上下文类型（扩大改动面，已否决）。

**D2 注入值只来自调用点当前作用域，且 `unitTypeInstance` 例外。** 字段键名来自 137 个 `private static final String` 常量与 `REQUIRES_TIER_X` 数组常量，运行期值来自 `getUnitTypeInstance` 的局部变量与 `typeId` / `buildingPathingPixelMap` 两个方法参数；不重新计算、不引入默认值、不改大小写。`unitTypeInstance` 由 `run()` 自身构建，删除其自赋值即可，不注入。依据：`run()` 依赖这些键名去对象数据表查字段，任何取值变化都会改变单位类型行为；注入清单与 72 处自赋值、`run()` 的 72 处引用一一对应。备选：给空字段兜底空串（掩盖缺陷且改变失败语义，已否决）。

**D3 修复、格式收敛与 200 有效行预算在同一原子步。** 两文件共 86 条预检诊断在改动落地时一并收敛为 0；71 条注入语句按「同一行 2–3 条赋值、TAB 缩进、≤120 行宽」分组，并把 `getUnitTypeInstance` 内可合并的历史折行表达式一并收敛，使该方法有效行不超过 200。依据：`check_java_format.py` 是增量 ratchet，`check_java_size.py` 是全量方法级红线，两者都必须在同一次落地内满足；最小样本已验证紧凑分组不触发任何格式规则。备选：逐行写 71 条赋值（方法有效行约 245，红线 FAIL，已否决）、扩白名单或改红线（违反冻结约束，已否决）。

**D4 验收沿用双路径冒烟与冻结清单复核。** 用 1.27a 资产 + 正斜杠临时 ini + `-loadfile OrcX02.w3x` 跑 `desktop:runGame`（HotSpot，必要时 `--rerun`）与经 `D:/soft/green/jdk/native_build.bat` 重建的 helper-free native exe，检查 OpenGL 3.3 / `Loaded` 仍在、null 字段键栈与 `Exception in thread` 归零、AOT 元数据异常零新增；再按 CI 顺序跑 16 项门禁、`openspec validate --all --strict --no-interactive` 与 `./gradlew build`。依据：缺陷由双路径冒烟暴露，须用同一套工具链与资产证明解除；native exe 需重建才包含新字节码。备选：只跑 HotSpot（无法证明 native 解阻，已否决）、只跑静态门禁（无运行时证据，已否决）。

**D5 AOT 冻结清单只复核不改写。** 本变更不新增字段 / 类型，因此无需同步可达性元数据；`check_native_image_config.py` 的 161 项被检项与 29 组自测、`check_all.py` 的 16 项自动发现、`GATE_DIMENSIONS` 8 维、三平台 CI job 与既有 15 项门禁脚本 / CI 检查步骤保持原样；`desktop:runtime`（jlink）仍为默认产物，ADR 0003 仍 `proposed`。依据：`graalvm-native-image` 的「源码规范与既有 CI 检查冻结」单一权威。备选：顺手调整元数据（无依据且扩大范围，已否决）。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | `CUnitData` 负责组装上下文，拆分部分只负责用已注入的键名执行单位类型构造 |
| OCP | 否 | 不引入可替换实现或扩展点 |
| LSP | 否 | 不引入类型层次 |
| DIP | 否 | 不引入新抽象，注入的是既有 public 字段值 |
| ISP | 否 | 不新增接口 |
| LoD | 是 | 调用点只与拆分部分的 public 字段交互，不深入其内部解析 |
| CARP | 是 | 复用既有常量与运行期值，不继承、不新增上下文类型 |

以上原则**不放宽、不改写** Java 热更结构门禁（H1 一文件一主体与 H1/H2/H3/H4）、源码规模门禁（2000/200 有效行）、Java 格式增量 ratchet、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头；门禁脚本与 CI 检查步骤在本变更中一律冻结。

**确定性 / 渲染线程说明**：单位类型构造由渲染线程的地图加载路径驱动，注入只是把已存在的常量与局部变量写入 public 字段，不引入墙钟时间、随机数、线程调度或状态推进；20 Hz 固定步长与 `simulation.getSeededRandom()` 不变，网络线程仍经 `Gdx.app.postRunnable()` 回交。Java 源码仍限于可热更 Java 25 语法子集，不使用 record / sealed / permits / import module / 紧凑源文件与预览特性，H1/H2/H3/H4 保持硬门禁。

## Risks / Trade-offs

- [注入字段遗漏导致后续 `run()` 读到 null] → 以 72 处自赋值清单与 `run()` 引用逐项对照，双路径冒烟覆盖 `run()` 全程，null 字段键栈归零才算解除
- [紧凑分组导致方法有效行超 200 或行宽超 120] → 落地前后用 `check_java_size.analyze` 与 `_check_text` 核对 `getUnitTypeInstance`，必要时合并历史折行表达式，不改语义
- [格式收敛波及语义] → `check_java_format.py --base origin/main` 0 诊断、`check_java_hotswap_shape.py` / `check_java_size.py` PASS、`./gradlew build` 成功，并逐条核对 `run()` 调用顺序与 `git diff` 无签名 / 常量变更
- [native exe 未包含新字节码导致误判] → 用 `D:/soft/green/jdk/native_build.bat` 重建后冒烟，构建日志与 exe 时间戳可检索
- [修复后暴露下一个双路径共有缺陷] → 按既有惯例如实记为失败分支留痕并另起变更，不虚构通过结论、不扩大本变更范围
- [AOT 冻结清单被误改] → `git diff --name-only` 复核 `desktop/build.gradle`、版本化元数据目录、`.github/workflows/ci.yml` 与 15 项门禁脚本为空

## Migration Plan

无数据、API 或存档格式迁移。上线顺序：只读基线留痕 → 原子步修复与格式收敛 + 文档同步 → 门禁 / 构建 / 冻结清单复核 → 双路径冒烟与场景对照。回滚只需还原两个 Java 文件与一页文档；本变更不执行任何远端同步动作，归档与 delta 同步按项目工作流由人确认后进行。
