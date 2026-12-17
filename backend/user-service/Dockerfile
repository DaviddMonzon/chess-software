FROM eclipse-temurin:27-jre
WORKDIR /app
COPY target/user-service.jar app.jar
USER ubuntu
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
