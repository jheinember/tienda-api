# Multi-etapa y usuario sin privilegios (patrón tomado de CrediYa).
# Desde tienda-api/:  docker build -t tienda-api -f deployment/Dockerfile .

FROM gradle:8.14.3-jdk21-alpine AS builder
WORKDIR /build
COPY . .
RUN gradle :app-service:bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app
COPY --from=builder /build/applications/app-service/build/libs/tienda-api.jar app.jar
USER app
EXPOSE 8080
ENV JAVA_OPTS="-XX:MaxRAMPercentage=70"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
