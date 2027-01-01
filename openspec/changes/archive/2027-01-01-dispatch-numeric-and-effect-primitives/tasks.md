# Tasks

## 1. 前置只读复核

- [x] 1.1 按总 change 派生契约新建四件套（proposal 引用 Milestone，
  design 含 T2 对照，tasks 沿用 D4 验收链，spec delta 写 `## Purpose`）。
- [x] 1.2 在 VM 上以 1.27a 资产复核 `Amim` / `Aeth` 的
  `mim1` / `Eth1` 语义与 `DataA1` 取值，核对既有形状与台账基线
  255 行 / 109 个 code。

## 2. 接线批次

- [x] 2.1 给 `Amim` 补魔法伤害倍率监听器与成对移除，接 `mim1`。
- [x] 2.2 把 `Aeth` 的 `MORPH_IMMUNE` 条件改为 `and` 接 `Eth1`。
- [x] 2.3 同步两份中文文档（编号只增不重排）。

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

- 本地提交 `a2a7aa3e`（四件套、配置接线与文档），提交时**未推送**；
  VM 全量同步后最小 git 基线（VM 本地提交，不在宿主机历史中），
  VM 工作区干净。
- 前置复核：1.27a `Amim`（Magic Immunity）`mim1(A,魔法伤害因素)`
  `DataA1=0`，`Aeth`（Ghost (Visible)）`Eth1(A,变形免疫)` `bool`
  `DataA1=1`；`reactions.json` 的 `AIdd` 与 `generalPassives.json`
  自身给出伤害修改监听器 / 布尔门控先例。
- 接线：`Amim` 的 `onAddAbility` 追加
  `createDamageTakenModificationListener`（`if(or(MAGIC,SPELLS))`
  then `multiplyDamageTakenMultiplier(getAbilityDataAsFloat A)`）、
  `storeValueLocally(amimMod)` 与 `addDamageTakenModificationListener`；
  `onRemoveAbility` 追加 `removeDamageTakenModificationListener` 配
  `getStoredDamageTakenModificationListenerByKey(amimMod)`。
  `Aeth` 的 `MORPH_IMMUNE` 挂载条件由 `bool(DataB)` 改为
  `and(bool(DataA), bool(DataB))`，`Eth2` 既有口径保留。
  `[取舍]` `and` 组合属本项目可表达口径，不声称与原版逐帧一致。
- 真红真绿：VM 定向 `AbilityDispatchRegistryContractTest`
  `--rerun-tasks` 为 `BUILD SUCCESSFUL in 28s`；真红把
  `generalPassives.json` 唯一
  `"type": "getStoredDamageTakenModificationListenerByKey"` 注入为
  `...X` → `BUILD FAILED in 23s`（`:core:test` failing tests），
  还原后 `--rerun-tasks` `BUILD SUCCESSFUL in 4m 4s`。
- 本机：`check_all.py` 16 checks / 0 issues、
  `openspec validate <change> --strict` valid、
  `validate --all --strict` 124 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 138 passed / 0 failed；
  `test --lite` / `build` / `verify --skip-build` 三步退出码均 0，
  `COVERAGE: changed lines TOTAL 106/109 (97.25%), minimum 80.00%`
  与 `OK: changed-line gate passed`。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变
  （骨架计数 90 不变），`audit-abilities` 仍为
  `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定 52 / 302
  不变；`mim1` / `Eth1` 共 2 条缺口闭合，全量清单由
  255 行 / 109 个 code 收敛到 **253 行 / 107 个 code**，
  diff 仅删除 `generalPassives.json Aeth` / `Amim` 两行，
  `Amim` / `Aeth` 从清单消失。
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
- 剩余边界：表现原语组与 `liq4` / `Ucs2` / `Oeq4` / `Iob5`
  等需新 Java 接缝的语义行按总 change 派生契约登记为后续边界。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，
  未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 派生清单一项为 `2027-01-01-dispatch-damage-effect-primitives`。
