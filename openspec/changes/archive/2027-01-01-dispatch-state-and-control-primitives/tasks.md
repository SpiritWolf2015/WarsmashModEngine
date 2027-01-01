# Tasks

## 1. 前置只读复核

- [x] 1.1 按总 change 派生契约新建四件套（proposal 引用 Milestone，
  design 含 T2 对照，tasks 沿用 D4 验收链，spec delta 写 `## Purpose`）。
- [x] 1.2 在 VM 上以 1.27a 资产复核 `Asta` 的 `Sta1`~`Sta4`
  语义与 `DataA1`~`DataD1` 取值，核对既有形状、
  `SummonedWardsConfigurationTest` 断言与台账基线
  250 行 / 107 个 code。

## 2. 接线批次

- [x] 2.1 把 4-id 共享条目拆成 `['Aeye','Ahwd','ANto']` 与
  `['Asta']`，前者动作不变。
- [x] 2.2 给 `['Asta']` 补 `storeValueLocally(trapLoc)`、
  `createTimedBuff(duration=DataA)` 的 `onExpireActions`
  与 `addStunBuff(duration=DataD)` 范围眩晕，接 `Sta1` / `Sta3` / `Sta4`。
- [x] 2.3 同步 `SummonedWardsConfigurationTest` 的条目数 / id 集合
  与形状断言，同步两份中文文档（编号只增不重排）。

## 3. 集成验收

- [x] 3.1 本机跑 `check_java_format.py --base origin/main` /
  `check_openspec.py` / `check_all.py` /
  `openspec validate <change> --strict` / `validate --all --strict`，
  做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 VM 全量同步、定向单测真红真绿、
  `test --lite` / `build` / `verify --skip-build`、地图冒烟，
  报告实测输出（重负载一律在 VM）。
- [x] 3.3 补齐验收记录，归档并同步主规格，
  回写总 change 派生清单，做本地提交并报告 hash（未推送）。

## 4. 验收记录

### 首批（2027-01-01，本机与 VM 实测）

- 本地提交 `03488058`（四件套、条目拆分、配置接线、单测与文档）、
  `14c33f41`（同步分派注册表契约单测条目数到 175），
  提交时均**未推送**；VM 全量同步后最小 git 基线（VM 本地提交），
  VM 工作区干净。
- 前置复核：1.27a `Asta`（Stasis Trap）`Sta1(A,激活延迟)=10` /
  `Sta2(B,侦察范围)=250` / `Sta3(C,爆炸范围)=400` /
  `Sta4(D,眩晕持续时间)=6`，`UnitID1=otot`、`BuffID1=Bsta`；
  `summonedWards.json` 的 4-id 共享条目按 code 分发拆开。
- 接线：`['Aeye','Ahwd','Asta','ANto']` 拆为
  `['Aeye','Ahwd','ANto']` 与 `['Asta']`（共 3 个条目），
  前者三动作不变。`['Asta']` 以
  `storeValueLocally(trapLoc, getTargetedLocation)`、
  `createTimedBuff(duration=getAbilityDataAsFloat A)` 的
  `onExpireActions` 与 `addBuff(getCastingUnit)` 接 `Sta1`；
  `onExpireActions` 保留既有 `createTimedLifeBuff` /
  `createUnit` / `addBuff`，追加
  `iterateUnitsInRangeOfLocationMatchingCondition(
  location=getStoredLocationByKey(trapLoc),
  range=getAbilityDataAsFloat C)` 配
  `addStunBuff(duration=getAbilityDataAsFloat D)` 接 `Sta3` / `Sta4`。
  `SummonedWardsConfigurationTest` 条目数 2→3、id 集合重排，
  补 `createTimedBuff` / `addStunBuff` / `getStoredLocationByKey` /
  `trapLoc` / 范围迭代 / `dataField A`/`C`/`D` 断言。
  `[取舍]` 到期触发与 `Bsta` 复用属本项目可表达口径，
  `Sta2` 需视野修饰形状登记边界，不声称与原版逐帧一致。
- 真红真绿：首轮因 4-id 条目拆成 2 个，全局配置条目数
  174→175，使 `AbilityDispatchRegistryContractTest` 的
  `assertEquals(174, entries)` 失败（`:core:test` failing tests，
  `BUILD FAILED in 26s`）；按派生契约「台账数值按实测同步」
  提交 `14c33f41` 把断言更新为 175 后复跑：
  VM 定向 `SummonedWardsConfigurationTest` +
  `AbilityDispatchRegistryContractTest` `--rerun-tasks`
  `BUILD SUCCESSFUL in 23s`；真红把 `summonedWards.json` 唯一
  `"type": "addStunBuff"` 注入为 `"type": "addStunBuffX"` →
  `BUILD FAILED in 23s`，还原后 `BUILD SUCCESSFUL in 34s`。
  首轮失败如实记录，不虚构通过结论。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 3 个变更手写 Java 文件无诊断、
  `openspec validate <change> --strict` valid、
  `validate --all --strict` 126 passed / 0 failed（修复复校后）。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 143 passed / 0 failed
  （四件套补齐后复校）；`test --lite` / `build` /
  `verify --skip-build` 三步退出码均 0，
  变更行门 `TOTAL 106/109 (97.25%)` 通过。
  首轮整链曾因派生清单第 5 项的 `.openspec.yaml` 提前同步、
  四件套未齐而报 `validate 142 passed / 1 failed` 与
  `check_all 16 checks, 1 issues`，随 `da9ac36e`
  （补齐复合机制子 change 四件套）同步后复校为 0 issues /
  0 failed，两次实测一并记录。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变
  （骨架计数 90 不变），`audit-abilities` 仍为
  `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定 52 / 302
  不变；`Sta1` / `Sta3` / `Sta4` 共 3 条缺口闭合，
  全量清单由 250 行 / 107 个 code 收敛到
  **247 行 / 107 个 code**，diff 仅把
  `summonedWards.json Asta` 由四行收敛为 `Sta2` 一行。
- 地图加载冒烟：沿用 GraalVM CE 25、
  `native-run-lib/libjawt.so` 临时替换（跑完还原）、`DISPLAY=:0` /
  `XAUTHORITY`、安全文件名地图与绝对路径 ini 口径，
  `play --mode hotspot --window --nolog --ini <临时 ini>
  --loadfile Legends.w3m --wait 180 --steps 8` 命中
  `WarsmashGdxMapScreen - Loaded`，但仍复现既有
  `orderIdString` 空值引发 `JassException` / `NullPointerException`，
  `play` 报 unexpected log marker（退出码 2）；
  属既有 VM / 地图问题，只报实测、不虚构通过结论。
  截图因 X11 工具不可用未捕获，临时 ini、日志与截图均不入库。
- 剩余边界：`Sta2`、表现原语组与 `liq4` / `Ucs2` / `Oeq4` /
  `Iob5` 等需新 Java 接缝的语义行按总 change 派生契约登记为后续边界。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，
  未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 派生清单一项为 `2027-01-01-dispatch-composite-and-summon-primitives`。
