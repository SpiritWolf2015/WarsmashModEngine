# Design

## Context

见 proposal.md 的 Why 与总 change design 的完成判据。

## Decisions

### D1 完成判据

以「功能可用」为准：协议层端到端 `OBSERVER` + 2 x
`COMPUTER_INSANE` + 观战者开局消息，AI 经共用命令门下
attack / move / 施法命令，地图内容冒烟正常渲染。
不以缺口行数清零为主判据。

### D2 既有 UI 限制

`MapListContainer` 只列 `dataSource.getListfile()` 中无 `/` 路径的
`.w3x`/`.w3m`，且 `ListBoxFrame` 的滚动条箭头 / 滑块在
LibGDX 输入链路上对 `xdotool` 点击不响应（`ListBoxFrame.touchUp`
误调 `scrollBarFrame.touchDown`），因此 GUI 未能在地图列表
滚到 `(2)EchoIsles.w3x`。本批不改该既有 UI，
以内容副本冒烟与协议层端到端测试补足证据。

### D3 参考项目对照（矩阵 T2 / T4）

见总 change design 的对照表；本批只做验收与结论刷新。

### D4 验收链

沿用里程碑 D4，覆盖率与变更行门如实报实测。

## Risks / Trade-offs

- GUI 房间槽位手动设置未能在本次实测完成，
  不虚构通过结论；完成判据由端到端测试与地图冒烟承担。
