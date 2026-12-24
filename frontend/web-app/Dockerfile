FROM maven:3-eclipse-temurin-27 AS build
WORKDIR /build
COPY pom.xml .
COPY frontend/web-app frontend/web-app
RUN --mount=type=cache,target=/root/.m2 mvn -q -B -f frontend/web-app/pom.xml package -DskipTests

FROM eclipse-temurin:27-jre
WORKDIR /app
COPY --from=build /build/frontend/web-app/target/web-app.jar app.jar
USER ubuntu
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "app.jar"]
