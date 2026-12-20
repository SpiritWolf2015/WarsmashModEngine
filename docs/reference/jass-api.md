---
title: JASS API
last_updated: 2026-12-04
status: complete
---

# JASS API

JASS 运行时向地图脚本暴露的接口参考。本页说明 API 的来源与查询方式；完整函数清单应从源码生成，避免文档与实现脱节。

## API 从哪里来

两条路径：

1. **脚本声明**：地图自带的 `common.j` / `blizzard.j` 通过 `JassNativeManager.registerNativeCode()` 注册签名。
2. **Java 实现**：`core/src/com/etheller/warsmash/parsers/jass/Jass2.java` 通过 `JassNativeManager.createNative(name, code)` 绑定实现。

`JassNativeManager` 位于 `jassparser/src/com/etheller/interpreter/ast/function/JassNativeManager.java`。`checkUnregisteredNatives()` 按名称排序给出一次有界英文诊断，列出声明了但环境未提供实现的 native；这些条目由 `DefaultNativeFunction` 返回声明类型的零值，不阻断脚本加载。

当前 `Jass2.java` 中约有 **1096** 处 `createNative(...)` 调用，这是 API 事实上的 authoritative 清单。

## 三个环境入口

| 方法 | 用途 |
|---|---|
| `Jass2.loadCommon(...)` | 加载通用游戏脚本环境 |
| `Jass2.loadConfig(...)` | 加载配置脚本环境 |
| `Jass2.loadJUI(...)` | 加载 UI 脚本环境（额外注册 `framehandle`、`framepointtype`、`trigger` 等 handle 类型） |

每个 `load*` 结尾都会调用 `checkUnregisteredNatives()`。

## 类型系统

类型通过 `Scope.registerHandleType("name")` 注册。`CommonEnvironment` 中注册了大量 War3 原生类型，例如：

```
handle, agent, event, player, widget, unit, destructable, item, ability, buff,
force, group, trigger, triggercondition, triggeraction, timer, location, region,
rect, boolexpr, sound, conditionfunc, filterfunc, unitpool, itempool, race,
alliancetype, racepreference, gamestate, igamestate, fgamestate, playerstate,
playerscore, playergameresult, unitstate, aidifficulty, eventid, gameevent,
playerevent, playerunitevent, ...
```

`JUIEnvironment` 另注册 `framehandle`、`framepointtype` 等 UI 相关类型。

## 函数示例

从 `Jass2.java` 的实际注册中摘取：

```
LogError
ConvertFramePointType
CreateRootFrame
LoadTOCFile
CreateSimpleFrame
CreateFrame
GetFrameByName
FrameSetAnchor
FrameSetAbsPoint
FrameSetPoint
```

## 如何生成完整清单

不要手写维护函数表。从源码提取：

```bash
grep -oE 'createNative\("[^"]+"' core/src/com/etheller/warsmash/parsers/jass/Jass2.java \
  | sed 's/createNative("//' | sort -u
```

建议将输出提交为 `docs/reference/generated/jass-native-functions.md`，并在 CI 中校验它与源码一致。

## 与游戏逻辑的连接

JASS 触发器通过 `Jass2` 接入 `CSimulation`。`JassNativeManager.registerNativeCode()` 把脚本声明解析为 `NativeJassFunction`，再由 `Scope.defineFunction()` 放入全局作用域。

详见 [JASS 运行时](../explanation/jass-runtime.md) 与 [游戏逻辑层](../explanation/simulation.md)。

## melee AI 脚本与 native 覆盖边界

melee AI 脚本不并入 `WarsmashConstants.JASS_FILE_LIST`，而是由独立的 `WarsmashConstants.AI_FILE_LIST`（默认 `Scripts\common.ai`）供 `Jass2.loadAI(...)` 解析。`Jass2.resolveAIScriptPath(...)` 沿用现有路径与基名回退口径；脚本缺失时给出英文诊断且不阻断进入对局。

`Jass2.loadAI(...)` 复用 `CommonEnvironment` 的 `JassProgram` 与 `GlobalScope`，因此 AI 线程由 `CSimulation` 的 20 Hz `runThreads()` 链驱动，随机源仍是 `simulation.getSeededRandom()`。`JassAIEnvironment` 在该程序上注册 `StartThread` 与 `Sleep`，`CommonEnvironment` 注册启动链路直接依赖的 `StartMeleeAI`、`StartCampaignAI`、`GetAIDifficulty`。`common.j` 的 "Computer AI interface" 段中 `CommandAI`、`PauseCompAI` 仍由 `DefaultNativeFunction` 兜底。

`common.ai` 自身声明的 native 数量远大于本环境提供的实现，其余条目同样由 `DefaultNativeFunction` 返回零值，并出现在 `Declared natives without implementation in this environment` 诊断里。电脑槽位（`CMapControl.COMPUTER` 且 `CPlayerSlotState.PLAYING`）按 `AIDifficulty` 排队 `InitAI` 线程，USER 槽位不排队；1.27a 的 `common.ai` 没有 `main` 入口，装配时给出 `Optional initialization thread not declared: ai_main` 英文诊断而不阻断。

因此本环境交付的是"AI 脚本加载、装配与确定性线程执行链"，**不等于** AI 决策行为与 War3 原版等价；补齐 race/campaign 脚本与查询、动作类 native 属于后续工作。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [配置 DataSources](../how-to/configure-data-sources.md)
- Reference → [模块职责](modules.md)
- Explanation → [JASS 运行时](../explanation/jass-runtime.md)
