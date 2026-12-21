---
title: 快捷键分发链路源码分析
last_updated: 2026-12-21
status: complete
---

# 快捷键分发链路源码分析

本文沿"一次按键从 LibGDX 到命令卡按钮"的调用链，核对 `InputHotkeyMode` 两种模式的分派、原生热键数据的来源，以及键盘与鼠标两条路径的汇合点。用于解释"选中农民后按 B/A 无反应、鼠标点击按钮正常"这类现象，并与 [快捷键系统](hotkeys.md) 的说明互补：后者讲两种模式的行为，本文讲它们落在哪些类与字段上。

## 一、输入入口

`desktop` 的 `WarsmashGdxMapScreen` 实现 LibGDX `InputProcessor`：

- `WarsmashGdxMapScreen.keyDown(int)`（`core/src/com/etheller/warsmash/WarsmashGdxMapScreen.java:319`）：`Ctrl+B` 切换光标捕获，`Alt+Enter` 切换全屏，其余交给 `this.meleeUI.keyDown(keycode)`，并固定返回 `true`。
- `MeleeUI.keyDown(int)`（`.../viewer5/handlers/w3x/ui/MeleeUI.java:1689`）转 `new MeleeUIMethodsPart5(this, COMMAND_CARD_WIDTH, COMMAND_CARD_HEIGHT).run(keycode)`。
- `MeleeUIMethodsPart5` 是机械拆分类；命令卡常量 `COMMAND_CARD_WIDTH=4`、`COMMAND_CARD_HEIGHT=3`（`MeleeUI.java:222-223`），数组 `CommandCardIcon[3][4]`（`:314`）。`check_java_size.py` 的单方法 200 有效行红线是 `MeleeUI` 被拆成 `MeleeUIMethodsPartN` 这类顶层类的原因。

## 二、模式分派

`MeleeUIMethodsPart5.run()` 先后处理 DEBUG 键、ESC（`EVENT_PLAYER_END_CINEMATIC`）、`userControlEnabled` 短路、TAB 子编队，然后进入 3×4 双重循环：

```java
final String keyString = Input.Keys.toString(keycode);
// MeleeUIKeyDownPart3：单字符取 charAt(0)，否则取空格
for (int j = 0; j < COMMAND_CARD_HEIGHT; j++) {
    for (int i = 0; i < COMMAND_CARD_WIDTH; i++) {
        boolean match = false;
        // 模式 0：commandCard[j][i].checkHotkey(c, keycode)
        // 模式 1：keycode == commandCardGridHotkeys[j][i]
        if (match) {
            commandCard[j][i].onClick(Input.Buttons.LEFT);
            return true;
        }
    }
}
return cameraManager.keyDown(keycode);
```

`c` 由 `MeleeUIKeyDownPart3` 从 `Input.Keys.toString(keycode)` 得出；LibGDX 1.12.1 中 `Keys.toString(Keys.B)` 返回 `"B"`，所以按 B 时 `c='B'`。模式 1 的网格是 `MeleeUI.java:413-415` 硬编码的 `int[][]`：Q/W/E/R、A/S/D/F、Z/X/C/V，与任何技能数据无关；未命中时按键交给 `cameraManager.keyDown(keycode)`。

## 三、原生热键数据的来源（模式 0）

1. **皮肤表**：`GameUI.loadSkin`（`.../parsers/fdf/GameUI.java:124`）把 `UI\war3skins.txt`、`Units\CommandFunc.txt`、`Units\CommandStrings.txt` 读进同一个 `DataTable`，`GameSkin.getSkinsTable()` 经 `GameUI.getSkinData()` 提供查询入口。
2. **字段解析**：`AbilityDataUI` 定义 `ABILITY_HOTKEY_NORMAL="Hotkey"`、`UNIT_HOTKEY="Hotkey"` 等（`.../rendersim/ability/AbilityDataUI.java:42-44,88`）；`createBuiltInIconUI(gameUI, "CmdBuildHuman")` 读 `Hotkey` 字段（`:296,366-375`），`getHotkeyChar()`（`:398`）把字符串转成字符：全数字按整数键码解析（`512` 映射 ESC），多字符取首字符，单字符直接返回。1.27a 资产的 `Units\CommandStrings.txt` 中 `[CmdBuildHuman]` 为 `Hotkey=B`，`[CmdBuild]` 同为 `B`。
3. **图标持有**：`IconUI.getHotkey()`（`.../rendersim/ability/IconUI.java:49`）保存该字符，`OrderButtonUI` 构造时从 `IconUI` 复制（`:100`）。
4. **命令卡填充**：`CommandCardPopulatingAbilityVisitor` 的 `accept(CAbilityHumanBuild)` 调用 `handleBuildMenu`（`:398`）：在主命令卡（`menuBaseOrderId==0` 且非 `multiSelect`）用 `buildUI` 生成"建造"菜单按钮；进入子菜单后遍历 `ability.getStructuresBuilt()`，用各建筑单位的 `IconUI` 生成按钮。`addCommandButton` 最终把 `iconUI.getHotkey()` 传给 `CommandButtonListener.commandButton(...)`。
5. **写入格子**：`MeleeUI.commandButton(...)`（`:1496`）→ `MeleeUIMethodsPart7.run()`（`:219`）做空位定位后调用 `commandCard[y][x].setCommandButtonData(...)`；`CommandCardIcon` 保存 `this.hotkey`（`:87`），比较逻辑在 `checkHotkey`（`:195`）：`c == hotkey || Character.toUpperCase(c) == hotkey || (hotkey == 0x7E && keycode == ESC)`。

## 四、键盘与鼠标的汇合点

`CommandCardIcon.onClick` 是两条路径的共同终点：键盘命中后直接 `onClick(Input.Buttons.LEFT)`；鼠标走 `CommandCardIcon.touchDown/touchUp`（`:185-190`）也落到同一个按钮。因此"鼠标能点、键盘没反应"只可能是**命中判定**问题，而不是命令下发、UI 帧渲染或模拟状态的问题。

## 五、B/A 失效案例的结论

默认 `InputHotkeyMode=1` 时，B 根本不在网格内，A 只对应 `[1][0]`；`MeleeUIMethodsPart5` 在模式 1 下只比较 `keycode` 与 `commandCardGridHotkeys[j][i]`，完全不查 `CommandCardIcon.hotkey`，所以皮肤表里的 `CmdBuildHuman Hotkey=B` 与祭坛按钮的 `Hotkey` 字段都不参与判定。把仓库默认 ini 与 `WarsmashConstants.INPUT_HOTKEY_MODE` 静态初始值改为 `0` 后走 `checkHotkey` 路径；实测把 ini 改成 0 后按 A 立即触发原生"攻击"热键（命令卡进入目标选择态、地图出现蓝色准星），证明原生热键链路本身完好。

注意 `WarsmashConstants.loadConstants` 用 `emulatorConstants.getFieldValue("InputHotkeyMode")` 覆盖静态初始值，字段缺失时 `getFieldValue` 返回 `0`；用 `-ini` 指定自定义 ini（例如 VM 上的 `warsmash-linux.ini`）时，该 ini 的取值才是最终生效值。

## 六、代码索引

| 环节 | 位置 |
|---|---|
| 屏幕输入入口 | `WarsmashGdxMapScreen.java:319` |
| UI 输入入口 | `MeleeUI.java:1689` |
| 模式分派 | `MeleeUIMethodsPart5.java`、`MeleeUIKeyDownPart3.java` |
| 网格键位 | `MeleeUI.java:413-415` |
| 原生热键匹配 | `CommandCardIcon.java:195` |
| 皮肤表装配 | `GameUI.java:124`、`GameSkin.java` |
| 热键字段解析 | `AbilityDataUI.java:42-44,88,296,366-375,398` |
| 命令卡填充 | `CommandCardPopulatingAbilityVisitor.java:340-420,450-520` |
| 格子写入 | `MeleeUI.java:1496`、`MeleeUIMethodsPart7.java:219` |
| 模式常量 | `WarsmashConstants.java:49,80` |

## See also

- Tutorial → [加载测试地图](../getting-started/run-a-map.md)
- How-to → [配置 Emulator 参数](../how-to/configure-emulator.md)
- Reference → [ini 字段大全](../reference/ini-reference.md)
- Explanation → [快捷键系统](hotkeys.md)
