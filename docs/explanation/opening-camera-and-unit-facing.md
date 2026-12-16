---
title: 开局镜头链与单位朝向（源码核实）
last_updated: 2026-12-16
status: complete
---

# 开局镜头链与单位朝向

本文逐条核实移植复刻知识库《开局镜头链与单位朝向》（`warsmash/details/07`）中标记为 `[待核]` 的全部上游断言，输入仅该文档，核实对象为本仓库 `core/src/com/etheller/warsmash/` 下的源码。本文只给本仓库的源码事实与限定结论，不回写外部文档的状态标记、不改其 `[待核]` 口径。

## 核实基线

| 项 | 值 |
|---|---|
| 本仓库 HEAD | `25a7b479`（2026-12-16） |
| 外部文档声明的固定提交 | `f9e0aeed4be372d6016519d0e97b384aa873f374` |
| 外部文档声明的 VM 实测 HEAD | `796ab24`，另有 `6dac6537` 与纪要 `19b59bd6` 的口径差 |

本仓库 HEAD 与上述任一提交都不同，因此外部文档的 `路径:行号` 锚在本仓库**不保证逐行对应**。核实中把「语义吻合但行号不同」单独记为「吻合（行号偏移）」；偏移的主要来源是本仓库已做的机械拆分转写：`switch` 改为 `if-else`（如 `CameraSetup.setField/getField` 的 `_sw52` / `_sw53` 分支）、匿名类拆为具名顶层类（如 `MeleeUIMeleeUIPart1`、`MeleeUIUpdatePart1`、`WarsmashGdxMapScreenAnon201`），使部分文件的行号显著后移。本文一律给出本仓库实测行号。

本文表格中的锚均为相对 `core/src/com/etheller/warsmash/` 的缩写路径（外部文档以 `W/` 表示同一目录），目录前缀只保留到足以区分的末段：`camera/` = `viewer5/handlers/w3x/camera/`，`ui/` = `viewer5/handlers/w3x/ui/`，`simulation/` / `rendersim/` / `players/` 在 `viewer5/handlers/w3x/` 下，`handlers/mdx/` 与 `viewer5/` 在 `viewer5/` 下，`util/` 与 `parsers/jass/` 直接在源码根下。例如 `camera/CameraPreset.java:4-14` 即 `core/src/com/etheller/warsmash/viewer5/handlers/w3x/camera/CameraPreset.java:4-14`。

## 结论总览

外部文档共 27 处 `[待核]` 标记，分布在 24 行：篇首口径 2 处、§2 结论 1 条、§3 关键类 5 条、§4 调用链 3 条、§5 算法语义 5 条、§6 为什么 2 条、§7 局限坑点 3 条、§9 源码定位 6 条（§9 含对 §3–§7 锚的汇总重复，以及一条外部 Rust 项目侧锚清单）。核实分布：

| 判定 | 条数 | 说明 |
|---|---|---|
| 吻合 | 多数 | 类字段、公式、调用顺序、行号均可在本仓库直接复现 |
| 吻合（行号偏移） | 若干 | 语义一致，行号因转写而不同 |
| 需限定 / 偏差 | 5 处 | 见「核实发现的偏差」一节 |
| 本仓库源码无法核实 | 3 类 | 依赖本机数据源真值表数值、外部 Rust 项目坐标手性、外部提交口径差 |

## 1. 关键类与字段（对应 §3）

| 外部断言 | 本仓库实测锚 | 判定 |
|---|---|---|
| `CameraPreset` 的 11 个字段 `aoa / fov / rotation / rotationInsert / rotationDelete / distance / farZ / nearZ / height / listenerDistance / listenerAOA` | `camera/CameraPreset.java:4-14`（字段）、`:16-30`（构造）、`:32-40`（`getRotation(insertDown, deleteDown)`） | 吻合 |
| 由 `WarsmashGdxMapScreen.java:120-134` 逐档从本机数据源 `[Camera]` 段构造 6 个预设 | `WarsmashGdxMapScreen.java:120-135`：`miscData.get("Camera")` 与 `miscData.get("Listener")`，`new CameraPreset[6]` 循环按行索引取 `AOA / FOV / Rotation / Distance / FarZ / NearZ / Height / ListenerDistance / ListenerAOA` | 吻合；补充：`rotationInsert` / `rotationDelete` 由 `Rotation` 的 `i+6` / `i+12` 行取得，且 `Listener*` 来自 `Listener` 段而非 `Camera` 段 |
| `CameraSetup` 是 8 字段纯数据载体，`getSetup` 以 `Math.max(1200, distance)` 与 `roll=0` 生成三套预设相机 | `camera/CameraSetup.java:6-13`（字段）、`:15-25`（构造）；`camera/GameCameraManager.java:51-54`（`getSetup`）、`:41-48`（`presetCameras` / `presetCamerasInsert` / `presetCamerasDelete` 三套） | 吻合（行号偏移）；补充：`CameraSetup` 并非严格纯数据载体，`:91-153` 有 `setField`、`:155-209` 有 `getField` 的 `CCameraField` 分支逻辑 |
| `GameCameraManager` 状态含 `presets / presetCameras / cameraRates / cameraPanControls / cameraBounds / currentPreset / fov / targetZOffset / targetControllerUnit / panDestination / customSetup` | `camera/GameCameraManager.java:14-33` 全部命中 | 吻合；该列表非穷举，实际还有 `presetCamerasInsert` / `presetCamerasDelete` / `customCameraRates` / `targetControllerXOffset` / `targetControllerYOffset` / `targetControllerInheritOrientation` / `panRate` / `zOffsetDestination` / `zOffsetRate` |
| `CameraManager` 基类给出 `horizontalAngle=0`、`verticalAngle=radians(34)`、`distance=1650`、`worldUp=(0,0,1)` | `camera/CameraManager.java:42-47`（`setupCamera` 内 `:36-55`） | 吻合（行号偏移） |
| `Camera` 持有 `location / rotation / inverseRotation / viewMatrix / projectionMatrix / viewProjectionMatrix / directionX·Y·Z / billboardedVectorsBase / billboardedVectors / planes`，是视图 / 投影矩阵的唯一宿主 | `viewer5/Camera.java:34-55` 全部命中；`viewer5/Scene.java:187` 调 `camera.update()` | 吻合；限定为 `viewer5` 世界场景相机，UI 另有 LibGDX `OrthographicCamera`（`WarsmashGdxMapScreen.java:159`） |
| `CUnit.facing`（度，0..360）由 `setFacing` 取模规整；`RenderUnit.facing` 是呈现侧只读镜像 | `simulation/CUnit.java:639-643`（`getFacing` 注释 `facing in DEGREES`）、`:665-669`（`((facing % 360) + 360) % 360`）；`rendersim/RenderUnit.java:52`、`:469-475` | 吻合，但「只读镜像」需限定，见「核实发现的偏差」 |

## 2. 结论与调用链（对应 §2、§4）

外部 §2 结论把开局镜头归纳为「`[Camera]` 六档真值 → `CameraPreset[]` → `CameraSetup` → `GameCameraManager` 状态 + 四元数姿态 → `Camera` 视图 / 投影矩阵」单链，单位朝向归纳为「`CUnit.facing`（度，权威）→ `RenderUnit` 绕 Z-up +Z 轴 `toRadians(facing)` 四元数 → `Node` 世界矩阵」另一条单链；开局焦点由 `MeleeUIMeleeUIPart1.java:248-250` 直接把 `localPlayer.getStartLocation()` 赋给 `cameraManager.target`、无 `panDestination`。本仓库链路逐环可复现：

| 环节 | 本仓库实测锚 | 判定 |
|---|---|---|
| 真值表装配 | `War3MapViewer.java:228`（`miscData` 字段）、`:361-380`（从 `UI\MiscData.txt`、`Units\MiscData.txt`、`Units\MiscGame.txt`、`UI\MiscUI.txt`、`UI\SoundInfo\MiscData.txt`、`war3mapMisc.txt` 读入 `dataSource`）；`WarsmashGdxMapScreen.java:120-135` | 吻合；真值表来自玩家本机数据源 |
| 构造 `CameraRates` | `WarsmashGdxMapScreen.java:187-192`（`miscData.get("CameraRates")`，字段 `AOA / FOV / Rotation / Distance / Forward / Strafe`），传入 `MeleeUI` | 吻合 |
| 构造 `GameCameraManager` 并 `setupCamera(worldScene)` | `ui/MeleeUIMeleeUIPart1.java:244-246`；`camera/CameraManager.java:36-55` | 吻合 |
| 开局焦点写入 | `ui/MeleeUIMeleeUIPart1.java:247-250`：`getPlayer(getLocalPlayerIndex())` → `getStartLocation()` → 分别写 `cameraManager.target.x` 与 `.y`；`players/CPlayer.java:82`、`:127-129` | 吻合；限定：是分别赋 `x/y` 两个分量，不是整体替换 `target`；`target.z` 由 `updateTargetZ` 另算 |
| 无 `panDestination` | `camera/GameCameraManager.java:60-69`（`panDestination` 仅在 `updateCamera()` 尾部逼近 `target.x/y`）、`:390-411`（`panToTimed` / `panTo` 才会设置）、`:220-224`（`clearPan` 清空） | 吻合 |
| 每帧 `updateCamera()` | `ui/MeleeUIUpdatePart1.java:196-200`：先由 `target.x/y` 取地形 / 水高度调 `updateTargetZ`，再调 `updateCamera()`；`camera/GameCameraManager.java:226-228`（`target.z = groundHeight + preset.height + targetZOffset`） | 吻合，且为外部文档未列出的补充环节 |
| 姿态链 `getCurrentSetup/getCurrentRates → updateCamera(setup,rate) → moveToAndFace → update` | `camera/GameCameraManager.java:71-76`、`:78-93`、`:95-124`；`viewer5/Camera.java:220-223`、`:232-286`；`viewer5/Scene.java:187` | 吻合 |
| 地图摆放朝向链 | `War3MapViewer.java:956`（`unitAngle = unit.getAngle()`，弧度）、`:960`、`:982`（`createNewUnit` 参数）、`:1002`（`RenderItem`）、`:1018-1020`（`Math.toDegrees(unitAngle)` 后传 `internalCreateUnit`）；`simulation/CSimulation.java:293-300`（转 `unitData.create`）、`:325-339`（JASS 侧 `createUnit(..., facing)`） | 吻合 |
| 呈现侧朝向链 | `rendersim/RenderUnit.java:104-107`；`viewer5/handlers/mdx/MdxComplexInstance.java:324-370`（逐节点 `localRotation`）；`viewer5/Node.java:249-260`（`fromRotationTranslationScale` 组 `localMatrix`，再乘父 `worldMatrix`）；`util/RenderMathUtils.java:78`（`fromRotationTranslationScale`） | 吻合 |

§2 附带的 `[取舍]`（不借鉴 Java / LibGDX 依赖与 `float` 墙钟增量）是对外部 Rust 项目的迁移判断，不属本仓库源码事实；其锚点语义偏差见「核实发现的偏差」。§2 的「MDX 顶点保持 Z-up、不做手性转换」在本仓库 `viewer5/handlers/mdx/` 下未发现显式的手性 / 坐标轴转换代码，但该断言指向的是 MDX 顶点数据与坐标系约定，仅凭 `RenderUnit.java:104-107` 的旋转构造不能完全证明，属限定性结论。

## 3. 算法语义（对应 §5）

| 外部断言 | 本仓库实测锚 | 判定 |
|---|---|---|
| `horizontalAngle = radians(Rotation - 90)` 经 `applyAtRateAngle` 逼近，`setFromAxisRad(0,0,1,horizontalAngle)` 绕 Z-up 竖直轴 | `camera/GameCameraManager.java:103`（`toRadians(cameraPreset.getRotation() - 90)`）、`:105-107`（`applyAtRateAngle` 与 `setFromAxisRad(0,0,1,...)`） | 吻合（行号偏移） |
| `verticalAngle = radians(AOA - 270)` 经 `setFromAxisRad(1,0,0,verticalAngle)` 后左乘；眼位向量从 `(0,0,1)` 出发、归一化后乘 `distance` 再加 `target` | `camera/GameCameraManager.java:109-112`（`toRadians(getAoa()-270)`、`setFromAxisRad(1,0,0,...)`、`quatHeap.mul(quatHeap2)`）、`:114-118`（`(0,0,1)` → `transform` → `nor` → `scl(distance)` → `add(target)`） | 吻合；`Rz·Rx` 组合与 §6「四元数 `Rz·Rx`」一致 |
| 开局档 `AOA` 使 `verticalAngle=34°`，眼位水平沿导出 -Y 侧、竖直 +Z，俯角 56° | `camera/CameraManager.java:43`（初值 `radians(34)`）；`camera/GameCameraManager.java:109`（目标值 `radians(AOA-270)`） | 部分可核实：34° 是基类初值，`AOA-270` 是逼近目标；`Rx(34°)·(0,0,1)` 得 `(0,-sin34°,cos34°)`，故「水平沿 -Y、竖直 +Z、俯角 56°」与源码公式一致，但「开局档 AOA 使目标恰为 34°」依赖本机数据源真值表数值，本仓库无法核实 |
| `fov = radians(FOV / 2)` 经 `applyAtRate` 逼近后 `camera.perspective(fov, aspect, nearZ, farZ)`；`RenderMathUtils.perspective` 用 `f = 1/tan(fovy/2)`，故 `fovy` 是垂直全角、开局档为 35° | `camera/GameCameraManager.java:119-121`；`viewer5/Camera.java:113-122`（`perspective` 置 `dirty`）；`util/RenderMathUtils.java:168-195`（`f = 1.0f / tan(fovy/2)`）；`viewer5/Camera.java:244-246`（`update` 中按 `isPerspective` 调 `RenderMathUtils.perspective`） | 语义吻合；「垂直全角」可由 `f=1/tan(fovy/2)` 证明，「35°」依赖真值表数值，本仓库无法核实 |
| `Camera.face` 用 `Matrix4.setToLookAt(location, point, worldUp)` 取旋转，`Camera.update` 由 `rotation.toMatrix(viewMatrix)` 加 `translate(-location)` 构造视图矩阵，`viewProjectionMatrix = projectionMatrix · viewMatrix` | `viewer5/Camera.java:213-218`（`face`）、`:253-259`（`toMatrix` / `translate(-1)` / `set(projectionMatrix).mul(viewMatrix)`） | 吻合 |
| `applyAtRate` / `applyAtRateAngle` 以 `Gdx.graphics.getDeltaTime()` 做线性 / 角度逼近，`INFINITE_CAMERA_RATES` 提供瞬时档；`panDestination` 只在 `updateCamera()` 尾部对 `target.x/y` 独立逼近，开局路径不设置 | `camera/GameCameraManager.java:126-135`（`applyAtRate`）、`:137-151`（`applyAtRateAngle`，含 `TWO_PI` 环绕与 `% TWO_PI`）、`:127` / `:138`（`getDeltaTime()`）、`:60-69`（`panDestination` 尾部两行） | 逼近语义吻合；「`INFINITE_CAMERA_RATES` 提供瞬时档」有偏差，见下节 |
| `RenderUnit` 取 `simulationUnit.getFacing()` 后 `toRadians`，以 `setFromAxisRad(VEC3_UNIT_Z, angle)` 构造四元数并 `instance.rotate(...)`；`MdxComplexInstance` 逐节点取 `localRotation`，`Node` 用 `fromRotationTranslationScale` 组合 `localMatrix` 再乘父世界矩阵 | `rendersim/RenderUnit.java:104-107`；`util/RenderMathUtils.java:26`（`VEC3_UNIT_Z = (0,0,1)`）；`handlers/mdx/MdxComplexInstance.java:324-370`；`viewer5/Node.java:249-260` | 吻合；「经典 0° 指局部 +X、绕 +Z 逆时针为正」是 WC3 资产约定推断，本仓库源码无直接定义，不据此冻结 |

## 4. 设计原因（对应 §6）

- 「相机姿态与单位朝向都由权威 / 真值数据驱动，而非呈现层固定常量或补偿量猜测」：本仓库可核实的对应事实是姿态链全部取自 `CameraSetup`（由 `CameraPreset` 从 `miscData` 构造），朝向链取自 `CUnit.getFacing()`；`camera/GameCameraManager.java:78-93` 的 `getCurrentSetup()` 在 `customSetup` / insert / delete / 默认四路选择后共用同一 `updateCamera(setup, rate)`，印证「六档联动与 insert / delete 旋转档取同一套结构」✅ 吻合。
- 「`facing` 放在 `CUnit`（权威模拟）而非呈现层，是因为它同时参与行为 / 索敌 / 移动朝向」：本仓库可核实 `CUnit.facing` 被模拟层行为写入并读取——`simulation/behaviors/CBehaviorMoveUpdatePart1.java:137,145`（移动转向）、`simulation/behaviors/CAbstractRangedBehavior.java:93,101`（面向目标）、`simulation/CUnit.java:1184`（`targetUnit.getFacing()` 参与 `canReachToPathing` 判定）。✅ 吻合；外部文档已声明此项属语义推断、不冒充上游设计文档事实，本核实同样只给结构性证据。
- 「呈现层只读镜像 `RenderUnit.facing`」：`rendersim/RenderUnit.java:469-475` 有 `getFacing()` 与 `setFacing(float)`，且 `parsers/jass/JassNative605_BlzSetUnitFacingEx.java:30-31` 在 JASS native 里同时设置模拟侧与呈现侧 facing。因此「只读镜像」需限定，见下节。

## 5. 局限与坑点（对应 §7）

| 外部断言 | 本仓库实测锚 | 判定 |
|---|---|---|
| `setRotationAngles` 抛 `UnsupportedOperationException`、`rotateAround` 的 `TODO ?????????` 说明部分相机接口未完成，不能当作可靠事实来源 | `viewer5/Camera.java:174-179`（`throw new UnsupportedOperationException`，注释含 `Ghostwolf called a function that does not exist`）、`:181-190` 与 `:192-203`（`quatHeap.conjugate(); // TODO ?????????`） | 吻合（行号偏移） |
| `CameraSetup.getField` 对 `LOCAL_PITCH` / `LOCAL_ROLL` / `LOCAL_YAW` 返回 `0.0f` | `camera/CameraSetup.java:155-209`（`getField`）、`:198-202`（三字段分支 `return 0.0f; // TODO ?`），`:142-146`（`setField` 对应分支为空） | 吻合（行号偏移）；补充 `setField` 侧对这三字段同样不写入 |
| Z-up 与本项目 Y-up 手性不同，绕 +Z 的朝向必须经 glTF 轴还原后落到绕竖直轴旋转，符号两支仍 `[待核]` | `camera/CameraManager.java:47`（`worldUp=(0,0,1)`）、`util/RenderMathUtils.java:26`（`VEC3_UNIT_Z=(0,0,1)`）、`rendersim/RenderUnit.java:107` | 本仓库侧可确认 Z-up；「Y-up 手性、glTF 轴还原、符号两支」属外部 Rust 项目侧，本仓库源码无法核实 |
| `fov = radians(FOV/2)` 与垂直全角语义容易误读成半角 | `camera/GameCameraManager.java:119`；`util/RenderMathUtils.java:168-170` | 吻合 |
| `【待确认】` 真值表只来自玩家本机数据源、上游仓库全仓无 `[Camera]` 段直接定义 | `War3MapViewer.java:228,361-380`（`dataSource.getResourceAsStream` 读多个 `MiscData.txt`）；全仓 `.ini` / `.txt` / `.slk` 未检出 `[Camera]` 段 | 吻合（本仓库侧） |

## 6. 源码定位锚对照（对应 §9）

外部 §9 五条 `[待核]` 锚清单在本仓库的落点如下；「偏移」均指语义一致、行号因机械拆分转写而不同。

| 外部锚 | 本仓库实测锚 | 判定 |
|---|---|---|
| `WarsmashGdxMapScreen.java:120-134,188-192`；`CameraPreset.java:1-45`；`CameraSetup.java:1-30,120-145` | `WarsmashGdxMapScreen.java:120-135,187-192`；`camera/CameraPreset.java:4-40`；`camera/CameraSetup.java:6-25,198-202` | 吻合 / 部分偏移 |
| `GameCameraManager.java:8-30,35-54,60-66,72-94,96-150`；`CameraManager.java:15-40` | `camera/GameCameraManager.java:11-33,35-54,60-69,71-93,95-151`；`camera/CameraManager.java:36-55` | 吻合 / 部分偏移 |
| `Camera.java:10-100,130-160,216-260`；`RenderMathUtils.java:168-195` | `viewer5/Camera.java:34-55,174-203,213-286`；`util/RenderMathUtils.java:168-195` | 吻合 / 部分偏移 |
| `MeleeUIMeleeUIPart1.java:216-250`；`War3MapViewer.java:243,980-1000`；`CPlayer.java:82,127-129` | `ui/MeleeUIMeleeUIPart1.java:216-250`；`War3MapViewer.java:243,981-1020`；`players/CPlayer.java:82,127-129` | 吻合；补充 `ui/MeleeUIUpdatePart1.java:196-200` 与 `viewer5/Scene.java:187` 两处链末端 |
| `CSimulation.java:170-230,293,311-325`；`CUnit.java:665-668`；`RenderUnit.java:85-135,469-475`；`Node.java:240-280`；`MdxComplexInstance.java:324-370` | `simulation/CSimulation.java:165-235,293-300,325-339`；`simulation/CUnit.java:665-669`；`rendersim/RenderUnit.java:104-107,469-475`；`viewer5/Node.java:249-260`；`handlers/mdx/MdxComplexInstance.java:324-370` | 吻合；`CSimulation.java:170-230` 为构造函数中玩家 / 初始化段，与「单位朝向」仅弱相关 |

§9 第 6 条 `[待核]` 是「本项目对应锚」清单（`crates/w3-render/`、`crates/w3-core/`、`crates/w3-net/`、`crates/w3-client/` 与 `openspec/changes/align-opening-camera-focus-frame/design.md`），全部指向外部 Rust 项目，本仓库源码无法核实，列入「本仓库源码无法核实的事项」。

## 7. 核实发现的偏差

1. **`INFINITE_CAMERA_RATES` 未接线**：`camera/GameCameraManager.java:11-13` 定义了该常量，但全仓仅此一处引用；实际瞬时档走 `camera/CameraRates.java:21-22` 的 `INFINITY`，在 `camera/GameCameraManager.java:351`（`applyCameraSetupForceDuration` 的 `forceDuration == 0` 分支）使用。外部 §5「`INFINITE_CAMERA_RATES` 提供瞬时档」应校正为「类内存在同名常量但未接线，瞬时档由 `CameraRates.INFINITY` 提供」。
2. **`WarsmashConstants.java:17` 的语义**：该行是 `public static final float SIMULATION_STEP_TIME = 1 / 20f;`（20 Hz 固定步长），并非 `float` 墙钟增量；墙钟增量实际来自 `camera/GameCameraManager.java:127,138` 的 `Gdx.graphics.getDeltaTime()`，用于相机逼近速率，与模拟固定步长是两套时间口径。外部 §2 `[取舍]` 的锚语义需按此区分。
3. **`RenderUnit.facing` 非严格只读**：`rendersim/RenderUnit.java:473-475` 提供 public `setFacing`，且 `parsers/jass/JassNative605_BlzSetUnitFacingEx.java:30-31` 由 JASS 层显式同时写模拟侧与呈现侧。常规的「`CUnit.facing` → `RenderUnit` 只读镜像」开局路径成立，但存在一处呈现侧显式写入的例外；该写入由 JASS 触发，不是呈现层自发反写模拟状态。
4. **开局焦点是分量赋值**：`ui/MeleeUIMeleeUIPart1.java:248-250` 分别写 `target.x` 与 `target.y`，`target.z` 由 `ui/MeleeUIUpdatePart1.java:196-199` 的 `updateTargetZ` 按地表 / 水高度与 `preset.height` 计算（`camera/GameCameraManager.java:226-228`）。
5. **行号不可跨提交复用**：本仓库 HEAD `25a7b479` 既不是外部文档固定提交 `f9e0aeed…`，也不是其 VM 实测 `796ab24`；`CameraSetup` / `CameraManager` / `Camera.java` 后半段的行号偏移明显。外部文档「换提交时 MUST 回查全部锚」的口径在本仓库同样适用，本文的行号只对 `25a7b479` 成立。

## 8. 本仓库源码无法核实的事项

- **真值表数值**：`[Camera]` 六档的 `AOA` / `FOV` / `Rotation` / `Distance` / `FarZ` / `NearZ` / `Height` 等数值来自玩家本机数据源的 `MiscData.txt`（`War3MapViewer.java:361-380`），本仓库不含该表，故「开局档 `verticalAngle=34°` 的目标值」「`fovy` 为 35°」等数值结论无法由本仓库源码判定；只能确认初值 34°、公式 `AOA-270` 与垂直全角语义。
- **外部项目侧结论**：Z-up 与 Y-up 手性、glTF 轴还原、yaw 符号两支、`crates/` 锚与 `openspec/` 变更锚均属外部 Rust 项目，不在本仓库核实范围。
- **提交口径差**：外部文档所记固定提交、VM HEAD、既有 HEAD 与纪要之间的口径差，本仓库的 git 历史无法替其复核；本文只登记本仓库 HEAD `25a7b479` 作为新的核实基线。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [配置模拟器](../how-to/configure-emulator.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [渲染管线](rendering-pipeline.md)
