---
title: 参考项目 openwar3 源码的只读分析
last_updated: 2026-12-27
---

# 参考项目 openwar3 源码的只读分析

本文记录对开源参考项目 openwar3 的**只读源码分析**：它用什么结构承载《魔兽争霸 III》的技能业务逻辑与画面表现，
以及这些结构能给出哪些可核验的规模数据。本文只解释其内部机制与设计取舍，不教操作步骤、不列本项目待办。
与本项目逐项对比见 [本项目与 openwar3 的技能完成度对比](ability-completeness-vs-openwar3.md)。

## 一、分析范围与来源纪律

分析对象是本地副本 `/srv/openwar3`（Debian 13 XFCE VM 上，仓库版本 `0.4.72`，`package.json` 声明
`type: module` / Node >= 24），以及从其中抽取到 `/tmp/ow3_spells.ts` 的技能源码片段。该仓库**不在本项目版本库内**，
本文所有路径均指 openwar3 仓库自己的相对路径。

- 许可：openwar3 为 **MIT**；其 `OpenWar3_PLAN.md` 声明遵循「OpenMW / OpenRA / Warsmash 模式」——
  代码原创、不捆绑任何 Blizzard 资产，玩家自带正版资产。
- 与本项目不是上下游关系：`AGENTS.md:144` 明确写「Warsmash: study, don't lift」，`OpenWar3_PLAN.md:135`
  把 Warsmash 列为 sim / JASS / netcode 的**行为参考**（因 GPL 依赖只研究不搬运代码）。
  因此下文只描述其结构与设计口径，不作为可复制进本仓库的代码来源。
- 规模：`src/` 下 2406 个 `.ts` 文件；`src/sim/spells.ts` 5552 行、`src/sim/world.ts` 40622 行、
  `src/data/abilities.ts` 2304 行、`src/render/` 57 个文件约 38957 行。

## 二、分层结构

| 层 | 代表文件 | 职责 |
|---|---|---|
| 数据 | `src/data/abilities.ts`、`src/patches/data/` | 从玩家安装的 SLK / TXT 表解析 `AbilityDef` / `AbilityLevel` / `BuffFx`，按版本归一化到 1.30.4 |
| 模拟 | `src/sim/world.ts`（`SimWorld`）、`spells.ts`、`targeting.ts`、`orbs.ts`、`corpses.ts`、`missile.ts` | 20 Hz 游戏状态、单位、buff、投射物、尸体池、迷雾、寻路 |
| 渲染 | `src/render/mapViewer.ts`、`uberSplatOverlay.ts`、`lightningOverlay.ts`、`unitAnims.ts` | mdx-m3-viewer 5.12.0 的深度补丁分支，特效、地形剔除、动画与遮挡 |
| 脚本 | `src/jass/`、`src/compat/lua/` | 地图自带 `war3map.j` 的 JASS 解释器与 Lua 前端 |
| 其余 | `src/ai/`、`src/ui/fdf/`、`src/net/`、`src/game/save/`、`src/w3g/` | 四族 AI、Computer+、FDF UI、联机、存档与录像 |

`OpenWar3_PLAN.md` 的「Where it stands」表声称已覆盖四族 melee 模拟（战斗、技能、物品、orb、运输、攻城、
野怪、迷雾、暗夜与亡灵经济）、四族 AI、JASS、FDF UI、联机、录像与存档、Electron 桌面分发。

## 三、能力数据链：以 base code 为键

`src/data/abilities.ts` 的 `KNOWN_ABILITIES`（`:680` 起，324 个四字符条目）声明「我们实现的行为」，
每项给出 `target`（`unit` / `point` / `none` / `passive`）与可选 `autocast`。注释明确指出
**目标类型不在数据表里**：`Rng1` / `Area1` 无法区分点目标与单位目标，要读能力自己的 Ubertip；
而谁能被击中由 `targs1` 决定，统一在 `src/sim/targeting.ts` 判定，handler 不手写 `if (t.flying) continue`。
未在 `KNOWN_ABILITIES` 中的能力「作为数据加载但按被动/不可施放处理」，未知自定义能力优雅降级而非崩溃。

`docs/abilities-audit.md` 是 `node tools/audit-abilities.mjs` 生成的**只读审计**，以玩家安装的数据为准：
799 行能力数据，状态为 `x`（done）、`~`（alias，自身无 handler 但 base code 已实现而继承）、
`/`（partial）、`-`（retired）、空格（todo）。当前统计 **alias 407、done/passive 391、retired 1、todo 0**，
去重出 **414 个 distinct base code**。该表逐行给出 ID / Code / Name / Race / H（英雄）/ I（物品）/
`targs1` / Art / Order / Comment，并交叉检查每个 art 路径是否真的存在于归档中。

审计文档的「How to add one, end to end」给出了该项目的技能实现纪律：读 `AbilityData.slk` 的数值与
`AbilityMetaData.slk` 的 `useSpecific` 语义（绝不从行为反推列的含义，例如 Finger of Death 的伤害在 dataC）、
加 `KNOWN_ABILITIES` 行、加 `SPELL_HANDLERS` 或 `AURA_BUFFS` 或 `world.ts` 的被动路径、
补 `tools/sim-*-test.cjs` 断言并重跑 `pnpm data:audit`。两条已验证的规则是
「`abilList` 成员资格不等于可用，要查 `Requires`」与「不发明数值」。

## 四、技能分派链：逐 code 的 handler

`src/sim/spells.ts` 头部注释把 `SPELL_HANDLERS` 称为**模块化接缝**：模拟层按能力的 base `code`
查 handler 执行施法，自定义地图复制标准技能的能力会用地图自己的数值跑同一行为；
「加一个技能 = 这里一条 + `KNOWN_ABILITIES` 一行，不需要改引擎其它地方」。
`SPELL_HANDLERS` 定义在 `:1814`，约 200 个四字符 code，handler 体约 3739 行。

每个 handler 是 `(api, caster, def, rank, ctx)` 的纯效果施加器，能力只通过 `SpellApi` 接口碰世界：

- 通用查询：`unitsInArea`、`hostile` / `ally` / `undead`、`admits`（`targs1` 的种类）、
  `allows`（`self` / `friend` / `allies` / `enemy` 的阵营）、`sees`、`rng`。
- 效果：`spellDamage` / `spellHeal` / `blastDamage` / `eventHit`（0 伤害但触发伤害事件）、
  `applyBuff` / `dispel` / `endBuffGroup`。
- 复合机制：`launchWave`（行进波，按 `Missileart` 或 trail 表现，波前抵达单位时再调 handler）、
  `fireSalvo`、`morphToggle`、`claimCorpses` / `raiseClaimed` / `spawnCorpseOf`、
  `requestSummon` / `summonCapMake`、`startFactory`、`hexUnit`、`linkSpirits`、`devour`、
  `toggleRoot` / `entangleMine` / `eatTree` / `setReplenishTarget`、`popIllusion`。
- 表现：`emitEffect`、`emitLightning`、`emitSplat`（下文第六节）。

分派入口是 `src/sim/world.ts:22099` 的 `applySpellEffect(code, rank, caster, ctx, def)`：
取 `SPELL_HANDLERS[code]` 与 `AbilityDef`，处理 Spell Shield 拦截、记录当前施法能力
（使每个 `applyBuff` 自动盖上该能力的 buff 行而不需要 ~90 个 handler 各写一遍）、
挑起仇恨，再调用 handler。同一入口被普通施法（`:21269`）、投射物命中（`:22057`、`:31029`）、
orb 效果（`:32867`）、自动施法与命令卡路径复用；物品能力在没有 handler 且 code 以 `AI` 开头时
走 `applyItemAbility` 分支。

另有两组非 handler 的注册：`src/sim/spells.ts` 的 `AURA_BUFFS`（14 项）与 `src/sim/orbs.ts` 的
`ORB_ABILITIES`（26 项），分别由光环周期与攻击效果链分派。文件里的 `ALIAS_TARGETS`、
`morphToggle` 与「morph 族是一套机制而不是七个」的注释说明该项目刻意把同机制能力收敛到通用实现，
差异交给能力自身的数值与单位行（例如钻地地穴恶魔不能移动是因为 `ucrm` 的 `spd` 是 `-`）。

## 五、模拟层的承载量

`src/sim/world.ts` 40622 行是 `SimWorld` 的实现，除 `applySpellEffect` 外还包含
`applyBuffInternal`（`:19457`，buff 落地与统一着装）、光环周期（`:19129` 起）、
变形形态的属性重算（`:10775` 起）、召唤上限、尸体与运输、商店与中立生物等。
`src/sim/missile.ts` 只有 55 行——「效果瞬时到达还是由飞行投射物送达」由调用方
按能力的 `missileArt` 决定，handler 本身不变，这是该项目把表现与逻辑解耦的关键取舍。

## 六、画面表现：五套独立机制

`docs/spell-fx.md`（400 行）开宗明义：一个技能的美术不是一回事，WC3 有**五种各自独立**的表现机制，
各有自己的数据与渲染路径，最常见的 bug 是用错机制：

| 机制 | 数据 | 代码 |
|---|---|---|
| Effect models（一次性 `.mdx`） | `Targetart` / `Casterart` / `Specialart` / `Areaeffectart` / `Missileart` | `SpellApi.emitEffect` → `MapViewerScene.spawnEffect`（`src/render/mapViewer.ts:9286`） |
| Buff art（单位穿戴的持续模型） | buff 行 `Targetart` + `Targetattach` | `fx(def)` / `buffFxOf` → `trackBuffFx` |
| Lightning（两点间的纹理带） | `LightningEffect` → `Splats\LightningData.slk` | `emitLightning` → `LightningOverlay` |
| Ubersplats（临时地面贴花） | `Splats\UberSplatData.slk` | `emitSplat` → `UberSplatOverlay` |
| Sound（施法/命中 WAV） | 模型内嵌 `SND` 事件或 `Effectsound` → `AbilitySounds.slk` | `SoundBoard.playSpellSound` |

其中 buff 行的三种 art 不可互换：`Targetart` 是 buff 持续期间穿戴的模型，
`Effectart` 是 buff 结束时的效果，`Specialart` 是 proc（霜冻护甲的寒气、镜像的幻象爆开）。
同一 buff 行还提供信息面板 Status 行的 `Buffart`（图标）/ `Bufftip`（名称）/ `Buffubertip`（悬停句），
`AbilityRegistry.buff(buffId)` 统一返回；文档还记录了两处真实数据陷阱（`BuffID` 不一定是 `B…`、
大小写可能不一致）与「188 个 buff 行里 22 个没有 Buffart 就不显示」的取舍。
`src/render/mapViewer.ts:21040` 把 sim 产出的 `SimSpellEffect` 交给 `spawnEffect`，
附带 `life` / `anim` / `follow`（挂单位）/ `zOff` / `attach`。

## 七、可核验的规模台账

| 项 | 实测值 | 出处 |
|---|---|---|
| `src` 下 TS 文件 | 2406 | `find src -name '*.ts'` |
| 能力审计行数 / distinct code | 799 / 414 | `docs/abilities-audit.md` |
| done+passive / alias / retired / todo | 391 / 407 / 1 / 0 | 同上 Totals 与逐行统计 |
| `KNOWN_ABILITIES` 条目 | 324 | `src/data/abilities.ts:680` |
| `SPELL_HANDLERS` code | 约 200（219 个顶层键，含派生/重复项） | `src/sim/spells.ts:1814` |
| `AURA_BUFFS` / `ORB_ABILITIES` | 14 / 26 | `spells.ts` / `orbs.ts` |
| 英雄（H）行 / 物品（I）行 | 158 / 234 | 审计表列统计 |
| 技能源码 / 模拟主体 / 渲染层行数 | 5552 / 40622 / 38957 | `wc -l` |

这些数字是**结构规模**，不是「每个技能都逐帧与原版一致」的证明；
`docs/abilities-audit.md` 自己也写明「扫描已完成，剩下的是实现」，并列出若干仍需实测的
数据冲突（Cannibalize 的 dataB、Shadow Meld 的 dataB/dataC 等）。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [排查资产缺失](../how-to/troubleshoot-assets.md)
- Reference → [版本支持矩阵](../reference/supported-versions.md)
- Explanation → [本项目与 openwar3 的技能完成度对比](ability-completeness-vs-openwar3.md)
