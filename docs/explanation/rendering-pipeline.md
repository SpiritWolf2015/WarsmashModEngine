---
title: 渲染管线
last_updated: 2026-12-14
status: complete
---

# 渲染管线

## 来源与定位

`core/src/com/etheller/warsmash/viewer5/` 是 [mdx-m3-viewer](https://github.com/flowtsohg/mdx-m3-viewer) 的 Java 转写，只保留了加载 MDX 模型、W3X 地图数据并显示它们的必要部分。地形渲染转写自 [HiveWE](https://github.com/stijnherfst/HiveWE)，另吸收了 [wc3data](https://github.com/d07RiV/wc3data) fork 的图形增强（水面波浪、地图边缘阴影、建筑下阴影与 UberSplat、单位小阴影等）。

转写代码的版权声明保留在各源文件头部。

## 核心对象

| 类 | 职责 |
|---|---|
| `ModelViewer` | 渲染入口，管理场景、相机、资源 |
| `Model` | 单个模型实例 |
| `Scene` | 场景图，容纳模型与光源 |
| `RenderBatch` | 批量绘制单元 |

## 资源处理器

`viewer5/handlers/` 下按资源类型组织：

- 地形（HiveWE 转写）
- MDX 模型
- 纹理：BLP、TGA、DDS

BLP 解析使用 [blp-iio-plugin](https://github.com/DrSuperGood/blp-iio-plugin)（通过 `jars/` 引入），未移植查看器自带的 BLP 解析器。TGA 解析器来自 ReteraModelStudio（OgerLord 的实现）。1.32+ 起纹理改为 DDS，由 `jars/dds-1.0.0.jar`（Java DDS ImageIO Plugin，GPL-2.0）经 `META-INF/services` 注册处理；该库原发布仓库 `maven.nikr.net` 已不可达，因此随仓库自带，避免 CI 首次解析依赖超时。

## 地图场景总装配

`viewer5/handlers/w3x/War3MapViewer.java` 是地图场景的装配点，串起：

- 地形与地砖
- 光照（含昼夜循环与点光源）
- 阴影
- 单位与特效
- 寻路网格

地形构建拆分部分（`TerrainTerrainPart1`）的上下文由 `Terrain` 构造期通过 public 字段注入，不再依赖构造函数自赋值，地形着色器与纹理构建流程不变。技能数据 UI 拆分部分（`AbilityDataUIAbilityDataUIPart1`）的字段键名与运行期上下文同样由 `AbilityDataUI` 构造期通过 public 字段注入，不再依赖构造函数自赋值，图标、提示文本与热键解析顺序不变。

README 提到 Light 系统存在内存泄漏，会在较慢的计算机上造成逐渐增加的卡顿——这是已知问题。

## OpenGL 扩展绑定

渲染依赖 OpenGL 3.3 与若干扩展，在 `DesktopLauncher.loadExtensions()` 中绑定到 LWJGL：

- 实例化绘制（`ANGLEInstancedArrays` → `GL31.glDrawElementsInstanced` 等）
- 动态阴影（`DynamicShadowExtension` → `GL32.glFramebufferTexture`）
- 线框（`WireframeExtension` → `GL11.glPolygonMode`）
- 音频扩展（基于 OpenAL）

无对应扩展的显卡/驱动无法运行。

## 着色器

GLSL 代码最初几乎原样复制自上述项目，只做必要修改，因此同一项目内不同功能的 GLSL 版本存在差异。这是历史遗留，不是有意设计。

几何发射器（`GeometryEmitterFuncs.renderEmitter`）按 `int` 类型常量（`EMITTER_PARTICLE2` / `EMITTER_RIBBON` / `EMITTER_SPLAT`）分派缓冲与着色器绑定，不按 Enum 名；该处「整数误套 Enum 模板」导致的 `ClassCastException: Integer cannot be cast to Enum` 已修复，四类发射器的绑定目标与顺序不变。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [使用 MDX 模型查看器](../how-to/use-model-viewer.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [架构总览](architecture.md)
