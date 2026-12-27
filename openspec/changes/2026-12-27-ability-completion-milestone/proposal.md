# Proposal

## Why

D5 七族与地基 change 全部归档后，`audit-abilities` 的 `todo=0`、无动作 `PASSIVE` 占位为 0，
但那只证明**注册覆盖**。对参考项目 openwar3 的只读源码分析（见
`docs/explanation/openwar3-source-analysis.md`）与逐项对比
（`docs/explanation/ability-completeness-vs-openwar3.md`）显示：同一份 414 个 base code 的输入下，
本项目只有 112 个是 Java 硬编码行为，**205 个仅是字段近似接线、97 个仅是限时状态骨架
（其中 36 个是物品能力骨架，属 97 的子集而非额外一组）**；302 个配置 id 中只有 45 个带任意
画面表现动作，而 openwar3 用逐 code `SPELL_HANDLERS` + `SpellApi` 与五套 FX 机制承载同一批能力。

后续实现若继续按族自由开工，会重复出现「台账口径漂移」「文件集合相交」「把注册当成行为完成」这三类问题。
因此需要一个**里程碑 change** 作为唯一总纲：固化客观台账、互斥分组、派生契约与统一验收链，
后面的具体实现 change 都从这个里程碑派生并回写进度。

## What Changes

- 建立以 414 个资产 code 为唯一口径的互斥三分台账：Java 行为 / 字段近似接线 / 限时状态骨架，
  并明确 36 个物品骨架是 97 的子集。
- 固化派生 change 契约：每个实现 change 在 proposal 显式引用本里程碑、在 design 声明本批 code 集合与
  不相交文件集合、在 tasks 沿用统一验收链，完成后回写本里程碑的派生清单状态。
- 给出按机制族与文件集合不相交的派生分组 manifest 与顺序依赖，以及「画面表现绑定」独立收尾组的判据。
- 定义完成判据与归档条件：三分台账收敛、表现绑定计数可核验、派生清单全部完成，才同步主规格并归档本里程碑。
- 本 change 本身只交付四件套、两篇知识库文档与台账口径，**不改生产 Java、不改 `abilityBehaviors` 配置、
  不改门禁与 CI**。

## Capabilities

### New Capabilities

- `ability-completion-milestone`: 技能补完的台账口径、派生 change 契约、不相交分组与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载总纲契约。 -->

## Impact

- 触及 simulation / 锁步确定性：本 change 无代码改动；派生 change 若触及 simulation，必须保持 20 Hz 固定步长、
  `simulation.getSeededRandom()` 与渲染线程状态所有权不变，并在各自 design 中说明。
- 支持的 War3 资产版本：台账以 1.27a 的 `AbilityMetaData.csv` / `AbilityData.csv` /
  `WorldEditStrings.txt` 与 openwar3 审计表的 414 个 code 为输入，不假设 1.33+ 模型格式或 Lua；
  ini 路径继续只用正斜杠。
- 许可与来源边界：openwar3 为 MIT，其 `AGENTS.md` 明确「Warsmash: study, don't lift」；
  本项目 AGPL-3.0 下的实现只把参考项目的行为与命名当作研究资料，**不搬运其 TS 源码**，
  不引入新的第三方框架或依赖。
- 冻结边界：不新增 `tools/checks/check_*.py`、不改 `check_all.py` 自动发现与 16 项门禁数量 / 8 评审维度 /
  CI 步骤 / AOT 元数据 / 依赖版本线 / 热更语法子集与 2000/200 有效行红线；不启用 `abilities_main`；
  资产 SLK、临时 ini 与 native 冒烟日志不入库；远端同步仍归程序员手动。
