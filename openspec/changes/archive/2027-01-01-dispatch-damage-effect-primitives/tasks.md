# Tasks

## 1. 前置只读复核

- [x] 1.1 按总 change 派生契约新建四件套（proposal 引用 Milestone，
  design 含 T2 对照，tasks 沿用 D4 验收链，spec delta 写 `## Purpose`）。
- [x] 1.2 在 VM 上以 1.27a 资产复核 `Amfl` 的 `mfl1`~`mfl6`
  语义与 `DataA1`~`DataF1` 取值，核对既有形状、
  `ChannelAbilitiesConfigurationTest` 断言与台账基线
  253 行 / 107 个 code。

## 2. 接线批次

- [x] 2.1 把 `Amfl` 的 `delaySeconds` 换成 `getAbilityDataAsFloat E`
  接 `mfl5`，并把 `damageTarget` 改为 `isUnitHero` 分支的
  `fMin` 上限形式接 `mfl3` / `mfl4`。
- [x] 2.2 同步 `ChannelAbilitiesConfigurationTest` 的 `damage`
  断言口径与形状断言。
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

- 本地提交 `a5da8815`（四件套、配置接线、单测与文档），
  提交时**未推送**；VM 全量同步后最小 git 基线（VM 本地提交），
  VM 工作区干净。
- 前置复核：1.27a `Amfl`（Mana Flare）`mfl3(C,单位-最大伤害)=90` /
  `mfl4(D,英雄-最大伤害)=50` / `mfl5(E,伤害魔法施放时间间隔)=12`，
  `DataA1=3`（`mfl1`，既有配置已用）、`Area1=750`、`Dur1=30`。
  `fMin` / `isUnitHero` / `getAbilityDataAsFloat` / `periodicExecute`
  均已注册；`soul-burn-stat-buff-wiring` 给出 `delaySeconds`
  换成数据回调先例。
- 接线：`Amfl` 的 `delaySeconds` 由 `getAbilityCastTime` 换成
  `getAbilityDataAsFloat E`（`mfl5`）；`iterationActions` 的单个
  `damageTarget` 改为 `if(isUnitHero(getEnumUnit))` 分支，
  英雄分支 `damage=fMin(DataA, DataD)`（`mfl4`）、
  单位分支 `damage=fMin(DataA, DataC)`（`mfl3`），
  伤害源 / 目标 / 类型不变。`ChannelAbilitiesConfigurationTest`
  补 `fMin` / `isUnitHero` / `dataField C` / `D` / `E` 断言，
  并把 `damage` 断言放宽为 `getAbilityDataAsFloat` 或 `fMin`。
  `[取舍]` `fMin` 把上限夹到既有 `mfl1` 伤害值上，
  `mfl2` / `mfl6` 登记边界，不声称与原版逐帧一致。
- 真红真绿：VM 定向 `ChannelAbilitiesConfigurationTest` +
  `AbilityDispatchRegistryContractTest` `--rerun-tasks` 为
  `BUILD SUCCESSFUL in 3m 2s`；真红把 `channelAbilities.json`
  唯一 `"type": "isUnitHero"` 注入为 `"type": "isUnitHeroX"` →
  `BUILD FAILED in 1m 55s`（`:core:test` failing tests），
  还原后 `--rerun-tasks` `BUILD SUCCESSFUL in 23s`。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 2 个变更手写 Java 文件无诊断、
  `openspec validate <change> --strict` valid、
  `validate --all --strict` 125 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 140 passed / 0 failed；
  `test --lite` / `build` / `verify --skip-build` 三步退出码均 0，
  `COVERAGE: changed lines TOTAL 106/109 (97.25%), minimum 80.00%`
  与 `OK: changed-line gate passed`。
- 台账与进度尺：三分台账 `112 / 212 / 90 = 414` 不变
  （骨架计数 90 不变），`audit-abilities` 仍为
  `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；表现绑定 52 / 302
  不变；`mfl5` / `mfl3` / `mfl4` 共 3 条缺口闭合，
  全量清单由 253 行 / 107 个 code 收敛到 **250 行 / 107 个 code**，
  diff 仅把 `channelAbilities.json Amfl` 由五行收敛为
  `mfl2` / `mfl6` 两行。
- 地图加载冒烟：沿用 GraalVM CE 25、
  `native-run-lib/libjawt.so` 临时替换（跑完还原）、`DISPLAY=:0` /
  `XAUTHORITY`、安全文件名地图与绝对路径 ini 口径，
  `play --mode hotspot --window --nolog --ini <临时 ini>
  --loadfile Legends.w3m --wait 180 --steps 8` 命中
  `WarsmashGdxMapScreen - Loaded`，且本次
  `OK: playtest log assertions passed`（`PLAY_EXIT=0`），
  未出现既有 `orderIdString` 异常；截图因无 X11 自动化工具
  未捕获脚本化输入，日志与截图不入库，只报实测、
  不虚构通过结论。
- 剩余边界：`mfl2` / `mfl6`、表现原语组与 `liq4` / `Ucs2` /
  `Oeq4` / `Iob5` 等需新 Java 接缝的语义行按总 change 派生契约
  登记为后续边界。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，
  未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 派生清单一项为 `2027-01-01-dispatch-state-and-control-primitives`。
