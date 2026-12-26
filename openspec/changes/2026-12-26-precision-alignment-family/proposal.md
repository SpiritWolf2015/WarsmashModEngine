# Proposal

## Why

按 D5 的族顺序，六个机制族已归档，`audit-abilities` 的 todo 由 221 降至 0，以 1.27a 资产清单为输入的
420 个 code 全部有定义。但前面各族为遵守「不凭技能名猜 Data 列」留下了大量**无动作 `PASSIVE` 占位注册**：
只读统计 `core/assets/abilityBehaviors/*.json` 得到 115 个占位 id，其中 58 个有 1.27a
`Units\AbilityMetaData.csv` 的 `useSpecific` 语义行（另 57 个连语义行也没有）。
D5 最后一族「精度对齐收尾」以这批占位为可核验输入，把语义已确认、现有 abilitybuilder 模板可表达的
占位逐步升级成数据驱动配置，并把剩余边界登记成台账。

## What Changes

- 建立占位台账口径：按配置文件与元数据语义行统计占位 id，作为每批验收的可观测进度（占位数下降，
  不新增 `tools/checks/check_*.py`、不改冻结门禁）。
- 第一批从 4 个已归档族配置的占位条目中移除 6 个语义明确的 id（`Apts` / `Aphx` / `Aexh` /
  `AIwb` / `ANsa` / `Absk`），新建 `abilityBehaviors` 配置接上由确认字段驱动的行为，
  并同步更新受影响解析契约单测的占位数量断言。
- 补新增配置的解析契约单测，跑 `warsmash.py audit-abilities` 确认 todo 仍为 0，并按 VM 全量同步 +
  真红/真绿 + 整链 + native 冒烟验收；同步 `docs/explanation/ability-registration.md`。

## Capabilities

### New Capabilities

- `precision-alignment-family`: 占位注册精度对齐的台账口径、语义确认约束与分批验收要求。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载行为契约。 -->

## Impact

- 触及 simulation / 锁步确定性：新增/调整的是 `abilityBehaviors` 声明式配置，由既有 abilitybuilder 解析与
  `CSimulation` 现有链路执行；不引入未播种 RNG、墙钟时间或线程调度，
  20 Hz 固定步长与渲染线程状态所有权不变。
- 支持的 War3 资产版本：字段语义依据 1.27a 的 `AbilityMetaData.csv` / `AbilityData.csv` 与
  `UI\WorldEditStrings.txt`（UTF-8），不假设 1.33+ 模型格式或 Lua；ini 路径继续只用正斜杠。
- 边界：不启用 `abilities_main`，不改 16 项门禁 / 8 维度 / CI / AOT 元数据 / 依赖版本线；
  资产 SLK、临时 ini 与 native 冒烟日志不入库。本 change 按批次推进，第一批只交付 6 个 code。
