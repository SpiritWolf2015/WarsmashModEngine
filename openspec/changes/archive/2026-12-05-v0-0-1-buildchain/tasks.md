# Tasks

## 1. 基线与准备

- [x] 1.1 备份 `gradle/wrapper/gradle-wrapper.properties` 与全部 `build.gradle`，并用当前 JDK 17 跑一次 `./gradlew build` 记录基线结果，验证备份文件存在且基线构建成功
- [x] 1.2 安装 JDK 25 并确认 `JAVA_HOME` 指向该版本，验证 `java -version` 输出为 25.x

## 2. Wrapper 与工具链升级

- [x] 2.1 将 Gradle wrapper 升级到 9.3.x，验证 `./gradlew --version` 输出 Gradle 9.3.x 且 JVM 为 25
- [x] 2.2 将 6 个模块的 `sourceCompatibility` 从 1.17 改为 25（或改用 `java.toolchain`），验证 `./gradlew build` 不再出现版本相关错误
- [x] 2.3 扫描源码确认无 Java 9+ 语言特性（var / records / 文本块 / switch 表达式），验证 `./gradlew compileJava` 通过且源码语法保持 Java 8 风格

## 3. 构建脚本与插件兼容修复

- [x] 3.1 运行 `./gradlew build` 收集 Gradle 7→9 破坏性变更导致的错误（废弃 API、Groovy 4、配置缓存），逐个修复，验证全项目编译无错误
- [x] 3.2 尝试升级 `org.beryx.runtime` 到兼容 Gradle 9 / JDK 25 的版本，验证 `desktop:runtime` 任务可执行；若不可行则按 design 决策 3 移除 jlink 任务并保留 `desktop:dist`，验证 `./gradlew desktop:dist` 产出可执行 jar
- [x] 3.3 验证 ANTLR 4.7 生成的 FDF/JASS 解析代码在 JDK 25 下编译，运行 `./gradlew fdfparser:build jassparser:build` 确认通过

## 4. 运行时依赖兼容验证

- [x] 4.1 用 JDK 25 执行 `./gradlew desktop:runGame -Pargs="-loadfile <测试地图> -window"`（需已配置正版 War3 资产），验证游戏启动、OpenGL 3.3 上下文创建成功、地图加载完成
- [x] 4.2 验证 XStream 1.4.19 在 JDK 25 下不抛 `InaccessibleObjectException`，运行 `./gradlew server:run` 启动服务器并完成一次用户数据序列化/反序列化；若失败，按 design 决策 5 添加最小 `--add-opens` 后重试
- [x] 4.3 验证 `desktop:runViewer` 与 `desktop:debug` 任务在 JDK 25 下可用，验证两个任务均能启动

## 5. 文档更新

- [x] 5.1 更新 `docs/development/build-and-test.md`，使 JDK 要求、Gradle 版本与任务列表反映实际配置，验证文档中的命令可直接执行
- [x] 5.2 更新 `docs/development/jdk25-migration.md`，将状态从"评估"改为"已实施"并记录 `org.beryx.runtime` 的处理结果，验证文档描述与实际构建一致

## 6. 集成验证

- [x] 6.1 在干净工作区（删除 `build/` 与 `~/.gradle` 缓存中的旧产物）执行 `./gradlew build`，验证从零构建成功
- [x] 6.2 对照 spec `build-toolchain` 的 7 条 Requirement 逐条验证，验证每条 Requirement 的场景均可复现

## Workflow follow-up

- 在本变更通过评审后，使用 `/openspec-archive-change` 归档，并将 `build-toolchain` spec 合并进 `openspec/specs/`
