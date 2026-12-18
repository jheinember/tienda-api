FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app

COPY gradlew gradlew.bat settings.gradle build.gradle main.gradle gradle.properties ./
COPY gradle gradle
COPY applications/app-service/build.gradle applications/app-service/build.gradle
COPY domain/model/build.gradle domain/model/build.gradle
COPY domain/usecase/build.gradle domain/usecase/build.gradle
COPY infrastructure/entry-points/reactive-web/build.gradle infrastructure/entry-points/reactive-web/build.gradle
COPY infrastructure/driven-adapters/rest-consumer/build.gradle infrastructure/driven-adapters/rest-consumer/build.gradle

COPY applications applications
COPY domain domain
COPY infrastructure infrastructure

RUN chmod +x gradlew && ./gradlew :app-service:bootJar --no-daemon -x test

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

COPY --from=build /app/applications/app-service/build/libs/pedidos-service.jar app.jar

EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
