---
title: JASS 运行时
last_updated: 2026-12-04
status: stub
---

# JASS 运行时

> 占位文档。以下内容为写作提纲。

## 要覆盖的要点

- `jassparser` 模块：`antlr-src/Jass.g4` 生成的解析器；`com.etheller.interpreter.ast` 下作用域、函数、触发器、执行指令
- `core/.../parsers/jass/Jass2.java` 作为接入点
- 触发器如何注册到 `CSimulation`
- 执行模型：指令、作用域、闭包/函数

## 写作注意

- 接口清单见 [JASS API](../reference/jass-api.md)

## See also

- Tutorial → [加载测试地图](../getting-started/run-a-map.md)
- How-to → [配置 DataSources](../how-to/configure-data-sources.md)
- Reference → [JASS API](../reference/jass-api.md)
- Explanation → [游戏逻辑层](simulation.md)
