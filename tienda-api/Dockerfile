FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY applications/app-service/build/libs/*.jar app.jar
ENTRYPOINT ["java", "-Xmx256m", "-Xms128m", "-jar", "app.jar"]
