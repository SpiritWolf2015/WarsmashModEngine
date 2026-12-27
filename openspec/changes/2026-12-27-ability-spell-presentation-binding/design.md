# Design

## Context

按里程碑 D5 与 `docs/porting/comparison/01-技能完成度与openwar3对照.md` 的只读核算：
本项目渲染底座齐备（`viewer5` 2228 个 Java 文件 / 210413 行、182 个特效类，
`CEffectType` / `UberSplat` / `LightningEffectModel` / `RenderSpellEffect` / `BuffBarIcon` / `AbilityDataUI`，
`CSimulation` 提供 `spawnSpellEffectOnPoint()` / `createLightning()`），但 **302 个配置 id 中只有 45 个**
带任意 FX / 表现类动作：`createTemporarySpellEffectOnUnit` 26 个条目、
`createTemporarySpellEffectAtLocation` 13 个、`createSpellEffectOnUnit` 3 个、
`createSpellEffectAtPoint` / `createTemporarySpellEffectAtPoint` / `createSoundEffectOnUnit` 各 1–2 个，
`createLightningEffect` 只覆盖 1 个 id；`damageTarget` 32 个、`createUnit` 21 个，
而 `createTimedBuff` 覆盖 136 个（含 97 个骨架）。
「有渲染器」与「表现已接线」是两件事，本组以配置 id 的 FX 绑定数为唯一可核验进度尺。

openwar3 `docs/spell-fx.md:23,32,243,292,299` 定义五套画面表现机制并把 buff 行的三种 art
与信息面板 Status 行绑定；`openwar3/src/sim/spells.ts:212` 的 `emitEffect`、
`openwar3/src/render/mapViewer.ts:9286` 的 `SimSpellEffect` → `spawnEffect` 给出逻辑层与渲染层的边界。
本项目缺的是能力到 art 数据行的读取与分发：buff 行 `Targetart` / `Effectart` / `Specialart`
三种语义、`Buffart` / `Bufftip` / `Buffubertip` 驱动的信息面板 Status 行、
`LightningEffect` 与 `UberSplatData.slk` 的分发都没有逐能力落地（对照篇第 7 节 `[已核]`）。

## Goals / Non-Goals

**Goals:**

- 把 45 个 FX 绑定 id 提升到覆盖所有已落地 code，并补齐五套机制与 art 数据行的读取与分发。
- 以可复算的绑定计数与具体字段清单作为唯一进度证据，不以渲染类存在性充当完成证明。
- 串行于 P2/P3/P4 之后收尾，沿用里程碑 D4 验收链，归档前回写里程碑派生清单。

**Non-Goals:**

- 不承诺与原版行为逐帧一致，不设数值阈值、不虚构通过结论；不能完成的绑定如实登记剩余边界。
- 不新增第三方框架或依赖、不改 `CAbilityData` 的按 `code` 查表分派语义、
  不改共享行、不启用 `abilities_main`、不新增门禁脚本、不搬运 openwar3 的 TS 源码。
- 不做行为组的精度续作；行为缺口留各自派生 change 的边界登记。

## Decisions

### D1 code 集合与进度尺

本组不另立台账：code 集合为里程碑 414 个资产 code 中**已落地**的全部 code
（112 个 Java 硬编码 + P1 清零后的骨架 + P2/P3/P4 的 205 个近似接线，按届时三分计数的实际结果为准，
总和恒为 414）。进度尺为 `core/assets/abilityBehaviors/*.json` 中带 FX / 表现类动作的配置 id 数
（基线 45 / 302）与逐条绑定的字段名；统计只写进验收记录，用 Python 标准库只读复算，不新增门禁脚本。
`Bmil` / `ushd` 两个非资产 id 按里程碑 D1 口径排除，不纳入 414 口径的完成度分子。

### D2 文件集合：串行收尾，允许横跨全部配置与单测

| 类别 | 范围 |
|---|---|
| 配置 | 全部 `core/assets/abilityBehaviors/*.json`（32 个文件，含 P1 两个批次文件） |
| 解析契约单测 | 全部 `*ConfigurationTest.java`，含两个批次单测与 `PrecisionAlignedAbilitiesConfigurationTest` 的跨组占位数量断言 |
| 生产 Java（按需） | 为读取 / 分发 buff 行三 art、`Buffart` / `Bufftip` / `Buffubertip`、`LightningEffect`、`UberSplatData.slk` 所必需的最小方法体内改动，逐文件保留版权头 |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/openwar3/details/01-技能语义注册表与分派.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

因横跨同批文件，本组**不与 P2/P3/P4 并行**，且只在三者完成后开工；P1 的两个批次单测与
`PrecisionAlignedAbilitiesConfigurationTest` / `PrecisionAlignedBatch5ConfigurationTest` 的
跨组断言在本组统一收敛。共享行（`CODEBUDDY.md`、根 `build.gradle`、`settings.gradle`、
`.github/workflows/ci.yml`、`tools/check_all.py`）一律不动，越界发现只写进验收记录。

### D3 五套机制与 art 数据行的读取 / 分发

按 `openwar3/docs/spell-fx.md:23,32,243,292,299` 的五套机制分组推进，每组在验收记录列出
「机制 → 字段名 → 读取来源 → 分发目标 → 绑定的配置 id 数」：

1. **effect models**：`createTemporarySpellEffectOnUnit` / `createTemporarySpellEffectAtLocation` /
   `createSpellEffectOnUnit` / `createSpellEffectAtPoint` 等既有动作与 `Targetart` / `Effectart` /
   `Specialart` 三种 buff 行语义的对应。
2. **buff art**：`Buffart` / `Bufftip` / `Buffubertip` 驱动信息面板 Status 行的读取与分发。
3. **lightning**：`LightningEffect` 字段与 `createLightningEffect`（基线只 1 个 id）的绑定。
4. **ubersplats**：`UberSplatData.slk` 的读取与分发。
5. **sound**：`createSoundEffectOnUnit` 等声音动作的绑定。

art 值一律从资产数据行读取、不写成字面量；沿用既有 abilitybuilder 模板与
action / callback / condition 词汇，不改 `CAbilityData.getAbilityType()` 的按 `code` 查表语义。
若需新增 Java，只做等价改写：严格限于可热更 Java 25 语法子集，H1/H2/H3/H4 与 2000 / 200
有效行红线为硬门禁，中文注释与英文运行输出，转写文件保留前 30 行内的原版权头；
不改 20 Hz 固定步长、`simulation.getSeededRandom()`、渲染线程状态所有权与网络线程回交方式。

### D4 参考项目对照（矩阵 T2）

按 `docs/references/UPSTREAM.md` 矩阵 T2，逐条给出借鉴 / 不借鉴 / 许可理由与可核验锚：

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 五套 FX 机制的分组 | `openwar3/docs/spell-fx.md:23,32,243,292,299` | effect models / buff art / lightning / ubersplats / sound 的分组判据与「大多数施加 buff 的能力没有 `Targetart`，美术在 buff 行」的坑点 | 不复制其文档实现；MIT 只读参考，本项目 AGPL-3.0 |
| 表现原语与逻辑层边界 | `openwar3/src/sim/spells.ts:212`、`openwar3/src/sim/spells.ts:38` | `emitEffect` / `emitLightning` / `emitSplat` 属 `SpellApi` 表现组，与查询 / 效果 / 复合机制分列 | 不把 `SpellApi` 原语搬成 Java 类，沿用既有 abilitybuilder 动作 |
| 一次性特效落到渲染层 | `openwar3/src/render/mapViewer.ts:9286` | `SimSpellEffect` → `spawnEffect` 的渲染层边界，作为分发目标的设计对照 | 不复制 TS 渲染代码；本项目守渲染线程状态所有权 |
| 逐 code handler 与数值分离 | `openwar3/src/sim/spells.ts:1814`、`openwar3/src/data/abilities.ts:680` | 逐 code 语义注册表与「数值由 `AbilityDef` 等级数据提供」的纪律，据此要求 art 值读资产字段 | 不复制约 200 个 handler 体；本项目已按 `code` 查表分派 |
| 统一分派入口 | `openwar3/src/sim/world.ts:22099` | 施法 / 投射物命中 / orb / 自动施法复用同一入口的分发形态 | 不改 `CAbilityData.getAbilityType()` 的按 `code` 查表语义 |
| 数据纪律 | `openwar3/docs/README.md`、`openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按 `useSpecific` 读 `Data` 列、不凭技能名猜列、不发明数值 | `AGENTS.md:144` 的「Warsmash: study, don't lift」划定只读边界；其 docs 结论标 `[待核]` |

结论落回 `docs/porting/openwar3/details/01-技能语义注册表与分派.md` 与
`docs/porting/comparison/01-技能完成度与openwar3对照.md` 的既有篇目（就地刷新正文与锚、
编号只增不重排），不新建 token、不改矩阵。

### D5 验收链沿用里程碑 D4

本机 `python tools/checks/check_java_format.py --base origin/main` / `check_openspec.py` /
`python tools/check_all.py` / `openspec validate 2026-12-27-ability-spell-presentation-binding --strict`
→ 本地提交并报告 hash（明确**未推送**）→ 按 VM 同步口径全量同步到 Debian 13 XFCE VM
（`git archive HEAD` + 按 `git ls-files` 归一化 CRLF→LF + 最小 git 基线）→ 定向配置单测真红真绿 →
`warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build` →
`play --mode native --window --ini <临时 ini> --loadfile` 地图加载断言。
本组若改生产 Java，**必须重新 `nativeCompile` 后再冒烟**；纯配置变化沿用现有 native binary。
日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。
归档前在里程碑 `tasks.md` 派生清单把 P5 条目标记为完成并填本地提交 hash；P6 里程碑收尾仍待执行。

## Risks / Trade-offs

- [把渲染底座当成表现完成] → D1 只以配置 id 的 FX 绑定数与字段清单计数，D3 要求逐组列出读取与分发。
- [与行为组文件相交] → D2 明确串行、只在 P2/P3/P4 完成后开工，并统一收敛跨组单测断言。
- [art 值写成字面量] → D3 要求从资产数据行读取，沿用既有 abilitybuilder 数据回调。
- [新增 Java 破坏热更形状或确定性] → D3 限定等价改写与硬门禁，D5 要求重编译 native binary；
  随机数仍用 `simulation.getSeededRandom()`，游戏状态仍只在渲染线程访问。
- [不能完成全部绑定却声称完成] → 目标只报实测与相对结论，剩余边界如实登记，不设数值阈值。
- [把参考项目源码当可复制资产] → D4 的许可理由与 `AGENTS.md:144` 只读边界。

## Migration Plan

无数据或 API 迁移，无依赖变化，无构建配置变化。上线顺序：P1 → P2/P3/P4 → 本 change 四件套人拍板 →
按 D3 五套机制逐组绑定与收敛跨组单测断言 → 里程碑 D4 验收链（含必要的 native 重编译）→
回写里程碑派生清单 → 独立归档并同步主规格 → P6 里程碑收尾。
回滚：把本组改动的配置、单测与按需 Java 恢复到 P2/P3/P4 完成后的基线即回到 45 个 FX 绑定 id，
不影响行为组的精度结果。归档与 `openspec/specs/` delta 同步在本组完成后单独执行，本 change 不执行远端同步。

## Architecture Principles Compliance

- **SRP**：五套机制各自分组、读取与分发分层、进度尺与参考对照独立成节，触及。
- **OCP**：以新增绑定与既有模板动作扩展表现能力，不改 `CAbilityData` 或仿真流程，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：只经既有 abilitybuilder、渲染底座与既有验收命令生效，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头。
