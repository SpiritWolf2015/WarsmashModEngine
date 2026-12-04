---
title: FDF UI 系统
last_updated: 2026-12-04
status: complete
---

# FDF UI 系统

## 链路

```
FDF 文件
  └─ fdfparser (ANTLR FDF.g4) → FrameDefinition
       └─ GameUI.java 构建帧层次
            └─ 渲染到屏幕 / 响应事件
```

`fdfparser` 模块用 ANTLR 语法 `antlr-src/FDF.g4` 生成解析器，数据模型在 `com.etheller.warsmash.parsers.fdf.datamodel`。

## GameUI

`core/.../parsers/fdf/GameUI.java` 负责：

- 读取 FDF 定义
- 构建并渲染帧层次（frame hierarchy）
- 处理 UI 事件

`WarsmashGdxMapScreen` 把 `GameUI` 与渲染循环、JASS 运行时粘合在一起。

## 资源位置

- `core/assets/UI` — 仓库内的 UI 定义
- 根目录 `resources/UI`、`resources/Scripts` — 补丁无关的自定义界面定义与脚本
- 这些资源通过虚拟文件系统注入，因此 `resources` 文件夹是每个 ini 配置的必需项

## FDF 测试入口

`.toc` 文件（FDF 测试定义）会让 `DesktopLauncher` 进入 `WarsmashGdxFDFTestRenderScreen`，绕过地图加载直接渲染 UI：

```bash
./gradlew desktop:runGame -Pargs="-loadfile MyTest.toc -window"
```

## ANTLR 注意事项

生成参数 `-visitor -no-listener`，生成代码在 `build/generated-src`，不要直接编辑。Eclipse 的 ANTLR 插件设置不会持久保存，需按 README 手动切换为 visitor 模式；IntelliJ/Gradle 自动处理。详见 [ANTLR 工作流](../development/antlr-workflow.md)。

## See also

- Tutorial → [加载测试地图](../getting-started/run-a-map.md)
- How-to → [使用 MDX 模型查看器](../how-to/use-model-viewer.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [架构总览](architecture.md)
