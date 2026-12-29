# APK 빌드 환경. 소스와 키는 이미지에 넣지 않고 실행할 때 마운트와 환경변수로 전달한다.
# 리눅스용 aapt2가 x86_64만 제공되므로 amd64 이미지의 다이제스트로 고정한다. buildx가 없는 환경은 platform 설정을 무시한다.
FROM eclipse-temurin:17.0.21.1_2-jdk-noble@sha256:71b30e42e26c0ab1dbeff385b60b21fbfd20a512ac2605bd7ff04bf1310cc7e7

ARG CMDLINE_TOOLS_BUILD=14742923
ARG CMDLINE_TOOLS_SHA256=04453066b540409d975c676d781da1477479dde3761310f1a7eb92a1dfb15af7
ARG ANDROID_PLATFORM=android-36
ARG ANDROID_BUILD_TOOLS=35.0.0

ENV ANDROID_HOME=/opt/android-sdk \
    GRADLE_USER_HOME=/gradle

RUN apt-get update \
    && apt-get install -y --no-install-recommends unzip \
    && rm -rf /var/lib/apt/lists/* \
    && curl -fsSL -o /tmp/tools.zip \
        "https://dl.google.com/android/repository/commandlinetools-linux-${CMDLINE_TOOLS_BUILD}_latest.zip" \
    && echo "${CMDLINE_TOOLS_SHA256}  /tmp/tools.zip" | sha256sum -c - \
    && mkdir -p "$ANDROID_HOME/cmdline-tools" \
    && unzip -q /tmp/tools.zip -d "$ANDROID_HOME/cmdline-tools" \
    && mv "$ANDROID_HOME/cmdline-tools/cmdline-tools" "$ANDROID_HOME/cmdline-tools/latest" \
    && rm /tmp/tools.zip \
    && yes | "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" --licenses > /dev/null \
    && "$ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" \
        "platforms;${ANDROID_PLATFORM}" "build-tools;${ANDROID_BUILD_TOOLS}" > /dev/null \
    && mkdir -p /gradle

WORKDIR /workspace
CMD ["./gradlew", "--no-daemon", "assembleDebug"]
