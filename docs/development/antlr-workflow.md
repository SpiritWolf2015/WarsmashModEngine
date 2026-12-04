---
title: ANTLR 工作流
last_updated: 2026-12-04
status: complete
---

# ANTLR 工作流

## 语法文件

| 模块 | 语法 | 输出 |
|---|---|---|
| `fdfparser` | `antlr-src/FDF.g4` | FDF UI 定义解析器，`com.etheller.warsmash.parsers.fdf.datamodel` |
| `jassparser` | `antlr-src/Jass.g4` | JASS 解析器，`com.etheller.interpreter.ast` |

## 生成配置

两个模块的 `build.gradle` 都配置了：

```gradle
generateGrammarSource {
    maxHeapSize = "64m"
    arguments += ["-visitor", "-no-listener"]
    outputDirectory = file("build/generated-src/com/etheller/warsmash/<模块>")
}
```

即 **visitor 模式，不生成 listener**。生成代码在 `build/generated-src`，已加入主源码集。

## 修改语法后

1. 编辑 `antlr-src/*.g4`
2. Gradle 自动重新生成解析代码
3. `./gradlew build` 验证编译
4. **不要直接编辑 `build/generated-src` 下的文件** — 下次生成会覆盖

## IDE 差异

- **IntelliJ / Gradle**：自动采用上述配置，无需额外操作
- **Eclipse**：ANTLR 4 IDE 插件的设置不会持久保存，每次打开都需手动配置：
  1. `Window > Preferences > ANTLR 4 > Tools`，展开 `Options`
  2. 取消勾选 `Generate a parse tree listener (-listener)`
  3. 勾选 `Generate parse tree visitors (-visitor)`
  4. `Directory` 设为 `./build/generated-src`
  5. 若静默失败，下载 ANTLR 4.7 JAR 替代默认的 4.4
  6. 修改 `antlr-src` 下的文件（加删空格再保存）触发重新生成
  7. 必要时先删除 `build/generated-src` 内容

## 相关设计

- FDF 解析链路见 [FDF UI 系统](../explanation/ui-fdf.md)
- JASS AST 见 [JASS 运行时](../explanation/jass-runtime.md)

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [使用 MDX 模型查看器](../how-to/use-model-viewer.md)
- Reference → [模块职责](../reference/modules.md)
- Explanation → [FDF UI 系统](../explanation/ui-fdf.md)
