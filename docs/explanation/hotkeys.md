---
title: 快捷键系统
last_updated: 2026-12-21
status: complete
---

# 快捷键系统

项目实现了**两种快捷键模式**：War3 原生热键（A 攻击、M 移动等）与 QWER 网格布局，通过 ini 的 `InputHotkeyMode` 切换。但**没有用户自定义键位绑定 UI**。

## 一、两种模式的切换

`warsmash.ini:56-59` 有明确注释：

```ini
// Hotkey mode:
//  0: hotkey data from the map editor or game units
//  1: hotkey is forced to use QWER/ASDF/ZXCV grid
InputHotkeyMode=0
```

`WarsmashConstants.java:53,82` 读取该值，默认 `0`（War3 原生热键）。

分发逻辑在 `MeleeUI.java:3999-4024` 的 `keyDown()`：

```java
final String keyString = Input.Keys.toString(keycode);
final char c = keyString.length() == 1 ? keyString.charAt(0) : ' ';
for (int j = 0; j < COMMAND_CARD_HEIGHT; j++) {
    for (int i = 0; i < COMMAND_CARD_WIDTH; i++) {
        boolean match = false;
        switch (WarsmashConstants.INPUT_HOTKEY_MODE) {
        case 0:
            if (this.commandCard[j][i].checkHotkey(c, keycode)) match = true;
            break;
        case 1:
            if (keycode == this.commandCardGridHotkeys[j][i]) match = true;
            break;
        }
        if (match) {
            this.commandCard[j][i].onClick(Input.Buttons.LEFT);
            ...
            return true;
        }
    }
}
```

匹配后直接触发对应命令卡按钮的 `onClick()`——即复用 UI 点击路径，不另写一套命令逻辑。

## 二、模式 0：War3 原生热键

每个命令卡图标持有 `hotkey` 字符（`CommandCardIcon.java:42,87`），来自技能/单位数据：

- `AbilityDataUI.java:40-42` 定义 `Hotkey` / `Unhotkey` / `Researchhotkey` 字段（对应 SLK 的 `ahky`/`auhk`/`arhk`）
- 内置命令（攻击/移动/停止/巡逻等）通过 `createBuiltInIconUI(gameUI, "CmdMove"...)`（`:370-388`）从皮肤数据（`CmdMove`、`CmdAttack` 等键）读 `Hotkey` 字段（`:454-456`）
- 匹配逻辑 `CommandCardIcon.checkHotkey()`（`:194-197`）：大小写不敏感，`0x7E` 映射到 ESC

所以 A=攻击、M=移动这些热键**不是硬编码在 Java 里**，而是从 War3 的皮肤/SLK 数据读取的。地图编辑器改了 `Hotkey` 字段，模式 0 下就会生效——这正好对应 ini 注释里的 "from the map editor or game units"。数据加载链路见 [资源加载管线](asset-pipeline.md)。

## 三、模式 1：QWER 网格

`MeleeUI.java:408-410` 是**硬编码**的 3×4 网格：

```java
public int[][] commandCardGridHotkeys = {
    { Input.Keys.Q, Input.Keys.W, Input.Keys.E, Input.Keys.R },
    { Input.Keys.A, Input.Keys.S, Input.Keys.D, Input.Keys.F },
    { Input.Keys.Z, Input.Keys.X, Input.Keys.C, Input.Keys.V } };
```

按命令卡的二维位置 `[j][i]` 直接取键码，与技能本身的 Hotkey 字段**完全无关**。所以模式 1 下，任何技能都按它所在格子响应 Q/W/E/R 等键——即 LOL 式网格布局。

## 四、是否支持自定义修改

| 层面 | 是否可改 | 方式 |
|---|---|---|
| 选哪种模式 | 可以 | 改 ini 的 `InputHotkeyMode`（0 或 1） |
| 改 QWER 网格的具体键位 | **可以，但要改代码** | 修改 `MeleeUI.java:408-410` 的二维数组后重新编译 |
| 改单个技能的原生热键 | 可以（数据层） | 在地图 Object Editor 或皮肤数据中改 `Hotkey` 字段，模式 0 下生效 |
| 游戏内可视化键位设置 UI | **没有** | 全项目无 keybind/rebind 相关 UI；`optionsButton` 还被 `ENABLE_NOT_YET_IMPLEMENTED_BUTTONS = false` 禁用（`MenuUI.java:1793`） |

补充：`Jass2.java:6026` 有 `.setHotkey(hotkeyString.charAt(0))`，说明 JASS 侧也能动态设置帧的 hotkey（用于 UI 帧），但不涉及命令卡。

## 五、其他相关按键

`MeleeUI.keyDown()` 中还有一些**硬编码**的功能键：

- `TAB` — 切换子编队（`MeleeUI.java:3991-3998`）
- `ESC` — 发送 `EVENT_PLAYER_END_CINEMATIC` 玩家事件（`:3984-3987`）
- 鼠标前进/后退键 — 同样切换子编队（`:4051-4061`）
- `W` 在某处切换地形线框（`MeleeUI.java:3980`）

这些不在 `InputHotkeyMode` 的管理范围内。

## 六、排查：按 B/A 没反应（默认模式变更说明）

曾有玩家反馈：选中人族农民后按 B、A 不能弹出"建造国王祭坛"，但用鼠标点命令卡按钮可以完成。排查结论**不是代码回归**，而是当时的默认 `InputHotkeyMode=1`（QWER 网格）：B 不属于网格键位，A 落在网格 `[1][0]`，模式 1 的分派只看 `keycode == commandCardGridHotkeys[j][i]`，完全不读皮肤表里的 `Hotkey` 字段；鼠标点击走 `CommandCardIcon.touchDown/touchUp`，不经过该分派，所以仍然有效。键盘与鼠标最终都汇合到 `CommandCardIcon.onClick`。

处理方式已落地：`core/assets/warsmash.ini` 的 `InputHotkeyMode` 与 `WarsmashConstants.INPUT_HOTKEY_MODE` 静态初始值改为 `0`，1.27a 资产中 `Units\CommandStrings.txt` 的 `[CmdBuildHuman] Hotkey=B` 因此重新参与判定。实测把 ini 改成 0 后按 A 立即触发原生"攻击"热键（命令卡进入目标选择态），证明原生热键链路完好；完整调用链与字段来源见 [快捷键分发链路源码分析](hotkey-source-analysis.md)。

**使用自定义 ini 时**：`-ini` 指定的文件会覆盖默认值，若那份 ini 仍写着 `InputHotkeyMode=1`，B/A 依旧无效。核对 `WarsmashConstants.loadConstants` 读取的是当前生效 ini 的 `[Emulator]` 段，字段缺失时 `getFieldValue` 返回 `0`（即原生热键）。VM 验证用的 `warsmash-linux.ini` 也已同步设为 `0`。

## 代码索引

| 主题 | 位置 |
|---|---|
| 模式配置 | `warsmash.ini:56-59`、`WarsmashConstants.java:53,82` |
| 按键分发 | `MeleeUI.java:3999-4024` |
| QWER 网格 | `MeleeUI.java:408-410` |
| 原生热键匹配 | `CommandCardIcon.java:194-197` |
| 技能热键字段 | `AbilityDataUI.java:40-42,141-146` |
| 内置命令热键 | `AbilityDataUI.java:370-388,445-456` |

## See also

- Tutorial → [加载测试地图](../getting-started/run-a-map.md)
- How-to → [配置 Emulator 参数](../how-to/configure-emulator.md)
- Reference → [ini 字段大全](../reference/ini-reference.md)
- Explanation → [快捷键分发链路源码分析](hotkey-source-analysis.md)
