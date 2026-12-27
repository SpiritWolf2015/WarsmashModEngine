# Tasks

## 1. 前置固化（串行于 P2/P3/P4 完成后）

- [ ] 1.1 按里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`，design 声明 code 集合（414 口径下全部已落地 code）、
  串行收尾允许的文件集合、五套机制与 art 行的读取 / 分发范围，以及矩阵 T2 的「参考项目对照」小节
  （逐条带 `openwar3/相对路径:行号` 锚），tasks 沿用里程碑 D4 验收链。
- [ ] 1.2 只读复算基线：302 个配置 id 中 45 个带任意 FX / 表现类动作、
  `createLightningEffect` 只 1 个 id、`createTemporarySpellEffectOnUnit` 26 个条目、
  `createTimedBuff` 136 个（含 97 骨架），并复算届时三分台账（总和恒为 414）；
  确认 P2/P3/P4 派生清单条目均已完成，并把复核结果写进验收记录。
- [ ] 1.3 只读核对 1.27a 的 buff 行 `Targetart` / `Effectart` / `Specialart`、
  `Buffart` / `Bufftip` / `Buffubertip`、`LightningEffect` 与 `UberSplatData.slk` 的字段语义，
  以及既有 `CEffectType` / `UberSplat` / `LightningEffectModel` / `BuffBarIcon` / `AbilityDataUI`
  与 `CSimulation.spawnSpellEffectOnPoint()` / `createLightning()` 的分发接缝，不凭技能名猜列。

## 2. 五套机制绑定批次

- [ ] 2.1 按 D3 分组实施 effect models、buff art、lightning、ubersplats、sound 的绑定，
  补齐 art 数据行的读取与分发；每批列出「机制 → 字段名 → 读取来源 → 分发目标 → 绑定的配置 id 数」，
  art 值从资产数据行读取、不写成字面量，并更新对应解析契约单测断言。
- [ ] 2.2 统一收敛 `PrecisionAlignedAbilitiesConfigurationTest` 与两个批次单测中因行为组变化而
  失真的跨组占位数量断言，只在本组串行阶段改，不回写行为组文件集合。
- [ ] 2.3 若需新增 Java，只做等价改写并逐文件保留版权头：满足可热更 Java 25 语法子集、
  H1/H2/H3/H4、2000 与 200 有效行红线、中文注释与英文运行输出，
  不改 20 Hz 固定步长 / `simulation.getSeededRandom()` / 渲染线程状态所有权 / 网络线程回交方式。
- [ ] 2.4 每批只读统计三分计数前后变化与 FX 绑定 id 数变化，
  跑 `python tools/warsmash.py audit-abilities --asset-codes <清单>` 确认 `behavior_ids` 与 `todo` 口径不变，
  并把未完成机制的剩余边界如实写进验收记录，不虚构通过结论。

## 3. 文档与知识库

- [ ] 3.1 行为或表现变化时同步 `docs/explanation/ability-registration.md`，并把对照结论就地刷新到
  `docs/porting/openwar3/details/01-技能语义注册表与分派.md` 与
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`（编号只增不重排），保持四向 See also 与链接有效。

## 4. 集成验收

- [ ] 4.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2026-12-27-ability-spell-presentation-binding --strict` 与
  `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [ ] 4.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM（`git archive HEAD` + 按 `git ls-files`
  归一化 CRLF→LF + 最小 git 基线），跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [ ] 4.3 执行 native 冒烟：本组若改生产 Java 必须重新 `nativeCompile` 后再跑，
  纯配置变化沿用现有 native binary；用
  `play --mode native --window --ini <临时 ini> --loadfile` 断言地图加载标记，记录日志与截图实测结果；
  日志与截图不入库，只报实测、不设数值阈值、不虚构通过结论。

## 5. 验收记录（本机与 VM 实测）

<!-- 实施阶段填入：本机提交 hash 并明确未推送、三分计数前后、FX 绑定 id 数变化（基线 45）、
五套机制各自的字段清单与绑定 id 数、16 项门禁 / openspec / 覆盖率 / 真红真绿 / native 冒烟实测、
剩余边界与越界发现。 -->

## 6. 回写里程碑与归档

- [ ] 6.1 归档前在 `openspec/changes/2026-12-27-ability-completion-milestone/tasks.md` 的派生清单把
  `P5 ability-spell-presentation-binding` 条目标记为完成并填本地提交 hash（明确**未推送**），
  里程碑保持活动状态直到 P6 收尾完成。
- [ ] 6.2 复核 16 项门禁 / 8 评审维度 / CI 步骤 / AOT 元数据 / 依赖版本线 / 热更语法子集与
  2000 与 200 有效行红线未改，无新增 `tools/checks/check_*.py`，共享行未越界；
  复核完成后独立归档本 change 并同步主规格。
