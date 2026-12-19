# syntax=docker/dockerfile:1

FROM eclipse-temurin:25-jdk AS build
WORKDIR /src
COPY . .
RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -ntp -DskipTests package

# The program is a window. This image has a small virtual screen and shows it in the browser.
FROM eclipse-temurin:25-jre
RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        curl fontconfig libxext6 libxi6 libxrender1 libxtst6 novnc openbox tigervnc-standalone-server websockify \
    && rm -rf /var/lib/apt/lists/* \
    && useradd --create-home --uid 10001 app
COPY docker/rc.xml /etc/xdg/openbox/rc.xml
COPY docker/index.html /usr/share/novnc/index.html
COPY docker/start.sh /usr/local/bin/start
COPY --from=build /src/target/haktoo.jar /opt/haktoo.jar
USER app
WORKDIR /home/app
EXPOSE 6080
HEALTHCHECK --interval=5s --timeout=3s --start-period=40s --retries=12 \
    CMD ["sh", "-c", "curl -fsS http://localhost:6080/ && pgrep -x Xvnc && pgrep java"]
ENTRYPOINT ["start"]
