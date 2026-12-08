# Tasks

## 1. 只读基线与格式预检

- [x] 1.1 只读核实并留痕：HotSpot 与 helper-free native 双路径（本机 1.27a 资产 + 正斜杠临时 ini）的 `BattleNetUI` 构造期 NPE 栈链、AOT 元数据异常计数为 0、OpenGL 3.3 与 `WarsmashGdxMenuScreen - Loaded` 存在；验证有两份可检索的日志与 `git status --porcelain` 无意外改动
- [x] 1.2 用 `check_java_format._check_text` 预检 `BattleNetUI.java` 全文件格式诊断清单，并记录冻结清单（15 项门禁脚本、`java-hotswap-shape` 主规格、ADR 0002 修订段）相对 `origin/main` 的 diff 为空；验证预检输出与 `git diff --name-only` 结果可检索

## 2. 原子步修复与文档同步

- [x] 2.1 **原子步**：在 `BattleNetUI` 构造期对 `getFrameByName` 返回的未定义战网面板做判空，仅对非 null 面板设置初始可见性；同一落地内收敛该文件全量格式诊断（TAB 缩进、`} else` 同行、未使用/乱序 import、全限定构造名），不改签名、字段、类型与依赖；验证 `python tools/checks/check_java_format.py --base origin/main` 0 诊断、`python tools/checks/check_java_hotswap_shape.py` 与 `check_java_size.py` PASS、`git diff` 无新增类型/方法/字段
- [x] 2.2 在 `docs/explanation/feature-completeness.md` 补一句「战网账号面板（改邮箱/改密码/找回密码/邮箱绑定）的 FDF 定义未提供，构造期跳过、功能未实现」的现状说明，保持 front matter 与四向 See also 不变；验证 `python tools/checks/check_doc_links.py`、`python tools/checks/check_encoding.py` 通过且与 proposal/design 无冲突

## 3. 门禁、构建与冻结清单

- [x] 3.1 按 CI 顺序复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`（含 `server:test`）；验证 16 checks / 0 issues、23 items passed、BUILD SUCCESSFUL，且 `git status --porcelain` 无意外未跟踪产物
- [x] 3.2 复核冻结清单：`git diff --name-only origin/main -- <15 项门禁脚本 + java-hotswap-shape 主规格 + ADR 0002>` 为空，第 16 项门禁仍报 161 native image items / 29 self-test cases，`desktop/build.gradle`、版本化元数据目录与 `.github/workflows/ci.yml` diff 为空；验证各项数值与空 diff 可检索

## 4. 双路径冒烟与场景对照

- [x] 4.1 HotSpot 路径：用本机 1.27a 资产 + 临时 ini 跑 `desktop:runGame`，检查 `WarsmashGdxMenuScreen - Loaded` 之后 `BattleNetUI` 构造期 NPE 计数为 0、菜单帧继续构建；验证日志计数与关键行可检索
- [x] 4.2 native 路径：用同一资产与 ini 跑 `desktop/build/native/nativeCompile/warsmash.exe`，检查 OpenGL 3.3 与 `Loaded` 存在、`BattleNetUI` NPE 计数为 0、`NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` 计数仍为 0，且无新的 AOT 元数据缺口；验证日志计数与 `git status --porcelain` 可检索
- [x] 4.3 按 `specs/battlenet-ui-panel-initialization/spec.md` 的 6 个 requirement / 12 个场景逐条做「场景 → 检查或可观察输出」对照，明确记录 `desktop:runtime`（jlink）仍为默认产物、是否切回 native 属后续编排层决策；验证每个场景有对应命令输出或静态检查，不杜撰通过证据

## Workflow follow-up

- 修复与冒烟通过后，回到 `graalvm-native-image` 继续 2.1 首版 spike 的音频 / `.w3x` 验收与 5.3 `--pgo-instrument` / `--pgo` 性能对比；按既有口径，不达标则保留 jlink 为默认产物。
- 归档与 delta 同步由 leader 串行执行；本变更不执行归档、提交以外的远端同步动作，不拿沉默当规格门拍板授权。
