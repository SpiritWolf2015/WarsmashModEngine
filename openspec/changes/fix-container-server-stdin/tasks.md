# Tasks

## 1. compose 改动与容器实测

- [x] 1.1 修改 `docker-compose.yml` 的 `server` 服务：去掉 `<<: *builder-base`、`tty: true` 与 Gradle 命令，改用 `build.target: runtime` / `image: warsmash-server:latest`、`command` 从 fat jar 启动 `WarsmashServer`，保留 `stdin_open: true` 与 `6115:6115/udp`，验证方式：`docker compose config --quiet` 通过、`docker compose config --services` 仍为 5 个、配置中不再出现 `./gradlew server:run` 与 `tty: true`，且 `server` / `lobby` 同为 runtime target
- [x] 1.2 把改动同步到 Debian 虚拟机的 `/srv/WarsmashModEngine` 并实测标准输入，验证方式：`printf "start\n" | docker compose run --rm -T server` 输出含 `sending finishedTurn`，交互终端输入 `start` 同样出现该日志；`docker top` 确认 server 容器无 Gradle wrapper / daemon 进程，且无 `/workspace` 与 `gradle-cache` 卷挂载
- [x] 1.3 实测端口与服务边界，验证方式：`docker compose up -d server lobby` 后 `ss -lntup` 显示 6115/udp 与 6119/tcp、`docker compose ps` 端口映射正确、`docker compose config` 无图形栈声明与额外开发服务，随后 `docker compose down` 清理

## 2. 文档更新与回归

- [x] 2.1 更新 `docs/how-to/run-server.md` 的「容器启动」段落：改写 `server` 服务为 runtime 镜像 fat jar 启动、补 `printf "start\n" | docker compose run --rm -T server` 示例、删除「挂载源码后执行 `./gradlew server:run`」表述，验证方式：`python tools/checks/check_doc_links.py` 通过，front matter 的 `last_updated` 为 2026-12-11 且四向 See also 完整
- [x] 2.2 更新 `docs/development/build-and-test.md` 的容器化段落：补 `server` 服务的 fat jar 启动方式与 stdin 示例、说明容器内不再有 Gradle 开发入口，验证方式：`check_doc_links.py` 通过且命令表与 `docker compose config` 输出一致
- [x] 2.3 以既有基线回归，验证方式：`python tools/check_all.py` 为 16 项检查 0 问题、`openspec validate --strict` 通过、`./gradlew build` 成功；`git diff --stat` 与 `git status --short` 只列出 `docker-compose.yml`、两页中文文档与本 change 目录，`Dockerfile`、CI 与门禁脚本无改动

## Workflow follow-up

- 归档顺序建议：先归档已完成的 `add-docker-support` 使主规格就位，再归档本 change。
- 归档前按项目流程运行 `python tools/check_all.py` 与 `openspec validate --strict`，并确认 `specs/` 反映最终行为。
