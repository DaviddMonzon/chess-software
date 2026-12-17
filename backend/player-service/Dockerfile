FROM eclipse-temurin:27-jre
WORKDIR /app
COPY target/player-service.jar app.jar
USER ubuntu
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "app.jar"]
