# Design

## Context

见 proposal.md 的 Why：总 change 派生清单第 1 项需要把
openwar3 的「逐 code 注册表 + 统一分派入口 + 通用原语」形态
固化为本项目的可复算契约。
`docs/porting/openwar3/details/01-技能语义注册表与分派.md` 与
`docs/porting/comparison/01-技能完成度与openwar3对照.md` 给出只读锚；
`2026-12-27-ability-completion-milestone` 给出 414 code 台账口径，
既有 `core/test/.../abilitybuilder/parser/*ConfigurationTest.java`
给出「用 `AbilityBuilderGsonBuilder.create()` 解析配置并断言
id 集合」的契约单测先例。

## Goals / Non-Goals

**Goals:**

- 新增一个契约单测覆盖全部 `abilityBehaviors` 文件解析、
  id 不重复、代表性通用原语注册与分派入口按 base `code` 查表。
- 沿用总 change 派生契约与里程碑 D4 验收链，
  记录实测并回写派生清单状态。

**Non-Goals:**

- 不改配置、生产 Java、门禁 / CI / AOT 元数据 / 依赖版本线 / 共享行，
  不引入新框架、不搬运 openwar3 的 TS 源码。
- 不改 414 台账口径、不改三分计数、不改骨架计数口径。
- 不设数值阈值、不虚构通过结论、不声称与原版或 openwar3 逐帧一致。

## Decisions

### D1 code 集合与台账口径

沿用已归档里程碑 D1 的 414 code 与 `112 + 205 + 97 = 414` 三分口径。
本批不接具体 code，只读复核全局台账：
`audit-abilities` 为 `hardcoded=113 behavior_ids=305 jass_ids=11
union=417`、`STATUS done=113 alias=304 partial=0 todo=0`；
`abilityBehaviors` 为 33 文件 / 174 条目 / 302 个去重 id；
表现绑定按里程碑口径（动作 type 含 `Effect` / `Lightning` /
`Splat` / `Sound` / `Art`）为 52 / 302；骨架计数 90 不变。

### D2 文件集合：本 change 独占

| 类别 | 文件 |
|---|---|
| 单测（1，新增） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/abilitybuilder/parser/AbilityDispatchRegistryContractTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

与总 change 派生清单其余子 change 的配置 / 单测分区不相交；
共享行（`CODEBUDDY.md`、根 `build.gradle`、`settings.gradle`、
`.github/workflows/ci.yml`、`tools/check_all.py`）一律不动。

### D3 契约形状

`AbilityDispatchRegistryContractTest`：

- `registryParsesEveryAbilityBehaviorFile`：用 `Files.list` 遍历
  `assets/abilityBehaviors/*.json`，逐个
  `gson.fromJson(Files.readString(config), AbilityBuilderFile.class)`，
  断言 `getAbilityList()` 非空、累计条目数 174、
  累计 id 数 302 且 `HashSet.add` 全部为真（跨文件无重复）。
- `commonPrimitivesAreRegistered`：把代表性形状 JSON 解析为
  `ABAction` / `ABFloatCallback` / `ABCondition` 基类，
  断言具体类型，覆盖 `getAbilityDataAsFloat`、
  `createTimedTickingBuff`、`iterateUnitsInRangeOfLocationMatchingCondition`、
  `isUnitValidTarget` 等辅助 / 效果 / 查询 / 状态原语。
- `dispatchEntryUsesBaseCode`：静态读
  `src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/data/CAbilityData.java`，
  断言含 `readSLKTag("code")` 与 `codeToAbilityTypeDefinition.get(code)`，
  固化「分派键是 base `code` 而不是 alias」的口径。

不改任何既有类的方法 / 字段 / 签名；
无 lambda、方法引用、switch 与嵌套类型，
符合 H1/H2/H3/H4 与可热更 Java 25 语法子集。

### D4 参考项目对照（矩阵 T2）

按 `docs/references/UPSTREAM.md` 矩阵 T2，逐条给出借鉴 / 不借鉴 / 许可理由与可核验锚：

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 逐 code 语义注册表 | `openwar3/src/data/abilities.ts:680`、`openwar3/src/sim/spells.ts:1814` | 按 base `code` 查表、可枚举台账的纪律 | 不复制约 200 个 handler 体；本项目按 `code` 查表分派 |
| 通用原语收口 | `openwar3/src/sim/spells.ts:38` | `SpellApi` 五组词汇的分组形态 | 不把 `SpellApi` 原语搬成 Java 类，沿用既有 abilitybuilder 动作 |
| 统一分派入口 | `openwar3/src/sim/world.ts:22099` | 施法 / 投射物命中 / orb / 自动施法复用同一入口的分发形态 | 不改 `CAbilityData.getAbilityType()` 的按 `code` 查表语义与三路装配 |
| 数据纪律 | `openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按 `useSpecific` 读 `Data` 列、不猜列、不发明数值 | `AGENTS.md:144` 的「Warsmash: study, don't lift」划定只读边界；其 docs 结论标 `[待核]` |

结论落回 `docs/porting/comparison/01-技能完成度与openwar3对照.md` 的既有篇目
（就地刷新正文与锚、编号只增不重排），不新建 token、不改矩阵。

### D5 验收链沿用总 change 派生契约

本机 `check_java_format.py --base origin/main` /
`check_openspec.py` / `check_all.py` /
`openspec validate <change> --strict` / `validate --all --strict` →
本地提交并报告 hash（明确**未推送**）→ VM 全量同步 →
定向单测真红真绿 → `test --lite` / `./gradlew build` /
`verify --skip-build` → 地图冒烟 → 验收记录 → 归档同步主规格 →
回写总 change 派生清单状态。只报实测、不设数值阈值。

## Risks / Trade-offs

- [台账数值随派生批次变化] → 本批为派生清单第 1 项，
  后续子 change 不拆条目，174 / 302 保持；如变化则按实测更新断言。
- [静态文本断言脆弱] → 只断言分派键的关键调用形态，
  并在验收记录登记为可复算文本契约，不改生产代码。
- [验证链成本] → 新增单测需 VM 重编译，耗时如实记录。

## Migration Plan

无数据或配置迁移。顺序：四件套与前置复核 → 新增契约单测、
文档 → 里程碑 D4 验收链 → 验收记录 → 归档并同步主规格 →
回写总 change 派生清单。

## Architecture Principles Compliance

- **SRP**：注册表解析、原语注册、分派入口三个契约各自独立成方法，触及。
- **OCP**：以新增契约单测扩展可复算口径，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：派生 change 只经既有 abilitybuilder 链路与既有验收命令生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
