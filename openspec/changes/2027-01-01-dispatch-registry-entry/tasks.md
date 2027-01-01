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

- [ ] 2.1 新增 `AbilityDispatchRegistryContractTest`，覆盖全量配置解析、
  id 不重复、代表性通用原语注册与分派入口按 base `code` 查表。
- [ ] 2.2 同步 `docs/explanation/ability-registration.md` 与
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`，
  保持四向 See also 与链接有效。

## 3. 集成验收

- [ ] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2027-01-01-dispatch-registry-entry --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [ ] 3.2 VM 全量同步、定向单测真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`、
  地图冒烟，报告实测输出（重负载一律在 VM）。
- [ ] 3.3 补齐验收记录，归档本 change 并同步主规格，
  回写总 change 派生清单状态，做本地提交并报告 hash（未推送）。

## 4. 验收记录

（待实测后填写：本地提交 hash 与未推送声明、单测真红真绿、
台账与进度尺、本机与 VM 门禁 / openspec / 覆盖率实测、
地图加载冒烟、剩余边界与越界发现。）

## Workflow follow-up

- 派生清单下一项为 `2027-01-01-dispatch-numeric-and-effect-primitives`。
