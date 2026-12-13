# Tasks

## 1. 可替换纹理路径解析与有界诊断

- [x] 1.1 把"分隔符归一 + 大小写 + BLP 优先、DDS 仅当数据源确认存在"的路径解析收敛到一处辅助逻辑，验证 `./gradlew build` 通过且 `git diff --stat` 只涉及预期文件。
- [x] 1.2 将 `MdxComplexInstance`（HD 派生名）、`MdxModel`、`RenderWidgetTypeData.getShadowTexture()`、`Terrain`、`ParticleEmitter2Object` 的路径拼接与 BLP→DDS fallback 接入该逻辑，验证 `./gradlew build` 通过且 1.27a 上不再请求 `_diffuse.dds` / `_normal.dds` / `_orm.dds` 派生名。
- [x] 1.3 将 `ModelViewer.load()` 的"资源不存在"分支改为按路径去重的有界英文诊断并继续加载，验证 `./gradlew build` 通过、必需资源失败行为不变，且 1.27a 加载日志中不再出现 `Attempting to load non-existant file: ReplaceableTextures\LordaeronTree\LordaeronSnowTree_*.dds` 与 `Attempting to load non-existant file: _.mdx`。
- [x] 1.4 更新 `docs/development/build-and-test.md` 记录 1.27a（BLP/MPQ）与 1.32.10（DDS/CASC）两条资产线的路径口径与日志断言方式，验证中文文档四向 See also 与 `python tools/check_all.py` 通过。
- [x] 1.5 用 1.27a 资产加载 `LostTemple.w3x` 做一次 HotSpot 冒烟并截图核对地形/树木/阴影仍渲染，验证日志断言与画面一致。

## 2. JASS native 注册与缺口报告

- [x] 2.1 在 `jassparser` 模块新增 `DefaultNativeFunction`（返回声明类型零值）并让 `JassNativeManager.registerNativeCode()` 在未注册时记录名字、改用默认实现，验证 `check_java_hotswap_shape.py`、`check_java_size.py`、`check_java_format.py --base origin/main` 与 `./gradlew build` 通过。
- [x] 2.2 实现 `checkUnregisteredNatives()` 按名称排序的有界英文诊断，验证三处既有调用点时机不变、`./gradlew build` 通过，且 1.27a 加载日志无 `Call to native function that was declared but had no native implementation: CreateTimer / CreateGroup`、诊断只出现一次。
- [x] 2.3 用静态检查确认未新增重复 `JassNative*` 类型、未改 `Jass2` 注册序列、诊断有界且英文，并核对 `git diff --stat` 只涉及预期的 JASS 文件。
- [x] 2.4 以同一 seed 与同一地图脚本重复两次冒烟，静态检查 timer native 只走 `CSimulation` 20 Hz 步进与 `getSeededRandom()`、无墙钟/未播种 RNG/跨线程写状态，验证两次日志一致且锁步确定性未变。
- [x] 2.5 更新 `docs/development/build-and-test.md` 中 JASS native 注册完整性与未注册报告的验收说明，验证中文文档四向 See also 与 `python tools/check_all.py` 通过。

## 3. 集成验收

- [x] 3.1 运行 `python tools/check_all.py`、`openspec validate --strict` 与 `./gradlew build`，验证全部检查为 `[PASS]` 或 `[SKIP]` 且 validate 通过。
- [x] 3.2 做双路径冒烟：HotSpot `desktop:runGame` 与 `nativeCompile` 产物分别加载 `LostTemple.w3x`，断言两条路径日志里两类 ERROR 均消失且画面正常，验证 `specs/replaceable-texture-path-resolution/spec.md` 与 `specs/jass-native-registration/spec.md` 的场景全部可复现。
- [x] 3.3 用 `git diff --stat` 抽查改动范围，按项目流程做本地提交并报告本地提交 hash（明确未推送），验证提交信息含中文且 `check_commit_messages.py` 增量通过。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
