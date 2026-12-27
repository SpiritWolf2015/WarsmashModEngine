# Tasks

## 1. 前置固化

- [x] 1.1 新建本 change 四件套，记录三条拍板决策（code 分派地基、精度替换目标、VM 整链 + native 冒烟）与 D1–D5 决策。
- [x] 1.2 只读核对 `CAbilityData.getAbilityType()` / `CAbilityTypeDefinition` / `tools/warsmash.py` 的 `play --mode native`、`run-native`、`native` 子命令，以及 VM 上的 1.27a 资产、native 二进制与临时 ini 前置。

## 2. 审计地基

- [x] 2.1 在 `tools/warsmash.py` 增加只读 `audit-abilities` 子命令：解析硬编码注册表、`abilityBehaviors` JSON id 与资产 SLK 的 `code` 列，按 `done / alias / partial / todo` 输出英文清单；不新增 `tools/checks/check_*.py`、不改仓库文件。
- [x] 2.2 给 `CAbilityData` 增加只读注册视图供审计与单测取用，不改变 `getAbilityType()` / `createAbility()` 语义；新增代码满足中文 Javadoc、H1/H2/H3/H4 与增量格式 ratchet。
- [x] 2.3 扩展 `CAbilityDataHeroSkillRegistrationTest`，断言 code 分派与 alias 继承在改造后保持不变、未注册代号仍回退空能力。

## 3. 文档与知识库

- [x] 3.1 同步 `docs/explanation/ability-registration.md` 的审计口径与状态机说明，更新 `docs/development/build-and-test.md` 的 native 冒烟命令，`last_updated` 与四向 See also 保持有效。

## 4. 集成验收

- [x] 4.1 本机跑 `check_java_format.py --base origin/main`、`check_openspec.py`、`python tools/check_all.py`，做本地提交并报告 hash（明确**未推送**）。
- [x] 4.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 单测 / 真红真绿 / `warsmash.py test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [x] 4.3 在 VM 上生成临时 ini 指向 1.27a 资产；按待测代码是否进入二进制决定是否重新 `nativeCompile`，执行 `python3 tools/warsmash.py play --mode native` 并把地图加载标记、日志断言与截图实测结果写入验收记录，不虚构通过结论。


## 5. 验收记录（VM 实测）

- 本机提交 `344a58f6`（审计地基 + 只读视图 + 单测 + 文档）、`672949bb`（别名继承单测内存字段装配修复），**均未推送**。
- 按口径全量同步到 Debian 13 XFCE VM，归一化 5313 个文件并更新最小 git 基线；`warsmash.py audit-abilities --asset-codes /tmp/alias_code.tsv` 实测：`hardcoded=109 behavior_ids=94 jass_ids=11 union=202`、`ASSET rows_with_alias=407 distinct_codes=420`、`STATUS done=109 alias=93 partial=0 todo=221`，221 个 todo code 清单已作为后续族 change 的输入。
- `:core:test --tests ...CAbilityDataHeroSkillRegistrationTest` → `18 tests / 0 failures / 0 errors`；真红核对把只读视图临时改为直接返回内部 map → `18/1 failed`（正是新增断言），还原后绿。
- `warsmash.py test --lite` / `./gradlew build` / `verify --skip-build` 全通过；16 checks / 0 issues、openspec 87 passed、覆盖率 25.49% `OK: coverage gate passed`。

**native 冒烟（本轮首次纳入验收链）**：

- 前置：VM 上 `python3 tools/warsmash.py native --full` 重新构建 native 二进制（GraalVM CE 25.6.5.1，`BUILD SUCCESSFUL in 13m 4s`，128.00 MiB 可执行文件，`SKIP: native diagnostics post-processing`）；临时 ini `/tmp/warsmash-native-smoke.ini` 指向 1.27a 四个 MPQ、仓库 `resources`、资产 `Maps` 与 `core/assets`，不入库。
- 首次不带 `--loadfile` 的冒烟失败：90 s 内未出现 `WarsmashGdxMapScreen - Loaded`，日志停在菜单 `WarsmashGdxMenuScreen - Loaded` 后 segfault；据此确认冒烟必须显式加载地图。
- 正式命令 `python3 tools/warsmash.py play --mode native --window --ini /tmp/warsmash-native-smoke.ini --loadfile "(4)Legends.w3m" --wait 120 --steps 8 --out /tmp/native-smoke-map` → `OK: playtest log assertions passed`、`PLAY_EXIT=0`。
- 实测日志：`LwjglGraphics: created OpenGL 3.3+ core profile (GLES 3.0) context`、`WarsmashGdxMapScreen - Loaded` 命中 1 次、截图 `/tmp/native-smoke-map/play.png` 1.37 MiB、日志 1797 行；两条脚本输入标记 WARN（`Selecting a unit`、`CBehaviorMove - init path` 未观察到）。
- 已知资产侧边界（不阻断地图加载）：1.27a WAV 的 `sector adpcm reconstruction exception` 与多条 `Missing handler for ...wav`，属音频解压兼容问题，如实记录不虚构通过结论。

## 6. 归档后复核（VM 实测）

- 主规格 `ability-code-dispatch-audit` 由本 change 的 delta 同步新建，4 条契约与 7 个 scenario 逐字一致，
  Purpose 逐字复制、无 delta 段头、LF 行尾；`openspec validate --specs` 93 passed。
- 本 change 在后续七族完成后归档；归档时活动 change 清零，`docs/explanation/ability-registration.md`
  补记地基主规格与事实来源口径。
- 按 VM 同步口径全量同步归档提交：删除 5 个孤立文件、归一化 5394/5405，
  `find openspec/changes/2026-12-25-ability-code-dispatch-foundation -depth -type d -empty -delete`
  后 `LEFT=none`；VM 基线 `17fd281`。
- VM 复核：`python3 tools/check_all.py` 16 checks / 0 issues、`openspec validate --all --strict` 93 passed、
  `verify --skip-build` 覆盖率 25.65% 门禁通过、`audit-abilities` 实测
  `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`、`openspec list` 活动 change 数为 0。

## Workflow follow-up

- 后续按机制族逐族新建 change 替换 100+ 个近似接线：被动/光环/orb → 召唤/变形/物品 → 引导/波次/区域 → 建筑/单位能力 → 英雄技能补完 → 精度对齐收尾。
- 每族沿用「本地分批提交 + VM 全量同步 + 真红/真绿 + 整链 + native 冒烟」，归档后同步知识库文档。
