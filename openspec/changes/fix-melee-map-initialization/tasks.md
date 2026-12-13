# Tasks

## 1. 诊断（先观测，不改行为）

- [ ] 1.1 在脚本加载、`loadCommon` / `config()` / `main()` 线程装配、起始单位与预置物创建点加有界英文诊断（函数名、实际命中的脚本路径、对象计数，按路径/函数名去重），验证 `./gradlew build`、`check_java_format.py --base origin/main` 与 `python tools/check_all.py` 通过。
- [ ] 1.2 用 1.27a 资产加载 `LostTemple.w3x` 跑 HotSpot 与 native 双路径，收集日志与截图，逐条对照 `specs/melee-map-initialization/spec.md` 的场景，定位"5 农民/金矿/3D 场景"的中断点并写入 design 的调研结论。
- [ ] 1.3 核对 `WarsmashConstants.JASS_FILE_LIST` 三个脚本（`Scripts\common.j`、`Scripts\Blizzard.j`、`Scripts\war3map.j`）在 1.27a MPQ 上的实际命中路径与大小写，验证 1.1 的诊断记录与数据源实际行为一致。
- [ ] 1.4 更新 `docs/development/build-and-test.md` 记录诊断命令、日志断言与截图验收方式，验证中文文档四向 See also 与 `python tools/check_all.py` 通过。

## 2. 修复（按诊断证据；若根因偏离 design 的假设，先更新 artifacts 再改代码）

- [ ] 2.1 给可选 JASS 入口（`abilities_main`）加存在性预检与有界英文 WARN，不中断 `main` 线程装配，验证 `./gradlew build` 通过且日志无 `JassException: Exception on Line -1`、无 `Unable to spawn jass thread` 的未捕获异常。
- [ ] 2.2 按 1.3 的结论修脚本加载/路径容错（若确为未加载），验证 `./gradlew build` 通过且诊断日志显示三个脚本均命中。
- [ ] 2.3 按 1.2 的结论修起始单位/金矿/预置物加载的中断点，静态检查新单位创建只走 `CSimulation` 与 20 Hz 固定步进、随机数用 `getSeededRandom()`、无墙钟/未播种 RNG/跨线程写状态，验证 `./gradlew build` 与 `check_java_hotswap_shape.py` 通过。
- [ ] 2.4 修可选资源缺失降级：有界去重诊断、不再让 null 流进入 `IOUtils.toByteArray` / `ImageIO.read`，验证 `./gradlew build` 通过且日志无重复的 `IllegalArgumentException: input == null!` 堆栈。
- [ ] 2.5 更新 `docs/development/build-and-test.md` 的 melee 初始化验收说明（5 农民/金矿/场景、双路径日志断言），验证中文文档四向 See also 与 `python tools/check_all.py` 通过。

## 3. 集成验收

- [ ] 3.1 运行 `python tools/check_all.py`、`openspec validate --strict` 与 `./gradlew build`，验证全部检查为 `[PASS]` 或 `[SKIP]` 且 validate 通过。
- [ ] 3.2 双路径冒烟：HotSpot `desktop:runGame` 与 `nativeCompile` 产物分别加载 `LostTemple.w3x`，断言 5 个农民、金矿、3D 场景完整、`NoSuchMethodError` 与两类初始化 ERROR 均无回归，用截图与 `specs/melee-map-initialization/spec.md` 场景核对。
- [ ] 3.3 用 `git diff --stat` 抽查改动范围，按项目流程做本地提交并报告本地提交 hash（明确未推送），验证提交信息含中文且 `check_commit_messages.py` 增量通过。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
