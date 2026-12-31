# Tasks

## 1. 前置只读复核

- [ ] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [ ] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Rej1` / `Rej2` / `Rpb3`~`Rpb6` 语义行与 `useSpecific` / `data` 列，
  并核对 `AbilityBuilderGsonBuilder` 已注册 `if` / `f>=` /
  `getUnitCurrentHp` / `getUnitCurrentMana` 等形状，复算缺口清单。
- [ ] 1.3 只读复算三分台账、`warsmash.py audit-abilities --asset-codes` 输出、
  表现绑定 id 数与 `undeadUnitActives.json` 的语义行缺口清单，
  确认该文件尚无专用解析契约单测，需新增。

## 2. 接线批次

- [ ] 2.1 按 D3 在 `undeadUnitActives.json` 内用既有 `if` / `f>=` /
  `getUnitCurrentHp` / `getUnitCurrentMana` 形状给 `Arpl` 接 `Rpb3`、
  给 `Arpm` 接 `Rpb4`，数值一律经 `getAbilityDataAsFloat` 读取。
- [ ] 2.2 新增 `UndeadUnitActivesConfigurationTest` 解析契约单测，
  断言新形状、`dataField C/D` 与 Gson 解析结果。
- [ ] 2.3 只读复算三分计数、表现绑定 id 数与本文件缺口清单前后变化，
  跑 `python tools/warsmash.py audit-abilities --asset-codes <清单>` 确认
  `behavior_ids` 与 `todo` 口径不变。
- [ ] 2.4 行为变化时同步 `docs/explanation/ability-registration.md`，
  并把对照结论就地刷新到
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`
  （编号只增不重排），保持四向 See also 与链接有效。

## 3. 集成验收

- [ ] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2026-12-31-replenish-threshold-precision --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [ ] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [ ] 3.3 执行地图加载冒烟：纯配置变化沿用既有产物，用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

（实施后填写：语义来源行、接线形状、单测与真红真绿、门禁 / openspec /
覆盖率 / 冒烟实测、缺口清单前后变化、剩余边界与越界发现、
本地提交 hash 明确未推送。）
