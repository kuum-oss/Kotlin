FROM gradle:8.11.1-jdk21 AS build
WORKDIR /workspace
COPY . .
ARG SERVICE=task-service
RUN gradle :services:${SERVICE}:installDist --no-daemon

FROM eclipse-temurin:21-jre-alpine
ARG SERVICE=task-service
ENV SERVICE=${SERVICE}
WORKDIR /app
COPY --from=build /workspace/services/${SERVICE}/build/install/${SERVICE}/ ./
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=3s --start-period=20s --retries=3 \
  CMD wget -qO- http://localhost:${PORT:-8080}/healthz || exit 1
ENTRYPOINT ["sh", "-c", "/app/bin/${SERVICE}"]
