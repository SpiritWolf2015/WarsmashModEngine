# Proposal

## Why

A 级 change（`2026-12-25-port-tier-a-abilities`）已移植 4 个技能并在 VM 完整验证。按 A→B→C 顺序继续，本变更承载 B 级 13 个技能的移植规划：`AEtq AHdr ANab ANdh ANef ANeg ANfd ANfl ANhs ANst AOvd AOmi AUls`。

启动后逐个核对源码发现，B 级的真实阻塞不止是「补几个 import 层的类」：W3AndroidEngine 的能力实现还依赖一组本项目 `CSimulation` / `CUnit` / `CTimer` / `CBuffTimed` / `CAbilitySpellBase` 上不存在的 API，与 C 级需要的核心改动高度重叠。因此本 change 先固化「核心 API 前置」清单与边界，再按批次移植，避免逐个硬改产生大量编译错误。

## What Changes

- 建立 B 级 change 四件套，登记 13 个技能、共享基础设施与核心 API 前置清单，作为后续批次的实施依据。
- 后续批次按「先补核心 API + 共享基础设施，再批量移植技能」推进，每个技能仍需具名工厂、一文件一主体、无 lambda/switch/匿名类，并过增量格式 ratchet 与 VM 编译/单测验证。
- 不启用 `abilities_main`、不改 16 项门禁 / 8 维度 / CI / AOT 元数据 / 依赖版本线；资产 SLK 与临时程序不入库。

## Capabilities

### New Capabilities

- `ported-tier-b-abilities`: B 级英雄技能移植的可观测契约与前置条件（核心 API 补齐、共享基础设施、近似移植边界），以分批方式落地。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载行为契约。 -->

## Impact

- 触及 simulation / 锁步确定性：补核心 API 会改 `CSimulation` / `CUnit` / `CTimer` / `CBuffTimed`，必须保持 20 Hz 固定步长、种子随机与渲染线程状态所有权，逐批在 VM 上编译与跑单测验证。
- 支持的 War3 资产版本：选型依据为 1.27a 的 `AbilityData.slk`；不假设 1.33+ 模型格式或 Lua，ini 路径继续只用正斜杠。
- 边界：B 级技能多为按 1.29 实测校准的引导/持续效果，本项目缺 `CHarmfulAreas`、`CCreepCastAbility`、存档 `save/` 包等基础设施，本 change 不声称原版行为已对齐。
- 规范约束：可热更 Java 25 语法子集、H1/H2/H3/H4、2000/200 有效行红线、中文注释与英文运行输出、`check_java_format.py --base origin/main` 增量 ratchet、`python tools/check_all.py`、`openspec validate --strict` 与 `./gradlew build`。
