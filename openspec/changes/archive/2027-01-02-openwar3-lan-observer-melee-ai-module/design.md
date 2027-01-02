# Design

## Context

见 proposal.md 的 Why：局域网房间与三档电脑 AI 的「可用功能」尚未实现。
openwar3 参考形态（矩阵 T2 / T4）：

| 结论 | 锚 | 借鉴 | 不借鉴 / 许可理由 |
|---|---|---|---|
| Observers bench | `openwar3/src/net/lobbySetup.ts:92-97`、`:186`、`:450`、`:469` | 观战者离开玩家槽、单独 bench、席位由地图槽数决定 | 不复制 TS 的 `LobbySetup` 类型；本项目按 `HostedGame.userSessionSlots` 形态落地 |
| 观战者身份 | `openwar3/src/rules/hosted.ts:60-75`、`src/net/protocol.ts:159-161` | `observerBase` 把观战者放在最后一个玩家之后、协议单列 observers | `observerView.ts` 的观战 HUD 属表现层，本批不做，`CPlayer.isObserver()` 已有 native 可承载身份 |
| AI 共用命令门 | `openwar3/src/ai/aiPlayer.ts:40-75`、`docs/melee-ai.md:548` | authority 侧驱动、每个决策出 `Command`、走与人类相同 ownership/cost/tech/food 门 | 不复制 2836 行 `AiPlayer`；本项目按 `CPlayerUnitOrderExecutor` 的既有形态落地 |
| 三档难度与周期 | `openwar3/docs/melee-ai.md:243`、`src/ai/casting.ts:44` | 三档分布、`CAST_PERIOD=0.5` | 不引入独立随机流 / 墙钟 / 线程调度 |
| 技能施法 | `openwar3/src/ai/casting.ts:44`、`src/ai/plus/targeting.ts` | 从能力表读 reach / area / targets 的层级 | 不复制 TS 的 `AiCaster`；本项目按 `CAbilityData` 与 `castId` 取证结果接线 |

## Goals / Non-Goals

**Goals:**

- 完成判据为**功能可用**：VM 上建房间、房主选裁判位、2 个
  `COMPUTER_INSANE`、地图 `(2)EchoIsles.w3x`、开局后 AI 经共用命令门
  下命令且能施放有 `castId` 的技能；不以缺口行数清零为主判据。
- 5 个串行派生子 change 全部按 D4 验收链归档后，总 change 才归档。
- 守 20 Hz 锁步确定性、播种随机流、渲染线程状态所有权、
  可热更 Java 25 语法子集与 16 项门禁。

**Non-Goals:**

- 不复制 openwar3 的 TS 源码、不引入依赖、不改子模块配置。
- 不实现观战 HUD / APM 面板等表现层；`CPlayer.isObserver()`
  与 `IsPlayerObserver` native 已能承载身份。
- 不把 `orderId=0` 的 98 个缺省能力冒充可施放技能；不发明数值。

## Decisions

### D1 派生契约（串行，不可并行）

按里程碑 D2 的派生清单形态，5 个子 change 依次执行，
每个有独占文件集合、四件套、验收记录与归档同步主规格；
派生清单状态在本总 change 的 `tasks.md` 回写。

| 序 | 子 change | 交付 |
|---|---|---|
| 1 | `2027-01-02-lan-observer-slot-type` | proto / 枚举 / 服务端 / UI 的 `OBSERVER` 槽位类型 |
| 2 | `2027-01-02-lan-observer-host-and-two-insane` | 房主上 bench、两槽 INSANE、开局给观战者发消息 |
| 3 | `2027-01-02-melee-ai-command-port` | `CSimulation.update()` 驱动 + 共用命令门 |
| 4 | `2027-01-02-melee-ai-three-tier-behavior` | build / army / cast 分层真实命令 |
| 5 | `2027-01-02-lan-observer-ai-gui-acceptance` | VM GUI 房间实测与文档刷新 |

### D2 共享行边界

`CODEBUDDY.md`、根 `build.gradle`、`settings.gradle`、
`.github/workflows/ci.yml`、`tools/check_all.py` 一律不动；
`tools/checks/proto_baseline.json` 只在枚举值新增导致门禁基线不一致时
按 `--update-baseline` 口径同步（属门禁基线，不是检查逻辑）。
每个子 change 的文件集合与已归档 change 不相交。

### D3 确定性纪律

- AI 决策只在 `CSimulation.update()` 的 20 Hz 固定步长内产生，
  随机用 `simulation.getSeededRandom()`，不引入独立随机流、
  墙钟时间或线程调度。
- 三类命令全部经 `CPlayerUnitOrderExecutor`（与人类点击同一门），
  ownership / cost / tech / food 判定由既有 `CUnit.order` 链路承担，
  AI 无绕过路径。
- 观战者不占玩家槽、不进 `sessionTokenToSlot`、不下命令，
  只作为地图屏的观察者；回合协议不变。

### D4 验收链

沿用里程碑 D4：本机 `check_java_format.py --base origin/main` /
`check_openspec.py` / `check_all.py` /
`openspec validate <change> --strict` / `validate --all --strict`
→ 本地提交并报告 hash（明确**未推送**）→ VM 全量同步 →
定向真红真绿 → `warsmash.py test --lite` / `./gradlew build` /
`warsmash.py verify --skip-build` → 冒烟与 GUI 复验 → 验收记录 →
归档同步主规格。重负载一律在 VM，不在 Windows 本机执行。

## Risks / Trade-offs

- proto 枚举新增 `OBSERVER` 值需与 `proto_baseline.json` 一致；
  只追加编号，不改既有编号与字段。
- 观战者身份在本批用 `CPlayer.setObserver` 与
  `WarsmashGdxMapScreen` 的本地玩家索引表达，不引入新的网络消息类型。
- AI 行为按三档分层给出可复算的周期门与命令序列，
  不声称与 openwar3 `AiPlayer` 或原版 `.ai` 脚本逐帧一致。
