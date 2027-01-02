---
title: 技能完成度与 openwar3 对照
last_updated: 2026-12-31
status: 在写
owner: docs-owner
token: comparison
---

# 技能完成度与 openwar3 对照

## 1. 背景

对应 `docs/references/UPSTREAM.md` 矩阵 **T2**：本项目要按参考项目的实现结构补齐
完整技能功能，需要一份可复算的差距台账。输入是
[`../openwar3/details/01-技能语义注册表与分派.md`](../openwar3/details/01-技能语义注册表与分派.md)
的只读结论、`warsmash.py audit-abilities` 的实测输出，以及本项目的源码 / 配置锚。
`[取舍]` 本目录只做并列比对与判断，不新开上游取证。

## 2. 结论

`[已核]` 两个项目处在**同一个 414 个 base `code` 的空间**：openwar3
`docs/abilities-audit.md:1` 的 799 行能力数据去重出 414 个 code，与本项目
`audit-abilities --asset-codes /tmp/alias_code.tsv` 的 `distinct_codes=414` 双向差集为空。
但两边的 `todo=0` 含义不同：openwar3 的 done 是真实 handler / orb / 被动分派命中
（alias 407、done/passive 391、retired 1），本项目 `tools/warsmash.py:1362-1365` 的
`done` 只数 `CAbilityData.java` 的 Java 硬编码注册，`alias` 实为 JSON 配置。
`[取舍]` **注册覆盖清零不等于业务逻辑与画面表现实现完毕**，
这份台账是后续实现 change 的进度尺，不是完成声明。

`[已核]` 2027-01-02 就地记一笔：VM 1.27a 局域网建房间冒烟
（AITEST / `(2)EchoIsles.w3x` / `COMPUTER_INSANE`）命中
`WarsmashGdxMapScreen - Loaded` 后，创建单位抛
`NullPointerException: orderIdString is null`
（`OrderIdUtils.java:37` ← `CAbilityAbilityBuilderGenericActive.java:99`）。
根因是 `abilityBehaviors/*.json` 的 217 个 `NORMAL_*` ids 中
167 个缺 `castId`。1.27a `Units\AbilityData.slk` 95 列无 order 列、
`Units\AbilityMetaData.slk` 的 `aord` 系列 `orderString` 只定义字段不存取值，
合法 order 名全集是本项目 `OrderIds.java` 的 715 个字段名；
按 `comments` 尾部规范化精确匹配出 69 个唯一可核验取值
（`openspec/changes/archive/2027-01-02-abilitybuilder-cast-id-evidence/`），
其余 98 个（52 个仅模糊匹配、46 个无对应，多为占位 / 物品能力）登记边界。
该异常此前多次记为「既有 VM / 地图问题」，本批首次给出根因与收敛口径，
不把 `orderId=0` 的缺省容错冒充为与 openwar3 handler 或原版逐帧一致。

`[已核]` 2027-01-02 就地记一笔：openwar3 **实现了**裁判位与观战
（`src/net/lobbySetup.ts:92-97` / `:450`、`src/rules/hosted.ts:60`、
`src/game/observerView.ts`、`src/net/protocol.ts:42`），也**实现了**
AI 下命令（`src/ai/aiPlayer.ts:40-75` 的 `AiHost.execute` 经
`RtsController.execute` 走与人类点击相同的门）。本项目上一轮
把这两项登记为「既有边界」是不成立的：本轮按总 change 派生 5 个
子 change 补齐 `OBSERVER` 槽位、观战 bench、两槽
`COMPUTER_INSANE`、`CSimulation.update()` 的 20 Hz 驱动与
`CMeleeAICommandPort` 共用门，army / cast pass 下真实命令并
施放有 `castId` 的技能；`LobbyEndToEndTest` 端到端实证房主上
观战位、两槽令人发狂与观战者开局消息。
`[取舍]` 观战 HUD 与 `.ai` build array 未复制，
GUI 地图列表滚动条既有 UI 限制已登记，不声称逐帧一致。

## 3. 关键类

| 侧 | 锚 | 职责 |
|---|---|---|
| openwar3 | `openwar3/src/sim/spells.ts:1814` / `src/data/abilities.ts:680` / `src/sim/world.ts:22099` | 逐 code handler、`KNOWN_ABILITIES`、统一分派 |
| 本项目 Java | `core/src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/data/CAbilityData.java:79` 起 | `registerCodes()` 硬编码 113 个 code |
| 本项目配置 | `core/assets/abilityBehaviors/*.json`（32 文件 / 161 条目 / 302 个 id） | abilitybuilder 声明式接线 |
| 本项目底座 | `core/src/com/etheller/warsmash/viewer5/`（2228 文件 / 210413 行）、`abilities/skills` 包 119 类 7667 行 | 渲染与硬编码技能行为 |
| 审计口径 | `tools/warsmash.py:1321-1375` | 只读统计三路注册与 asset code 清单 |

## 4. 核心函数与调用链

`[已核]` 本项目 `CAbilityData.getAbilityType(alias)` 从对象数据取 `readSLKTag("code")`，
再用 `code` 查 `codeToAbilityTypeDefinition`；定义表由三条路径装配：Java 硬编码、
`loadAbilityBuilderFiles()` 读 `abilityBehaviors`、JASS `RegisterAbilityStructType`。
第三条因 `WarsmashConstants.java:56` 的 `JASS_FILE_LIST` 默认只有
`common.j` / `Blizzard.j` / `war3map.j` 而不生效（`abilities_main` 线程不加载）。
对照 openwar3：`applySpellEffect` 按 `code` 取 `SPELL_HANDLERS[code]` 后调 handler，
同一入口被施法 / 投射物命中 / orb / 自动施法复用（`openwar3/src/sim/world.ts:22099`）。

## 5. 算法语义

`[已核]` 互斥三分台账（以 414 个资产 code 为唯一口径，分类优先级 Java 硬编码 → 骨架 → 近似接线）：

| 分组 | code 数 | Java 硬编码 | 字段近似接线 | 限时状态骨架 |
|---|---|---|---|---|
| 四族英雄（H，human/orc/undead/nightelf） | 65 | 38 | 27 | 0 |
| 酒馆 / 中立英雄（H，creeps/other/naga） | 58 | 31 | 24 | 3 |
| 物品能力（I） | 129 | 24 | 69 | **36** |
| 全部 414 | 414 | **112** | **205** | **97** |

`[已核]` 36 个物品骨架是 97 的子集，不是额外一组；正确互斥口径为
`112 + 205 + 97 = 414`。97 个骨架来自 `precisionAlignedBatch4.json` /
`precisionAlignedBatch5.json`，只做 `createTimedBuff(getAbilityDuration)` + `addBuff`。
`[已核]` openwar3 约 200 个 handler code 在本项目的对应：65 个 Java 硬编码、
147 个 JSON 近似接线、26 个骨架、4 个无对应；`launchWave` / `morphToggle` 无等价物，
`transformUnitInstant` 只覆盖 6 个 id。

## 6. 为什么

`[取舍]` 两边走的是不同实现思路：openwar3 是「逐 code TS 函数 + `SpellApi` 通用原语」，
本项目是「abilitybuilder 声明式配置解释 + 三路注册」。
因此不能用对方的 `done` 数换算本项目完成度，也不把「注册覆盖」当成「行为完成」。
`[已核]` 本项目 361 个能力 Java 类与 217 个 action / 260 个 callback / 58 个 condition
说明底座齐备，差距在**每个 code 是否接到这个底座的完整行为与表现**。

## 7. 优点 / 局限 / 坑点

- `[已核]` 画面表现：本项目基础设施齐备（`UberSplat.java`、`LightningEffectModel.java`、
  `RenderSpellEffect.java`、`BuffBarIcon.java`、`AbilityDataUI.java`、`CEffectType`，
  `CSimulation` 提供 `spawnSpellEffectOnPoint()` / `createLightning()`），
  302 个配置 id 中带任意 FX / 表现类动作的里程碑基线为 **45** 个；
  P5 首批按 `EfctID1` 接 8 个 code、第二批按 `LightningEffect` / `Targetart` 接 5 个 code 后，
  按可复算口径（动作 type 含 `Effect` / `Lightning` / `Splat` / `Sound` / `Art`）
  为 42→50→51，`createLightningEffect` 由 1 个 id 增至 2 个、
  带 `artType` 的 id 由 1 增至 5；权威基线 45 与本组口径差异如实保留，不虚构对齐结论。
  投射物动作 1–2 个 id，`damageTarget` 32 个、`createUnit` 21 个，
  `createTimedBuff` 覆盖 127 个 id（其 `onBuffAdd` 自动分发 sound）。
- `[已核]` 对照 openwar3 `docs/spell-fx.md:23,32,243,292,299` 的五套机制，
  本项目的读取与分发底座已存在：`AbilityDataUI` / `AbilityDataUIAbilityDataUIPart1`
  读取 `LightningEffect` / `TargetArt` / `EffectArt` / `SpecialArt` / `Buffart` /
  `Bufftip` / `Buffubertip` / `Effectsound` 等 Profile 字段，
  `War3MapViewer.getLightningEffectList()` 分发 lightning，
  `ABTimedBuff.onBuffAdd()` 经 `CUnit.addNonStackingFx()` 分发 buff art 并总是经
  `unitSoundEffectEvent()` / `unitLoopSoundEffectEvent()` 分发 sound，
  `Terrain` 已读 `Splats\UberSplatData.slk`。缺的是逐能力的配置绑定数、
  `CEffectType` 槽位选择与 ubersplat 调用点，**不是**读取与分发接缝
  （此条更正了 P5 首批验收记录中「需新增最小 Java」的推断）。
- `[已核]` 坑点：以配置文件全集而非 414 个资产 code 统计会得 207 个近似接线；
  以审计表首行而非任一 `I` 行统计会得 34 个物品骨架。验收记录必须写明统计口径。
- `【待确认】` 剩余精度边界（列表 / 枚举 / 收费 / AI / 传送 / 驱散等机制）属长期精度工作，
  逐条登记在已归档各族 design，不据本对照声称与原版行为对齐。

## 8. 迁移提示

`[取舍]` 后续实现按机制族分多个 change 推进，统一挂靠
`openspec/changes/2026-12-27-ability-completion-milestone/`：该里程碑固化三分台账、
不相交分组 manifest 与统一验收链；派生 change 的验收记录必须报告三分计数变化与
FX 绑定 id 数变化，不把「有渲染器」当作表现完成。本项目注册链路与分批接线过程见
[单位技能的注册链路与覆盖现状](../../explanation/ability-registration.md)。

`[取舍]` P1 两批（2026-12-27）就地记一笔：因里程碑 D1 的骨架集合取
`precisionAlignedBatch4.json` / `precisionAlignedBatch5.json` 的**全部 id**，升级 id 必须离开这两个文件
才能让骨架计数下降；据此把 7 个有 `useSpecific` 语义行的 code 迁入 P1 独占
`precisionAlignedSkeletonClearance.json`，三分台账由 `112/205/97` 收敛到 `112/212/90`，总和仍为 414。
剩余 90 个骨架中 33 个有确认语义行但缺既有模板形状、57 个连语义行也没有，属数据纪律下的参考缺口，
保持骨架并登记边界，不据 openwar3 的 handler 存在性反推 `Data` 列含义、不发明数值。
2026-12-27 人拍板把里程碑 D5 归档条件修订为「骨架收敛到数据纪律允许的最小集」，这 90 个即该最小集。

`[已核]` P5 两批（2026-12-27）就地记一笔：首批按 `AbilityData.csv` 的 `EfctID1`
用 `getFirstEffectId` 给 `AOeq` / `ANmo` / `ANrc`+`Aclf` / `AIta`+`Afla`+`Andt` / `Aesn`
接 `createTemporarySpellEffectOnUnit`；第二批按 `Units\*AbilityFunc.txt` 的
`LightningEffect` / `Targetart` Profile 行给 `AOhw` 接 `createLightningEffect(getAlias)`、
给 `Arpb` / `Ahea` / `Arpl` / `Arpm` 的纯 `createTimedBuff` 补 `"artType": "TARGET"`。
候选来自资产字段行与配置 id 的交集，`Alit` / `Aspl` 等与无对应 art 行的骨架 id
共享条目者按数据纪律不机械接线。两批均不改三分台账 `112 / 212 / 90 = 414`，
只以配置 id 的 FX 绑定数与机制清单为进度尺；逐项实测与剩余边界见
`openspec/changes/archive/2026-12-27-ability-spell-presentation-binding/tasks.md` 第 5 节。

`[已核]` 里程碑归档后的精度续作（2026-12-27）就地记一笔：
`openspec/changes/2026-12-27-ability-precision-continuation` 沿用 414 口径与验收链，
首批按 `useSpecific` 行给 `Atdg`（`Tdg1 每秒伤害`）接 `AURA` 周期伤害形状、
给 `AIlp` / `Aprg`（`Prg6 魔法损失`）补 `subtractMp`，
缺口清单由 124 个 code / 313 行收敛到 124 个 code / 310 行，
三分台账与表现绑定计数均不变。无既有形状的语义字段按数据纪律登记边界，
不据参考项目 handler 存在性反推列含义。

`[已核]` 距离分级续作（2026-12-30）就地记一笔：
`openspec/changes/2026-12-30-ability-range-band-precision` 在 Debian 13 VM 上
以 1.27a `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` /
`UI\WorldEditStrings.txt` 复核 `Tdg1`~`Tdg5`（`DataA`~`DataE`）与
`Eim3`（`DataC`）后，确认 `hostileDotAuras.json` 的 7 条缺口可由
`if` / `f<=` / `f>=` / `getDistanceBetweenLocations` / `getUnitLocation` /
`getUnitCurrentMana` 等**既有注册形状**表达，更正精度续作第二批
「需要按距离分发的条件形状」的判定；仅 `Apl3 灾祸守卫持续时间` 仍为边界。
`[取舍]` 公开效果描述（龙卷风中心与周围建筑的每秒伤害）只作读法旁证，
不据 openwar3 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；三分台账 `112 / 212 / 90 = 414` 不变。

`[已核]` 守卫限时生命形状（2026-12-31）就地记一笔：
`openspec/changes/2026-12-31-ability-ward-duration-shape` 在 Debian 13 VM 上
以 1.27a `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 复核
`Apl3`（`DataC`，灾祸守卫持续时间）与 `Aplu`（`UnitID1`，灾祸守卫单位类型）后，
确认既有 `createUnit` / `createTimedLifeBuff` / `addBuff` 形状齐备，
真正的形状缺口是 AURA 模板没有一次性动作槽；补 `onAddActions` 后
`hostileDotAuras.json` 的语义行缺口清零。
`[取舍]` `onAdd()` 生成守卫是本项目能力生命周期内可表达的一次性挂钩，
不是对 openwar3 handler 触发时机的复刻；不搬运 TS 源码、
不据参考项目 handler 存在性反推 `Data` 列含义、不声明与原版逐帧一致。
三分台账 `112 / 212 / 90 = 414` 不变。

`[已核]` 阈值接线续作（2026-12-31）就地记一笔：
`openspec/changes/2026-12-31-channel-threshold-precision` 用更准确的
「已用 `dataField`」口径复算剩余 309 行 / 122 个 code，并按 1.27a
`Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 复核
`Rpb3`（`DataC`，最小生命要求）与 `Rpb4`（`DataD`，最小魔法要求）后，
更正此前「阈值判定无既有条件形状」的判定：`if` / `f>=` /
`getUnitCurrentHp` / `getUnitCurrentMana` 均已注册。
`Arpb` 的 `heal(A)` / `addMp(B)` 由这两个判据门控，
`Rpb5 施法者所控制的最多单位数量` 仍按数据纪律登记为边界。
`[取舍]` 资产数据下 `DataC` / `DataD` 为 0 即不设门槛，
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；三分台账 `112 / 212 / 90 = 414` 不变。

`[已核]` Replenish 同族阈值批次（2026-12-31）就地记一笔：
`openspec/changes/2026-12-31-replenish-threshold-precision` 按 1.27a
`Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 复核
`Rpb3`（`DataC`，最小生命要求，`useSpecific=Arpb,Arpl`）与
`Rpb4`（`DataD`，最小魔法要求，`useSpecific=Arpb,Arpm`）后，
给 `undeadUnitActives.json` 的 `Arpl` / `Arpm` 用既有
`if` / `f>=` / `getUnitCurrentHp` / `getUnitCurrentMana` 门控
`heal(A)` / `addMp(B)`；`Rpb5` 与 `Rpb6` 已由既有
`bufferManaRequired` 与 `i<` 数量门槛表达，不重复接线。
`[取舍]` 资产数据下 `DataC` / `DataD` 为 0 即不设门槛，
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；三分台账 `112 / 212 / 90 = 414` 不变，
`undeadUnitActives.json` 语义行缺口清零。

`[已核]` Cloak of Flames 阈值批次（2026-12-31）就地记一笔：
`openspec/changes/2026-12-31-cloak-flames-threshold-precision` 按 1.27a
`Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 复核
`Icfm`（`DataB`，每秒消耗魔法）与 `Icfx`（`DataC`，额外魔法要求）后，
给 `precisionAlignedSkeletonClearance.json` 的 `AIcf` 用既有
`createTimedTickingBuff` / `periodicExecute` / `if` / `f>=` /
`getUnitCurrentMana` / `subtractMp` 接周期伤害与魔法阈值。
`[取舍]` 资产数据下 `DataB` / `DataC` 为 0 即不设门槛也不扣魔，
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；不改 P1 骨架计数口径与已迁出的 7 个 id 集合，
三分台账 `112 / 212 / 90 = 414` 不变。

`[已核]` Pulverize 几率阈值批次（2026-12-31）就地记一笔：
`openspec/changes/2026-12-31-pulverize-chance-threshold` 按 1.27a
`Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 复核
`War1`（`DataA`，践踏几率 (%)，取值 25）后，给
`dataDrivenPassives.json` 的 `Awar` 用既有 `if` / `f<` /
`randomBoundedFloat(100)` / `getAbilityDataAsFloat A` 门控
`addBonusDamageDealt(B)`；`generalPassives.json` 的
`AHbh` / `AOcr` / `ANdb` 组是同口径先例，随机源为
`simulation.getSeededRandom()`。
`[取舍]` `War3` / `War4` 缺「部分伤害值」列，按数据纪律登记边界，
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；三分台账 `112 / 212 / 90 = 414` 不变，
20 Hz 锁步确定性与渲染线程状态所有权不变。

`[已核]` Cloud of Fog 共享条目批次（2026-12-31）就地记一笔：
`openspec/changes/2026-12-31-cloud-fog-chance-threshold` 按 1.27a
`Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 确认
`ANrc` 的 `Nrc1` / `Nrc2` 与 `Aclf` 的 `Nsi1`~`Nsi4` 同字母不同义后，
把 `channelAbilities.json` 的 `['ANrc','Aclf']` 拆成两个独立条目，
再给 `Aclf` 用既有 `if` / `f<` / `randomBoundedFloat(100)` /
`getAbilityDataAsFloat B` / `preDamageListenerSetMiss` 接 `Nsi2 失误几率 (%)`。
`[取舍]` 失误挂到 buff 持有者的 pre-damage listener 属本项目可表达口径，
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；随机源为 `simulation.getSeededRandom()`，
三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

`[已核]` Orb of Spells 共享条目批次（2026-12-31）就地记一笔：
`openspec/changes/2026-12-31-orb-spells-chance-threshold` 按 1.27a
`Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 确认
`AIsb` 的 `Iob2`~`Iob4` 与同条目 `AIpb` / `Afak` 同字母不同义后，
把 `unitAttackModifiers.json` 的 `['AIpb','AIsb','Afak']` 拆为
`['AIpb','Afak']` 与 `['AIsb']`，再用既有 `if` / `f<` /
`randomBoundedFloat(100)` / `getAbilityDataAsFloat B` 门控
`addBonusDamageDealt(A)`，接上 `Iob2 击中单位的几率(%)`。
`[取舍]` `Iob3` / `Iob4` 需英雄 / 召唤物目标分类条件，现有条件形状不支持，
登记为边界；不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；随机源为 `simulation.getSeededRandom()`，
三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

`[已核]` 减伤几率共享骨架条目批次（2026-12-31）就地记一笔：
`openspec/changes/2026-12-31-damage-reduction-chance-threshold` 按 1.27a
`Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 确认
`Assk` 的 `Ssk1`~`Ssk5` 语义行后，把
`precisionAlignedBatch4.json` 的 9 id 共享条目拆为
`['Assk']` 与其余 8 个 id，再用既有 `if` / `f<` /
`randomBoundedFloat(100)` / `getAbilityDataAsFloat A` /
`createDamageTakenModificationListener` / `setDamageTakenMultiplier`
接上 `Ssk1 减少伤害几率 (%)`，监听器随 buff 的
`onAddActions` / `onRemoveActions` 挂载与移除。
`[取舍]` 命中后以形状常量倍率 0 表示忽略伤害属本项目可表达口径，
`Ssk2` / `Ssk3` 缺伤害数量形状、`Ssk4` / `Ssk5` 需远程 / 近战
目标分类条件，登记为边界；不据参考项目 handler 存在性反推 `Data` 列含义、
不搬运 TS 源码、不声明与原版逐帧一致；随机源为 `simulation.getSeededRandom()`，
三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

`[已核]` 速度属性共享引导条目批次（2026-12-31）就地记一笔：
`openspec/changes/2026-12-31-speed-stat-buff-wiring` 按 1.27a
`Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 确认
`Apsh` 的 `Hbn1` / `Hbn2` 与 `Auhf` 的 `Uhf1` / `Uhf2` 语义行后，
把 `channelAbilities.json` 的 `['ANsu','Aams','Apsh','Auhf']` 拆为
`['ANsu','Aams']` 与 `['Apsh']` / `['Auhf']`，再用既有
`createNonStackingStatBuff` / `addNonStackingStatBuff` /
`removeNonStackingStatBuff` / `negativeFloat` / `getAbilityDataAsFloat`
接上三条速度字段，stat buff 随 buff 生命周期成对挂载与移除。
`[取舍]` `MVSPDPCT` / `ATKSPD` 是既有枚举名，减少量取负极属本项目
可表达口径；`Uhf2 每秒伤害` 需周期伤害与作用域判定，登记为边界；
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

`[已核]` 目标分类条件形状批次（2026-12-31）就地记一笔：
`openspec/changes/2026-12-31-unit-classification-condition-shape` 按 1.27a
`Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 确认 `AIsb` 的
`Iob3` / `Iob4` 语义行后，新增 `ABConditionIsUnitHero` /
`ABConditionIsUnitSummoned` 两个顶层条件类型并注册
`isUnitHero` / `isUnitSummoned`，再用既有 `storeValueLocally` /
`randomBoundedFloat` / `getStoredFloatByKey` / `and` / `not` / `f<`
接上两条分类几率，三条分类互斥且共用一次播种随机数。
`[取舍]` 一次播种随机数 + 三类互斥比较属本项目可表达口径，
`Iob5 允许攻击索引` 仍无既有形状，登记为边界；
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；热更 Java 25 语法子集与 H1/H2/H3/H4 不变，
三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

`[已核]` 硬化皮肤伤害数量批次（2026-12-31）就地记一笔：
`openspec/changes/2026-12-31-hardened-skin-damage-shape` 按 1.27a
`Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 复核
`Assk`（Hardened Skin）的 `DataA1=100` / `DataB1=3` / `DataC1=12` 后，
新增 `ABActionDamageTakenModificationReduceDamage` 并注册
`reduceDamageTaken`，把 `Ssk1` 门控的动作由「伤害倍率置 0」修正为
「按 `Ssk3` 减少伤害且不低于 `Ssk2`」，数值一律经数据回调读取。
`[取舍]` 用 `bonusDamage` 承载减少后的伤害值属本项目可表达口径，
`Ssk4` / `Ssk5` 需远程 / 近战目标分类，登记为边界；
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；热更 Java 25 语法子集与 H1/H2/H3/H4 不变，
三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

`[已核]` 硬化皮肤远程近战分类批次（2026-12-31）就地记一笔：
`openspec/changes/2026-12-31-hardened-skin-range-classification` 按 1.27a
`Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 确认
`Assk` 的 `Ssk4` / `Ssk5` 与 `DataD1=1` / `DataE1=1` 后，
用既有 `isTriggeringDamageRanged` / `getAbilityDataAsBoolean` /
`bool` / `and` / `or` / `not` 组合接上两条分类列，
不新增 Java 类型，数值一律经数据回调读取。
`[取舍]` 用既有远程判定表达两类伤害属本项目可表达口径，
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；三分台账 `112 / 212 / 90 = 414`
与骨架计数 90 不变。

`[已核]` 毒与减速法球共享条目批次（2026-12-31）就地记一笔：
`openspec/changes/2026-12-31-poison-slow-stat-buff-wiring` 按 1.27a
`Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 确认
`Poi2` / `Poi3` 与 `Spo2` / `Spo3` 同字母不同义后，把
`unitAttackModifiers.json` 的 `['Apoi','Apo2','Aven','Aspo']` 拆为
`['Apoi','Apo2','Aven']` 与 `['Aspo']`，再用既有
`createNonStackingStatBuff` / `addNonStackingStatBuff` /
`removeNonStackingStatBuff` / `negativeFloat` / `getAbilityDataAsFloat`
接上四条因素列，stat buff 随 buff 生命周期成对挂载与移除。
`[取舍]` `negativeFloat` 把因素取负后作为 `ATKSPD` / `MVSPDPCT` 的
值属本项目可表达口径，`Poi4` / `Spo4` 叠加类型登记为边界；
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；三分台账 `112 / 212 / 90 = 414`
与骨架计数 90 不变。

`[已核]` Soul Burn 攻击间隔与属性削减批次（2027-01-01）就地记一笔：
`openspec/changes/2027-01-01-soul-burn-stat-buff-wiring` 按 1.27a
`Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 确认
`ANso`（Firelord - Soul Burn）的 `Nso2`~`Nso5` 与
`DataB1=1` / `DataC1=0.5` / `DataD1=0` / `DataE1=0` 后，
把 `heroAbilityCompletion.json` 的 `periodicExecute.delaySeconds`
由 `rawFloat 1` 改为 `getAbilityDataAsFloat B`，并用既有
`createNonStackingStatBuff` / `removeNonStackingStatBuff` /
`negativeFloat` / `getAbilityDataAsFloat` 配合 `ALLATKPCT` /
`MVSPDPCT` / `ATKSPD` 接上三条削减列，stat buff 随 buff 生命周期
成对挂载与移除，不新增 Java 形状。
`[取舍]` `negativeFloat` 把削减值取负后作为百分比 / 速度 buff 的值
属本项目可表达口径，`DataB` 与既有字面量同值不作为语义依据，
`Poi4` / `Spo4` 叠加类型仍登记为边界；
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；热更 Java 25 语法子集与 H1/H2/H3/H4 不变，
三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

`[已核]` 毒法球叠加类型批次（2027-01-01）就地记一笔：
`openspec/changes/2027-01-01-poison-stacking-key-shape` 按 1.27a
`Units\AbilityMetaData.slk` / `Units\AbilityData.slk` /
`UI\WorldEditStrings.txt` 确认 `Poi4` / `Spo4` 为
`type=stackFlags`、四个目标 code 的 `DataD1=1`
与 `DAMAGE` / `MOVEMENT` / `ATTACKRATE` / `KILLUNIT` 四标签顺序后，
新增 `ABCallbackGetStackingKeyFromAbilityData` 并注册
`getStackingKeyFromAbilityData`，把两个毒球条目的四处
`getAllowStackingKey` 换成按 `dataField D` 位判定叠加键的形状，
不改动 `CUnit` 的既有 buff 合并链路。
`[取舍]` 1 / 2 / 4 / 8 位序由四标签顺序与 `ANpa` 的 `DataD1=8`
推定，`stackFlags` 的按攻击者叠加完整行为仍登记为边界；
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；热更 Java 25 语法子集与 H1/H2/H3/H4 不变，
三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

`[已核]` Parasite 的 KILLUNIT 位批次（2027-01-01）就地记一笔：
`openspec/changes/2027-01-01-parasite-killunit-behavior` 按 1.27a
`Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 确认
`ANpa`（Parasite）的 `DataA1=5` / `DataD1=8` / `DataE1=1` /
`UnitID1=ncfs` / `BuffID1=BNpa,BNpm` 后，新增
`ABConditionIsStackingFlagSet` 并注册 `isStackingFlagSet`，
把 `complexSummons.json` 的施法即召唤近似改成
ticking buff 毒伤害、成对 stat buff 与
`createDeathReplacementEffect` / `addDeathReplacementEffect`，
以 `dataField D` 的 `KILLUNIT` 位门控宿主死亡后按 `DataE`
召唤 `UnitID1` 单位，不改 `CUnit` 既有死亡替代分发链路。
`[取舍]` 1 / 2 / 4 / 8 位序由四标签顺序与 `ANpa` 的
`DataD1=8` 推定，`stackFlags` 的按攻击者叠加、
毒 dot 非致命与不可驱散仍登记为边界；
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；热更 Java 25 语法子集与 H1/H2/H3/H4 不变，
三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

`[已核]` 速度因素共享条目批次（2027-01-01）就地记一笔：
`openspec/changes/2027-01-01-slow-factor-shared-entries` 按 1.27a
`Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 确认
`ACtc` 的 `Ctc2`~`Ctc4` 与 `Aliq` 的 `liq2`~`liq4`、
`Acor` 的 B / C 列为 `-` 后，把
`areaWaveAbilities.json` 的 `['ACbf','ACtc']` 与
`dataDrivenPassives.json` 的 `['Acor','Aliq']` 按 code 拆开，
再用既有 `f+` / `createNonStackingStatBuff` /
`removeNonStackingStatBuff` / `negativeFloat` /
`getAbilityDataAsFloat` 接上五条列，stat buff 随 buff 生命周期
成对挂载与移除，不新增 Java 形状。
`[取舍]` `negativeFloat` 把因素取负后作为 `ATKSPD` / `MVSPDPCT`
的值属本项目可表达口径，`liq4` 修理允许仍登记为边界；
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；热更 Java 25 语法子集与 H1/H2/H3/H4 不变，
三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

`[已核]` 冰霜吐息波与修理边界批次（2027-01-01）就地记一笔：
`openspec/changes/2027-01-01-breath-of-frost-wave-and-repair-boundaries`
按 1.27a `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 确认
`ACbf` 的 `DataC1=800` / `DataD1=150` / `DataE1=7`
与 `Aliq` 的 `liq4=0` 后，用既有
`createLocationFromOffset` / `getAngleBetweenLocations` /
`iterateUnitsInRangeOfLocationMatchingCondition` /
`createTimedTickingBuff` 接上 `Ucs3` / `Ucs4` / `Nbf5` 三条列，
不新增 Java 形状。
`[参考缺口]` `Ucs2 最大伤害` 需技能级累计伤害上限形状
（既有 `getTotalDamageDealt` 是单次攻击伤害结果），
`liq4 修理允许` 需 `CAbilityRepair` 目标检查可读取的
禁止被修理状态与对应 abilitybuilder 动作；
`disableWorkerAbilities` 是变形语义、`addTargetAllowed` 改 level data，
都不能冒充这两条接缝。
`[取舍]` 两段范围表达「波」属本项目可表达口径；
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；热更 Java 25 语法子集与 H1/H2/H3/H4 不变，
三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

`[已核]` 狂热 DoT 与云雾调整批次（2027-01-01）就地记一笔：
`openspec/changes/2027-01-01-unholy-frenzy-dot-and-cloud-fog-adjustments`
按 1.27a `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 确认
`Auhf` 的 `Uhf2=4`、`Aclf` 的 `Nsi3` / `Nsi4` 为 0 后，
把 `Auhf` 的 `createTimedBuff` 换成同槽兼容的
`createTimedTickingBuff` 并以 `periodicExecute` +
`damageTarget(getAbilityDataAsFloat B)` 接每秒伤害，
给 `Aclf` 的 `createTimedBuff` 补
`MVSPDPCT` / `ATKSPD` 两组非叠加属性 buff 与成对移除，
不新增 Java 形状、不改既有失误几率监听器。
`[取舍]` `Aclf` 的调整列取值为 0、`negativeFloat` 作为百分比 /
速度 buff 的值属本项目可表达口径；
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；热更 Java 25 语法子集与 H1/H2/H3/H4 不变，
三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

`[已核]` 地震与防御速度因素批次（2027-01-01）就地记一笔：
`openspec/changes/2027-01-01-earthquake-and-defend-speed-factors`
按 1.27a `Units\AbilityMetaData.slk` / `Units\AbilityData.slk` 确认
`AOeq` 的 `Oeq1=0.5` / `Oeq3=0.75` 与 `AIdd` 的
`Def3` / `Def4` 为 0 后，把 `AOeq` 的
`periodicExecute.delaySeconds` 换成 `getAbilityDataAsFloat A`
并以其 `createTimedBuff` 挂 `MVSPDPCT` 减速 buff，
给 `AIdd` 的 `onAddAbility` / `onRemoveAbility` 补
`MVSPDPCT` / `ATKSPD` 两组 stat buff 与成对移除，
不新增 Java 形状、不改既有伤害修改 / 偏转监听器。
`[取舍]` `AIdd` 调整列取值为 0、`negativeFloat` 作为百分比 /
速度 buff 的值属本项目可表达口径；`Oeq4 最终区域` 需波机制接缝、
`Ncr5` / `Ncr6` 仅限信息面板，仍登记为边界；
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；热更 Java 25 语法子集与 H1/H2/H3/H4 不变，
三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

`[已核]` openwar3 分派层总纲与注册表契约（2027-01-01）就地记一笔：
`openspec/changes/2027-01-01-openwar3-ability-dispatch-module` 把
`KNOWN_ABILITIES` / `SPELL_HANDLERS` / `SpellApi` / `applySpellEffect`
映射到本项目的 `useSpecific` 语义列、abilitybuilder 词汇与
`CAbilityData.getAbilityType` 按 `code` 查表，不改三路注册语义、
不复制 TS 源码；派生 5 个按原语组划分的子 change，
完成判据为分派层对齐而非缺口行数清零。
派生第 1 项 `2027-01-01-dispatch-registry-entry` 以
`AbilityDispatchRegistryContractTest` 固化 33 文件 / 174 条目 /
302 个去重 id、代表性原语注册与 `readSLKTag("code")` 分派键。
`[取舍]` 静态文本断言只固化分派键形态，不把注册覆盖当成行为完成；
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；三分台账 `112 / 212 / 90 = 414`
与骨架计数 90 不变。

`[已核]` 数值与效果原语子模块（2027-01-01）就地记一笔：
`openspec/changes/2027-01-01-dispatch-numeric-and-effect-primitives`
按 1.27a 资产确认 `Amim` 的 `mim1=0`、`Aeth` 的 `Eth1=1` 后，
给 `Amim` 补魔法伤害倍率监听器与成对移除，
把 `Aeth` 的 `MORPH_IMMUNE` 条件改为 `and(A,B)`，
沿用 `getAbilityDataAsFloat` / `getAbilityDataAsBoolean` 既有形状，
不新增 Java 形状。
`[取舍]` `and` 组合保留 `Eth2` 口径，不据参考项目 handler
存在性反推 `Data` 列含义、不搬运 TS 源码、不声明与原版逐帧一致；
三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

`[已核]` 效果原语子模块（2027-01-01）就地记一笔：
`openspec/changes/2027-01-01-dispatch-damage-effect-primitives`
按 1.27a 资产确认 `Amfl` 的 `mfl3=90` / `mfl4=50` / `mfl5=12` 后，
把 `delaySeconds` 换成 `getAbilityDataAsFloat E`，并以
`isUnitHero` + `fMin` 接上单位 / 英雄最大伤害上限，
沿用既有形状、不新增 Java 形状。
`[取舍]` `fMin` 夹到既有 `mfl1` 伤害值属本项目可表达口径，
`mfl2` / `mfl6` 仍登记为边界；不据参考项目 handler 存在性
反推 `Data` 列含义、不搬运 TS 源码、不声明与原版逐帧一致；
三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

`[已核]` 状态与控制原语子模块（2027-01-01）就地记一笔：
`openspec/changes/2027-01-01-dispatch-state-and-control-primitives`
按 1.27a 资产确认 `Asta` 的 `Sta1=10` / `Sta3=400` / `Sta4=6` 后，
把 4-id 共享守卫条目按 code 拆开，以 `createTimedBuff` 的
`onExpireActions` + `addStunBuff` + 范围迭代接上三列，
沿用既有形状、不新增 Java 形状。
`[取舍]` 到期触发与 `Bsta` 复用属本项目可表达口径，
`Sta2 侦察范围` 需视野修饰形状仍登记为边界；
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；三分台账 `112 / 212 / 90 = 414`
与骨架计数 90 不变。

`[已核]` 复合机制与召唤原语子模块（2027-01-01）就地记一笔：
`openspec/changes/2027-01-01-dispatch-composite-and-summon-primitives`
按 1.27a 资产确认 `ANin` / `AUin` 的 `Uin1=50` 与 `Area1=250` 后，
给共享条目追加 `iterateUnitsInRangeOfLocationMatchingCondition`
与 `damageTarget(getAbilityDataAsFloat A)`，
沿用既有召唤链与范围形状、不新增 Java 形状。
`[取舍]` 落地点范围伤害属本项目可表达口径，
`ANdo Ndo1` 需持续伤害 tick 形状仍登记为边界；
不据参考项目 handler 存在性反推 `Data` 列含义、不搬运 TS 源码、
不声明与原版逐帧一致；三分台账 `112 / 212 / 90 = 414`
与骨架计数 90 不变。

`[已核]` 三档难度档位子模块（2027-01-01）就地记一笔：
`openspec/changes/2027-01-01-melee-ai-difficulty-profile`
按 `openwar3/docs/melee-ai.md:243` 的 Easy 脚本守卫 /
Insane 引擎项 / Normal 缺席形态，新增
`CMeleeAIDifficultyProfile` 只读档位与契约单测，
周期按 20 Hz 固定步长换算，不引入独立随机流或线程调度。
`[取舍]` 档位数值为设计推断、标 `[待核]`，
不改采集或迷雾结算；不据参考项目 handler 存在性反推
`Data` 列含义、不搬运 TS 源码、不声明与原版逐帧一致；
三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

`[已核]` 四族端口子模块（2027-01-01）就地记一笔：
`openspec/changes/2027-01-01-melee-ai-race-ports`
按 `openwar3/src/ai/plus/races.ts:41`、`:175`、`:794` 的
`PlusStrategy` 形态与 `rifles` 可核验示例，新增
`CMeleeAIRacePort` 只读四族端口与契约单测，
扩张时钟按 20 Hz 换算、未知 ordinal 兜底。
`[取舍]` 权重与时钟除示例外为 tuning、标 `[待核]`，
端口不下命令、不改结算；不据参考项目 handler 存在性反推
`Data` 列含义、不搬运 TS 源码、不声明与原版逐帧一致；
三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

`[已核]` 决策分层子模块（2027-01-01）就地记一笔：
`openspec/changes/2027-01-01-melee-ai-decision-layers`
按 `openwar3/src/ai/casting.ts:44`、`:75` 与
`src/ai/plus/targeting.ts` 的形态，新增
`CMeleeAIDecision` 只读三 pass 周期门与
naive / sound / expert 瞄准层级、AoE 保守门槛，
不改 `CSimulation.update()`、不引入独立随机流。
`[取舍]` 层级与门槛为设计推断、标 `[待核]`；
不据参考项目 handler 存在性反推 `Data` 列含义、
不搬运 TS 源码、不声明与原版逐帧一致；
三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

`[已核]` AI 玩家控制器子模块（2027-01-01）就地记一笔：
`openspec/changes/2027-01-01-melee-ai-player-state`
按 `openwar3/docs/melee-ai.md:548` 与
`src/ai/aiPlayer.ts:246` 的不作弊口径，新增
`CMeleeAIPlayer` 并在 `JassAIEnvironment.startAI`
按电脑槽位登记，周期门累计决策但不抽取播种随机流。
`[取舍]` human 端口兜底、控制器不下命令，
完整命令门与主循环驱动仍登记为边界；
不据参考项目 handler 存在性反推 `Data` 列含义、
不搬运 TS 源码、不声明与原版逐帧一致；
三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

`[已核]` 联机槽位子模块（2027-01-01）就地记一笔：
`openspec/changes/2027-01-01-melee-ai-lan-slots`
按 `openwar3/docs/melee-ai.md:398`、`:243`、`:548` 的地图发牌、
三档难度与不作弊共用门形态，新增 `CMeleeAILanSlot`
只读槽位契约与 `COMPUTER && PLAYING` 判据、契约单测，
不改 `shared` / `server` 协议、不下命令。
`[取舍]` 完整命令门与主循环驱动仍登记为边界；
不据参考项目 handler 存在性反推 `Data` 列含义、
不搬运 TS 源码、不声明与原版逐帧一致；
三分台账 `112 / 212 / 90 = 414` 与骨架计数 90 不变。

## 9. 源码定位

- `openwar3/docs/abilities-audit.md:1`、`openwar3/docs/spell-fx.md:23,32,243,292,299`
- `openwar3/src/sim/spells.ts:38,1814`、`openwar3/src/data/abilities.ts:680`、`openwar3/src/sim/world.ts:22099`
- `core/src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/data/CAbilityData.java:79`
- `core/assets/abilityBehaviors/precisionAlignedBatch4.json`、`precisionAlignedBatch5.json`
- `tools/warsmash.py:1321-1375`、`core/src/com/etheller/warsmash/util/WarsmashConstants.java:56`
- `docs/explanation/ability-registration.md` 第五节、`docs/explanation/feature-completeness.md`

## See also

- Tutorial → [快速开始](../../getting-started/quickstart.md)
- How-to → [加载测试地图](../../getting-started/run-a-map.md)
- Reference → [只读参考项目清单与任务矩阵](../../references/UPSTREAM.md)
- Explanation → [openwar3 技能语义注册表与分派](../openwar3/details/01-技能语义注册表与分派.md)
