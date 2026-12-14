# Proposal

## Why

上一轮质量建设修复了进游戏反复报错的拆分转写缺陷后，全仓仍剩 18 处同类「构造函数自赋值」（`this.X = X;` 且 X 不是构造参数），其中至少 12 处是真缺陷：`MeleeUIUpdatePart1` 的 8 个实例字段恒默认（影响相机边缘滚屏、消息淡出除数与建筑预览 splat 键）、`GameUIInflatePart6.viewport2` 与 `GameUIInflatePart5.inDecorateFileNames` 恒默认、`CUnitComputeUnitStatePart1.game` 恒 null。`SplitPartContractTest` 目前只覆盖 10 个关键部件，无法阻止同类缺陷继续混入。本变更把这 18 处收敛为可全仓断言的契约，并把回归防线扩到全部机械拆分部件。

## What Changes

- 消除 `core/src` 下全部 18 处构造自赋值模式：真缺陷通过构造参数透传或调用方/run 内补偿赋值恢复正确上下文，无害冗余行直接删除；`inflatedFrame`（5 处）与 `MenuUIUpdatePart1.uiOrderListener` 这类已有补偿的保持行为不变。
- 修复 `MeleeUIUpdatePart1` 的 8 个字段：在其自身 `run()` 内从已传入的 `mouseX` / `mouseY` / `screenCoordsVector` 与 `outer` 计算状态，避免改动存量格式违规极多的 `MeleeUI.java` 调用点；`WORLD_FRAME_MESSAGE_FADE_DURATION` 与 `BUILDING_PATHING_PREVIEW_KEY` 取 `MeleeUI` 已有常量。
- 修复 `CUnitComputeUnitStatePart1.game`：把 `CUnitMethodsPart3` 的 `do { ... } while (false)` 分支模板做**结构等价改写**为标签块（`label: { ... break label; ... }`），消除与 `check_java_format.py` 控制体规则的冲突后再透传 `CSimulation game`；不改冻结门禁脚本本身。
- 升级 `SplitPartContractTest` 为全仓智能判定：递归扫描所有 `*Part*.java`，识别「构造自赋值字段是否在调用方或 `run()` 内被补偿赋值」，断言全仓无未补偿的自赋值与 `run()` 局部遮蔽，并把反射契约覆盖扩到本次修复的全部部件；不再维护 10 个部件的白名单。
- 同步中文 `docs/development/build-and-test.md` 的契约测试说明；不新增 `tools/checks/check_*.py`、不改 `ci.yml` 步骤、`check_all.py` 自动发现、16 项检查数与 8 个评审维度。

## Capabilities

### New Capabilities

- `split-part-field-contract`: 机械拆分部件的字段回传契约——构造上下文必须完整透传或显式补偿，且由全仓源码级回归测试阻断未补偿的自赋值与局部变量遮蔽。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载契约行为，FDF 帧膨胀的实现修复不改动其主规格需求。 -->

## Impact

- 代码范围：`core/src/com/etheller/warsmash/parsers/fdf/GameUI.java` 与 `GameUIInflatePart3/5/6/14/15.java`、`core/src/com/etheller/warsmash/viewer5/handlers/w3x/ui/MeleeUIUpdatePart1.java`、`MenuUIUpdatePart1.java`、`core/src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/CUnitComputeUnitStatePart1.java` 与 `CUnitMethodsPart3.java`、`core/test/com/etheller/warsmash/util/SplitPartContractTest.java`、`docs/development/build-and-test.md`。
- 触及 simulation 逻辑但不改锁步确定性：`CUnitComputeUnitStatePart1` / `CUnitMethodsPart3` 属于 `CSimulation` 单位状态计算路径，只做上下文透传与结构等价改写，不引入未播种 RNG、墙钟时间或线程调度，随机数仍用 `simulation.getSeededRandom()`，游戏状态仍只在渲染线程访问；20 Hz 固定步长不变。
- 支持的 War3 资产版本不变：仍为 1.22–1.32.10（1.27a 为 BLP/MPQ、1.32.10 为 DDS/CASC），不假设 1.33+ 模型格式或 Lua；ini 路径继续只用正斜杠。
- 规范约束：可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行红线、中文注释与英文运行输出、UTF-8 无 BOM / LF、`check_java_format.py` 增量 ratchet、`python tools/check_all.py`、`./gradlew build` 与双路径冒烟；`fdf-frame-inflation` 主规格「不得修改 `GameUIInflatePartN` 类」的约束在本变更中通过「调用方补偿赋值」满足，不修改 Part 类的构造签名，避免与主规格冲突。
- 不改 native-image 元数据、jlink / fat jar 回退产物、AOT 冻结的 16 项门禁 / 8 维度 / CI 步骤与依赖版本；不引入新框架或依赖。
