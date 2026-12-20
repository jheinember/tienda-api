# Misma imagen lista desde deployment/ si prefieres referenciarla desde CI/CD o compose
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser
COPY applications/app-service/build/libs/pedidos-service.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
