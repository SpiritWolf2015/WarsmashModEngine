# Proposal

## Why

`openspec/changes/archive/2026-12-27-ability-completion-milestone/` 的派生清单已全部完成并归档：
三分台账收敛为 `112 + 212 + 90 = 414`，P5 把带表现类动作的配置 id 按可复算口径提升到
51 / 302，六份主规格入库，`openspec list` 报 `No active changes found`。
但归档记录同时留下可核验的剩余边界：124 个配置 id 仍有 313 个
「`useSpecific` 语义行字段 vs 配置已用 `dataField`」缺口行，其中一部分语义明确、
既有 abilitybuilder 形状可直接复用（如 `Tdg1 每秒伤害`、`Prg6 魔法损失`），
只是此前批次未排到；另有 art 槽位、ubersplat 调用点与共享骨架条目等需要新增 Java
或条目拆分。若继续按「想到哪改到哪」推进，会重新出现台账口径漂移与把注册当完成的问题。

因此需要一个续作 change：沿用已归档里程碑的台账口径与统一验收链，
按数据纪律把**语义行明确、既有形状可复用**的缺口逐批接线，并把无既有形状的缺口
逐条登记为边界，不改 414 口径、不改渲染线程状态所有权与 20 Hz 锁步确定性。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见 `openspec/changes/archive/`
下同名目录；本 change 沿用其 D1 台账、D2 派生契约与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 第一批按 `Units\AbilityMetaData.csv` 的 `useSpecific` 行与
  `UI\WorldEditStrings.txt` 取值，给 `Atdg` / `AIlp` / `Aprg` 三个 code
  在各自独占配置文件内补 `createTimedTickingBuff` 周期伤害与 `subtractMp` 形状，
  数值一律经 `getAbilityDataAsFloat` 数据回调读取。
- 同步三个解析契约单测断言，并沿用里程碑 D4 验收链（本机门禁、本地提交、
  VM 全量同步、真红真绿、整链、native 冒烟）。
- 逐批只读复算三分台账、`audit-abilities` 口径与表现绑定计数；
  无既有 action / stat buff 类型者登记为形状缺口，不凭技能名猜列、不发明数值。
- 本 change 不改生产 Java、不改门禁 / CI / AOT 元数据 / 依赖版本线，
  不启用 `abilities_main`，不做画面表现新机制的 Java 接线。

## Capabilities

### New Capabilities

- `ability-precision-continuation`: 已归档里程碑之后的缺口清单续作口径、
  确定性接线判据、独占文件集合与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载续作契约。 -->

## Impact

- 触及 simulation / 锁步确定性：仅改 `abilityBehaviors` 声明式配置与解析契约单测，
  复用既有 action / callback / template 词汇，不改 `CAbilityData` 分派链路、
  20 Hz 固定步长、`simulation.getSeededRandom()` 与渲染线程状态所有权。
- 支持的 War3 资产版本：语义来源为 1.27a `AbilityMetaData.csv` /
  `AbilityData.csv` / `WorldEditStrings.txt`，不假设 1.33+ 模型格式或 Lua。
- 许可与来源边界：openwar3 为 MIT 只读参考（`AGENTS.md:144` 的
  "Warsmash: study, don't lift"），本项目 AGPL-3.0 下不搬运 TS 源码、
  不引入新依赖；其 docs 结论标 `[待核]`。
- 冻结边界：不新增 `tools/checks/check_*.py`、不改 `check_all.py` 自动发现与
  16 项门禁数量 / 8 评审维度 / CI 步骤 / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线；资产 SLK、临时 ini 与 native 冒烟日志不入库；
  远端同步仍归程序员手动。
