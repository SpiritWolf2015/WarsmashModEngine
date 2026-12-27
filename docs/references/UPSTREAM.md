---
title: 只读参考项目清单与任务矩阵
last_updated: 2026-12-27
status: complete
---

# 只读参考项目清单与任务矩阵

本文件是本项目**参考项目列表**的唯一权威：固定三个只读参考项目的本机定位、提交、许可证与用途，
并给出「按任务类型的强制参考矩阵」。参考项目不是本仓库的子模块、代码不进入本仓库；
只读推导与横向对照落在 [`docs/porting/`](../porting/00-索引.md)，写作约定见其唯一入口索引。
本文件只做登记与导航，规则与约束以 `CODEBUDDY.md` 为准。

> 本表的本机路径是**只读参考定位记录**，不是仓库内固定值，不得写进代码、构建脚本或门禁。

## 固定参考版本

| 项目 | 本机定位（只读记录） | 本地 HEAD | 上游 | 许可证 |
|---|---|---|---|---|
| `ConcordRTS` | `C:/open_rts/ConcordRTS` | `066335e` | `github.com/AdrianLuo-X/ConcordRTS` | GPLv3（`LICENSE`） |
| `vera20k` | `C:/open_rts/vera20k` | `ab604d38b8` | `github.com/YuriPlanet/vera20k` | GPLv3 + Section 7 附加条款（`LICENSE-GPL` / `LEGAL.md`） |
| `openwar3` | `C:/open_rts/openwar3.lnk` → `E:/learn/projects/ts/openwar3` | `2c779812`（v0.4.72） | `github.com/elevchyt/openwar3.git` | MIT（`LICENSE`，Copyright (c) 2026 OpenWar3） |

提交仅用于定位参考；升级时显式更新本表并复核相关文档。
`openwar3` 的 `.lnk` 快捷方式解析目标为 `E:\learn\projects\ts\openwar3`（真实 git 检出），
与本项目源码目录同级放在 `C:/open_rts/`；本机 HEAD `2c779812` 与同级项目
`rust_dazhang` 的 `docs/references/UPSTREAM.md` 登记固定提交 `f66d2830`（Release 0.4.50）
存在口径差，按 `[待核]` 登记、不写死任一为已核，需要精确锚时以 `git show <提交>:<路径>` 实测。

### 准入复核（openwar3，2026-12-27）

- **定位**：`README.md` 自述为 TypeScript 的《魔兽争霸 III》引擎复刻，零 Blizzard 资产、
  运行时读取玩家自备合法客户端；`OpenWar3_PLAN.md` 以 1.30.4 TFT 为参考构建并归一化其它经典版本。
  与本项目资产合规模型一致（资产不入库，见 `CODEBUDDY.md`「资产与版本约束」）。
- **许可证**：MIT 与本项目 AGPL-3.0 的组合按只读参考处理——**不复制其 TS 源码、不引入依赖、
  不作 git 子模块**，只借鉴行为描述、字段命名与数据纪律；本表登记来源与许可证，不改 ADR 0003。
- **零资产边界**：`OpenWar3_PLAN.md` 与 `README.md` 均声明不捆绑 / 不托管 Blizzard 资产；
  导出的 SLK / TXT 明文数据留本机、不入库。
- **来源纪律**：`AGENTS.md:144` 写「Warsmash: study, don't lift」，`OpenWar3_PLAN.md:135` 把
  Warsmash 列为 sim / JASS / netcode 的行为参考；`AGENTS.md:61-63` 规定「真实游戏数据为 ground truth」
  并按来源顺序取证。因此其 README / docs 的实测与自述结论一律 `[待核]`，不作本项目已验证事实，
  更不得据其改写 `CODEBUDDY.md` 的确定性与热更规范。
- **可核验锚清单（已只读打开）**：`src/data/abilities.ts`、`src/sim/spells.ts`、
  `src/sim/world.ts`、`src/sim/orbs.ts`、`src/sim/targeting.ts`、`docs/abilities-audit.md`、
  `docs/spell-fx.md`、`docs/README.md`、`docs/multiplayer.md`、`docs/melee-ai.md`、
  `docs/computer-plus.md`、`docs/replays.md`、`src/ai/`、`src/net/`、`server/`、
  `src/render/mapViewer.ts`、`AGENTS.md`、`OpenWar3_PLAN.md`。

## 各自提供什么

- **`ConcordRTS`**（C++）：严格 barrier 悲观锁、定点整数 + `double` 辅助、StateHash 每 tick 校验、
  canonical 编码与 protocol fingerprint。只读帧同步对照，见
  [参考 RTS 项目的帧同步实现](../explanation/reference-rts-sync.md)。
- **`vera20k`**（Rust）：MaxAhead 乐观前瞻、FRAMEINFO checksum + 256 帧环形历史、
  `SimFixed = I16F16` 定点数、命令队列与 UDP 可靠层、relay 架构与 crate 拆分纪律。
  `docs/development/roadmap.md` 的 v0.1 / v0.2 以其机制为主参考；
  注意 GPLv3 + Section 7 附加条款**只有真的复制代码时**才随之进入，本项目不复制其代码。
- **`openwar3`**（MIT，TypeScript 的 WC3 引擎复刻）：本项目**游戏业务逻辑功能实现**的主参考。
  当前重点是完整技能功能实现——逐 base `code` 的 `SPELL_HANDLERS` + `SpellApi` 分派、
  `KNOWN_ABILITIES` / `AbilityDef` 数据链、`docs/abilities-audit.md` 的 414 个 code 台账、
  `docs/spell-fx.md` 的五套画面表现机制、buff 行三 art 与信息面板 Status 行。
  后续还要参考其**局域网对战 / 联机**（`docs/multiplayer.md`、`src/net/`、`server/`、`src/game/replay*.ts`）、
  **电脑 AI**（`docs/melee-ai.md`、`docs/computer-plus.md`、`src/ai/`、`src/ai/plus/`）等业务逻辑功能。
  借鉴的是**实现结构与数据纪律**（按 `useSpecific` 读 `Data` 列、不凭技能名猜列、
  `abilList` 不等于可用、不发明数值），不是源码复制，也不作 WC3 玩法 / 数值 / 规则的事实来源。

## 按任务类型的强制参考矩阵

> 本节是**工作流规则**，不是背景资料。凡涉及下列任务类型的 change，`design.md` 必须有
> 「参考项目对照」小节，写明本次参考了哪个项目的哪部分、借鉴了什么、明确不借鉴什么
> （含许可证理由），每条结论带 `token/相对路径:行号` 锚；`critic` 复核对照是否真实、锚能否打开。
> 参考项目为只读，不复制代码；参考项目也没有答案时如实登记「参考缺口」，不臆造。

| # | 任务类型 | 主参考 | 具体路径（相对项目根） | 借鉴什么 | 禁止 / 边界 |
|---|---|---|---|---|---|
| T1 | 确定性内核 / 帧同步 / 状态哈希 / 网络传输 | `vera20k`（`ConcordRTS` 对照） | `src/net/`、`services/relay-protocol/`、`docs/Networking.md`；`ConcordRTS/src/network/lockstep/` | 乐观前瞻、checksum 历史比对、定点数、命令排序、协议规范化形态 | RA2 专属地址 / INI / SHP/VXL 不借鉴实现；GPLv3 + Section 7 只有真的复制代码才进入 |
| T2 | 技能与游戏业务逻辑（**当前：完整技能功能实现**） | `openwar3` | `src/sim/spells.ts`、`src/sim/world.ts`、`src/data/abilities.ts`、`src/sim/orbs.ts`、`src/sim/targeting.ts`、`docs/abilities-audit.md`、`docs/spell-fx.md`、`src/render/mapViewer.ts` | 逐 code handler 分派、`SpellApi` 通用原语、`useSpecific` 字段语义、光环 / orb / 投射物 / 尸体 / 变形机制、五套 FX 与 buff 行绑定 | 不复制 TS 源码；其 README / docs 结论标 `[待核]`；不改 20 Hz 锁步、热更语法子集、渲染线程状态所有权；业务规则仍以本项目资产数据为准 |
| T3 | 局域网对战 / 联机 / 回放（**后续**） | `openwar3` | `docs/multiplayer.md`、`docs/replays.md`、`src/net/`、`src/game/replay*.ts`、`server/` | host 权威、房间 / relay、重连与回放收集、状态校验的工程实践 | 本项目自有 `shared` / `server` 协议为准，不照搬其线格式；不引入新框架（新增依赖须按 `openspec/config.yaml` 记录理由 / 许可 / 里程碑依据） |
| T4 | 电脑 AI / melee AI（**后续**） | `openwar3` | `docs/melee-ai.md`、`docs/computer-plus.md`、`src/ai/`、`src/ai/plus/`、`src/ai/casting.ts` | 四族 AI 端口、不作弊 Computer+ AI、AI 与玩家共用可用性门、施法目标选择的决策分层 | 不引入独立随机源 / 墙钟时间 / 线程调度；状态仍只在渲染线程访问 |

新增任务类型或参考路径，MUST 同步本表、`CODEBUDDY.md` 的参考项目小节与
[`docs/porting/00-索引.md`](../porting/00-索引.md) 的 token 映射，不允许只在某次会话里口头引用。
编号只增、不重排；后续主题（战役、录像、UI 等）按同一格式追加 T5 起的新行。

### 触发时机

1. **提案阶段**：凡涉及 T1–T4 的 change，写 `design.md` 前先按本表定位参考并产出「参考项目对照」结论。
2. **成文**：`design.md` 的「参考项目对照」小节逐条引用结论，锚指向本矩阵条目或参考项目内可核验路径。
3. **实现阶段**：遇到玩法 / 格式 / 内核语义疑问，先按本表定位参考再动手，不得凭记忆下结论。
4. **复审**：核对照是否真实、锚能否打开、是否误把参考项目代码带进来、是否把其自述结论冒充已验证事实。
5. **维护**：`UPSTREAM.md` 与 `docs/porting/**` 由文档 owner 维护；参考项目升级时显式更新本表，
   推导层文档按「就地刷新正文与锚、编号只增不重排」就地更新。

## 合规

三个参考项目均为只读、不复制代码、不引入依赖、不作子模块。本项目为 AGPL-3.0；
`openwar3` 为 MIT、`vera20k` / `ConcordRTS` 为 GPLv3（后者另有 Section 7 附加条款），
只借鉴设计语义与工程实践，不把其源码并入本仓库。仓库不含 Blizzard 资产或其派生数据，
资产由玩家自备正版客户端通过 ini 指向（见 [资源加载管线](../explanation/asset-pipeline.md)）。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [排查资产缺失](../how-to/troubleshoot-assets.md)
- Reference → [reference 索引](README.md)
- Explanation → [参考项目知识库索引](../porting/00-索引.md)
