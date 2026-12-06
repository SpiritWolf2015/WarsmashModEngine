# Proposal

## Why

用户拍板把源码语法基线从「仅 Java 8 语法」放宽到 Java 25 语法，但明确要求「符合 JVM 热更规范等规则仍要严格遵守，不能热更的新语法禁止使用」。JDK 25 已于 2025-09 GA，正式语言特性包含 `var`、文本块、`instanceof` 模式匹配、record、sealed、switch 表达式/模式匹配、未命名变量、模块导入声明（JEP 511）、紧凑源文件与实例 main（JEP 512）、灵活构造器体（JEP 513）；而 Arthas `retransform` 底层 `Instrumentation#retransformClasses` 只允许替换已加载类的**方法体**，禁止增删字段/方法、改签名、改父类/接口与修饰符。现状有三处问题：① `openspec/config.yaml` 与 `CODEBUDDY.md`、17 篇 docs、ADR 0002 仍写「Java 8 语法」，与用户拍板冲突；② `check_java_hotswap_shape.py` 的 H1/H2/H3 恰好是「不能热更语法」的防线但**存在真实缺口**——`record Point(int x, int y) {}` 作为唯一顶层类型当前 `scan()` 返回空，而 record 会合成字段、构造器、accessor 与 `equals/hashCode/toString`；③ 没有一份权威文档定义「Java 25 语法里哪些能用、哪些禁用」。本变更把口径收敛为**可热更子集**，并补上机械门禁。

## What Changes

- 将单一权威口径改为：JDK 25 编译运行；源码可使用 Java 25 语法，但**仅限不新增类型、合成方法、字段，不改变类结构（父类/接口/修饰符/签名）的可热更子集**；H1/H2/H3 与 2000/200 有效行红线**继续严格遵守**
- 明确**允许**（编译期擦除或只影响方法体/常量池）：`var` 局部变量类型推断（JEP 286）、文本块（JEP 378）、`instanceof` 模式匹配（JEP 394）、灵活构造器体（JEP 513）、数字字面量下划线等；允许项仍须通过 `check_java_format.py` 增量格式门禁与中文注释/英文运行输出规则
- 明确**禁止**（生成新类型、合成成员或改变类 schema）：record（JEP 395）、sealed 类/接口（JEP 409）、任何 `switch` 语句/表达式与模式匹配 switch（H3 已有）、lambda 与方法引用（H2 已有）、嵌套/匿名/局部类（H1 已有）、紧凑源文件与实例 main（JEP 512，隐含类）、模块导入声明（JEP 511，改变 import 结构且与「禁通配符 import」冲突）、record 模式（JEP 440）、未命名变量与模式（JEP 456，与项目命名规范冲突）、枚举值增删与 `extends`/`implements` 变更、方法/字段增删与签名变更（patch 发布阻断项）；预览特性一律禁止
- 增强 `tools/checks/check_java_hotswap_shape.py`：新增 H4「禁止结构生成型新语法」判据（至少覆盖 `record` / `sealed` / `permits` / `import module` / 紧凑源文件实例 main），补真红/真绿自测样本并保留现有 14 条自测；不新增检查脚本，检查数仍为 15
- 同步 `openspec/config.yaml` 的 context 与 `rules`、`CODEBUDDY.md` 的「项目概述 / 开发工作流 / 注意事项 / Java 源码与架构原则」、`docs/development/` 6 篇、`docs/explanation/` 含 ADR 0002 追加修订记录、`docs/getting-started/`、`docs/reference/`、`docs/development/README.md` 与 `roadmap.md`，共约 17 处；`docs/explanation/decisions/0002-why-java17.md` 保留原决策正文、只追加「修订」段说明语法基线放宽及理由
- **BREAKING（规范层面）**：`build-toolchain` 的「JDK 25 toolchain」要求不再要求 Java 8 语法兼容；源码可用语法扩大，但任何不能热更的新语法仍是硬阻断；不做存量 4100 个手写 Java 文件的语法迁移

## Capabilities

### New Capabilities

无。可热更语法子集属于既有 `java-hotswap-shape` capability 的职责延伸。

### Modified Capabilities

- `java-hotswap-shape`: 新增「可热更语法子集」与「结构生成型语法门禁」两条 ADDED requirement，保留现有 4 条 requirement 与全部场景。
- `build-toolchain`: MODIFIED「JDK 25 toolchain」要求，把「MUST remain Java 8 syntax compatible」改为受热更子集约束，并更新其「Java 8 syntax preserved」场景。

## Impact

- 门禁：`check_java_hotswap_shape.py` 增强为 H1/H2/H3/H4 与自测；`check_all.py` 仍 15 项，不改自动发现机制、不扩 `check_encoding.py` 白名单
- 规范：`CODEBUDDY.md`、`openspec/config.yaml`、约 17 篇 `docs/` 中文文档与 ADR 0002 修订段；两份 delta spec
- 构建：`sourceCompatibility = JavaVersion.VERSION_25` 已就位，**不改任何 `build.gradle` / `settings.gradle` / Gradle wrapper / 依赖版本**
- 源码：**本变更不改任何 Java 源文件**；只调整规范口径与门禁，后续是否采用允许的子集语法由各 change 自行决定
- **模拟逻辑与锁步确定性**：不触及 `CSimulation`、技能、寻路、JASS 的语义、数值与控制流，不改 20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与 `postRunnable` 分布
- **War3 资产版本**：不影响，仍为 1.22–1.32.10（不支持 1.33+ 模型、不支持 Lua）
- **依赖与版权**：不引入任何第三方框架、Gradle 插件或 Python 包；只借鉴 JVMTI/Arthas retransform 的公开约束，不复制参考项目代码，不改任何转写文件版权头
