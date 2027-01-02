# Design

## Context

见 proposal.md 的 Why 与 1.27a FDF / Java 源码锚。

## Goals / Non-Goals

**Goals:** 所有 `PopupMenuFrame`（NameMenu / RaceMenu 等）
展开后可见、可点、宽度与按钮一致；GUI 能完成裁判位 +
2 个令人发狂电脑 + EI 的开局验收。

**Non-Goals:** 不改 FDF 资产文件，不改菜单项列表形状。

## Decisions

### D1 锚点

展开时 `popupMenuFrame.addSetPoint` 两条锚点：
`TOPLEFT -> outer.BOTTOMLEFT` 与 `TOPRIGHT -> outer.BOTTOMRIGHT`
（偏移 0,0）。`AbstractRenderableFrame.addSetPoint` 按
`myPoint` 覆盖，`PopupMenuFrame.innerPositionBounds` 每帧调用
`popupMenuFrame.positionBounds`，因此锚点一加即生效，
无需保存额外 GameUI / Viewport 引用。

### D2 独占文件集合

| 类别 | 文件 |
|---|---|
| 修复 | `core/src/.../parsers/fdf/frames/PopupMenuFrameRunnable1.java` |
| 单测 | `core/test/.../parsers/fdf/frames/PopupMenuFrameRunnable1ContractTest.java`（新增） |

### D3 验收链

沿用里程碑 D4，额外做 VM GUI 双发狂电脑开局实测。

## Risks / Trade-offs

- `MenuFrame.positionBounds` 会按菜单项数设置高度；
  若菜单向下超出窗口，仍可通过锚点方向调整，本次实测核对。
