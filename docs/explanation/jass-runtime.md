---
title: JASS 运行时
last_updated: 2026-12-04
status: complete
---

# JASS 运行时

## 两个模块的分工

- `jassparser` — ANTLR 语法 `antlr-src/Jass.g4` 生成的解析器；`com.etheller.interpreter.ast` 下是解释器 AST
- `core/.../parsers/jass/Jass2.java` — 接入点，把解释器绑定到游戏对象

`Jass2.java` 约 10530 行，是项目中最大的单文件之一。

## AST 结构

`jassparser/src/com/etheller/interpreter/ast/` 下按职责分：

| 包 | 职责 |
|---|---|
| `scope/` | 作用域与符号表 |
| `function/` | 函数定义、`JassNativeManager` |
| `type/` | 类型系统 |
| `value/` | 值表示 |
| `expression/` | 表达式 |
| `statement/` | 语句 |
| `struct/` | 结构体 |
| `definition/` | 参数与定义 |
| `execution/` | 执行指令 |
| `debug/` | 调试支持 |

ANTLR 生成配置使用 `-visitor -no-listener`，生成代码在 `build/generated-src`，不要直接编辑。详见 [ANTLR 工作流](../development/antlr-workflow.md)。

## 环境入口

`Jass2` 提供四个入口：

- `loadCommon(...)` — 通用游戏脚本环境
- `loadConfig(...)` — 配置脚本环境
- `loadJUI(...)` — UI 脚本环境（额外注册 framehandle 等 UI 类型）
- `loadAI(...)` — melee AI 脚本环境，复用 `CommonEnvironment` 的 `JassProgram` 与 20 Hz 线程队列，见 [JASS API](../reference/jass-api.md#melee-ai-脚本与-native-覆盖边界)

每个加载流程结束时调用 `checkUnregisteredNatives()`，按名称排序给出一次有界英文诊断，列出声明了但环境未提供实现的 native。

## Native 注册机制

`JassNativeManager` 维护 `nameToNativeCode` 映射：

1. `createNative(name, code)` — Java 侧绑定实现
2. `registerNativeCode(...)` — 脚本声明签名，解析为 `NativeJassFunction` 并通过 `Scope.defineFunction()` 放入全局作用域

当前 `Jass2.java` 中有约 1096 个 `createNative` 调用。完整 API 见 [JASS API](../reference/jass-api.md)。

## 触发器与 CSimulation

JASS 触发器在运行时操作 `CSimulation` 中的对象（`CUnit`、`CPlayer`、`CWidget` 等）。handle 类型通过 `Scope.registerHandleType()` 注册，与 Java 对象建立映射。触发器注册类 native 对 null 句柄返回空事件句柄、不再解引用，避免地图脚本因空单位句柄中断；单位类 native 同样按各自返回类型对 null 句柄提前返回、不再解引用（nothing 返回 `null`、句柄返回空句柄、数值返回零值、布尔返回 `FALSE`），避免空单位句柄触发 `NullPointerException` 中断地图脚本；英雄技能选择类 native（如 `SelectHeroSkill`）同属 nothing 返回类型，按同一形态提前返回；单位归属类 native（如 `SetUnitOwner`）也是 nothing 返回类型，在三个参数取值完成后、调用 `CUnit.setPlayerIndex` 之前按同一形态提前返回 `null`，非 null 路径仍按原顺序设置玩家索引；渲染对等体类 native（如 `SetUnitTimeScale`）在 `War3MapViewer.getRenderPeer` 返回 null 时（渲染对等体尚未建立，与空句柄语义不同）同样按 nothing 语义提前返回 `null`、不再解引用 `RenderUnit.instance`，非 null 路径仍按原顺序设置动画速度；单位飞行高度类 native（如 `SetUnitFlyHeight`）也是 nothing 返回类型，在三个参数取值完成后、调用 `CUnit.setFlyHeight` 之前按同一形态提前返回 `null`，速率参数沿用既有处理，非 null 路径仍按原顺序设置飞行高度；详见 [游戏逻辑层](simulation.md)。

## 已知事项

- `checkUnregisteredNatives()` 只报告缺口，不阻断加载：声明了但环境未提供实现的 native 由 `DefaultNativeFunction` 返回声明类型零值，完整口径见 [JASS API](../reference/jass-api.md#melee-ai-脚本与-native-覆盖边界)。
- `REPORT_SYNTAX_ERRORS = true`。

## See also

- Tutorial → [加载测试地图](../getting-started/run-a-map.md)
- How-to → [配置 DataSources](../how-to/configure-data-sources.md)
- Reference → [JASS API](../reference/jass-api.md)
- Explanation → [游戏逻辑层](simulation.md)
