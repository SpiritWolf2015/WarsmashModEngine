# Design

## Context

见 proposal.md 的 Why。补充现状约束：

- 六个模块的 `sourceCompatibility` / `targetCompatibility` 已是 `JavaVersion.VERSION_25`；`openspec/config.yaml` 的 context 与 `CODEBUDDY.md` 仍写「Java 8 语法」，`build-toolchain` 主规格的「JDK 25 toolchain」要求也含「MUST remain Java 8 syntax compatible」。「Java 8 语法」字样散布在约 17 处：`CODEBUDDY.md:9,16,142`、`openspec/config.yaml:7`、`docs/development/{build-and-test,code-style,contributing,jdk25-migration,README,roadmap}.md`、`docs/explanation/{architecture,decisions/0002,decisions/README}.md`、`docs/getting-started/quickstart.md`、`docs/reference/modules.md`。
- `tools/checks/check_java_hotswap_shape.py` 是全量硬门禁，词法清理后按大括号深度区分顶层/嵌套类型；`TYPE_DECL` 正则已含 `record`，但 `record Point(int x, int y) {}` 作为唯一顶层类型时 `scan()` 返回空——record 合成的字段、构造器、accessor、`equals/hashCode/toString` 不受拦截。现有 `run_self_test()` 有 14 条样本（H1a/H1b/H1c/H2/H3 + 误报排除 + 生成源码排除）。
- `check_java_format.py` 是相对 `origin/main` 的增量 ratchet，只检查变更的手写 Java 文件；`check_java_size.py` 与 `check_java_hotswap_shape.py` 扫描 4100 个手写 Java 文件；`check_all.py` 现有 15 项检查。
- JVM 热更约束（Arthas `retransform` 底层 `Instrumentation#retransformClasses`）：只允许替换已加载类的方法体与部分常量池内容；禁止增删字段/方法、改签名、改父类/接口/修饰符；正在执行的方法帧不立即生效。这与本项目 H1（不生成 `Outer$N` 之类新类型）、H2（不生成 `lambda$xxx$N` 合成方法）、H3（不引入 switch 语法）的动机一致。
- Java 25（2025-09 GA）正式语言特性：JEP 511 模块导入声明、JEP 512 紧凑源文件与实例 main、JEP 513 灵活构造器体为 25 转正；`var`（JEP 286）、文本块（JEP 378）、`instanceof` 模式匹配（JEP 394）、record（JEP 395）、sealed（JEP 409）、switch 表达式（JEP 361）、switch 模式匹配（JEP 441）、record 模式（JEP 440）、未命名变量（JEP 456）为 10–22 已转正的存量特性；JEP 507 原始类型模式在 25 仍是第三次预览。

## Goals / Non-Goals

**Goals:**

- 把单一权威口径从「仅 Java 8 语法」改为「Java 25 语法的可热更子集」，并给出可机械判定的允许/禁止边界。
- 补齐 `check_java_hotswap_shape.py` 对结构生成型新语法（至少 record、sealed、模块导入、紧凑源文件）的真实门禁缺口，H1/H2/H3 与规模红线不放宽。
- 让 `CODEBUDDY.md`、`openspec/config.yaml`、主规格、ADR 与 17 篇中文文档口径一致，不产生规范打架。

**Non-Goals:**

- 不改六个模块的 `sourceCompatibility`、Gradle wrapper、依赖版本与任何 `build.gradle`。
- 不做存量 4100 个手写 Java 文件的语法迁移，也不批量引入 `var` / 文本块等允许语法。
- 不新增检查脚本（检查数仍 15）、不扩 `check_encoding.py` 白名单、不新增 `sourceSets.test`。
- 不引入 Java 25 预览特性；不引入基于 diff 基线的 P1/P5/P6 patch 发布阻断门禁。
- 不改写 ADR 0002 原决策正文；不复制参考项目代码。

## Decisions

**D1 用「是否改变类 schema」作为唯一判据，而不是按版本号枚举语法。** 允许编译期擦除或只影响方法体/常量池的语法；禁止声明新类型、生成合成成员或改变类结构的语法。依据：热更约束来自 JVMTI 层（只能换方法体），与语法属于哪个 Java 版本无关；判据式定义不会随 JDK 升级漂移。备选：白名单枚举所有 JEP（维护成本高、新 JEP 需同步改文档与门禁）、维持 Java 8（用户已否决 Java 8 太老）。

**D2 允许/禁止清单按 D1 落地，并与现有 H1/H2/H3 对齐。**

| 类别 | 语法 | 判据 |
|---|---|---|
| 允许 | `var` 局部变量（JEP 286）、文本块（JEP 378）、`instanceof` 模式匹配（JEP 394）、灵活构造器体（JEP 513） | 编译期擦除或只在方法体内产生常量池/局部变量，不改类 schema |
| 禁止 | record（395）、sealed/`permits`（409）、紧凑源文件与实例 main（512）、模块导入声明（511）、record 模式（440）、未命名变量与模式（456） | 声明新类型或合成字段/方法/构造器，或改变 import 结构、与命名规范冲突 |
| 禁止（已有） | lambda/方法引用（H2）、嵌套/匿名/局部类（H1）、任何 switch 语句/表达式/模式匹配（H3） | 生成合成方法、新类型或改变控制流结构 |
| 禁止（发布级） | 方法/字段增删与签名变更、枚举值增删、`extends`/`implements` 变更 | patch/hotfix 的 retransform 阻断项，日常停服更新不受限 |

依据：H3 已把 switch 表达式与模式匹配 switch 一并禁掉；`import module` 与「禁通配符 import」的 Java 格式门禁冲突；紧凑源文件隐含类，与 H1 一文件一主体冲突。备选：全部放开（违反用户「不能热更的新语法禁止使用」）、只补 record（sealed 与 JEP 512 仍会漏）。

**D3 门禁增强放在现有 `check_java_hotswap_shape.py`，新增 H4 与自测，不新增检查脚本。** H4 用词法清理后的正则判据检测 `record` / `sealed` / `permits` / `import module` / 紧凑源文件实例 main；`run_self_test()` 新增每类的真红样本与允许语法的真绿样本，保留现有 14 条。诊断英文并含 `rel:line H4 ...`。依据：与 H1/H2/H3 同源、共用 `java_source_common.clean_java` 的词法清理，避免重复扫描 4100 个文件；`check_all.py` 自动发现机制与 15 项检查数不变。备选：新增 `check_java25_syntax.py`（检查数变 16、重复全量扫描）、加 Java 契约测试（无 test sourceSet）。

**D4 单一权威 + 文档分层同步，ADR 只追加修订段。** `CODEBUDDY.md` 为单一权威，`openspec/config.yaml` 的 context 与 rules 注入同一约束，`docs/development/contributing.md` 等 17 篇只引用不另立规则；ADR 0002 保留原决策正文（记录 Java 17 时期的判断），在末尾追加「修订」段说明 JDK 25 与语法基线放宽、被否备选与理由。依据：本项目已有「CODEBUDDY.md 单一权威 + docs 引用」口径（Git 边界、Subagent 工作流两次验证）；ADR 记「为什么决定」，改写正文会丢失历史。备选：只改 `config.yaml`（CODEBUDDY.md 与 docs 仍写 Java 8，规范打架）、重写 ADR 0002（历史丢失）。

**D5 本变更不改任何 Java 源文件。** 只调整规范文本、主规格 delta、ADR 修订段与门禁脚本；允许的子集语法由后续各 change 自行决定是否采用。依据：最小改动 + `check_java_format.py` 是增量 ratchet，批量迁移会一次性把 4100 个文件卷入格式门禁；用户只要求「基线可以改成 Java 25」，不要求迁移。备选：顺手把存量 `var` 化（超范围、风险高）。

**D6 预览特性与 patch 发布口径写进文档，但不新增 diff 基线门禁。** 明确 JEP 507 之类预览特性一律禁止；P1/P5/P6 结构变更作为 patch 发布的阻断项在文档中说明，日常停服更新不受限。依据：现有门禁是全量形态扫描，不做相对基线的 diff；新增 diff 门禁需引入 base 解析与 CI 参数，超出本变更。备选：照搬参考项目的 `hotswap-reviewer` P1/P5/P6 维度与基线对比（超范围）。

### Architecture Principles Compliance

| 原则 | 是否触及 | 说明 |
|---|---|---|
| SRP | 是 | 门禁脚本只做形态判定，规范文本只做约定，ADR 只记决策，互不重叠 |
| OCP | 是 | 允许/禁止以判据与数据表登记，门禁新增 H4 规则而不改既有 H1/H2/H3 结构；`check_all.py` 自动发现机制无需修改 |
| LSP | 否 | 不引入类型层次或可替换实现 |
| DIP | 是 | 门禁依赖 `run(root)` 抽象与 `java_source_common.clean_java` 的词法清理结果，不假设具体 JDK 实现 |
| ISP | 是 | 门禁仍只暴露 `run(root)` 与 `scan()`，接口不变 |
| LoD | 是 | 只与仓库内 Java 文本、门禁自测样本与规范文件交互 |
| CARP | 是 | 以组合方式复用既有词法清理、自测框架与文档口径，不继承、不复制参考项目实现 |

以上原则**不放宽** Java 热更结构门禁、源码规模门禁、Java 格式门禁、20 Hz 锁步确定性、渲染线程状态所有权与逐文件版权头。

## Risks / Trade-offs

- [正则判据漏报或误报结构生成型语法] → 复用 `clean_java` 词法清理，H4 与现有 H1/H2/H3 同口径；每类禁项与允许项都进 `run_self_test()` 真红/真绿样本；对字符串/注释中的关键字靠词法清理排除
- [`record` 检测与 H1a/H1b 判定互相干扰] → H4 独立规则输出，不改动 H1 的大括号深度逻辑；自测覆盖「record 作为唯一顶层类型」这一当前缺口
- [约 17 处文档口径漏改或改出死链] → 用 `grep` 建立改动清单，`check_doc_links.py` 校验相对链接，`check_encoding.py` 校验编码基线；ADR 修订段不改动被引用标题
- [预览特性被误当作正式特性引入] → 文档明确「预览特性一律禁止」并列出 JEP 507 示例；门禁不区分预览，靠规范与 review
- [「可热更子集」被理解为放宽 H1/H2/H3] → `CODEBUDDY.md`、`config.yaml` 与两份 delta spec 均显式声明 H1/H2/H3 与 2000/200 有效行红线继续严格遵守
- [批量改文档触发 `check_java_format.py` 或格式门禁] → 本变更不改 Java 源文件；`check_encoding.py` 只覆盖白名单内的文本文件，`CODEBUDDY.md` 在其列
- [ADR 0002 标题仍含「Java 8 语法」造成口径歧义] → 标题保留历史命名，末尾修订段显式声明新口径并指向 `CODEBUDDY.md`；`docs/explanation/decisions/README.md` 的条目同步注明「已修订」

## Migration Plan

无数据或 API 迁移，构建版本与依赖不变。上线顺序：规范文本与 `openspec/config.yaml` → 门禁 H4 与自测 → 主规格 delta 同步 → 17 篇文档与 ADR 修订段 → 本地与 CI 顺序复现全绿。回滚只需回退规范文本、门禁增强与文档改动，15 项检查数与其它门禁不受影响；本变更不做存量语法迁移，也不执行任何远端同步动作。
