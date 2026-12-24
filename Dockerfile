# Stage 1: Build executable JAR
FROM maven:3.9-eclipse-temurin-21 AS builder

WORKDIR /build

COPY pom.xml .
COPY src src

RUN mvn -B -DskipTests package \
    && cp target/pong-*.jar /build/app.jar

# Stage 2: Runtime image
FROM eclipse-temurin:21-jre-alpine

RUN addgroup -g 1000 app && adduser -D -u 1000 -G app -h /home/app app \
    && mkdir -p /app /etc/pong/secret \
    && chown -R app:app /app /etc/pong /home/app

WORKDIR /app

COPY --from=builder --chown=app:app /build/app.jar /app/app.jar

ENV TZ=UTC \
    SERVER_PORT=8082 \
    PONG_SECRET_FILE=/etc/pong/secret/secret-note.txt \
    JAVA_OPTS=""

USER app

EXPOSE 8082

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
