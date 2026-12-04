---
title: 参考 RTS 项目的帧同步实现
last_updated: 2026-12-04
status: complete
---

# 参考 RTS 项目的帧同步实现

本文记录对两个本地克隆的红色警戒 2 复刻项目的只读分析：

- **ConcordRTS**（C++，`github.com/AdrianLuo-X/ConcordRTS`）
- **vera20k**（Rust，`github.com/YuriPlanet/vera20k`）

两者实现路径不同，分别对应"悲观 barrier"与"乐观前瞻"两种模型。

## 总览

| 维度 | ConcordRTS (C++) | vera20k (Rust) |
|---|---|---|
| 同步模型 | **严格 barrier（悲观锁）** | **MaxAhead 前瞻（乐观式）** |
| 代表机制 | 全员输入到齐才推进 | `frame < min_peer_frame + max_ahead` 即推进 |
| 数值基础 | 定点整数 + double 辅助 | `SimFixed = I16F16` 定点数 |
| desync 检测 | StateHash + 每 tick 校验 | FRAMEINFO checksum（u32，256 帧环形历史） |
| 设计风格 | 自设计新协议（CGLF magic、canonical 编码） | 复刻原版 RA2 的 IPX/WOL 协议与内存地址 |

---

## 一、ConcordRTS：严格 barrier + 强规范化

核心类：`RuntimeMultiplayerLockstepDriver`（`src/network/lockstep/RuntimeMultiplayerLockstep.{h,cpp}`）

### 同步机制

- **barrier 条件**（`RuntimeMultiplayerLockstep.cpp:666-682`）：`frameBarrierReady(tick)` 要求所有 `Combatant` 角色都提交了该 tick 的 frame。**这是悲观锁**。
- **inputDelayTicks = 2**（`h:40`）：权威 tick T 推进前，全员必须已提交 `T+2` 的输入，形成 2 帧输入预热窗口。startTick 之前是确定性空输入 warm-up（`:36-38`），"simulation never jumps"。
- **事务性应用**（`h:91-98`）：`applyReadyTick` 的回调批量应用，`false` 返回时不完成 tick，允许安全重试。
- **advance 与 apply 分离**（`:169-182`）：`advanceHost()` 只在 tick 已 apply 后才承认，客户端 `acknowledgeAuthoritativeAdvance()` 会重新检查 input horizon。

### 关键设计（值得借鉴）

1. **Canonical 编码**（`h:56-58`, `cpp:183-241`）：定长 big-endian、命令数上限 64、每条命令按规范重编码验证，非规范 payload 直接拒绝。协议字段被纳入"protocol fingerprint"，防止不同版本客户端混玩。
2. **排序确定性**（`h:91-94`）：回调收到的是按 `peerId` 排序、再按作者命令顺序排列的批次——顺序被显式规范化。
3. **StateHash**（`cpp:886-915`）：把 config、participants、所有 stored frame、session state 全部 hash。注释明确："纯视觉缓存和诊断信息不参与"（`API.md:231`）。
4. **ReplaySandbox 的 13 条 lockstep 规则**（`ReplaySandbox.cpp:3410-3423`）：
   - 所有 peer 在 tick 模拟前收到相同命令记录
   - 命令按 tick/player/sequence 顺序应用
   - 确定性随机状态纳入 state hash
   - 每个 peer 的 hash 必须每 tick 匹配
   - 另有 `--desync-at <tick>` 故意注入 desync 来验证检测（`CommandLineOptions.cpp:608`）

**局限**：仍是严格 barrier——一人不提交就卡住，没有超时跳过机制；但有 warm-up 和事务重试，比本项目当前的裸 barrier 健壮得多，见 [帧同步的活性与卡死风险](lockstep-liveness.md)。

---

## 二、vera20k：MaxAhead 前瞻 + 原版协议复刻

核心模块：`src/net/lockstep.rs`（时序）、`src/net/command_exchange.rs`（命令交换）、`src/net/live_commands.rs`（推进状态机）、`src/sim/command_queue/checksum.rs`（校验和）

### 同步机制——乐观式

**`frame_wait()`**（`command_exchange.rs:405-425`）：

```rust
let has_frame_credit = frame < minimum.wrapping_add(max_ahead);
FrameWait {
    ready: missing_commands.is_none() && has_frame_credit,
    ...
}
```

- `minimum` 是所有 peer 报告的最小 frame
- **只要当前 frame 落后最小 peer 不超过 `max_ahead` 帧，就允许推进**——不需要等待所有人到齐。这就是乐观锁/前瞻窗口。
- `missing_commands` 是另一个门：peer 声明的命令数未收齐时必须等待（防止漏命令）。

**MaxAhead 计算**（`lockstep.rs:16-29, 135-145`）：复刻原版 IPX/WOL 的时序表，按游戏速度给出 10~40 帧的前瞻预算（如 speed 0 → max_ahead 40、precalc frame rate 60）。还复刻了 `SetTiming` 的 retry/timeout 参数（`:31-41, 112-117`）。

**NetworkSendPolicy**（`:180-234`）：

- `Local` / `EveryFrame` / `FrameSendRate2` 三种发送策略
- `execute_frame()` 把本地命令盖上 `current_frame + max_ahead` 的时间戳——即"我现在下的指令，N 帧后执行"，给网络传输留窗口。

**推进状态机**（`live_commands.rs:1085-1118`）：`Waiting` 阶段定期发 probe（`send_probe`），`service_and_receive` 收包，然后检查 `exchange.frame_wait(...).ready()`——ready 就 dispatch，否则继续等。

### desync 检测

- **FRAMEINFO**（`checksum.rs:12-20`）：每条包携带 `house_id / event_frame / checksum(u32) / timing_word / delay`
- **256 帧环形历史**（`CHECKSUM_HISTORY_LEN = 0x100`）：`compare()`（`checksum.rs:149-159`）用 frame 的低 8 位索引历史槽，本地 checksum 与远端不一致 → `ChecksumMismatch { house_id, event_frame, delay, local_checksum, remote_checksum }`
- 比较门控 `FrameInfoCompareGate`（`:112-115`）控制何时比较，避免每帧都比

### 确定性基础

- **`SimFixed = I16F16`**（`src/util/fixed_math.rs:24`）——Q16.16 定点数贯穿模拟层（`src/sim/mod.rs:3`: "Positions commonly use fixed-point arithmetic"）
- 自实现 `sin_q16` / `cos_q16` / `mul_q16`（`ext_modules/projectiles.rs:346-394`），避免浮点三角函数
- 单个 `state_hash()` 贯穿模拟世界，测试中大量 `assert_eq!(sim.state_hash(), expected)`

**局限/注意**：vera20k 高度绑定原版 RA2 的协议与内存布局（注释里全是 `0xA8B550`、`0x794BA0` 这样的地址）；其 MaxAhead 数值直接来自原版游戏。但**"乐观前瞻 + checksum 历史比对"的架构本身可复用**。另有 `remove_peer()`（`command_exchange.rs:201`）与 `network_failure.rs` 区分"错误"与"desync"（`sim_tick.rs:3053-3056`：网络错误不叫 desync）。

---

## 三、对本项目 A 方案的启示

| 需求 | 可参考的对象 |
|---|---|
| 乐观推进（跳过卡住者） | vera20k 的 `frame_wait()`：`frame < min_peer_frame + max_ahead` 这一行是核心，比"超时跳过"更平滑 |
| 输入延迟窗口 | vera20k 的 `execute_frame = current + max_ahead`；ConcordRTS 的 `inputDelayTicks=2` warm-up |
| desync 检测 | vera20k 的 FRAMEINFO + 256 帧环形 checksum；ConcordRTS 的 StateHash |
| 协议规范化/防版本混玩 | ConcordRTS 的 canonical 编码 + protocol fingerprint |
| 确定性数值 | vera20k 的 `I16F16` 定点数 + 自实现 `sin_q16/cos_q16`，对应定点数改造 |
| 事务性应用 | ConcordRTS 的 `applyReadyTick` 回调返回 false 可重试 |

**关键判断**：vera20k 的乐观式并不等于"完全不等卡住的人"——它仍有 `missing_commands` 门和 `max_ahead` 上限，超过窗口仍会等待。真正的"永久跳过"需要额外设计超时降级（比如超过 N 帧未提交就把该 peer 标记为 observer、后续用空输入填补），这部分两个项目都没有现成答案，需要自己设计。

这与 [确定性与跨平台一致性](determinism-and-platforms.md) 中"无定点数、无校验和"的现状形成对照——A 方案要补的正是这两块。

## See also

- Tutorial → [快速开始](../getting-started/quickstart.md)
- How-to → [运行联机服务器](../how-to/run-server.md)
- Reference → [网络消息协议](../reference/network-protocol.md)
- Explanation → [帧同步实现](lockstep-simulation.md)
