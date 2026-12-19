# Tasks

## 1. 变更制品与选点复核

- [x] 1.1 新建 `cover-core-ability-definition-and-scene-dispatch-logic` 四件套：proposal / `specs/core-ability-definition-scene-dispatch-regression-tests/spec.md`（英文）/ design / tasks；在本机用 `openspec validate --strict cover-core-ability-definition-and-scene-dispatch-logic` 验证通过。
- [x] 1.2 把本机 HEAD 同步到 VM、归一化 LF 并重建 git 基线；在 VM 复核 `core` 的 JaCoCo XML 包级与 `sourcefile` 级覆盖、未覆盖行所属方法与既有 `core/test/` 装配基建，确认主选 5 组约 800–1000 行 / 200 分支、主导方法与平台无关性，作为选点依据写入 design。

## 2. 能力定义空壳与场景回调批

- [x] 2.1 新增能力定义空壳断言回归：用内存 `Element` 与固定 `levels` / `code` / 字段批量调用 38 个 `CAbilityTypeDefinition*` 的 `createAbilityType`，断言返回的 `CAbilityType` 别名与等级数据 getter；逐个核对 `createLevelData` 所需字段，构造不出的如实留痕；用 `./gradlew core:test` 验证全绿。
- [x] 2.2 新增 `viewer5` 更新/场景回调断言回归：具名 `ModelViewer` / `ModelInstance` / `EmittedObject` 内存桩下的 `Emitter` 产生/杀死/清理、`SimpleScene` / `WorldScene` 的移动与更新、`EmittedObjectUpdater` 推进与 `WorldSceneInstanceProcessor` 分派，视装配成本决定深度；用 `./gradlew core:test`、`python tools/checks/check_java_format.py --base` 验证断言与增量格式门禁通过。

## 3. 转发接收器与零散分派批

- [x] 3.1 新增转发接收器与零散小值对象断言回归：`simulation/util` 的具名记录器下的错误键分派、`rendersim` / `abilities/targeting` / `parsers/fdf` / `abilitybuilder` / `data` / `camera` / `unit` / `ui/dialog` / `util` / `casc/trash` 的字段往返、默认值与分派结果，视实测决定深度；用 `./gradlew core:test` 验证全绿。
- [x] 3.2 视实测增补第二梯队深水残余具名方法（`JSONObject.write` / `populateMap` / `getAnnotationDepth`、`MutableObjectData*` 的 `getName` / `copySelectedObjects`、`Compression.blockDecompress2` / `sector*` 与 `HashedGameObject.getName` 剩余等价类）；用 `./gradlew core:test`、`./gradlew build` 与 `python tools/check_all.py` 验证 16 checks 0 issues 且全项目构建成功。

## 4. 真红核对与集成验收

- [x] 4.1 等价类真红逐条核对被测类公开契约：属测试构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按「只新增测试源码」口径不改生产 Java。用 `./gradlew core:test` 与 `python tools/check_all.py` 验证全绿。
- [x] 4.2 在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`core` 的行/分支覆盖数，明确两套分母保持六模块不变、总行百分比变化只来自新增测试覆盖的行；确认 `COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 core 仍取 8.8、`changed-line-coverage-gate` 仍 SKIP，不虚构达标结论。
- [x] 4.3 更新 `docs/development/build-and-test.md` 的「测试现状」与「测试覆盖率」小节：本批断言型测试范围、两套分母实测与「分母不变、只报相对结论」、阈值待拍板状态，维护 `last_updated` 与四向 See also；验证 `python tools/checks/check_doc_links.py`、`check_encoding.py`、`check_script_conventions.py` 与 `python tools/check_all.py` 通过。
- [x] 4.4 运行 `python tools/check_all.py`、`python tools/warsmash.py verify --skip-build`、`./gradlew build`、`openspec validate --all --strict`、`check_java_format.py --base`、`check_commit_messages.py --base`，验证 16 checks 0 issues、build 成功、增量 ratchet 与提交信息门禁通过；用 `git diff --stat` 核对改动只含 `core/test/`、`docs/development/build-and-test.md` 与本 change 四件套，不含 `tools/checks/`、`.github/workflows/`、构建接线、AOT 元数据与依赖版本线。

## 5. 本地提交与归档

- [x] 5.1 按项目流程做本地提交并报告本地提交 hash（明确**未推送**），验证 `git status --short` 干净；归档前复核本 change 的 delta 与主 specs 的一致性。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
