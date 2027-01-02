# Proposal

## Why

`2027-01-01-openwar3-ability-dispatch-module` 与
`2027-01-01-openwar3-melee-ai-module` 归档后，VM 局域网建房间实测
（AITEST / `(2)EchoIsles.w3x` / `COMPUTER_INSANE`）命中
`WarsmashGdxMapScreen - Loaded`，但 `war3map.j` 初始化创建单位时抛
`JassException`：

```
Caused by: NullPointerException: Cannot invoke "String.toLowerCase()" because "orderIdString" is null
  OrderIdUtils.getOrderId(OrderIdUtils.java:37)
  CAbilityAbilityBuilderGenericActive.<init>(...:99)
  ... CUnitData.addDefaultAbilitiesToUnit(...:373)
  ... JassNative760_RemoveDestructable.call(...:276)
```

`CAbilityAbilityBuilderGenericActive` 与 4 个 `*Simple` 能力构造器
无条件调用 `OrderIdUtils.getOrderId(config.getCastId())`，而 `castId`
来自 `abilityBehaviors/*.json` 中 `ids[]` 元素的 `castId` 字段
（`AbilityBuilderDupe` / `AbilityBuilderConfiguration`）。全量扫描
`core/assets/abilityBehaviors/*.json`：217 个 `NORMAL_*` ids 中
167 个缺 `castId`；既有 50 个 `castId` 都是小写 order 字符串。

在 VM 上以 1.27a 正版资产只读复核：`Units\AbilityData.slk` 的
95 列中没有 order / castId 列（`comments` 是英文技能描述）；
`Units\AbilityMetaData.slk` 的 `aord` / `aoru` / `aoro` / `aorf`
（`field=Order` / `Unorder` / `Orderon` / `Orderoff`，`type=orderString`，
`slk=Profile`）只定义字段、不存能力取值；
`Units\UnitAbilities.slk`、`Units\CommandStrings.txt`、
`Units\MiscData.txt`、`UI\MiscData.txt`、
`UI\SoundInfo\AbilitySounds.slk`、`UI\TriggerData.txt`
均无 ability code → order 字符串映射表。合法 order 名全集是
`core/src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/orders/OrderIds.java`
的 715 个字段名（源自 Wurst / WaterKnight 权威 order id 列表），其中 421 个为小写字母开头；既有 50 个 `castId` 全部取自该子集，
`UI\WorldEditStrings.txt` 的 289 个 `WESTRING_UNITORDER*_*` 键后缀
是其 UI 提示子集。

把 `AbilityData.slk` 的 `comments` 尾部规范化后与这 421 个字段名精确匹配：167 个中 **69 个唯一命中且可核验**（如 `AOeq`
`Farseer - Earthquake` → `earthquake`、`ANpa` `Parasite` →
`parasite`、`Asta` `Stasis Trap` → `stasistrap`）；
715 全集下另有 9 个唯一命中落在下划线开头的内部 order 名，
按更严格口径同样登记边界；52 个只能子串模糊匹配，46 个完全无对应（多为
`On Fire` / `Flag` / `Sell Item` / `SightBonus` 等占位或物品能力，
War3 本身无施法 order）。仓库历史中这些 `precisionAlignedBatch*`
文件创建时就没有 `castId`，属既有缺口而非丢失。

Milestone: 2026-12-27-ability-completion-milestone（已归档，见
`openspec/changes/archive/` 下同名目录；本 change 沿用其 D1 台账口径、
D2 派生契约与 D4 验收链，不再回写活动派生清单）。

## What Changes

- 对 69 个可核验 code 的 `ids[]` 元素补 `castId`，取值严格等于
  `OrderIds.java` 中唯一匹配的字段名；逐条以
  `AbilityData.slk` 的 `alias` / `comments` 为锚，不凭技能名猜列、
  不发明数值。
- 其余 98 个 code 保持 `castId` 缺省，按数据纪律登记边界；
  在 6 处能力构造器允许缺省：`CAbilityAbilityBuilderGenericActive`
  与 4 个 `*Simple` 类把 `castId == null` 时 `orderId` 置 0
  （等价于 `OrderIdUtils.getOrderId` 对未知字符串返回 0），
  `CAbilityAbilityBuilderActiveToggle` 的 `uncastId` 对齐
  `GenericActive` 既有的 `if (config.getUncastId() != null)` 先例。
  不改 `OrderIdUtils`、不改 `CAbilityData` 按 `code` 查表语义。
- 新增解析契约单测覆盖：69 个补齐值与 `OrderIds` 反射字段名一致、
  全量 `castId` 均落在合法 order 名集合、缺省数量 98 及
  「无 castId 时 orderId 为 0」的形状断言。
- 行为变化时同步 `docs/explanation/ability-registration.md` 与
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`
  （编号只增不重排），沿用里程碑 D4 验收链并登记剩余边界。
- 本 change 不改门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，
  不新增 `tools/checks/check_*.py`，不改 414 台账口径、
  不启用 `abilities_main`、不引入未播种 RNG 或墙钟时间。

## Capabilities

### New Capabilities

- `abilitybuilder-cast-id-evidence`: 从 1.27a 资产与本项目
  `OrderIds` 权威集合取证 castId 的判据、69 个可核验取值、
  98 个缺省边界、6 处构造器的缺省容错形状与统一验收链。

### Modified Capabilities

<!-- 无既有 capability 的需求级变化；本变更以新增能力承载本批取证契约。 -->

## Impact

- 触及 simulation / 锁步确定性：6 处构造器只把 null 转换为 `orderId=0`，
  不新增类型、字段、方法或签名，不新增 lambda / 方法引用 / switch，
  符合可热更 Java 25 语法子集与 H1/H2/H3/H4；20 Hz 固定步长、
  渲染线程状态所有权与 `CSimulation` 状态访问路径不变。
- 支持的 War3 资产版本：语义来源为 1.27a `Units\AbilityData.slk` /
  `Units\AbilityMetaData.slk` / `UI\WorldEditStrings.txt`，
  不假设 1.33+ 模型格式或 Lua。
- 许可与来源边界：openwar3 为 MIT 只读参考（`AGENTS.md:144` 的
  "Warsmash: study, don't lift"），本项目 AGPL-3.0 下不搬运 TS 源码、
  不引入新依赖；其 docs 结论标 `[待核]`。
- 冻结边界：不新增 `tools/checks/check_*.py`、不改 `check_all.py` 自动发现与
  16 项门禁数量 / 8 评审维度 / CI 步骤 / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线；资产 SLK、临时 ini 与运行日志不入库；
  远端同步仍归程序员手动。
