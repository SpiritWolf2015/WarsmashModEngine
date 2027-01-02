# Design

## Context

见 proposal.md 的 Why：VM 实战冒烟因 `castId` 缺省触发
`OrderIdUtils.getOrderId(null)` 的 NPE，1.27a 资产复核确认
没有 ability code → order 字符串映射表，合法 order 名全集是
`OrderIds.java` 的 715 个字段名。既有 `GenericActive` 的
`unorderId` / `autoCastOnId` / `autoCastOffId` 均已用
`if (... != null)` 保护，只有 `castId` 无条件解引用；
4 个 `*Simple` 类复制了同一段构造器逻辑。
`2027-01-01-earthquake-and-defend-speed-factors` 的验收记录已把
`orderIdString` 异常列为既有 VM / 地图问题、非配置变更引入，
本 change 首次给出其根因与可核验收敛口径。

## Goals / Non-Goals

**Goals:**

- 给 69 个可核验 code 补 `castId`，逐条以
  `AbilityData.slk` 的 `alias` / `comments` 与 `OrderIds` 字段名
  唯一匹配为锚；其余 98 个登记边界、不编造。
- 6 处构造器允许缺省且不改变已有 50 个 `castId` 的语义，
  沿用里程碑 D4 验收链并报告门禁、覆盖率 / 变更行门禁与地图冒烟实测。
- 新增契约单测把「合法 order 名集合」「69 个取值」「98 个缺省」
  钉成机械可校验事实。

**Non-Goals:**

- 不新增生产 Java action / callback / condition / 模板类型，
  不改 `CAbilityData` 按 `code` 查表语义，不改 `OrderIdUtils`、
  不改共享行、不启用 `abilities_main`、不新增门禁脚本、
  不搬运 openwar3 的 TS 源码。
- 不为 98 个无资产锚的 code 推断或兜底 order 名；
  不把 `orderId=0` 冒充为与 War3 逐帧一致的施法行为。
- 不改 414 台账口径、三分计数与骨架计数口径；
  不设数值阈值、不虚构通过结论。

## Decisions

### D1 code 集合与取证口径

沿用已归档里程碑 D1 的 414 个资产 code 与 `112 + 212 + 90 = 414`
三分口径。本批不拆条目、不改 code 归属，只改 `ids[]` 元素的
`castId` 字段，因此 `behavior_ids` / `todo` / 表现绑定计数不变。

取证链（VM 1.27a 正版资产，只读）：

1. `Units\AbilityData.slk`（95 列）取 `alias`（X1）/ `comments`（X3）；
   167 个缺 `castId` 的 code 中 160 个有行。
2. `UI\WorldEditStrings.txt` 的 289 个 `WESTRING_UNITORDER*_*`
   键后缀是 order 名的 UI 提示子集；`OrderIds.java` 的
   715 个 `public static final int` 字段名是本项目权威全集，
   其中 421 个为小写字母开头。既有 50 个 `castId` 全部取自
   小写字母开头子集，故本批取证限定该 421 个字段名：
   715 全集下 78 个唯一精确命中中，另 9 个落在
   下划线开头的内部 order 名（如 `_plaguetoss` / `_exhume`），
   按更严格口径与其余 89 个无命中 code 一同登记边界。
3. 规范化规则：`comments` 去掉 `Race - ` 前缀取最后一段，
   小写化并去掉非 `[a-z0-9]` 字符，与 `OrderIds` 字段名的小写
   规范化形式做**精确相等**匹配；仅当候选唯一时采纳。
4. 69 个唯一命中分布：`areaWaveAbilities.json` 5、
   `channelAbilities.json` 5、`complexSummons.json` 9、
   `heroAbilityCompletion.json` 2、`itemAbilityActives.json` 6、
   `morphAbilities.json` 3、`precisionAlignedAbilities.json` 8、
   `precisionAlignedBatch4.json` 7、`precisionAlignedBatch5.json` 17、
   `remainingAreaAbilities.json` 1、`summonedWards.json` 3、
   `unitStateAbilities.json` 3（合计 69）。
   子串模糊匹配 52 个、完全无对应 46 个与 9 个下划线开头候选一律不采纳。

`Units\AbilityMetaData.slk` 的 `aord`（`field=Order`, `slk=Profile`,
`type=orderString`, `index=-1`）说明 World Editor 允许为自定义能力
覆盖 order string，但基础 MPQ 不存每个 code 的取值，
因此不能作为逐 code 取值来源；这是 98 个 code 登记边界的依据。

### D2 文件集合：本 change 独占

| 类别 | 文件 |
|---|---|
| 配置（12） | `core/assets/abilityBehaviors/` 下 D1 列出的 12 个 json |
| 生产 Java（6） | `CAbilityAbilityBuilderGenericActive.java`、4 个 `*Simple.java`、`CAbilityAbilityBuilderActiveToggle.java`（均在 `core/src/.../abilitybuilder/ability/`） |
| 单测（1） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/parser/AbilityBuilderCastIdContractTest.java`（新增） |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |
| 四件套 | `openspec/changes/2027-01-02-abilitybuilder-cast-id-evidence/` |

该集合不与任何活动 change 的文件集合相交。共享行
（`CODEBUDDY.md`、根 `build.gradle`、`settings.gradle`、
`.github/workflows/ci.yml`、`tools/check_all.py`）一律不动。

### D3 缺省容错形状

6 处构造器沿用既有 `if (config.getUncastId() != null)` 的写法：

```java
if (config.getCastId() != null) {
	orderId = OrderIdUtils.getOrderId(config.getCastId());
}
```

`orderId` 是未显式初始化的 `int` 字段，Java 保证其初值为 0；
`CAbilityAbilityBuilderActiveToggle` 的 `unorderId` 同样改为
`if (config.getUncastId() != null) { ... }`。
`0` 是 `OrderIdUtils.getOrderId` 对未知字符串既有返回值，
也是 `GenericActive` 中 `unorderId` / `autoCastOnId` 的初值，
不是新发明的哨兵。改动只在构造期赋值，不新增字段、方法或类型，
不影响 `CAbilityData.createAbility` 的分派与 20 Hz 固定步长。

`[取舍]` `Aatk` → `attack` 与 `Amov` → `move` 属通用命令 order，
其 `comments` 与 `OrderIds` 字段名精确相等、可核验，但绑定后
`innerCheckCastOrderId(orderId == getBaseOrderId())` 可能命中通用命令；
本批按取证口径采纳并在验收记录注明，不声称与原版逐帧一致。

### D4 参考项目对照（矩阵 T2）

按 `docs/references/UPSTREAM.md` 矩阵 T2，逐条给出借鉴 / 不借鉴 /
许可理由与可核验锚：

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 逐 code 语义注册表与数值分离 | `openwar3/src/sim/spells.ts:1814`、`openwar3/src/data/abilities.ts:680` | 按 base `code` 查表、配置与数值分离的纪律 | 不复制约 200 个 handler 体；本项目按 `code` 查表分派 |
| 数据纪律 | `openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按 `useSpecific` 读 `Data` 列、不凭技能名猜列、不发明数值 | `AGENTS.md:144` 的「Warsmash: study, don't lift」划定只读边界；其 docs 结论标 `[待核]` |
| 统一分派入口 | `openwar3/src/sim/world.ts:22099` | 施法 / 投射物命中 / orb / 自动施法复用同一入口的分发形态 | 不改 `CAbilityData.getAbilityType()` 的按 `code` 查表语义 |
| 缺省容错 | `AbilityBuilderConfiguration.java:47-50`、`CAbilityAbilityBuilderGenericActive.java:100-106` | 配置字段可缺省、构造器先判空再转换的既有先例 | 不引入可选类型 / 新抽象；沿用项目内既有写法 |

结论落回 `docs/porting/comparison/01-技能完成度与openwar3对照.md`
的既有篇目（就地刷新正文与锚、编号只增不重排），
不新建 token、不改矩阵。

### D5 验收链

沿用已归档里程碑 D4：本机
`python tools/checks/check_java_format.py --base origin/main` /
`python tools/checks/check_openspec.py` / `python tools/check_all.py` /
`openspec validate <change> --strict` / `openspec validate --all --strict`
→ 本地提交并报告 hash（明确**未推送**）→ 按 VM 同步口径全量同步到
Debian 13 XFCE VM → 定向单测真红真绿 →
`warsmash.py test --lite` / `./gradlew build` /
`warsmash.py verify --skip-build` → 地图加载冒烟与局域网房间复验。
日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## Risks / Trade-offs

- 69 个取值来自 `comments` 字符串规范化匹配，不是 Game.dll 内部表；
  唯一匹配与 `OrderIds` 字段名双重约束把误配风险压到最低，
  但不声称与 1.27a 客户端内部 order 绑定逐条一致。
- 98 个缺省能力得到 `orderId=0`，可消除构造期 NPE，
  但它们本就无施法命令，不因此获得新的施法行为。
- 生产 Java 改动受 `check_java_format.py` 增量 ratchet 与
  Java 热更语法子集约束；6 个文件均为既有手写文件、
  改动限于构造器赋值表达式，不触碰 H1/H2/H3/H4。
