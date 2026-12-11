# 容器化编译、测试、仓库门禁与服务器运行环境；headless，不含图形栈与正版资产。
# 基础镜像固定为 Debian 13 (trixie)；编译用开源 Eclipse Temurin 25 固定版本，
# native-image 用开源 GraalVM CE 25.6.5.1 固定版本，不使用闭源发行版。
FROM debian:13 AS builder

ARG TEMURIN_URL=https://github.com/adoptium/temurin25-binaries/releases/download/jdk-25.0.5.1%2B2
ARG TEMURIN_JDK_SHA256=760f91b22c3efc9bd1b64ff950598231be82928cc807e30691a0e7a2995a62c0
ARG GRAALVM_URL=https://github.com/graalvm/graalvm-ce-builds/releases/download/graal-25.6.5.1/graalvm-community-jdk-25i6-25.0.5.1_linux-x64_bin.tar.gz
ARG GRAALVM_SHA256=d792848db26f1602f0a5cf2cd9279d9a652d32ab450d891ce616c9ca67e359d0

ENV JAVA_HOME=/opt/java/openjdk
ENV GRAALVM_HOME=/opt/graalvm
ENV PATH="/opt/java/openjdk/bin:${GRAALVM_HOME}/bin:${PATH}"
ENV GRADLE_USER_HOME=/gradle-cache

# 无头工具：curl 取固定版本 JDK / GraalVM，git 供 check_encoding.py 等门禁使用，python3 供 check_all.py 使用，
# build-essential / zlib1g-dev 是 native-image 的 C 工具链。
RUN apt-get update \
    && apt-get install -y --no-install-recommends ca-certificates curl git python3 python-is-python3 build-essential zlib1g-dev \
    && rm -rf /var/lib/apt/lists/*
RUN curl -fsSL "${TEMURIN_URL}/OpenJDK25U-jdk_x64_linux_hotspot_25.0.5.1_2.tar.gz" -o /tmp/temurin-jdk.tar.gz \
    && echo "${TEMURIN_JDK_SHA256}  /tmp/temurin-jdk.tar.gz" | sha256sum -c - \
    && mkdir -p "${JAVA_HOME}" \
    && tar -xzf /tmp/temurin-jdk.tar.gz -C "${JAVA_HOME}" --strip-components=1 \
    && rm /tmp/temurin-jdk.tar.gz \
    && java -version
RUN curl -fsSL "${GRAALVM_URL}" -o /tmp/graalvm.tar.gz \
    && echo "${GRAALVM_SHA256}  /tmp/graalvm.tar.gz" | sha256sum -c - \
    && mkdir -p "${GRAALVM_HOME}" \
    && tar -xzf /tmp/graalvm.tar.gz -C "${GRAALVM_HOME}" --strip-components=1 \
    && rm /tmp/graalvm.tar.gz \
    && "${GRAALVM_HOME}/bin/native-image" --version

WORKDIR /workspace

# 先复制 wrapper 与构建定义，让 Gradle 9.3.0 distribution 的下载层可缓存。
COPY gradlew gradlew.bat build.gradle settings.gradle gradle.properties ./
COPY gradle/wrapper/ gradle/wrapper/
RUN chmod +x gradlew && ./gradlew --version

# 复制源码并产出服务器分发与两个 native 可执行文件；依赖缓存落在 GRADLE_USER_HOME，运行时由命名卷覆盖。
COPY . .
RUN ./gradlew :server:dist --no-daemon --max-workers 2
RUN JAVA_HOME="${GRAALVM_HOME}" ./gradlew :server:nativeGameServerCompile :server:nativeLobbyServerCompile --no-daemon --max-workers 2

# 运行阶段用 Debian 13 slim，只携带两个服务器 native 可执行文件，不含 JRE、fat jar 与源码。
FROM debian:13-slim AS runtime

RUN apt-get update \
    && apt-get install -y --no-install-recommends ca-certificates \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /opt/warsmash
COPY --from=builder /workspace/server/build/native/nativeGameServerCompile/warsmash-game-server /opt/warsmash/warsmash-game-server
COPY --from=builder /workspace/server/build/native/nativeLobbyServerCompile/warsmash-lobby-server /opt/warsmash/warsmash-lobby-server
EXPOSE 6115/udp
EXPOSE 6119/tcp
CMD ["/opt/warsmash/warsmash-game-server"]
