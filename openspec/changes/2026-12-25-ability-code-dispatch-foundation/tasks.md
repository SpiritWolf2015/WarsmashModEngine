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

- [ ] 4.1 本机跑 `check_java_format.py --base origin/main`、`check_openspec.py`、`python tools/check_all.py`，做本地提交并报告 hash（明确**未推送**）。
- [ ] 4.2 按 VM 同步口径全量同步到 Debian 13 XFCE VM，跑编译 / 单测 / 真红真绿 / `warsmash.py test --lite` / `./gradlew build` / `verify --skip-build`，报告 16 项门禁、openspec 与覆盖率实测输出。
- [ ] 4.3 在 VM 上生成临时 ini 指向 1.27a 资产；按待测代码是否进入二进制决定是否重新 `nativeCompile`，执行 `python3 tools/warsmash.py play --mode native` 并把地图加载标记、日志断言与截图实测结果写入验收记录，不虚构通过结论。

## Workflow follow-up

- 后续按机制族逐族新建 change 替换 100+ 个近似接线：被动/光环/orb → 召唤/变形/物品 → 引导/波次/区域 → 建筑/单位能力 → 英雄技能补完 → 精度对齐收尾。
- 每族沿用「本地分批提交 + VM 全量同步 + 真红/真绿 + 整链 + native 冒烟」，归档后同步知识库文档。
