# Tasks

## 1. 前置只读复核

- [x] 1.1 按已归档里程碑 D2 新建本 change 四件套：proposal 引用
  `Milestone: 2026-12-27-ability-completion-milestone`（已归档），
  design 声明 code 集合、独占文件集合、语义来源与矩阵 T2 的
  「参考项目对照」小节，tasks 沿用里程碑 D4 验收链；
  spec delta 显式写 `## Purpose`。
- [x] 1.2 在 Debian 13 VM 上以 1.27a 正版资产只读复核
  `Units\AbilityData.slk` 的 95 列表头与 `alias` / `comments`、
  `Units\AbilityMetaData.slk` 的 `aord` / `aoru` / `aoro` / `aorf`
  `orderString` 字段定义、`Units\UnitAbilities.slk` /
  `Units\CommandStrings.txt` / `Units\MiscData.txt` /
  `UI\MiscData.txt` / `UI\SoundInfo\AbilitySounds.slk` /
  `UI\TriggerData.txt` / `UI\WorldEditStrings.txt`，
  确认无 ability code → order 字符串映射表；
  以 `OrderIds.java` 的 715 个字段名为权威集合，
  复算 167 个缺 `castId` 的 ids 中 69 个唯一精确命中、
  52 个模糊匹配、46 个无对应。
- [x] 1.3 只读复算 JSON 全量 `NORMAL_*` ids（217）、
  已有 `castId`（50）、缺失（167）与 12 个待改文件的分布，
  核对 6 处构造器的 `OrderIdUtils.getOrderId` 调用与
  `GenericActive` 既有 null 判断先例，确认 `OrderIdUtils`
  对未知字符串返回 0。

## 2. 取证批次

- [x] 2.1 按 D1 给 12 个 json 的 69 个 `ids[]` 元素补 `castId`，
  取值严格等于 `OrderIds.java` 唯一匹配字段名；
  其余 98 个不改。验证：配置经 `AbilityBuilderGsonBuilder.create()`
  解析成功，无 id 跨文件重复注册。
- [x] 2.2 按 D3 在 6 处构造器允许 `castId` 缺省，
  `CAbilityAbilityBuilderActiveToggle` 对齐既有
  `if (config.getUncastId() != null)` 先例。
  验证：`check_java_format.py --base origin/main` 对 6 个变更手写
  Java 文件无诊断。
- [x] 2.3 新增 `AbilityBuilderCastIdContractTest`，反射
  `OrderIds` 字段名，断言 69 个补齐取值、98 个缺省数量与
  全量 `castId` 合法性。验证：VM 定向 `--rerun-tasks` 为真绿，
  真红注入失败、还原后真绿。
- [x] 2.4 只读复算三分计数与 `audit-abilities` 口径前后变化。
  验证：前后计数写入验收记录。
- [x] 2.5 行为变化时同步 `docs/explanation/ability-registration.md`，
  并把对照结论就地刷新到
  `docs/porting/comparison/01-技能完成度与openwar3对照.md`
  （编号只增不重排），保持四向 See also 与链接有效。
  验证：文档链接门禁通过。

## 3. 集成验收

- [x] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2027-01-02-abilitybuilder-cast-id-evidence --strict`
  与 `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [x] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [x] 3.3 执行地图加载冒烟与局域网房间复验：用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录 `orderIdString` 异常是否消除；日志与截图不入库，
  只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

### 首批（2027-01-02，本机与 VM 实测）

- 本地提交 `22b73a07`（四件套、12 个配置、6 个生产 Java、
  契约单测与文档）、`41693036`（OrderIds 计数口径修正）、
  `c9dce97e`（构造器实例化契约覆盖），提交时**未推送**；
  经 `git format-patch` / `git am` 同步到 Debian 13 XFCE VM，
  VM 本地提交 `46d6a116` / `1156cc44` 及第三个同内容提交，
  VM 工作区仅剩未跟踪 `server/CommandLog.log`。
- 前置只读复核（1.1–1.3）：在 VM 上以 1.27a 正版资产复核
  `Units\AbilityData.slk` 的 95 列表头（无 order / castId 列）、
  `alias`（X1）/ `comments`（X3）、
  `Units\AbilityMetaData.slk` 的 `aord` / `aoru` / `aoro` / `aorf`
  （`type=orderString`, `slk=Profile`, `index=-1`）、
  `Units\UnitAbilities.slk` / `Units\CommandStrings.txt` /
  `Units\MiscData.txt` / `UI\MiscData.txt` /
  `UI\SoundInfo\AbilitySounds.slk` / `UI\TriggerData.txt` /
  `UI\WorldEditStrings.txt`，确认无 ability code → order 字符串映射表。
  `OrderIds.java` 反射得 715 个 `int` 常量字段名（其中 421 个小写字母开头，
  既有 50 个 `castId` 全部取自该子集），
  `WESTRING_UNITORDER*_*` 键后缀 289 个是 UI 提示子集。
  全量 `NORMAL_*` ids 217 个，已有 `castId` 50、缺失 167；
  按 `comments` 尾部规范化与 421 子集精确匹配得 69 个唯一命中，
  715 全集下 78 个唯一命中（另 9 个落在下划线开头内部 order 名），
  52 个仅子串模糊匹配、46 个完全无对应。
  6 处构造器 `OrderIdUtils.getOrderId` 无条件解引用，
  `GenericActive` 的 `unorderId` / `autoCastOnId` / `autoCastOffId`
  已有 `if (... != null)` 先例，`OrderIdUtils` 对未知字符串返回 0。
- 取证批次（D3）：12 个 `abilityBehaviors` 文件共 69 个 `ids[]`
  元素补 `castId`（`areaWaveAbilities` 5、`channelAbilities` 5、
  `complexSummons` 9、`heroAbilityCompletion` 2、
  `itemAbilityActives` 6、`morphAbilities` 3、
  `precisionAlignedAbilities` 8、`precisionAlignedBatch4` 7、
  `precisionAlignedBatch5` 17、`remainingAreaAbilities` 1、
  `summonedWards` 3、`unitStateAbilities` 3）；
  补齐后 `castId` 119 个、缺省 98 个、非法 0 个。
  `CAbilityAbilityBuilderGenericActive` 与 4 个 `*Simple` 构造器
  改为 `if (config.getCastId() != null)` 后转换，
  `CAbilityAbilityBuilderActiveToggle` 的 `unorderId` 对齐既有先例；
  `orderId` 保持 Java 初值 0。6 个文件按增量 ratchet 收敛
  trailing whitespace / 120 行宽折行 / import 分组与 unused import，
  未触碰其它文件（一次 glob 误清 8 个未变更文件的行尾空白后
  立即 `git checkout --` 还原）。
  新增 `AbilityBuilderCastIdContractTest`：反射 715 个字段名，
  钉住 715 / 119 / 98 三个计数、69 个取证取值、
  "取证值不以 `_` 开头"、6 处构造器 null 判断形状、
  未知 order 名返回 0，并实例化 1 个 `GenericActive` 子类、
  4 个 `*Simple` 与 `Toggle` 断言 `castId` / `uncastId`
  缺省与有值两侧分别得到 0 / `OrderIds` 常量。
- 单测：VM 定向 `--tests AbilityBuilderCastIdContractTest --tests
  AbilityDispatchRegistryContractTest --rerun-tasks` 首次因
  `names.size()` 期望 421 实为 715 失败（口径误差，
  已修正为 715 并补"421 小写子集"说明后真绿）；
  注入 `"castId": "detonateX"` 后两个断言失败
  （`4 tests completed, 2 failed`），从 `/tmp` 备份还原后
  真绿（`BUILD SUCCESSFUL`）。新增实例化契约后定向
  `BUILD SUCCESSFUL in 18s`。
- 台账与进度尺：三分台账 `112 + 212 + 90 = 414` 不变
  （骨架计数 90 不变），`audit-abilities` 仍为
  `hardcoded=113 behavior_ids=305 jass_ids=11 union=417`、
  `STATUS done=113 alias=304 partial=0 todo=0`；
  表现绑定按里程碑口径 52 / 302 不变；
  `AbilityDispatchRegistryContractTest` 的 33 文件 / 175 条目 /
  302 id 断言不变。
- 本机：`check_all.py` 16 checks / 0 issues、
  `check_java_format.py --base origin/main` 7 个变更手写 Java 文件无诊断、
  `check_openspec.py` 134 items validated、
  `openspec validate <change> --strict` valid、
  `validate --all --strict` 134 passed / 0 failed。
- VM：`python3 tools/check_all.py` 16 checks / 0 issues、
  `openspec validate --all --strict` 157 passed / 0 failed、
  `check_java_format.py --base HEAD~2` 7 文件无诊断；
  `warsmash.py test --lite` / `./gradlew build` 退出码均 0。
  `warsmash.py verify --skip-build` 首次因
  Gradle Test Executor 连接超时（2m17s，`core:test FAILED`）失败，
  同配置复跑退出码 0：`COVERAGE: changed lines TOTAL 226/236 (95.76%)`、
  `OK: changed-line gate passed`、`OK: coverage gate passed`；
  补实例化契约前为 214/236 (90.68%)，4 个 `*Simple` 达 100%，
  `GenericActive` 2/4、`Toggle` 2/7（剩余为格式折行与非构造器分支，
  如实记录）。
- 地图加载冒烟：沿用 GraalVM CE 25、`DISPLAY=:0` / `XAUTHORITY`、
  安全文件名地图与绝对路径 ini 口径，
  `play --mode hotspot --window --nolog --ini /tmp/warsmash-vm-gui.ini
  --loadfile Legends.w3m --wait 180 --steps 8 --out /tmp/cast-smoke`
  得 `OK: playtest log assertions passed`（退出码 0），
  日志 `WarsmashGdxMapScreen - Loaded` 命中，
  `orderIdString` / `JassException` / `NullPointerException` 计数均为 0；
  再把 `(2)EchoIsles.w3x` 复制为安全名 `EchoIslesSmoke.w3x`
  （`play` 的 `launch_tokens` 拒绝括号 / 空格），
  同配置 `--out /tmp/cast-smoke-echo` 亦为退出码 0、崩溃标记计数 0，
  截图显示地形、树林、单位、建筑与 UI 正常渲染（FPS 18），
  不再是上一轮的黑屏 / `JassException`。
  两次实测只报实测，不虚构通过结论；既有 MPQ 解压 /
  音频 preload 警告仍在日志中，不属本批改动。
- 局域网房间复验：上一轮 `AITEST` / `COMPUTER_INSANE` 的
  `CommandLog.log` 与本次地图内容冒烟共同证明
  `createdGame` → `gameLobbyStartGame` → 地图屏链路不再被
  `orderIdString` 空值 NPE 阻断；裁判位与 2 人地图只能加 1 个电脑
  仍为上一轮登记的既有边界，本批不改大厅协议与 UI 槽位枚举。
- 剩余边界：98 个缺 `castId` 的 ids（含 9 个下划线开头内部
  order 名候选、52 个模糊匹配、46 个无对应）按数据纪律保持缺省；
  `orderId=0` 不冒充与 1.27a 客户端内部 order 绑定逐条一致；
  `Aatk` → `attack` / `Amov` → `move` 通用命令 order
  可能被 `innerCheckCastOrderId` 命中，已在 design 注明取舍；
  不凭技能名猜列、不发明数值、不把字段近似接线冒充完整行为。
- 越界发现：无；共享行、门禁 / CI / AOT 元数据 / 依赖版本线 /
  热更语法子集与 2000/200 有效行红线均未改，
  未新增 `tools/checks/check_*.py`，远端同步仍归程序员手动。

## Workflow follow-up

- 归档本 change 并同步
  `openspec/specs/abilitybuilder-cast-id-evidence/spec.md`，
  由程序员手动决定远端同步时机。
