FROM eclipse-temurin:27-jre
WORKDIR /app
COPY target/match-service.jar app.jar
USER ubuntu
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
