# Tasks

## 1. 前置只读复核

- [x] 1.1 按总 change 派生契约新建四件套（proposal 引用 Milestone，
  design 含 T2 对照，tasks 沿用 D4 验收链，spec delta 写 `## Purpose`）。
- [x] 1.2 在 VM 上以 1.27a 资产复核 `ANin` / `AUin` 的
  `Uin1` 语义与 `DataA1` / `Area1` 取值，核对既有形状与
  `ComplexSummonsConfigurationTest` 断言、台账基线
  247 行 / 107 个 code。

## 2. 接线批次

- [x] 2.1 给 `['ANin','AUin']` 的 `onEndCasting` 追加
  `iterateUnitsInRangeOfLocationMatchingCondition` 与
  `damageTarget(getAbilityDataAsFloat A)`，接两 code 的 `Uin1`。
- [x] 2.2 同步 `ComplexSummonsConfigurationTest` 的形状与
  `dataField A` 断言，同步两份中文文档（编号只增不重排）。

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

- 本地提交 `87fca227`（配置接线、单测断言与文档），
  提交时**未推送**；四件套由 `14c33f41` / `da9ac36e` 先行提交，
  VM 全量同步后最小 git 基线（VM 本地提交），VM 工作区干净。
- 前置复核：1.27a `ANin`（Inferno）/ `AUin`（Dreadlord - Inferno）
  `Uin1(A,伤害)` `DataA1=50`，`Area1=250`、`Rng1=900`、
  `UnitID1=ninf`、`BuffID1=BNin`；两 code 同字母同义，
  可在共享条目内按字母接线。`ANdo`（Pit Lord - Doom）
  `Ndo1(A,每秒伤害)=40` 需持续伤害 tick 形状，登记边界。
- 接线：`complexSummons.json` 的 `['ANin','AUin']` 保留既有
  `createTimedLifeBuff` / `createUnit` / `addBuff` 三动作，
  在 `onEndCasting` 追加
  `iterateUnitsInRangeOfLocationMatchingCondition(
  location=getTargetedLocation, range=getAbilityArea,
  condition=isUnitValidTarget(getMatchingUnit))` 配
  `damageTarget(source=getCastingUnit, target=getEnumUnit,
  damageType=MAGIC, damage=getAbilityDataAsFloat A)`。
  `ComplexSummonsConfigurationTest` 补范围迭代与
  `dataField A` 断言，条目数 9 / id 集合 / `duration`
  断言口径不变。`[取舍]` 落地点范围伤害表达 `Uin1`、
  不引入碰撞延迟与召唤额外数值，不声称与原版逐帧一致。
- 真红真绿：VM 定向 `ComplexSummonsConfigurationTest` +
  `AbilityDispatchRegistryContractTest` `--rerun-tasks` 为
  `BUILD SUCCESSFUL in 1m 7s`；真红把 `complexSummons.json`
  唯一 `"type": "iterateUnitsInRangeOfLocationMatchingCondition"`
  注入为 `...X` → `BUILD FAILED in 1m 2s`（`:core:test`
  failing tests），还原后 `BUILD SUCCESSFUL in 23s`。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 4 个变更手写 Java 文件无诊断、
  `openspec validate <change> --strict` valid、
  `validate --all --strict` 127 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 144 passed / 0 failed；
  `test --lite` / `build` / `verify --skip-build` 三步退出码均 0，
  `COVERAGE: changed lines TOTAL 106/109 (97.25%), minimum 80.00%`
  与 `OK: changed-line gate passed`。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变
  （骨架计数 90 不变），`audit-abilities` 仍为
  `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定 52 / 302
  不变；`ANin` / `AUin` 的 `Uin1` 共 2 条缺口闭合，
  全量清单由 247 行 / 107 个 code 收敛到
  **245 行 / 107 个 code**，diff 仅把两个 code 的
  `Uin1` 行删去、各剩 `Uin3(C,碰撞延迟)`。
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
- 剩余边界：`ANdo Ndo1`、`ANin` / `AUin` 的 `Uin3`、
  表现原语组与 `liq4` / `Ucs2` / `Oeq4` / `Iob5` 等
  需新 Java 接缝的语义行按总 change 派生契约登记为后续边界。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，
  未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 派生清单 5 项全部完成后归档总 change。
