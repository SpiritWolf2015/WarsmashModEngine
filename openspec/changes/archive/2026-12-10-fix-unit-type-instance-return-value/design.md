# Design

## Context

见 proposal.md 的 Why。补充只读核实结论：

- `CUnitData.java:516-726` 的 `getUnitTypeInstance`：`:518` 以非 final 局部 `CUnitType unitTypeInstance = this.unitIdToUnitType.get(typeId);` 取缓存；`:519` 的 `if (unitTypeInstance == null)` 构造分支在 `:692` 构造拆分部分、`:693-722` 注入 71 个键名 / 运行期值、`:723` 调用 `part.run();`，`:725` 返回 `unitTypeInstance`。
- `CUnitDataGetUnitTypeInstancePart1.java:250-251` 的 `run()` 末尾把新构造的 `CUnitType` 写入 `this.outer.unitIdToUnitType` 与 `jassLegacyNameToUnitId`，且该类的 `public CUnitType unitTypeInstance` 字段（`:92`）在 run() 内被赋值。宿主方法的局部变量从未回写，因此返回 null；`:248` 的 `unitTypeInstance.getMaxLife()` 抛出观测到的 NPE。
- 双路径日志：HotSpot `/tmp/fix_unit_hotspot_smoke.log` 精确栈 `Caused by: java.lang.NullPointerException: Cannot invoke "CUnitType.getMaxLife()" because "unitTypeInstance" is null` at `CUnitData.create(CUnitData.java:248)`，同链 `JassNative758_CreateUnitAtLoc.java:278` → `CSimulation.internalCreateUnit:295` → `GlobalScope.runThreads` → `WarsmashGdxMapScreen.render`；native `/tmp/fix_unit_native_smoke.log` 栈不精确但同链且 `StringKey.hashCode` / `CUnitDataGetUnitTypeInstancePart1.run` / AOT 元数据异常计数均为 0。两路均有 OpenGL 3.3、`About to run loading file`、菜单与地图 `Loaded`。
- `check_java_format._check_text` 预检：`CUnitData.java` 当前 0 条格式诊断（上一变更已收敛 86 条）；`check_java_size.analyze`：`CUnitData.java` 类有效行 873，`getUnitTypeInstance` 方法有效行 **199**（红线 200，预算 1 行）。因此新增回写语句宜与 `:723` 的 `part.run();` 同一行（TAB 缩进、≤120 行宽），或紧随其后并接受 200 有效行；「同一行 2 条赋值 / 调用」形态已在上个变更验证不触发任何格式规则。
- 冻结清单：`--no-fallback` / `fallback = false`、版本化 `META-INF/native-image/...` 元数据、三平台 CI job、既有 15 项门禁与 CI 检查步骤、16 项检查数与 8 维、第 16 项门禁 161 项被检项 / 29 组自测、`java-hotswap-shape` 主规格与 ADR 0002 修订段；相对 `origin/main` 的冻结清单 diff 为空。

## Goals / Non-Goals

**Goals:**

- 让首次构造的单位类型实例由 `getUnitTypeInstance` 返回给 `create`，解除双路径共有的 NPE，使 `graalvm-native-image` 的 5.3 实测验收与 2.1 首版 spike 不再被该缺陷阻断。
- 修复限于一处 Java 文件的一行回写与一页中文文档，守住 0 条格式诊断与 200 有效行红线，不改签名、字段、类型、依赖与 `run()` / `create()` 其它逻辑。

**Non-Goals:**

- 不改 `CUnitDataGetUnitTypeInstancePart1` 的 `run()` 与缓存写入、不改 `CUnitData.create` 的字段读取、不改单位类型数值 / 攻击 / 需求 / 分类解析结果。
- 不新增 capability 之外的规格变更、不新增类型或上下文对象、不改 `nativeCompile` 接线与任何元数据 / CI / 门禁配置，不把 native 产物设为默认。
- 不处理 `graalvm-native-image` 的 2.1 / 5.3 复测本身（属该活动 change，本变更只解阻），不评估 PGO / Leyden / Oracle GraalVM。

## Decisions

**D1 从拆分部分的 public 字段回写，而不是二次查缓存或改 return 表达式。** 在 `part.run();` 之后把 `part.unitTypeInstance` 赋给同方法的非 final 局部 `unitTypeInstance`。依据：该值正是 `run()` 构造并写入缓存的实例，回写不引入第二次 map 查询、不改 `return unitTypeInstance;` 语句、不改缓存语义；`part` 的 `unitTypeInstance` 是既有 public 字段，无需改可见性或新增类型。备选：`unitTypeInstance = this.unitIdToUnitType.get(typeId);`（多一次查表且依赖缓存写入顺序，已否决）、把 `return` 改成 `return this.unitIdToUnitType.get(typeId);`（改返回表达式、掩盖局部变量语义，已否决）、改 `run()` 返回 `CUnitType`（改方法签名，已否决）。

**D2 回写与 `part.run();` 同一行以守住 200 有效行红线。** `getUnitTypeInstance` 现为 199 有效行，单独新增一行会到 200（仍合规但无余量）；两者写在同一行（TAB 缩进、≤120 行宽）使有效行保持 199。依据：`check_java_size.py` 是全量方法级红线、`check_java_format.py` 是增量 ratchet；上个变更已用同类紧凑写法验证不触发任何格式规则或方法计数。备选：单独成行接受 200（无余量且后续改动易触线，已否决）、抽新方法承载（改类 schema，已否决）。

**D3 验收沿用双路径冒烟与冻结清单复核。** 用 1.27a 资产 + 正斜杠临时 ini + `-loadfile OrcX02.w3x` 跑 `desktop:runGame`（HotSpot，必要时 `--rerun`）与经 `D:/soft/green/jdk/native_build.bat` 重建的 helper-free native exe，检查 OpenGL 3.3 / `Loaded` 仍在、null 单位类型栈与 `Exception in thread` 归零、AOT 元数据异常零新增；再按 CI 顺序跑 16 项门禁、`openspec validate --all --strict --no-interactive` 与 `./gradlew build`。依据：缺陷由双路径冒烟暴露，须用同一套工具链与资产证明解除；native exe 需重建才包含新字节码。备选：只跑 HotSpot（无法证明 native 解阻，已否决）、只跑静态门禁（无运行时证据，已否决）。

**D4 AOT 冻结清单只复核不改写。** 本变更不新增字段 / 类型，因此无需同步可达性元数据；`check_native_image_config.py` 的 161 项被检项与 29 组自测、`check_all.py` 的 16 项自动发现、`GATE_DIMENSIONS` 8 维、三平台 CI job 与既有 15 项门禁脚本 / CI 检查步骤保持原样；`desktop:runtime`（jlink）仍为默认产物，ADR 0003 仍 `proposed`。依据：`graalvm-native-image` 的「源码规范与既有 CI 检查冻结」单一权威。备选：顺手调整元数据（无依据且扩大范围，已否决）。

**D5 文档同步只补一句。** 在 `docs/explanation/simulation.md` 的单位数据段说明构造结果由调用点经 public 字段回写，保持 front matter 与四向 See also 不变。依据：上个变更已在该页记录上下文注入，回写是同一构造流程的收尾，避免两页口径分叉。备选：新建文档页（超出最小改动，已否决）。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | `CUnitData` 负责组装上下文并取回构造结果，拆分部分只负责构造与缓存写入 |
| OCP | 否 | 不引入可替换实现或扩展点 |
| LSP | 否 | 不引入类型层次 |
| DIP | 否 | 不引入新抽象，回写的是既有 public 字段值 |
| ISP | 否 | 不新增接口 |
| LoD | 是 | 调用点只与拆分部分的 public 字段交互，不深入其内部解析 |
| CARP | 是 | 复用既有字段与缓存写入，不继承、不新增上下文类型 |

以上原则**不放宽、不改写** Java 热更结构门禁（H1 一文件一主体与 H1/H2/H3/H4）、源码规模门禁（2000/200 有效行）、Java 格式增量 ratchet、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头；门禁脚本与 CI 检查步骤在本变更中一律冻结。

**确定性 / 渲染线程说明**：单位类型构造由渲染线程的地图加载路径驱动，回写只是把已构造的实例赋给局部变量，不引入墙钟时间、随机数、线程调度或状态推进；20 Hz 固定步长与 `simulation.getSeededRandom()` 不变，网络线程仍经 `Gdx.app.postRunnable()` 回交。Java 源码仍限于可热更 Java 25 语法子集，不使用 record / sealed / permits / import module / 紧凑源文件与预览特性，H1/H2/H3/H4 保持硬门禁。

## Risks / Trade-offs

- [回写值取错导致返回旧实例或 null] → 以 `part.unitTypeInstance` 与 `run()` 的缓存写入逐项对照，双路径冒烟覆盖首次构造与缓存命中，`Exception in thread` 归零才算解除
- [紧凑同行写法触发格式规则或方法有效行超 200] → 落地前后用 `_check_text` 与 `check_java_size.analyze` 核对 `getUnitTypeInstance`，必要时改为单独成行（≤200）
- [native exe 未包含新字节码导致误判] → 用 `D:/soft/green/jdk/native_build.bat` 重建后冒烟，构建日志与 exe 时间戳可检索
- [修复后暴露下一个双路径共有缺陷] → 按既有惯例如实记为失败分支留痕并另起变更，不虚构通过结论、不扩大本变更范围
- [AOT 冻结清单被误改] → `git diff --name-only` 复核 `desktop/build.gradle`、版本化元数据目录、`.github/workflows/ci.yml` 与 15 项门禁脚本为空

## Migration Plan

无数据、API 或存档格式迁移。上线顺序：只读基线留痕 → 一行原子步修复与文档同步 → 门禁 / 构建 / 冻结清单复核 → 双路径冒烟与场景对照。回滚只需还原一行回写与一页文档；本变更不执行任何远端同步动作，归档与 delta 同步按项目工作流由人确认后进行。
