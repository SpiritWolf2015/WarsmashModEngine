# Tasks

## 1. 只读基线与格式预检

- [x] 1.1 只读核实并留痕：HotSpot 与 helper-free native 双路径（本机 1.27a 资产 + 正斜杠临时 ini + `OrcX02.w3x`）的 `this.webGL is null` NPE 栈链、`TerrainTerrainPart1` 构造函数的 9 处 `this.X = X` 自赋值、`Terrain` 构造期可用的上下文值、OpenGL 3.3 / `WarsmashGdxMenuScreen - Loaded` / TOC / 模型加载正向行；验证有两份可检索日志与 `git status --porcelain` 无意外改动
- [x] 1.2 用 `check_java_format._check_text` 预检 `Terrain.java` 与 `TerrainTerrainPart1.java` 全文件格式诊断清单，并记录冻结清单（15 项门禁脚本、`java-hotswap-shape` 主规格、ADR 0002 修订段）相对 `origin/main` 的 diff 为空；验证预检输出与 `git diff --name-only` 结果可检索

## 2. 原子步修复与文档同步

- [x] 2.1 **原子步**：在 `Terrain` 构造函数调用 `TerrainTerrainPart1` 处，先构造再用 public 字段注入 9 个上下文值（`webGL` / `dataSource` / `viewer` / `terrainPathing` / `w3eFile` / `w3iFile` / `LOGGER` / `waterInfo` / `texturesExt`）后调用 `run()`，删除 part 构造函数中的自赋值；同一落地内收敛两个文件全量格式诊断，不改签名、字段、着色器调用顺序与依赖；验证 `python tools/checks/check_java_format.py --base origin/main` 0 诊断、`python tools/checks/check_java_hotswap_shape.py` 与 `check_java_size.py` PASS、`./gradlew build` 成功、`git diff` 无签名 / import 变更
- [x] 2.2 在 `docs/explanation/rendering-pipeline.md` 补一句「地形构建拆分部分的上下文由 `Terrain` 构造期通过 public 字段注入，不再依赖构造函数自赋值」的说明，保持 front matter 与四向 See also 不变；验证 `python tools/checks/check_doc_links.py`、`python tools/checks/check_encoding.py` 通过且与 proposal/design 无冲突

## 3. 门禁、构建与冻结清单

- [x] 3.1 按 CI 顺序复现 `python tools/check_all.py`、`openspec validate --all --strict --no-interactive`、`./gradlew build`（含 `server:test`）；验证 16 checks / 0 issues、26 items passed、BUILD SUCCESSFUL，且 `git status --porcelain` 无意外未跟踪产物
- [x] 3.2 复核冻结清单：`git diff --name-only origin/main -- <15 项门禁脚本 + java-hotswap-shape 主规格 + ADR 0002>` 为空，第 16 项门禁仍报 161 native image items / 29 self-test cases，`desktop/build.gradle`、版本化元数据目录与 `.github/workflows/ci.yml` 不含本变更的 diff；验证各项数值与空 diff 可检索，并存量的并行 change 改动如实区分

## 4. 双路径冒烟与场景对照

- [x] 4.1 HotSpot 路径：用本机 1.27a 资产 + 临时 ini + `-loadfile OrcX02.w3x` 跑 `desktop:runGame`，检查 `WarsmashGdxMenuScreen - Loaded` / OpenGL 3.3 仍在且 `this.webGL is null` / `Exception in thread` 计数为 0；验证日志计数与关键行可检索
- [x] 4.2 native 路径：用 `D:/soft/green/jdk/native_build.bat` 重建 helper-free exe 后以同一资产、ini 与地图冒烟，检查 OpenGL 3.3 与 `Loaded` 存在、NPE 与 `NoSuchFieldError` / `NoSuchMethodError` / `NoSuchMethodException` 计数仍为 0，且地图加载链推进到地形之后；验证构建日志、日志计数与 `git status --porcelain` 可检索
- [x] 4.3 按 `specs/terrain-part-initialization/spec.md` 的 6 个 requirement / 12 个场景逐条做「场景 → 检查或可观察输出」对照，明确记录 `desktop:runtime`（jlink）仍为默认产物、是否切回 native 属后续编排层决策；验证每个场景有对应命令输出或静态检查，不杜撰通过证据

## Workflow follow-up

- 修复与冒烟通过后，回到 `graalvm-native-image` 继续 2.1 首版 spike 的音频 / `.w3x` 验收与 5.3 `--pgo-instrument` / `--pgo` 性能对比；按既有口径，不达标则保留 jlink 为默认产物。
- 归档与 delta 同步由 leader 串行执行；本变更不执行归档、提交以外的远端同步动作，不拿沉默当规格门拍板授权。
