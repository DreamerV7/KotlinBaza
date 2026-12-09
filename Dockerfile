FROM eclipse-temurin:17-jre
WORKDIR /app
COPY out/app.jar out/app.jar
ENTRYPOINT ["java", "-jar", "out/app.jar"]
