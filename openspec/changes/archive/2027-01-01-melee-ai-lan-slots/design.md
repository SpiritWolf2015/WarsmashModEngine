# Design

## Context

见 proposal.md 的 Why：派生清单第 5 项把 openwar3 联机槽位
发牌形态与共用可用性门落为本项目 Java 只读值对象。
`CMapControl` / `CPlayerSlotState` / `CBasePlayer` /
`War3MapConfig` 给出槽位底座，
`JassAIEnvironment.startComputerPlayers()` 的 `COMPUTER && PLAYING`
判定与 `getAIDifficulty()` 的 NORMAL 兜底给出先例，
`JassAIEnvironmentStartupTest` 给出确定性契约单测先例。

## Goals / Non-Goals

**Goals:** 新增联机槽位只读契约与契约单测；沿用 D4 验收链。
**Non-Goals:** 不改既有类签名 / 协议 / 门禁 / CI / 台账口径；
不虚构通过结论、不声称与 openwar3 或原版玩法一致。

## Decisions

### D1 code 集合与台账口径

本批不接具体资产 code，只读复核全局台账：
三分台账 `112 + 205 + 97 = 414`、`behavior_ids=305`、
配置 id 302、表现绑定 52 / 302、骨架计数 90、
语义行缺口 245 行 / 107 个 code 不变。

### D2 文件集合

| 类别 | 文件 |
|---|---|
| 新增 Java（1） | `core/src/com/etheller/warsmash/viewer5/handlers/w3x/simulation/ai/CMeleeAILanSlot.java` |
| 新增单测（1） | `core/test/com/etheller/warsmash/viewer5/handlers/w3x/simulation/ai/CMeleeAILanSlotContractTest.java` |
| 文档 | `docs/explanation/ability-registration.md`、`docs/porting/comparison/01-技能完成度与openwar3对照.md` |

与派生清单其余子 change 分区不相交；共享行一律不动。

### D3 槽位形状

`CMeleeAILanSlot` 为 `final` 顶层类，私有 `final` 字段
`playerIndex` / `CMapControl controller` /
`CPlayerSlotState slotState` / `AIDifficulty difficulty`，
配 getter 与 `isEligible()`；`fromConfig` 用
`config.getPlayer(playerIndex)` 读取，难度为 null 时按
`AIDifficulty.NORMAL` 兜底（与 `JassAIEnvironment.getAIDifficulty`
一致）；`isEligible()` 返回
`controller == CMapControl.COMPUTER && slotState == CPlayerSlotState.PLAYING`。

`[取舍]` 这是 openwar3「地图发牌」与「AI 与玩家共用可用性门」
形态的只读判据，不下命令、不改协议；
完整 `Command` 门接入与 `CSimulation.update()` 驱动
按总 change 判据登记为后续边界。

### D4 参考项目对照（矩阵 T4）

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| 地图发牌与槽位判定 | `openwar3/docs/melee-ai.md:398` | `PLAYING && COMPUTER` 发牌形态 | 不照搬 `MeleeStartingAI` 脚本 |
| 三档难度常量 | `openwar3/docs/melee-ai.md:243` | NEWBIE/NORMAL/INSANE 口径 | 不复制 `.ai` 脚本 |
| 不作弊共用门 | `openwar3/docs/melee-ai.md:548` | 与人类同一 ownership/cost/tech/food 判定门 | 不照搬 `RtsController.execute` 线格式 |
| 协议边界 | `docs/references/UPSTREAM.md` T3 | 本项目 `shared` / `server` 协议为准 | 不改协议、不引新框架 |
| 数据纪律 | `openwar3/AGENTS.md:61-63`、`openwar3/AGENTS.md:144` | 按资产口径取语义、不猜列 | 「study, don't lift」只读边界 |

结论落回对照文档既有篇目，编号只增不重排。

### D5 验收链

沿用总 change 派生契约 / 里程碑 D4：本机门禁 → 本地提交 →
VM 全量同步 → 定向真红真绿 → `test --lite` / `build` /
`verify --skip-build` → 地图冒烟 → 验收记录 → 归档同步主规格 →
回写派生清单。含生产 Java 变化时按 VM 重编译与覆盖率 / 变更行
门禁实测；只报实测。

## Risks / Trade-offs

- [只读判据而非完整玩法] → D3 明确登记取舍。
- [协议边界] → 不改 `shared` / `server`，守 T3 边界。

## Migration Plan

四件套 → 新增 Java 与契约单测、文档 → D4 验收链 → 验收记录 → 归档回写。

## Architecture Principles Compliance

- **SRP** 触及（只读槽位）；**OCP** 以新增顶层类型扩展，触及；
  **LSP** / **DIP** / **ISP** 未触及；**LoD** / **CARP** 触及。
- 原则不用于放宽 Java 门禁、20 Hz 锁步确定性、
  渲染线程状态所有权或版权头。
