# Tasks

## 1. 能力类与依赖移植

- [x] 1.1 新增 4 个能力类、`CBuffRoots`、`CBuffDarkConversion`、`CTransmuteProjectileListener`（各一文件，TAB 缩进、无 lambda/switch/嵌套/匿名类），用 `check_java_format.py --base origin/main`、`check_java_hotswap_shape.py`、`check_java_size.py` 验证。
- [x] 1.2 做一次 VM `:core:compileJava` 编译探测，修正 `getRaceName` 缺失（改用 `CUnitRace.parseRace` + `CUnitType.getRace()`），实测编译成功；其余 API 差异按 design 表格吸收。
- [x] 1.3 新增 4 个具名 `AbilityConstructor` 工厂，在 `registerCodes()` 的兽族 / 暗夜 / 中立段补 `AOfs` / `AEer` / `ANdc` / `ANtm` 共 4 行注册，验证增量格式 ratchet 通过。

## 2. 单测与制品

- [x] 2.1 扩展 `CAbilityDataHeroSkillRegistrationTest`：新增 `portedTierAAbilitiesResolveToTheirClasses()`（4 个 code 到具体子类与 `OrderIds` 常量）与 `namedTierAConstructorsReturnTheirSpells()`（4 个新工厂），保留自定义 `A000` 未注册对照。
- [x] 2.2 新建本 change 四件套并 `openspec validate --strict` 严格校验通过。

## 3. 本机门禁、提交与 VM 实测

- [ ] 3.1 本机跑 `check_java_format.py --base origin/main`、`check_openspec.py`、`check_encoding.py`、`check_doc_links.py` 与相关静态门禁，做本地提交并报告本地提交 hash（明确**未推送**）。
- [ ] 3.2 按 VM 同步口径把本机 HEAD 同步到 Debian 13 XFCE VM，归一化 CRLF→LF 并更新最小 git 基线；在 VM 上编译并运行 `./gradlew :core:test --tests ...CAbilityDataHeroSkillRegistrationTest`，记录 JUnit 报告与真红 / 真绿对照。
- [ ] 3.3 在 VM 上跑 `./gradlew build`、`python3 tools/warsmash.py test --lite` 与 `python3 tools/warsmash.py verify --skip-build`，报告 16 项门禁、openspec 严格校验、覆盖率与单测总数的实测输出，不虚构达标结论；把结果写回 tasks / design 的验收记录。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 后续按 B 级、C 级 change 继续移植；B 级需共享基础设施，C 级需评估核心 API 改动。
