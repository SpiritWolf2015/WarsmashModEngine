# Proposal

## Why

HotSpot 与 helper-free native 双路径启动都在 `BattleNetUI.<init>`（由 `MenuUIMainPart1.java:331` 调用）因 `getFrameByName("ChangeEmailPanel", 0)` 返回 null 后直接 `setVisible(false)` 抛出 `NullPointerException`：仓库 FDF/TOC 与外部 1.27a 资产均未提供 `ChangeEmailPanel` / `ChangePasswordPanel` / `PasswordRecoveryPanel` / `EmailBindPanel` 这些战网自定义面板。该存量缺陷如今是 `graalvm-native-image` 2.1 首版 spike 的「能出声、能加载 `.w3x`」与 5.3 代表性对局 / PGO 验收的最后阻断项，需按「下游存量问题各自另起变更」口径单独修复。

## What Changes

- 在 `BattleNetUI` 构造期对未定义面板的空值做防御处理：仅当 `getFrameByName` 返回非 null 时设置初始可见性，缺失面板不再中断菜单构建。
- 不改 `GameUI.getFrameByName` / `createFrame` 的返回语义，不改 FDF/TOC 解析、帧控制类、`MenuUI.java` 与任何 FDF/资产文件。
- 不改方法、字段或类签名，不新增类型；修复保持可热更 Java 25 语法子集与 H1/H2/H3/H4、2000/200 有效行红线，并在同一原子步内收敛该文件的 `check_java_format.py` 增量诊断。
- **BREAKING**：无。仅解除异常中断，已有帧的行为不变。

## Capabilities

### New Capabilities

- `battlenet-ui-panel-initialization`: 战网 UI 构造期对 FDF 未定义面板的容错初始化契约，覆盖 HotSpot 与 native 双路径的菜单启动不中断。

### Modified Capabilities

- 无。`fdf-frame-inflation` 只约束 `GameUI.inflate` 的返回传播，本变更不改其 requirement。

## Impact

- 源码：仅 `core/src/com/etheller/warsmash/viewer5/handlers/w3x/ui/menu/BattleNetUI.java`；不触及 `CSimulation`、技能、行为、战斗、投射物、寻路、JASS 触发器，**不触及模拟逻辑与 20 Hz 锁步确定性**，随机数、渲染线程状态所有权与网络线程回交方式均不变。
- 资产：不改 War3 资产版本范围，仍支持 1.22–1.32.10（不引入 1.33+ 模型、不引入 Lua）；ini 路径仍用正斜杠。
- 构建与门禁：不改 `desktop/build.gradle`、根 `build.gradle`、CI、`openspec/config.yaml`、15 项既有门禁脚本与 CI 检查步骤；native 可达性元数据无需新增条目。
- 验收：修复后以本机 1.27a 资产 + 临时 ini 复现 HotSpot 与 native 双路径菜单启动，检查 `WarsmashGdxMenuScreen - Loaded` 之后不再出现 `BattleNetUI.<init>` NPE，并回到 `graalvm-native-image` 继续 2.1 冒烟与 5.3 PGO 验收；按既有口径，`desktop:runtime`（jlink）仍是默认产物，是否切回 native 属后续编排层决策。
