FROM eclipse-temurin:27-jre
WORKDIR /app
COPY target/authentication-service.jar app.jar
USER ubuntu
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
