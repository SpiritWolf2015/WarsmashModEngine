# 容器化编译、测试、仓库门禁与服务器运行环境；headless，不含图形栈与正版资产。
# 基础镜像固定为 Debian 13 (trixie)；JDK / JRE 取开源 Eclipse Temurin 25 的固定版本，
# 与 CI 的 setup-java distribution: temurin 口径一致，不使用闭源发行版。
FROM debian:13 AS builder

ARG TEMURIN_URL=https://github.com/adoptium/temurin25-binaries/releases/download/jdk-25.0.5.1%2B2
ARG TEMURIN_JDK_SHA256=760f91b22c3efc9bd1b64ff950598231be82928cc807e30691a0e7a2995a62c0

ENV JAVA_HOME=/opt/java/openjdk
ENV PATH="/opt/java/openjdk/bin:${PATH}"
ENV GRADLE_USER_HOME=/gradle-cache

# 无头工具：curl 取固定版本 JDK，git 供 check_encoding.py 等门禁使用，python3 供 check_all.py 使用。
RUN apt-get update \
    && apt-get install -y --no-install-recommends ca-certificates curl git python3 python-is-python3 \
    && rm -rf /var/lib/apt/lists/*
RUN curl -fsSL "${TEMURIN_URL}/OpenJDK25U-jdk_x64_linux_hotspot_25.0.5.1_2.tar.gz" -o /tmp/temurin-jdk.tar.gz \
    && echo "${TEMURIN_JDK_SHA256}  /tmp/temurin-jdk.tar.gz" | sha256sum -c - \
    && mkdir -p "${JAVA_HOME}" \
    && tar -xzf /tmp/temurin-jdk.tar.gz -C "${JAVA_HOME}" --strip-components=1 \
    && rm /tmp/temurin-jdk.tar.gz \
    && java -version

WORKDIR /workspace

# 先复制 wrapper 与构建定义，让 Gradle 9.3.0 distribution 的下载层可缓存。
COPY gradlew gradlew.bat build.gradle settings.gradle gradle.properties ./
COPY gradle/wrapper/ gradle/wrapper/
RUN chmod +x gradlew && ./gradlew --version

# 复制源码并产出服务器分发；依赖缓存落在 GRADLE_USER_HOME，运行时由命名卷覆盖。
COPY . .
RUN ./gradlew :server:dist --no-daemon --max-workers 2

# 运行阶段用 Debian 13 slim，只携带 Temurin JRE 与服务器 fat jar，不含源码与 wrapper 缓存。
FROM debian:13-slim AS runtime

ARG TEMURIN_URL=https://github.com/adoptium/temurin25-binaries/releases/download/jdk-25.0.5.1%2B2
ARG TEMURIN_JRE_SHA256=2edef9e4f81ec5ee426d023336d4cfbd7b4644e99884e7a73a6a867b70b17acf

ENV JAVA_HOME=/opt/java/openjdk
ENV PATH="/opt/java/openjdk/bin:${PATH}"

RUN apt-get update \
    && apt-get install -y --no-install-recommends ca-certificates curl \
    && rm -rf /var/lib/apt/lists/*
RUN curl -fsSL "${TEMURIN_URL}/OpenJDK25U-jre_x64_linux_hotspot_25.0.5.1_2.tar.gz" -o /tmp/temurin-jre.tar.gz \
    && echo "${TEMURIN_JRE_SHA256}  /tmp/temurin-jre.tar.gz" | sha256sum -c - \
    && mkdir -p "${JAVA_HOME}" \
    && tar -xzf /tmp/temurin-jre.tar.gz -C "${JAVA_HOME}" --strip-components=1 \
    && rm /tmp/temurin-jre.tar.gz \
    && java -version

WORKDIR /opt/warsmash
COPY --from=builder /workspace/server/build/libs/server-1.0.jar /opt/warsmash/server-1.0.jar
EXPOSE 6115/udp
EXPOSE 6119/tcp
CMD ["java", "-jar", "/opt/warsmash/server-1.0.jar"]
