---
title: 本项目与 openwar3 的技能完成度对比
last_updated: 2026-12-27
---

# 本项目与 openwar3 的技能完成度对比

本文用同一份能力代号清单，解释两个项目在「技能的业务逻辑与画面表现」上的**实现形态差异**，
并给出剩余缺口的可核验台账。openwar3 自身的结构与源码分析见
[参考项目 openwar3 源码的只读分析](openwar3-source-analysis.md)；本项目的注册链路与分批接线过程见
[单位技能的注册链路与覆盖现状](ability-registration.md)。

结论先行：**注册覆盖已清零，但业务逻辑与画面表现远未实现完毕**。两边的 `todo=0` 含义不同，
不能互相印证。

## 一、同一个 414 个 code 的空间

openwar3 `docs/abilities-audit.md` 的 799 行能力数据去重出 **414 个 distinct base code**；
本项目 `python tools/warsmash.py audit-abilities --asset-codes /tmp/alias_code.tsv` 的
`ASSET: rows_with_alias=410 distinct_codes=414`，两个集合双向差集为空。
因此可以按 code 直接交叉，不存在版本口径换算。

## 二、两边「实现」的定义差一层

| | openwar3 | 本项目 |
|---|---|---|
| 核心载体 | `src/sim/spells.ts` 的 `SPELL_HANDLERS`（5552 行、约 200 个逐 code handler）+ `src/sim/world.ts`（40622 行） | `CAbilityData.java` 的 `registerCodes()` 硬编码 **113** 个 code + `core/assets/abilityBehaviors/*.json` 的 **302** 个 id（32 文件 / 161 条目）的解释型配置 |
| 决策方式 | 逐 code 的 TS 函数，经 `SpellApi` 统一碰世界 | 声明式 JSON，由 abilitybuilder 的 217 个 action / 260 个 callback / 58 个 condition 类解释执行 |
| 数据入口 | `KNOWN_ABILITIES` 324 行 + `AbilityDef` + `useSpecific` 语义 | `getAbilityDataAsFloat` / `getAbilityDataAsID` / `getAbilityArea` / `getAbilityDuration` 等字段回调 + `TEMPLATE` 模板 |
| 自我审计 | 799 行全归类：alias 407、done/passive 391、retired 1、todo 0 | `done=113 alias=304 partial=0 todo=0`（`hardcoded=113 behavior_ids=305 jass_ids=11 union=417`） |
| `done` 的含义 | 真实 handler / orb / 被动分派命中 | 仅指 Java 硬编码注册；`alias` 实为 JSON 配置 |

本项目还有 361 个能力 Java 类、`abilities/skills` 包 119 类 7667 行，硬编码部分是有实质业务逻辑的
（如 `CAbilityBlizzard`、`CAbilityChainLightning`、`CAbilityMassTeleport`），并非空壳；
`viewer5` 有 2228 个 Java 文件 / 210413 行、182 个特效相关类，渲染底座也是齐备的。
差距不在「有没有引擎」，而在**每个 code 是否接到了这个引擎的完整行为与表现**。

## 三、414 个 code 的落地形态

按 openwar3 审计表的 H（英雄）/ I（物品）/ Race 列分组，交叉本项目的三种落地形态
（Java 硬编码 / JSON 配置 / 限时状态骨架）：

| 分组 | code 数 | Java 硬编码 | JSON 配置 | 限时状态骨架 |
|---|---|---|---|---|
| 四族英雄（H，human/orc/undead/nightelf） | 65 | 38 | 27 | 0 |
| 酒馆 / 中立英雄（H，creeps/other/naga） | 58 | 31 | 24 | 3 |
| 物品能力（I） | 129 | 24 | 69 | **36** |
| 全部 414 | 414 | **112** | **205** | **97** |

三点口径说明：

1. **205 个 code 仅是字段近似接线**：读确认的 `Data*` / `Area` / `Dur` 字段做范围伤害、召唤或限时 buff，
   但投射物、引导、buff 细节、幻象属性复制、技能替换梯度等机制被省略或简化。
2. **97 个 code 仅是限时状态骨架**：`precisionAlignedBatch4.json` 与 `precisionAlignedBatch5.json`
   按 `targs1` 粗分目标形状后，统一只做 `createTimedBuff(getAbilityDuration)` + `addBuff` 两个动作，
   已归档 design D7/D8 明确「不冒充行为实现」；`Dur1=0` 者是立即过期的空骨架。
3. **36 个物品能力骨架是 97 的子集**，不是额外 36 个；用户讨论里的「205 + 97 + 36」若当作互斥总数会重复计数。
   正确的互斥口径是 `112 Java + 205 近似接线 + 97 骨架 = 414`。

再看 openwar3 的约 200 个 handler code 在本项目的对应：65 个是 Java 硬编码行为、
147 个是 JSON 近似接线、26 个仍是骨架（`ANht` 敌对光环、`Aabs` 吸收魔法、`Acmg`、`Aste`、`Aspl` 等）、
4 个无对应。openwar3 的 `launchWave` / `morphToggle` 通用机制在本项目没有等价物
（`transformUnitInstant` 只覆盖 6 个 id）。

## 四、画面渲染表现的差距

本项目基础设施**齐备**：`UberSplat.java`、`LightningEffectModel.java`、`RenderSpellEffect.java`、
`BuffBarIcon.java`、`AbilityDataUI.java`、`CEffectType` 都在，`CSimulation` 提供
`spawnSpellEffectOnPoint()` 与 `createLightning()`，硬编码技能确实按 alias 取 art 播放特效。

但逐技能绑定明显不足：302 个配置 id 中只有 **45** 个带任意 FX / 表现类动作；
`createLightningEffect` 只覆盖 1 个 id，投射物动作 1–2 个 id，
`damageTarget` 32 个、`createUnit` 21 个，而 `createTimedBuff` 覆盖 136 个（含 97 骨架）。

对照 openwar3 `docs/spell-fx.md` 的五套机制（effect models / buff art / lightning / ubersplats / sound），
本项目缺的不是渲染器，而是**能力到 art 数据行的绑定体系**：buff 行的
`Targetart` / `Effectart` / `Specialart` 三种语义、`Buffart` / `Bufftip` / `Buffubertip`
驱动的信息面板 Status 行、以及由 `LightningEffect` / `UberSplatData.slk` 驱动的分发，
都没有逐能力落地。

## 五、项目自身的边界声明

- [单位技能的注册链路与覆盖现状](ability-registration.md) 第五节：本轮是**按 SLK 字段布局的近似接线**，
  投射物、引导、buff、幻象属性复制、技能替换梯度、有害区域躲避 AI 或省略或简化，
  「不声称对战行为已与原版对齐」。
- 已归档 `openspec/changes/archive/2026-12-24-fix-archmage-water-elemental-registration/design.md`
  记录 `NOTEXTERN: Ability is not yet programmed, unable to learn!`，并明确「不启用 `abilities_main`
  脚本注册链」；`WarsmashConstants.java:56` 的 `JASS_FILE_LIST` 至今只有
  `common.j` / `Blizzard.j` / `war3map.j`，`resources/Scripts/Abilities/` 下 12 个 JASS 能力脚本默认不加载。
- 已归档各族 design 与各批 design 逐条登记的近似边界，属长期精度工作，
  不因为 `audit-abilities` 的 `todo=0` 而消失。

## 六、结论与后续口径

**已具备**：Java 引擎与渲染底座、abilitybuilder 数据驱动词汇、112 个 code 的真实 Java 行为、
全部 414 个 code 的注册覆盖（无 todo、无重复注册）。

**未完毕**：205 个 code 的字段近似接线、97 个限时状态骨架（含 36 个物品）、
以及逐能力的五类画面表现绑定。且本项目走的是「声明式配置解释」路线，
与 openwar3 的「逐 code handler + `SpellApi`」不是同一实现思路，不能用对方的 `done` 数直接换算成本项目的完成度。

后续实现按机制族分多个 change 推进，统一挂靠
`openspec/changes/2026-12-27-ability-completion-milestone/`：该里程碑固化台账口径、
不相交的 code 分组与验收链，派生 change 逐一引用它并回写进度。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [加载测试地图](../getting-started/run-a-map.md)
- Reference → [版本支持矩阵](../reference/supported-versions.md)
- Explanation → [参考项目 openwar3 源码的只读分析](openwar3-source-analysis.md)
