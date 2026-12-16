FROM eclipse-temurin:27-jre
WORKDIR /app
COPY target/game-service.jar app.jar
USER ubuntu
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
