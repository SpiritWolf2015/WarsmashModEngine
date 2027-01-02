# Proposal

## Why

2027-01-02 的 VM 局域网建房间 GUI 实测已成功建 `AITEST`、
选 `(2)EchoIsles.w3x`（EI）、把一槽设为「电脑（令人发狂的）」，
但房主槽裁判位与第二个发狂电脑无法通过 GUI 点出：
`NameMenu` 的弹出菜单不可见。

取证 1.27a `UI\FrameDef\Glue\PlayerSlot.fdf:65-74` 与
`StandardTemplates.fdf:903-914`：`NamePopupMenuMenu`
继承 `StandardPopupMenuMenuTemplate`，两者均**没有 SetPoint 锚点**。
本项目 `AbstractRenderableFrame.positionBounds:301-304` 在无锚点时
把菜单放到父帧左下角且不设宽度，`PopupMenuFrameRunnable1.run()`
又只切换 `visible`，从未给菜单设置锚点 → 菜单宽度 0、
渲染在无效位置，菜单项无法看到或点击。

## What Changes

- `PopupMenuFrameRunnable1.run()` 展开菜单时把 `popupMenuFrame`
  的 `TOPLEFT` / `TOPRIGHT` 锚到 `PopupMenuFrame` 的
  `BOTTOMLEFT` / `BOTTOMRIGHT`，使菜单在按钮下方展开并继承宽度；
  关闭时只隐藏，不清除锚点（`addSetPoint` 按 FramePoint 覆盖，
  不累积）。
- 新增 `PopupMenuFrameRunnable1ContractTest` 覆盖菜单锚点、
  可见性切换与重复展开不累积锚点。
- 在 VM 重跑局域网建房间：房主裁判位、2 个令人发狂电脑、
  地图 EI、开局并截图 / CommandLog 实证。
- 按里程碑 D4 验收链验收归档同步主规格。

## Capabilities

### New Capabilities

- `popup-menu-anchor-fix`: 弹出菜单展开锚点、边界与可见性
  切换的可复算契约与 GUI 实证。

### Modified Capabilities

<!-- 无。 -->

## Impact

- 只改 `fdfparser` 层的弹出菜单 Runnable，不改 FDF 资产、
  不改协议 / 槽位枚举 / 20 Hz 锁步 / 渲染线程状态所有权。
- 不改门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行；
  远端同步仍归程序员手动。
