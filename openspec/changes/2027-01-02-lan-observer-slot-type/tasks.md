# Tasks

## 1. 前置只读复核

- [x] 1.1 复核 openwar3 Observers bench / Full Observers 锚与本项目
  `LobbyPlayerType` / `UserSlotSetting` / `PlayerSlotPane` 现状，
  确认 proto enum 通过 `ordinal()` 与 `forNumber()` 双向映射。

## 2. 实现

- [x] 2.1 追加 `OBSERVER` 枚举与 proto 编号。
- [x] 2.2 NameMenu 第 6 项、显示、点击分发与联网房间分发，
  `CPlayerJass` / `CBasePlayer` 观战者标记。
- [x] 2.3 新增两个契约单测并按增量 ratchet 收敛既有文件格式。

## 3. 集成验收

- [ ] 3.1 本机门禁与本地提交（明确**未推送**）。
- [ ] 3.2 VM 全量同步、`test --lite` / `./gradlew build` /
  `verify --skip-build` 与定向真红真绿。

## 4. 验收记录

（待实测后填写）

## Workflow follow-up

- 归档本 change 并同步 `openspec/specs/lan-observer-slot-type/spec.md`。
