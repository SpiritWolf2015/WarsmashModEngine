# Tasks

## 1. 前置固化

- [ ] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链。
- [ ] 1.2 只读复算三分台账（`112 / 212 / 90 = 414`）、
  `warsmash.py audit-abilities --asset-codes` 输出、表现绑定 id 数与
  「语义行字段 vs 配置已用 `dataField`」缺口清单，确认三个目标文件的
  id 集合与解析契约单测断言形状，并把复核结果写进验收记录。
- [ ] 1.3 逐 code 核对 1.27a `Units\AbilityMetaData.csv` 的 `useSpecific` 语义行与
  `AbilityData.csv` / `UI\WorldEditStrings.txt` 取值，形成首批语义表；
  无语义行或模板形状不足者登记为剩余边界。

## 2. 精度批次

- [ ] 2.1 按 D3 在同一配置文件内以确认语义驱动的行为替换既有近似条目，
  分批实施并更新对应解析契约单测断言；每批只改 D2 独占文件集合，不重复注册 id。
- [ ] 2.2 每批只读统计三分计数前后变化与表现绑定 id 数变化，
  跑 `python tools/warsmash.py audit-abilities --asset-codes <清单>` 确认
  `behavior_ids` 与 `todo` 口径不变，并把本批 code 的语义来源行、
  接线形状与剩余边界写进验收记录。
- [ ] 2.3 行为变化时同步 `docs/explanation/ability-registration.md`，
  并把对照结论就地刷新到
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`
  （编号只增不重排），保持四向 See also 与链接有效。

## 3. 集成验收

- [ ] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2026-12-27-ability-precision-continuation --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [ ] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM（`git archive HEAD` + 按
  `git ls-files` 归一化 CRLF→LF + 最小 git 基线），跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [ ] 3.3 执行 native 冒烟：纯配置变化沿用现有 native binary，用
  `play --mode native --window --ini <临时 ini> --loadfile` 断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

<!-- 实施阶段填入：本机提交 hash 并明确未推送、三分计数前后、表现绑定 id 数变化、
该批语义来源行与接线形状、16 项门禁 / openspec / 覆盖率 / 真红真绿 / native 冒烟实测、
剩余边界与越界发现。 -->

## 5. 归档

- [ ] 5.1 复核 16 项门禁 / 8 评审维度 / CI 步骤 / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000 与 200 有效行红线未改，无新增 `tools/checks/check_*.py`，
  共享行未越界；复核完成后独立归档本 change 并同步主规格。
