# Design

## Context

openwar3 的技能实现是「`SPELL_HANDLERS` 按 base `code` 分派 + `KNOWN_ABILITIES` 决定瞄准方式 + `AURA_BUFFS` /
`ORB_ABILITIES` / `world.ts` 被动路径 + `tools/audit-abilities.mjs` 生成 799 行 done/alias/partial/todo 审计表」，
数值全部由 SLK / AbilityFunc / AbilityMetaData 驱动。其 414 个基 code 中 388 个 done、0 todo。

本项目现状：三条路径并集 202 个 code（109 硬编码 `CAbilityTypeDefinition` + 94 `abilityBehaviors` JSON id +
11 个未启用 JASS 脚本注册，交集仅 1）。`getAbilityType()` 已按 `code` 查 `codeToAbilityTypeDefinition`，
`CAbilityTypeDefinition.createAbilityType(alias, gameObject)` 已把资产数值交给具体定义，
所以「按 code 分派、alias 继承」这一核心接缝并不缺。缺的是：没有可与资产对齐的客观清单、没有状态判定口径、
每个新 code 都要手写具名工厂与 Java 类，导致 100+ 个近似接线无法系统替换。

## Goals / Non-Goals

**Goals:**

- 把已有 code 分派骨架升级为可审计地基：一个只读子命令产出可复现的 code 状态清单，一个只读注册视图供单测与审计取用。
- 把三条拍板决策固化为后续 change 的共同口径：精度替换目标、VM 整链 + native 冒烟验收。
- 保持全部冻结门禁、Java 热更形状与确定性约束。

**Non-Goals:**

- 不改 `getAbilityType()` / `createAbility()` 语义，不改 `CSimulation` / `CUnit`。
- 不在本 change 批量新增技能或替换近似接线；那是后续按机制族分组的 change。
- 不新增 `tools/checks/check_*.py`、不改 16 项检查数 / 8 维度 / CI / AOT 元数据 / 依赖版本线。
- 不启用 `abilities_main`（其 `registerJassType` 会覆盖同名 code 的 Java 实现）。

## Decisions

### D1 复用已有 code 分派，不做架构重写

只读核对 `CAbilityData.java` 的 `getAbilityType()` 后确认分派骨架已存在，重写它会同时动摇 109 条已验证注册与
`AHbz` 等既有路径，收益为零。因此 #1 定位为「让骨架可审计、可批量扩充」，而非照搬 TypeScript 结构。

### D2 审计收敛到 warsmash.py 而不是门禁脚本

openwar3 的 `tools/audit-abilities.mjs` 由 pre-commit hook 重跑；本项目 `python tools/check_all.py` 自动发现
`tools/checks/check_*.py`，16 项检查数与 8 维度属冻结口径，新增即破坏 `check_native_image_config.py` 的一致性校验。
按「运维功能一律收敛到 `tools/warsmash.py`」的既有约束，审计做成 `audit-abilities` 只读子命令（argparse 分派、
Python 标准库、外部命令列表形式、英文运行输出、中文注释），由验收链显式调用而不是自动发现。

### D3 状态机沿用 done / alias / partial / todo

以资产 SLK 的 `code` 为键：命中 `codeToAbilityTypeDefinition` 或 JSON id 且已有具体 Java 实现为 `done`；
资产行自身无实现但基 `code` 已实现为 `alias`；只在配置里出现、尚无具体行为为 `partial`；资产引用但三路径皆无为 `todo`。
判定口径写进主 spec，清单只作报告、不改仓库文件，避免与增量格式 ratchet 冲突。

### D4 native 冒烟纳入验收链

`tools/warsmash.py` 已有 `play --mode native`（脚本化试玩 + `PLAY_LOADED_MARKER = "WarsmashGdxMapScreen - Loaded"`
断言 + 截图），`run-native` 与 `native` 子命令齐备。VM 上有 1.27a 资产与可运行的 Linux native 二进制，
但仓库默认 ini 的资产路径无效：需在 VM `/tmp` 生成临时 ini（不入库），并在待测代码进入二进制后重新 `nativeCompile`。
冒烟只报实测（地图加载标记、日志断言、截图可用性），不设数值阈值、不虚构通过结论。

### D5 精度替换按机制族分组推进

100+ 个近似接线的替换不能塞进一个 change：按已验证的 A/B/C 模式，以「被动/光环/orb」「召唤/变形/物品」
「引导/波次/区域」「建筑/单位能力」「英雄技能补完」「精度对齐收尾」等族各建 change，
每族内再分批本地提交 + VM 验证 + native 冒烟。判据是文件集合可不相交、可独立 `openspec validate --strict`、
可独立归档。

## Risks / Trade-offs

- [审计子命令输出与源码漂移] → 清单只读、由验收链显式调用并写入 change 的验收记录，不假装是机械门禁。
- [native 冒烟依赖图形环境与重编译成本] → 在 Debian 13 XFCE VM 上跑，临时 ini 与日志不入库；二进制未包含待测代码时先重编译，耗时如实记录。
- [精度替换触及 simulation 语义] → 沿用 C 级「核心改动单独评审批次」，每族单独 VM 整链 + 冒烟，不引入未播种 RNG / 墙钟 / 线程调度。

## Migration Plan

无数据或配置迁移。顺序：本 change 的审计地基与只读视图 → 后续机制族 change 逐批替换近似接线 →
每批本地提交并报告 hash（明确**未推送**）→ 归档并同步知识库文档。

## Architecture Principles Compliance

- **SRP**：审计子命令、只读注册视图、回归单测、文档各自独立，触及。
- **OCP**：以新增子命令与访问器扩展，不改 `getAbilityType()` / `createAbility()` 契约，触及。
- **LSP** / **DIP** / **ISP**：不改接口契约、依赖方向或接口拆分，未触及。
- **LoD** / **CARP**：审计只读取注册表与资产清单，不与仿真状态耦合，以组合复用，触及。
- 以上原则均不用于放宽 Java 源码门禁、20 Hz 锁步确定性、渲染线程状态所有权或各文件版权头；冲突时按项目硬约束优先。
