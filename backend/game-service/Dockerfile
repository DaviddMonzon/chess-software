FROM maven:3-eclipse-temurin-27 AS build
WORKDIR /build
COPY pom.xml .
COPY backend backend
RUN --mount=type=cache,target=/root/.m2 mvn -q -pl backend/game-service -am package -DskipTests

FROM eclipse-temurin:27-jre
WORKDIR /app
COPY --from=build /build/backend/game-service/target/game-service.jar app.jar
USER ubuntu
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
