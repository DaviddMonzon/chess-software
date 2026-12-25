FROM maven:3-eclipse-temurin-27 AS build
WORKDIR /build
COPY pom.xml .
COPY backend backend
RUN --mount=type=cache,target=/root/.m2 mvn -q -B -f backend/player-service/pom.xml package -DskipTests

FROM eclipse-temurin:27-jre
WORKDIR /app
COPY --from=build /build/backend/player-service/target/player-service.jar app.jar
USER ubuntu
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "app.jar"]
