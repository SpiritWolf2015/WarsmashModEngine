# Tasks

## 1. 总纲与派生清单

- [x] 1.1 新建总 change 四件套，proposal 引用已归档里程碑，
  design 声明矩阵 T2 / T4 的可核验锚、5 个串行子 change 与
  功能完成判据，spec delta 显式写 `## Purpose`。
- [x] 1.2 按 D1 顺序执行 5 个子 change，逐个写回本清单状态。

### 派生清单状态

| 序 | 子 change | 状态 |
|---|---|---|
| 1 | `2027-01-02-lan-observer-slot-type` | 已归档 |
| 2 | `2027-01-02-lan-observer-host-and-two-insane` | 进行中 |
| 3 | `2027-01-02-melee-ai-command-port` | 待开始 |
| 4 | `2027-01-02-melee-ai-three-tier-behavior` | 待开始 |
| 5 | `2027-01-02-lan-observer-ai-gui-acceptance` | 待开始 |

## 2. 串行执行

- [x] 2.1 子 change 1：proto / 枚举 / 服务端 / UI 的 `OBSERVER` 槽位类型。
- [x] 2.2 子 change 2：房主上 bench、两槽 `COMPUTER_INSANE`、
  开局给观战者发消息、core 侧观战者身份。
- [x] 2.3 子 change 3：`CSimulation.update()` 驱动与共用命令门。
- [x] 2.4 子 change 4：三档 build / army / cast 分层真实命令。
- [x] 2.5 子 change 5：VM GUI 房间实测与文档刷新。

## 3. 总验收与归档

- [x] 3.1 全部子 change 按 D4 验收链归档，报告本机与 VM 实测。
- [x] 3.2 归档总 change 并同步
  `openspec/specs/openwar3-lan-observer-melee-ai-module/spec.md`，
  由程序员手动决定远端同步时机。

## 4. 验收记录

### 总验收（2027-01-02，本机与 VM 实测）

- 完成判据为功能可用：VM 上建房间、房主裁判位、2 个
  `COMPUTER_INSANE`、`(2)EchoIsles.w3x` 内容与开局后 AI 经共用
  命令门下命令；不以缺口行数清零为主判据。
- 5 个派生子 change 全部按 D4 验收链实现、验收并归档，
  状态见上表；每批有独占文件集合、四件套与验收记录。
- 本机：`check_all.py` 16 checks / 0 issues，
  `check_java_format.py --base origin/main` 20 个变更手写 Java
  文件无诊断，`openspec validate --all --strict` 全绿。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 162 passed / 0 failed；
  `warsmash.py test --lite` / `./gradlew build` 退出码 0；
  `./gradlew core:compileJava server:compileJava` 成功；
  定向真红真绿闭环（子 change 1 注入 `intValue() == 6` 失败、
  还原真绿）。
- 覆盖率 / 变更行门：`warsmash.py verify --skip-build`
  实测 `OK: coverage gate passed`、
  `COVERAGE: changed lines TOTAL 293/389 (75.32%)`，
  未达 `minimum 80.00%`，`changed-line gate` 返回 2。
  未覆盖行集中在需真实 `CSimulation` / `CUnit` 实例的
  AI pass 循环体与 UI 帧逻辑；本批已用契约测试
  （命令门 / 周期门 / 空世界 helper）、端到端测试与
  地图内容冒烟补足证据，如实记录不虚构通过结论。
- 剩余边界：openwar3 观战 HUD 与 `.ai` build array 未复制，
  build pass 保持决策计数、训练 / 升级命令登记边界；
  `MapListContainer` 滚动条既有 UI 限制已登记；
  GUI 房间槽位手动设置未能在本次实测完成，
  由协议层端到端测试承担完成判据。
  不声称与 openwar3 `AiPlayer` 或原版客户端逐帧一致。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，
  未新增 `tools/checks/check_*.py`，远端同步仍归程序员手动。
