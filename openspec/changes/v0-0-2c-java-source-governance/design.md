# Design

## Context

见 `proposal.md` 的 Why。当前状态：`tools/check_all.py` 自动发现 `tools/checks/check_*.py` 并调用 `run(root) -> (errors, notes)`；9 个检查全为只读静态扫描，CI 以 `conventions` / `build` / `verify-windows` 三 job 共用该入口。`CODEBUDDY.md` 已有「仓库校验与工具脚本约定」，`openspec/config.yaml` 已有 context 与 design/tasks rules，`docs/development/` 下三页为中文细则。Java 源码使用 `<module>/src/` 自定义布局与**制表符缩进**，与 `java_last-war` 的 `src/main/java` + 4 空格缩进不同，参考脚本的判据需适配而非直接复制。

只读对照 `java_last-war` 的四层落地：`.codebuddy/rules/JVM热更友好编码规范.md`（H1/H2/H3 日常硬约束 + P1/P5/P6 仅 patch 前审查）、`.codebuddy/rules/Java源文件规模规范.md`（2000/200 有效行）、`openspec/architecture-principles.md`（SOLID 七原则与检查表）、`scripts/ci/check_hotswap_shape.py` / `check_java_size.py`（词法清理 + 真红自测 + 增量/全量模式与 allowlist）。其关键经验是「规范必须有强制执行点」以及「两层口径」，避免把 P1/P5/P6 全套常态化。

**有效行口径核实**（照搬 `java_last-war` 的 `Java源文件规模规范.md` 规则 2/3）：仅剔除注释（`//` 行注释、`/* */` 块注释与 Javadoc）与空行，其余按代码计入；字符串、字符字面量与 Java 文本块内容属于代码，须计入；`import` / `package` 行计入类行数。类行数按整个 `.java` 文件的有效行数统计（H1 一文件一主体，文件即类）；方法行数按方法签名所在行到配对右括号所在行之间的有效行数统计，含签名行与右括号行；方法识别覆盖 public/protected/private、包级私有与构造器，不得把控制语句或字段初始化误判为方法。阈值是严格大于——2000 / 200 有效行合规，2001 / 201 起报违规。

**排除范围核实**：本仓库有 8 个 ANTLR 生成文件位于 `*/build/generated-src/`（未入库、构建产物），另有 2 个入库的第三方生成器源码：`jassparser/src/net/warsmash/parsers/jass/SmashJassParser.java`（GNU Bison 3.7.5 骨架、2126 有效行、在 `check_copyright.py` 基线内）与 `SmashJassLexer.java`（JFlex 1.7.0）。二者贡献 H1b 5 处、H3 5 处共 10 处形态违规和 1 个超规模类，应从两个门禁的扫描范围排除；手写源码里 Eclipse 的 `// TODO Auto-generated catch block` 只是注释，不构成排除依据。protobuf 等尚未引入的生成源码同样按此口径排除。

实测基线（用参考脚本判据扫描 2100 个 Java 文件、排除上述生成源码）：**278 个手写文件含 1878 处形态违规**——H2 1108、H1c 匿名类 377、H1b 嵌套类型 210、H3 switch 183；另有 **5 个超 2000 有效行的类**（`Jass2.java` 10081、`CUnit.java` 4988、`MeleeUI.java` 4945、`War3MapViewer.java` 3071、`MenuUI.java` 2445）与 **25 个超 200 有效行的方法**（17 个文件，最大 `GameUI.inflate` 1076、`MenuUI.main` 777、`MeleeUI.main` 756）。参考脚本的 4 空格 `METHOD_SIG` 在制表符缩进的本仓库一个方法都识别不到，先前"未发现方法违规"是漏报；按规格适配制表符后经独立复核（`BatchGroup.render` 206、`GameUI.inflate` 1076 等）确认为真实违规。形态违规文件 278 个、规模违规文件 18 个，**并集 283 个文件**；其中 97 个在 `simulation/` 包、18 个在 `check_copyright.py` 基线清单、137 个在 `viewer5`、16 个与 jass 相关。

## Goals / Non-Goals

**Goals:**

- 把 H1/H2/H3、2000/200 有效行、SOLID 七原则固化为规范并接入 `check_all.py` 全量硬门禁
- 在本次变更内把 283 个存量违规手写文件整改到零违规，使 `python tools/check_all.py` 与 CI 全绿
- 保持本地与 CI 同源：CI 仍只调 `python tools/check_all.py`，不写独立检查逻辑

**Non-Goals:**

- 不新建 `.codebuddy/rules/` 细则目录（沿用 `CODEBUDDY.md` 单一权威 + `config.yaml` + docs 三层）
- 不引入 P1/P5/P6 的 patch 前结构 diff 审查、Arthas 集成或 Java 依赖/Gradle 变更
- 不改动 20 Hz 锁步、渲染线程状态约定、资产版本支持范围与 ini 路径约定
- 不做 Java 注释语言的全量改造，不把既有 `check_encoding.py` 白名单扩展到全部 Java 源码（误报第三方转写源码）

## Decisions

### 决策 1：规范层级沿用已有三层，新增原则层文档

`CODEBUDDY.md` 增补「Java 源码与架构原则」小节；`openspec/config.yaml` 的 context 补 H1/H2/H3、2000/200、SOLID 与 `docs/development/architecture-principles.md` 指引，`design` / `tasks` rules 要求写架构原则合规声明；新增 `docs/development/architecture-principles.md` 作为原则层（七原则的定义、实践要求、违反信号与评审检查表）；`code-style.md` / `contributing.md` / `writing-docs.md` 同步细则。
备选：照搬 `java_last-war` 的 `.codebuddy/rules/*.md`。
理由：与 v0-0-2b 决策 1 一致，避免两处权威；原则层文档是 SOLID 这类不可机械判定规则的唯一可评审载体。

### 决策 2：门禁复用 `run(root)` 契约，移植词法清理判据

新增 `check_java_hotswap_shape.py` 与 `check_java_size.py`，仍由 `check_all.py` 自动发现、返回 `(errors, notes)`、诊断英文、docstring/注释中文、仅用标准库、`subprocess` 列表形式。判据移植参考项目的 `clean_java`（把注释/字符串/字符字面量替换为等长空格并保留换行）、`brace_depths`、`line_of`：H1 用大括号深度区分顶层与嵌套类型，H2 检测 `->` 与 `::`，H3 检测 `\bswitch\s*\(`，规模用「只抹注释」的另一口径统计有效行。适配点：源码范围改为 `<module>/src/**/*.java` 并排除 `build/generated-src` 等构建产物目录、带生成器头的入库文件（`SmashJassParser.java`、`SmashJassLexer.java`）以及 protobuf 等生成器输出；排除判据用生成器头标识与显式清单，不用「注释里出现 generated 字样」这种宽松匹配，避免手写源码被误排除。`METHOD_SIG` 同时接受制表符与 4 空格缩进，类行数按整个文件计，方法行数按签名行到配对右括号（含首尾）的有效行数计。两脚本各带真红自测（形态真红 + 口径真红），由 `check_all.py` 每次运行前调用。
备选：直接复制 `java_last-war` 脚本并加 `sys.path` 引用外部目录；或用 ANTLR/JavaParser 做完整解析。
理由：外部目录不在本仓库 Git 内，跨仓引用会破坏「随仓库分发」；完整 Java 解析器会引入第三方依赖，与 Non-Goals 冲突；词法清理是参考项目验证过的保守判据。

### 决策 3：全量硬门禁、零 allowlist、立即整改

两个新检查每次都扫描全部**手写** Java 源码（生成源码与构建产出按排除清单跳过），不提供 `--incremental`、不设 `*_allowlist.txt`、不登记 `STALE`。整改按规则分五批推进，每批结束跑 `./gradlew build` 与 `python tools/check_all.py`：

1. H3：183 处 switch（91 文件）→ if-else / 等值比较 / 命名策略类
2. H2：1108 处 lambda 与方法引用（30 文件）→ 显式循环 / 具名顶层类
3. H1c：377 处匿名内部类（116 文件）→ 具名顶层类（各自独立 `.java`）
4. H1b：210 处嵌套类型（118 文件）→ 独立顶层类型文件，必要时用包级可见性与显式构造参数保持原访问语义
5. 规模：5 个超大类按职责拆分为多个顶层类（原类保留对外 API 作 facade 委托），并把 25 个超 200 有效行的方法按分支/阶段拆为具名方法，保持求值顺序不变

备选：增量 ratchet + 存量 allowlist 逐批销项（`java_last-war` 的做法）。
理由：用户明确选择全量硬门禁 + 立即整改；零基线让「新写代码即合规」与「存量已清零」同时成立，也避免 allowlist 成为后门。代价是整改期间 CI 持续阻断，需在 PR 说明并分批本地提交。

### 决策 4：改写必须等价，锁步确定性与线程归属不变

整改只允许结构等价改写，禁止顺手改算法、改调用顺序或抽取会改变求值顺序的辅助逻辑。涉及 `CSimulation`、abilities、pathfinding、JASS 的 97 个 `simulation/` 文件与 16 个 jass 相关文件逐文件核对：保持 20 Hz 固定步长、不引入未播种 RNG / 墙钟时间 / 线程调度，随机数仍用 `simulation.getSeededRandom()`。所有游戏状态仍只在渲染线程访问；UI 相关的 `MenuUI` / `MeleeUI` 拆分不新增线程，界面状态变更仍由渲染线程发起，网络线程仍通过 `Gdx.app.postRunnable()` 回交。18 个版权基线文件保留前 30 行内的原始版权头，`check_copyright.py` 每批必须通过。
备选：拆分时顺带重构为更高内聚的设计。
理由：`config.yaml` context 与 `architecture-principles` spec 明确要求原则不得覆盖硬门禁与确定性约束；等价改写可被 `./gradlew build` 与本仓库现有 `check_protocol.py` / `check_copyright.py` 交叉验证，混合重构会让回归无法定位。

### 决策 5：SOLID 落地为产物注入与评审检查表，不做伪自动化门禁

七原则不可机械判定，因此不写 `check_solid.py`：注入 `config.yaml` 的 context 与 `design` / `tasks` rules（要求 design 写「架构原则合规」逐条声明、tasks 不安排违反原则的拆分），写进 `CODEBUDDY.md` 与新原则层文档的评审检查表，并在 `contributing.md` 的改动流程加入提交前自查项。
备选：写正则式扫描 `Manager` / `instanceof` / 链式 get 等违反信号。
理由：这些信号在本仓库 2100 个转写文件中大量存在，正则门禁会产生海量误报并倒逼无意义改名；参考项目本身也用 agent 评审与产物注入，而非脚本判定 SOLID。

### 决策 6：CI 不改结构

`conventions` job 已是「纯 Python + `python tools/check_all.py` 唯一入口」，新检查由自动发现生效；`verify-windows` 会复验同样的全量扫描。仅在 `contributing.md` 说明新增检查项，不改 `.github/workflows/ci.yml` 的 job 与 `run` 命令。
备选：为 Java 检查新增独立 CI job。
理由：与 v0-0-2b 决策 4 一致，避免把检查清单复制到 YAML 造成不同步。

## 架构原则合规

- SRP：两个新检查各管一类规则（形态 / 规模），不合并成万能脚本；超大类拆分按职责边界进行
- OCP：新检查通过 `check_all.py` 的自动发现接入，不修改入口的分发逻辑
- LSP / DIP / ISP：整改保持原有类型层次与接口契约，新增具名类不改变父类语义、不引入新抽象层、不扩大接口
- LoD / CARP：拆分出的顶层类通过显式参数与委托复用，不新增继承层次，不引入多层链式穿透
- 冲突优先级：正确性 > 可读性 > 抽象；等价改写与锁步确定性优先于原则驱动的重新设计

## Risks / Trade-offs

- [283 文件 / 1878 形态违规 + 30 项规模违规整改引入行为回归] → 五批推进、每批 `./gradlew build` + `check_all.py` + `check_protocol.py` / `check_copyright.py`；语义等价改写，逐文件核对 simulation / JASS 路径
- [377 个匿名类拆成独立文件导致文件数激增、包结构膨胀] → 就近放原包、按 `OuterName` + 用途具名，新文件遵守 UTF-8 无 BOM / LF / 末尾换行 / 无行尾空格（虽不在 `check_encoding.py` 白名单内，仍按基线写）
- [25 个超长方法拆分改变求值顺序] → 只抽取具名方法、不重排分支，改动前后逐文件 diff 复核，`./gradlew build` 与 `check_all.py` 双验证
- [词法清理判据保守，跨行签名、深层嵌套泛型可能漏报] → 真红自测覆盖 H1a/H1b/H1c/H2/H3 与规模口径边界，`./gradlew build` 兜底语法错误，PR 复核补充
- [生成源码排除判据过宽或过窄] → 用生成器头标识 + 显式清单 + 构建产物目录三重判定，真红自测覆盖「生成文件跳过」与「手写文件含 auto-generated 注释仍被检查」两个方向
- [18 个 AGPL 版权基线文件拆分时版权头丢失] → 拆分出的文件头部复制原版权声明，`check_copyright.py` 与 `check_encoding.py` 双重校验
- [整改期间 CI 持续失败] → 用户已选择该口径；分批本地提交，PR 说明预计阻断窗口
- [SOLID 只做注入与检查表，无自动门禁] → 明确 Non-Goals；由 design 合规声明、contributing 自查与 PR 评审承担，不假装可机械判定
