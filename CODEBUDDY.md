# CODEBUDDY.md

This file provides guidance to CodeBuddy Code when working with code in this repository.

## 项目概述

Warsmash Mod Engine 是用 Java + LibGDX 实现的《魔兽争霸 III》模拟器。仓库**不包含游戏资源**，运行必须自行准备正版 War3 资产，并通过 `core/assets/warsmash.ini` 的 `[DataSources]` 与 `[Emulator]` 配置指向这些资产。项目采用 AGPL 许可；大量代码转写自 mdx-m3-viewer、HiveWE 等开源项目，改动时留意各文件自身的版权声明。

技术栈：JDK 25 编译运行（源码限于**可热更 Java 25 语法子集**，见「Java 源码与架构原则」）、Gradle 9.3.0（wrapper）、LibGDX 1.12.1、ANTLR 4.7、LWJGL/OpenAL。

## 开发工作流：OpenSpec

本项目采用 **OpenSpec 2.x**（spec-driven development）作为开发工作流：写代码前先就"要建什么"达成一致，规格与变更计划存放在仓库的 `openspec/` 目录（`specs/` 是事实来源，`changes/` 是进行中的变更）。

- 项目已用 `openspec init --scope project --tools codebuddy` 初始化；6 个 workflow skills 安装在 `.agents/skills/` 与 `.codebuddy/skills/`，随仓库提交。
- 项目专属约束写在 `openspec/config.yaml`（可热更 Java 25 语法子集、锁步确定性、渲染线程状态、AGPL 版权头、中文 docs 等）。
- 常用流程（通过 skill 调用）：
  - `/openspec-explore` — 先想清楚方案（无风险思考）
  - `/openspec-propose <想法>` — 生成 proposal/specs/design/tasks（**只规划，不改代码**）
  - `/openspec-apply-change` — 按 tasks.md 实现
  - `/openspec-sync-specs` / `/openspec-archive-change` — 同步规格并归档完成的变更
- 更多工作流（new / continue / ff / verify / bulk-archive / onboard）可用 `openspec config profile` 开启后 `openspec update` 安装。
- 升级 CLI 后需在仓库执行 `openspec update` 刷新 skills（skills 不会自动更新）。
- 若通过 slash command 调用 skill 无反应，重启 IDE/CLI 以加载新 skills。

## 常用命令

所有命令在项目根目录执行。Windows 下使用 `gradlew.bat`，Linux/macOS 使用 `./gradlew`。

```bash
# 运行游戏（默认全屏，工作目录为 core/assets，读取 warsmash.ini）
./gradlew desktop:runGame

# 运行游戏并传参：窗口模式、自动加载指定地图、指定 ini
./gradlew desktop:runGame -Pargs="-loadfile WorldEditTestMap.w3x -window -ini my.ini"

# 运行 MDX 模型查看器 / 编辑器
./gradlew desktop:runViewer

# 带调试器启动游戏
./gradlew desktop:debug

# 构建完整可发布镜像（输出在 desktop/build/image，需自行放入资产与 ini）
./gradlew desktop:runtime

# 打包为单个可执行 jar（桌面版）
./gradlew desktop:dist

# 运行联网服务器（WarsmashServer，来自 shared 模块）
./gradlew server:run

# 全项目编译
./gradlew build
```

Windows 根目录的 `welaunch.bat` 等价于 `gradlew.bat desktop:runGame -Pargs="%*"`，便于直接双击带参数启动。

`DesktopLauncher` 支持的命令行参数：`-window`（窗口模式）、`-nolog`（不把 stdout/stderr 重定向到 `Logs/`）、`-loadfile <路径>`（`.w3x` 地图或 `.toc` FDF 测试文件）、`-ini <路径>`。

测试：`core/test/com/etheller/warsmash/util/QuadtreeTest.java` 是唯一的 JUnit 5 测试。当前全项目既没有 `testImplementation` 依赖，也没有配置 `sourceSets.test`；而该测试位于 `core/test/`，不是 Gradle 默认的 `src/test/java`，所以仅添加依赖仍不会编译和运行它。要运行它，先在 `core/build.gradle` 末尾加入：

```gradle
sourceSets.test.java.srcDirs = ["test/"]
dependencies {
    testImplementation "org.junit.jupiter:junit-jupiter:5.10.2"
}
test { useJUnitPlatform() }
```

再执行 `./gradlew core:test --tests com.etheller.warsmash.util.QuadtreeTest`（运行单个测试）。

## 模块结构（settings.gradle）

- `desktop` — 平台入口与桌面工具。`DesktopLauncher.java` 是游戏主入口；`com.etheller.warsmash.desktop.editor` 下是 MDX 模型编辑器和 W3M 地图编辑器；`io/nayuki/flac` 是第三方 FLAC→WAV 解码器。
- `core` — 游戏本体与绝大部分逻辑：屏幕/UI、数据源、解析器、viewer5 渲染引擎、JASS 运行时、单位数据。运行时依赖 `jars/*.jar`（BLP 图像插件、Gson）。
- `shared` — 与平台无关的底层网络栈（UDP/TCP 通道、`net.warsmash.uberserver` 大厅协议）以及 `WarsmashServer`（旧式局域网服务器主类）。
- `server` — uberserver 大厅/账号服务器实现（`GamingNetworkServerMain`、会话管理、用户管理），依赖 `shared`。
- `fdfparser` — ANTLR 语法 `antlr-src/FDF.g4`，生成 FDF  UI 定义解析器，数据模型在 `com.etheller.warsmash.parsers.fdf.datamodel`。
- `jassparser` — ANTLR 语法 `antlr-src/Jass.g4`，生成 JASS 解析器；`com.etheller.interpreter.ast` 下是 JASS 解释器 AST（作用域、函数、触发器、执行指令等）。

两个 parser 模块的生成源码位于各自的 `build/generated-src`，Gradle 配置了 `-visitor -no-listener`。Eclipse 中 ANTLR 插件的设置不会持久保存，需按 README 手动切换为 visitor 模式；IntelliJ/Gradle 构建则自动处理。

## 核心架构

**启动与屏幕切换**：`DesktopLauncher` 加载 `warsmash.ini` → `WarsmashConstants` → 构造 `WarsmashGdxMultiScreenGame`（LibGDX `Game`）→ 切换到 `WarsmashGdxMenuScreen` → 加载地图后进入 `WarsmashGdxMapScreen`。`.toc` 文件则进入 `WarsmashGdxFDFTestRenderScreen`。`WarsmashGdxMapScreen` 负责把 `War3MapViewer`、FDF 的 `GameUI`、`Jass2` 运行时和 LibGDX 的渲染循环粘合起来。

**虚拟文件系统**：`core/src/com/etheller/warsmash/datasources` 中的 `DataSource` / `DataSourceDescriptor` 及其实现（`MpqDataSource`、`CascDataSource`、`FolderDataSource`、`SubdirDataSource`、`CompoundDataSource`）构成按优先级叠加的虚拟文件系统，由 ini 的 `[DataSources]` 段装配。游戏资产路径、CASC 前缀（`w3mod`）都在这里解析。

**渲染引擎**：`core/src/com/etheller/warsmash/viewer5` 是 mdx-m3-viewer 的 Java 转写，包含 `ModelViewer`/`Model`/`Scene`/`RenderBatch` 等。地形、MDX 模型、BLP/TGA/DDS 纹理的处理器在 `viewer5/handlers` 下；`viewer5/handlers/w3x/War3MapViewer.java` 是地图场景的总装配点（地形、光照、阴影、单位、特效、寻路网格）。

**游戏逻辑**：`viewer5/handlers/w3x/simulation` 是游戏状态层（`CSimulation`、`CUnit`、`CWidget` 等），`rendersim` 是对应的可视对象层（`RenderUnit`、`RenderWidget` 等）。技能与行为按类别拆分在 `simulation/abilities` 与 `simulation/behaviors` 下；战斗、投射物、寻路、配置数据各有子包。JASS 触发器通过 `core/.../parsers/jass/Jass2.java` 与 `jassparser` 的解释器接入 `CSimulation`。

**数据加载**：`core/.../units` 下的 `DataTable`/`Element` 是通用的表数据结构；`StandardObjectData` 和 `ObjectData` 负责 SLK/INI 单位数据与地图 Object Editor 变更集；`units/custom` 处理 changeset、WTS 字符串表，`units/manager/MutableObjectData` 提供可变单位数据与变更通知。

**UI**：FDF 文件经 `fdfparser` 解析为 `FrameDefinition`，由 `core/.../parsers/fdf/GameUI.java` 构建并渲染帧层次；`core/assets/UI` 与根目录 `resources/UI`、`resources/Scripts` 存放界面定义与脚本资源。

**网络**：`shared` 提供底层 UDP/TCP/NIO 通道与大厅消息类型；`server` 实现大厅服务器逻辑；`core/.../networking/uberserver` 是客户端侧网络代码。多人游戏同步走 `WarsmashServer` 的回合/心跳机制。

## 资产与版本约束

以下约束来自 README，直接决定能否加载资产/地图；排查"资源缺失"类问题前先核对：

- 每个 `[DataSources]` 配置都必须包含仓库根目录的 `resources` 文件夹——它提供补丁无关的必需自定义资产。
- `[Emulator] MaxPlayers`：1.22–1.28 填 `16`，1.29 及以后填 `28`。
- 支持 TFT 1.22–1.32.10；CASC 数据源仅在 1.32.10+ 可用（1.30/1.31 需手动解包为文件夹）；1.33+ 的模型格式不受支持，无法解析。
- 1.32+ 纹理为 DDS（不再是 BLP），音频为 FLAC（运行时转 WAV，有损、声音可能发闷）；1.32+ 的音效数据表未完整支持，单位语音可能不加载。

## 参考项目与只读参考知识库

本小节是仓库内参考项目体系的**单一权威**说明，与 `docs/references/UPSTREAM.md`、
`docs/porting/00-索引.md`、`docs/development/writing-docs.md` 和
`openspec/changes/2026-12-27-ability-completion-milestone/` 同口径。

- **参考项目列表**：`ConcordRTS`（GPLv3）、`vera20k`（GPLv3 + Section 7）、
  `openwar3`（MIT）三个本地只读参考项目，固定定位、提交、许可证与「按任务类型的强制参考矩阵」
  以 `docs/references/UPSTREAM.md` 为唯一权威。前两者是帧同步 / 确定性内核的参考，
  `openwar3` 是**游戏业务逻辑功能实现**的主参考：当前用于完整技能功能实现，
  后续还要用于局域网对战、电脑 AI 等业务逻辑功能。
- **只读边界**：参考项目不是子模块，代码不进入本仓库；只借鉴行为描述、字段命名与数据纪律，
  不复制其源码、不引入依赖、不改子模块配置。其 README / docs 的实测与自述结论一律
  `[待核]`，不作本项目已验证事实，不得据其改写 20 Hz 锁步、可热更 Java 25 语法子集、
  渲染线程状态所有权、AGPL 版权头与既有门禁。
- **知识库组织**：`docs/porting/` 是推导层知识库，按上游 token 分目录
  （`openwar3/` / `vera20k/` / `concordrts/`）、`00-索引.md` 为唯一入口、
  `details/NN-主题.md` 承载单篇、`comparison/` 承载横向对照；写作约定（front matter、
  九段结构、状态标记、`token/相对路径:行号` 锚、编号只增不重排）见 `docs/porting/00-索引.md`。
- **工作流**：涉及矩阵 T1–T4 的 change，`design.md` MUST 有「参考项目对照」小节，
  逐条带可核验锚；新增任务类型或参考项目 MUST 同步 `UPSTREAM.md` 矩阵、
  本小节与 `docs/porting/00-索引.md` 的 token 映射，不允许只在会话里口头引用。
- **本机路径**：只出现在 `UPSTREAM.md` 的本机记录中，不作为仓库内固定值写进代码、
  构建脚本或门禁；资产仍由玩家自备正版客户端通过 ini 指向。

## Git 操作边界

本小节是仓库内 Git 权限边界的**单一权威**说明，与 `docs/development/contributing.md`、`openspec/config.yaml`、`.codebuddy/settings.json`、`tools/guard_git_remote.py` 和 `tools/checks/check_git_boundary.py` 同口径。

- **AI 可执行的本地操作**：不改变远端状态的本地只读与本地写入 Git 操作，包括 `git status`、`git log`、`git diff`、`git show`、`git blame`、`git branch`、`git add`、`git commit`、`git tag`、`git stash`、`git worktree` 等。完成本地提交后，报告本地提交 hash 并明确说明**未推送**，由程序员自行决定是否以及何时同步，不要反复询问。
- **仅程序员手动执行的远端同步命令**：`git push`（含 `--force`、`--tags`、`--all`、`--mirror`）、`git fetch`、`git pull`、`git clone`、`git submodule update`、`git remote add` / `set-url` / `remove` / `rename` / `prune`、`gh pr` / `repo` / `release` / `issue`、`glab` 等一切与远端交换状态的命令。AI 会话一律不得执行，**例外无**；任务看似需要远端协作（创建远端分支、开 PR、发布）时，说明需求并等待程序员手动操作，不存在自动豁免。
- **禁止间接形式**：不得借助脚本、CI 配置与 `run` 步骤、Git alias、IDE 或 MCP 的「同步/发布」入口等任何间接途径完成远端同步；CI 的 `run` 步骤不得出现远端同步命令。
- **三层强制**：文档约定（本小节 + `docs/development/contributing.md` + `openspec/config.yaml` 的 context）→ 工具层（`.codebuddy/settings.json` 的 `permissions.deny` 与 `hooks.PreToolUse` 挂载的 `tools/guard_git_remote.py`，`deny` 优先级最高且配置本身禁止 AI 编辑）→ 机械门禁（`tools/checks/check_git_boundary.py` 由 `python tools/check_all.py` 自动发现，CI 的 `conventions` job 显式执行、`verify-windows` job 自动覆盖）。配置随仓库分发，新检出机器自动加载；会话启动时加载，若改动 hook 配置需重启 IDE/CLI。门禁只做静态文本与配置一致性检查，不代程序员执行任何远端同步动作。

## Subagent 工作流

本小节是仓库内多 agent 编排的**单一权威**说明，与 `docs/development/contributing.md`、`openspec/config.yaml`、`.codebuddy/agents/`、`.codebuddy/workflows/`、`tools/checks/check_subagent_workflow.py` 同口径；只借鉴参考项目的流程形态，不复制其代码与文档。

- **显式 opt-in**：**仅当用户显式要求多 agent 编排或调用指定工作流（`scriptPath`）时启动**，日常任务用单个 `Agent`；leader 只编排不写项目文件；不使用 `bypassPermissions`；所有 subagent 继承 `permissions.deny` 与 `PreToolUse` hook，远端同步仍归程序员手动、例外无。
- **角色与所有权**：`.codebuddy/agents/` 下每个定义用 frontmatter 的 `tools` / `disallowedTools` 落实「可写范围 / 不得修改 / 验收命令 / 禁止」；只读 `critic` 与 `runtime-verifier` 不得获得 Write / Edit；约束内联复制，改动一条需同步全部定义，由门禁校验一致性。可写角色为 `spec-steward`、`simulation-owner`、`render-owner`、`data-owner`、`parser-owner`、`net-owner`、`gate-owner`、`docs-owner`。
- **并行判据**：能写出交集为空的「agent → 文件集合」manifest 才并行；出现交集就合并成一组或改串行。`shared` 行（`CODEBUDDY.md`、根 `build.gradle`、`settings.gradle`、`.github/workflows/ci.yml`、`tools/check_all.py`）只能 leader 单点改；发现越界问题只写进报告的「越界发现」，不动手改。
- **leader 单点副作用**：`git add` / `commit`、`python tools/check_all.py`、`./gradlew build`、`openspec archive`、CI 与权限配置改动，均在并行阶段结束后由 leader 执行一次并用 `git diff --stat` 抽查；并发期禁止 gradle 全量构建与 staging（`check_encoding.py` 按 `git ls-files` 取文件，本机 `core.autocrlf=true`）。
- **产出与对抗验证**：`.codebuddy/workflows/change-review.js` 为只读评审（Scout 锁定范围 → 8 维度并行 → 每条 finding 对抗验证 → 汇总），`parallel-implement.js` 按 manifest 分组实施；产出用「prompt 钉死 JSON 字段名 + 文本解析」，不用 `schema`；对抗验证默认 `refuted=true`，解析失败按不成立；空范围中止、null 结果 `.filter(Boolean)` 并 log 未覆盖项、禁批量 `sed -i`、越界写入回退。规格门/代码门/人拍板/归档是编排层串行链，不写进 JS。
- **三层强制**：文档约定（本小节 + `contributing.md` + `openspec/config.yaml` 的 context）→ 工具层（角色 frontmatter、`settings.json` 的 deny 与 hook）→ 机械门禁（`tools/checks/check_subagent_workflow.py` 由 `python tools/check_all.py` 自动发现，检查数由 14 增至 15；CI 的 `conventions` job 显式执行、`verify-windows` 自动覆盖）。配置随仓库分发，新检出机器自动加载；会话启动时加载，改动 `agents/` 或 hook 配置需重启 IDE/CLI。门禁只做静态配置一致性与自测，不证明工作流在真实会话中已加载。
- **试点顺序**：只读 `critic` + `change-review.js` 先行 → 门禁与 CI → 固化全部角色 → 最后在文件集确实不相交的小 change 上试 `parallel-implement.js`。

## GraalVM Native Image AOT 产物

本小节是仓库内 GraalVM Native Image AOT 产物线的**单一权威**说明，与 `docs/development/build-and-test.md`、`docs/development/contributing.md`、`docs/explanation/decisions/0003-graalvm-native-image.md`、`openspec/config.yaml`、`desktop/build.gradle`、根 `build.gradle`、`.github/workflows/ci.yml` 和 `tools/checks/check_native_image_config.py` 同口径。

- **第三类产物与去 JRE 分发**：`./gradlew nativeCompile` 用 GraalVM Native Image 产出**不带 JRE、不要求机器上装有 JVM** 的单可执行文件；`desktop:runtime`（jlink 精简 JRE 镜像）与 `desktop:dist`（fat jar）作为回退产物**原样保留**，不替换、不废弃。构建固定带 `--no-fallback`，封闭世界无法闭合时构建失败，绝不悄悄产出仍依赖 JVM 的 fallback image。`-H:Preserve=all` 只作首版 spike 脚手架，验收后逐项收缩为精确元数据。
- **产物属性（非源码规范变更）**：native 产物基于封闭世界 AOT，不具备 JVMTI、`java.lang.instrument`、attach 诊断、javaagent APM 与类重定义能力，运维上以「重新发版」代替热更；这是**产物属性**，不是 JVM 热更规范的退役或依据改写。HotSpot 产物线（jlink / fat jar）仍按既有规范可热更。
- **源码规范与既有 CI 检查冻结**：本项目 Java 源码仍严格符合 JVM 热更规范、一个 `.java` 只允许声明一个语法主体；「Java 源码与架构原则」「注意事项」既有表述、H1 一文件一主体 / H2 无 lambda 与方法引用 / H3 无 switch / H4 无结构生成型语法、2000/200 有效行红线、`java-hotswap-shape` 主规格 Purpose、ADR 0002 修订段与既有 15 项门禁脚本 / CI 检查步骤**一律不改**。
- **冻结口径的窄例外（人拍板）**：`allow-jass-native-underscore-type-names` 变更经人拍板，仅对 `check_java_format.py` 的既有机械拆分类名（`JassNative<数字>_<PascalCase>` / `Jass2Anon<数字>`）增加类型名判定豁免并同步内嵌自测；其余 14 项门禁脚本、CI 检查步骤、H1 一文件一主体与 H1/H2/H3/H4、2000/200 有效行红线、16 项检查数与 8 维均不改，后续同类豁免仍须逐次人拍板。`allow-jass-native-constructor-call-type-name` 变更经人拍板，仅对 `check_java_format.py` 的构造表达式 `new <Type>(` 增加方法名判定豁免并同步内嵌自测，其余冻结项同样不改。
- **两平台构建**：Native Image 不支持交叉编译，Windows / Linux 各用匹配 runner 与 C 工具链单独构建；macOS hosted runner 长期无法获取，CI 不再提供 macOS native job；`conventions` job 显式执行 `Run native image config gate`，`verify-windows` 经 `python tools/check_all.py` 自动覆盖同一脚本。依赖取当前最新稳定线（GraalVM 25.x、Native Build Tools 1.1.x、LWJGL 3.3.3+ 的最新 3.3.x、reachability metadata repository 1.0.24）；依赖线为 helper-free，不再包含 `gdx-svmhelper`，LibGDX 内部反射由 `graalvmNative.agent` 的 tracing agent 覆盖菜单 / 加载地图 / 联机 / 存档四路径并与 `metadataRepository` 1.0.24 合并为版本化配置，许可组合按 ADR 0003 复核并登记。
- **元数据维护**：反射 / JNI / 资源 / ServiceLoader / 动态代理目标必须版本化登记在 `META-INF/native-image/...` 的 `reachability-metadata.json` 与资源清单；用 tracing agent 覆盖菜单 / 加载地图 / 联机 / 存档路径，`config-merge-dir` 合并后至少覆盖 `BLPReaderSpi` / `BLPWriterSpi` 与 `META-INF/services`、Gson 注册类型、`resources/Icon*.png` 与 log4j2 配置、按平台 `.*\.(so|dll|dylib)`，并把 `jars/*.jar` 显式纳入 native-image classpath。新增字段 / 类型可能需同步元数据。
- **配置一致性门禁**：`tools/checks/check_native_image_config.py` 由 `python tools/check_all.py` 自动发现为第 16 项门禁，静态校验权威文本与引用、`nativeCompile` 接线与 `--no-fallback`、依赖版本线、元数据与资源清单、两平台 CI job 与显式步骤、新增配置编码基线，并额外校验上述冻结规范未被改动；带内嵌真红/真绿自测，诊断一律英文。
- **验收与回退口径**：用本机 1.27a 资产 + 临时 ini 验证「能启动 / 能出 OpenGL 3.3 画面 / 能出声 / 能加载 `.w3x`」，并直接实测 native 与 HotSpot 的帧时间与 20 Hz 步进稳定性，只报实测曲线与相对结论、不设数值阈值、不虚构通过结论；不达标即记录**回退 jlink 为默认产物**。开源工具链（GraalVM CE / Mandrel / Liberica NIK）无 PGO 与 GraalNN / ML 静态 profile 推断，CE 下 `-O3`≡`-O2`，峰值吞吐不是硬指标，优化旋钮限开源可达项（Serial GC 堆调优与 `-march=native`）。

- **服务器 Native Image 产物**：`server/build.gradle` 注册 `gameServer` / `lobbyServer` 两个具名 native binary（任务 `nativeGameServerCompile` / `nativeLobbyServerCompile`），固定带 `--no-fallback` 与 `-march=compatibility`；反射 / JNI / 资源 / ServiceLoader / 动态代理目标版本化登记在 `server/src/main/resources/META-INF/native-image/warsmash-server/`，由 `graalvmNative.agent` 覆盖 `run` / `runLobby` 路径并与 `metadataRepository` 1.0.24 合并。Docker runtime 仍用 `debian:13-slim`，只复制两个可执行文件、不带 JRE 与 fat jar；CI 新增 `server-native-linux` job，第 16 项门禁新增服务器 marker / 自测但保持 16 项检查与 8 维度不变。验收只报实测与相对结论、不设数值阈值，不达标即记录回退 JRE + fat jar 镜像为默认容器产物。

## 仓库校验与工具脚本约定

本小节是仓库规范的单一权威；贡献者细则见 `docs/development/contributing.md`，由 `python tools/check_all.py` 与 CI 共同强制。

- **编码基线**：入库文本文件一律 UTF-8 无 BOM、LF 行尾、末尾换行、无行尾空格；二进制文件、`jars/*.jar` 与 `build/generated-src` 等生成物不纳入检查。
- **注释与运行输出语言**：全部手写源码（Java 源码、`.proto`、`tools/` 下 Python 脚本）的自然语言注释与 docstring 用简体中文；运行时的诊断、日志、notes、状态行与摘要一律英文；`docs/` 下的中文文档不受运行输出规则约束。第三方自动生成源码、开源许可与版权声明注释、Javadoc 标签与纯符号结构行不在此列；由 `python tools/check_all.py` 自动发现 `check_comment_language.py` 全量执行。
- **仅用标准库且跨平台**：检查脚本只用 Python 标准库，在 Windows 与 Linux 上用同一入口运行；用 `sys.executable` 调用解释器、`shutil.which()` 解析外部 CLI、`pathlib` 处理路径、`os.pathsep` 处理分隔符，`subprocess` 一律列表形式，禁止 `shell=True` 与字符串命令。
- **禁止平台专属脚本承载检查逻辑**：不得为检查逻辑新增 `.ps1` / `.sh` / `.bat` / `.cmd` 入仓；现有 `gradlew.bat`、`welaunch.bat` 是 Gradle wrapper 与启动入口，不在此列。
- **提交信息**：描述需含中文；`check_commit_messages.py` 只按 `--base` 校验增量提交，无 base 时输出 SKIP 而不阻断。
- **Java 源码格式**：手写 Java 源按 `docs/development/java-code-format.md` 排版（TAB 缩进且禁用空格缩进、行尾空白/恰好一个末尾换行/连续空行 ≤2、120 行宽与 package/import/URL/长字符串例外、K&R 且控制体必带大括号、禁通配符与未使用 import、import 分组有序、包/类/方法/常量命名、注释紧贴元素）；根目录 `.editorconfig` 提供 IDE 对齐。`check_java_format.py` 是**增量 ratchet**：默认基线 `origin/main`，可由 `--base` 或 `CHECK_JAVA_FORMAT_BASE` 指定，只检查相对基线有变更且在 `java_source_common.java_source_files()` 范围内的手写 Java 文件，生成源码与构建产物排除（注释里的 auto-generated 字样不构成豁免），基线不可解析或无变更 Java 文件时输出 `SKIP:` 不阻断；改动到哪个文件就收敛哪个文件，存量缺陷不追溯整改，结构性 Javadoc 完整性由 review 负责。Java 文件的行尾空白与末尾换行由该门禁在增量范围内覆盖，`check_encoding.py` 白名单不扩到 `<module>/src`，避免重复诊断。
- **统一入口**：`python tools/check_all.py` 自动发现 `tools/checks/check_*.py` 并调用 `run(root)` 返回 `(errors, notes)`；检查结果为 `[PASS]` / `[FAIL]` / `[SKIP]`（notes 中 `SKIP:` 前缀标识跳过），任一 FAIL 即非零退出。可用 `--root` 指定仓库根。
- **制品门禁**：apply / archive 前运行 `python tools/check_all.py` 与 `openspec validate --strict`；CI 固定 Python 3.12 与 `@fission-ai/openspec@2.3.0`。

## Java 源码与架构原则

本小节由 `python tools/check_all.py` 的两个全量硬门禁（`check_java_hotswap_shape.py`、`check_java_size.py`）强制；原则层细则见 `docs/development/architecture-principles.md`。

- **可热更 Java 25 语法子集（单一权威口径）**：源码可使用 Java 25 语法，但**仅限编译期擦除或只影响方法体/常量池、不新增类型、不生成合成成员、不改变类 schema（父类/接口/修饰符/签名）的语法**。判据来自 Arthas `retransform` 底层 `Instrumentation#retransformClasses` 只能替换已加载类的方法体。**允许**：`var` 局部变量类型推断（JEP 286）、文本块（JEP 378）、`instanceof` 模式匹配（JEP 394）、灵活构造器体（JEP 513）等；仍须通过 `check_java_format.py` 与中文注释/英文运行输出规则。**禁止**：record（JEP 395）、sealed 类/接口与 `permits`（JEP 409）、紧凑源文件与实例 main（JEP 512）、模块导入声明（JEP 511）、record 模式（JEP 440）、未命名变量与模式（JEP 456）、预览特性（如 JEP 507），以及方法/字段增删与签名变更、枚举值增删、`extends`/`implements` 变更（patch/hotfix 发布的 retransform 阻断项，日常停服更新不受限）。本变更不做存量源码的语法迁移，是否采用允许的子集语法由后续各 change 决定。
- **JVM 热更友好结构（H1/H2/H3/H4）**：每个 `.java` 恰好一个顶层类型，禁止成员/静态嵌套类、内部接口/枚举/注解、局部类与匿名内部类（H1）；禁止 lambda 与方法引用（H2）；禁止任何 `switch` 语法（enum/int/String、箭头/冒号、语句/表达式一律禁，H3）；H4 检测 record / sealed / `permits` / `import module` / 紧凑源文件实例 main 等结构生成型新语法。替代写法：具名顶层类（各自独立文件）、显式 `for` 循环、`if-else` / 等值比较 / 命名策略类。依据 Arthas `retransform` 只能替换方法体、不能增删方法/字段/类的限制。
- **源文件规模红线**：单类 ≤2000 有效行、单方法 ≤200 有效行；**有效行只剔除注释（`//`、`/* */`、Javadoc）与空行**，字符串/字符/文本块内容与 `import`/`package` 行都算代码；类按整个文件、方法按签名行到配对右括号（含首尾），阈值严格大于才违规（2000/200 合规，2001/201 违规）。
- **生成源码不纳入检查**：`build/generated-src` 等构建产物、ANTLR/Bison/JFlex/protobuf 生成器输出与带生成器头的入库文件（`SmashJassParser.java`、`SmashJassLexer.java`）排除；手写源码中仅注释出现 "auto-generated" 字样不构成排除依据。
- **架构原则**：agent 写代码与 PR 评审须遵循单一职责（SRP）、开闭（OCP）、里氏替换（LSP）、依赖倒置（DIP）、接口隔离（ISP）、迪米特法则（LoD）、组合/聚合复用（CARP）；冲突时正确性 > 可读性 > 为原则而抽象，项目级硬约束不得借原则放宽。原则不替代可执行门禁，也不做机械正则判定。
- **等价改写与确定性**：整改只做结构等价改写，不得改变 20 Hz 锁步固定步长、不得引入未播种 RNG / 墙钟时间 / 线程调度；随机数仍用 `simulation.getSeededRandom()`，游戏状态仍只在渲染线程访问，网络线程仍通过 `Gdx.app.postRunnable()` 回交。转写文件必须保留前 30 行内的原版权头。

## 注意事项

- JDK 25 必须（Temurin JDK 25 为 README 推荐版本；源码仍限于可热更 Java 25 语法子集）。ini 中的文件路径必须使用正斜杠 `/`。
- 本地 jar 由根 `build.gradle` 引入：`buildscript.repositories` 中声明 `flatDir`，`project(":core")` 的依赖块中使用 `api files(fileTree(dir:'../jars', includes: ['*.jar']))`；缺少 `jars/` 会导致编译失败（`core/build.gradle` 本身没有这段配置）。
- 修改 `antlr-src/*.g4` 后 Gradle 会自动重新生成解析代码；不要直接编辑 `build/generated-src` 下的文件。
- 渲染依赖 OpenGL 3.3 与若干扩展（实例化绘制、动态阴影、线框），在 `DesktopLauncher.loadExtensions()` 中绑定到 LWJGL；无对应扩展的显卡/驱动可能无法运行。
- 首次启动会在工作目录创建 `Logs/` 并将 stdout/stderr 重定向到时间戳日志文件；调试时可用 `-nolog` 关闭。
