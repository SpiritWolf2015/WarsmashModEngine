# Tasks

## 1. 契约测试升级（真红基线）

- [x] 1.1 升级 `core/test/com/etheller/warsmash/util/SplitPartContractTest.java`：把 `CRITICAL_PART_NAMES` 白名单降级为诊断元数据，`inspect()` 增加「字段是否在 `run()` 内或调用方 `<instance>.<field> =` 处被补偿赋值」的判定，扫描范围保持全部 `*Part*.java`，并新增反射断言覆盖本次修复部件的字段与构造参数；验证 `./gradlew core:test` 因 18 处未补偿自赋值而 FAIL（真红基线），且 `check_java_format.py --base origin/main`、`check_java_hotswap_shape.py`、`check_java_size.py` 通过。
- [x] 1.2 用临时 Part 类注入一个未补偿自赋值，验证 `./gradlew core:test` 失败且英文诊断点名该文件与字段，移除临时类后恢复；验证 `git status --short` 回到仅含预期改动。

## 2. FDF 帧膨胀字段补偿

- [x] 2.1 在 `core/src/com/etheller/warsmash/parsers/fdf/GameUI.java` 的 `GameUIInflatePart6` 与 `GameUIInflatePart5` 调用点加 `inflatePart6.viewport2 = viewport2;` / `inflatePart5.inDecorateFileNames = inDecorateFileNames;`（复用 422 行已有模式），验证 `./gradlew build` 通过且 `GameUI.java` 的 `check_java_format.py` 增量 ratchet 为 0。
- [x] 2.2 删除 `GameUIInflatePart3/5/6/14/15.java` 构造里 `inflatedFrame`（5 处）与 `GameUIInflatePart3.viewport2` 的冗余自赋值行，按项目模式收敛这些文件的未使用 import 与格式违规；验证 `git diff -- core/src/com/etheller/warsmash/parsers/fdf/GameUIInflatePart*.java` 只有冗余赋值行删除与格式收敛，无构造签名/字段/import 语义/返回语义变化，`grep -c` 核对 `GameUI.java` 的 inflate 调用点计数与 enum-name dispatch 模板不变，且 `./gradlew build`、`check_java_format.py --base origin/main` 通过。
- [x] 2.3 跑 HotSpot 菜单启动冒烟，断言日志无 `inflatedChild` / `GameUI.createFrame` 相关 NPE、`WarsmashGdxMenuScreen - Loaded` 与两个 TOC 加载行仍在，验证 `fdf-frame-inflation` 主规格的返回值传播场景未回归。

## 3. Melee UI 更新部件的上下文字段恢复

- [x] 3.1 收敛 `MeleeUIUpdatePart1.java` 的 216 条存量格式违规（未使用 import、大括号、长行），并在其 `run()` 内从已传入的 `mouseX` / `mouseY` / `screenCoordsVector` / `outer` 恢复 `up` / `down` / `left` / `right` / `baseMouseX` / `baseMouseY` 的边缘滚屏推导，删除构造里 8 处自赋值行；`WORLD_FRAME_MESSAGE_FADE_DURATION` 与 `BUILDING_PATHING_PREVIEW_KEY` 取 `MeleeUI` 已有常量（不改 `MeleeUI.java`）；验证 `./gradlew build`、`check_java_format.py --base origin/main`、`check_java_hotswap_shape.py` 通过，且 `git diff` 不含 `MeleeUI.java`。
- [x] 3.2 跑地图加载后的 UI 更新冒烟，断言消息淡出路径无除零、建筑预览 splat 键非 null、相机边缘滚屏不产生新异常；验证 `./gradlew build` 与 `python tools/warsmash.py test --full` 全绿。

## 4. 单位状态计算部件的 game 透传

- [x] 4.1 把 `CUnitMethodsPart3.java` 的 `do { ... } while (false);` 与 16 处 `break;` 做结构等价的标签块改写（`computeState: { ... break computeState; ... }`），收敛其 142 条存量格式违规，并把 `CUnitComputeUnitStatePart1` 构造调用改为传入 `run(final CSimulation game, ...)` 的 `game`；同步把 `CUnitComputeUnitStatePart1.java` 的构造自赋值改为参数赋值。验证 `./gradlew build`、`check_java_format.py --base origin/main`、`check_java_hotswap_shape.py`、`check_java_size.py` 通过，且 `git diff` 显示无新增类型/字段/方法、无 lambda / 方法引用 / 匿名类 / switch。
- [x] 4.2 静态检查 `CSimulation` 单位状态计算路径仍走 20 Hz 固定步长与 `getSeededRandom()`、无墙钟/未播种 RNG/跨线程写状态；验证 `./gradlew build` 与 `python tools/check_all.py` 的 16 项检查为 `[PASS]` 或 `[SKIP]`。

## 5. 全仓契约收敛与集成验收

- [x] 5.1 重跑全仓扫描，断言未补偿构造自赋值与 `run()` 局部遮蔽均为 0；验证 `./gradlew core:test` 中 `SplitPartContractTest` 全绿且报告扫描部件数大于 100，`python tools/warsmash.py test --full`、`./gradlew build` 通过。
- [x] 5.2 运行 `python tools/warsmash.py check`、`python tools/warsmash.py java-format --base origin/main`、`python tools/warsmash.py verify`、`openspec validate --strict`，验证 16 checks 0 issues、43 spec items 通过、build 成功，且 `git diff --stat` 不含 `tools/checks/`、`.github/workflows/`、`openspec/specs/` 的改动。
- [x] 5.3 双路径冒烟：`python tools/warsmash.py play --mode native` 与 HotSpot 路径加载 1.27a `LostTemple.w3x`，断言两类日志均无 `Exception in thread` / `JassException` / `NullPointerException`、有 `WarsmashGdxMapScreen - Loaded`，HUD 金币从起始值增长且农民朝向各异；同步 `docs/development/build-and-test.md` 的契约测试说明（含四向 See also 与 `last_updated`），验证 `python tools/check_all.py` 通过。
- [ ] 5.4 按项目流程做本地提交并报告本地提交 hash（明确未推送），验证提交信息含中文、`check_commit_messages.py --base origin/main` 增量通过、`git status --short` 干净。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
