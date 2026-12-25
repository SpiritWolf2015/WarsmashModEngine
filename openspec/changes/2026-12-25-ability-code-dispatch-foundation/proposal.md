# Proposal

## Why

参考 openwar3 的 `docs/abilities-audit.md` 后，目标定为「把技能实现从抽样式覆盖推进到全量且精度对齐」。三条方向已拍板：做 #1 的架构级
`code` 分派改造、把已有 100+ 个近似接线也替换成完整行为、验收口径沿用 Debian 13 VM 全量同步 + 真红/真绿 + 整链并引入 native 冒烟。

只读核对改变了 #1 的范围判断：本项目 `CAbilityData.getAbilityType()` **已经是**按 `code` 分派——先 `readSLKTag("code")`，再查
`codeToAbilityTypeDefinition`，最后用 `alias` 与 `gameObject` 调 `CAbilityTypeDefinition.createAbilityType()`。`CAbilityTypeDefinition`
就是 openwar3 `SPELL_HANDLERS` 的等价接缝，`alias` 继承行为已天然成立。因此 #1 不是重造分派骨架，而是把已有骨架升级为
「可审计、可与资产对齐、可批量扩充」的地基，让后续每个机制族的精度替换有客观清单与低成本接入点。

## What Changes

- 在 `tools/warsmash.py` 增加只读 `audit-abilities` 子命令，生成「基 code → 注册状态 → 资产引用」清单，采用 openwar3 的
  `done / alias / partial / todo` 状态机；按运维脚本约定用 Python 标准库、列表形式调用外部命令、中文注释与英文运行输出，
  **不新增** `tools/checks/check_*.py`（16 项检查数与 8 维度冻结）。
- 给 `CAbilityData` 增加只读注册视图，供审计与单测取用，**不改变** `getAbilityType()` / `createAbility()` 的既有语义。
- 补定向回归单测，断言 code 分派与 alias 继承在改造后保持不变。
- 验收链加入 native 冒烟：Debian 13 VM 上生成临时 ini 指向 1.27a 资产，必要时重新 `nativeCompile`，
  用 `python3 tools/warsmash.py play --mode native` 断言地图加载标记并留英文报告。
- 同步 `docs/explanation/ability-registration.md` 与 `docs/development/build-and-test.md`。

## Capabilities

### New Capabilities

- `ability-code-dispatch-audit`: code 分派地基的可审计契约、状态机口径与 native 冒烟验收要求。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载行为契约。 -->

## Impact

- 触及 simulation / 锁步确定性：本变更只加只读审计与访问器，不改 `CSimulation` / `CUnit` 或既有仿真流程，
  不引入未播种 RNG、墙钟时间或线程调度，20 Hz 固定步长与渲染线程状态所有权不变。
- 支持的 War3 资产版本：口径为 1.27a 的 `AbilityData.slk` / `UnitAbilities.slk`；不假设 1.33+ 模型格式或 Lua，
  ini 路径继续只用正斜杠。资产 SLK、临时 ini 与 native 冒烟日志均不入库。
- 边界：本 change 不批量新增技能、不替换近似接线、不启用 `abilities_main`；精度替换按后续机制族 change 逐个推进。
  native 冒烟只报实测结论，不设数值阈值、不虚构通过结论。
