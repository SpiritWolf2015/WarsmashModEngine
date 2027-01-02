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

- [ ] 3.1 本机跑 `python tools/checks/check_java_format.py --base origin/main`、
  `python tools/checks/check_openspec.py`、`python tools/check_all.py`、
  `openspec validate 2027-01-02-abilitybuilder-cast-id-evidence --strict`
  与 `openspec validate --all --strict`，做本地提交并报告 hash（明确**未推送**）。
- [ ] 3.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑定向单测与真红真绿、
  `warsmash.py test --lite` / `./gradlew build` / `warsmash.py verify --skip-build`，
  报告 16 项门禁、openspec 与覆盖率实测输出（重负载一律在 VM，不在 Windows 本机执行）。
- [ ] 3.3 执行地图加载冒烟与局域网房间复验：用
  `warsmash.py play` 的脚本化路径断言地图加载标记，
  记录 `orderIdString` 异常是否消除；日志与截图不入库，
  只报实测、不设数值阈值、不虚构通过结论。

## 4. 验收记录（本机与 VM 实测）

（待实测后填写）

## Workflow follow-up

- 归档本 change 并同步
  `openspec/specs/abilitybuilder-cast-id-evidence/spec.md`，
  由程序员手动决定远端同步时机。
