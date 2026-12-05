# Tasks

## 1. 依赖与日志配置

- [x] 1.1 在根 `build.gradle` 的 `allprojects.ext` 增加 `log4j2Version`，给 `:shared` 加 `api` log4j-api 与 `runtimeOnly` log4j-core 及 `resources/` 源目录，给 `:fdfparser` 补 `implementation project(":shared")`，验证 `./gradlew build` 通过且 `./gradlew :shared:dependencies --configuration runtimeClasspath` 能看到两个 log4j2 jar
- [x] 1.2 新增 `shared/resources/log4j2.xml`（ConsoleAppender + 可由系统属性关闭的 RollingFileAppender），验证 6 个模块的 runtimeClasspath 均含该配置文件且 `./gradlew build` 通过

## 2. Python 校验脚本

- [x] 2.1 新增 `tools/checks/check_ini.py` 与 `tools/check_all.py` 统一入口，验证干净仓库运行 `python tools/check_all.py` 通过并打印 ini 检查结果
- [x] 2.2 新增 `tools/checks/check_doc_links.py`，验证干净仓库通过、临时注入一个断链时非零退出并指出文件
- [x] 2.3 新增 `tools/checks/check_copyright.py`，验证约 49 个带第三方版权头的文件全部通过、临时移除一个头时非零退出
- [x] 2.4 新增 `tools/checks/check_protocol.py` 与 `tools/checks/check_proto.py`，验证当前无 `.proto` 时显式报告跳过且整体通过、临时加入定义与引用不一致的 `.proto` 时检查失败
- [x] 2.5 更新 `docs/development/writing-docs.md` 的治理项与校验脚本说明，验证文档给出的命令可直接执行且四向 `See also` 链接有效

## 3. 日志全量迁移

- [x] 3.1 迁移 `:core` 的 297 处输出调用与对应 `printStackTrace`，验证 `./gradlew :core:build` 通过且 `git diff` 删除行不含版权头关键词
- [x] 3.2 迁移 `:shared` 的 50 处，验证 `./gradlew :shared:build` 与 `python tools/check_all.py` 通过
- [x] 3.3 迁移 `:desktop` 的 41 处，验证 `./gradlew :desktop:build` 通过
- [x] 3.4 迁移 `:jassparser` 的 18 处、`:server` 的 5 处与 `:fdfparser` 的 4 处，验证 `./gradlew build` 通过
- [x] 3.5 按 design 决策 3 处理 `DesktopLauncher` 的 `System.setOut`/`setErr` 重定向与 `-nolog`，验证 `./gradlew desktop:runGame -Pargs="-window -nolog"` 不创建 `core/assets/Logs` 且控制台输出可见，默认启动生成日志文件
- [x] 3.6 全量扫描核对替换白名单与残留，验证 `grep -rIoE 'System\.(out|err)'` 仅剩 `System.setOut`/`setErr` 等白名单、`printStackTrace(` 为 0，且 `check_copyright.py` 通过
- [x] 3.7 更新 `docs/development/build-and-test.md` 的日志与 `-nolog` 说明，验证文档中的命令可直接执行

## 4. CI workflow 与文档

- [x] 4.1 新增 `.github/workflows/ci.yml`（`on: pull_request`、Temurin 25、`setup-python`、校验脚本 + `./gradlew build`），验证本地按序执行 `python tools/check_all.py && ./gradlew build` 通过且 YAML 可被解析
- [x] 4.2 更新 `docs/development/contributing.md`：修正 JDK 25 / Gradle 9.3.0、改动流程加入校验脚本与 CI、更新"已知未落地事项"，验证文中命令可直接执行且四向 `See also` 链接有效
- [x] 4.3 更新 `docs/development/licensing.md` 补记 log4j2（Apache-2.0）依赖许可说明，验证链接有效且保留"非法律建议"声明

## 5. 集成验证

- [x] 5.1 在干净工作区执行 `./gradlew clean build` 并运行 `python tools/check_all.py`，验证从零构建与全量检查均通过
- [x] 5.2 对照 `specs/logging/spec.md` 与 `specs/repository-checks/spec.md` 逐条验证场景（`-nolog`/默认启动、异常堆栈、不同日志级别下模拟推进一致、注入缺陷时检查失败），验证每个场景可复现
- [x] 5.3 运行 `openspec validate "v0-0-2-logging-ci"` 与 `./gradlew build`，验证变更制品与最终构建均通过

## Workflow follow-up

- 评审通过后使用 `/openspec-archive-change` 归档，并把 `logging` 与 `repository-checks` 两份 spec 合并进 `openspec/specs/`
- 归档后按里程碑继续 v0.0.3 网络栈替换（Netty + Protobuf）
