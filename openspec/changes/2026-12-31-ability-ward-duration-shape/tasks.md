# Tasks

## 1. 前置只读复核

- [ ] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），design 声明
  code 集合、独占文件集合、语义来源与矩阵 T2 的「参考项目对照」小节，
  tasks 沿用里程碑 D4 验收链；spec delta 显式写 `## Purpose`。
- [ ] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` / `UI\WorldEditStrings.txt`
  的 `Apl1`~`Apl3`、`Aplu` 语义行与 `data` 列，并核对
  `AbilityBuilderGsonBuilder` 已注册形状与 `summonedWards.json` 的既有先例，
  确认唯一缺口为 AURA 模板的一次性动作槽。
- [ ] 1.3 只读复算三分台账、`warsmash.py audit-abilities --asset-codes` 输出、
  表现绑定 id 数与 `hostileDotAuras.json` 的语义行缺口清单，
  确认目标 Java 文件的存量格式缺陷与增量 ratchet 收敛范围。

## 2. 形状与接线批次

- [ ] 2.1 按 D3 给 AURA 模板补 `onAddActions` 声明、构造传递与 `onAdd()`
  中执行，结构等价排版整改触及的既有 Java 文件，不改其它模板类型与动作槽行为。
- [ ] 2.2 按 D3 在 `hostileDotAuras.json` 的 `Aapl` 条目用既有
  `createTimedLifeBuff` / `createUnit` / `addBuff` 形状接 `Apl3`，
  数值一律经 `getAbilityDataAsFloat` 读取。
- [ ] 2.3 同步解析契约单测断言，新增 AURA 模板 `onAddActions` 执行契约单测
  与具名辅助类（H1 一文件一主体），覆盖形状构造传递与执行路径。
- [ ] 2.4 只读复算三分计数、表现绑定 id 数与本文件缺口清单前后变化，
  跑 `python tools/warsmash.py audit-abilities --asset-codes <清单>` 确认
  `behavior_ids` 与 `todo` 口径不变。
- [ ] 2.5 行为变化时同步 `docs/explanation/ability-registration.md`，
  并把对照结论就地刷新到
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`
  （编号只增不重排），保持四向 See also 与链接有效。

## 3. 集成验收

- [ ] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2026-12-31-ability-ward-duration-shape --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [ ] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec、覆盖率与变更行门禁实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [ ] 3.3 执行地图加载冒烟：Java 变化需重编译，用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录日志与截图实测结果；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

（实施后填写：语义来源行、形状与接线、单测与真红真绿、门禁 / openspec /
覆盖率 / 变更行 / 冒烟实测、缺口清单前后变化、剩余边界与越界发现、
本地提交 hash 明确未推送。）
