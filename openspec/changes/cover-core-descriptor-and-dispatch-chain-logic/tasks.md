# Tasks

## 1. 变更制品与选点复核

- [x] 1.1 新建 `cover-core-descriptor-and-dispatch-chain-logic` 四件套：proposal / `specs/core-descriptor-dispatch-chain-regression-tests/spec.md`（英文）/ design / tasks；在本机用 `openspec validate --strict cover-core-descriptor-and-dispatch-chain-logic` 验证通过。
- [x] 1.2 把本机 HEAD 同步到 VM、归一化 LF 并重建 git 基线；在 VM 复核 `core` 的 JaCoCo XML 包级与 `sourcefile` 级覆盖、未被既有 184 个 `core/test/` 文件引用的干净文件口径与既有内存装配基建，确认主选四组约 400 行 / 40 分支、主导方法与平台无关性，作为选点依据写入 design。

## 2. MDX 描述符与能力/目标分派批

- [x] 2.1 新增 MDX 静态表与描述符断言回归：用固定字符串、null 引用与内存 `List` 断言三个 `SdArrayDescriptorAnon*` 的 `create`、`MdxNodeDescriptor.create` 的节点身份、`Batch` 两构造与 HD 标志、`Material` / `GenericObjectVariants` 字段、`ReplaceableIds` 静态表与 `main`、`MdxShaders` 静态常量和小枚举值；用 `./gradlew core:test` 验证全绿。
- [x] 2.2 新增能力/目标分派断言回归：反射枚举 `GetAbilityByRawcodeVisitor` 与 `GetABAbilityByRawcodeVisitor` 的全部公开 `accept` 重载（跳过桥接方法）并断言平凡重载返回 null、非平凡重载按公开契约拒绝 null；断言 4 个 `AbilityTargetVisitor` 接口常量、4 个具名 Anon Visitor、4 个 INSTANCE Visitor、`AbilityTargetVisitorJass` 句柄/作用域、`AbilityPointTarget` 坐标与三个能力枚举；用 `./gradlew core:test`、`python tools/checks/check_java_format.py --base` 验证断言与增量格式门禁通过。

## 3. 接收器与升级效果分派批

- [x] 3.1 新增两个激活接收器断言回归：真实 `FrameTemplateEnvironment` 下的需求文本累积、英雄等级模板格式化、reset 与禁用/省略/魔法/冷却标记；具名 `FixedCommandErrorListener` / `FixedUiSoundLookup` 记录器下的 12 类失败分派、玩家索引、错误文本与音效键，装配辅助类独立文件以守 H1；用 `./gradlew core:test` 验证全绿。
- [x] 3.2 新增 `CUpgradeData` 剩余效果分派断言回归：内存 `DataTable` / `Element` 的 `effectN` / `baseN` / `modN` / `codeN` 字段补齐约 12 个效果分支与短/未知标识分支，断言效果类名、等级数据、成本/时间访问器与缓存复用，不重复既有 `CUpgradeDataContractTest` 的 4 个等价类；用 `./gradlew core:test`、`./gradlew build` 与 `python tools/check_all.py` 验证 16 checks 0 issues 且全项目构建成功。

## 4. 真红核对与集成验收

- [x] 4.1 等价类真红逐条核对被测类公开契约：属测试构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按「只新增测试源码」口径不改生产 Java。本批 4 组真红均在 design 的 Risks 中留痕。用 `./gradlew core:test` 与 `python tools/check_all.py` 验证全绿。
- [x] 4.2 在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`core` 的行/分支覆盖数，明确两套分母保持六模块不变、总行百分比变化只来自新增测试覆盖的行；确认 `COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 core 仍取 8.8、`changed-line-coverage-gate` 仍 SKIP，不虚构达标结论。
- [x] 4.3 更新 `docs/development/build-and-test.md` 的「测试现状」与「测试覆盖率」小节：本批断言型测试范围、两套分母实测与「分母不变、只报相对结论」、阈值待拍板状态，维护 `last_updated` 与四向 See also；验证 `python tools/checks/check_doc_links.py`、`check_encoding.py`、`check_script_conventions.py` 与 `python tools/check_all.py` 通过。
- [x] 4.4 运行 `python tools/check_all.py`、`python tools/warsmash.py verify --skip-build`、`./gradlew build`、`openspec validate --all --strict`、`check_java_format.py --base`、`check_commit_messages.py --base`，验证 16 checks 0 issues、build 成功、增量 ratchet 与提交信息门禁通过；用 `git diff --stat` 核对改动只含 `core/test/`、`docs/development/build-and-test.md` 与本 change 四件套，不含 `tools/checks/`、`.github/workflows/`、构建接线、AOT 元数据与依赖版本线。

## 5. 本地提交与归档

- [x] 5.1 按项目流程做本地提交并报告本地提交 hash（明确**未推送**），验证 `git status --short` 干净；归档前复核本 change 的 delta 与主 specs 的一致性。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
