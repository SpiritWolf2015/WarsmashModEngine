# Tasks

## 1. 前置只读复核

- [x] 1.1 按总 change 派生契约新建本 change 四件套：proposal 引用
  `Milestone: 2027-01-01-openwar3-ability-dispatch-module`，design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [x] 1.2 只读复算 33 文件 / 174 条目 / 302 个去重 id、
  `audit-abilities` 口径、三分台账与表现绑定计数，
  核对 `CAbilityData.getAbilityType` 的 `readSLKTag("code")` 分派键
  与 `AbilityBuilderGsonBuilder` 的形状注册形态。

## 2. 实现

- [x] 2.1 新增 `AbilityDispatchRegistryContractTest`，覆盖全量配置解析、
  id 不重复、代表性通用原语注册与分派入口按 base `code` 查表。
- [x] 2.2 同步 `docs/explanation/ability-registration.md` 与
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`，
  保持四向 See also 与链接有效。

## 3. 集成验收

- [x] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2027-01-01-dispatch-registry-entry --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 VM 全量同步、定向单测真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`、
  地图冒烟，报告实测输出（重负载一律在 VM）。
- [x] 3.3 补齐验收记录，归档本 change 并同步主规格，
  回写总 change 派生清单状态，做本地提交并报告 hash（未推送）。

## 4. 验收记录

### 首批（2027-01-01，本机与 VM 实测）

- 本地提交 `9d1506d2`（四件套、契约单测与文档）、
  `830efa04`（修复 for 循环语法）、`82bc0eab`（修正 `ABCondition` 导入），
  提交时均**未推送**；VM 全量同步后最小 git 基线（VM 本地提交，
  不在宿主机历史中），VM 工作区干净。
- 前置复核：33 文件 / 174 条目 / 302 个去重 id、无重复 id；
  `audit-abilities` 仍为 `hardcoded=113 behavior_ids=305
  jass_ids=11 union=417`、`STATUS done=113 alias=304 partial=0 todo=0`；
  三分台账 `112 + 205 + 97 = 414`、骨架计数 90、
  表现绑定 52 / 302 不变；`CAbilityData.getAbilityType` 第 377 行
  取 `readSLKTag("code")`、第 378 行查 `codeToAbilityTypeDefinition`。
- 契约单测：`AbilityDispatchRegistryContractTest` 遍历
  `assets/abilityBehaviors/*.json` 经 `AbilityBuilderGsonBuilder.create()`
  解析，断言 33 / 174 / 302 与无重复 id；把代表性形状解析为
  `ABAction`（`createTimedTickingBuff`、
  `iterateUnitsInRangeOfLocationMatchingCondition`）、
  `ABFloatCallback`（`getAbilityDataAsFloat`）、
  `ABCondition`（`isUnitValidTarget`）并断言具体类型；
  静态断言 `CAbilityData.java` 含 `readSLKTag("code")` 与
  `codeToAbilityTypeDefinition.get(code)`。
- 真红真绿：VM 定向 `--rerun-tasks` 为 `BUILD SUCCESSFUL in 32s`；
  真红把测试文件首个 `\"type\":\"createTimedTickingBuff\"` 注入为
  `\"type\":\"createTimedTickingBuffX\"` →
  `BUILD FAILED in 5m 44s`（`:core:test` failing tests），
  从 VM 备份还原后 `--rerun-tasks` `BUILD SUCCESSFUL in 26s`。
  前两轮因新测试文件的 for 循环语法与 `ABCondition` 导入导致
  `:core:compileTestJava` 失败，已按上述两个修复提交收敛后重跑通过，
  两次失败如实记录、不虚构通过结论。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 1 个变更手写 Java 文件无诊断、
  `openspec validate <change> --strict` valid、
  `validate --all --strict` 123 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 136 passed / 0 failed；
  `warsmash.py test --lite` / `./gradlew build` /
  `warsmash.py verify --skip-build` 三步退出码均 0，
  `COVERAGE: changed lines TOTAL 106/109 (97.25%), minimum 80.00%`
  与 `OK: changed-line gate passed`（承接更早 change 的 Java 变更行）。
- 台账与进度尺：本批不改配置，缺口清单仍为 255 行 / 109 个 code，
  与上一批清单 diff 为空；`audit-abilities` 口径不变。
- 地图加载冒烟：沿用 GraalVM CE 25、
  `native-run-lib/libjawt.so` 临时替换（跑完还原）、`DISPLAY=:0` /
  `XAUTHORITY`、安全文件名地图与绝对路径 ini 口径，
  `play --mode hotspot --window --nolog --ini <临时 ini> --loadfile Legends.w3m
  --wait 180 --steps 8` 命中 `WarsmashGdxMapScreen - Loaded`，
  但仍复现既有 `war3map.j` → `OrderIdUtils.getOrderId` 的
  `orderIdString` 空值引发 `JassException` / `NullPointerException`，
  `warsmash.py play` 报 unexpected log marker（退出码 2）；
  属既有 VM / 地图问题，只报实测、不虚构通过结论。
  截图因 X11 工具不可用未捕获，临时 ini、日志与截图均不入库。
- 剩余边界：表现原语组与剩余需新 Java 接缝的语义行
  （`liq4` / `Ucs2` / `Oeq4` / `Iob5` 等）按总 change
  派生契约登记为后续边界；静态文本断言只固化分派键形态，
  不把注册覆盖当成行为完成。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，未新增 `tools/checks/check_*.py`。

## Workflow follow-up

- 派生清单下一项为 `2027-01-01-dispatch-numeric-and-effect-primitives`。
