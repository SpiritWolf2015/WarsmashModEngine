# Tasks

## 1. 具名工厂与注册行

- [x] 1.1 新增 7 个具名顶层 `AbilityConstructor` 工厂（`HolyLight` / `DivineShield` / `Resurrect` / `Blizzard` / `MassTeleport` / `ThunderClap` / `Avatar`），`AHtb` 复用既有 `CAbilityDataFactory_CAbilityThunderBolt`；用 `check_java_format.py --base origin/main` 验证一文件一主体、无 lambda / switch / 嵌套类型与 import 分组有序。
- [x] 1.2 在 `CAbilityData.registerCodes()` 恢复 `AHhb` / `AHds` / `AHre` / `AHbz` / `AHmt` / `AHtb` / `AHtc` / `AHav` 共 8 行注册，`AHab` 留中文注释说明由 `auras.json` 覆盖，`Acoi` 保持注释；验证增量格式 ratchet 与 `check_java_hotswap_shape.py` / `check_java_size.py` 通过。

## 2. 回归单测与制品同步

- [x] 2.1 把 `CAbilityDataHeroSkillRegistrationTest.abilityData()` 泛化为多代号内存装配，新增 `humanHeroSkillRegistrationsResolveToConcreteAbilities()`（8 个代号到具体能力类）与 `namedHumanHeroConstructorsReturnConcreteSpells()`（7 个新工厂），未注册对照改用自定义 `A000`。
- [x] 2.2 同步更新上一批 change 的 spec / design / tasks 与 `docs/development/build-and-test.md` 中「`AHbz` 仍被注释」的措辞，验证 `openspec validate --strict`、`check_doc_links.py` 与 `check_encoding.py` 通过。
- [x] 2.3 新建本 change 四件套并 `openspec validate --strict` 严格校验通过。

## 3. 本机门禁、提交与 VM 实测

- [ ] 3.1 本机跑 `check_java_format.py --base origin/main`、`check_openspec.py`、`check_encoding.py`、`check_doc_links.py` 与相关静态门禁，做本地提交并报告本地提交 hash（明确**未推送**）。
- [ ] 3.2 按 VM 同步口径把本机 HEAD 同步到 Debian 13 XFCE VM，归一化 CRLF→LF 并更新最小 git 基线；在 VM 上编译并运行 `./gradlew :core:test --tests ...CAbilityDataHeroSkillRegistrationTest`，记录 JUnit 报告与真红 / 真绿对照。
- [ ] 3.3 在 VM 上跑 `./gradlew build`、`python3 tools/warsmash.py test --lite` 与 `python3 tools/warsmash.py verify --skip-build`，报告 16 项门禁、openspec 严格校验、覆盖率与单测总数的实测输出，不虚构达标结论；把结果写回 tasks / design 的验收记录。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 后续批次：评估 `abilities_main` JASS 脚本链（其注册会覆盖同名 code id，需运行时验证）与 JSON 之外技能表的范围拍板。
