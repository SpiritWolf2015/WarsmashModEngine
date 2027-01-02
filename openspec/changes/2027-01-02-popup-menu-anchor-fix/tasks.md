# Tasks

## 1. 前置取证

- [x] 1.1 复核 `PlayerSlot.fdf` / `StandardTemplates.fdf` 无菜单锚点，
  `AbstractRenderableFrame.positionBounds` 无锚点分支与
  `PopupMenuFrameRunnable1` 只切 visible 的根因。

## 2. 修复

- [ ] 2.1 展开时锚定菜单到底部两角并重算边界。
- [ ] 2.2 新增契约单测覆盖锚点 / 可见性 / 重复展开。

## 3. 集成验收

- [ ] 3.1 本机门禁与本地提交（明确**未推送**）。
- [ ] 3.2 VM 同步、定向真红真绿、完整验收链。
- [ ] 3.3 VM GUI 重跑：房主裁判位 + 2 个令人发狂电脑 + EI 开局。

## 4. 验收记录

（待实测后填写）

## Workflow follow-up

- 归档并同步 `openspec/specs/popup-menu-anchor-fix/spec.md`。
