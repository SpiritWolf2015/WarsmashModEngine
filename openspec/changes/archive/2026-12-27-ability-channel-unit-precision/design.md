# Design

## Context

按里程碑 design D1 只读复算：以 `/tmp/alias_code.tsv` 的 414 个 distinct code 为唯一全集，
分类优先级「Java 硬编码 → 骨架 → 近似接线」得 `112 + 205 + 97 = 414`。
205 个近似接线分布在 29 个 `abilityBehaviors` 文件，每个 code 唯一归属、无重复注册；
按里程碑 D3 的实际文件归属，P4 取得其中 14 个文件、**65 个 code**，与 P2（85 个）、P3（55 个）不相交。
`humanUnitActives.json` 的 `Bmil` 与 `undeadUnitActives.json` 的 `ushd` 不在 414 个资产 code 内
（以配置文件全集统计会得 207 个近似接线，属 D1 口径陷阱），不计入本组 code 集合。

`docs/porting/openwar3/details/01-技能语义注册表与分派.md` 给出：`KNOWN_ABILITIES`
（`openwar3/src/data/abilities.ts:680`）注释指出 `Rng1` / `Area1` 无法区分点目标与单位目标，
要读能力自身 Ubertip；谁能被击中由 `targs1` 统一在 `src/sim/targeting.ts` 判定，
handler 不手写 `if (t.flying) continue`。`SpellApi.launchWave`（`openwar3/src/sim/spells.ts:38`）
把波前抵达单位时再调 handler 的复合机制收口，本组 `areaWaveAbilities.json` 与
`channelAbilities.json` 的近似形状与之对照。对照篇还指出 302 个配置 id 中只有 45 个带任意
FX / 表现类动作，表现绑定属 P5，不在本组计数为完成。

## Goals / Non-Goals

**Goals:**

- 以 65 个 code 为唯一输入，逐条确认语义并把可表达者升级为数据驱动的完整行为。
- 保持 P4 文件集合与 P2/P3 不相交，沿用里程碑 D4 验收链，归档前回写里程碑派生清单。
- 如实登记未升级 code 的精度边界，目标类型与命中判据沿用既有数据驱动分工。

**Non-Goals:**

- 不把 65 个 code 一次性全部升级；无语义行或模板形状缺口者保持近似接线并登记边界。
- 不做画面表现绑定（P5 串行收尾）、不改生产 Java、不改共享行、不启用 `abilities_main`、
  不新增门禁脚本、不搬运 openwar3 的 TS 源码、不改 `CAbilityData` 分派链路。

## Decisions

### D1 code 集合：65 个近似接线（按文件唯一归属）

| 配置文件 | 数 | code |
|---|---|---|
| `nightElfUnitActives.json` | 10 | `AIrg ANbr Acoa Acoh Acoi Adec Afae Arej Aroa Ashm` |
| `channelAbilities.json` | 9 | `ANrc ANsu Aams Aclf Amfl Apos Apsh Arpb Auhf` |
| `areaWaveAbilities.json` | 7 | `ACbf ACtc ANmo AOeq Adtn Advm Alsh` |
| `humanUnitActives.json` | 7 | `Ahea Ainf Aivs Amic Amil Amls Aslo` |
| `undeadUnitActives.json` | 6 | `Acan Acrs Alam Arpl Arpm Asac` |
| `reactions.json` | 5 | `AIdd ANse ANss Adef Amdf` |
| `unitStateAbilities.json` | 9 | `ACtb Aast Ablo Achd Aens Afzy Anhe Aprg Aweb` |
| `undeadHeroUnitActives.json` | 3 | `AOsh AUim AUsl` |
| `neutralHeroUnitActives.json` | 2 | `ANms ANsi` |
| `remainingAreaAbilities.json` | 2 | `AOhw Advc` |
| `humanHeroActives.json` | 2 | `AHbn AHfs` |
| `neutralUnitActives.json` | 1 | `Ahid` |
| `nightElfHeroUnitActives.json` | 1 | `AEsh` |
| `orcHeroActives.json` | 1 | `AOwk` |

合计 65；与 P2（85）、P3（55）共同构成 205。分批时每批必须在验收记录列出该批 id 子集、
语义来源行与接线形状，并报告三分计数前后变化（总和恒为 414）。

### D2 文件集合：P4 独占，与 P1/P2/P3 不相交

| 类别 | 文件 |
|---|---|
| 配置（14） | `nightElfUnitActives.json`、`channelAbilities.json`、`areaWaveAbilities.json`、`humanUnitActives.json`、`undeadUnitActives.json`、`reactions.json`、`unitStateAbilities.json`、`undeadHeroUnitActives.json`、`neutralHeroUnitActives.json`、`remainingAreaAbilities.json`、`humanHeroActives.json`、`neutralUnitActives.json`、`nightElfHeroUnitActives.json`、`orcHeroActives.json`（均在 `core/assets/abilityBehaviors/`） |
| 解析契约单测（4） | `AreaWaveAbilitiesConfigurationTest.java`、`ChannelAbilitiesConfigurationTest.java`、`RemainingAreaAbilitiesConfigurationTest.java`、`UnitStateAbilitiesConfigurationTest.java` |
| 文档 | `docs/explanation/ability-registration.md`（行为变化时按 config.yaml 的 tasks 规则同步） |

其余 10 个配置文件无专属解析契约单测，其形状由既有 `warsmash.py audit-abilities` 只读统计与
定向单测覆盖，不新增跨组单测文件。`PrecisionAlignedAbilitiesConfigurationTest.java`（P3）与
`PrecisionAlignedBatch5ConfigurationTest.java`（P1）会只读引用 `remainingAreaAbilities.json` /
`unitStateAbilities.json` 的占位数量断言，P4 **不改这两个单测**；若其断言因本组配置变化需同步，
留到 P5 串行收尾或如实登记为边界。共享行一律不动，越界发现只写进验收记录。

### D3 语义来源与精度形状

逐 code 以 1.27a `Units\AbilityMetaData.csv` 的 `useSpecific` 行确认 `Data` 列含义，
再以 `AbilityData.csv` / `UI\WorldEditStrings.txt` 取等级数值；沿用既有 abilitybuilder 模板与
`getAbilityUnitId` / `getAbilityDataAsFloat` / `getAbilityDataAsInteger` / `getAbilityDuration` /
`getAbilityHeroDuration` 等数据回调，不改解析器、不新增 action 类型。
目标类型取能力自身数据、命中判据沿用既有统一判定，不按技能名手写单位类型分支。
升级在**同一配置文件内**替换既有近似条目，避免同一 id 出现在两个文件造成
`loadAbilityBuilderFiles()` 覆盖顺序不确定；`warsmash.py audit-abilities` 的 `behavior_ids` 总数应保持不变。
随机数仍用 `simulation.getSeededRandom()`，游戏状态仍只在渲染线程访问，
网络线程仍通过 `Gdx.app.postRunnable()` 回交，20 Hz 固定步长不变。

### D4 参考项目对照（矩阵 T2）

按 `docs/references/UPSTREAM.md` 矩阵 T2，逐条给出借鉴 / 不借鉴 / 许可理由与可核验锚：

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 目标类型与命中判据分工 | `openwar3/src/data/abilities.ts:680`、`openwar3/src/sim/targeting.ts` | `KNOWN_ABILITIES` 给 target / autocast，`targs1` 统一判定谁能被击中，目标类型读能力自身 Ubertip | 不照搬其数据表与 TS 判定实现；MIT 只读参考，本项目 AGPL-3.0 |
| 波次与通用原语 | `openwar3/src/sim/spells.ts:38`、`openwar3/src/sim/spells.ts:1814` | `launchWave` / `fireSalvo` / `eventHit` 等机制族划分与逐 code handler 的可枚举性 | 不把 `SpellApi` 原语搬成 Java 类，不复制约 200 个 handler 体 |
| 统一分派与自动施法复用 | `openwar3/src/sim/world.ts:22099`、`openwar3/src/sim/world.ts:32867` | 施法 / orb / 自动施法共用 `applySpellEffect` 一个入口 | 不改 `CAbilityData.getAbilityType()` 的按 `code` 查表语义 |
| 一次性特效与声音的分发边界 | `openwar3/src/sim/spells.ts:212`、`openwar3/src/render/mapViewer.ts:9286` | `emitEffect` / `emitLightning` / `emitSplat` 属表现层，与逻辑分离 | 本 change 不做表现绑定，留 P5；不复制 TS 渲染代码 |
| 数据纪律 | `openwar3/docs/README.md`、`openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按 `useSpecific` 读 `Data` 列、不凭技能名猜列、不发明数值 | `AGENTS.md:144` 的「Warsmash: study, don't lift」划定只读边界；其 docs 结论标 `[待核]` |
| 表现绑定另立组 | `openwar3/docs/spell-fx.md:23,32,243,292,299` | 五套 FX 机制作为 P5 分组判据 | 本 change 不做表现绑定，不把「有渲染器」当成表现已接线 |

结论落回 `docs/porting/openwar3/details/01-技能语义注册表与分派.md` 与
`docs/porting/comparison/01-技能完成度与openwar3对照.md` 的既有篇目（就地刷新正文与锚、
编号只增不重排），不新建 token、不改矩阵。

### D5 验收链沿用里程碑 D4

本机 `python tools/checks/check_java_format.py --base origin/main` / `check_openspec.py` /
`python tools/check_all.py` / `openspec validate 2026-12-27-ability-channel-unit-precision --strict`
→ 本地提交并报告 hash（明确**未推送**）→ 按 VM 同步口径全量同步到 Debian 13 XFCE VM
（`git archive HEAD` + 按 `git ls-files` 归一化 CRLF→LF + 最小 git 基线）→ 定向配置单测真红真绿 →
`warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build` →
`play --mode native --window --ini <临时 ini> --loadfile` 地图加载断言。
纯配置变化沿用现有 native binary，Java 变化必须重编译；日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。
归档前在里程碑 `tasks.md` 派生清单把 P4 条目标记为完成并填本地提交 hash。

## Risks / Trade-offs

- [台账口径漂移] → D1 固定 414 口径与分类优先级，验收记录写明统计方式并显式排除 `Bmil` / `ushd`。
- [与 P1/P2/P3 文件相交] → D2 只改独占文件；跨组单测断言的交叉引用如实登记，不借本组触碰对方文件。
- [按技能名猜列或手写命中分支] → D3 要求逐条 `useSpecific` 行与既有统一判定。
- [重复注册 id] → D3 同文件内替换与 `audit-abilities` 复核 `behavior_ids` 不变。
- [把参考项目源码当可复制资产] → D4 的许可理由与 `AGENTS.md:144` 只读边界。
- [验收链成本] → 纯配置变化沿用现有 native binary，Java 变化才重编译，耗时如实记录。

## Migration Plan

无数据或 API 迁移，无依赖变化，无构建配置变化。上线顺序：P1 骨架清零完成 → 本 change 四件套人拍板 →
逐批语义确认与同文件内精度升级 → 里程碑 D4 验收链 → 回写里程碑派生清单 → 独立归档并同步主规格。
回滚：把 14 个配置文件与 4 个单测恢复到基线即回到 65 个近似接线的台账，不影响 P2/P3 的文件集合。
归档与 `openspec/specs/` delta 同步在本组完成后单独执行，本 change 不执行远端同步。

## Architecture Principles Compliance

- **SRP**：台账口径、文件集合、语义来源、参考对照、验收链各自独立成节，触及。
- **OCP**：以替换既有声明式配置扩展能力行为，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：只经既有 abilitybuilder 链路与既有验收命令生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
