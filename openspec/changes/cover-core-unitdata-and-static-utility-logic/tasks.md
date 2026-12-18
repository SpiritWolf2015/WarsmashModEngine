# Tasks

## 1. 变更制品与选点复核

- [x] 1.1 新建 `cover-core-unitdata-and-static-utility-logic` 四件套：proposal / `specs/core-unitdata-static-utility-regression-tests/spec.md`（英文）/ design / tasks；在本机用 `openspec validate --strict cover-core-unitdata-and-static-utility-logic` 验证通过。
- [x] 1.2 在 VM 复核 `core` 的 JaCoCo XML 包级与 `sourcefile` 级覆盖、源码导入与既有 `core/test/` 装配基建，确认 12 个候选包未覆盖行/分支数、主导类与平台无关性，作为选点依据写入 design。

## 2. 单位数据与对象数据容器批

- [x] 2.1 新增 `units` / `units/manager` 剩余断言回归：`DataTable` / `Element` / `HashedGameObject` 字段与继承、`MutableObjectData` / `MutableObjectDataMutableGameObject` 的变更通知、类型化 getter 与英文失败原因；用 `./gradlew core:test` 验证全绿。
- [x] 2.2 新增 `parsers/w3x/objectdata` 与 `parsers/w3x/unitsdoo` / `doo` 剩余断言回归：固定内存字节块与 `MemoryDataSource` 的变更集分派、`Unit` / `War3MapDoo` 字段往返、默认值、写出字节数与失败等价类；用 `./gradlew core:test`、`python tools/checks/check_java_format.py --base` 验证断言与增量格式门禁通过。

## 3. 静态工具与配置/枚举值对象批

- [x] 3.1 新增 `mpq/util` / `mpq/compression` / `com/hiveworkshop/rms/util` 剩余断言回归：`Cryption.HashString` / `cryptData` 确定值、`Compression` 掩码分派、`BinaryReader` 读取边界与英文失败原因；用 `./gradlew core:test` 验证全绿。
- [x] 3.2 新增 `simulation/config` / `simulation/trigger/enumtypes` / `Variations` / `SecondaryTag` 与 JSON / util 上批残余分支的断言回归：配置字段、枚举转换、常量表映射与剩余等价类；用 `./gradlew core:test`、`./gradlew build` 与 `python tools/check_all.py` 验证 16 checks 0 issues 且全项目构建成功。

## 4. 真红核对与集成验收

- [x] 4.1 等价类真红逐条核对被测类公开契约：属测试构造错误的按契约修正断言、不放宽；疑似生产缺陷的如实留痕，按「只新增测试源码」口径不改生产 Java。用 `./gradlew core:test` 与 `python tools/check_all.py` 验证全绿。
- [x] 4.2 在 VM 同时运行 `python tools/warsmash.py coverage` 与 `coverage --exclude-generated`，记录六模块逐模块与总行/总分支 covered/total 实测、`core` 的行/分支覆盖数，明确两套分母保持六模块不变、总行百分比变化只来自新增测试覆盖的行；确认 `COVERAGE_MIN` 保持 5.2%、`coverageMinimums` 对 core 仍取 8.8、`changed-line-coverage-gate` 仍 SKIP，不虚构达标结论。
- [x] 4.3 更新 `docs/development/build-and-test.md` 的「测试现状」与「测试覆盖率」小节：本批断言型测试范围、两套分母实测与「分母不变、只报相对结论」、阈值待拍板状态，维护 `last_updated` 与四向 See also；验证 `python tools/checks/check_doc_links.py`、`check_encoding.py`、`check_script_conventions.py` 与 `python tools/check_all.py` 通过。
- [x] 4.4 运行 `python tools/check_all.py`、`python tools/warsmash.py check` / `verify`、`./gradlew build`、`openspec validate --strict cover-core-unitdata-and-static-utility-logic`、`check_java_format.py --base`、`check_commit_messages.py --base`，验证 16 checks 0 issues、build 成功、增量 ratchet 与提交信息门禁通过；用 `git diff --stat` 核对改动只含 `core/test/`、`docs/development/build-and-test.md` 与本 change 四件套，不含 `tools/checks/`、`.github/workflows/`、构建接线、AOT 元数据与依赖版本线。

## 5. 本地提交与归档

- [x] 5.1 按项目流程做本地提交并报告本地提交 hash（明确**未推送**），验证 `git status --short` 干净；归档前复核本 change 的 delta 与主 specs 的一致性。

## Workflow follow-up

- 满足项目评审要求后归档本 change 并同步主 specs。
- 归档后复核主 specs 与本 change 的 delta 一致性。
