# 容器化编译、测试、仓库门禁与服务器运行环境；headless，不含图形栈与正版资产。
# 基础镜像取开源 Eclipse Temurin JDK 25，与 CI 的 setup-java distribution: temurin 一致。
FROM eclipse-temurin:25-jdk AS builder

# 无头工具：git 供 check_encoding.py 等门禁使用，python3 供 check_all.py 使用。
RUN apt-get update \
    && apt-get install -y --no-install-recommends git python3 python-is-python3 \
    && rm -rf /var/lib/apt/lists/*

ENV GRADLE_USER_HOME=/gradle-cache
WORKDIR /workspace

# 先复制 wrapper 与构建定义，让 Gradle 9.3.0 distribution 的下载层可缓存。
COPY gradlew gradlew.bat build.gradle settings.gradle gradle.properties ./
COPY gradle/wrapper/ gradle/wrapper/
RUN chmod +x gradlew && ./gradlew --version

# 复制源码并产出服务器分发；依赖缓存落在 GRADLE_USER_HOME，运行时由命名卷覆盖。
COPY . .
RUN ./gradlew :server:dist --no-daemon --max-workers 2

# 运行阶段只携带 JRE 与服务器 fat jar，不含源码、build/ 与 wrapper 缓存。
FROM eclipse-temurin:25-jre AS runtime
WORKDIR /opt/warsmash
COPY --from=builder /workspace/server/build/libs/server-1.0.jar /opt/warsmash/server-1.0.jar
EXPOSE 6115/udp
EXPOSE 6119/tcp
CMD ["java", "-jar", "/opt/warsmash/server-1.0.jar"]
