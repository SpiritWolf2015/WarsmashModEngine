# Tasks

## 1. 总纲与派生清单

- [x] 1.1 新建总 change 四件套，proposal 引用已归档里程碑，
  design 声明矩阵 T2 / T4 的可核验锚、5 个串行子 change 与
  功能完成判据，spec delta 显式写 `## Purpose`。
- [ ] 1.2 按 D1 顺序执行 5 个子 change，逐个写回本清单状态。

### 派生清单状态

| 序 | 子 change | 状态 |
|---|---|---|
| 1 | `2027-01-02-lan-observer-slot-type` | 进行中 |
| 2 | `2027-01-02-lan-observer-host-and-two-insane` | 待开始 |
| 3 | `2027-01-02-melee-ai-command-port` | 待开始 |
| 4 | `2027-01-02-melee-ai-three-tier-behavior` | 待开始 |
| 5 | `2027-01-02-lan-observer-ai-gui-acceptance` | 待开始 |

## 2. 串行执行

- [ ] 2.1 子 change 1：proto / 枚举 / 服务端 / UI 的 `OBSERVER` 槽位类型。
- [ ] 2.2 子 change 2：房主上 bench、两槽 `COMPUTER_INSANE`、
  开局给观战者发消息、core 侧观战者身份。
- [ ] 2.3 子 change 3：`CSimulation.update()` 驱动与共用命令门。
- [ ] 2.4 子 change 4：三档 build / army / cast 分层真实命令。
- [ ] 2.5 子 change 5：VM GUI 房间实测与文档刷新。

## 3. 总验收与归档

- [ ] 3.1 全部子 change 按 D4 验收链归档，报告本机与 VM 实测。
- [ ] 3.2 归档总 change 并同步
  `openspec/specs/openwar3-lan-observer-melee-ai-module/spec.md`，
  由程序员手动决定远端同步时机。

## 4. 验收记录

（待全部子 change 完成后填写）
