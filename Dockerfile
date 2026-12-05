FROM eclipse-temurin:24-jdk@sha256:7493205ffe6caa8074fa8a06a276bb1c5ac41d3dd0fd43a0db66d7f776e80b3e AS build
WORKDIR /app

# NOTE: unlike billing-service, no buf CLI is installed here. agent-adapter has no
# proto sources yet and its generateBufCode task is guarded off, so the build does
# not need buf. If gRPC/proto is introduced, install buf as billing-service does
# and COPY the buf.yaml / buf.gen.yaml files before the build step.

# Build scripts first so dependency resolution is cached independently of sources.
# The Gradle root is the outer directory; modules live under agent-service/ (see settings.gradle).
COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
COPY agent-service/agent-domain/build.gradle agent-service/agent-domain/
COPY agent-service/agent-application/build.gradle agent-service/agent-application/
COPY agent-service/agent-adapter/build.gradle agent-service/agent-adapter/
COPY agent-service/agent-bootstrap/build.gradle agent-service/agent-bootstrap/
RUN chmod +x gradlew

# Sources for every module.
COPY agent-service/agent-domain/src agent-service/agent-domain/src
COPY agent-service/agent-application/src agent-service/agent-application/src
COPY agent-service/agent-adapter/src agent-service/agent-adapter/src
COPY agent-service/agent-bootstrap/src agent-service/agent-bootstrap/src

RUN ./gradlew :agent-bootstrap:bootJar --no-daemon -x test

FROM eclipse-temurin:25-jre-alpine@sha256:69c2a26e9894016e274c880fa542956d005b3755f84db765145185e87405bd89 AS runtime
WORKDIR /app

# Patch OS packages carried by the base image.
RUN apk upgrade --no-cache

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

COPY --from=build /app/agent-service/agent-bootstrap/build/libs/*.jar app.jar

USER appuser

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "app.jar"]
